package com.example.goweskuy.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREF_NAME,
        Context.MODE_PRIVATE
    )

    fun simpanSesi(
        accessToken: String,
        refreshToken: String,
        penggunaId: Int,
        nim: String,
        namaLengkap: String,
        peran: String
    ) {
        val editor = prefs.edit()
        editor.putString(KEY_ACCESS_TOKEN, accessToken)
        editor.putString(KEY_REFRESH_TOKEN, refreshToken)
        editor.putInt(KEY_PENGGUNA_ID, penggunaId)
        editor.putString(KEY_NIM, nim)
        editor.putString(KEY_NAMA_LENGKAP, namaLengkap)
        editor.putString(KEY_PERAN, peran)
        editor.apply()
    }

    fun updateAccessToken(accessToken: String) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, accessToken).apply()
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun getPenggunaId(): Int = prefs.getInt(KEY_PENGGUNA_ID, 0)

    fun getNim(): String = prefs.getString(KEY_NIM, "") ?: ""

    fun getNamaLengkap(): String = prefs.getString(KEY_NAMA_LENGKAP, "") ?: ""

    fun getPeran(): String = prefs.getString(KEY_PERAN, "") ?: ""

    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()

    fun hapusSesi() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREF_NAME = "goweskuy_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_PENGGUNA_ID = "pengguna_id"
        private const val KEY_NIM = "nim"
        private const val KEY_NAMA_LENGKAP = "nama_lengkap"
        private const val KEY_PERAN = "peran"
    }
}