package com.rawatsayang.app.ui.screens.keluarga

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.rawatsayang.app.data.model.UserAccount
import com.rawatsayang.app.ui.components.PilihLansiaHint
import com.rawatsayang.app.ui.components.RawatNavItem
import com.rawatsayang.app.ui.components.RawatNavigationBar
import com.rawatsayang.app.ui.components.RawatTopBar
import com.rawatsayang.app.ui.components.repositoryViewModel
import com.rawatsayang.app.ui.screens.common.DashboardViewModel
import com.rawatsayang.app.ui.screens.common.LansiaSelectorBlock
import com.rawatsayang.app.ui.theme.Spacing

@Composable
fun KeluargaMainScreen(
    account: UserAccount,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dashboard: DashboardViewModel = repositoryViewModel(key = "dashboard-${account.username}") {
        DashboardViewModel(it, account)
    }
    val keluarga: KeluargaViewModel = repositoryViewModel { KeluargaViewModel(it) }
    var selectedTab by remember { mutableIntStateOf(0) }

    val navItems = listOf(
        RawatNavItem("Status & Tren Kesehatan", Icons.Filled.HealthAndSafety),
        RawatNavItem("Panduan Aktivitas", Icons.AutoMirrored.Filled.DirectionsWalk),
    )
    val titles = listOf("Status & Tren Kesehatan", "Panduan Aktivitas")

    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        RawatTopBar(onLogout = onLogout)
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(Spacing.lg))
            LansiaSelectorBlock(
                title = "Siapa yang ingin anda lihat?",
                lansiaList = dashboard.lansiaList,
                selected = dashboard.selected,
                onSelect = dashboard::select,
            )
            val lansia = dashboard.selected
            if (lansia == null) {
                PilihLansiaHint(titles[selectedTab])
            } else {
                when (selectedTab) {
                    0 -> KeluargaStatusTab(lansia, keluarga)
                    1 -> KeluargaGuideTab(lansia, keluarga)
                }
            }
        }
        RawatNavigationBar(items = navItems, selectedIndex = selectedTab, onSelect = { selectedTab = it })
    }
}
