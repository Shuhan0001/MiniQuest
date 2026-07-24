package com.miniquest.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.miniquest.app.model.Difficulty
import com.miniquest.app.model.PlayerStats
import com.miniquest.app.model.Quest
import com.miniquest.app.model.QuestType
class Converters {
    @TypeConverter
    fun fromQuestType(value: QuestType) = value.name
    @TypeConverter
    fun toQuestType(value: String) = QuestType.valueOf(value)

    @TypeConverter
    fun fromDifficulty(value: Difficulty) = value.name
    @TypeConverter
    fun toDifficulty(value: String) = Difficulty.valueOf(value)
}
@Database(entities = [Quest::class, PlayerStats::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questDao(): QuestDao
    abstract fun playerStatsDao(): PlayerStatsDao
    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "miniquest_database")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}