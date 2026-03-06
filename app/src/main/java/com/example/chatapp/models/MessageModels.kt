package com.example.chatapp.models

import com.google.gson.annotations.SerializedName

data class Message(
    val id: Int? = null,
    @SerializedName("room_id") val roomId: Int? = null,
    val sender: String = "",
    @SerializedName("sender_id") val senderId: Int = 0,
    val content: String = "",
    val timestamp: String = "",
    val type: String? = null    // "message" || "system"
)
