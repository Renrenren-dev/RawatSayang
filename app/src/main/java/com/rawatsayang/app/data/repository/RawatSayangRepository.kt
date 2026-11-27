package com.rawatsayang.app.data.repository

import android.content.Context
import com.rawatsayang.app.data.local.RawatSayangStore
import com.rawatsayang.app.data.local.SeedData
import com.rawatsayang.app.data.model.ActivityLog
import com.rawatsayang.app.data.model.AppData
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.data.model.ScheduleItem
import com.rawatsayang.app.data.model.UserAccount
import com.rawatsayang.app.data.model.UserRole
import com.rawatsayang.app.data.model.VitalRecord
import com.rawatsayang.app.data.model.WeeklyReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class RawatSayangRepository private constructor(private val store: RawatSayangStore) {

    private val mutex = Mutex()
    private var data: AppData = store.load() ?: SeedData.create().also { store.save(it) }

    private suspend fun mutate(block: (AppData) -> AppData) {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                data = block(data)
                store.save(data)
            }
        }
    }

    private suspend fun <T> read(block: (AppData) -> T): T =
        mutex.withLock { withContext(Dispatchers.IO) { block(data) } }

    // Auth & lansia

    suspend fun login(role: UserRole, username: String, password: String): UserAccount? =
        read { d ->
            d.accounts.firstOrNull {
                it.role == role && it.username.equals(username.trim(), ignoreCase = true) && it.password == password
            }
        }

    suspend fun getLansia(ids: List<String>): List<Lansia> =
        read { d -> d.lansia.filter { it.id in ids } }

    // CRUD Tanda Vital

    suspend fun getVitals(lansiaId: String): List<VitalRecord> =
        read { d -> d.vitals.filter { it.lansiaId == lansiaId }.sortedBy { it.tanggal } }

    suspend fun addVital(record: VitalRecord) = mutate { it.copy(vitals = it.vitals + record) }

    suspend fun updateVital(record: VitalRecord) =
        mutate { d -> d.copy(vitals = d.vitals.map { if (it.id == record.id) record else it }) }

    suspend fun deleteVital(id: String) = mutate { d -> d.copy(vitals = d.vitals.filterNot { it.id == id }) }

    // CRUD Log Aktivitas Fisik

    suspend fun getActivities(lansiaId: String): List<ActivityLog> =
        read { d -> d.activities.filter { it.lansiaId == lansiaId }.sortedBy { it.tanggal } }

    suspend fun addActivity(log: ActivityLog) = mutate { it.copy(activities = it.activities + log) }

    suspend fun updateActivity(log: ActivityLog) =
        mutate { d -> d.copy(activities = d.activities.map { if (it.id == log.id) log else it }) }

    suspend fun deleteActivity(id: String) =
        mutate { d -> d.copy(activities = d.activities.filterNot { it.id == id }) }

    // CRUD Jadwal Kegiatan (porsi aktivitas aman)

    suspend fun getSchedules(lansiaId: String): List<ScheduleItem> =
        read { d -> d.schedules.filter { it.lansiaId == lansiaId }.sortedBy { it.tanggal } }

    suspend fun addSchedule(item: ScheduleItem) = mutate { it.copy(schedules = it.schedules + item) }

    suspend fun updateSchedule(item: ScheduleItem) =
        mutate { d -> d.copy(schedules = d.schedules.map { if (it.id == item.id) item else it }) }

    suspend fun deleteSchedule(id: String) =
        mutate { d -> d.copy(schedules = d.schedules.filterNot { it.id == id }) }

    // CRUD Laporan Kemajuan Kesehatan

    suspend fun getReports(lansiaId: String): List<WeeklyReport> =
        read { d -> d.reports.filter { it.lansiaId == lansiaId }.sortedBy { it.tanggal } }

    suspend fun addReport(report: WeeklyReport) = mutate { it.copy(reports = it.reports + report) }

    suspend fun deleteReport(id: String) =
        mutate { d -> d.copy(reports = d.reports.filterNot { it.id == id }) }

    companion object {
        @Volatile
        private var instance: RawatSayangRepository? = null

        fun get(context: Context): RawatSayangRepository =
            instance ?: synchronized(this) {
                instance ?: RawatSayangRepository(RawatSayangStore(context.applicationContext))
                    .also { instance = it }
            }
    }
}
