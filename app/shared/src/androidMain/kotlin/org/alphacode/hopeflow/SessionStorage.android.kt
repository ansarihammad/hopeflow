package org.alphacode.hopeflow

import android.content.Context
import android.content.SharedPreferences

actual object SessionStorage {

    private const val PREFS_NAME = "hopeflow_session"
    private const val KEY_REFRESH_TOKEN = "refresh_token"

    private var preferences: SharedPreferences? = null

    fun initialize(context: Context) {
        preferences = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )
    }

    actual fun saveRefreshToken(token: String) {
        preferences?.edit()
            ?.putString(KEY_REFRESH_TOKEN, token)
            ?.apply()
    }

    actual fun getRefreshToken(): String? {
        return preferences?.getString(KEY_REFRESH_TOKEN, null)
    }

    actual fun clearRefreshToken() {
        preferences?.edit()
            ?.remove(KEY_REFRESH_TOKEN)
            ?.apply()
    }
}