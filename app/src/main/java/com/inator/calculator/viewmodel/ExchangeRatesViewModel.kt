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

    private val fetchResult: MutableLiveData<Boolean?> = MutableLiveData(null)

    fun getExchangeRates(context: Context): LiveData<Currency> {
        currencyLiveData.value = Data.getInstance(context).getExchangeRatesFromPreferences()
        return currencyLiveData
    }

    fun getFetchResult(): LiveData<Boolean?> = fetchResult

    fun isFetching(context: Context): LiveData<Boolean> {
        return Data.getInstance(context).getIsFetching()
    }

    fun fetchExchangeRates(context: Context) {
        fetchResult.value = null
        Data.getInstance(context).fetchExchangeRates { success ->
            fetchResult.postValue(success)
            if (success) getExchangeRates(context)
        }
    }
}
