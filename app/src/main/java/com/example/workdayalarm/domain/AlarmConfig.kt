package com.example.workdayalarm.domain

import java.time.LocalDate

enum class AlarmMode {
    ONCE, EVERYDAY, STATUTORY_WORKDAY, BIG_SMALL_WEEK, CUSTOM_WEEKDAYS
}

data class AlarmConfig(
    val id: Long = 0L,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val mode: AlarmMode = AlarmMode.ONCE,
    val customWeekdaysMask: Int = 0,
    val bigSmallAnchorDate: LocalDate? = null,
    val ringOnMakeupDay: Boolean = true,
    val ringOnHoliday: Boolean = false,
    val label: String = "" // 👈 新增：备注名称
)
