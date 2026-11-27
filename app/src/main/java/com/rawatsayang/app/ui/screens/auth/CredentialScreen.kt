package com.rawatsayang.app.ui.screens.auth

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rawatsayang.app.data.model.UserRole
import com.rawatsayang.app.ui.components.RawatButton
import com.rawatsayang.app.ui.components.RawatButtonStyle
import com.rawatsayang.app.ui.components.RawatTextField
import com.rawatsayang.app.ui.theme.Spacing
import com.rawatsayang.app.ui.theme.WaveBottomShape

@Composable
fun CredentialScreen(
    role: UserRole,
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onBack: () -> Unit,
    onInputChanged: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val roleLabel = if (role == UserRole.PERAWAT) "PERAWAT" else "KELUARGA LANSIA"
    val hint = if (role == UserRole.PERAWAT) "perawat / perawat123" else "keluarga / keluarga123"

    BackHandler(onBack = onBack)

    Column(
        modifier
            .fillMaxSize()
            .background(cs.background)
            .verticalScroll(rememberScrollState())
            .imePadding(),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(WaveBottomShape)
                .background(cs.primary),
        ) {
            Row(
                Modifier.statusBarsPadding().padding(start = Spacing.xxxl, top = Spacing.xxl),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = cs.onPrimary, modifier = Modifier.size(36.dp))
                Spacer(Modifier.width(Spacing.md))
                Text("RawatSayang", style = MaterialTheme.typography.titleMedium, color = cs.onPrimary)
            }
            Column(
                Modifier.align(Alignment.Center).padding(horizontal = Spacing.xxxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Login sebagai", style = MaterialTheme.typography.titleMedium, color = cs.onPrimary)
                Text(
                    roleLabel,
                    style = MaterialTheme.typography.headlineLarge,
                    color = cs.onPrimary,
                    textAlign = TextAlign.Center,
                )
            }
        }

        Column(
            Modifier
                .fillMaxWidth(0.76f)
                .align(Alignment.CenterHorizontally)
                .padding(top = Spacing.xl)
                .navigationBarsPadding(),
        ) {
            RawatTextField(
                label = "Nama Pengguna",
                value = username,
                onValueChange = { username = it; onInputChanged() },
                placeholder = "Input disini",
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(Spacing.lg))
            RawatTextField(
                label = "Kata Sandi",
                value = password,
                onValueChange = { password = it; onInputChanged() },
                placeholder = "Input disini",
                isPassword = true,
                isError = errorMessage != null,
                supportingText = errorMessage,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(Spacing.xl))
            RawatButton(
                text = if (isLoading) "MEMPROSES..." else "MASUK",
                onClick = { onLogin(username, password) },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(Spacing.md))
            RawatButton(
                text = "KEMBALI",
                onClick = onBack,
                style = RawatButtonStyle.Outlined,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Akun demo: $hint",
                modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.lg),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
