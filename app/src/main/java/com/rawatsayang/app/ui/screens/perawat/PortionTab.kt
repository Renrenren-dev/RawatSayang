package com.rawatsayang.app.ui.screens.perawat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.data.model.SleepQuality
import com.rawatsayang.app.ui.components.EmptyState
import com.rawatsayang.app.ui.components.RawatButton
import com.rawatsayang.app.ui.components.RawatButtonStyle
import com.rawatsayang.app.ui.components.RawatCard
import com.rawatsayang.app.ui.components.RawatChoiceRow
import com.rawatsayang.app.ui.components.RawatHistoryItem
import com.rawatsayang.app.ui.components.RawatResultCard
import com.rawatsayang.app.ui.components.RawatStatCard
import com.rawatsayang.app.ui.components.RawatTextField
import com.rawatsayang.app.ui.components.RawatTone
import com.rawatsayang.app.ui.components.ScreenColumn
import com.rawatsayang.app.ui.components.ScreenHeading
import com.rawatsayang.app.ui.components.SectionTitle
import com.rawatsayang.app.ui.components.repositoryViewModel
import com.rawatsayang.app.ui.components.tone
import com.rawatsayang.app.ui.theme.Spacing
import com.rawatsayang.app.util.DateUtils

@Composable
fun PortionTab(
    lansia: Lansia,
    modifier: Modifier = Modifier,
    viewModel: PortionViewModel = repositoryViewModel { PortionViewModel(it) },
) {
    LaunchedEffect(lansia.id) { viewModel.load(lansia.id) }

    val form = viewModel.form
    val editing = viewModel.editingId != null
    val sleepOptions = SleepQuality.entries

    ScreenColumn(modifier) {
        ScreenHeading(
            "Porsi Olahraga",
            "Tentukan kuota aktivitas aman pagi ini untuk ${lansia.nama}."
        )

        RawatCard {
            Text(
                if (editing) "Ubah jadwal" else "Kondisi pagi ini",
                style = MaterialTheme.typography.titleMedium,
            )
            RawatTextField(
                label = "Tekanan Darah",
                value = form.tekananDarah,
                onValueChange = { viewModel.onFormChange(form.copy(tekananDarah = it)) },
                suffix = "mmHg",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth(),
            )
            RawatTextField(
                label = "Suhu Tubuh",
                value = form.suhu,
                onValueChange = { viewModel.onFormChange(form.copy(suhu = it)) },
                suffix = "°C",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.fillMaxWidth(),
            )
            RawatChoiceRow(
                label = "Kualitas Tidur Semalam",
                options = sleepOptions.map { it.label },
                selectedIndex = sleepOptions.indexOf(form.tidur),
                onSelect = { viewModel.onFormChange(form.copy(tidur = sleepOptions[it])) },
            )
            viewModel.errorMessage?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            RawatButton(
                text = "Hitung Porsi",
                onClick = viewModel::calculate,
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
            RawatResultCard(
                label = "Kondisi sebelum beraktivitas",
                headline = r.kondisi.label,
                tone = r.kondisi.tone(),
                footer = r.fokus,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                RawatStatCard(
                    "Jalan kaki",
                    "${r.jalanMenit}",
                    "menit",
                    RawatTone.Info,
                    Modifier.weight(1f)
                )
                RawatStatCard(
                    "Senam",
                    "${r.senamMenit}",
                    "menit",
                    RawatTone.Info,
                    Modifier.weight(1f)
                )
            }
            RawatButton(
                text = if (editing) "Perbarui Jadwal" else "Simpan ke Jadwal",
                onClick = viewModel::save,
                style = RawatButtonStyle.Tonal,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        viewModel.savedMessage?.let {
            Text(
                it,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        SectionTitle("Jadwal Kegiatan Tersimpan")
        if (viewModel.schedules.isEmpty()) {
            EmptyState("Belum ada jadwal kegiatan.")
        } else {
            viewModel.schedules.asReversed().forEach { s ->
                RawatHistoryItem(
                    title = DateUtils.formatDay(s.tanggal),
                    subtitle = "TD ${s.tekananDarah} · ${s.suhu}°C · ${s.kualitasTidur.label}",
                    detail = "Jalan ${s.jalanMenit} menit · Senam ${s.senamMenit} menit",
                    badgeText = s.kondisi.label,
                    badgeTone = s.kondisi.tone(),
                    onEdit = { viewModel.startEdit(s) },
                    onDelete = { viewModel.delete(s.id) },
                )
            }
        }
    }
}
