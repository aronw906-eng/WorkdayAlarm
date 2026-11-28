package com.example.workdayalarm.domain
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
class RingDecisionEngineTest {
    private val alarm = AlarmConfig(id = 1L, hour = 7, minute = 30, mode = AlarmMode.STATUTORY_WORKDAY, bigSmallAnchorDate = LocalDate.parse("2026-11-28"), ringOnMakeupDay = true, ringOnHoliday = false)
    @Test fun testWorkday() { val date = LocalDate.parse("2026-12-02"); assertTrue(RingDecisionEngine.shouldRing(date, alarm, CalendarDay(date, DayType.WORKDAY), null)) }
    @Test fun testHoliday() { val date = LocalDate.parse("2026-12-02"); assertFalse(RingDecisionEngine.shouldRing(date, alarm, CalendarDay(date, DayType.HOLIDAY), null)) }
    @Test fun testMakeupWorkday() { val date = LocalDate.parse("2026-11-28"); assertTrue(RingDecisionEngine.shouldRing(date, alarm, CalendarDay(date, DayType.MAKEUP_WORKDAY), null)) }
    @Test fun testBigSmallWeek() { val date = LocalDate.parse("2026-11-28"); assertTrue(RingDecisionEngine.shouldRing(date, alarm.copy(mode = AlarmMode.BIG_SMALL_WEEK), CalendarDay(date, DayType.WEEKEND), null)) }
    @Test fun testBigSmallWeekNext() { val date = LocalDate.parse("2026-12-05"); assertFalse(RingDecisionEngine.shouldRing(date, alarm.copy(mode = AlarmMode.BIG_SMALL_WEEK), CalendarDay(date, DayType.WEEKEND), null)) }
}