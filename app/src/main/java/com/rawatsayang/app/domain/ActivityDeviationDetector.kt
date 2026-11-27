package com.rawatsayang.app.domain

import com.rawatsayang.app.data.model.ActivityCondition

data class ActivityEvaluation(
    val totalGerak: Int,
    val selisihGerak: Int,
    val penurunan: Int,
    val kondisi: ActivityCondition,
    val peringatan: String?,
    val rekomendasi: String,
)

//Fungsi Deteksi Deviasi Aktivitas Fisik.
object ActivityDeviationDetector {
    const val TARGET_GERAK = 30
    const val BATAS_SANGAT_RENDAH = 15
    const val BATAS_PENURUNAN = 30
    const val BATAS_ISTIRAHAT = 12.0

    fun evaluate(
        menitJalan: Int,
        menitSenam: Int,
        jamIstirahat: Double,
        totalKemarin: Int?,
    ): ActivityEvaluation {
        val total = menitJalan + menitSenam
        val selisih = maxOf(0, TARGET_GERAK - total)
        val penurunan = if (totalKemarin != null) maxOf(0, totalKemarin - total) else 0

        val alasan = mutableListOf<String>()
        if (total < BATAS_SANGAT_RENDAH) alasan += "total gerak hanya $total menit (< $BATAS_SANGAT_RENDAH menit)"
        if (penurunan >= BATAS_PENURUNAN) alasan += "aktivitas turun $penurunan menit dibanding kemarin"
        if (jamIstirahat > BATAS_ISTIRAHAT) alasan += "istirahat $jamIstirahat jam (> ${BATAS_ISTIRAHAT.toInt()} jam)"

        return when {
            alasan.isNotEmpty() -> ActivityEvaluation(
                totalGerak = total,
                selisihGerak = selisih,
                penurunan = penurunan,
                kondisi = ActivityCondition.SANGAT_PASIF,
                peringatan = "Pola perilaku tidak biasa: " + alasan.joinToString("; "),
                rekomendasi = rekomendasiTambahan(selisih),
            )

            total < TARGET_GERAK -> ActivityEvaluation(
                totalGerak = total,
                selisihGerak = selisih,
                penurunan = penurunan,
                kondisi = ActivityCondition.KURANG_AKTIF,
                peringatan = "Pola perilaku tidak biasa: total gerak $total menit belum mencapai target $TARGET_GERAK menit",
                rekomendasi = rekomendasiTambahan(selisih),
            )

            else -> ActivityEvaluation(
                totalGerak = total,
                selisihGerak = 0,
                penurunan = penurunan,
                kondisi = ActivityCondition.AKTIF_BUGAR,
                peringatan = null,
                rekomendasi = "Pola perilaku normal dan aktif. Pertahankan rutinitas hari ini.",
            )
        }
    }

    private fun rekomendasiTambahan(selisih: Int): String =
        if (selisih > 0) "Tambahkan gerak ±$selisih menit (jalan santai atau senam ringan)."
        else "Target gerak terpenuhi, namun pantau kelelahan dan batasi istirahat berlebih."
}
