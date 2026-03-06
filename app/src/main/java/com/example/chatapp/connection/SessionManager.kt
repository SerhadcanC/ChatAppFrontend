package com.example.chatapp.connection

import android.content.Context
import androidx.core.content.edit

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("chat_pref", Context.MODE_PRIVATE)

    fun save(token: String, userId: Int, username: String, displayName: String) {
        prefs.edit {
            putString("token", token)
            putInt("userId", userId)
            putString("username", username)
            putString("displayName", displayName)
        }
    }

    fun getToken(): String?         = prefs.getString("token", null)
    fun getUserId(): Int            = prefs.getInt("userId", -1)
    fun getUsername(): String?      = prefs.getString("username", null)
    fun getDisplayName(): String?   = prefs.getString("displayName", null)
    fun isLoggedIn(): Boolean       = getToken() != null
    fun clear()                     = prefs.edit { clear() }
}