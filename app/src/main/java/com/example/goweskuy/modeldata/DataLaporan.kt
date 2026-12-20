package com.example.goweskuy.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataLaporan(
    @SerialName("laporan_id")
    val laporanId: Int = 0,
    @SerialName("pengguna_id")
    val penggunaId: Int = 0,
    @SerialName("sepeda_id")
    val sepedaId: Int = 0,
    @SerialName("penyewaan_id")
    val penyewaanId: Int? = null,
    @SerialName("jenis_kendala")
    val jenisKendala: String = "",
    @SerialName("deskripsi")
    val deskripsi: String = "",
    @SerialName("status_laporan")
    val statusLaporan: String = "menunggu",
    @SerialName("dibuat_pada")
    val dibuatPada: String? = null,
    @SerialName("diperbarui_pada")
    val diperbaruiPada: String? = null,
    @SerialName("nim")
    val nim: String? = null,
    @SerialName("nama_lengkap")
    val namaLengkap: String? = null,
    @SerialName("kode_sepeda")
    val kodeSepeda: String? = null,
    @SerialName("merk_sepeda")
    val merkSepeda: String? = null,
    @SerialName("nama_stasiun")
    val namaStasiun: String? = null
)

@Serializable
data class RequestLaporan(
    @SerialName("sepeda_id")
    val sepedaId: Int,
    @SerialName("penyewaan_id")
    val penyewaanId: Int? = null,
    @SerialName("jenis_kendala")
    val jenisKendala: String,
    @SerialName("deskripsi")
    val deskripsi: String
)

@Serializable
data class RequestStatusLaporan(
    @SerialName("status_laporan")
    val statusLaporan: String
)

@Serializable
data class ResponseListLaporan(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: List<DataLaporan> = emptyList()
)

@Serializable
data class ResponseSingleLaporan(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: DataLaporan? = null
)

data class DetailLaporan(
    val sepedaId: Int = 0,
    val kodeSepeda: String = "",
    val penyewaanId: Int? = null,
    val jenisKendala: String = "",
    val deskripsi: String = ""
)

data class UIStateLaporan(
    val detailLaporan: DetailLaporan = DetailLaporan(),
    val isEntryValid: Boolean = false
)

fun DetailLaporan.toRequestLaporan(): RequestLaporan = RequestLaporan(
    sepedaId = sepedaId,
    penyewaanId = penyewaanId,
    jenisKendala = jenisKendala.trim(),
    deskripsi = deskripsi.trim()
)