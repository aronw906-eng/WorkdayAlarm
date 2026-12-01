package com.example.workdayalarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.workdayalarm.service.AlarmRingService
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class RingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
                RingingScreen(
                    timeText = currentTime,
                    onDismiss = {
                        stopService(android.content.Intent(this, AlarmRingService::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun RingingScreen(timeText: String, onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111111)), // 更深邃的纯黑背景
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = timeText,
            fontSize = 80.sp,
            fontWeight = FontWeight.Light,
            color = Color.White
        )
        Text(
            text = "闹钟",
            fontSize = 18.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp, bottom = 64.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // 这里的按钮只保留一个“关闭”，因为稍微改一下体验
            Button(
                onClick = onDismiss,
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333))
            ) {
                Icon(Icons.Default.Close, contentDescription = "关闭", tint = Color.White)
            }
        }
    }
}
