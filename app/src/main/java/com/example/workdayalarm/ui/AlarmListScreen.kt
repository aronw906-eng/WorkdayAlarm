package com.example.workdayalarm.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.AlarmMode

@Composable
fun AlarmListScreen(viewModel: AlarmViewModel) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<AlarmConfig?>(null) }
    var showEdit by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editing = null
                showEdit = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "添加闹钟")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(alarms, key = { it.id }) { alarm ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable {
                            editing = alarm
                            showEdit = true
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "%02d:%02d".format(alarm.hour, alarm.minute),
                                style = MaterialTheme.typography.headlineMedium
                            )
                            // 把枚举翻译成纯中文
                            Text(
                                text = when (alarm.mode) {
                                    AlarmMode.EVERYDAY -> "每天"
                                    AlarmMode.STATUTORY_WORKDAY -> "法定工作日"
                                    AlarmMode.BIG_SMALL_WEEK -> "大小周"
                                    AlarmMode.CUSTOM_WEEKDAYS -> "自定义星期"
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        
                        // 用 TextButton 代替 IconButton，文字就不会挤在一起了
                        TextButton(onClick = {
                            editing = alarm
                            showEdit = true
                        }) {
                            Text("编辑")
                        }
                        
                        IconButton(onClick = { viewModel.delete(alarm) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除")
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
