package com.inator.calculator.repository

import android.content.Context
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [37])
class DataOfflineCacheTest {

    private lateinit var context: Context
    private lateinit var preferences: android.content.SharedPreferences

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        preferences = context.getSharedPreferences("Exchange-Rates", Context.MODE_PRIVATE)
        preferences.edit().clear().commit()
    }

    @After
    fun tearDown() {
        preferences.edit().clear().commit()
    }

    @Test
    fun emptyCacheIsInitializedFromBundledRatesWithoutUpdateTimestamp() {
        val currency = Data(context).getExchangeRatesFromPreferences()

        assertNotNull(currency)
        assertEquals("EUR", currency?.base)
        assertNotNull(currency?.date)
        assertTrue(currency?.rates?.any { it.code == "EUR" && it.value == 1f } == true)
        assertTrue(currency?.rates?.any { it.code == "USD" && it.value > 0f } == true)
        assertFalse(preferences.contains("_updated_at"))
    }

    @Test
    fun existingLocalCacheIsNotOverwrittenByBundledRates() {
        preferences.edit()
            .putString("_base", "USD")
            .putString("_date", "2026-12-01")
            .putFloat("USD", 1f)
            .putFloat("EUR", 0.9f)
            .putLong("_updated_at", 1_765_000_000_000L)
            .commit()

        val currency = Data(context).getExchangeRatesFromPreferences()

        assertNotNull(currency)
        assertEquals("USD", currency?.base)
        assertEquals(
            "2026-12-01",
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(currency?.date)
        )
        assertEquals(2, currency?.rates?.size)
        assertEquals(0.9f, currency?.rates?.first { it.code == "EUR" }?.value ?: 0f, 0f)
        assertEquals(1f, currency?.rates?.first { it.code == "USD" }?.value ?: 0f, 0f)
        assertEquals(1_765_000_000_000L, preferences.getLong("_updated_at", -1L))
    }

    @Test
    fun incompleteCacheIsReplacedByBundledRates() {
        preferences.edit()
            .putString("_base", "USD")
            .putFloat("USD", 1f)
            .putLong("_updated_at", 1_765_000_000_000L)
            .commit()

        val currency = Data(context).getExchangeRatesFromPreferences()

        assertNotNull(currency)
        assertEquals("EUR", currency?.base)
        assertTrue(currency?.rates?.any { it.code == "USD" && it.value > 0f } == true)
        assertFalse(preferences.contains("_updated_at"))
        assertNull(preferences.getString("_missing", null))
    }
}
