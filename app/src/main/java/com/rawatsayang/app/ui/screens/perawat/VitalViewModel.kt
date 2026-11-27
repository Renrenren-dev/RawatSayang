package com.rawatsayang.app.ui.screens.perawat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rawatsayang.app.data.model.VitalRecord
import com.rawatsayang.app.data.repository.RawatSayangRepository
import com.rawatsayang.app.domain.VitalEvaluator
import com.rawatsayang.app.ui.screens.common.toDecimalOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class VitalForm(
    val sistolik: String = "",
    val gulaDarah: String = "",
    val suhu: String = "",
    val jamTidur: String = "",
)

class VitalViewModel(private val repository: RawatSayangRepository) : ViewModel() {

    private var lansiaId: String = ""

    var records by mutableStateOf<List<VitalRecord>>(emptyList())
        private set
    var form by mutableStateOf(VitalForm())
        private set
    var result by mutableStateOf<VitalRecord?>(null)
        private set
    var editingId by mutableStateOf<String?>(null)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun load(id: String) {
        lansiaId = id
        form = VitalForm()
        result = null
        editingId = null
        errorMessage = null
        viewModelScope.launch { records = repository.getVitals(id) }
    }

    fun onFormChange(newForm: VitalForm) {
        form = newForm
        errorMessage = null
    }

    fun startEdit(record: VitalRecord) {
        editingId = record.id
        result = null
        errorMessage = null
        form = VitalForm(
            sistolik = record.sistolik.toString(),
            gulaDarah = record.gulaDarah.toString(),
            suhu = record.suhu.toString(),
            jamTidur = record.jamTidur.toString(),
        )
    }

    fun cancelEdit() {
        editingId = null
        form = VitalForm()
        errorMessage = null
    }

    //Evaluasi
    fun submit() {
        val sistolik = form.sistolik.trim().toIntOrNull()
        if (sistolik == null || sistolik !in 50..300) {
            errorMessage = "Tekanan darah harus 50–300 mmHg"; return
        }
        val gula = form.gulaDarah.trim().toIntOrNull()
        if (gula == null || gula !in 20..600) {
            errorMessage = "Gula darah harus 20–600 mg/dL"; return
        }
        val suhu = form.suhu.toDecimalOrNull()
        if (suhu == null || suhu < 30.0 || suhu > 45.0) {
            errorMessage = "Suhu tubuh harus 30–45 °C"; return
        }
        val tidur = form.jamTidur.toDecimalOrNull()
        if (tidur == null || tidur < 0.0 || tidur > 24.0) {
            errorMessage = "Jam tidur harus 0–24 jam"; return
        }

        viewModelScope.launch {
            val editing = records.firstOrNull { it.id == editingId }
            val tanggal = editing?.tanggal ?: System.currentTimeMillis()
            // "data sebelumnya" = pencatatan terakhir sebelum waktu pencatatan ini
            val sebelumnya = records
                .filter { it.id != editing?.id && it.tanggal < tanggal }
                .maxByOrNull { it.tanggal }

            val evaluation = withContext(Dispatchers.Default) {
                VitalEvaluator.evaluate(sistolik, gula, suhu, tidur, sebelumnya)
            }
            val record = VitalRecord(
                id = editing?.id ?: UUID.randomUUID().toString(),
                lansiaId = lansiaId,
                tanggal = tanggal,
                sistolik = sistolik,
                gulaDarah = gula,
                suhu = suhu,
                jamTidur = tidur,
                poinBahaya = evaluation.poinBahaya,
                status = evaluation.status,
                catatan = evaluation.catatan,
            )
            if (editing != null) repository.updateVital(record) else repository.addVital(record)
            records = repository.getVitals(lansiaId)
            result = record
            editingId = null
            form = VitalForm()
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            repository.deleteVital(id)
            records = repository.getVitals(lansiaId)
            if (result?.id == id) result = null
            if (editingId == id) cancelEdit()
        }
    }
}
