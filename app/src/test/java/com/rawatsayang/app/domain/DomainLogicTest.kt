package com.rawatsayang.app.domain

import com.rawatsayang.app.data.model.ActivityCondition
import com.rawatsayang.app.data.model.HealthTrend
import com.rawatsayang.app.data.model.PortionCondition
import com.rawatsayang.app.data.model.SleepQuality
import com.rawatsayang.app.data.model.VitalRecord
import com.rawatsayang.app.data.model.VitalStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DomainLogicTest {

    private fun prev(sistolik: Int, gula: Int) = VitalRecord(
        "p", "l1", 0L, sistolik, gula, 36.6, 7.0, 0, VitalStatus.NORMAL, emptyList()
    )

    //Evaluasi Status Tanda Vital
    @Test fun vital_normal() {
        assertEquals(VitalStatus.NORMAL, VitalEvaluator.evaluate(120, 100, 36.6, 7.0, null).status)
    }

    @Test fun vital_waspada_satuIndikator() {
        val r = VitalEvaluator.evaluate(150, 100, 36.6, 7.0, null)
        assertEquals(1, r.poinBahaya)
        assertEquals(VitalStatus.WASPADA, r.status)
    }

    @Test fun vital_kritis_empatIndikator() {
        val r = VitalEvaluator.evaluate(155, 190, 37.8, 4.0, null)
        assertEquals(4, r.poinBahaya)
        assertEquals(VitalStatus.KRITIS, r.status)
    }

    @Test fun vital_kenaikanSistolik20_menambahPoin() {
        // 120 -> 140 masih di rentang normal, tetapi naik tepat 20
        val r = VitalEvaluator.evaluate(140, 100, 36.6, 7.0, prev(120, 100))
        assertEquals(1, r.poinBahaya)
    }

    @Test fun vital_kenaikanGula50_menambahPoin() {
        val r = VitalEvaluator.evaluate(120, 140, 36.6, 7.0, prev(120, 90))
        assertEquals(1, r.poinBahaya)
    }

    // Deteksi Deviasi Aktivitas
    @Test fun aktivitas_aktifBugar() {
        val r = ActivityDeviationDetector.evaluate(20, 20, 8.0, null)
        assertEquals(ActivityCondition.AKTIF_BUGAR, r.kondisi)
        assertEquals(0, r.selisihGerak)
    }

    @Test fun aktivitas_kurangAktif() {
        val r = ActivityDeviationDetector.evaluate(10, 10, 8.0, 30)
        assertEquals(ActivityCondition.KURANG_AKTIF, r.kondisi)
        assertEquals(10, r.selisihGerak)
    }

    @Test fun aktivitas_sangatPasif_totalDi15() {
        val r = ActivityDeviationDetector.evaluate(5, 5, 8.0, null)
        assertEquals(ActivityCondition.SANGAT_PASIF, r.kondisi)
        assertEquals(20, r.selisihGerak)
    }

    @Test fun aktivitas_sangatPasif_penurunan30() {
        val r = ActivityDeviationDetector.evaluate(20, 20, 8.0, 75)
        assertEquals(35, r.penurunan)
        assertEquals(ActivityCondition.SANGAT_PASIF, r.kondisi)
    }

    @Test fun aktivitas_sangatPasif_istirahat12Lebih() {
        val r = ActivityDeviationDetector.evaluate(20, 20, 13.0, null)
        assertEquals(ActivityCondition.SANGAT_PASIF, r.kondisi)
    }

    //Kompilasi Rata-Rata Mingguan
    @Test fun mingguan_membaik() {
        val r = WeeklyHealthCompiler.compile(listOf(150, 148, 146, 144, 140, 138, 136))!!
        assertEquals(1002.0 / 7, r.rataRata, 0.001)
        assertEquals(148.0, r.rataAwal, 0.001)
        assertEquals(139.5, r.rataAkhir, 0.001)
        assertEquals(HealthTrend.MEMBAIK, r.tren)
    }

    @Test fun mingguan_menurun() {
        val r = WeeklyHealthCompiler.compile(listOf(120, 122, 124, 130, 135, 140, 145))!!
        assertEquals(HealthTrend.MENURUN, r.tren)
    }

    @Test fun mingguan_dataKurangDari7_null() {
        assertNull(WeeklyHealthCompiler.compile(listOf(120, 121, 122, 123, 124, 125)))
    }

    // ---- Penentu Porsi Aktivitas Aman ----
    @Test fun porsi_tidakLayak_tekananTinggi() {
        assertEquals(PortionCondition.TIDAK_LAYAK, SafePortionAdvisor.advise(160, 36.5, SleepQuality.NYENYAK).kondisi)
    }

    @Test fun porsi_tidakLayak_demam() {
        assertEquals(PortionCondition.TIDAK_LAYAK, SafePortionAdvisor.advise(120, 38.0, SleepQuality.NYENYAK).kondisi)
    }

    @Test fun porsi_setengahBugar_tekanan() {
        assertEquals(PortionCondition.SETENGAH_BUGAR, SafePortionAdvisor.advise(140, 36.5, SleepQuality.NYENYAK).kondisi)
    }

    @Test fun porsi_setengahBugar_kurangTidur() {
        assertEquals(PortionCondition.SETENGAH_BUGAR, SafePortionAdvisor.advise(120, 36.5, SleepQuality.KURANG).kondisi)
    }

    @Test fun porsi_bugar() {
        val r = SafePortionAdvisor.advise(120, 36.5, SleepQuality.NYENYAK)
        assertEquals(PortionCondition.BUGAR, r.kondisi)
        assertEquals(20, r.jalanMenit)
        assertEquals(30, r.senamMenit)
    }
}
