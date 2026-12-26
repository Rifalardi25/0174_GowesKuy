package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.modeldata.DataSepeda
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.StatusPenyewaan
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import com.example.goweskuy.uicontroller.route.DestinasiDetailStasiun
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface UiStateDaftarStasiun {
    data object Loading : UiStateDaftarStasiun
    data class Sukses(val daftarStasiun: List<DataStasiun>) : UiStateDaftarStasiun
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateDaftarStasiun
}

sealed interface UiStateDetailStasiun {
    data object Loading : UiStateDetailStasiun
    data class Sukses(
        val stasiun: DataStasiun,
        val daftarSepeda: List<DataSepeda>
    ) : UiStateDetailStasiun

    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateDetailStasiun
}

sealed interface StatusPesanSepeda {
    data object Idle : StatusPesanSepeda
    data object Loading : StatusPesanSepeda
    data class Sukses(
        val penyewaan: DataPenyewaan,
        val pesan: String
    ) : StatusPesanSepeda

    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : StatusPesanSepeda
}

class BerandaMahasiswaViewModel(
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    var uiStateStasiun: UiStateDaftarStasiun by mutableStateOf(UiStateDaftarStasiun.Loading)
        private set

    var kataKunciPencarian by mutableStateOf("")
        private set

    var filterStatus by mutableStateOf<String?>(null)
        private set

    var namaPengguna by mutableStateOf(repositoryGowesKuy.getNamaLengkap())
        private set

    var sewaAktif by mutableStateOf<DataPenyewaan?>(null)
        private set

    private var jobStasiun: Job? = null

    init {
        muatDaftarStasiun()
    }

    fun ubahKataKunci(kataKunci: String) {
        kataKunciPencarian = kataKunci
        muatDaftarStasiun(pakaiDelay = true)
    }

    fun ubahFilterStatus(status: String?) {
        filterStatus = status
        muatDaftarStasiun(pakaiDelay = false)
    }

    fun muatDaftarStasiun(pakaiDelay: Boolean = false) {
        jobStasiun?.cancel()
        jobStasiun = viewModelScope.launch {
            if (pakaiDelay) {
                delay(400L)
            }
            uiStateStasiun = UiStateDaftarStasiun.Loading
            namaPengguna = repositoryGowesKuy.getNamaLengkap()

            when (
                val hasil = repositoryGowesKuy.getSemuaStasiun(
                    search = kataKunciPencarian,
                    status = filterStatus
                )
            ) {
                is HasilApi.Sukses -> {
                    uiStateStasiun = UiStateDaftarStasiun.Sukses(hasil.data)
                    muatRingkasanSewaAktif()
                }
                is HasilApi.Gagal -> {
                    uiStateStasiun = UiStateDaftarStasiun.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    private suspend fun muatRingkasanSewaAktif() {
        when (val hasilSewa = repositoryGowesKuy.getPenyewaanSaya()) {
            is HasilApi.Sukses -> {
                sewaAktif = hasilSewa.data.firstOrNull { sewa ->
                    val status = sewa.statusPenyewaan.trim()
                    status.equals(StatusPenyewaan.MENUNGGU_KONFIRMASI, ignoreCase = true) ||
                            status.equals(StatusPenyewaan.AKTIF, ignoreCase = true) ||
                            status.equals(StatusPenyewaan.MENUNGGU_PENGEMBALIAN, ignoreCase = true)
                }
            }
            is HasilApi.Gagal -> {
                sewaAktif = null
            }
        }
    }
}

class DetailStasiunViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    private val stasiunId: Int = checkNotNull(
        savedStateHandle[DestinasiDetailStasiun.stasiunIdArg]
    )

    var uiStateDetail: UiStateDetailStasiun by mutableStateOf(UiStateDetailStasiun.Loading)
        private set

    var kataKunciPencarian by mutableStateOf("")
        private set

    var filterStatusSepeda by mutableStateOf<String?>(null)
        private set

    var statusPesan: StatusPesanSepeda by mutableStateOf(StatusPesanSepeda.Idle)
        private set

    private var jobDetail: Job? = null

    init {
        muatDetailStasiun()
    }

    fun ubahKataKunci(kataKunci: String) {
        kataKunciPencarian = kataKunci
        muatDetailStasiun(pakaiDelay = true)
    }

    fun ubahFilterStatusSepeda(status: String?) {
        filterStatusSepeda = status
        muatDetailStasiun(pakaiDelay = false)
    }

    fun muatDetailStasiun(pakaiDelay: Boolean = false) {
        jobDetail?.cancel()
        jobDetail = viewModelScope.launch {
            if (pakaiDelay) {
                delay(400L)
            }
            uiStateDetail = UiStateDetailStasiun.Loading

            val hasilStasiun = repositoryGowesKuy.getSatuStasiun(stasiunId)
            if (hasilStasiun is HasilApi.Gagal) {
                uiStateDetail = UiStateDetailStasiun.Error(
                    pesan = hasilStasiun.pesan,
                    isSesiBerakhir = hasilStasiun.isSesiBerakhir
                )
                return@launch
            }

            val stasiun = (hasilStasiun as HasilApi.Sukses).data
            when (
                val hasilSepeda = repositoryGowesKuy.getSemuaSepeda(
                    stasiunId = stasiunId,
                    status = filterStatusSepeda,
                    search = kataKunciPencarian
                )
            ) {
                is HasilApi.Sukses -> {
                    uiStateDetail = UiStateDetailStasiun.Sukses(
                        stasiun = stasiun,
                        daftarSepeda = hasilSepeda.data
                    )
                }
                is HasilApi.Gagal -> {
                    uiStateDetail = UiStateDetailStasiun.Error(
                        pesan = hasilSepeda.pesan,
                        isSesiBerakhir = hasilSepeda.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun pesanSepeda(sepedaId: Int) {
        if (statusPesan is StatusPesanSepeda.Loading) return

        viewModelScope.launch {
            statusPesan = StatusPesanSepeda.Loading
            when (val hasil = repositoryGowesKuy.pesanSepeda(sepedaId)) {
                is HasilApi.Sukses -> {
                    statusPesan = StatusPesanSepeda.Sukses(
                        penyewaan = hasil.data,
                        pesan = hasil.pesan.ifBlank {
                            "Pengajuan peminjaman berhasil. Silakan temui petugas di stasiun asal."
                        }
                    )
                    muatDetailStasiun()
                }
                is HasilApi.Gagal -> {
                    statusPesan = StatusPesanSepeda.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun resetStatusPesan() {
        statusPesan = StatusPesanSepeda.Idle
    }
}