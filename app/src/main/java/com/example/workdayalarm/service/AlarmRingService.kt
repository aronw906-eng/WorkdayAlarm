package com.example.workdayalarm.service

import android.app.*
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.workdayalarm.RingingActivity
import com.example.workdayalarm.scheduling.AlarmReceiver
import kotlinx.coroutines.*

class AlarmRingService : Service() {
    private var player: MediaPlayer? = null
    private var volumeJob: Job? = null
    
    companion object { 
        private const val CHANNEL_ID = "alarm_ring_channel"
        private const val NOTIFICATION_ID = 1001 
    }
    
    override fun onCreate() { 
        super.onCreate()
        createChannel() 
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmId = intent?.getLongExtra(AlarmReceiver.EXTRA_ALARM_ID, -1L) ?: -1L
        
        val fullScreenIntent = Intent(this, RingingActivity::class.java).apply { 
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY) 
        }
        
        val fullScreenPending = PendingIntent.getActivity(
            this, alarmId.toInt(), fullScreenIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissPending = PendingIntent.getBroadcast(
            this, alarmId.toInt() + 100,
            Intent(this, AlarmReceiver::class.java).apply {
                action = AlarmReceiver.ACTION_DISMISS
                putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozePending = PendingIntent.getBroadcast(
            this, alarmId.toInt() + 200,
            Intent(this, AlarmReceiver::class.java).apply {
                action = AlarmReceiver.ACTION_SNOOZE
                putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("闹钟")
            .setContentText("时间到了，点击关闭")
            .setPriority(NotificationCompat.PRIORITY_MAX) 
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPending, true) // 关键：拉起全屏
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(0, "稍后 (5分钟)", snoozePending)
            .addAction(0, "关闭", dismissPending)
            .build()
            
        startForeground(NOTIFICATION_ID, notification)
        
        // 兜底强行拉起
        try {
            startActivity(fullScreenIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        player?.release()
        player = MediaPlayer().apply { 
            setAudioAttributes(audioAttributes)
            setDataSource(this@AlarmRingService, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
            isLooping = true
            setVolume(0.1f, 0.1f) 
            prepare()
            start() 
        }
        
        startVolumeFadeIn()
        return START_NOT_STICKY
    }
    
    private fun startVolumeFadeIn() {
        volumeJob?.cancel()
        volumeJob = CoroutineScope(Dispatchers.Main).launch {
            var currentVolume = 0.1f
            while (isActive && currentVolume < 1.0f) {
                delay(500) 
                currentVolume += 0.05f
                if (currentVolume > 1.0f) currentVolume = 1.0f
                player?.setVolume(currentVolume, currentVolume)
            }
        }
    }
    
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "闹钟响铃", NotificationManager.IMPORTANCE_HIGH).apply { 
                setSound(null, null)
                enableVibration(true) 
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC // 允许锁屏显示
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
    
    override fun onDestroy() { 
        volumeJob?.cancel() 
        player?.release()
        player = null
        super.onDestroy() 
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}
