package com.example.workdayalarm.scheduling
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.workdayalarm.data.AlarmRepository
import kotlinx.coroutines.*
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_TIME_CHANGED && intent.action != Intent.ACTION_TIMEZONE_CHANGED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { AlarmScheduler.rescheduleAll(context, AlarmRepository(context)) } finally { pendingResult.finish() }
        }
    }
}