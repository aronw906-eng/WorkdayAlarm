package com.example.workdayalarm.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.workdayalarm.data.AlarmRepository
import com.example.workdayalarm.service.AlarmRingService
import kotlinx.coroutines.*

class AlarmReceiver : BroadcastReceiver() {
    companion object { const val EXTRA_ALARM_ID = "alarm_id" }
    
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        if (alarmId <= 0) return
        
        // 👇 到点时弹提示
        Toast.makeText(context, "闹钟触发了！正在启动服务...", Toast.LENGTH_LONG).show()

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = AlarmRepository(context)
                val alarm = repository.getAlarm(alarmId) ?: return@launch
                ContextCompat.startForegroundService(context, Intent(context, AlarmRingService::class.java).apply { putExtra(EXTRA_ALARM_ID, alarmId) })
                AlarmScheduler.schedule(context, alarm, repository)
            } finally { pendingResult.finish() }
        }
    }
}
