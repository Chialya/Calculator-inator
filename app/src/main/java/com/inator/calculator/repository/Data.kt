package com.inator.calculator.repository

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.GsonBuilder
import com.google.gson.JsonParseException
import com.inator.calculator.model.Currency
import com.inator.calculator.model.JsonPlaceholderApi
import com.inator.calculator.model.Rate
import com.inator.calculator.util.CurrencyDeserializer
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class Data(context: Context) {

    companion object {
        @Volatile
        private var instance: Data? = null

        fun getInstance(context: Context): Data {
            return instance ?: synchronized(Data::class) {
                instance ?: Data(context.applicationContext).also { instance = it }
            }
        }
    }

    private val appContext = context.applicationContext
    private val preferenceRates: SharedPreferences =
        appContext.getSharedPreferences("Exchange-Rates", MODE_PRIVATE)

    private var isFetching: MutableLiveData<Boolean> = MutableLiveData(false)

    private fun saveExchangeRates(currency: Currency, fetchedAt: Long? = null) {
        preferenceRates.edit {
            clear()
            putString("_base", currency.base)
            putString(
                "_date",
                SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(currency.date!!)
            )
            if (fetchedAt != null) putLong("_updated_at", fetchedAt)
            currency.rates?.forEach {
                putFloat(it.code, it.value)
            }
            // Die Basiswaehrung selbst liefert Frankfurter nicht in "rates" (ihr Kurs zu sich
            // selbst waere immer 1.0), deshalb fehlte sie bisher in der Auswahlliste.
            currency.base?.let { base -> putFloat(base, 1f) }
        }
    }

    // Release-Builds enthalten einen beim Build geladenen Frankfurter-Datensatz. Er wird nur
    // verwendet, wenn noch keine lokalen Kurse vorhanden sind; danach bleibt der lokale Cache
    // maßgeblich und wird wie bisher online aktualisiert.
    private fun loadBundledExchangeRatesIfNeeded() {
        if (preferenceRates.getString("_base", null) != null &&
            preferenceRates.getString("_date", null) != null
        ) {
            return
        }

        try {
            val gson = GsonBuilder()
                .registerTypeAdapter(Currency::class.java, CurrencyDeserializer())
                .create()
            val currency = appContext.assets.open("initial_exchange_rates.json").bufferedReader().use {
                gson.fromJson(it, Currency::class.java)
            }
            if (currency != null &&
                !currency.base.isNullOrBlank() &&
                currency.date != null &&
                !currency.rates.isNullOrEmpty()
            ) {
                saveExchangeRates(currency)
            }
        } catch (_: IOException) {
            // Debug-Builds und lokale Builds ohne Release-Asset verwenden weiterhin den Online-Abruf.
        } catch (_: JsonParseException) {
            // Ungültige Asset-Daten nicht in den lokalen Cache übernehmen.
        }
    }

    fun getIsFetching(): LiveData<Boolean> {
        return isFetching
    }

    fun fetchExchangeRates(doOnComplete: (success: Boolean) -> Unit) {
        isFetching.postValue(true)
        val gson = GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(Currency::class.java, CurrencyDeserializer())
            .create()
        val jsonPlaceholderApi = Retrofit.Builder()
            .baseUrl("https://api.frankfurter.dev/v1/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create<JsonPlaceholderApi>()

        val call = jsonPlaceholderApi.getCurrency()

        call.enqueue(object : Callback<Currency?> {
            override fun onResponse(call: Call<Currency?>, response: Response<Currency?>) {
                val currency = response.body()
                if (response.isSuccessful && currency != null) {
                    saveExchangeRates(currency, System.currentTimeMillis())
                    isFetching.postValue(false)
                    doOnComplete(true)
                } else {
                    isFetching.postValue(false)
                    doOnComplete(false)
                }
            }

            override fun onFailure(call: Call<Currency?>, t: Throwable) {
                isFetching.postValue(false)
                doOnComplete(false)
            }
        })
    }

    fun getExchangeRatesFromPreferences(): Currency? {
        loadBundledExchangeRatesIfNeeded()
        return if (
            preferenceRates.getString("_base", null) == null ||
            preferenceRates.getString("_date", null) == null
        ) {
            null
        } else {
            Currency(
                true,
                preferenceRates.getString("_base", null)!!,
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(
                    preferenceRates.getString("_date", null)!!
                ),
                preferenceRates.all.entries
                    .filter { !it.key.startsWith("_") }
                    .sortedBy { it.key }
                    .map { Rate(it.key, it.value as Float) }
                    .toList()
            )
        }
    }
}
