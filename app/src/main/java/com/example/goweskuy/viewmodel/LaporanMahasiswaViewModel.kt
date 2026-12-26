package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.modeldata.DataLaporan
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.modeldata.DataSepeda
import com.example.goweskuy.modeldata.DetailLaporan
import com.example.goweskuy.modeldata.StatusPenyewaan
import com.example.goweskuy.modeldata.UIStateLaporan
import com.example.goweskuy.modeldata.toRequestLaporan
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface UiStateDaftarLaporanMahasiswa {
    data object Loading : UiStateDaftarLaporanMahasiswa
    data class Sukses(val daftarLaporan: List<DataLaporan>) : UiStateDaftarLaporanMahasiswa
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateDaftarLaporanMahasiswa
}

sealed interface UiStateReferensiLaporan {
    data object Loading : UiStateReferensiLaporan
    data class Sukses(
        val daftarSepeda: List<DataSepeda>,
        val daftarPenyewaan: List<DataPenyewaan>
    ) : UiStateReferensiLaporan

    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateReferensiLaporan
}

sealed interface StatusKirimLaporan {
    data object Idle : StatusKirimLaporan
    data object Loading : StatusKirimLaporan
    data class Sukses(
        val laporan: DataLaporan,
        val pesan: String
    ) : StatusKirimLaporan

    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : StatusKirimLaporan
}

