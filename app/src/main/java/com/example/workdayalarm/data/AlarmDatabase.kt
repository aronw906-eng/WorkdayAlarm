package com.example.workdayalarm.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities = [AlarmEntity::class, CalendarDayEntity::class, CalendarOverrideEntity::class], version = 1, exportSchema = false)
abstract class AlarmDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun calendarDao(): CalendarDao
    companion object {
        @Volatile private var INSTANCE: AlarmDatabase? = null
        fun get(context: Context): AlarmDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AlarmDatabase::class.java, "workday_alarm.db").build().also { INSTANCE = it }
        }
    }
}