package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import kotlinx.coroutines.launch

sealed interface StatusAksiAuth {
    data object Idle : StatusAksiAuth
    data object Loading : StatusAksiAuth
    data class SuksesLogin(val peran: String, val pesan: String) : StatusAksiAuth
    data class SuksesRegister(val pesan: String) : StatusAksiAuth
    data object SuksesLogout : StatusAksiAuth
    data class Error(val pesan: String) : StatusAksiAuth
}

data class UiStateLogin(
    val nim: String = "",
    val kataSandi: String = "",
    val isEntryValid: Boolean = false
)

data class UiStateRegister(
    val nim: String = "",
    val namaLengkap: String = "",
    val kataSandi: String = "",
    val konfirmasiKataSandi: String = "",
    val isEntryValid: Boolean = false
)

data class UiStateProfil(
    val penggunaId: Int = 0,
    val nim: String = "",
    val namaLengkap: String = "",
    val peran: String = ""
)

class AuthViewModel(
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    var uiStateLogin by mutableStateOf(UiStateLogin())
        private set

    var uiStateRegister by mutableStateOf(UiStateRegister())
        private set

    var uiStateProfil by mutableStateOf(UiStateProfil())
        private set

    var statusAksi: StatusAksiAuth by mutableStateOf(StatusAksiAuth.Idle)
        private set

    init {
        muatInfoProfil()
    }

    fun isSudahLogin(): Boolean = repositoryGowesKuy.isSudahLogin()

    fun getPeranTersimpan(): String = repositoryGowesKuy.getPeran().trim().lowercase()

    fun muatInfoProfil() {
        uiStateProfil = UiStateProfil(
            penggunaId = repositoryGowesKuy.getPenggunaId(),
            nim = repositoryGowesKuy.getNim(),
            namaLengkap = repositoryGowesKuy.getNamaLengkap(),
            peran = repositoryGowesKuy.getPeran()
        )
    }

    fun updateLoginState(
        nim: String = uiStateLogin.nim,
        kataSandi: String = uiStateLogin.kataSandi
    ) {
        uiStateLogin = UiStateLogin(
            nim = nim,
            kataSandi = kataSandi,
            isEntryValid = validasiLogin(nim, kataSandi)
        )
        if (statusAksi is StatusAksiAuth.Error) {
            statusAksi = StatusAksiAuth.Idle
        }
    }

    fun updateRegisterState(
        nim: String = uiStateRegister.nim,
        namaLengkap: String = uiStateRegister.namaLengkap,
        kataSandi: String = uiStateRegister.kataSandi,
        konfirmasiKataSandi: String = uiStateRegister.konfirmasiKataSandi
    ) {
        uiStateRegister = UiStateRegister(
            nim = nim,
            namaLengkap = namaLengkap,
            kataSandi = kataSandi,
            konfirmasiKataSandi = konfirmasiKataSandi,
            isEntryValid = validasiRegister(nim, namaLengkap, kataSandi, konfirmasiKataSandi)
        )
        if (statusAksi is StatusAksiAuth.Error) {
            statusAksi = StatusAksiAuth.Idle
        }
    }

    fun login() {
        val nim = uiStateLogin.nim.trim()
        val kataSandi = uiStateLogin.kataSandi

        if (!validasiLogin(nim, kataSandi)) {
            statusAksi = StatusAksiAuth.Error("NIM / Kode Petugas dan kata sandi wajib diisi.")
            return
        }

        viewModelScope.launch {
            statusAksi = StatusAksiAuth.Loading
            when (val hasil = repositoryGowesKuy.login(nim, kataSandi)) {
                is HasilApi.Sukses -> {
                    muatInfoProfil()
                    uiStateLogin = UiStateLogin()
                    statusAksi = StatusAksiAuth.SuksesLogin(
                        peran = hasil.data.peran.trim().lowercase(),
                        pesan = hasil.pesan.ifBlank { "Login berhasil." }
                    )
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiAuth.Error(hasil.pesan)
                }
            }
        }
    }

    fun register() {
        val nim = uiStateRegister.nim.trim()
        val namaLengkap = uiStateRegister.namaLengkap.trim()
        val kataSandi = uiStateRegister.kataSandi
        val konfirmasi = uiStateRegister.konfirmasiKataSandi

        when {
            nim.isEmpty() -> {
                statusAksi = StatusAksiAuth.Error("NIM wajib diisi.")
                return
            }
            !nim.all { it in '0'..'9' } -> {
                statusAksi = StatusAksiAuth.Error("NIM mahasiswa hanya boleh berisi angka.")
                return
            }
            nim.length < 5 -> {
                statusAksi = StatusAksiAuth.Error("NIM minimal terdiri dari 5 digit angka.")
                return
            }
            namaLengkap.length < 3 -> {
                statusAksi = StatusAksiAuth.Error("Nama lengkap minimal terdiri dari 3 karakter.")
                return
            }
            kataSandi.length < 6 -> {
                statusAksi = StatusAksiAuth.Error("Kata sandi minimal terdiri dari 6 karakter.")
                return
            }
            kataSandi != konfirmasi -> {
                statusAksi = StatusAksiAuth.Error("Konfirmasi kata sandi tidak cocok.")
                return
            }
        }

        viewModelScope.launch {
            statusAksi = StatusAksiAuth.Loading
            when (val hasil = repositoryGowesKuy.register(nim, namaLengkap, kataSandi)) {
                is HasilApi.Sukses -> {
                    uiStateRegister = UiStateRegister()
                    statusAksi = StatusAksiAuth.SuksesRegister(
                        pesan = hasil.pesan.ifBlank { "Registrasi berhasil. Silakan masuk." }
                    )
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiAuth.Error(hasil.pesan)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            statusAksi = StatusAksiAuth.Loading
            repositoryGowesKuy.logout()
            uiStateLogin = UiStateLogin()
            uiStateRegister = UiStateRegister()
            uiStateProfil = UiStateProfil()
            statusAksi = StatusAksiAuth.SuksesLogout
        }
    }

    fun resetStatusAksi() {
        statusAksi = StatusAksiAuth.Idle
    }

    private fun validasiLogin(nim: String, kataSandi: String): Boolean {
        return nim.trim().isNotBlank() && kataSandi.isNotBlank()
    }

    private fun validasiRegister(
        nim: String,
        namaLengkap: String,
        kataSandi: String,
        konfirmasiKataSandi: String
    ): Boolean {
        val nimTrim = nim.trim()
        return nimTrim.length >= 5 &&
                nimTrim.all { it in '0'..'9' } &&
                namaLengkap.trim().length >= 3 &&
                kataSandi.length >= 6 &&
                kataSandi == konfirmasiKataSandi
    }
}