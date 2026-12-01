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

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = AlarmRepository(context)
                val alarm = repository.getAlarm(alarmId) ?: return@launch
                
                // 👇 新增：如果查出来是关闭状态，就直接不响
                if (!alarm.enabled) return@launch

                ContextCompat.startForegroundService(context, Intent(context, AlarmRingService::class.java).apply { putExtra(EXTRA_ALARM_ID, alarmId) })
                
                if (alarm.mode == AlarmMode.ONCE) {
                    // 如果是单次，响完自动关，同时调用 ViewModel 的方法去取消（这里直接改数据库）
                    repository.save(alarm.copy(enabled = false))
                } else {
                    AlarmScheduler.schedule(context, alarm, repository)
                }
            } finally { pendingResult.finish() }
        }
    }
}
