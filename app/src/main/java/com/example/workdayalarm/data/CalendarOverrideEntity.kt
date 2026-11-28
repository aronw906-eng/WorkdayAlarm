package com.example.workdayalarm.data
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.workdayalarm.domain.CalendarOverride
import java.time.LocalDate
@Entity(tableName = "calendar_overrides")
data class CalendarOverrideEntity(@PrimaryKey val date: String, val shouldRing: Boolean, val reason: String? = null)
fun CalendarOverrideEntity.toDomain() = CalendarOverride(LocalDate.parse(date), shouldRing, reason)