class LaporanMahasiswaViewModel(
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    var uiStateLaporan: UiStateDaftarLaporanMahasiswa by mutableStateOf(
        UiStateDaftarLaporanMahasiswa.Loading
    )
        private set

    var filterStatus by mutableStateOf<String?>(null)
        private set

    private var cacheSemuaLaporan: List<DataLaporan> = emptyList()
    private var jobLaporan: Job? = null

    init {
        muatLaporanSaya()
    }

    fun ubahFilterStatus(status: String?) {
        filterStatus = status
        if (uiStateLaporan is UiStateDaftarLaporanMahasiswa.Sukses) {
            terapkanFilter()
        } else {
            muatLaporanSaya()
        }
    }

    fun muatLaporanSaya() {
        jobLaporan?.cancel()
        jobLaporan = viewModelScope.launch {
            uiStateLaporan = UiStateDaftarLaporanMahasiswa.Loading
            when (val hasil = repositoryGowesKuy.getLaporanSaya()) {
                is HasilApi.Sukses -> {
                    cacheSemuaLaporan = hasil.data
                    terapkanFilter()
                }
                is HasilApi.Gagal -> {
                    uiStateLaporan = UiStateDaftarLaporanMahasiswa.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    private fun terapkanFilter() {
        val statusAktif = filterStatus?.trim()
        val hasilSaring = if (statusAktif.isNullOrBlank()) {
            cacheSemuaLaporan
        } else {
            cacheSemuaLaporan.filter {
                it.statusLaporan.trim().equals(statusAktif, ignoreCase = true)
            }
        }
        uiStateLaporan = UiStateDaftarLaporanMahasiswa.Sukses(hasilSaring)
    }
}

class BuatLaporanViewModel(
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    var uiStateReferensi: UiStateReferensiLaporan by mutableStateOf(
        UiStateReferensiLaporan.Loading
    )
        private set

    var uiStateLaporan by mutableStateOf(UIStateLaporan())
        private set

    var statusKirim: StatusKirimLaporan by mutableStateOf(StatusKirimLaporan.Idle)
        private set

    private var daftarPenyewaanTersimpan: List<DataPenyewaan> = emptyList()
    private var jobReferensi: Job? = null

    init {
        muatDataReferensi()
    }

    fun muatDataReferensi() {
        jobReferensi?.cancel()
        jobReferensi = viewModelScope.launch {
            uiStateReferensi = UiStateReferensiLaporan.Loading

            val hasilSepeda = repositoryGowesKuy.getSemuaSepeda()
            if (hasilSepeda is HasilApi.Gagal) {
                uiStateReferensi = UiStateReferensiLaporan.Error(
                    pesan = hasilSepeda.pesan,
                    isSesiBerakhir = hasilSepeda.isSesiBerakhir
                )
                return@launch
            }

            val daftarSepeda = (hasilSepeda as HasilApi.Sukses).data
            val hasilPenyewaan = repositoryGowesKuy.getPenyewaanSaya()

            if (hasilPenyewaan is HasilApi.Gagal && hasilPenyewaan.isSesiBerakhir) {
                uiStateReferensi = UiStateReferensiLaporan.Error(
                    pesan = hasilPenyewaan.pesan,
                    isSesiBerakhir = true
                )
                return@launch
            }

            val daftarPenyewaan = if (hasilPenyewaan is HasilApi.Sukses) {
                hasilPenyewaan.data
            } else {
                emptyList()
            }

            daftarPenyewaanTersimpan = daftarPenyewaan
            uiStateReferensi = UiStateReferensiLaporan.Sukses(
                daftarSepeda = daftarSepeda,
                daftarPenyewaan = daftarPenyewaan
            )
        }
    }

    fun pilihSepeda(sepedaId: Int, kodeSepeda: String) {
        val penyewaanAktifTerkait = daftarPenyewaanTersimpan.firstOrNull { sewa ->
            val status = sewa.statusPenyewaan.trim()
            val isAktif = status.equals(StatusPenyewaan.MENUNGGU_KONFIRMASI, ignoreCase = true) ||
                    status.equals(StatusPenyewaan.AKTIF, ignoreCase = true) ||
                    status.equals(StatusPenyewaan.MENUNGGU_PENGEMBALIAN, ignoreCase = true)
            sewa.sepedaId == sepedaId && isAktif
        }?.penyewaanId

        perbaruiForm(
            uiStateLaporan.detailLaporan.copy(
                sepedaId = sepedaId,
                kodeSepeda = kodeSepeda,
                penyewaanId = penyewaanAktifTerkait
            )
        )
    }

    fun pilihPenyewaan(penyewaanId: Int?) {
        perbaruiForm(
            uiStateLaporan.detailLaporan.copy(penyewaanId = penyewaanId)
        )
    }

    fun ubahDeskripsi(deskripsi: String) {
        perbaruiForm(
            uiStateLaporan.detailLaporan.copy(
                deskripsi = deskripsi.take(MAX_PANJANG_DESKRIPSI)
            )
        )
    }

    fun kirimLaporan() {
        if (statusKirim is StatusKirimLaporan.Loading) return

        val detail = uiStateLaporan.detailLaporan
        val panjangDeskripsi = detail.deskripsi.trim().length
        when {
            detail.sepedaId <= 0 -> {
                statusKirim = StatusKirimLaporan.Error(
                    "Silakan pilih unit sepeda yang mengalami kendala terlebih dahulu."
                )
                return
            }
            panjangDeskripsi < MIN_PANJANG_DESKRIPSI -> {
                statusKirim = StatusKirimLaporan.Error(
                    "Deskripsi kendala minimal terdiri dari $MIN_PANJANG_DESKRIPSI karakter agar mudah ditindaklanjuti."
                )
                return
            }
            panjangDeskripsi > MAX_PANJANG_DESKRIPSI -> {
                statusKirim = StatusKirimLaporan.Error(
                    "Deskripsi kendala maksimal $MAX_PANJANG_DESKRIPSI karakter."
                )
                return
            }
        }

        viewModelScope.launch {
            statusKirim = StatusKirimLaporan.Loading
            when (val hasil = repositoryGowesKuy.buatLaporan(detail.toRequestLaporan())) {
                is HasilApi.Sukses -> {
                    uiStateLaporan = UIStateLaporan()
                    statusKirim = StatusKirimLaporan.Sukses(
                        laporan = hasil.data,
                        pesan = hasil.pesan.ifBlank {
                            "Laporan kendala berhasil dikirim ke petugas."
                        }
                    )
                }
                is HasilApi.Gagal -> {
                    statusKirim = StatusKirimLaporan.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun resetStatusKirim() {
        statusKirim = StatusKirimLaporan.Idle
    }

    private fun perbaruiForm(detailBaru: DetailLaporan) {
        uiStateLaporan = UIStateLaporan(
            detailLaporan = detailBaru,
            isEntryValid = validasiForm(detailBaru)
        )
        if (statusKirim is StatusKirimLaporan.Error) {
            statusKirim = StatusKirimLaporan.Idle
        }
    }

    private fun validasiForm(detail: DetailLaporan): Boolean {
        val panjangDeskripsi = detail.deskripsi.trim().length
        return detail.sepedaId > 0 && panjangDeskripsi in MIN_PANJANG_DESKRIPSI..MAX_PANJANG_DESKRIPSI
    }

    companion object {
        const val MIN_PANJANG_DESKRIPSI = 10
        const val MAX_PANJANG_DESKRIPSI = 300
    }
}