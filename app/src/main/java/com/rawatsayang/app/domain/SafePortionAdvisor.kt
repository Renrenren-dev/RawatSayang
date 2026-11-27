package com.rawatsayang.app.domain

import com.rawatsayang.app.data.model.PortionCondition
import com.rawatsayang.app.data.model.SleepQuality

data class PortionEvaluation(
    val kondisi: PortionCondition,
    val jalanMenit: Int,
    val senamMenit: Int,
    val fokus: String,
)

//Fungsi Penentu Porsi Aktivitas Harian Aman (data pagi hari)
object SafePortionAdvisor {
    const val TEKANAN_TIDAK_LAYAK = 150
    const val SUHU_TIDAK_LAYAK = 37.5
    const val TEKANAN_SETENGAH = 130

    fun advise(tekananDarah: Int, suhu: Double, tidur: SleepQuality): PortionEvaluation = when {
        tekananDarah > TEKANAN_TIDAK_LAYAK || suhu > SUHU_TIDAK_LAYAK -> PortionEvaluation(
            kondisi = PortionCondition.TIDAK_LAYAK,
            jalanMenit = 0,
            senamMenit = 0,
            fokus = "Istirahat total. Jalan kaki 0 menit, senam 0 menit.",
        )
        tekananDarah > TEKANAN_SETENGAH || tidur == SleepQuality.KURANG -> PortionEvaluation(
            kondisi = PortionCondition.SETENGAH_BUGAR,
            jalanMenit = 10,
            senamMenit = 10,
            fokus = "Aktivitas ringan. Jalan kaki maksimal 10 menit, senam ringan 10 menit.",
        )
        else -> PortionEvaluation(
            kondisi = PortionCondition.BUGAR,
            jalanMenit = 20,
            senamMenit = 30,
            fokus = "Aktivitas normal. Jalan kaki 20 menit, senam lansia 30 menit.",
        )
    }
}
