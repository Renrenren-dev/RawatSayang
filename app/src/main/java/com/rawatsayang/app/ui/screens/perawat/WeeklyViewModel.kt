package com.rawatsayang.app.ui.screens.perawat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rawatsayang.app.data.model.VitalRecord
import com.rawatsayang.app.data.model.WeeklyReport
import com.rawatsayang.app.data.repository.RawatSayangRepository
import com.rawatsayang.app.domain.WeeklyEvaluation
import com.rawatsayang.app.domain.WeeklyHealthCompiler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class WeeklyViewModel(private val repository: RawatSayangRepository) : ViewModel() {

    private var lansiaId: String = ""
    private var vitals: List<VitalRecord> = emptyList()

    var reports by mutableStateOf<List<WeeklyReport>>(emptyList())
        private set
    var evaluation by mutableStateOf<WeeklyEvaluation?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var saved by mutableStateOf(false)
        private set

    fun load(id: String) {
        lansiaId = id
        evaluation = null
        message = null
        saved = false
        viewModelScope.launch {
            vitals = repository.getVitals(id)
            reports = repository.getReports(id)
        }
    }

    //Kalkulator tren
    fun calculate() {
        viewModelScope.launch {
            vitals = repository.getVitals(lansiaId)
            val data = vitals.map { it.sistolik }
            val result = withContext(Dispatchers.Default) { WeeklyHealthCompiler.compile(data) }
            saved = false
            if (result == null) {
                evaluation = null
                message =
                    "Data belum cukup: baru ${data.size} dari ${WeeklyHealthCompiler.JUMLAH_HARI} pencatatan tekanan darah."
            } else {
                evaluation = result
                message = null
            }
        }
    }

    //Laporan
    fun saveReport() {
        val e = evaluation ?: return
        viewModelScope.launch {
            repository.addReport(
                WeeklyReport(
                    id = UUID.randomUUID().toString(),
                    lansiaId = lansiaId,
                    tanggal = System.currentTimeMillis(),
                    sistolik = e.sistolik,
                    rataRata = e.rataRata,
                    rataAwal = e.rataAwal,
                    rataAkhir = e.rataAkhir,
                    tren = e.tren,
                )
            )
            reports = repository.getReports(lansiaId)
            saved = true
        }
    }

    fun deleteReport(id: String) {
        viewModelScope.launch {
            repository.deleteReport(id)
            reports = repository.getReports(lansiaId)
        }
    }
}
