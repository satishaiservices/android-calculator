package `in`.satishyadav.ganakayantram.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import `in`.satishyadav.ganakayantram.data.local.AppDatabase
import `in`.satishyadav.ganakayantram.data.local.HistoryDao
import `in`.satishyadav.ganakayantram.data.local.HistoryEntity
import `in`.satishyadav.ganakayantram.data.repository.HistoryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoomHistoryQaTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: HistoryDao
    private lateinit var repository: HistoryRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.historyDao()
        repository = HistoryRepository(dao)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun inserting101Entries_enforces100EntryCapAndEvictsOldest() = runTest {
        for (i in 1..101) {
            dao.insertAndTrim(
                HistoryEntity(
                    expression = "$i + $i",
                    result = "${i * 2}",
                    modeTag = if (i % 2 == 0) "SCI" else "STD",
                    timestamp = 1_000_000L + i
                )
            )
        }

        val items = dao.observeLast100().first()
        assertEquals(100, items.size)
        // Newest entry (#101) is first
        assertEquals("101 + 101", items.first().expression)
        // Second-oldest (#2) is last; oldest (#1) was evicted
        assertEquals("2 + 2", items.last().expression)
        assertFalse(items.any { it.expression == "1 + 1" })
    }

    @Test
    fun repositoryDeleteAndClearAll_removeEntriesCleanly() = runTest {
        repository.record("1000 + 18%", "1180", "GST")
        repository.record("2 × 3", "6", "STD")

        val initial = repository.observeLast100().first()
        assertEquals(2, initial.size)

        repository.delete(initial.first().id)
        val afterDelete = repository.observeLast100().first()
        assertEquals(1, afterDelete.size)

        repository.clearAll()
        val afterClear = repository.observeLast100().first()
        assertTrue(afterClear.isEmpty())
    }
}
