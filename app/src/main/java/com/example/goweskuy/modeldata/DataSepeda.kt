package com.example.goweskuy.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataSepeda(
    @SerialName("sepeda_id")
    val sepedaId: Int = 0,
    @SerialName("kode_sepeda")
    val kodeSepeda: String = "",
    @SerialName("merk")
    val merk: String = "",
    @SerialName("stasiun_id")
    val stasiunId: Int = 0,
    @SerialName("nama_stasiun")
    val namaStasiun: String? = null,
    @SerialName("status_sepeda")
    val statusSepeda: String = StatusSepeda.TERSEDIA,
    @SerialName("dibuat_pada")
    val dibuatPada: String? = null
)

@Serializable
data class RequestSepeda(
    @SerialName("kode_sepeda")
    val kodeSepeda: String,
    @SerialName("merk")
    val merk: String,
    @SerialName("stasiun_id")
    val stasiunId: Int,
    @SerialName("status_sepeda")
    val statusSepeda: String
)

@Serializable
data class RequestStatusSepeda(
    @SerialName("status_sepeda")
    val statusSepeda: String,
    @SerialName("stasiun_id")
    val stasiunId: Int? = null
)

@Serializable
data class ResponseListSepeda(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: List<DataSepeda> = emptyList()
)

@Serializable
data class ResponseSingleSepeda(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: DataSepeda? = null
)

data class DetailSepeda(
    val sepedaId: Int = 0,
    val kodeSepeda: String = "",
    val merk: String = "",
    val stasiunId: Int = 0,
    val namaStasiun: String = "",
    val statusSepeda: String = StatusSepeda.TERSEDIA
)

data class UIStateSepeda(
    val detailSepeda: DetailSepeda = DetailSepeda(),
    val isEntryValid: Boolean = false
)

fun DetailSepeda.toRequestSepeda(): RequestSepeda = RequestSepeda(
    kodeSepeda = kodeSepeda.trim().uppercase(),
    merk = merk.trim(),
    stasiunId = stasiunId,
    statusSepeda = statusSepeda.ifBlank { StatusSepeda.TERSEDIA }
)

fun DataSepeda.toDetailSepeda(): DetailSepeda = DetailSepeda(
    sepedaId = sepedaId,
    kodeSepeda = kodeSepeda,
    merk = merk,
    stasiunId = stasiunId,
    namaStasiun = namaStasiun ?: "",
    statusSepeda = statusSepeda
)

fun DataSepeda.toUiStateSepeda(isEntryValid: Boolean = false): UIStateSepeda = UIStateSepeda(
    detailSepeda = this.toDetailSepeda(),
    isEntryValid = isEntryValid
)