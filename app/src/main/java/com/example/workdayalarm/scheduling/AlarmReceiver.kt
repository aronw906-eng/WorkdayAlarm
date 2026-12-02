package com.example.workdayalarm.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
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
        // 👇 新增：一个用来通知界面关闭的广播动作
        const val ACTION_CLOSE_RINGING = "com.example.workdayalarm.CLOSE_RINGING"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        if (alarmId <= 0) return

        // 👇 1. 处理通知栏上的“关闭”按钮
        if (intent.action == ACTION_DISMISS) {
            context.stopService(Intent(context, AlarmRingService::class.java))
            // 发送广播，通知全屏界面关闭
            context.sendBroadcast(Intent(ACTION_CLOSE_RINGING))
            return
        }

        // 👇 2. 处理通知栏上的“稍后”按钮
        if (intent.action == ACTION_SNOOZE) {
            context.stopService(Intent(context, AlarmRingService::class.java))
            // 发送广播，通知全屏界面关闭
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
            return
        }

        // 👇 3. 正常闹钟触发逻辑
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = AlarmRepository(context)
                val alarm = repository.getAlarm(alarmId) ?: return@launch
                if (!alarm.enabled) return@launch

                ContextCompat.startForegroundService(context, Intent(context, AlarmRingService::class.java).apply { putExtra(EXTRA_ALARM_ID, alarmId) })
                
                if (alarm.mode == AlarmMode.ONCE) {
                    repository.save(alarm.copy(enabled = false))
                } else {
                    AlarmScheduler.schedule(context, alarm, repository)
                }
            } finally { pendingResult.finish() }
        }
    }
}
