package com.example.workdayalarm

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.workdayalarm.scheduling.AlarmReceiver
import com.example.workdayalarm.service.AlarmRingService
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class RingingActivity : ComponentActivity() {

    private val closeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 👇 核心：强行点亮屏幕并覆盖在锁屏之上
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        registerReceiver(closeReceiver, IntentFilter(AlarmReceiver.ACTION_CLOSE_RINGING), Context.RECEIVER_NOT_EXPORTED)

        setContent {
            MaterialTheme {
                val now = LocalDateTime.now()
                val timeText = now.format(DateTimeFormatter.ofPattern("HH:mm"))
                val dateText = now.format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA))
                
                // 调用新的 UI
                LockScreenAlarmUI(
                    timeText = timeText,
                    dateText = dateText,
                    onSnooze = {
                        // 模拟发送稍后广播
                        sendBroadcast(Intent(AlarmReceiver.ACTION_SNOOZE).apply {
                            setClass(this@RingingActivity, AlarmReceiver::class.java)
                            putExtra(AlarmReceiver.EXTRA_ALARM_ID, intent.getLongExtra(AlarmReceiver.EXTRA_ALARM_ID, -1L))
                        })
                        finish()
                    },
                    onDismiss = {
                        stopService(Intent(this@RingingActivity, AlarmRingService::class.java))
                        finish()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(closeReceiver)
    }
}

@Composable
fun LockScreenAlarmUI(timeText: String, dateText: String, onSnooze: () -> Unit, onDismiss: () -> Unit) {
    // 模拟截图里的蓝到橘渐变背景
    val gradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF7A9BD4), // 顶部浅蓝
            Color(0xFFD49B7A), // 中间过渡橘
            Color(0xFFE88A2E)  // 底部橘色
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))
        
        // 时间
        Text(
            text = timeText,
            fontSize = 90.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
        // 日期
        Text(
            text = dateText,
            fontSize = 20.sp,
            color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // 闹钟标签
        Text(
            text = "闹钟",
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
        
        // 稍后按钮
        Button(
            onClick = onSnooze,
            modifier = Modifier
                .padding(top = 24.dp)
                .width(200.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("5 分钟后提醒", fontSize = 18.sp, color = Color.White)
        }

        Spacer(modifier = Modifier.weight(1f))

        // 关闭按钮
        Button(
            onClick = onDismiss,
            modifier = Modifier
                .padding(bottom = 80.dp)
                .width(200.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("关闭", fontSize = 18.sp, color = Color.Black)
        }
    }
}
