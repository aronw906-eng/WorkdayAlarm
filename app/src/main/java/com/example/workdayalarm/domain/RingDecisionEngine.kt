package com.example.workdayalarm.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime

object RingDecisionEngine {

    fun shouldRing(
        date: LocalDate,
        alarm: AlarmConfig,
        calendarDay: CalendarDay?,
        override: CalendarOverride?
    ): Boolean {
        override?.let { return it.shouldRing }
        
        // 如果是单次闹钟，只要它没被系统关掉，到时间就响
        if (alarm.mode == AlarmMode.ONCE) return true

        val dayType = calendarDay?.dayType ?: defaultDayType(date)

        return when (dayType) {
            DayType.MAKEUP_WORKDAY -> alarm.ringOnMakeupDay
            DayType.HOLIDAY -> alarm.ringOnHoliday
            DayType.WEEKEND -> when (alarm.mode) {
                AlarmMode.EVERYDAY -> true
                AlarmMode.BIG_SMALL_WEEK -> BigSmallWeek.isWorkday(date, alarm.bigSmallAnchorDate)
                else -> false
            }
            DayType.WORKDAY -> when (alarm.mode) {
                AlarmMode.EVERYDAY -> true
                AlarmMode.STATUTORY_WORKDAY -> true
                AlarmMode.BIG_SMALL_WEEK -> true
                AlarmMode.CUSTOM_WEEKDAYS -> matchesWeekday(date, alarm.customWeekdaysMask)
                else -> false
            }
        }
    }

    suspend fun findNextRingTime(
        now: ZonedDateTime,
        alarm: AlarmConfig,
        calendarProvider: suspend (LocalDate) -> CalendarDay?,
        overrideProvider: suspend (LocalDate) -> CalendarOverride?,
        maxDays: Int = 370
    ): ZonedDateTime? {
        var date = now.toLocalDate()
        var candidate = date.atTime(alarm.hour, alarm.minute).atZone(now.zone)

        if (!candidate.isAfter(now)) {
            date = date.plusDays(1)
            candidate = date.atTime(alarm.hour, alarm.minute).atZone(now.zone)
        }

        repeat(maxDays) {
            if (shouldRing(date, alarm, calendarProvider(date), overrideProvider(date))) {
                return candidate
            }
            date = date.plusDays(1)
            candidate = date.atTime(alarm.hour, alarm.minute).atZone(now.zone)
        }
        return null
    }

    private fun defaultDayType(date: LocalDate): DayType =
        if (date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY) {
            DayType.WEEKEND
        } else {
            DayType.WORKDAY
        }

    private fun matchesWeekday(date: LocalDate, mask: Int): Boolean {
        val bit = date.dayOfWeek.value - 1
        return (mask shr bit) and 1 == 1
    }
}
