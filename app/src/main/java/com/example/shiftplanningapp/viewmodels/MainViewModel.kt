package com.example.shiftplanningapp.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class MainViewModel : ViewModel() {
    var selectedView by mutableStateOf("Home")
        private set

    val views = listOf("Home", "Login","Register","Profile","Calender") //To add

    fun selectView(view: String) {
        if (views.contains(view)) selectedView = view
    }
}
