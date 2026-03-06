package com.example.chatapp.connection

import android.util.Log
import com.example.chatapp.models.Message
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import okhttp3.OkHttpClient
import okhttp3.*

class ChatWebSocketManager {

    private val gson = Gson()
    private val client = OkHttpClient()
    private var webSocket: WebSocket? = null

    sealed class WsEvent {
        data class NewMessage(val message: Message) : WsEvent()
        data class SystemMessage(val text: String) : WsEvent()
        data class StateChange(val state: State) : WsEvent()
    }

    enum class State { CONNECTING, OPEN, CLOSED, FAILED }

    private val _events = MutableSharedFlow<WsEvent>(extraBufferCapacity = 128)
    val events: SharedFlow<WsEvent> = _events

    fun connect(roomId: Int, token: String) {
        val url = RetrofitClient.BASE_URL
            .replace("http://", "ws://")
            .replace("https://", "wss://")
            .let { "${it}ws/$roomId?token=$token" }

        _events.tryEmit(WsEvent.StateChange(State.CONNECTING))
        webSocket = client.newWebSocket(
            Request.Builder().url(url).build(),
            object : WebSocketListener() {

                override fun onOpen(webSocket: WebSocket, response: Response) =   // ws → webSocket
                    _events.tryEmit(WsEvent.StateChange(State.OPEN)).let {}

                override fun onMessage(webSocket: WebSocket, text: String) {      // ws → webSocket
                    Log.d("WS", text)
                    runCatching {
                        val msg = gson.fromJson(text, Message::class.java)
                        when (msg.type) {
                            "system" -> _events.tryEmit(WsEvent.SystemMessage(msg.content))
                            else     -> _events.tryEmit(WsEvent.NewMessage(msg))
                        }
                    }
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {  // ws → webSocket
                    webSocket.close(1000, null)
                    _events.tryEmit(WsEvent.StateChange(State.CLOSED))
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) =  // ws → webSocket
                    _events.tryEmit(WsEvent.StateChange(State.FAILED)).let {}
            }
        )
    }

    fun send(content: String) {
        webSocket?.send(gson.toJson(mapOf("content" to content)))
    }

    fun disconnect() {
        webSocket?.close(1000, null)
        webSocket = null
    }
}