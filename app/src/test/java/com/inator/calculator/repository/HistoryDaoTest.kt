package com.inator.calculator.repository

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.room.Room
import com.inator.calculator.model.History
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
// Robolectric 4.18.1 unterstützt Android 17 (API 37) mit Java 21.
@Config(sdk = [37])
class HistoryDaoTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: AppDatabase
    private lateinit var dao: HistoryDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            AppDatabase::class.java
        ).build()
        dao = database.getHistoryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertPersistsFieldsAndGeneratesId() = runBlocking {
        val entry = History("12 × 3", "36", "16.12.2026")

        val observed = observeHistory()
        try {
            dao.insert(entry)
            val stored = observed.last.single()
            assertTrue(stored.eid > 0)
            assertEquals("12 × 3", stored.expr)
            assertEquals("36", stored.answer)
            assertEquals("16.12.2026", stored.date)
        } finally {
            observed.close()
        }
    }

    @Test
    fun historyIsOrderedByInsertionId() = runBlocking {
        val observed = observeHistory()
        try {
            dao.insert(History("1 + 1", "2", "first"))
            dao.insert(History("2 + 2", "4", "second"))

            val entries = observed.last
            assertEquals(2, entries.size)
            assertTrue(entries[0].eid < entries[1].eid)
            assertEquals(listOf("1 + 1", "2 + 2"), entries.map { it.expr })
        } finally {
            observed.close()
        }
    }

    @Test
    fun deleteRemovesOnlyRequestedEntry() = runBlocking {
        dao.insert(History("1 + 1", "2", "first"))
        dao.insert(History("2 + 2", "4", "second"))

        val observed = observeHistory()
        try {
            val firstId = observed.last.first { it.expr == "1 + 1" }.eid
            val secondId = observed.last.first { it.expr == "2 + 2" }.eid
            assertTrue(firstId > 0)
            assertTrue(secondId > 0)

            dao.delete(firstId)
            assertEquals(listOf(secondId), observed.last.map { it.eid })
        } finally {
            observed.close()
        }
    }

    @Test
    fun deleteAllRemovesEveryEntry() = runBlocking {
        dao.insert(History("1 + 1", "2", "first"))
        dao.insert(History("2 + 2", "4", "second"))

        val observed = observeHistory()
        try {
            dao.deleteAll()
            assertTrue(observed.last.isEmpty())
        } finally {
            observed.close()
        }
    }

    private fun observeHistory(): ObservedHistory {
        val values = mutableListOf<List<History>>()
        val observer = Observer<List<History>> { values.add(it) }
        val liveData = dao.getHistory()
        liveData.observeForever(observer)
        return ObservedHistory(values) { liveData.removeObserver(observer) }
    }

    private class ObservedHistory(
        private val values: MutableList<List<History>>,
        private val remove: () -> Unit
    ) : AutoCloseable {
        val last: List<History>
            get() = values.last()

        override fun close() = remove()
    }
}
