package com.example.workdayalarm.domain

import java.time.LocalDate

enum class AlarmMode {
    ONCE,                 // 仅响一次
    EVERYDAY,             // 每天响铃
    STATUTORY_WORKDAY,    // 工作日响铃
    BIG_SMALL_WEEK,       // 大小周
    CUSTOM_WEEKDAYS       // 自定义星期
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
    val ringOnHoliday: Boolean = false
)
