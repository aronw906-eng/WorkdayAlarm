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
import java.time.format.DateTimeFormatter

object AlarmScheduler {

    suspend fun rescheduleAll(context: Context, repository: AlarmRepository) {
        repository.getEnabledAlarms().forEach { schedule(context, it, repository) }
    }

    suspend fun schedule(
        context: Context,
        alarm: AlarmConfig,
        repository: AlarmRepository
    ) {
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
            Toast.makeText(context, "失败：找不到下次响铃时间", Toast.LENGTH_SHORT).show()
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
        
        // 👇 保存时弹窗告诉你算出的下次时间
        val formatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")
        Toast.makeText(context, "设置成功！下次：${next.format(formatter)}", Toast.LENGTH_LONG).show()
    }
}
