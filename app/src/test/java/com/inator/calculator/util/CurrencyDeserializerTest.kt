package com.inator.calculator.util

import com.google.gson.GsonBuilder
import com.inator.calculator.model.Currency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class CurrencyDeserializerTest {

    @Test
    fun parsesFrankfurterLatestResponse() {
        val json = """
            {
              "amount": 1.0,
              "base": "EUR",
              "date": "2026-12-16",
              "rates": {
                "USD": 1.17,
                "GBP": 0.86
              }
            }
        """.trimIndent()
        val gson = GsonBuilder()
            .registerTypeAdapter(Currency::class.java, CurrencyDeserializer())
            .create()

        val currency = gson.fromJson(json, Currency::class.java)

        assertEquals("EUR", currency.base)
        assertNotNull(currency.date)
        assertEquals(2, currency.rates?.size)
        assertEquals("USD", currency.rates?.first { it.code == "USD" }?.code)
        assertEquals(1.17f, currency.rates?.first { it.code == "USD" }?.value ?: 0f, 0.0001f)
    }
}
