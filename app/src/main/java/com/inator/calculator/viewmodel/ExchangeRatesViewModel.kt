package com.inator.calculator.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.inator.calculator.model.Currency
import com.inator.calculator.repository.Data

class ExchangeRatesViewModel(application: Application) : AndroidViewModel(application) {
    private val currencyLiveData: MutableLiveData<Currency> = MutableLiveData<Currency>()

    // true, wenn der letzte Abrufversuch fehlgeschlagen ist (z. B. keine Verbindung).
    // Dient der UI, um auf veraltete/gecachte Kurse hinzuweisen.
    private val lastFetchFailed: MutableLiveData<Boolean> = MutableLiveData(false)

    fun getExchangeRates(context: Context): LiveData<Currency> {
        currencyLiveData.value = Data.getInstance(context).getExchangeRatesFromPreferences()
        return currencyLiveData
    }

    fun getLastFetchFailed(): LiveData<Boolean> {
        return lastFetchFailed
    }

    fun isFetching(context: Context): LiveData<Boolean> {
        return Data.getInstance(context).getIsFetching()
    }

    fun fetchExchangeRates(context: Context) {
        Data.getInstance(context).fetchExchangeRates { success ->
            lastFetchFailed.postValue(!success)
            if (success) getExchangeRates(context)
        }
    }
}
