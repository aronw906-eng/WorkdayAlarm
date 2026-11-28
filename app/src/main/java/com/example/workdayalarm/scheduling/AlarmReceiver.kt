package com.example.workdayalarm.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.workdayalarm.data.AlarmRepository
import com.example.workdayalarm.domain.AlarmMode
import com.example.workdayalarm.service.AlarmRingService
import kotlinx.coroutines.*

class AlarmReceiver : BroadcastReceiver() {
    companion object { const val EXTRA_ALARM_ID = "alarm_id" }
    
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
        if (alarmId <= 0) return
        
        Toast.makeText(context, "闹钟触发了！正在启动服务...", Toast.LENGTH_LONG).show()

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = AlarmRepository(context)
                val alarm = repository.getAlarm(alarmId) ?: return@launch
                ContextCompat.startForegroundService(context, Intent(context, AlarmRingService::class.java).apply { putExtra(EXTRA_ALARM_ID, alarmId) })
                
                // 如果是单次闹钟，响过之后自动禁用
                if (alarm.mode == AlarmMode.ONCE) {
                    repository.save(alarm.copy(enabled = false))
                } else {
                    // 其他模式重新注册下一次
                    AlarmScheduler.schedule(context, alarm, repository)
                }
            } finally { pendingResult.finish() }
        }
    }
}
