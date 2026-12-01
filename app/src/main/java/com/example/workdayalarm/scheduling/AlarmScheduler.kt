package com.example.workdayalarm.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import com.example.workdayalarm.data.AlarmRepository
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.RingDecisionEngine
import java.time.ZonedDateTime

object AlarmScheduler {

    suspend fun rescheduleAll(context: Context, repository: AlarmRepository) {
        repository.getEnabledAlarms().forEach { schedule(context, it, repository) }
    }

    suspend fun schedule(context: Context, alarm: AlarmConfig, repository: AlarmRepository) {
        // 👇 新增：如果闹钟是关闭状态，立刻取消已经注册的底层闹钟
        if (!alarm.enabled) {
            cancel(context, alarm.id)
            return
        }

        val alarmManager = context.getSystemService(AlarmManager::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !alarmManager.canScheduleExactAlarms()
        ) {
            Toast.makeText(context, "失败：缺少精确闹钟权限！", Toast.LENGTH_LONG).show()
            return
        }

        val next = RingDecisionEngine.findNextRingTime(
            now = ZonedDateTime.now(),
            alarm = alarm,
            calendarProvider = { date -> repository.getCalendarDay(date) },
            overrideProvider = { date -> repository.getOverride(date) }
        ) ?: run {
            return
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarm.id)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            alarm.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setAlarmClock(
            AlarmManager.AlarmClockInfo(next.toInstant().toEpochMilli(), pending),
            pending
        )
    }

    // 👇 新增：取消底层闹钟的方法
    fun cancel(context: Context, alarmId: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pending)
        pending.cancel()
    }
}
