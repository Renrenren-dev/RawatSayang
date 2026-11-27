package com.rawatsayang.app.ui.screens.perawat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import com.rawatsayang.app.data.model.VitalStatus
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
import com.rawatsayang.app.ui.theme.Spacing
import com.rawatsayang.app.util.DateUtils
private const val EMERGENCY_NUMBER = "119"

@Composable
fun VitalTab(
    lansia: Lansia,
    modifier: Modifier = Modifier,
    viewModel: VitalViewModel = repositoryViewModel { VitalViewModel(it) },
) {
    val uriHandler = LocalUriHandler.current
    LaunchedEffect(lansia.id) { viewModel.load(lansia.id) }

    val form = viewModel.form
    val editing = viewModel.editingId != null

    ScreenColumn(modifier) {
        ScreenHeading("Evaluasi TTV")

        RawatCard {
            Text(
                if (editing) "Ubah pencatatan" else "Pencatatan baru",
                style = MaterialTheme.typography.titleMedium,
            )
            RawatTextField(
                label = "Tekanan Darah",
                value = form.sistolik,
                onValueChange = { viewModel.onFormChange(form.copy(sistolik = it)) },
                suffix = "mmHg",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth(),
            )
            RawatTextField(
                label = "Gula Darah",
                value = form.gulaDarah,
                onValueChange = { viewModel.onFormChange(form.copy(gulaDarah = it)) },
                suffix = "mg/dL",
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
            RawatTextField(
                label = "Jam Tidur",
                value = form.jamTidur,
                onValueChange = { viewModel.onFormChange(form.copy(jamTidur = it)) },
                suffix = "jam",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.fillMaxWidth(),
            )
            viewModel.errorMessage?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            RawatButton(
                text = if (editing) "Perbarui & Evaluasi" else "Evaluasi",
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
            RawatResultCard(
                label = "${r.poinBahaya} poin bahaya",
                headline = "Status: ${r.status.label}",
                tone = r.status.tone(),
                footer = when (r.status) {
                    VitalStatus.KRITIS -> "Segera hubungi tenaga medis!"
                    VitalStatus.WASPADA -> "Perlu pemeriksaan medis lebih lanjut."
                    VitalStatus.NORMAL -> "Seluruh tanda vital dalam batas normal."
                },
                action = if (r.status == VitalStatus.KRITIS) {
                    {
                        Text(
                            "Telepon $EMERGENCY_NUMBER",
                            modifier = Modifier.clickable { uriHandler.openUri("tel:$EMERGENCY_NUMBER") },
                            style = MaterialTheme.typography.titleSmall.copy(textDecoration = TextDecoration.Underline),
                        )
                    }
                } else null,
                lines = if (r.status == VitalStatus.NORMAL) emptyList() else r.catatan,
            )
        }

        SectionTitle("Riwayat Pencatatan")
        if (viewModel.records.isEmpty()) {
            EmptyState("Belum ada pencatatan tanda vital.")
        } else {
            viewModel.records.asReversed().forEach { r ->
                RawatHistoryItem(
                    title = DateUtils.formatFull(r.tanggal),
                    subtitle = "TD ${r.sistolik} · Gula ${r.gulaDarah} · ${r.suhu}°C · Tidur ${r.jamTidur} jam",
                    detail = "${r.poinBahaya} poin bahaya",
                    badgeText = r.status.label,
                    badgeTone = r.status.tone(),
                    onEdit = { viewModel.startEdit(r) },
                    onDelete = { viewModel.delete(r.id) },
                )
            }
        }
    }
}
