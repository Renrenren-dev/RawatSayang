package com.rawatsayang.app.ui.screens.perawat

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.ui.components.EmptyState
import com.rawatsayang.app.ui.components.RawatButton
import com.rawatsayang.app.ui.components.RawatButtonStyle
import com.rawatsayang.app.ui.components.RawatCard
import com.rawatsayang.app.ui.components.RawatHistoryItem
import com.rawatsayang.app.ui.components.ScreenColumn
import com.rawatsayang.app.ui.components.ScreenHeading
import com.rawatsayang.app.ui.components.SectionTitle
import com.rawatsayang.app.ui.components.WeeklyTrendCard
import com.rawatsayang.app.ui.components.repositoryViewModel
import com.rawatsayang.app.ui.components.tone
import com.rawatsayang.app.util.DateUtils

@Composable
fun WeeklyTab(
    lansia: Lansia,
    modifier: Modifier = Modifier,
    viewModel: WeeklyViewModel = repositoryViewModel { WeeklyViewModel(it) },
) {
    LaunchedEffect(lansia.id) { viewModel.load(lansia.id) }

    ScreenColumn(modifier) {
        ScreenHeading("Tren Mingguan", "Bandingkan rata-rata sistolik awal dan akhir minggu ${lansia.nama}.")

        RawatCard {
            Text(
                "Sumber data: riwayat tekanan darah sistolik 7 pencatatan terakhir.",
                style = MaterialTheme.typography.bodyMedium,
            )
            RawatButton(
                text = "Kalkulasi Tren",
                onClick = viewModel::calculate,
                modifier = Modifier.fillMaxWidth(),
            )
            viewModel.message?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }

        viewModel.evaluation?.let { e ->
            WeeklyTrendCard(e)
            RawatButton(
                text = if (viewModel.saved) "Laporan tersimpan" else "Simpan Laporan",
                onClick = viewModel::saveReport,
                enabled = !viewModel.saved,
                style = RawatButtonStyle.Tonal,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        SectionTitle("Laporan Tersimpan")
        if (viewModel.reports.isEmpty()) {
            EmptyState("Belum ada laporan mingguan tersimpan.")
        } else {
            viewModel.reports.asReversed().forEach { r ->
                RawatHistoryItem(
                    title = DateUtils.formatDay(r.tanggal),
                    subtitle = "Rata-rata ${DateUtils.fmt(r.rataRata)} mmHg",
                    detail = "Awal ${DateUtils.fmt(r.rataAwal)} → akhir ${DateUtils.fmt(r.rataAkhir)}",
                    badgeText = r.tren.label,
                    badgeTone = r.tren.tone(),
                    onDelete = { viewModel.deleteReport(r.id) },
                )
            }
        }
    }
}
