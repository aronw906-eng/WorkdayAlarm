package com.example.workdayalarm.service

import android.app.*
import android.content.Intent
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.workdayalarm.RingingActivity
import com.example.workdayalarm.scheduling.AlarmReceiver

class AlarmRingService : Service() {
    private var player: MediaPlayer? = null
    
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
        
        // 必须使用 FLAG_IMMUTABLE，全屏意图优先级设高
        val fullScreenPending = PendingIntent.getActivity(
            this, alarmId.toInt(), fullScreenIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("闹钟响了")
            .setContentText("点击关闭")
            .setPriority(NotificationCompat.PRIORITY_MAX) // 必须 MAX
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPending, true) // 尝试拉起全屏
            .setOngoing(true)
            .build()
            
        startForeground(NOTIFICATION_ID, notification)
        
        // 尝试直接启动 Activity (部分系统上 setFullScreenIntent 无效，可以直接 startActivity 兜底)
        try {
            startActivity(fullScreenIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        player?.release()
        player = MediaPlayer().apply { 
            setDataSource(this@AlarmRingService, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
            isLooping = true
            prepare()
            start() 
        }
        return START_NOT_STICKY
    }
    
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "闹钟响铃", NotificationManager.IMPORTANCE_HIGH).apply { 
                setSound(null, null)
                enableVibration(true) 
                setBypassDnd(true) // 尝试绕过免打扰
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
    
    override fun onDestroy() { 
        player?.release()
        player = null
        super.onDestroy() 
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}
