package com.lks.kopinusantara.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    companion object {
        private const val PREF_NAME       = "KopiNusantaraSession"
        private const val KEY_IS_LOGGED   = "isLoggedIn"
        private const val KEY_USER_ID     = "userId"
        private const val KEY_FULL_NAME   = "fullName"
        private const val KEY_EMAIL       = "email"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /** Simpan session setelah login berhasil. */
    fun saveSession(userId: Int, fullName: String, email: String) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED, true)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_FULL_NAME, fullName)
            .putString(KEY_EMAIL, email)
            .apply()
    }

    /** Cek apakah user sudah login. */
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED, false)

    /** Ambil User ID. */
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    /** Ambil Full Name. */
    fun getFullName(): String = prefs.getString(KEY_FULL_NAME, "") ?: ""

    /** Ambil Email. */
    fun getEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    /** Hapus semua data session (logout). */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
