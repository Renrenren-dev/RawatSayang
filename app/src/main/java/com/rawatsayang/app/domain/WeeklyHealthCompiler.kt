package com.rawatsayang.app.domain

import com.rawatsayang.app.data.model.HealthTrend

data class WeeklyEvaluation(
    val sistolik: List<Int>,
    val rataRata: Double,
    val rataAwal: Double,
    val rataAkhir: Double,
    val tren: HealthTrend,
)

//Fungsi Kompilasi Rata-Rata Kesehatan Mingguan.
object WeeklyHealthCompiler {
    const val JUMLAH_HARI = 7 // diambil 7 terakhir (kurang dari itu null)
    fun compile(riwayatSistolik: List<Int>): WeeklyEvaluation? {
        if (riwayatSistolik.size < JUMLAH_HARI) return null
        val data = riwayatSistolik.takeLast(JUMLAH_HARI)

        var total = 0
        var i = 0
        while (i < JUMLAH_HARI) {
            total += data[i]
            i++
        }
        val rataRata = total.toDouble() / JUMLAH_HARI
        val awal = data.subList(0, 3).average()
        val akhir = data.subList(3, JUMLAH_HARI).average()
        val tren = if (akhir < awal) HealthTrend.MEMBAIK else HealthTrend.MENURUN
        return WeeklyEvaluation(data, rataRata, awal, akhir, tren)
    }
}
