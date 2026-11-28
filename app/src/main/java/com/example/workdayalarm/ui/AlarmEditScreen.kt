package com.example.workdayalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF2F2F7)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 顶部导航栏
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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

                // 核心的滚轮区域
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color.White, shape = MaterialTheme.shapes.extraLarge)
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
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
                    
                    // 中间的横线指示器
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(60.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)
                    }
                }
            }
        }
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

    LazyColumn(
        state = listState,
        flingBehavior = snapBehavior,
        modifier = modifier.height(180.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(vertical = 60.dp)
    ) {
        // 使用 items(count) 避免导包问题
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
