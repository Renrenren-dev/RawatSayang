package com.rawatsayang.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.rawatsayang.app.ui.theme.Sizes

data class RawatNavItem(val label: String, val icon: ImageVector)
@Composable
fun RawatNavigationBar(
    items: List<RawatNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().background(cs.primary).navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(Sizes.navBarHeight),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            items.forEachIndexed { i, item ->
                val selected = i == selectedIndex
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(Sizes.navBarHeight)
                        .background(if (selected) cs.background else cs.primary)
                        .clickable { onSelect(i) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        item.icon,
                        contentDescription = item.label,
                        tint = if (selected) cs.onBackground else cs.onPrimary,
                        modifier = Modifier.size(Sizes.navIcon + 4.dp),
                    )
                }
            }
        }
    }
}
