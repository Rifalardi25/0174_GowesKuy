package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.DetailPengembalian
import com.example.goweskuy.modeldata.StatusPenyewaan
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.StatusStasiun
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class RingkasanTransaksi(
    val totalTransaksi: Int = 0,
    val jumlahMenungguKonfirmasi: Int = 0,
    val jumlahAktif: Int = 0,
    val jumlahMenungguPengembalian: Int = 0,
    val jumlahSelesai: Int = 0
)

sealed interface UiStateTransaksiSatpam {
    data object Loading : UiStateTransaksiSatpam
    data class Sukses(val daftarPenyewaan: List<DataPenyewaan>) : UiStateTransaksiSatpam
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateTransaksiSatpam
}

sealed interface StatusAksiTransaksiSatpam {
    data object Idle : StatusAksiTransaksiSatpam
    data object Loading : StatusAksiTransaksiSatpam
    data class Sukses(val pesan: String) : StatusAksiTransaksiSatpam
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : StatusAksiTransaksiSatpam
}

class TransaksiSatpamViewModel(
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    var uiStateTransaksi: UiStateTransaksiSatpam by mutableStateOf(UiStateTransaksiSatpam.Loading)
        private set

    var filterStatus by mutableStateOf<String?>(null)
        private set

    var kataKunciPencarian by mutableStateOf("")
        private set

    var ringkasanTransaksi by mutableStateOf(RingkasanTransaksi())
        private set

    var daftarStasiunBuka by mutableStateOf<List<DataStasiun>>(emptyList())
        private set

    var transaksiDipilihUntukKembali by mutableStateOf<DataPenyewaan?>(null)
        private set

    var detailPengembalian by mutableStateOf(DetailPengembalian())
        private set

    var statusAksi: StatusAksiTransaksiSatpam by mutableStateOf(StatusAksiTransaksiSatpam.Idle)
        private set

    private var cacheDaftarPenyewaan: List<DataPenyewaan> = emptyList()
    private var jobTransaksi: Job? = null

    init {
        muatDataTransaksi()
    }

    fun ubahFilterStatus(status: String?) {
        filterStatus = status
        muatDataTransaksi()
    }

    fun ubahKataKunci(kataKunci: String) {
        kataKunciPencarian = kataKunci
        if (uiStateTransaksi is UiStateTransaksiSatpam.Sukses) {
            terapkanPencarianLokal()
        }
    }

    fun muatDataTransaksi() {
        jobTransaksi?.cancel()
        jobTransaksi = viewModelScope.launch {
            uiStateTransaksi = UiStateTransaksiSatpam.Loading

            val hasilPenyewaan = repositoryGowesKuy.getSemuaPenyewaan(status = filterStatus)
            if (hasilPenyewaan is HasilApi.Gagal) {
                uiStateTransaksi = UiStateTransaksiSatpam.Error(
                    pesan = hasilPenyewaan.pesan,
                    isSesiBerakhir = hasilPenyewaan.isSesiBerakhir
                )
                return@launch
            }

            val daftarPenyewaan = (hasilPenyewaan as HasilApi.Sukses).data
            cacheDaftarPenyewaan = daftarPenyewaan
            perbaruiRingkasanJikaTanpaFilter(daftarPenyewaan)

            val hasilStasiun = repositoryGowesKuy.getSemuaStasiun(status = StatusStasiun.BUKA)
            if (hasilStasiun is HasilApi.Gagal && hasilStasiun.isSesiBerakhir) {
                uiStateTransaksi = UiStateTransaksiSatpam.Error(
                    pesan = hasilStasiun.pesan,
                    isSesiBerakhir = true
                )
                return@launch
            }

            if (hasilStasiun is HasilApi.Sukses) {
                daftarStasiunBuka = hasilStasiun.data.filter {
                    it.statusStasiun.trim().equals(StatusStasiun.BUKA, ignoreCase = true)
                }
            }

            terapkanPencarianLokal()
        }
    }

    fun konfirmasiPengambilan(penyewaanId: Int) {
        if (statusAksi is StatusAksiTransaksiSatpam.Loading) return

        viewModelScope.launch {
            statusAksi = StatusAksiTransaksiSatpam.Loading
            when (val hasil = repositoryGowesKuy.konfirmasiPengambilan(penyewaanId)) {
                is HasilApi.Sukses -> {
                    statusAksi = StatusAksiTransaksiSatpam.Sukses(
                        pesan = hasil.pesan.ifBlank {
                            "Pengambilan sepeda berhasil dikonfirmasi."
                        }
                    )
                    muatDataTransaksi()
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiTransaksiSatpam.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun tolakPesanan(penyewaanId: Int) {
        if (statusAksi is StatusAksiTransaksiSatpam.Loading) return

        viewModelScope.launch {
            statusAksi = StatusAksiTransaksiSatpam.Loading
            when (val hasil = repositoryGowesKuy.tolakPesanan(penyewaanId)) {
                is HasilApi.Sukses -> {
                    statusAksi = StatusAksiTransaksiSatpam.Sukses(
                        pesan = hasil.pesan.ifBlank {
                            "Pengajuan peminjaman ditolak dan sepeda kembali tersedia."
                        }
                    )
                    muatDataTransaksi()
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiTransaksiSatpam.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun bukaDialogPengembalian(penyewaan: DataPenyewaan) {
        val stasiunDipilihAwal = daftarStasiunBuka.firstOrNull {
            it.stasiunId == penyewaan.stasiunTujuanId
        } ?: daftarStasiunBuka.firstOrNull {
            it.stasiunId == penyewaan.stasiunAsalId
        }

        transaksiDipilihUntukKembali = penyewaan
        detailPengembalian = DetailPengembalian(
            penyewaanId = penyewaan.penyewaanId,
            stasiunTujuanId = stasiunDipilihAwal?.stasiunId ?: (penyewaan.stasiunTujuanId ?: 0),
            namaStasiunTujuan = stasiunDipilihAwal?.namaStasiun
                ?: penyewaan.namaStasiunTujuan.orEmpty(),
            kondisiSepeda = StatusSepeda.TERSEDIA
        )
        if (statusAksi is StatusAksiTransaksiSatpam.Error) {
            statusAksi = StatusAksiTransaksiSatpam.Idle
        }
    }

    fun pilihStasiunTujuan(stasiunId: Int, namaStasiun: String) {
        detailPengembalian = detailPengembalian.copy(
            stasiunTujuanId = stasiunId,
            namaStasiunTujuan = namaStasiun
        )
        if (statusAksi is StatusAksiTransaksiSatpam.Error) {
            statusAksi = StatusAksiTransaksiSatpam.Idle
        }
    }

    fun ubahKondisiSepeda(kondisiSepeda: String) {
        val kondisiNormal = when {
            kondisiSepeda.trim().equals(StatusSepeda.PERBAIKAN, ignoreCase = true) -> StatusSepeda.PERBAIKAN
            else -> StatusSepeda.TERSEDIA
        }
        detailPengembalian = detailPengembalian.copy(kondisiSepeda = kondisiNormal)
    }

    fun tutupDialogPengembalian() {
        transaksiDipilihUntukKembali = null
        detailPengembalian = DetailPengembalian()
    }

    fun selesaikanPenyewaan() {
        if (statusAksi is StatusAksiTransaksiSatpam.Loading) return

        val penyewaanId = detailPengembalian.penyewaanId
        val stasiunTujuanId = detailPengembalian.stasiunTujuanId

        if (penyewaanId <= 0 || stasiunTujuanId <= 0) {
            statusAksi = StatusAksiTransaksiSatpam.Error(
                "Silakan pilih stasiun tujuan pengembalian terlebih dahulu."
            )
            return
        }

        viewModelScope.launch {
            statusAksi = StatusAksiTransaksiSatpam.Loading
            when (
                val hasil = repositoryGowesKuy.selesaikanPenyewaan(
                    id = penyewaanId,
                    stasiunTujuanId = stasiunTujuanId,
                    kondisiSepeda = detailPengembalian.kondisiSepeda
                )
            ) {
                is HasilApi.Sukses -> {
                    tutupDialogPengembalian()
                    statusAksi = StatusAksiTransaksiSatpam.Sukses(
                        pesan = hasil.pesan.ifBlank {
                            "Pengembalian sepeda berhasil diselesaikan."
                        }
                    )
                    muatDataTransaksi()
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiTransaksiSatpam.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun resetStatusAksi() {
        statusAksi = StatusAksiTransaksiSatpam.Idle
    }

    private fun terapkanPencarianLokal() {
        val kueri = kataKunciPencarian.trim().lowercase()
        val hasilSaring = if (kueri.isBlank()) {
            cacheDaftarPenyewaan
        } else {
            cacheDaftarPenyewaan.filter { sewa ->
                listOfNotNull(
                    sewa.nim,
                    sewa.namaLengkap,
                    sewa.kodeSepeda,
                    sewa.merkSepeda,
                    sewa.namaStasiunAsal,
                    sewa.namaStasiunTujuan
                ).any { teks -> teks.lowercase().contains(kueri) }
            }
        }
        uiStateTransaksi = UiStateTransaksiSatpam.Sukses(hasilSaring)
    }

    private fun perbaruiRingkasanJikaTanpaFilter(daftarPenyewaan: List<DataPenyewaan>) {
        if (!filterStatus.isNullOrBlank()) return

        ringkasanTransaksi = RingkasanTransaksi(
            totalTransaksi = daftarPenyewaan.size,
            jumlahMenungguKonfirmasi = daftarPenyewaan.count {
                it.statusPenyewaan.trim().equals(StatusPenyewaan.MENUNGGU_KONFIRMASI, ignoreCase = true)
            },
            jumlahAktif = daftarPenyewaan.count {
                it.statusPenyewaan.trim().equals(StatusPenyewaan.AKTIF, ignoreCase = true)
            },
            jumlahMenungguPengembalian = daftarPenyewaan.count {
                it.statusPenyewaan.trim().equals(StatusPenyewaan.MENUNGGU_PENGEMBALIAN, ignoreCase = true)
            },
            jumlahSelesai = daftarPenyewaan.count {
                it.statusPenyewaan.trim().equals(StatusPenyewaan.SELESAI, ignoreCase = true)
            }
        )
    }

    companion object {
        val OPSI_KONDISI_SEPEDA = listOf(StatusSepeda.TERSEDIA, StatusSepeda.PERBAIKAN)
    }
}