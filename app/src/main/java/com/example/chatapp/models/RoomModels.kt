package com.example.chatapp.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Room(
    val id: Int,
    val name: String,
    @SerializedName("is_direct") val isDirect: Boolean,
    @SerializedName("last_message") val lastMessage: String? = null,
    @SerializedName("last_message_time") val lastMessageTime: String? = null
) : Parcelable
data class RoomCreate(
    val name: String,
    @SerializedName("member_ids") val memberIds: List<Int> = emptyList()
)

data class DMCreate(
    @SerializedName("other_user_id") val otherUserId: Int
)