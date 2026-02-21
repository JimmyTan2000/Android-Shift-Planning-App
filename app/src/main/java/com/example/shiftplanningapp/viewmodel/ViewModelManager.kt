package com.example.shiftplanningapp.viewmodel

import com.example.shiftplanningapp.data.AppRepository
import com.example.shiftplanningapp.network.WebSocketClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class ViewModelManager(
    val authVM: AuthViewModel,
    val shiftVM: ShiftViewModel,
    val wsClient: WebSocketClient
) {
    companion object {
        fun createAll(): ViewModelManager {
            val appScope = CoroutineScope(Dispatchers.Main)
            val wsClient = WebSocketClient(appScope)
            val repository = AppRepository(wsClient, appScope)

            val authVM = AuthViewModel(repository)
            val shiftVM = ShiftViewModel(repository)

            return ViewModelManager(authVM, shiftVM, wsClient)
        }
    }
}