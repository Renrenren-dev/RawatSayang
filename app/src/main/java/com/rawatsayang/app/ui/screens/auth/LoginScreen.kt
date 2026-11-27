package com.rawatsayang.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rawatsayang.app.data.model.UserRole
import com.rawatsayang.app.ui.components.RawatButton
import com.rawatsayang.app.ui.theme.Spacing
import com.rawatsayang.app.ui.theme.WaveBottomShape

@Composable
fun LoginScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onRoleSelected: (UserRole) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme

    Column(modifier.fillMaxSize().background(cs.background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.58f)
                .clip(WaveBottomShape)
                .background(cs.primary),
        ) {
            Column(Modifier.statusBarsPadding().padding(start = Spacing.xxxl, top = Spacing.xxl)) {
                Text("Rawat", style = MaterialTheme.typography.headlineLarge, color = cs.onPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.width(Spacing.sm))
                    Text("Sayang", style = MaterialTheme.typography.headlineLarge, color = cs.onPrimary)
                }
            }
            Text(
                "Halo! Apa kabar hari ini?",
                modifier = Modifier.align(Alignment.Center).padding(horizontal = Spacing.xxxl),
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp, lineHeight = 44.sp),
                color = cs.onPrimary,
                textAlign = TextAlign.Center,
            )
        }

        Column(
            modifier = Modifier.weight(0.42f).fillMaxWidth().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            Spacer(Modifier.height(Spacing.xxxl))
            Column(Modifier.fillMaxWidth(0.68f)) {
                Text("Login sebagai:", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
                Spacer(Modifier.height(Spacing.md))
                RawatButton(
                    text = "PERAWAT",
                    onClick = { onRoleSelected(UserRole.PERAWAT) },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(Spacing.lg))
                RawatButton(
                    text = "KELUARGA LANSIA",
                    onClick = { onRoleSelected(UserRole.KELUARGA) },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (errorMessage != null) {
                    Text(
                        errorMessage,
                        modifier = Modifier.padding(top = Spacing.md),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.error,
                    )
                }
            }
        }
    }
}
