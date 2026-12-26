package com.example.goweskuy.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Serializable
data class DataPenyewaan(
    @SerialName("penyewaan_id")
    val penyewaanId: Int = 0,
    @SerialName("pengguna_id")
    val penggunaId: Int = 0,
    @SerialName("sepeda_id")
    val sepedaId: Int = 0,
    @SerialName("stasiun_asal_id")
    val stasiunAsalId: Int = 0,
    @SerialName("stasiun_tujuan_id")
    val stasiunTujuanId: Int? = null,
    @SerialName("waktu_pengajuan")
    val waktuPengajuan: String? = null,
    @SerialName("waktu_mulai")
    val waktuMulai: String? = null,
    @SerialName("waktu_selesai")
    val waktuSelesai: String? = null,
    @SerialName("durasi_menit")
    val durasiMenit: Int? = null,
    @SerialName("status_penyewaan")
    val statusPenyewaan: String = StatusPenyewaan.MENUNGGU_KONFIRMASI,
    @SerialName("nim")
    val nim: String? = null,
    @SerialName("nama_lengkap")
    val namaLengkap: String? = null,
    @SerialName("kode_sepeda")
    val kodeSepeda: String? = null,
    @SerialName("merk_sepeda")
    val merkSepeda: String? = null,
    @SerialName("nama_stasiun_asal")
    val namaStasiunAsal: String? = null,
    @SerialName("nama_stasiun_tujuan")
    val namaStasiunTujuan: String? = null
)

@Serializable
data class RequestPesanSepeda(
    @SerialName("sepeda_id")
    val sepedaId: Int
)

@Serializable
data class RequestAjukanKembali(
    @SerialName("stasiun_tujuan_id")
    val stasiunTujuanId: Int
)

@Serializable
data class RequestSelesaiSewa(
    @SerialName("stasiun_tujuan_id")
    val stasiunTujuanId: Int? = null,
    @SerialName("kondisi_sepeda")
    val kondisiSepeda: String = StatusSepeda.TERSEDIA
)

@Serializable
data class ResponseListPenyewaan(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: List<DataPenyewaan> = emptyList()
)

@Serializable
data class ResponseSinglePenyewaan(
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String = "",
    @SerialName("data")
    val data: DataPenyewaan? = null
)

data class DetailPengembalian(
    val penyewaanId: Int = 0,
    val stasiunTujuanId: Int = 0,
    val namaStasiunTujuan: String = "",
    val kondisiSepeda: String = StatusSepeda.TERSEDIA
)

fun DetailPengembalian.toRequestAjukanKembali(): RequestAjukanKembali = RequestAjukanKembali(
    stasiunTujuanId = stasiunTujuanId
)

fun DetailPengembalian.toRequestSelesaiSewa(): RequestSelesaiSewa = RequestSelesaiSewa(
    stasiunTujuanId = stasiunTujuanId.takeIf { it > 0 },
    kondisiSepeda = kondisiSepeda
)

fun DataPenyewaan.formatDurasi(): String {
    val menit = durasiMenit ?: return "-"
    if (menit <= 0) return "< 1 menit"
    val jam = menit / 60
    val sisaMenit = menit % 60
    return when {
        jam > 0 && sisaMenit > 0 -> "$jam jam $sisaMenit menit"
        jam > 0 -> "$jam jam"
        else -> "$sisaMenit menit"
    }
}

fun formatWaktuWib(
    rawTimestamp: String?,
    tampilkanZona: Boolean = true
): String {
    val teks = rawTimestamp?.trim()
    if (teks.isNullOrEmpty() || teks == "-") {
        return "-"
    }

    if (teks.matches(Regex("""\d{2}-\d{2}-\d{4} \d{2}:\d{2}( WIB)?"""))) {
        return if (tampilkanZona && !teks.endsWith("WIB")) "$teks WIB" else teks
    }

    val zonaWib = TimeZone.getTimeZone("Asia/Jakarta")
    val zonaUtc = TimeZone.getTimeZone("UTC")
    val localeId = Locale.forLanguageTag("id-ID")

    val daftarPola = listOf(
        "yyyy-MM-dd HH:mm:ss" to zonaWib,
        "yyyy-MM-dd HH:mm" to zonaWib,
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" to zonaUtc,
        "yyyy-MM-dd'T'HH:mm:ss'Z'" to zonaUtc,
        "yyyy-MM-dd'T'HH:mm:ss" to zonaWib,
        "yyyy-MM-dd" to zonaWib
    )

    val formatterTujuan = SimpleDateFormat("dd-MM-yyyy HH:mm", localeId).apply {
        timeZone = zonaWib
    }

    for ((pola, zonaSumber) in daftarPola) {
        try {
            val parser = SimpleDateFormat(pola, Locale.US).apply {
                isLenient = false
                timeZone = zonaSumber
            }
            val tanggal = parser.parse(teks)
            if (tanggal != null) {
                val hasil = formatterTujuan.format(tanggal)
                return if (tampilkanZona) "$hasil WIB" else hasil
            }
        } catch (_: Exception) {
        }
    }

    return teks
}