package com.example.workdayalarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workdayalarm.ui.AlarmListScreen
import com.example.workdayalarm.ui.AlarmViewModel
import com.example.workdayalarm.ui.WorldClockScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as AlarmApp).repository

        setContent {
            MaterialTheme {
                var selectedTab by remember { mutableIntStateOf(0) }
                val vm: AlarmViewModel = viewModel(factory = AlarmViewModel.factory(applicationContext, repository))

                Scaffold(
                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Alarm, contentDescription = "闹钟") },
                                label = { Text("闹钟") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF007AFF),
                                    selectedTextColor = Color(0xFF007AFF),
                                    indicatorColor = Color(0xFFE5F0FF)
                                )
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.Language, contentDescription = "世界时钟") },
                                label = { Text("世界时钟") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF007AFF),
                                    selectedTextColor = Color(0xFF007AFF),
                                    indicatorColor = Color(0xFFE5F0FF)
                                )
                            )
                        }
                    }
                ) { padding ->
                    // 根据选中的 Tab 切换页面
                    if (selectedTab == 0) {
                        // 给原本的列表页面加上底部的 padding，防止被导航栏遮挡
                        AlarmListScreen(viewModel = vm, modifier = Modifier.padding(padding))
                    } else {
                        WorldClockScreen(modifier = Modifier.padding(padding))
                    }
                }
            }
        }
    }
}
