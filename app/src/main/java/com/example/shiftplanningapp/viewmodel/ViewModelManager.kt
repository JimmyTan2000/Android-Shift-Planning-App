package com.example.shiftplanningapp.viewmodel

class ViewModelManager(
    val authVM: AuthViewModel,
    val shiftVM: ShiftViewModel,
    val webSocketVM: WebSocketViewModel
) {
    companion object {
        fun createAll(): ViewModelManager {
            val wsVM = WebSocketViewModel()
            val authVM = AuthViewModel(wsVM)
            val shiftVM = ShiftViewModel(wsVM, authVM)
            return ViewModelManager(authVM, shiftVM, wsVM)
        }
    }
}