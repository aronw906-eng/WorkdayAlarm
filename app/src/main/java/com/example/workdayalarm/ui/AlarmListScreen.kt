package com.example.workdayalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.AlarmMode
import java.time.Duration
import java.time.LocalDateTime

@Composable
fun AlarmListScreen(viewModel: AlarmViewModel) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<AlarmConfig?>(null) }
    var showEdit by remember { mutableStateOf(false) }

    // 计算距离下一次响铃的真实时间
    val nextAlarmText = remember(alarms) {
        val enabledAlarms = alarms.filter { it.enabled }
        if (enabledAlarms.isEmpty()) {
            "当前无开启的闹钟"
        } else {
            val now = LocalDateTime.now()
            var minMinutes = Long.MAX_VALUE
            
            // 遍历所有开启的闹钟，找出距离现在最近的一个
            for (alarm in enabledAlarms) {
                var target = now.toLocalDate().atTime(alarm.hour, alarm.minute)
                if (!target.isAfter(now)) {
                    target = target.plusDays(1) // 如果今天的时间过了，就算明天的
                }
                val minutes = Duration.between(now, target).toMinutes()
                if (minutes < minMinutes) {
                    minMinutes = minutes
                }
            }
            
            // 格式化输出
            val days = minMinutes / (24 * 60)
            val hours = (minMinutes % (24 * 60)) / 60
            val mins = minMinutes % 60
            
            when {
                days > 0 -> "距离下次响铃还有 $days 天 $hours 小时 $mins 分钟"
                hours > 0 -> "距离下次响铃还有 $hours 小时 $mins 分钟"
                else -> "距离下次响铃还有 $mins 分钟"
            }
        }
    }

    Scaffold(
        containerColor = Color(0xFFF2F2F7),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editing = null; showEdit = true },
                containerColor = Color(0xFF007AFF),
                contentColor = Color.White,
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加闹钟")
            }
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.Center
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
        ) {
            Text(
                text = "闹钟",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 32.dp, bottom = 4.dp)
            )
            // 真实的倒计时展示
            Text(
                text = nextAlarmText,
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(alarms, key = { it.id }) { alarm ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { editing = alarm; showEdit = true },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "%02d:%02d".format(alarm.hour, alarm.minute),
                                    fontSize = 42.sp,
                                    color = if (alarm.enabled) Color.Black else Color.Gray.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.Normal
                                )
                                Text(
                                    text = when (alarm.mode) {
                                        AlarmMode.EVERYDAY -> "每天"
                                        AlarmMode.STATUTORY_WORKDAY -> "法定工作日 除节假日"
                                        AlarmMode.BIG_SMALL_WEEK -> "大小周"
                                        AlarmMode.CUSTOM_WEEKDAYS -> "自定义星期"
                                    },
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                            
                            IconButton(onClick = { viewModel.delete(alarm) }) {
                                Icon(Icons.Default.Delete, contentDescription = "删除", tint = Color.LightGray)
                            }

                            Switch(
                                checked = alarm.enabled,
                                onCheckedChange = { isChecked -> viewModel.save(alarm.copy(enabled = isChecked)) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF007AFF)
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEdit) {
        AlarmEditScreen(
            initial = editing,
            onDismiss = { showEdit = false },
            onSave = { viewModel.save(it); showEdit = false }
        )
    }
}
