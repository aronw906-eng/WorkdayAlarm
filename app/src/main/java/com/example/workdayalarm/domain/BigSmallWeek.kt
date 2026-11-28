package com.example.workdayalarm.domain
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
object BigSmallWeek {
    fun isWorkday(date: LocalDate, anchorDate: LocalDate?): Boolean {
        if (anchorDate == null) return false
        if (date.dayOfWeek != DayOfWeek.SATURDAY) return false
        val anchorMonday = anchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val targetMonday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weeks = ChronoUnit.WEEKS.between(anchorMonday, targetMonday)
        return weeks % 2 == 0L
    }
}