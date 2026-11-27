package com.rawatsayang.app.domain

import com.rawatsayang.app.data.model.VitalRecord
import com.rawatsayang.app.data.model.VitalStatus

data class VitalEvaluation(
    val poinBahaya: Int,
    val status: VitalStatus,
    val catatan: List<String>,
)

//Fungsi Evaluasi Status Tanda Vital.
object VitalEvaluator {
    const val SISTOLIK_MIN = 90
    const val SISTOLIK_MAX = 140
    const val GULA_MIN = 70
    const val GULA_MAX = 140
    const val SUHU_MIN = 36.0
    const val SUHU_MAX = 37.5
    const val TIDUR_MIN = 5.0
    const val TIDUR_MAX = 10.0

    const val LONJAKAN_SISTOLIK = 20
    const val LONJAKAN_GULA = 50

    fun evaluate(
        sistolik: Int,
        gulaDarah: Int,
        suhu: Double,
        jamTidur: Double,
        sebelumnya: VitalRecord?,
    ): VitalEvaluation {
        var poin = 0
        val catatan = mutableListOf<String>()

        if (sistolik < SISTOLIK_MIN || sistolik > SISTOLIK_MAX) {
            poin += 1
            catatan += "Tekanan darah $sistolik mmHg di luar rentang $SISTOLIK_MIN-$SISTOLIK_MAX"
        }
        if (gulaDarah < GULA_MIN || gulaDarah > GULA_MAX) {
            poin += 1
            catatan += "Gula darah $gulaDarah mg/dL di luar rentang $GULA_MIN-$GULA_MAX"
        }
        if (suhu < SUHU_MIN || suhu > SUHU_MAX) {
            poin += 1
            catatan += "Suhu tubuh $suhu °C di luar rentang $SUHU_MIN-$SUHU_MAX"
        }
        if (jamTidur < TIDUR_MIN || jamTidur > TIDUR_MAX) {
            poin += 1
            catatan += "Jam tidur $jamTidur jam di luar rentang ${TIDUR_MIN.toInt()}-${TIDUR_MAX.toInt()}"
        }

        if (sebelumnya != null) {
            val naikSistolik = sistolik - sebelumnya.sistolik
            if (naikSistolik >= LONJAKAN_SISTOLIK) {
                poin += 1
                catatan += "Tekanan darah naik $naikSistolik mmHg dari pencatatan sebelumnya"
            }
            val naikGula = gulaDarah - sebelumnya.gulaDarah
            if (naikGula >= LONJAKAN_GULA) {
                poin += 1
                catatan += "Gula darah naik $naikGula mg/dL dari pencatatan sebelumnya"
            }
        }

        val status = when {
            poin == 0 -> VitalStatus.NORMAL
            poin <= 2 -> VitalStatus.WASPADA
            else -> VitalStatus.KRITIS
        }
        if (catatan.isEmpty()) catatan += "Seluruh indikator berada dalam rentang normal"
        return VitalEvaluation(poin, status, catatan)
    }
}
