package com.example.workdayalarm

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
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
                val context = LocalContext.current
                var selectedTab by remember { mutableIntStateOf(0) }
                val vm: AlarmViewModel = viewModel(factory = AlarmViewModel.factory(applicationContext, repository))
                
                // 👇 权限检查逻辑 👇
                var showPermissionDialog by remember { mutableStateOf(false) }
                var permissionMessage by remember { mutableStateOf("") }
                var permissionAction by remember { mutableStateOf<() -> Unit>({}) }

                // 通知权限请求器 (Android 13+)
                val notificationLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { _ -> }

                LaunchedEffect(Unit) {
                    // 1. 检查通知权限
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            showPermissionDialog = true
                            permissionMessage = "为了确保闹钟能准时提醒你，请允许我们发送通知。"
                            permissionAction = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                            return@LaunchedEffect
                        }
                    }

                    // 2. 检查精确闹钟权限 (Android 12+)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val alarmManager = context.getSystemService(AlarmManager::class.java)
                        if (!alarmManager.canScheduleExactAlarms()) {
                            showPermissionDialog = true
                            permissionMessage = "你的手机限制了后台闹钟！请允许“闹钟和提醒”权限，否则闹钟会延迟或不响。"
                            permissionAction = {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                            return@LaunchedEffect
                        }
                    }

                    // 3. 检查电池优化 (防止被系统杀后台)
                    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                    if (!powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
                        showPermissionDialog = true
                        permissionMessage = "为了防止系统在夜间杀掉闹钟，建议将电池策略设为“无限制”。"
                        permissionAction = {
                            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            context.startActivity(intent)
                        }
                    }
                }

                // 👇 弹窗 UI 👇
                if (showPermissionDialog) {
                    AlertDialog(
                        onDismissRequest = { showPermissionDialog = false },
                        title = { Text("需要你的授权") },
                        text = { Text(permissionMessage) },
                        confirmButton = {
                            Button(onClick = {
                                permissionAction()
                                showPermissionDialog = false
                            }) {
                                Text("去开启")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showPermissionDialog = false }) {
                                Text("暂不开启")
                            }
                        }
                    )
                }

                // 底部导航栏和页面切换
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
                    if (selectedTab == 0) {
                        AlarmListScreen(viewModel = vm, modifier = Modifier.padding(padding))
                    } else {
                        WorldClockScreen(modifier = Modifier.padding(padding))
                    }
                }
            }
        }
    }
}
