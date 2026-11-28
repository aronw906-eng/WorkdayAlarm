package com.example.workdayalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs

@Composable
fun AlarmEditScreen(
    initial: AlarmConfig?,
    onDismiss: () -> Unit,
    onSave: (AlarmConfig) -> Unit
) {
    var hour by remember { mutableIntStateOf(initial?.hour ?: 7) }
    var minute by remember { mutableIntStateOf(initial?.minute ?: 30) }
    var mode by remember { mutableStateOf(initial?.mode ?: AlarmMode.ONCE) }
    var customMask by remember { mutableIntStateOf(initial?.customWeekdaysMask ?: 0) }
    var label by remember { mutableStateOf(initial?.label ?: "") } // 👈 备注状态

    val now = LocalDate.now()
    val thisSaturday = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
    
    val initialIsSmallWeek = remember(initial) {
        if (initial?.bigSmallAnchorDate != null) {
            val anchorMon = initial.bigSmallAnchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val currentMon = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val weeks = ChronoUnit.WEEKS.between(anchorMon, currentMon)
            weeks % 2 == 0L
        } else {
            true
        }
    }
    var isSmallWeek by remember { mutableStateOf(initialIsSmallWeek) }

    // ... (倒计时文本保持原样不动) ...
    val countdownText = remember(hour, minute, mode, customMask, isSmallWeek) {
        val currentNow = LocalDateTime.now()
        var tempDate = currentNow.toLocalDate()
        var found = false
        var count = 0
        var targetDate = tempDate

        while (!found && count < 370) {
            val candidateTime = tempDate.atTime(hour, minute)
            if (candidateTime.isAfter(currentNow)) {
                val isWeekend = tempDate.dayOfWeek == DayOfWeek.SATURDAY || tempDate.dayOfWeek == DayOfWeek.SUNDAY
                val ringToday = when (mode) {
                    AlarmMode.ONCE, AlarmMode.EVERYDAY -> true
                    AlarmMode.STATUTORY_WORKDAY -> !isWeekend
                    AlarmMode.BIG_SMALL_WEEK -> {
                        if (tempDate.dayOfWeek == DayOfWeek.SUNDAY) false
                        else if (tempDate.dayOfWeek == DayOfWeek.SATURDAY) {
                            val targetMon = tempDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                            val currentMon = currentNow.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                            val weeks = ChronoUnit.WEEKS.between(currentMon, targetMon)
                            val targetIsSmall = if (weeks % 2 == 0L) isSmallWeek else !isSmallWeek
                            targetIsSmall
                        } else true
                    }
                    AlarmMode.CUSTOM_WEEKDAYS -> (customMask shr (tempDate.dayOfWeek.value - 1)) and 1 == 1
                }
                if (ringToday) {
                    found = true
                    targetDate = tempDate
                    break
                }
            }
            tempDate = tempDate.plusDays(1)
            count++
        }

        val targetTime = targetDate.atTime(hour, minute)
        val minutes = Duration.between(currentNow, targetTime).toMinutes()
        val hours = minutes / 60
        val mins = minutes % 60
        when {
            hours >= 24 -> "距离下次响铃还有 ${hours / 24} 天 ${hours % 24} 小时"
            hours > 0 -> "距离下次响铃还有 $hours 小时 $mins 分钟"
            else -> "距离下次响铃还有 $mins 分钟"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            color = Color(0xFFF2F2F7)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 顶部栏
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", fontSize = 17.sp, color = Color(0xFF007AFF))
                    }
                    Text(
                        text = if (initial == null) "新建闹钟" else "编辑闹钟",
                        fontSize = 18.sp, fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        val anchorDate = if (mode == AlarmMode.BIG_SMALL_WEEK) {
                            if (isSmallWeek) thisSaturday else thisSaturday.plusWeeks(1)
                        } else null

                        onSave(
                            (initial ?: AlarmConfig(hour = 0, minute = 0)).copy(
                                hour = hour, minute = minute, mode = mode,
                                customWeekdaysMask = customMask,
                                bigSmallAnchorDate = anchorDate,
                                label = label // 👈 保存备注
                            )
                        )
                    }) {
                        Text("完成", fontSize = 17.sp, color = Color(0xFF007AFF), fontWeight = FontWeight.Bold)
                    }
                }

                // 倒计时
                Text(
                    text = countdownText,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    textAlign = TextAlign.Center,
                    color = Color.Gray, fontSize = 14.sp
                )

                // 主体滑动区
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // 核心滚轮区
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                            .background(Color.White, shape = RoundedCornerShape(16.dp)).height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(60.dp)
                                .background(Color(0xFFF7F7F7), shape = RoundedCornerShape(12.dp))
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(60.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                            HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WheelNumberPicker(range = 0..23, initialValue = hour, modifier = Modifier.width(100.dp), onValueChange = { hour = it })
                            WheelNumberPicker(range = 0..59, initialValue = minute, modifier = Modifier.width(100.dp), onValueChange = { minute = it })
                        }
                    }

                    // 模式选择
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf(
                            AlarmMode.ONCE to "仅响一次",
                            AlarmMode.EVERYDAY to "每天响铃",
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

                    // 大小周 / 自定义 专属选项区
                    if (mode == AlarmMode.CUSTOM_WEEKDAYS) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val days = listOf("一", "二", "三", "四", "五", "六", "日")
                            days.forEachIndexed { index, day ->
                                val isSelected = (customMask shr index) and 1 == 1
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(if (isSelected) Color(0xFF007AFF) else Color.White, shape = CircleShape)
                                        .clickable {
                                            customMask = if (isSelected) customMask and (1 shl index).inv() else customMask or (1 shl index)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = day, color = if (isSelected) Color.White else Color.Black, fontSize = 13.sp)
                                }
                            }
                        }
                    } else if (mode == AlarmMode.BIG_SMALL_WEEK) {
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = !isSmallWeek,
                                    onClick = { isSmallWeek = false },
                                    label = { Text("本周大周", fontSize = 13.sp) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF007AFF), selectedLabelColor = Color.White, containerColor = Color.White, labelColor = Color.Black),
                                    border = null
                                )
                                FilterChip(
                                    selected = isSmallWeek,
                                    onClick = { isSmallWeek = true },
                                    label = { Text("本周小周", fontSize = 13.sp) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF007AFF), selectedLabelColor = Color.White, containerColor = Color.White, labelColor = Color.Black),
                                    border = null
                                )
                            }
                            Text(
                                text = if (isSmallWeek) "提示：本周六上班（单休），下周六休息（双休）" else "提示：本周六休息（双休），下周六上班（单休）",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(36.dp))
                    }

                    // 底部设置列表
                    Column(
                        modifier = Modifier.padding(16.dp)
                            .background(Color.White, shape = RoundedCornerShape(16.dp))
                    ) {
                        // 👇 把静态文字换成了真实的 OutlinedTextField 输入框
                        OutlinedTextField(
                            value = label,
                            onValueChange = { label = it },
                            label = { Text("闹钟备注") },
                            placeholder = { Text("请输入备注（如：起床上班）") },
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            singleLine = true
                        )
                        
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
}

@Composable
fun SettingItem(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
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

// ... WheelNumberPicker 保持不变 ...
@Composable
fun WheelNumberPicker(
    range: IntRange,
    initialValue: Int,
    modifier: Modifier = Modifier,
    onValueChange: (Int) -> Unit
) {
    val list = range.toList()
    val initialIndex = list.indexOf(initialValue).coerceAtLeast(0)
    
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex + 1)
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
            
            val realIndex = (closestItem?.index ?: 1) - 1
            realIndex.coerceIn(0, list.size - 1)
        }
    }

    LaunchedEffect(selectedIndex) {
        onValueChange(list[selectedIndex])
    }

    LazyColumn(
        state = listState,
        flingBehavior = snapBehavior,
        modifier = modifier.height(180.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item { Spacer(modifier = Modifier.height(60.dp)) }
        
        items(count = list.size) { index ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier.height(60.dp).fillMaxWidth(),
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
        
        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}
