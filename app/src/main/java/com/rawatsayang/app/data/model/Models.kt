package com.rawatsayang.app.data.model

// Enum untuk Role

enum class UserRole { PERAWAT, KELUARGA }

enum class VitalStatus(val label: String) {
    NORMAL("Normal"), WASPADA("Waspada"), KRITIS("Kritis")
}

enum class ActivityCondition(val label: String) {
    SANGAT_PASIF("Sangat Pasif / Kelelahan"),
    KURANG_AKTIF("Kurang Aktif"),
    AKTIF_BUGAR("Aktif & Bugar")
}

enum class SleepQuality(val label: String) {
    NYENYAK("Nyenyak"), KURANG("Kurang Tidur")
}

enum class PortionCondition(val label: String) {
    TIDAK_LAYAK("Tidak layak olahraga"),
    SETENGAH_BUGAR("Setengah bugar"),
    BUGAR("Bugar")
}

enum class HealthTrend(val label: String) {
    MEMBAIK("MEMBAIK"), MENURUN("MENURUN")
}

// ---------- Entitas utama ----------

data class Lansia(
    val id: String,
    val nama: String,
    val umur: Int,
    val kamar: String,
)

data class UserAccount(
    val username: String,
    val password: String,
    val role: UserRole,
    val displayName: String,
    val lansiaIds: List<String>,
)

/** Pencatatan Tanda Vital (+ hasil evaluasi status). */
data class VitalRecord(
    val id: String,
    val lansiaId: String,
    val tanggal: Long,
    val sistolik: Int,
    val gulaDarah: Int,
    val suhu: Double,
    val jamTidur: Double,
    val poinBahaya: Int,
    val status: VitalStatus,
    val catatan: List<String>,
)

/** Log Aktivitas Fisik (+ hasil deteksi deviasi). */
data class ActivityLog(
    val id: String,
    val lansiaId: String,
    val tanggal: Long,
    val menitJalan: Int,
    val menitSenam: Int,
    val jamIstirahat: Double,
    val totalGerak: Int,
    val selisihGerak: Int,
    val penurunan: Int,
    val kondisi: ActivityCondition,
    val peringatan: String?,
    val rekomendasi: String,
)

/** Jadwal Kegiatan Lansia - porsi aktivitas harian aman. */
data class ScheduleItem(
    val id: String,
    val lansiaId: String,
    val tanggal: Long,
    val tekananDarah: Int,
    val suhu: Double,
    val kualitasTidur: SleepQuality,
    val kondisi: PortionCondition,
    val jalanMenit: Int,
    val senamMenit: Int,
    val fokus: String,
)

/** Laporan Kemajuan Kesehatan mingguan. */
data class WeeklyReport(
    val id: String,
    val lansiaId: String,
    val tanggal: Long,
    val sistolik: List<Int>,
    val rataRata: Double,
    val rataAwal: Double,
    val rataAkhir: Double,
    val tren: HealthTrend,
)

/** Seluruh data aplikasi (disimpan sebagai satu JSON). */
data class AppData(
    val lansia: List<Lansia>,
    val accounts: List<UserAccount>,
    val vitals: List<VitalRecord>,
    val activities: List<ActivityLog>,
    val schedules: List<ScheduleItem>,
    val reports: List<WeeklyReport>,
)
