package com.rawatsayang.app.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.rawatsayang.app.data.model.ActivityCondition
import com.rawatsayang.app.data.model.HealthTrend
import com.rawatsayang.app.data.model.PortionCondition
import com.rawatsayang.app.data.model.VitalStatus
import com.rawatsayang.app.ui.theme.rawat

//Warna untuk Kondisi Evaluasi
enum class RawatTone { Success, Warning, Danger, Info }

@Composable
fun RawatTone.container(): Color = when (this) {
    RawatTone.Success -> MaterialTheme.rawat.successContainer
    RawatTone.Warning -> MaterialTheme.rawat.warningContainer
    RawatTone.Danger -> MaterialTheme.rawat.dangerContainer
    RawatTone.Info -> MaterialTheme.colorScheme.primary
}

@Composable
fun RawatTone.content(): Color = when (this) {
    RawatTone.Success -> MaterialTheme.rawat.onSuccessContainer
    RawatTone.Warning -> MaterialTheme.rawat.onWarningContainer
    RawatTone.Danger -> MaterialTheme.rawat.onDangerContainer
    RawatTone.Info -> MaterialTheme.colorScheme.onPrimary
}

@Composable
fun RawatTone.accent(): Color = when (this) {
    RawatTone.Success -> MaterialTheme.rawat.success
    RawatTone.Warning -> MaterialTheme.rawat.warning
    RawatTone.Danger -> MaterialTheme.rawat.danger
    RawatTone.Info -> MaterialTheme.colorScheme.primary
}

fun VitalStatus.tone(): RawatTone = when (this) {
    VitalStatus.NORMAL -> RawatTone.Success
    VitalStatus.WASPADA -> RawatTone.Warning
    VitalStatus.KRITIS -> RawatTone.Danger
}

fun ActivityCondition.tone(): RawatTone = when (this) {
    ActivityCondition.AKTIF_BUGAR -> RawatTone.Success
    ActivityCondition.KURANG_AKTIF -> RawatTone.Warning
    ActivityCondition.SANGAT_PASIF -> RawatTone.Danger
}

fun PortionCondition.tone(): RawatTone = when (this) {
    PortionCondition.BUGAR -> RawatTone.Success
    PortionCondition.SETENGAH_BUGAR -> RawatTone.Warning
    PortionCondition.TIDAK_LAYAK -> RawatTone.Danger
}

fun HealthTrend.tone(): RawatTone = when (this) {
    HealthTrend.MEMBAIK -> RawatTone.Success
    HealthTrend.MENURUN -> RawatTone.Danger
}
