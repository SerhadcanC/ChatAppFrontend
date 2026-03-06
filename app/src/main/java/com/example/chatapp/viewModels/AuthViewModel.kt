package com.example.chatapp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.connection.RetrofitClient
import com.example.chatapp.models.LoginRequest
import com.example.chatapp.models.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(
        val token: String,
        val userId: Int,
        val username: String,
        val displayName: String
    ) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Fill in all fields")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            runCatching { RetrofitClient.api.login(LoginRequest(username, password)) }
                .onSuccess { resp ->
                    if (resp.isSuccessful) {
                        val b = resp.body()!!
                        _uiState.value = AuthUiState.Success(b.token, b.userId, b.username, b.displayName)
                    } else {
                        _uiState.value = AuthUiState.Error("Incorrect username or password")
                    }
                }
                .onFailure { _uiState.value = AuthUiState.Error("Connection error: ${it.message}") }
        }
    }

    fun register(username: String, password: String, displayName: String) {
        if (username.isBlank() || password.isBlank() || displayName.isBlank()) {
            _uiState.value = AuthUiState.Error("Fill in all fields")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Password must be at least 6 characters long")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            runCatching {
                RetrofitClient.api.register(RegisterRequest(username, password, displayName))
            }
                .onSuccess { resp ->
                    if (resp.isSuccessful) {
                        val b = resp.body()!!
                        _uiState.value = AuthUiState.Success(b.token, b.userId, b.username, b.displayName)
                    } else {
                        _uiState.value = AuthUiState.Error("Username already exists")
                    }
                }
                .onFailure { _uiState.value = AuthUiState.Error("Connection error: ${it.message}") }
        }
    }

    fun resetState() { _uiState.value = AuthUiState.Idle }
}