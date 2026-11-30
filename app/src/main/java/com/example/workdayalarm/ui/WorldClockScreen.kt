package com.example.workdayalarm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// 数据类：代表一个城市
data class CityTime(val name: String, val zoneId: String)

@Composable
fun WorldClockScreen() {
    // 每秒更新一次时间
    var currentTime by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = ZonedDateTime.now()
            delay(1000L)
        }
    }

    val localZone = ZoneId.systemDefault()
    
    // 定义要展示的城市
    val cities = listOf(
        CityTime("北京", "Asia/Shanghai"),
        CityTime("伦敦", "Europe/London"),
        CityTime("悉尼", "Australia/Sydney"),
        CityTime("纽约", "America/New_York"),
        CityTime("东京", "Asia/Tokyo")
    )

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF2F2F7)).padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        // 顶部大时钟区域
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
            val dateFormatter = DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)
            
            Text(
                text = currentTime.format(timeFormatter),
                fontSize = 64.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFF007AFF) // 经典的蓝色
            )
            Text(
                text = "中国标准时间 | ${currentTime.format(dateFormatter)}",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // 城市列表
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(cities) { city ->
                val targetZone = ZoneId.of(city.zoneId)
                val targetTime = currentTime.withZoneSameInstant(targetZone)
                
                // 计算时差
                val localOffset = localZone.rules.getOffset(Instant.now()).totalSeconds
                val targetOffset = targetZone.rules.getOffset(Instant.now()).totalSeconds
                val diffHours = (targetOffset - localOffset) / 3600
                val diffText = when {
                    diffHours == 0 -> "今天, 同一时间"
                    diffHours > 0 -> "今天, 早 $diffHours 小时"
                    else -> "今天, 晚 ${-diffHours} 小时"
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = city.name, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                            Text(text = diffText, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                        }
                        Text(
                            text = targetTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}
