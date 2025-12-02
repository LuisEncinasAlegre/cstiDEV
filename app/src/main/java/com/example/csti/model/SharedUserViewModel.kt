package com.example.csti.model

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SharedUserViewModel : ViewModel() {
    private val _username = MutableStateFlow("")
    val username: StateFlow<String> get() = _username

    // Método para establecer el nombre de usuario
    fun setUsername(username: String) {
        _username.value = username
    }
}
