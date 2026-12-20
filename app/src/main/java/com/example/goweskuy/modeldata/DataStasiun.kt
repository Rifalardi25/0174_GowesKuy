package com.example.goweskuy.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataStasiun(
    @SerialName("stasiun_id")
    val stasiunId: Int = 0,
    @SerialName("nama_stasiun")
    val namaStasiun: String = "",
    @SerialName("lokasi")
    val lokasi: String = "",
    @SerialName("kapasitas")
    val kapasitas: Int = 0,
    @SerialName("status_stasiun")
    val statusStasiun: String = "buka",
    @SerialName("jumlah_tersedia")
    val jumlahTersedia: Int = 0,
    @SerialName("dibuat_pada")
    val dibuatPada: String? = null
)

@Serializable
data class RequestStasiun(
    @SerialName("nama_stasiun")
    val namaStasiun: String,
    @SerialName("lokasi")
    val lokasi: String,
    @SerialName("kapasitas")
    val kapasitas: Int,
    @SerialName("status_stasiun")
    val statusStasiun: String
)

@Serializable
data class ResponseListStasiun(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: List<DataStasiun> = emptyList()
)

@Serializable
data class ResponseSingleStasiun(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: DataStasiun? = null
)

data class DetailStasiun(
    val stasiunId: Int = 0,
    val namaStasiun: String = "",
    val lokasi: String = "",
    val kapasitas: String = "",
    val statusStasiun: String = "buka"
)

data class UIStateStasiun(
    val detailStasiun: DetailStasiun = DetailStasiun(),
    val isEntryValid: Boolean = false
)

fun DetailStasiun.toRequestStasiun(): RequestStasiun = RequestStasiun(
    namaStasiun = namaStasiun.trim(),
    lokasi = lokasi.trim(),
    kapasitas = kapasitas.trim().toIntOrNull() ?: 0,
    statusStasiun = statusStasiun.ifBlank { "buka" }
)

fun DataStasiun.toDetailStasiun(): DetailStasiun = DetailStasiun(
    stasiunId = stasiunId,
    namaStasiun = namaStasiun,
    lokasi = lokasi,
    kapasitas = kapasitas.toString(),
    statusStasiun = statusStasiun
)

fun DataStasiun.toUiStateStasiun(isEntryValid: Boolean = false): UIStateStasiun = UIStateStasiun(
    detailStasiun = this.toDetailStasiun(),
    isEntryValid = isEntryValid
)