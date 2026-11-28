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
import java.time.DayOfWeek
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
            
            for (alarm in enabledAlarms) {
                var tempDate = now.toLocalDate()
                var found = false
                var count = 0
                
                while (!found && count < 370) {
                    val candidateTime = tempDate.atTime(alarm.hour, alarm.minute)
                    if (candidateTime.isAfter(now)) {
                        val isWeekend = tempDate.dayOfWeek == DayOfWeek.SATURDAY || tempDate.dayOfWeek == DayOfWeek.SUNDAY
                        val ringToday = when (alarm.mode) {
                            AlarmMode.ONCE, AlarmMode.EVERYDAY -> true
                            AlarmMode.STATUTORY_WORKDAY -> !isWeekend
                            AlarmMode.BIG_SMALL_WEEK -> !isWeekend || (tempDate.dayOfWeek == DayOfWeek.SATURDAY)
                            AlarmMode.CUSTOM_WEEKDAYS -> (alarm.customWeekdaysMask shr (tempDate.dayOfWeek.value - 1)) and 1 == 1
                        }
                        if (ringToday) {
                            found = true
                            val minutes = Duration.between(now, candidateTime).toMinutes()
                            if (minutes < minMinutes) {
                                minMinutes = minutes
                            }
                            break
                        }
                    }
                    tempDate = tempDate.plusDays(1)
                    count++
                }
            }
            
            if (minMinutes == Long.MAX_VALUE) {
                "当前无开启的闹钟"
            } else {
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
                                
                                // 👇 如果有备注，优先显示备注；没有备注则显示模式
                                if (alarm.label.isNotBlank()) {
                                    Text(
                                        text = alarm.label,
                                        fontSize = 14.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                }
                                Text(
                                    text = when (alarm.mode) {
                                        AlarmMode.ONCE -> "仅响一次"
                                        AlarmMode.EVERYDAY -> "每天"
                                        AlarmMode.STATUTORY_WORKDAY -> "法定工作日"
                                        AlarmMode.BIG_SMALL_WEEK -> "大小周"
                                        AlarmMode.CUSTOM_WEEKDAYS -> "自定义星期"
                                    },
                                    fontSize = 12.sp,
                                    color = Color.Gray.copy(alpha = 0.7f)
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
