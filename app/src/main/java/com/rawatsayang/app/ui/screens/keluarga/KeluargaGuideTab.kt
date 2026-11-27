package com.rawatsayang.app.ui.screens.keluarga

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.ui.components.EmptyState
import com.rawatsayang.app.ui.components.RawatHistoryItem
import com.rawatsayang.app.ui.components.RawatResultCard
import com.rawatsayang.app.ui.components.RawatStatCard
import com.rawatsayang.app.ui.components.RawatTone
import com.rawatsayang.app.ui.components.ScreenColumn
import com.rawatsayang.app.ui.components.ScreenHeading
import com.rawatsayang.app.ui.components.SectionTitle
import com.rawatsayang.app.ui.components.tone
import com.rawatsayang.app.ui.theme.Spacing
import com.rawatsayang.app.util.DateUtils

@Composable
fun KeluargaGuideTab(
    lansia: Lansia,
    viewModel: KeluargaViewModel,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(lansia.id) { viewModel.load(lansia.id) }

    ScreenColumn(modifier) {
        ScreenHeading("Panduan Aktivitas", "Porsi olahraga dan catatan aktivitas ${lansia.nama}.")

        val schedule = viewModel.latestSchedule
        if (schedule == null) {
            EmptyState("Perawat belum menentukan porsi aktivitas.")
        } else {
            RawatResultCard(
                label = "Porsi aktivitas · ${DateUtils.formatDay(schedule.tanggal)}",
                headline = schedule.kondisi.label,
                tone = schedule.kondisi.tone(),
                footer = schedule.fokus,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                RawatStatCard("Jalan kaki", "${schedule.jalanMenit}", "menit", RawatTone.Info, Modifier.weight(1f))
                RawatStatCard("Senam", "${schedule.senamMenit}", "menit", RawatTone.Info, Modifier.weight(1f))
            }
        }

        SectionTitle("Notifikasi Aktivitas")
        if (viewModel.recentActivities.isEmpty()) {
            EmptyState("Belum ada catatan aktivitas.")
        } else {
            viewModel.recentActivities.forEach { log ->
                RawatHistoryItem(
                    title = DateUtils.formatDay(log.tanggal),
                    subtitle = "Total gerak ${log.totalGerak} menit · Istirahat ${log.jamIstirahat} jam",
                    detail = log.peringatan?.let { "$it. ${log.rekomendasi}" } ?: log.rekomendasi,
                    badgeText = log.kondisi.label,
                    badgeTone = log.kondisi.tone(),
                )
            }
        }
    }
}
