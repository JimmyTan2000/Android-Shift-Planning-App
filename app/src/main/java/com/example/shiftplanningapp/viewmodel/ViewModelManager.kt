package com.example.shiftplanningapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

class ViewModelManager(
    val authVM: AuthViewModel,
    val shiftVM: ShiftViewModel,
    val webSocketVM: WebSocketViewModel
) {
    companion object {
        fun createAll(): ViewModelManager {
            val wsVM = WebSocketViewModel()
            val authVM = AuthViewModel(wsVM)
            val shiftVM = ShiftViewModel()
            return ViewModelManager(authVM, shiftVM, wsVM)
        }
    }
}
