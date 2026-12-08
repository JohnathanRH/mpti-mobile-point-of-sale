package com.example.mpti_mobile_point_of_sale.core.auth

import android.content.Context
import android.content.SharedPreferences
import java.util.concurrent.TimeUnit

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "auth_session_pref"
        private const val KEY_PENGGUNA_ID = "pengguna_id"
        private const val KEY_TOKO_ID = "toko_id"
        private const val KEY_LAST_ACTIVE_TIME = "last_active_time"
        private val SESSION_DURATION_MS = TimeUnit.DAYS.toMillis(5)
    }

    fun saveSession(penggunaId: String, tokoId: String) {
        prefs.edit().apply {
            putString(KEY_PENGGUNA_ID, penggunaId)
            putString(KEY_TOKO_ID, tokoId)
            putLong(KEY_LAST_ACTIVE_TIME, System.currentTimeMillis())
            apply()
        }
    }

    fun getPenggunaId(): String? = prefs.getString(KEY_PENGGUNA_ID, null)
    fun getTokoId(): String? = prefs.getString(KEY_TOKO_ID, null)

    fun isSessionValid(): Boolean {
        val lastActiveTime = prefs.getLong(KEY_LAST_ACTIVE_TIME, 0L)
        if (lastActiveTime == 0L) return false

        val currentTime = System.currentTimeMillis()
        if (currentTime - lastActiveTime <= SESSION_DURATION_MS) {
            // Extend the session
            prefs.edit().putLong(KEY_LAST_ACTIVE_TIME, currentTime).apply()
            return true
        } else {
            // Session expired, clear it
            clearSession()
            return false
        }
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
