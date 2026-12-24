package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.modeldata.DataLaporan
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class RingkasanLaporan(
    val totalLaporan: Int = 0,
    val jumlahMenunggu: Int = 0,
    val jumlahDiproses: Int = 0,
    val jumlahSelesai: Int = 0
)

sealed interface UiStateLaporanSatpam {
    data object Loading : UiStateLaporanSatpam
    data class Sukses(val daftarLaporan: List<DataLaporan>) : UiStateLaporanSatpam
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateLaporanSatpam
}

sealed interface StatusAksiLaporanSatpam {
    data object Idle : StatusAksiLaporanSatpam
    data object Loading : StatusAksiLaporanSatpam
    data class Sukses(val pesan: String) : StatusAksiLaporanSatpam
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : StatusAksiLaporanSatpam
}

class LaporanSatpamViewModel(
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    var uiStateLaporan: UiStateLaporanSatpam by mutableStateOf(UiStateLaporanSatpam.Loading)
        private set

    var filterStatus by mutableStateOf<String?>(null)
        private set

    var kataKunciPencarian by mutableStateOf("")
        private set

    var ringkasanLaporan by mutableStateOf(RingkasanLaporan())
        private set

    var laporanDipilih by mutableStateOf<DataLaporan?>(null)
        private set

    var statusAksi: StatusAksiLaporanSatpam by mutableStateOf(StatusAksiLaporanSatpam.Idle)
        private set

    private var cacheDaftarLaporan: List<DataLaporan> = emptyList()
    private var jobLaporan: Job? = null

    init {
        muatDataLaporan()
    }

    fun ubahFilterStatus(status: String?) {
        filterStatus = status
        muatDataLaporan()
    }

    fun ubahKataKunci(kataKunci: String) {
        kataKunciPencarian = kataKunci
        if (uiStateLaporan is UiStateLaporanSatpam.Sukses) {
            terapkanPencarianLokal()
        }
    }

    fun pilihLaporanUntukDetail(laporan: DataLaporan) {
        laporanDipilih = laporan
        if (statusAksi is StatusAksiLaporanSatpam.Error) {
            statusAksi = StatusAksiLaporanSatpam.Idle
        }
    }

    fun tutupDetailLaporan() {
        laporanDipilih = null
    }

    fun muatDataLaporan() {
        jobLaporan?.cancel()
        jobLaporan = viewModelScope.launch {
            uiStateLaporan = UiStateLaporanSatpam.Loading
            when (val hasil = repositoryGowesKuy.getSemuaLaporan(status = filterStatus)) {
                is HasilApi.Sukses -> {
                    cacheDaftarLaporan = hasil.data
                    perbaruiRingkasanJikaTanpaFilter(hasil.data)
                    terapkanPencarianLokal()
                }
                is HasilApi.Gagal -> {
                    uiStateLaporan = UiStateLaporanSatpam.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun ubahStatusLaporan(laporanId: Int, statusBaru: String) {
        if (statusAksi is StatusAksiLaporanSatpam.Loading) return

        val statusNormal = statusBaru.trim().lowercase()
        if (statusNormal !in OPSI_STATUS_LAPORAN) {
            statusAksi = StatusAksiLaporanSatpam.Error(
                "Status laporan tidak valid. Pilih menunggu, diproses, atau selesai."
            )
            return
        }

        val laporanSaatIni = cacheDaftarLaporan.firstOrNull { it.laporanId == laporanId }
            ?: laporanDipilih?.takeIf { it.laporanId == laporanId }
        val statusLama = laporanSaatIni?.statusLaporan?.trim()?.lowercase()
        if (statusLama == statusNormal) {
            return
        }

        viewModelScope.launch {
            statusAksi = StatusAksiLaporanSatpam.Loading
            when (
                val hasil = repositoryGowesKuy.ubahStatusLaporan(
                    id = laporanId,
                    statusLaporan = statusNormal
                )
            ) {
                is HasilApi.Sukses -> {
                    if (!filterStatus.isNullOrBlank() && statusLama != null) {
                        sesuaikanRingkasanLokal(statusLama, statusNormal)
                    }
                    tutupDetailLaporan()
                    statusAksi = StatusAksiLaporanSatpam.Sukses(
                        pesan = hasil.pesan.ifBlank {
                            "Status laporan berhasil diubah menjadi $statusNormal."
                        }
                    )
                    muatDataLaporan()
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiLaporanSatpam.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun resetStatusAksi() {
        statusAksi = StatusAksiLaporanSatpam.Idle
    }

    private fun terapkanPencarianLokal() {
        val kueri = kataKunciPencarian.trim().lowercase()
        val hasilSaring = if (kueri.isBlank()) {
            cacheDaftarLaporan
        } else {
            cacheDaftarLaporan.filter { laporan ->
                listOfNotNull(
                    laporan.jenisKendala,
                    laporan.deskripsi,
                    laporan.kodeSepeda,
                    laporan.merkSepeda,
                    laporan.namaStasiun,
                    laporan.nim,
                    laporan.namaLengkap
                ).any { teks -> teks.lowercase().contains(kueri) }
            }
        }
        uiStateLaporan = UiStateLaporanSatpam.Sukses(hasilSaring)
    }

    private fun perbaruiRingkasanJikaTanpaFilter(daftarLaporan: List<DataLaporan>) {
        if (!filterStatus.isNullOrBlank()) return

        ringkasanLaporan = RingkasanLaporan(
            totalLaporan = daftarLaporan.size,
            jumlahMenunggu = daftarLaporan.count {
                it.statusLaporan.trim().lowercase() == "menunggu"
            },
            jumlahDiproses = daftarLaporan.count {
                it.statusLaporan.trim().lowercase() == "diproses"
            },
            jumlahSelesai = daftarLaporan.count {
                it.statusLaporan.trim().lowercase() == "selesai"
            }
        )
    }

    private fun sesuaikanRingkasanLokal(statusLama: String, statusBaru: String) {
        var menunggu = ringkasanLaporan.jumlahMenunggu
        var diproses = ringkasanLaporan.jumlahDiproses
        var selesai = ringkasanLaporan.jumlahSelesai

        when (statusLama) {
            "menunggu" -> menunggu = (menunggu - 1).coerceAtLeast(0)
            "diproses" -> diproses = (diproses - 1).coerceAtLeast(0)
            "selesai" -> selesai = (selesai - 1).coerceAtLeast(0)
        }

        when (statusBaru) {
            "menunggu" -> menunggu += 1
            "diproses" -> diproses += 1
            "selesai" -> selesai += 1
        }

        ringkasanLaporan = ringkasanLaporan.copy(
            jumlahMenunggu = menunggu,
            jumlahDiproses = diproses,
            jumlahSelesai = selesai
        )
    }

    companion object {
        val OPSI_STATUS_LAPORAN = listOf("menunggu", "diproses", "selesai")
    }
}