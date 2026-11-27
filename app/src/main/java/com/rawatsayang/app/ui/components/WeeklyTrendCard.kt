package com.rawatsayang.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rawatsayang.app.data.model.HealthTrend
import com.rawatsayang.app.domain.WeeklyEvaluation
import com.rawatsayang.app.ui.theme.Spacing
import com.rawatsayang.app.util.DateUtils

//Grafik di Fungsi Weekly
@Composable
fun RawatLineChart(
    values: List<Int>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    gridColor: Color = MaterialTheme.colorScheme.outlineVariant,
) {
    Canvas(modifier.fillMaxWidth().height(150.dp)) {
        if (values.size < 2) return@Canvas
        val minV = (values.min() - 6).toFloat()
        val maxV = (values.max() + 6).toFloat()
        val range = maxV - minV
        val slot = size.width / values.size

        fun px(i: Int) = slot * (i + 0.5f)
        fun py(v: Int) = size.height - ((v - minV) / range) * size.height

        for (g in 0..3) {
            val y = size.height * g / 3f
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }

        val path = Path()
        values.forEachIndexed { i, v ->
            if (i == 0) path.moveTo(px(i), py(v)) else path.lineTo(px(i), py(v))
        }
        drawPath(
            path,
            lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        values.forEachIndexed { i, v ->
            drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(px(i), py(v)))
            drawCircle(lineColor, radius = 4.dp.toPx(), center = Offset(px(i), py(v)))
        }
    }
}

//Laporan Weekly
@Composable
fun WeeklyTrendCard(evaluation: WeeklyEvaluation, modifier: Modifier = Modifier) {
    val tone = evaluation.tren.tone()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        RawatResultCard(
            label = "Tren Kemajuan Kesehatan",
            headline = evaluation.tren.label,
            tone = tone,
            lines = listOf("Rata-rata sistolik mingguan: ${DateUtils.fmt(evaluation.rataRata)} mmHg"),
            footer = if (evaluation.tren == HealthTrend.MENURUN) "Perlu evaluasi medis." else "Pertahankan perawatan saat ini.",
        )
        RawatCard {
            Text("Tekanan darah sistolik 7 hari terakhir", style = MaterialTheme.typography.titleSmall)
            RawatLineChart(evaluation.sistolik)
            Row(Modifier.fillMaxWidth()) {
                evaluation.sistolik.forEachIndexed { i, v ->
                    Column(Modifier.weight(1f)) {
                        Text("${v}", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
                        Text("H${i + 1}", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            RawatStatCard("Awal minggu", DateUtils.fmt(evaluation.rataAwal), "rata-rata H1–H3", RawatTone.Info, Modifier.weight(1f))
            RawatStatCard("Akhir minggu", DateUtils.fmt(evaluation.rataAkhir), "rata-rata H4–H7", tone, Modifier.weight(1f))
        }
    }
}
