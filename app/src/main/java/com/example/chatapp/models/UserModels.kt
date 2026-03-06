package com.example.chatapp.models

import com.google.gson.annotations.SerializedName

data class UserInfo(
    @SerializedName("user_id") val userId: Int,
    val username: String,
    @SerializedName("display_name") val displayName: String,
)
