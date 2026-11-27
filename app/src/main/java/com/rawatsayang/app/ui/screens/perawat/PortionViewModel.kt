package com.rawatsayang.app.ui.screens.perawat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rawatsayang.app.data.model.ScheduleItem
import com.rawatsayang.app.data.model.SleepQuality
import com.rawatsayang.app.data.repository.RawatSayangRepository
import com.rawatsayang.app.domain.PortionEvaluation
import com.rawatsayang.app.domain.SafePortionAdvisor
import com.rawatsayang.app.ui.screens.common.toDecimalOrNull
import kotlinx.coroutines.launch
import java.util.UUID

data class PortionForm(
    val tekananDarah: String = "",
    val suhu: String = "",
    val tidur: SleepQuality = SleepQuality.NYENYAK,
)

class PortionViewModel(private val repository: RawatSayangRepository) : ViewModel() {

    private var lansiaId: String = ""
    private var pendingTekanan = 0
    private var pendingSuhu = 0.0
    private var pendingTidur = SleepQuality.NYENYAK

    var schedules by mutableStateOf<List<ScheduleItem>>(emptyList())
        private set
    var form by mutableStateOf(PortionForm())
        private set
    var result by mutableStateOf<PortionEvaluation?>(null)
        private set
    var editingId by mutableStateOf<String?>(null)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var savedMessage by mutableStateOf<String?>(null)
        private set

    fun load(id: String) {
        lansiaId = id
        form = PortionForm()
        result = null
        editingId = null
        errorMessage = null
        savedMessage = null
        viewModelScope.launch { schedules = repository.getSchedules(id) }
    }

    fun onFormChange(newForm: PortionForm) {
        form = newForm
        result = null // hasil lama tidak valid lagi, hitung ulang
        errorMessage = null
        savedMessage = null
    }

    fun startEdit(item: ScheduleItem) {
        editingId = item.id
        result = null
        errorMessage = null
        savedMessage = null
        form = PortionForm(item.tekananDarah.toString(), item.suhu.toString(), item.kualitasTidur)
    }

    fun cancelEdit() {
        editingId = null
        form = PortionForm()
        result = null
        errorMessage = null
    }

    //Kalkulator Porsi
    fun calculate() {
        val tekanan = form.tekananDarah.trim().toIntOrNull()
        if (tekanan == null || tekanan !in 50..300) {
            errorMessage = "Tekanan darah harus 50–300 mmHg"; return
        }
        val suhu = form.suhu.toDecimalOrNull()
        if (suhu == null || suhu < 30.0 || suhu > 45.0) {
            errorMessage = "Suhu tubuh harus 30–45 °C"; return
        }
        pendingTekanan = tekanan
        pendingSuhu = suhu
        pendingTidur = form.tidur
        result = SafePortionAdvisor.advise(tekanan, suhu, form.tidur)
        savedMessage = null
    }

    fun save() {
        val eval = result ?: return
        viewModelScope.launch {
            val editing = schedules.firstOrNull { it.id == editingId }
            val item = ScheduleItem(
                id = editing?.id ?: UUID.randomUUID().toString(),
                lansiaId = lansiaId,
                tanggal = editing?.tanggal ?: System.currentTimeMillis(),
                tekananDarah = pendingTekanan,
                suhu = pendingSuhu,
                kualitasTidur = pendingTidur,
                kondisi = eval.kondisi,
                jalanMenit = eval.jalanMenit,
                senamMenit = eval.senamMenit,
                fokus = eval.fokus,
            )
            if (editing != null) repository.updateSchedule(item) else repository.addSchedule(item)
            schedules = repository.getSchedules(lansiaId)
            savedMessage =
                if (editing != null) "Jadwal diperbarui" else "Tersimpan ke jadwal kegiatan"
            editingId = null
            form = PortionForm()
            result = null
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            repository.deleteSchedule(id)
            schedules = repository.getSchedules(lansiaId)
            if (editingId == id) cancelEdit()
        }
    }
}
