package com.example.workdayalarm.scheduling
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.workdayalarm.data.AlarmRepository
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.RingDecisionEngine
import java.time.ZonedDateTime
object AlarmScheduler {
    suspend fun rescheduleAll(context: Context, repository: AlarmRepository) { repository.getEnabledAlarms().forEach { schedule(context, it, repository) } }
    suspend fun schedule(context: Context, alarm: AlarmConfig, repository: AlarmRepository) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) return
        val next = RingDecisionEngine.findNextRingTime(ZonedDateTime.now(), alarm, { repository.getCalendarDay(it) }, { repository.getOverride(it) }) ?: return
        val intent = Intent(context, AlarmReceiver::class.java).apply { putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarm.id) }
        val pending = PendingIntent.getBroadcast(context, alarm.id.toInt(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(next.toInstant().toEpochMilli(), pending), pending)
    }
}