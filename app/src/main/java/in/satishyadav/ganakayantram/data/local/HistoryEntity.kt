package `in`.satishyadav.ganakayantram.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val expression: String,
    val result: String,
    val modeTag: String,
    val timestamp: Long
)
