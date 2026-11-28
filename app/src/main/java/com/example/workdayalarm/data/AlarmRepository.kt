package com.example.workdayalarm.data
import android.content.Context
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.CalendarDay
import com.example.workdayalarm.domain.CalendarOverride
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
class AlarmRepository(context: Context) {
    private val db = AlarmDatabase.get(context)
    private val alarmDao = db.alarmDao()
    private val calendarDao = db.calendarDao()
    val alarms: Flow<List<AlarmConfig>> = alarmDao.observeAll().map { list -> list.map { it.toDomain() } }
    suspend fun getEnabledAlarms(): List<AlarmConfig> = alarmDao.getEnabled().map { it.toDomain() }
    suspend fun getAlarm(id: Long): AlarmConfig? = alarmDao.getById(id)?.toDomain()
    suspend fun save(alarm: AlarmConfig): Long = alarmDao.upsert(alarm.toEntity())
    suspend fun delete(alarm: AlarmConfig) = alarmDao.delete(alarm.toEntity())
    suspend fun getCalendarDay(date: LocalDate): CalendarDay? = calendarDao.getDay(date.toString())?.toDomain()
    suspend fun getOverride(date: LocalDate): CalendarOverride? = calendarDao.getOverride(date.toString())?.toDomain()
}