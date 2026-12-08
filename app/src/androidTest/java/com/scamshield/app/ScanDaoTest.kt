package com.scamshield.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.scamshield.app.data.AppDatabase
import com.scamshield.app.data.ScanDao
import com.scamshield.app.data.ScanEntity
import com.scamshield.app.data.toEntity
import com.scamshield.app.data.toResult
import com.scamshield.app.detector.Highlight
import com.scamshield.app.detector.RiskLevel
import com.scamshield.app.detector.ScanResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScanDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ScanDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.scanDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun sample(text: String, createdAt: Long = System.currentTimeMillis()) = ScanEntity(
        text = text, score = 80, level = "HIGH", engine = "TEST",
        highlightsJson = "[]", reasonsText = "", createdAt = createdAt
    )

    @Test
    fun insertAndReadAll() {
        runBlocking {
            dao.insert(sample("first"))
            dao.insert(sample("second"))
            assertEquals(2, dao.getAll().first().size)
        }
    }

    @Test
    fun newestScanComesFirst() {
        runBlocking {
            dao.insert(sample("old", createdAt = 1000))
            dao.insert(sample("new", createdAt = 2000))
            assertEquals("new", dao.getAll().first().first().text)
        }
    }

    @Test
    fun updateNoteSavesTheNote() {
        runBlocking {
            val id = dao.insert(sample("hello"))
            dao.updateNote(id, "reported to bank")
            assertEquals("reported to bank", dao.getById(id).first()?.note)
        }
    }

    @Test
    fun deleteRemovesOnlyThatScan() {
        runBlocking {
            val keep = dao.insert(sample("keep"))
            val remove = dao.insert(sample("remove"))
            dao.delete(remove)
            assertNull(dao.getById(remove).first())
            assertEquals(keep, dao.getAll().first().single().id)
        }
    }

    @Test
    fun deleteAllEmptiesHistory() {
        runBlocking {
            dao.insert(sample("a"))
            dao.insert(sample("b"))
            dao.deleteAll()
            assertEquals(0, dao.getAll().first().size)
        }
    }

    @Test
    fun resultSurvivesSavingAndLoading() {
        val original = ScanResult(
            score = 70,
            level = RiskLevel.HIGH,
            highlights = listOf(Highlight(5, 8, "Asks for an OTP", "OTP")),
            reasons = listOf("Asks for an OTP"),
            engine = "TEST"
        )
        assertEquals(original, original.toEntity("Your OTP now").toResult())
    }
}