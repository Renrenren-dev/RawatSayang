package com.rawatsayang.app.ui.screens.keluarga

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.domain.WeeklyHealthCompiler
import com.rawatsayang.app.ui.components.EmptyState
import com.rawatsayang.app.ui.components.RawatResultCard
import com.rawatsayang.app.ui.components.RawatStatCard
import com.rawatsayang.app.ui.components.RawatTone
import com.rawatsayang.app.ui.components.ScreenColumn
import com.rawatsayang.app.ui.components.ScreenHeading
import com.rawatsayang.app.ui.components.SectionTitle
import com.rawatsayang.app.ui.components.WeeklyTrendCard
import com.rawatsayang.app.ui.components.tone
import com.rawatsayang.app.ui.theme.Spacing
import com.rawatsayang.app.util.DateUtils

@Composable
fun KeluargaStatusTab(
    lansia: Lansia,
    viewModel: KeluargaViewModel,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(lansia.id) { viewModel.load(lansia.id) }

    ScreenColumn(modifier) {
        ScreenHeading("Status & Tren Kesehatan", "Ringkasan kondisi ${lansia.nama} dari catatan perawat.")

        val vital = viewModel.latestVital
        if (vital == null) {
            EmptyState("Belum ada pencatatan tanda vital.")
        } else {
            RawatResultCard(
                label = "Status tanda vital · ${DateUtils.formatFull(vital.tanggal)}",
                headline = vital.status.label,
                tone = vital.status.tone(),
                lines = vital.catatan,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                RawatStatCard("Tekanan darah", "${vital.sistolik}", "mmHg", RawatTone.Info, Modifier.weight(1f))
                RawatStatCard("Gula darah", "${vital.gulaDarah}", "mg/dL", RawatTone.Info, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                RawatStatCard("Suhu tubuh", "${vital.suhu}", "°C", RawatTone.Info, Modifier.weight(1f))
                RawatStatCard("Jam tidur", "${vital.jamTidur}", "jam", RawatTone.Info, Modifier.weight(1f))
            }
        }

        SectionTitle("Tren Mingguan")
        val weekly = viewModel.weekly
        if (weekly == null) {
            EmptyState("Data belum cukup: ${viewModel.vitalCount} dari ${WeeklyHealthCompiler.JUMLAH_HARI} pencatatan.")
        } else {
            WeeklyTrendCard(weekly)
        }
    }
}
