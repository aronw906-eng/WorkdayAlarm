package com.example.workdayalarm.data
import androidx.room.*
@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendar_days WHERE date = :date LIMIT 1") suspend fun getDay(date: String): CalendarDayEntity?
    @Query("SELECT * FROM calendar_overrides WHERE date = :date LIMIT 1") suspend fun getOverride(date: String): CalendarOverrideEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertDays(days: List<CalendarDayEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertOverride(override: CalendarOverrideEntity)
}