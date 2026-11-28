package com.example.workdayalarm.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.AlarmMode
import java.time.LocalDate

@Composable
fun AlarmEditScreen(
    initial: AlarmConfig?,
    onDismiss: () -> Unit,
    onSave: (AlarmConfig) -> Unit
) {
    var hour by remember { mutableStateOf(initial?.hour?.toString() ?: "7") }
    var minute by remember { mutableStateOf(initial?.minute?.toString() ?: "30") }
    var mode by remember { mutableStateOf(initial?.mode ?: AlarmMode.STATUTORY_WORKDAY) }
    var anchorDate by remember { mutableStateOf(initial?.bigSmallAnchorDate?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "添加闹钟" else "编辑闹钟") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { newText -> hour = newText.filter { it.isDigit() }.take(2) },
                        label = { Text("时") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { newText -> minute = newText.filter { it.isDigit() }.take(2) },
                        label = { Text("分") },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Text("重复模式")
                AlarmMode.entries.forEach { m ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = mode == m,
                            onClick = { mode = m }
                        )
                        // 👇 这里加了中文翻译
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
                val h = hour.toIntOrNull() ?: 7
                val m = minute.toIntOrNull() ?: 30
                val anchor = anchorDate.takeIf { it.isNotBlank() }
                    ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                onSave(
                    (initial ?: AlarmConfig(hour = 0, minute = 0)).copy(
                        hour = h.coerceIn(0, 23),
                        minute = m.coerceIn(0, 59),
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
}
