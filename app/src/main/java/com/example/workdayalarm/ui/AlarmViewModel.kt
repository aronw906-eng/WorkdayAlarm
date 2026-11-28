package com.example.workdayalarm.ui
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.workdayalarm.data.AlarmRepository
import com.example.workdayalarm.domain.AlarmConfig
import com.example.workdayalarm.scheduling.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class AlarmViewModel(private val appContext: Context, private val repository: AlarmRepository) : ViewModel() {
    val alarms = repository.alarms.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun save(alarm: AlarmConfig) {
        viewModelScope.launch {
            val id = repository.save(alarm)
            val saved = repository.getAlarm(if (alarm.id == 0L) id else alarm.id)
            saved?.let { AlarmScheduler.schedule(appContext, it, repository) }
        }
    }
    fun delete(alarm: AlarmConfig) { viewModelScope.launch { repository.delete(alarm) } }
    companion object {
        fun factory(appContext: Context, repository: AlarmRepository): ViewModelProvider.Factory = viewModelFactory { initializer { AlarmViewModel(appContext, repository) } }
    }
}