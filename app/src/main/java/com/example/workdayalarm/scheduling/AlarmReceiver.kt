package com.example.workdayalarm.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.example.workdayalarm.data.AlarmRepository
import com.example.workdayalarm.domain.AlarmMode
import com.example.workdayalarm.service.AlarmRingService
import kotlinx.coroutines.*

class AlarmReceiver : BroadcastReceiver() {
    companion object { 
        const val EXTRA_ALARM_ID = "alarm_id" 
        const val ACTION_DISMISS = "ACTION_DISMISS"
        const val ACTION_SNOOZE = "ACTION_SNOOZE"
        const val ACTION_CLOSE_RINGING = "com.example.workdayalarm.CLOSE_RINGING"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        if (alarmId <= 0) return

        // 👇 核心加固：获取 CPU 唤醒锁，防止系统在后台把进程冻结
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "WorkdayAlarm::AlarmReceiverWakeLock"
        )
        wakeLock.acquire(10 * 1000L) // 保持唤醒 10 秒，足够拉起 Service

        // 处理通知栏上的“关闭”按钮
        if (intent.action == ACTION_DISMISS) {
            context.stopService(Intent(context, AlarmRingService::class.java))
            context.sendBroadcast(Intent(ACTION_CLOSE_RINGING))
            if (wakeLock.isHeld) wakeLock.release()
            return
        }

        // 处理通知栏上的“稍后”按钮
        if (intent.action == ACTION_SNOOZE) {
            context.stopService(Intent(context, AlarmRingService::class.java))
            context.sendBroadcast(Intent(ACTION_CLOSE_RINGING))
            
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra(EXTRA_ALARM_ID, alarmId)
            }
            val snoozePending = PendingIntent.getBroadcast(
                context, alarmId.toInt(), snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerTime = System.currentTimeMillis() + 5 * 60 * 1000
            alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerTime, snoozePending), snoozePending)
            if (wakeLock.isHeld) wakeLock.release()
            return
        }

        // 正常闹钟触发逻辑
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = AlarmRepository(context)
                val alarm = repository.getAlarm(alarmId) ?: return@launch
                
                // 如果查出来是关闭状态，直接不响
                if (!alarm.enabled) {
                    if (wakeLock.isHeld) wakeLock.release()
                    return@launch
                }

                // 强行启动前台服务播放音乐
                ContextCompat.startForegroundService(context, Intent(context, AlarmRingService::class.java).apply { putExtra(EXTRA_ALARM_ID, alarmId) })
                
                if (alarm.mode == AlarmMode.ONCE) {
                    repository.save(alarm.copy(enabled = false))
                } else {
                    AlarmScheduler.schedule(context, alarm, repository)
                }
            } finally { 
                pendingResult.finish() 
                if (wakeLock.isHeld) wakeLock.release()
            }
        }
    }
}
