package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.modeldata.DataSepeda
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.RequestStatusSepeda
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.StatusStasiun
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class TabArmadaSatpam {
    STASIUN,
    SEPEDA
}

data class RingkasanArmada(
    val totalStasiun: Int = 0,
    val stasiunBuka: Int = 0,
    val totalSepeda: Int = 0,
    val sepedaTersedia: Int = 0,
    val sepedaPerbaikan: Int = 0
)

sealed interface UiStateArmadaSatpam {
    data object Loading : UiStateArmadaSatpam
    data class Sukses(
        val daftarStasiun: List<DataStasiun>,
        val daftarSepeda: List<DataSepeda>
    ) : UiStateArmadaSatpam

    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateArmadaSatpam
}

sealed interface StatusAksiArmada {
    data object Idle : StatusAksiArmada
    data object Loading : StatusAksiArmada
    data class Sukses(val pesan: String) : StatusAksiArmada
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : StatusAksiArmada
}

class ArmadaSatpamViewModel(
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    var uiStateArmada: UiStateArmadaSatpam by mutableStateOf(UiStateArmadaSatpam.Loading)
        private set

    var tabAktif by mutableStateOf(TabArmadaSatpam.STASIUN)
        private set

    var kataKunciPencarian by mutableStateOf("")
        private set

    var filterStatusStasiun by mutableStateOf<String?>(null)
        private set

    var filterStatusSepeda by mutableStateOf<String?>(null)
        private set

    var filterStasiunIdSepeda by mutableStateOf<Int?>(null)
        private set

    var namaPetugas by mutableStateOf(repositoryGowesKuy.getNamaLengkap())
        private set

    var ringkasanArmada by mutableStateOf(RingkasanArmada())
        private set

    var statusAksi: StatusAksiArmada by mutableStateOf(StatusAksiArmada.Idle)
        private set

    private var jobArmada: Job? = null

    init {
        muatDataArmada()
    }

    fun ubahTabAktif(tabBaru: TabArmadaSatpam) {
        if (tabAktif == tabBaru) return
        val perluMuatUlang = kataKunciPencarian.isNotBlank() ||
                uiStateArmada !is UiStateArmadaSatpam.Sukses
        tabAktif = tabBaru
        if (kataKunciPencarian.isNotBlank()) {
            kataKunciPencarian = ""
        }
        if (perluMuatUlang) {
            muatDataArmada(pakaiDelay = false)
        }
    }

    fun ubahKataKunci(kataKunci: String) {
        kataKunciPencarian = kataKunci
        muatDataArmada(pakaiDelay = true)
    }

    fun ubahFilterStatusStasiun(status: String?) {
        filterStatusStasiun = status
        muatDataArmada(pakaiDelay = false)
    }

    fun ubahFilterStatusSepeda(status: String?) {
        filterStatusSepeda = status
        muatDataArmada(pakaiDelay = false)
    }

    fun ubahFilterStasiunSepeda(stasiunId: Int?) {
        filterStasiunIdSepeda = stasiunId
        muatDataArmada(pakaiDelay = false)
    }

    fun muatDataArmada(pakaiDelay: Boolean = false) {
        jobArmada?.cancel()
        jobArmada = viewModelScope.launch {
            if (pakaiDelay) {
                delay(400L)
            }
            uiStateArmada = UiStateArmadaSatpam.Loading
            namaPetugas = repositoryGowesKuy.getNamaLengkap()

            val cariStasiun = if (tabAktif == TabArmadaSatpam.STASIUN) {
                kataKunciPencarian
            } else {
                null
            }
            val cariSepeda = if (tabAktif == TabArmadaSatpam.SEPEDA) {
                kataKunciPencarian
            } else {
                null
            }

            val hasilStasiun = repositoryGowesKuy.getSemuaStasiun(
                search = cariStasiun,
                status = filterStatusStasiun
            )
            if (hasilStasiun is HasilApi.Gagal) {
                uiStateArmada = UiStateArmadaSatpam.Error(
                    pesan = hasilStasiun.pesan,
                    isSesiBerakhir = hasilStasiun.isSesiBerakhir
                )
                return@launch
            }

            val daftarStasiun = (hasilStasiun as HasilApi.Sukses).data
            val hasilSepeda = repositoryGowesKuy.getSemuaSepeda(
                stasiunId = filterStasiunIdSepeda,
                status = filterStatusSepeda,
                search = cariSepeda
            )
            if (hasilSepeda is HasilApi.Gagal) {
                uiStateArmada = UiStateArmadaSatpam.Error(
                    pesan = hasilSepeda.pesan,
                    isSesiBerakhir = hasilSepeda.isSesiBerakhir
                )
                return@launch
            }

            val daftarSepeda = (hasilSepeda as HasilApi.Sukses).data
            perbaruiRingkasanJikaTanpaFilter(daftarStasiun, daftarSepeda)
            uiStateArmada = UiStateArmadaSatpam.Sukses(
                daftarStasiun = daftarStasiun,
                daftarSepeda = daftarSepeda
            )
        }
    }

    fun ubahStatusSepeda(
        sepedaId: Int,
        statusBaru: String,
        stasiunId: Int? = null
    ) {
        if (statusAksi is StatusAksiArmada.Loading) return

        val statusValid = normalisasiStatusManualSepeda(statusBaru)
        if (statusValid == null) {
            statusAksi = StatusAksiArmada.Error(
                "Status sepeda hanya dapat diubah menjadi Tersedia atau Perbaikan."
            )
            return
        }

        viewModelScope.launch {
            statusAksi = StatusAksiArmada.Loading
            val request = RequestStatusSepeda(
                statusSepeda = statusValid,
                stasiunId = stasiunId
            )
            when (val hasil = repositoryGowesKuy.ubahStatusSepeda(sepedaId, request)) {
                is HasilApi.Sukses -> {
                    statusAksi = StatusAksiArmada.Sukses(
                        pesan = hasil.pesan.ifBlank {
                            "Status sepeda berhasil diubah menjadi $statusValid."
                        }
                    )
                    muatDataArmada()
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiArmada.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun hapusStasiun(stasiunId: Int) {
        if (statusAksi is StatusAksiArmada.Loading) return

        viewModelScope.launch {
            statusAksi = StatusAksiArmada.Loading
            when (val hasil = repositoryGowesKuy.hapusStasiun(stasiunId)) {
                is HasilApi.Sukses -> {
                    statusAksi = StatusAksiArmada.Sukses(
                        pesan = hasil.pesan.ifBlank { "Data stasiun berhasil dihapus." }
                    )
                    muatDataArmada()
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiArmada.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun hapusSepeda(sepedaId: Int) {
        if (statusAksi is StatusAksiArmada.Loading) return

        viewModelScope.launch {
            statusAksi = StatusAksiArmada.Loading
            when (val hasil = repositoryGowesKuy.hapusSepeda(sepedaId)) {
                is HasilApi.Sukses -> {
                    statusAksi = StatusAksiArmada.Sukses(
                        pesan = hasil.pesan.ifBlank { "Data sepeda berhasil dihapus." }
                    )
                    muatDataArmada()
                }
                is HasilApi.Gagal -> {
                    statusAksi = StatusAksiArmada.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun resetStatusAksi() {
        statusAksi = StatusAksiArmada.Idle
    }

    private fun normalisasiStatusManualSepeda(status: String): String? {
        return when {
            status.trim().equals(StatusSepeda.TERSEDIA, ignoreCase = true) -> StatusSepeda.TERSEDIA
            status.trim().equals(StatusSepeda.PERBAIKAN, ignoreCase = true) -> StatusSepeda.PERBAIKAN
            else -> null
        }
    }

    private fun perbaruiRingkasanJikaTanpaFilter(
        daftarStasiun: List<DataStasiun>,
        daftarSepeda: List<DataSepeda>
    ) {
        val stasiunTanpaFilter = filterStatusStasiun.isNullOrBlank() &&
                (tabAktif != TabArmadaSatpam.STASIUN || kataKunciPencarian.isBlank())
        val sepedaTanpaFilter = filterStatusSepeda.isNullOrBlank() &&
                filterStasiunIdSepeda == null &&
                (tabAktif != TabArmadaSatpam.SEPEDA || kataKunciPencarian.isBlank())

        ringkasanArmada = ringkasanArmada.copy(
            totalStasiun = if (stasiunTanpaFilter) daftarStasiun.size else ringkasanArmada.totalStasiun,
            stasiunBuka = if (stasiunTanpaFilter) {
                daftarStasiun.count { it.statusStasiun.trim().equals(StatusStasiun.BUKA, ignoreCase = true) }
            } else {
                ringkasanArmada.stasiunBuka
            },
            totalSepeda = if (sepedaTanpaFilter) daftarSepeda.size else ringkasanArmada.totalSepeda,
            sepedaTersedia = if (sepedaTanpaFilter) {
                daftarSepeda.count { it.statusSepeda.trim().equals(StatusSepeda.TERSEDIA, ignoreCase = true) }
            } else {
                ringkasanArmada.sepedaTersedia
            },
            sepedaPerbaikan = if (sepedaTanpaFilter) {
                daftarSepeda.count { it.statusSepeda.trim().equals(StatusSepeda.PERBAIKAN, ignoreCase = true) }
            } else {
                ringkasanArmada.sepedaPerbaikan
            }
        )
    }
}