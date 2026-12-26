package com.example.goweskuy.local

import android.content.Context
import com.example.goweskuy.modeldata.formatWaktuWib
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class BuktiSewaStorage(private val context: Context) {

    private val direktoriBukti: File
        get() = File(context.filesDir, FOLDER_BUKTI).apply {
            if (!exists()) {
                mkdirs()
            }
        }

    private fun buatNamaBerkas(penyewaanId: Int): String {
        return "bukti_sewa_$penyewaanId.txt"
    }

    fun cekBerkasAda(penyewaanId: Int): Boolean {
        val file = File(direktoriBukti, buatNamaBerkas(penyewaanId))
        return file.exists()
    }

    fun simpanBuktiSewa(
        penyewaanId: Int,
        nim: String,
        namaLengkap: String,
        kodeSepeda: String,
        stasiunAsal: String,
        stasiunTujuan: String,
        waktuMulai: String?,
        waktuSelesai: String?,
        durasi: String,
        statusPenyewaan: String
    ): File {
        val formatter = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.forLanguageTag("id-ID")).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        val waktuCetak = "${formatter.format(Date())} WIB"
        val waktuMulaiWib = formatWaktuWib(waktuMulai)
        val waktuSelesaiWib = formatWaktuWib(waktuSelesai)

        val isiBukti = buildString {
            appendLine("====================================")
            appendLine("       BUKTI PENYEWAAN GOWESKUY     ")
            appendLine("====================================")
            appendLine("ID Transaksi   : #$penyewaanId")
            appendLine("NIM            : $nim")
            appendLine("Nama Peminjam  : $namaLengkap")
            appendLine("Kode Sepeda    : $kodeSepeda")
            appendLine("Stasiun Asal   : $stasiunAsal")
            appendLine("Stasiun Tujuan : $stasiunTujuan")
            appendLine("Waktu Mulai    : $waktuMulaiWib")
            appendLine("Waktu Selesai  : $waktuSelesaiWib")
            appendLine("Durasi Sewa    : $durasi")
            appendLine("Status         : $statusPenyewaan")
            appendLine("====================================")
            appendLine("Disimpan pada  : $waktuCetak")
        }

        val file = File(direktoriBukti, buatNamaBerkas(penyewaanId))
        file.writeText(isiBukti, Charsets.UTF_8)
        return file
    }

    fun bacaBuktiSewa(penyewaanId: Int): String? {
        val file = File(direktoriBukti, buatNamaBerkas(penyewaanId))
        return if (file.exists()) {
            file.readText(Charsets.UTF_8)
        } else {
            null
        }
    }

    companion object {
        private const val FOLDER_BUKTI = "bukti_sewa"
    }
}