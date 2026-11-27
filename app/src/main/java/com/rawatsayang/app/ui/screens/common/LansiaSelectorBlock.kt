package com.rawatsayang.app.ui.screens.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.ui.components.LansiaDropdown
import com.rawatsayang.app.ui.theme.Spacing
@Composable
fun LansiaSelectorBlock(
    title: String,
    lansiaList: List<Lansia>,
    selected: Lansia?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth(), color = cs.primary, contentColor = cs.onPrimary) {
        Column(Modifier.padding(horizontal = Spacing.xxxl, vertical = Spacing.xxxl)) {
            Text(
                title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Column(Modifier.padding(top = Spacing.xxl)) {
                LansiaDropdown(lansiaList, selected, onSelect)
            }
        }
    }
}
