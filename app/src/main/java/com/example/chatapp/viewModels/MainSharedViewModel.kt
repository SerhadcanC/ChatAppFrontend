package com.example.chatapp.viewModels

import com.example.chatapp.connection.RetrofitClient
import com.example.chatapp.models.DMCreate
import com.example.chatapp.models.Room
import com.example.chatapp.models.RoomCreate
import com.example.chatapp.models.UserInfo
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
class MainSharedViewModel : ViewModel() {

    // Session info
    var token: String = ""
    var myUserId: Int = -1
    var myDisplayName: String = ""

    // Rooms
    private val _rooms = MutableStateFlow<List<Room>>(emptyList())
    val rooms: StateFlow<List<Room>> = _rooms

    // Users
    private val _users = MutableStateFlow<List<UserInfo>>(emptyList())
    val users: StateFlow<List<UserInfo>> = _users


    private val _navigateToRoom = MutableStateFlow<Room?>(null)
    val navigateToRoom: StateFlow<Room?> = _navigateToRoom

    // Error
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Loading
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    fun loadRooms() {
        viewModelScope.launch {
            _loading.value = true
            runCatching { RetrofitClient.api.getRooms(token) }
                .onSuccess { if (it.isSuccessful) _rooms.value = it.body() ?: emptyList() }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun loadUsers() {
        viewModelScope.launch {
            runCatching { RetrofitClient.api.listUsers() }
                .onSuccess { if (it.isSuccessful) _users.value = it.body() ?: emptyList() }
        }
    }

    fun createRoom(name: String, memberIds: List<Int> = emptyList()) {
        viewModelScope.launch {
            _loading.value = true
            runCatching { RetrofitClient.api.createRoom(token, RoomCreate(name, memberIds)) }
                .onSuccess { resp ->
                    if (resp.isSuccessful) {
                        loadRooms()
                        _navigateToRoom.value = resp.body()
                    } else _error.value = "Failed to create room"
                }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun startDM(otherUserId: Int) {
        viewModelScope.launch {
            _loading.value = true
            runCatching { RetrofitClient.api.createDM(token, DMCreate(otherUserId)) }
                .onSuccess { resp ->
                    if (resp.isSuccessful) {
                        loadRooms()
                        _navigateToRoom.value = resp.body()
                    } else _error.value = "Failed to start DM"
                }
                .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun clearNavigateToRoom() { _navigateToRoom.value = null }
    fun clearError() { _error.value = null }
}