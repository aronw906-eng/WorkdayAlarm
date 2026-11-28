package com.example.workdayalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.domain.AlarmMode
import kotlin.math.abs

@Composable
fun AlarmEditScreen(
    initial: AlarmConfig?,
    onDismiss: () -> Unit,
    onSave: (AlarmConfig) -> Unit
) {
    var hour by remember { mutableIntStateOf(initial?.hour ?: 7) }
    var minute by remember { mutableIntStateOf(initial?.minute ?: 30) }
    var mode by remember { mutableStateOf(initial?.mode ?: AlarmMode.EVERYDAY) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding() // 防止顶部被状态栏遮挡
                .navigationBarsPadding(),
            color = Color(0xFFF2F2F7)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 顶部栏
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", fontSize = 17.sp, color = Color(0xFF007AFF))
                    }
                    Text(
                        text = if (initial == null) "新建闹钟" else "编辑闹钟",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        onSave(
                            (initial ?: AlarmConfig(hour = 0, minute = 0)).copy(
                                hour = hour,
                                minute = minute,
                                mode = mode
                            )
                        )
                    }) {
                        Text("完成", fontSize = 17.sp, color = Color(0xFF007AFF), fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = "距离下次响铃还有 23 小时 59 分钟",
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    textAlign = TextAlign.Center,
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                // 核心滚轮区域
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color.White, shape = RoundedCornerShape(16.dp))
                        .height(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // 1. 中间选中的浅灰背景框
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(60.dp)
                            .background(Color(0xFFF7F7F7), shape = RoundedCornerShape(12.dp))
                    )

                    // 2. 上下两条极细的线
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                        HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                    }

                    // 3. 滚轮数字
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WheelNumberPicker(
                            range = 0..23,
                            initialValue = hour,
                            modifier = Modifier.width(100.dp),
                            onValueChange = { hour = it }
                        )
                        WheelNumberPicker(
                            range = 0..59,
                            initialValue = minute,
                            modifier = Modifier.width(100.dp),
                            onValueChange = { minute = it }
                        )
                    }
                }

                // 模式选择（加上了水平滑动，防止小屏幕挤爆）
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val modes = listOf(
                        AlarmMode.EVERYDAY to "每天",
                        AlarmMode.STATUTORY_WORKDAY to "法定工作日",
                        AlarmMode.BIG_SMALL_WEEK to "大小周",
                        AlarmMode.CUSTOM_WEEKDAYS to "自定义"
                    )
                    modes.forEach { (m, label) ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(label, fontSize = 14.sp) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF007AFF),
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFE5E5EA),
                                labelColor = Color.Black
                            ),
                            border = null
                        )
                    }
                }

                // 底部设置列表
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color.White, shape = RoundedCornerShape(16.dp))
                ) {
                    SettingItem(title = "闹钟名称", subtitle = "闹钟")
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF2F2F7))
                    SettingItem(title = "铃声", subtitle = "默认铃声")
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF2F2F7))
                    SettingItem(title = "振动", subtitle = "默认振动")
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF2F2F7))
                    SettingItem(title = "稍后提醒", subtitle = "响铃间隔 5 分钟")
                }
            }
        }
    }
}

@Composable
fun SettingItem(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = title, fontSize = 16.sp)
            Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        Text(text = ">", color = Color.LightGray)
    }
}

@Composable
fun WheelNumberPicker(
    range: IntRange,
    initialValue: Int,
    modifier: Modifier = Modifier,
    onValueChange: (Int) -> Unit
) {
    val list = range.toList()
    val initialIndex = list.indexOf(initialValue).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    
    val selectedIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) return@derivedStateOf initialIndex
            val center = layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset / 2
            val closestItem = visibleItems.minByOrNull { 
                abs((it.offset + it.size / 2) - center) 
            }
            closestItem?.index ?: initialIndex
        }
    }

    LaunchedEffect(selectedIndex) {
        onValueChange(list[selectedIndex])
    }

    // 精确让 60dp 的数字卡在正中间
    LazyColumn(
        state = listState,
        flingBehavior = snapBehavior,
        modifier = modifier.height(180.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(vertical = 60.dp)
    ) {
        items(count = list.size) { index ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .height(60.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "%02d".format(list[index]),
                    fontSize = if (isSelected) 32.sp else 24.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color.Black else Color.LightGray,
                    modifier = Modifier.alpha(if (isSelected) 1f else 0.6f)
                )
            }
        }
    }
}
