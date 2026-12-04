package `in`.satishyadav.ganakayantram.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CalculationHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GanakayantramDatabase : RoomDatabase() {

    abstract fun calculationHistoryDao(): CalculationHistoryDao

    companion object {
        @Volatile
        private var instance: GanakayantramDatabase? = null

        fun getInstance(context: Context): GanakayantramDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GanakayantramDatabase::class.java,
                    "ganakayantram.db"
                ).build().also { instance = it }
            }
        }
    }
}
