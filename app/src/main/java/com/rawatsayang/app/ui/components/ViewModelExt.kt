package com.rawatsayang.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rawatsayang.app.data.repository.RawatSayangRepository

//Helper
@Composable
inline fun <reified VM : ViewModel> repositoryViewModel(
    key: String? = null,
    crossinline create: (RawatSayangRepository) -> VM,
): VM {
    val context = LocalContext.current.applicationContext
    return viewModel(
        key = key,
        factory = viewModelFactory {
            initializer { create(RawatSayangRepository.get(context)) }
        },
    )
}
