package `in`.satishyadav.ganakayantram.data.repository

import `in`.satishyadav.ganakayantram.data.local.CalculationHistoryDao
import `in`.satishyadav.ganakayantram.data.local.CalculationHistoryEntity
import kotlinx.coroutines.flow.Flow

class HistoryRepository(
    private val dao: CalculationHistoryDao
) {
    fun observeRecent(limit: Int = 50): Flow<List<CalculationHistoryEntity>> =
        dao.observeRecent(limit)

    suspend fun record(expression: String, result: String) {
        dao.insert(
            CalculationHistoryEntity(
                expression = expression,
                result = result,
                timestampEpochMs = System.currentTimeMillis()
            )
        )
        dao.trimToLatest(100)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
