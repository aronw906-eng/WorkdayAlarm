package com.example.workdayalarm.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.AlarmMode
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmEditScreen(
    initial: AlarmConfig?,
    onDismiss: () -> Unit,
    onSave: (AlarmConfig) -> Unit
) {
    // 初始化时间状态
    val timeState = rememberTimePickerState(
        initialHour = initial?.hour ?: 7,
        initialMinute = initial?.minute ?: 30,
        is24Hour = true
    )
    
    var mode by remember { mutableStateOf(initial?.mode ?: AlarmMode.STATUTORY_WORKDAY) }
    var anchorDate by remember { mutableStateOf(initial?.bigSmallAnchorDate?.toString() ?: "") }
    var showTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "添加闹钟" else "编辑闹钟") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // 点击显示时间选择器
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTimePicker = true }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "%02d : %02d".format(timeState.hour, timeState.minute),
                        style = androidx.compose.material3.MaterialTheme.typography.displayMedium
                    )
                }

                Text("重复模式")
                AlarmMode.entries.forEach { m ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = mode == m,
                            onClick = { mode = m }
                        )
                        Text(
                            when (m) {
                                AlarmMode.EVERYDAY -> "每天"
                                AlarmMode.STATUTORY_WORKDAY -> "法定工作日（周末休）"
                                AlarmMode.BIG_SMALL_WEEK -> "大小周"
                                AlarmMode.CUSTOM_WEEKDAYS -> "自定义星期"
                            }
                        )
                    }
                }

                if (mode == AlarmMode.BIG_SMALL_WEEK) {
                    OutlinedTextField(
                        value = anchorDate,
                        onValueChange = { anchorDate = it },
                        label = { Text("输入一个小周的周六（如 2026-11-28）") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val anchor = anchorDate.takeIf { it.isNotBlank() }
                    ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                onSave(
                    (initial ?: AlarmConfig(hour = 0, minute = 0)).copy(
                        hour = timeState.hour,
                        minute = timeState.minute,
                        mode = mode,
                        bigSmallAnchorDate = anchor
                    )
                )
            }) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )

    // 弹出系统表盘选择器
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("确定") }
            },
            text = {
                TimePicker(state = timeState)
            }
        )
    }
}
