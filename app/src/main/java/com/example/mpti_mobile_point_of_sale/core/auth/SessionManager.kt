package com.example.mpti_mobile_point_of_sale.core.auth

import android.content.Context
import android.content.SharedPreferences
import com.example.mpti_mobile_point_of_sale.data.local.JenisAkun
import java.util.concurrent.TimeUnit

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "auth_session_pref"
        private const val KEY_ACCOUNT_ID = "account_id"
        private const val KEY_TOKO_ID = "toko_id"
        private const val KEY_ACCOUNT_TYPE = "account_type"
        private const val KEY_LAST_ACTIVE_TIME = "last_active_time"
        private val SESSION_DURATION_MS = TimeUnit.DAYS.toMillis(5)
    }

    fun saveSession(accountId: String, tokoId: String, accountType: JenisAkun) {
        prefs.edit().apply {
            putString(KEY_ACCOUNT_ID, accountId)
            putString(KEY_TOKO_ID, tokoId)
            putString(KEY_ACCOUNT_TYPE, accountType.name)
            putLong(KEY_LAST_ACTIVE_TIME, System.currentTimeMillis())
            apply()
        }
    }

    fun getAccountId(): String? = prefs.getString(KEY_ACCOUNT_ID, null)
    fun getTokoId(): String? = prefs.getString(KEY_TOKO_ID, null)
    fun getAccountType(): JenisAkun? =
        prefs.getString(KEY_ACCOUNT_TYPE, null)?.let { runCatching { JenisAkun.valueOf(it) }.getOrNull() }

    fun isSessionValid(): Boolean {
        if (getAccountType() == null) {
            clearSession()
            return false
        }
        val lastActiveTime = prefs.getLong(KEY_LAST_ACTIVE_TIME, 0L)
        if (lastActiveTime == 0L) return false
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastActiveTime <= SESSION_DURATION_MS) {
            prefs.edit().putLong(KEY_LAST_ACTIVE_TIME, currentTime).apply()
            return true
        }
        clearSession()
        return false
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
