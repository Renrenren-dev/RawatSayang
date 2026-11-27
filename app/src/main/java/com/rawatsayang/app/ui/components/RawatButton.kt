package com.rawatsayang.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rawatsayang.app.ui.theme.Sizes
import com.rawatsayang.app.ui.theme.rawat

enum class RawatButtonStyle { Filled, Outlined, Tonal }

@Composable
fun RawatButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: RawatButtonStyle = RawatButtonStyle.Filled,
    enabled: Boolean = true,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val cs = MaterialTheme.colorScheme
    val x = MaterialTheme.rawat

    val container = when {
        !enabled -> x.disabledContainer
        style == RawatButtonStyle.Filled -> if (pressed) x.primaryPressed else cs.primary
        style == RawatButtonStyle.Tonal -> if (pressed) cs.secondary else cs.primaryContainer
        else -> if (pressed) x.outlinedPressed else Color.Transparent
    }
    val content = when {
        !enabled -> x.onDisabled
        style == RawatButtonStyle.Filled -> cs.onPrimary
        else -> cs.onPrimaryContainer
    }
    val border = if (style == RawatButtonStyle.Outlined && enabled)
        BorderStroke(1.5.dp, cs.primary) else null

    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = Sizes.buttonHeight),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = border,
        interactionSource = source,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container,
            disabledContentColor = content,
        ),
        elevation = null,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
