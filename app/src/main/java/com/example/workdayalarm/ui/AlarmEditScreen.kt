package com.example.workdayalarm.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.AlarmMode
import java.time.LocalDate
@Composable
fun AlarmEditScreen(initial: AlarmConfig?, onDismiss: () -> Unit, onSave: (AlarmConfig) -> Unit) {
    var hour by remember { mutableStateOf(initial?.hour?.toString() ?: "7") }
    var minute by remember { mutableStateOf(initial?.minute?.toString() ?: "30") }
    var mode by remember { mutableStateOf(initial?.mode ?: AlarmMode.STATUTORY_WORKDAY) }
    var anchorDate by remember { mutableStateOf(initial?.bigSmallAnchorDate?.toString() ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "娣诲姞" else "缂栬緫") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = hour, onValueChange = { hour = it.filter { c -> c.isDigit() }.take(2) }, label = { Text("鏃?) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = minute, onValueChange = { minute = it.filter { c -> c.isDigit() }.take(2) }, label = { Text("鍒?) }, modifier = Modifier.weight(1f))
                }
                Text("妯″紡")
                AlarmMode.entries.forEach { m ->
                    Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(selected = mode == m, onClick = { mode = m }); Text(m.name) }
                }
                if (mode == AlarmMode.BIG_SMALL_WEEK) {
                    OutlinedTextField(value = anchorDate, onValueChange = { anchorDate = it }, label = { Text("灏忓懆鍛ㄥ叚") }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave((initial ?: AlarmConfig(hour = 0, minute = 0)).copy(
                    hour = (hour.toIntOrNull() ?: 7).coerceIn(0, 23), minute = (minute.toIntOrNull() ?: 30).coerceIn(0, 59), mode = mode,
                    bigSmallAnchorDate = anchorDate.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
                ))
            }) { Text("淇濆瓨") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("鍙栨秷") } }
    )
}