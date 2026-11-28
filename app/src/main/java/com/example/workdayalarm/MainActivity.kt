package com.example.workdayalarm
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workdayalarm.ui.AlarmListScreen
import com.example.workdayalarm.ui.AlarmViewModel
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as AlarmApp).repository
        setContent {
            MaterialTheme {
                Surface {
                    val vm: AlarmViewModel = viewModel(factory = AlarmViewModel.factory(applicationContext, repository))
                    AlarmListScreen(viewModel = vm)
                }
            }
        }
    }
}