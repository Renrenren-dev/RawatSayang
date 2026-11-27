package com.rawatsayang.app.ui.screens.perawat

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.ui.components.EmptyState
import com.rawatsayang.app.ui.components.RawatButton
import com.rawatsayang.app.ui.components.RawatButtonStyle
import com.rawatsayang.app.ui.components.RawatCard
import com.rawatsayang.app.ui.components.RawatHistoryItem
import com.rawatsayang.app.ui.components.RawatResultCard
import com.rawatsayang.app.ui.components.RawatTextField
import com.rawatsayang.app.ui.components.ScreenColumn
import com.rawatsayang.app.ui.components.ScreenHeading
import com.rawatsayang.app.ui.components.SectionTitle
import com.rawatsayang.app.ui.components.repositoryViewModel
import com.rawatsayang.app.ui.components.tone
import com.rawatsayang.app.util.DateUtils

@Composable
fun ActivityTab(
    lansia: Lansia,
    modifier: Modifier = Modifier,
    viewModel: ActivityViewModel = repositoryViewModel { ActivityViewModel(it) },
) {
    LaunchedEffect(lansia.id) { viewModel.load(lansia.id) }

    val form = viewModel.form
    val editing = viewModel.editingId != null

    ScreenColumn(modifier) {
        ScreenHeading(
            "Deviasi Aktivitas",
            "Catat gerak harian ${lansia.nama} untuk mendeteksi pola yang tidak biasa."
        )

        RawatCard {
            Text(
                if (editing) "Ubah log aktivitas" else "Log aktivitas hari ini",
                style = MaterialTheme.typography.titleMedium,
            )
            RawatTextField(
                label = "Jalan Kaki",
                value = form.menitJalan,
                onValueChange = { viewModel.onFormChange(form.copy(menitJalan = it)) },
                suffix = "menit",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth(),
            )
            RawatTextField(
                label = "Senam",
                value = form.menitSenam,
                onValueChange = { viewModel.onFormChange(form.copy(menitSenam = it)) },
                suffix = "menit",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth(),
            )
            RawatTextField(
                label = "Istirahat",
                value = form.jamIstirahat,
                onValueChange = { viewModel.onFormChange(form.copy(jamIstirahat = it)) },
                suffix = "jam",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.fillMaxWidth(),
            )
            viewModel.errorMessage?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            RawatButton(
                text = if (editing) "Perbarui & Cek Deviasi" else "Cek Deviasi",
                onClick = viewModel::submit,
                modifier = Modifier.fillMaxWidth(),
            )
            if (editing) {
                RawatButton(
                    text = "Batal",
                    onClick = viewModel::cancelEdit,
                    style = RawatButtonStyle.Outlined,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        viewModel.result?.let { r ->
            val lines = buildList {
                add("Total gerak ${r.totalGerak} menit dari target 30 menit")
                if (r.penurunan > 0) add("Turun ${r.penurunan} menit dibanding data kemarin")
                r.peringatan?.let { add(it) }
            }
            RawatResultCard(
                label = "Estimasi kondisi",
                headline = "Status: ${r.kondisi.label}",
                tone = r.kondisi.tone(),
                lines = lines,
                footer = r.rekomendasi,
            )
        }

        SectionTitle("Riwayat Log Aktivitas")
        if (viewModel.logs.isEmpty()) {
            EmptyState("Belum ada log aktivitas.")
        } else {
            viewModel.logs.asReversed().forEach { l ->
                RawatHistoryItem(
                    title = DateUtils.formatDay(l.tanggal),
                    subtitle = "Jalan ${l.menitJalan} · Senam ${l.menitSenam} · Istirahat ${l.jamIstirahat} jam",
                    detail = "Total gerak ${l.totalGerak} menit",
                    badgeText = l.kondisi.label,
                    badgeTone = l.kondisi.tone(),
                    onEdit = { viewModel.startEdit(l) },
                    onDelete = { viewModel.delete(l.id) },
                )
            }
        }
    }
}
