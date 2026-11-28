package com.example.workdayalarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.AlarmMode
import java.time.LocalDate

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean,
    val mode: String,
    val customWeekdaysMask: Int,
    val bigSmallAnchorDate: String?,
    val ringOnMakeupDay: Boolean,
    val ringOnHoliday: Boolean,
    val label: String = ""
)

// 👇 修复了漏掉的 label 映射
fun AlarmEntity.toDomain() = AlarmConfig(
    id, hour, minute, enabled, AlarmMode.valueOf(mode), customWeekdaysMask,
    bigSmallAnchorDate?.let { LocalDate.parse(it) }, ringOnMakeupDay, ringOnHoliday,
    label
)

fun AlarmConfig.toEntity() = AlarmEntity(
    id, hour, minute, enabled, mode.name, customWeekdaysMask,
    bigSmallAnchorDate?.toString(), ringOnMakeupDay, ringOnHoliday,
    label
)
