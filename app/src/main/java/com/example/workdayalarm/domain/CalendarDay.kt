package com.example.workdayalarm.domain
import java.time.LocalDate
enum class DayType(val code: Int) { WORKDAY(0), HOLIDAY(1), WEEKEND(2), MAKEUP_WORKDAY(3) }
data class CalendarDay(val date: LocalDate, val dayType: DayType, val holidayName: String? = null)
data class CalendarOverride(val date: LocalDate, val shouldRing: Boolean, val reason: String? = null)