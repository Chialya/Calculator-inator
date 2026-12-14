package com.inator.calculator.repository

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.gson.GsonBuilder
import com.inator.calculator.model.Currency
import com.inator.calculator.model.JsonPlaceholderApi
import com.inator.calculator.model.Rate
import com.inator.calculator.util.CurrencyDeserializer
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

class Data(context: Context) {

    companion object {
        private var instance: Data? = null

        fun getInstance(context: Context): Data {
            if (instance == null) {
                synchronized(Data::class) {
                    instance = Data(context)
                }
            }
            return instance!!
        }
    }

    private val preferenceRates: SharedPreferences =
        context.getSharedPreferences("Exchange-Rates", MODE_PRIVATE)

    private var isFetching: MutableLiveData<Boolean> = MutableLiveData(false)

    private fun saveExchangeRates(currency: Currency) {
        preferenceRates.edit {
            clear()
            putString("_base", currency.base)
            putString(
                "_date",
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currency.date!!)
            )
            currency.rates?.forEach {
                putFloat(it.code, it.value)
            }
            // Die Basiswaehrung selbst liefert Frankfurter nicht in "rates" (ihr Kurs zu sich
            // selbst waere immer 1.0), deshalb fehlte sie bisher in der Auswahlliste (z. B. EUR,
            // da kein "base"-Parameter gesetzt ist und Frankfurter dann EUR als Basis nimmt).
            currency.base?.let { base -> putFloat(base, 1f) }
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
                // Vorher: response.body()!! ohne Pruefung -> Absturz bei Fehlerantwort oder leerem Body.
                val currency = response.body()
                if (response.isSuccessful && currency != null) {
                    saveExchangeRates(currency)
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
        return if (preferenceRates.getString(
                "_base",
                null
            ) == null || preferenceRates.getString("_date", null) == null
        )
            null
        else
            Currency(
                true,
                preferenceRates.getString("_base", null)!!,
                // Vorher: "yyyy-MM-DD" (DD = Tag im Jahr) statt "yyyy-MM-dd" (Tag im Monat) -> falsches Datum.
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(
                    preferenceRates.getString(
                        "_date",
                        null
                    )!!
                ),
                preferenceRates.all.entries
                    .filter { !it.key.startsWith("_") }
                    .sortedBy { it.key }
                    .map { Rate(it.key!!, (it.value as Float)) }
                    .toList()
            )
    }
}
