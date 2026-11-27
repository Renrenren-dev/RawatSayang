package com.rawatsayang.app.ui.screens.common

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rawatsayang.app.data.model.Lansia
import com.rawatsayang.app.data.model.UserAccount
import com.rawatsayang.app.data.repository.RawatSayangRepository
import kotlinx.coroutines.launch
class DashboardViewModel(
    private val repository: RawatSayangRepository,
    private val account: UserAccount,
) : ViewModel() {

    var lansiaList by mutableStateOf<List<Lansia>>(emptyList())
        private set

    var selectedId by mutableStateOf<String?>(null)
        private set

    val selected: Lansia?
        get() = lansiaList.firstOrNull { it.id == selectedId }

    init {
        viewModelScope.launch {
            lansiaList = repository.getLansia(account.lansiaIds)
        }
    }

    fun select(id: String) {
        selectedId = id
    }
}
