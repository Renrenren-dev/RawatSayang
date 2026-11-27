package com.rawatsayang.app.ui.screens.perawat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rawatsayang.app.data.model.ActivityLog
import com.rawatsayang.app.data.repository.RawatSayangRepository
import com.rawatsayang.app.domain.ActivityDeviationDetector
import com.rawatsayang.app.ui.screens.common.toDecimalOrNull
import com.rawatsayang.app.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class ActivityForm(
    val menitJalan: String = "",
    val menitSenam: String = "",
    val jamIstirahat: String = "",
)

class ActivityViewModel(private val repository: RawatSayangRepository) : ViewModel() {

    private var lansiaId: String = ""

    var logs by mutableStateOf<List<ActivityLog>>(emptyList())
        private set
    var form by mutableStateOf(ActivityForm())
        private set
    var result by mutableStateOf<ActivityLog?>(null)
        private set
    var editingId by mutableStateOf<String?>(null)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun load(id: String) {
        lansiaId = id
        form = ActivityForm()
        result = null
        editingId = null
        errorMessage = null
        viewModelScope.launch { logs = repository.getActivities(id) }
    }

    fun onFormChange(newForm: ActivityForm) {
        form = newForm
        errorMessage = null
    }

    fun startEdit(log: ActivityLog) {
        editingId = log.id
        result = null
        errorMessage = null
        form = ActivityForm(
            menitJalan = log.menitJalan.toString(),
            menitSenam = log.menitSenam.toString(),
            jamIstirahat = log.jamIstirahat.toString(),
        )
    }

    fun cancelEdit() {
        editingId = null
        form = ActivityForm()
        errorMessage = null
    }

    fun submit() {
        val jalan = form.menitJalan.trim().toIntOrNull()
        if (jalan == null || jalan !in 0..600) {
            errorMessage = "Durasi jalan kaki harus 0–600 menit"; return
        }
        val senam = form.menitSenam.trim().toIntOrNull()
        if (senam == null || senam !in 0..600) {
            errorMessage = "Durasi senam harus 0–600 menit"; return
        }
        val istirahat = form.jamIstirahat.toDecimalOrNull()
        if (istirahat == null || istirahat < 0.0 || istirahat > 24.0) {
            errorMessage = "Durasi istirahat harus 0–24 jam"; return
        }

        viewModelScope.launch {
            val editing = logs.firstOrNull { it.id == editingId }
            val tanggal = editing?.tanggal ?: System.currentTimeMillis()
            // "data kemarin" = log terakhir sebelum hari pencatatan ini
            val awalHari = DateUtils.startOfDay(tanggal)
            val totalKemarin = logs
                .filter { it.id != editing?.id && it.tanggal < awalHari }
                .maxByOrNull { it.tanggal }
                ?.totalGerak

            val eval = withContext(Dispatchers.Default) {
                ActivityDeviationDetector.evaluate(jalan, senam, istirahat, totalKemarin)
            }
            val log = ActivityLog(
                id = editing?.id ?: UUID.randomUUID().toString(),
                lansiaId = lansiaId,
                tanggal = tanggal,
                menitJalan = jalan,
                menitSenam = senam,
                jamIstirahat = istirahat,
                totalGerak = eval.totalGerak,
                selisihGerak = eval.selisihGerak,
                penurunan = eval.penurunan,
                kondisi = eval.kondisi,
                peringatan = eval.peringatan,
                rekomendasi = eval.rekomendasi,
            )
            if (editing != null) repository.updateActivity(log) else repository.addActivity(log)
            logs = repository.getActivities(lansiaId)
            result = log
            editingId = null
            form = ActivityForm()
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            repository.deleteActivity(id)
            logs = repository.getActivities(lansiaId)
            if (result?.id == id) result = null
            if (editingId == id) cancelEdit()
        }
    }
}
