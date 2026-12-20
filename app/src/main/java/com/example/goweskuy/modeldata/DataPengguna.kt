package com.example.goweskuy.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataPengguna(
    @SerialName("pengguna_id")
    val penggunaId: Int = 0,
    @SerialName("nim")
    val nim: String = "",
    @SerialName("nama_lengkap")
    val namaLengkap: String = "",
    @SerialName("peran")
    val peran: String = "mahasiswa",
    @SerialName("dibuat_pada")
    val dibuatPada: String? = null
)

@Serializable
data class RequestLogin(
    @SerialName("nim")
    val nim: String,
    @SerialName("kata_sandi")
    val kataSandi: String
)

@Serializable
data class ResponseLogin(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("access_token")
    val accessToken: String = "",
    @SerialName("refresh_token")
    val refreshToken: String = "",
    @SerialName("pengguna")
    val pengguna: DataPengguna? = null
)

@Serializable
data class RequestRegister(
    @SerialName("nim")
    val nim: String,
    @SerialName("nama_lengkap")
    val namaLengkap: String,
    @SerialName("kata_sandi")
    val kataSandi: String
)

@Serializable
data class ResponseRegister(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: DataPengguna? = null
)

@Serializable
data class RequestRefreshToken(
    @SerialName("refresh_token")
    val refreshToken: String
)

@Serializable
data class ResponseRefreshToken(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("access_token")
    val accessToken: String = ""
)

data class DetailLogin(
    val nim: String = "",
    val kataSandi: String = ""
)

data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class DetailRegister(
    val nim: String = "",
    val namaLengkap: String = "",
    val kataSandi: String = ""
)

data class UIStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

fun DetailLogin.toRequestLogin(): RequestLogin = RequestLogin(
    nim = nim.trim(),
    kataSandi = kataSandi
)

fun DetailRegister.toRequestRegister(): RequestRegister = RequestRegister(
    nim = nim.trim(),
    namaLengkap = namaLengkap.trim(),
    kataSandi = kataSandi
)