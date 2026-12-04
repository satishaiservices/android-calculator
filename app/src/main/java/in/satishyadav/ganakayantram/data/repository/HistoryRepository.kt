package `in`.satishyadav.ganakayantram.data.repository

import `in`.satishyadav.ganakayantram.data.local.HistoryDao
import `in`.satishyadav.ganakayantram.data.local.HistoryEntity
import kotlinx.coroutines.flow.Flow

class HistoryRepository(
    private val dao: HistoryDao
) {
    fun observeLast100(): Flow<List<HistoryEntity>> = dao.observeLast100()

    suspend fun record(expression: String, result: String, modeTag: String) {
        dao.insertAndTrim(
            HistoryEntity(
                expression = expression,
                result = result,
                modeTag = modeTag,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
