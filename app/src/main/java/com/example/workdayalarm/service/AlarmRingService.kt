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
    private var volumeJob: Job? = null // 👈 用于控制音量渐变的协程
    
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
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK) 
        }
        
        val fullScreenPending = PendingIntent.getActivity(
            this, alarmId.toInt(), fullScreenIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("闹钟响了")
            .setContentText("点击关闭")
            .setPriority(NotificationCompat.PRIORITY_MAX) 
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPending, true) 
            .setOngoing(true)
            .build()
            
        startForeground(NOTIFICATION_ID, notification)
        
        try {
            startActivity(fullScreenIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 设置音频属性为闹钟通道
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        player?.release()
        player = MediaPlayer().apply { 
            setAudioAttributes(audioAttributes)
            setDataSource(this@AlarmRingService, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
            isLooping = true
            setVolume(0.1f, 0.1f) // 👈 初始音量设为 10%
            prepare()
            start() 
        }
        
        // 👈 启动音量渐强逻辑
        startVolumeFadeIn()
        
        return START_NOT_STICKY
    }
    
    // 👈 核心逻辑：音量从 10% 逐渐增加到 100%
    private fun startVolumeFadeIn() {
        volumeJob?.cancel()
        volumeJob = CoroutineScope(Dispatchers.Main).launch {
            var currentVolume = 0.1f
            // 每 500 毫秒增加 5% 的音量，大概 9 秒后拉满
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
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
    
    override fun onDestroy() { 
        volumeJob?.cancel() // 👈 关闭服务时取消音量渐变
        player?.release()
        player = null
        super.onDestroy() 
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}
