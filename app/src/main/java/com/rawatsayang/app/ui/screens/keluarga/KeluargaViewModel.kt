package com.rawatsayang.app.ui.screens.keluarga

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rawatsayang.app.data.model.ActivityLog
import com.rawatsayang.app.data.model.ScheduleItem
import com.rawatsayang.app.data.model.VitalRecord
import com.rawatsayang.app.data.repository.RawatSayangRepository
import com.rawatsayang.app.domain.WeeklyEvaluation
import com.rawatsayang.app.domain.WeeklyHealthCompiler
import kotlinx.coroutines.launch

//Read Only
class KeluargaViewModel(private val repository: RawatSayangRepository) : ViewModel() {

    var latestVital by mutableStateOf<VitalRecord?>(null)
        private set
    var weekly by mutableStateOf<WeeklyEvaluation?>(null)
        private set
    var vitalCount by mutableStateOf(0)
        private set
    var latestSchedule by mutableStateOf<ScheduleItem?>(null)
        private set
    var recentActivities by mutableStateOf<List<ActivityLog>>(emptyList())
        private set

    fun load(lansiaId: String) {
        viewModelScope.launch {
            val vitals = repository.getVitals(lansiaId)
            vitalCount = vitals.size
            latestVital = vitals.lastOrNull()
            weekly = WeeklyHealthCompiler.compile(vitals.map { it.sistolik })
            latestSchedule = repository.getSchedules(lansiaId).lastOrNull()
            recentActivities = repository.getActivities(lansiaId).takeLast(5).asReversed()
        }
    }
}
