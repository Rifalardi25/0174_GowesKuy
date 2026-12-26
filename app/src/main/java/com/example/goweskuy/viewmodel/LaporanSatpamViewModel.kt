package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.modeldata.DataLaporan
import com.example.goweskuy.modeldata.StatusLaporan
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class RingkasanLaporan(
    val totalLaporan: Int = 0,
    val jumlahBaru: Int = 0,
    val jumlahDitindaklanjuti: Int = 0,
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

    fun ubahStatusLaporan(
        laporanId: Int,
        statusBaru: String,
        statusSepeda: String? = null
    ) {
        if (statusAksi is StatusAksiLaporanSatpam.Loading) return

        val statusValid = normalisasiStatusLaporan(statusBaru)
        if (statusValid == null) {
            statusAksi = StatusAksiLaporanSatpam.Error(
                "Status laporan tidak valid. Pilih Baru, Ditindaklanjuti, atau Selesai."
            )
            return
        }

        val statusSepedaValid = statusSepeda?.trim()?.takeIf { it.isNotEmpty() }?.let { kandidat ->
            when {
                kandidat.equals(StatusSepeda.TERSEDIA, ignoreCase = true) -> StatusSepeda.TERSEDIA
                kandidat.equals(StatusSepeda.PERBAIKAN, ignoreCase = true) -> StatusSepeda.PERBAIKAN
                else -> null
            }
        }

        val laporanSaatIni = cacheDaftarLaporan.firstOrNull { it.laporanId == laporanId }
            ?: laporanDipilih?.takeIf { it.laporanId == laporanId }
        val statusLama = laporanSaatIni?.statusLaporan?.let { normalisasiStatusLaporan(it) }
        if (statusLama == statusValid && statusSepedaValid == null) {
            return
        }

        viewModelScope.launch {
            statusAksi = StatusAksiLaporanSatpam.Loading
            when (
                val hasil = repositoryGowesKuy.ubahStatusLaporan(
                    id = laporanId,
                    statusLaporan = statusValid,
                    statusSepeda = statusSepedaValid
                )
            ) {
                is HasilApi.Sukses -> {
                    if (!filterStatus.isNullOrBlank() && statusLama != null && statusLama != statusValid) {
                        sesuaikanRingkasanLokal(statusLama, statusValid)
                    }
                    tutupDetailLaporan()
                    statusAksi = StatusAksiLaporanSatpam.Sukses(
                        pesan = hasil.pesan.ifBlank {
                            "Status laporan berhasil diubah menjadi $statusValid."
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

    private fun normalisasiStatusLaporan(status: String): String? {
        return when {
            status.trim().equals(StatusLaporan.BARU, ignoreCase = true) -> StatusLaporan.BARU
            status.trim().equals(StatusLaporan.DITINDAKLANJUTI, ignoreCase = true) -> StatusLaporan.DITINDAKLANJUTI
            status.trim().equals(StatusLaporan.SELESAI, ignoreCase = true) -> StatusLaporan.SELESAI
            else -> null
        }
    }

    private fun terapkanPencarianLokal() {
        val kueri = kataKunciPencarian.trim().lowercase()
        val hasilSaring = if (kueri.isBlank()) {
            cacheDaftarLaporan
        } else {
            cacheDaftarLaporan.filter { laporan ->
                listOfNotNull(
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
            jumlahBaru = daftarLaporan.count {
                it.statusLaporan.trim().equals(StatusLaporan.BARU, ignoreCase = true)
            },
            jumlahDitindaklanjuti = daftarLaporan.count {
                it.statusLaporan.trim().equals(StatusLaporan.DITINDAKLANJUTI, ignoreCase = true)
            },
            jumlahSelesai = daftarLaporan.count {
                it.statusLaporan.trim().equals(StatusLaporan.SELESAI, ignoreCase = true)
            }
        )
    }

    private fun sesuaikanRingkasanLokal(statusLama: String, statusBaru: String) {
        var baru = ringkasanLaporan.jumlahBaru
        var ditindaklanjuti = ringkasanLaporan.jumlahDitindaklanjuti
        var selesai = ringkasanLaporan.jumlahSelesai

        when (statusLama) {
            StatusLaporan.BARU -> baru = (baru - 1).coerceAtLeast(0)
            StatusLaporan.DITINDAKLANJUTI -> ditindaklanjuti = (ditindaklanjuti - 1).coerceAtLeast(0)
            StatusLaporan.SELESAI -> selesai = (selesai - 1).coerceAtLeast(0)
        }

        when (statusBaru) {
            StatusLaporan.BARU -> baru += 1
            StatusLaporan.DITINDAKLANJUTI -> ditindaklanjuti += 1
            StatusLaporan.SELESAI -> selesai += 1
        }

        ringkasanLaporan = ringkasanLaporan.copy(
            jumlahBaru = baru,
            jumlahDitindaklanjuti = ditindaklanjuti,
            jumlahSelesai = selesai
        )
    }

    companion object {
        val OPSI_STATUS_LAPORAN = listOf(
            StatusLaporan.BARU,
            StatusLaporan.DITINDAKLANJUTI,
            StatusLaporan.SELESAI
        )
    }
}