package com.example.workdayalarm
import android.app.Application
import com.example.workdayalarm.data.AlarmRepository
class AlarmApp : Application() { val repository by lazy { AlarmRepository(this) } }