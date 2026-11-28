package com.example.workdayalarm.data
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.workdayalarm.domain.CalendarDay
import com.example.workdayalarm.domain.DayType
import java.time.LocalDate
@Entity(tableName = "calendar_days")
data class CalendarDayEntity(@PrimaryKey val date: String, val dayType: Int, val holidayName: String? = null)
fun CalendarDayEntity.toDomain() = CalendarDay(LocalDate.parse(date), DayType.entries.first { it.code == dayType }, holidayName)