package com.rawatsayang.app.data.local

import com.rawatsayang.app.data.model.ActivityLog
import com.rawatsayang.app.data.model.AppData
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.data.model.ScheduleItem
import com.rawatsayang.app.data.model.SleepQuality
import com.rawatsayang.app.data.model.UserAccount
import com.rawatsayang.app.data.model.UserRole
import com.rawatsayang.app.data.model.VitalRecord
import com.rawatsayang.app.domain.ActivityDeviationDetector
import com.rawatsayang.app.domain.SafePortionAdvisor
import com.rawatsayang.app.domain.VitalEvaluator
import com.rawatsayang.app.util.DateUtils
import java.util.UUID

//Data demo
object SeedData {

    fun create(): AppData {
        val lansia = listOf(
            Lansia("l1", "Ibu Siti Aminah", 72, "Melati 1"),
            Lansia("l2", "Bapak Hartono", 78, "Mawar 3"),
            Lansia("l3", "Ibu Lestari", 69, "Anggrek 2"),
        )
        val accounts = listOf(
            UserAccount("perawat", "perawat123", UserRole.PERAWAT, "Perawat Dewi", lansia.map { it.id }),
            UserAccount("keluarga", "keluarga123", UserRole.KELUARGA, "Keluarga Lansia", listOf("l1", "l2")),
        )

        val vitals = buildList {
            addAll(vitalSeries("l1",
                sistolik = listOf(152, 148, 150, 142, 138, 135, 132),
                gula = listOf(130, 128, 135, 126, 120, 118, 115),
                suhu = listOf(36.8, 36.7, 36.9, 36.6, 36.7, 36.6, 36.5),
                tidur = listOf(6.0, 6.5, 7.0, 7.0, 7.5, 7.0, 8.0)))
            addAll(vitalSeries("l2",
                sistolik = listOf(128, 130, 135, 140, 146, 150, 155),
                gula = listOf(110, 118, 125, 140, 160, 175, 190),
                suhu = listOf(36.6, 36.7, 36.8, 37.0, 37.2, 37.6, 37.8),
                tidur = listOf(7.0, 6.5, 6.0, 5.5, 5.0, 4.5, 4.0)))
            addAll(vitalSeries("l3",
                sistolik = listOf(118, 120, 122, 119, 121, 120, 118),
                gula = listOf(95, 100, 98, 102, 99, 97, 100),
                suhu = listOf(36.5, 36.6, 36.8, 36.5, 36.7, 36.6, 36.6),
                tidur = listOf(7.0, 7.5, 8.0, 7.0, 7.5, 8.0, 7.5)))
        }

        val activities = buildList {
            add(activity("l1", 2, 20, 20, 8.0)); add(activity("l1", 1, 20, 15, 8.0))
            add(activity("l2", 2, 15, 15, 9.0)); add(activity("l2", 1, 7, 5, 13.0))
            add(activity("l3", 2, 25, 20, 7.0)); add(activity("l3", 1, 25, 25, 7.5))
        }

        val schedules = listOf(
            schedule("l1", 132, 36.6, SleepQuality.KURANG),
            schedule("l2", 155, 37.8, SleepQuality.KURANG),
            schedule("l3", 118, 36.6, SleepQuality.NYENYAK),
        )

        return AppData(lansia, accounts, vitals, activities, schedules, emptyList())
    }

    private fun vitalSeries(
        lansiaId: String,
        sistolik: List<Int>,
        gula: List<Int>,
        suhu: List<Double>,
        tidur: List<Double>,
    ): List<VitalRecord> {
        val result = mutableListOf<VitalRecord>()
        for (i in sistolik.indices) {
            val eval = VitalEvaluator.evaluate(sistolik[i], gula[i], suhu[i], tidur[i], result.lastOrNull())
            result += VitalRecord(
                id = UUID.randomUUID().toString(),
                lansiaId = lansiaId,
                tanggal = DateUtils.daysAgo(sistolik.size - 1 - i),
                sistolik = sistolik[i],
                gulaDarah = gula[i],
                suhu = suhu[i],
                jamTidur = tidur[i],
                poinBahaya = eval.poinBahaya,
                status = eval.status,
                catatan = eval.catatan,
            )
        }
        return result
    }

    private fun activity(lansiaId: String, daysAgo: Int, jalan: Int, senam: Int, istirahat: Double): ActivityLog {
        val eval = ActivityDeviationDetector.evaluate(jalan, senam, istirahat, null)
        return ActivityLog(
            id = UUID.randomUUID().toString(),
            lansiaId = lansiaId,
            tanggal = DateUtils.daysAgo(daysAgo, 18, 0),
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
    }

    private fun schedule(lansiaId: String, tekanan: Int, suhu: Double, tidur: SleepQuality): ScheduleItem {
        val eval = SafePortionAdvisor.advise(tekanan, suhu, tidur)
        return ScheduleItem(
            id = UUID.randomUUID().toString(),
            lansiaId = lansiaId,
            tanggal = DateUtils.daysAgo(0, 6, 30),
            tekananDarah = tekanan,
            suhu = suhu,
            kualitasTidur = tidur,
            kondisi = eval.kondisi,
            jalanMenit = eval.jalanMenit,
            senamMenit = eval.senamMenit,
            fokus = eval.fokus,
        )
    }
}
