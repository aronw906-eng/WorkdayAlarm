package com.example.workdayalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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

@Composable
fun AlarmListScreen(viewModel: AlarmViewModel) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<AlarmConfig?>(null) }
    var showEdit by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFFF2F2F7), // 浅灰背景色
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editing = null
                    showEdit = true
                },
                containerColor = Color(0xFF007AFF), // 蓝色按钮
                contentColor = Color.White,
                shape = RoundedCornerShape(50), // 圆形
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加闹钟")
            }
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.Center // 底部居中
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // 顶部大标题
            Text(
                text = "闹钟",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 32.dp, bottom = 4.dp)
            )
            // 倒计时提示
            Text(
                text = "距离下次响铃还有 1 天 14 小时 55 分钟", // 当前静态展示，下一版可加计算逻辑
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(alarms, key = { it.id }) { alarm ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editing = alarm
                                showEdit = true
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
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
                            
                            // 隐藏的删除按钮（长按或者滑动删除更好，这里先用图标占位）
                            IconButton(onClick = { viewModel.delete(alarm) }) {
                                Icon(Icons.Default.Delete, contentDescription = "删除", tint = Color.LightGray)
                            }

                            // 开关
                            Switch(
                                checked = alarm.enabled,
                                onCheckedChange = { isChecked ->
                                    viewModel.save(alarm.copy(enabled = isChecked))
                                },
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
            onSave = {
                viewModel.save(it)
                showEdit = false
            }
        )
    }
}
