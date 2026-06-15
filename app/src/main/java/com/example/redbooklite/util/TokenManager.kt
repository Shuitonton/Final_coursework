package com.example.redbooklite.util

import android.content.Context
import android.content.SharedPreferences
import com.example.redbooklite.RedBookApp

object TokenManager {

    private val prefs: SharedPreferences by lazy {
        RedBookApp.instance.getSharedPreferences("auth", Context.MODE_PRIVATE)
    }

    var token: String?
        get() = prefs.getString("token", null)
        set(value) = prefs.edit().putString("token", value).apply()

    var userId: Long
        get() = prefs.getLong("user_id", 0)
        set(value) = prefs.edit().putLong("user_id", value).apply()

    var username: String?
        get() = prefs.getString("username", null)
        set(value) = prefs.edit().putString("username", value).apply()

    var avatarUrl: String?
        get() = prefs.getString("avatar_url", null)
        set(value) = prefs.edit().putString("avatar_url", value).apply()

    val isLoggedIn: Boolean get() = !token.isNullOrEmpty()

    fun clear() {
        prefs.edit().clear().apply()
    }
}
