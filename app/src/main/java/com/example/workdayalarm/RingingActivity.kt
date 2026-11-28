package com.example.workdayalarm
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workdayalarm.service.AlarmRingService
class RingingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("闂归挓", style = MaterialTheme.typography.headlineLarge)
                        Button(onClick = { stopService(android.content.Intent(this@RingingActivity, AlarmRingService::class.java)); finish() }, modifier = Modifier.padding(top = 32.dp)) { Text("鍏抽棴") }
                    }
                }
            }
        }
    }
}