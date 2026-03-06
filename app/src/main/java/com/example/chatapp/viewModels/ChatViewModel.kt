package com.example.chatapp.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.connection.ChatWebSocketManager
import com.example.chatapp.connection.RetrofitClient
import com.example.chatapp.models.Message
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val wsManager = ChatWebSocketManager()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _systemEvent = MutableStateFlow<String?>(null)
    val systemEvent: StateFlow<String?> = _systemEvent

    val wsState: SharedFlow<ChatWebSocketManager.WsEvent> = wsManager.events

    fun init(roomId: Int, token: String) {
        // Load history
        viewModelScope.launch {
            runCatching { RetrofitClient.api.getMessages(roomId) }
                .onSuccess { resp ->
                    if (resp.isSuccessful) _messages.value = resp.body() ?: emptyList()
                }
        }

        // Collect WebSocket events
        viewModelScope.launch {
            wsManager.events.collect { event ->
                when (event) {
                    is ChatWebSocketManager.WsEvent.NewMessage ->
                        _messages.value += event.message
                    is ChatWebSocketManager.WsEvent.SystemMessage ->
                        _systemEvent.value = event.text
                    else -> Unit
                }
            }
        }
        wsManager.connect(roomId, token)
    }

    fun send(content: String) {
        if (content.isNotBlank()) wsManager.send(content.trim())
    }

    fun clearSystemEvent() { _systemEvent.value = null }

    override fun onCleared() {
        super.onCleared()
        wsManager.disconnect()
    }
}