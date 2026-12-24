package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UiStateRiwayatMahasiswa {
    data object Loading : UiStateRiwayatMahasiswa
    data class Sukses(
        val daftarPenyewaan: List<DataPenyewaan>,
        val daftarIdBuktiTersimpan: Set<Int>
    ) : UiStateRiwayatMahasiswa

    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateRiwayatMahasiswa
}

sealed interface StatusAksiRiwayat {
    data object Idle : StatusAksiRiwayat
    data object Loading : StatusAksiRiwayat
    data class Sukses(val pesan: String) : StatusAksiRiwayat
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : StatusAksiRiwayat
}

data class PreviewBuktiSewa(
    val penyewaanId: Int,
    val kodeSepeda: String,
    val isiBukti: String
)

class RiwayatMahasiswaViewModel(
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    var uiStateRiwayat: UiStateRiwayatMahasiswa by mutableStateOf(UiStateRiwayatMahasiswa.Loading)
        private set

    var filterStatus by mutableStateOf<String?>(null)
        private set

    var statusAksi: StatusAksiRiwayat by mutableStateOf(StatusAksiRiwayat.Idle)
        private set

    var previewBuktiSewa by mutableStateOf<PreviewBuktiSewa?>(null)
        private set

    private var jobRiwayat: Job? = null

    init {
        muatRiwayatPenyewaan()
    }

    fun ubahFilterStatus(status: String?) {
        filterStatus = status
        muatRiwayatPenyewaan()
    }

    fun muatRiwayatPenyewaan() {
        jobRiwayat?.cancel()
        jobRiwayat = viewModelScope.launch {
            uiStateRiwayat = UiStateRiwayatMahasiswa.Loading
            when (val hasil = repositoryGowesKuy.getPenyewaanSaya(status = filterStatus)) {
                is HasilApi.Sukses -> {
                    val idTersimpan = withContext(Dispatchers.IO) {
                        hasil.data
                            .filter { repositoryGowesKuy.cekBuktiSewaAda(it.penyewaanId) }
                            .map { it.penyewaanId }
                            .toSet()
                    }
                    uiStateRiwayat = UiStateRiwayatMahasiswa.Sukses(
                        daftarPenyewaan = hasil.data,
                        daftarIdBuktiTersimpan = idTersimpan
                    )
                }
                is HasilApi.Gagal -> {
                    uiStateRiwayat = UiStateRiwayatMahasiswa.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun batalkanPesanan(penyewaanId: Int) {
        if (statusAksi is StatusAksiRiwayat.Loading) return

        viewModelScope.launch {
            statusAksi = StatusAksiRiwayat.Loading
            when (val hasil = repositoryGowesKuy.batalkanPesanan(penyewaanId)) {
                is HasilApi.Sukses -> {
                    statusAksi = StatusAksiRiwayat.Sukses(
                        pesan = hasil.pesan.ifBlank { "Pesanan sepeda berhasil dibatalkan." }
                    )
                    muatRiwayatPenyewaan()
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiRiwayat.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun simpanDanLihatBuktiSewa(penyewaan: DataPenyewaan) {
        if (statusAksi is StatusAksiRiwayat.Loading) return

        viewModelScope.launch {
            statusAksi = StatusAksiRiwayat.Loading
            val hasilOperasi = withContext(Dispatchers.IO) {
                val berhasilSimpan = repositoryGowesKuy.simpanBuktiSewa(penyewaan)
                if (!berhasilSimpan) {
                    null
                } else {
                    repositoryGowesKuy.bacaBuktiSewa(penyewaan.penyewaanId)
                }
            }

            if (hasilOperasi != null) {
                perbaruiStatusBuktiTersimpan(penyewaan.penyewaanId)
                previewBuktiSewa = PreviewBuktiSewa(
                    penyewaanId = penyewaan.penyewaanId,
                    kodeSepeda = penyewaan.kodeSepeda ?: "-",
                    isiBukti = hasilOperasi
                )
                statusAksi = StatusAksiRiwayat.Sukses(
                    pesan = "Bukti sewa berhasil disimpan ke penyimpanan lokal (.txt)."
                )
            } else {
                statusAksi = StatusAksiRiwayat.Error(
                    pesan = "Gagal menyimpan atau membaca berkas bukti sewa lokal."
                )
            }
        }
    }

    fun lihatBuktiSewaTersimpan(penyewaan: DataPenyewaan) {
        if (statusAksi is StatusAksiRiwayat.Loading) return

        viewModelScope.launch {
            statusAksi = StatusAksiRiwayat.Loading
            val isiBukti = withContext(Dispatchers.IO) {
                repositoryGowesKuy.bacaBuktiSewa(penyewaan.penyewaanId)
            }

            if (isiBukti != null) {
                previewBuktiSewa = PreviewBuktiSewa(
                    penyewaanId = penyewaan.penyewaanId,
                    kodeSepeda = penyewaan.kodeSepeda ?: "-",
                    isiBukti = isiBukti
                )
                statusAksi = StatusAksiRiwayat.Idle
            } else {
                statusAksi = StatusAksiRiwayat.Error(
                    pesan = "Berkas bukti sewa belum ditemukan. Silakan simpan bukti terlebih dahulu."
                )
            }
        }
    }

    fun tutupPreviewBuktiSewa() {
        previewBuktiSewa = null
    }

    fun resetStatusAksi() {
        statusAksi = StatusAksiRiwayat.Idle
    }

    private fun perbaruiStatusBuktiTersimpan(penyewaanId: Int) {
        val stateSaatIni = uiStateRiwayat
        if (stateSaatIni is UiStateRiwayatMahasiswa.Sukses) {
            uiStateRiwayat = stateSaatIni.copy(
                daftarIdBuktiTersimpan = stateSaatIni.daftarIdBuktiTersimpan + penyewaanId
            )
        }
    }
}