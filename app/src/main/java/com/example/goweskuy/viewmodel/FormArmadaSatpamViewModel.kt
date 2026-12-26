package com.example.goweskuy.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.DetailSepeda
import com.example.goweskuy.modeldata.DetailStasiun
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.StatusStasiun
import com.example.goweskuy.modeldata.UIStateSepeda
import com.example.goweskuy.modeldata.UIStateStasiun
import com.example.goweskuy.modeldata.toRequestSepeda
import com.example.goweskuy.modeldata.toRequestStasiun
import com.example.goweskuy.modeldata.toUiStateSepeda
import com.example.goweskuy.modeldata.toUiStateStasiun
import com.example.goweskuy.repositori.HasilApi
import com.example.goweskuy.repositori.RepositoryGowesKuy
import com.example.goweskuy.uicontroller.route.DestinasiEditSepeda
import com.example.goweskuy.uicontroller.route.DestinasiEditStasiun
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface UiStateMuatForm {
    data object Loading : UiStateMuatForm
    data object Siap : UiStateMuatForm
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : UiStateMuatForm
}

sealed interface StatusSimpanForm {
    data object Idle : StatusSimpanForm
    data object Loading : StatusSimpanForm
    data class Sukses(val pesan: String) : StatusSimpanForm
    data class Error(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : StatusSimpanForm
}

class FormStasiunViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    private val stasiunId: Int? = savedStateHandle[DestinasiEditStasiun.stasiunIdArg]
    val isModeEdit: Boolean = stasiunId != null && stasiunId > 0

    var uiStateMuat: UiStateMuatForm by mutableStateOf(
        if (isModeEdit) UiStateMuatForm.Loading else UiStateMuatForm.Siap
    )
        private set

    var uiStateStasiun by mutableStateOf(UIStateStasiun())
        private set

    var statusSimpan: StatusSimpanForm by mutableStateOf(StatusSimpanForm.Idle)
        private set

    private var jobMuat: Job? = null

    init {
        if (isModeEdit) {
            muatDetailStasiun()
        }
    }

    fun muatDetailStasiun() {
        val idTarget = stasiunId ?: return
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            uiStateMuat = UiStateMuatForm.Loading
            when (val hasil = repositoryGowesKuy.getSatuStasiun(idTarget)) {
                is HasilApi.Sukses -> {
                    val stateAwal = hasil.data.toUiStateStasiun()
                    val statusNormal = normalisasiStatusStasiun(stateAwal.detailStasiun.statusStasiun)
                    val detailTersinkron = stateAwal.detailStasiun.copy(statusStasiun = statusNormal)
                    uiStateStasiun = UIStateStasiun(
                        detailStasiun = detailTersinkron,
                        isEntryValid = validasiStasiun(detailTersinkron)
                    )
                    uiStateMuat = UiStateMuatForm.Siap
                }
                is HasilApi.Gagal -> {
                    uiStateMuat = UiStateMuatForm.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun ubahNamaStasiun(namaStasiun: String) {
        perbaruiForm(uiStateStasiun.detailStasiun.copy(namaStasiun = namaStasiun))
    }

    fun ubahKeteranganLokasi(keteranganLokasi: String) {
        perbaruiForm(uiStateStasiun.detailStasiun.copy(keteranganLokasi = keteranganLokasi))
    }

    fun ubahKapasitas(kapasitas: String) {
        val hanyaAngka = kapasitas.filter { it.isDigit() }
        perbaruiForm(uiStateStasiun.detailStasiun.copy(kapasitas = hanyaAngka))
    }

    fun ubahStatusStasiun(statusStasiun: String) {
        perbaruiForm(
            uiStateStasiun.detailStasiun.copy(
                statusStasiun = normalisasiStatusStasiun(statusStasiun)
            )
        )
    }

    fun simpanStasiun() {
        if (statusSimpan is StatusSimpanForm.Loading) return

        val detail = uiStateStasiun.detailStasiun
        val kapasitasAngka = detail.kapasitas.trim().toIntOrNull()

        when {
            detail.namaStasiun.trim().length < 3 -> {
                statusSimpan = StatusSimpanForm.Error(
                    "Nama stasiun minimal terdiri dari 3 karakter."
                )
                return
            }
            detail.keteranganLokasi.trim().length < 3 -> {
                statusSimpan = StatusSimpanForm.Error(
                    "Keterangan lokasi stasiun minimal terdiri dari 3 karakter."
                )
                return
            }
            kapasitasAngka == null || kapasitasAngka <= 0 -> {
                statusSimpan = StatusSimpanForm.Error(
                    "Kapasitas stasiun harus berupa angka lebih dari 0."
                )
                return
            }
            detail.statusStasiun !in OPSI_STATUS_STASIUN -> {
                statusSimpan = StatusSimpanForm.Error(
                    "Status stasiun harus dipilih antara Buka atau Tutup."
                )
                return
            }
        }

        viewModelScope.launch {
            statusSimpan = StatusSimpanForm.Loading
            val request = detail.toRequestStasiun()
            val hasil = if (isModeEdit && stasiunId != null) {
                repositoryGowesKuy.editStasiun(stasiunId, request)
            } else {
                repositoryGowesKuy.tambahStasiun(request)
            }

            when (hasil) {
                is HasilApi.Sukses -> {
                    statusSimpan = StatusSimpanForm.Sukses(
                        pesan = hasil.pesan.ifBlank {
                            if (isModeEdit) {
                                "Data stasiun berhasil diperbarui."
                            } else {
                                "Stasiun baru berhasil ditambahkan."
                            }
                        }
                    )
                }
                is HasilApi.Gagal -> {
                    statusSimpan = StatusSimpanForm.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun resetStatusSimpan() {
        statusSimpan = StatusSimpanForm.Idle
    }

    private fun perbaruiForm(detailBaru: DetailStasiun) {
        uiStateStasiun = UIStateStasiun(
            detailStasiun = detailBaru,
            isEntryValid = validasiStasiun(detailBaru)
        )
        if (statusSimpan is StatusSimpanForm.Error) {
            statusSimpan = StatusSimpanForm.Idle
        }
    }

    private fun normalisasiStatusStasiun(status: String): String {
        return when {
            status.trim().equals(StatusStasiun.TUTUP, ignoreCase = true) -> StatusStasiun.TUTUP
            else -> StatusStasiun.BUKA
        }
    }

    private fun validasiStasiun(detail: DetailStasiun): Boolean {
        val kapasitasAngka = detail.kapasitas.trim().toIntOrNull()
        return detail.namaStasiun.trim().length >= 3 &&
                detail.keteranganLokasi.trim().length >= 3 &&
                kapasitasAngka != null &&
                kapasitasAngka > 0 &&
                detail.statusStasiun in OPSI_STATUS_STASIUN
    }

    companion object {
        val OPSI_STATUS_STASIUN = listOf(StatusStasiun.BUKA, StatusStasiun.TUTUP)
    }
}

class FormSepedaViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryGowesKuy: RepositoryGowesKuy
) : ViewModel() {

    private val sepedaId: Int? = savedStateHandle[DestinasiEditSepeda.sepedaIdArg]
    val isModeEdit: Boolean = sepedaId != null && sepedaId > 0

    var uiStateMuat: UiStateMuatForm by mutableStateOf(UiStateMuatForm.Loading)
        private set

    var daftarStasiun by mutableStateOf<List<DataStasiun>>(emptyList())
        private set

    var uiStateSepeda by mutableStateOf(UIStateSepeda())
        private set

    var isStatusTerkunciTransaksi by mutableStateOf(false)
        private set

    var statusSimpan: StatusSimpanForm by mutableStateOf(StatusSimpanForm.Idle)
        private set

    private var jobMuat: Job? = null

    init {
        muatDataAwal()
    }

    fun muatDataAwal() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            uiStateMuat = UiStateMuatForm.Loading

            val hasilStasiun = repositoryGowesKuy.getSemuaStasiun()
            if (hasilStasiun is HasilApi.Gagal) {
                uiStateMuat = UiStateMuatForm.Error(
                    pesan = hasilStasiun.pesan,
                    isSesiBerakhir = hasilStasiun.isSesiBerakhir
                )
                return@launch
            }

            val stasiunList = (hasilStasiun as HasilApi.Sukses).data
            daftarStasiun = stasiunList

            if (isModeEdit && sepedaId != null) {
                val hasilSepeda = repositoryGowesKuy.getSatuSepeda(sepedaId)
                if (hasilSepeda is HasilApi.Gagal) {
                    uiStateMuat = UiStateMuatForm.Error(
                        pesan = hasilSepeda.pesan,
                        isSesiBerakhir = hasilSepeda.isSesiBerakhir
                    )
                    return@launch
                }

                val sepeda = (hasilSepeda as HasilApi.Sukses).data
                val stateAwal = sepeda.toUiStateSepeda()
                val namaStasiunTerisi = stateAwal.detailSepeda.namaStasiun.ifBlank {
                    stasiunList.firstOrNull { it.stasiunId == sepeda.stasiunId }?.namaStasiun
                        .orEmpty()
                }
                val statusTersinkron = normalisasiStatusSepeda(stateAwal.detailSepeda.statusSepeda)
                val detailLengkap = stateAwal.detailSepeda.copy(
                    namaStasiun = namaStasiunTerisi,
                    statusSepeda = statusTersinkron
                )

                isStatusTerkunciTransaksi =
                    statusTersinkron == StatusSepeda.DIPESAN || statusTersinkron == StatusSepeda.DIPINJAM
                uiStateSepeda = UIStateSepeda(
                    detailSepeda = detailLengkap,
                    isEntryValid = validasiSepeda(detailLengkap)
                )
            }

            uiStateMuat = UiStateMuatForm.Siap
        }
    }

    fun ubahKodeSepeda(kodeSepeda: String) {
        perbaruiForm(uiStateSepeda.detailSepeda.copy(kodeSepeda = kodeSepeda))
    }

    fun ubahMerk(merk: String) {
        perbaruiForm(uiStateSepeda.detailSepeda.copy(merk = merk))
    }

    fun pilihStasiun(stasiunId: Int, namaStasiun: String) {
        perbaruiForm(
            uiStateSepeda.detailSepeda.copy(
                stasiunId = stasiunId,
                namaStasiun = namaStasiun
            )
        )
    }

    fun ubahStatusSepeda(statusSepeda: String) {
        if (isStatusTerkunciTransaksi) return
        val statusNormal = normalisasiStatusSepeda(statusSepeda)
        if (statusNormal !in OPSI_STATUS_SEPEDA) return
        perbaruiForm(
            uiStateSepeda.detailSepeda.copy(statusSepeda = statusNormal)
        )
    }

    fun simpanSepeda() {
        if (statusSimpan is StatusSimpanForm.Loading) return

        val detail = uiStateSepeda.detailSepeda
        when {
            detail.kodeSepeda.trim().length < 3 -> {
                statusSimpan = StatusSimpanForm.Error(
                    "Kode sepeda minimal terdiri dari 3 karakter."
                )
                return
            }
            detail.merk.trim().length < 2 -> {
                statusSimpan = StatusSimpanForm.Error(
                    "Merk sepeda minimal terdiri dari 2 karakter."
                )
                return
            }
            detail.stasiunId <= 0 -> {
                statusSimpan = StatusSimpanForm.Error(
                    "Silakan pilih stasiun penempatan sepeda terlebih dahulu."
                )
                return
            }
            detail.statusSepeda !in STATUS_SEPEDA_VALID -> {
                statusSimpan = StatusSimpanForm.Error(
                    "Status sepeda yang dipilih tidak valid."
                )
                return
            }
        }

        viewModelScope.launch {
            statusSimpan = StatusSimpanForm.Loading
            val request = detail.toRequestSepeda()
            val hasil = if (isModeEdit && sepedaId != null) {
                repositoryGowesKuy.editSepeda(sepedaId, request)
            } else {
                repositoryGowesKuy.tambahSepeda(request)
            }

            when (hasil) {
                is HasilApi.Sukses -> {
                    statusSimpan = StatusSimpanForm.Sukses(
                        pesan = hasil.pesan.ifBlank {
                            if (isModeEdit) {
                                "Data sepeda berhasil diperbarui."
                            } else {
                                "Sepeda baru berhasil ditambahkan."
                            }
                        }
                    )
                }
                is HasilApi.Gagal -> {
                    statusSimpan = StatusSimpanForm.Error(
                        pesan = hasil.pesan,
                        isSesiBerakhir = hasil.isSesiBerakhir
                    )
                }
            }
        }
    }

    fun resetStatusSimpan() {
        statusSimpan = StatusSimpanForm.Idle
    }

    private fun perbaruiForm(detailBaru: DetailSepeda) {
        uiStateSepeda = UIStateSepeda(
            detailSepeda = detailBaru,
            isEntryValid = validasiSepeda(detailBaru)
        )
        if (statusSimpan is StatusSimpanForm.Error) {
            statusSimpan = StatusSimpanForm.Idle
        }
    }

    private fun normalisasiStatusSepeda(status: String): String {
        return when {
            status.trim().equals(StatusSepeda.DIPESAN, ignoreCase = true) -> StatusSepeda.DIPESAN
            status.trim().equals(StatusSepeda.DIPINJAM, ignoreCase = true) -> StatusSepeda.DIPINJAM
            status.trim().equals(StatusSepeda.PERBAIKAN, ignoreCase = true) -> StatusSepeda.PERBAIKAN
            else -> StatusSepeda.TERSEDIA
        }
    }

    private fun validasiSepeda(detail: DetailSepeda): Boolean {
        return detail.kodeSepeda.trim().length >= 3 &&
                detail.merk.trim().length >= 2 &&
                detail.stasiunId > 0 &&
                detail.statusSepeda in STATUS_SEPEDA_VALID
    }

    companion object {
        val OPSI_STATUS_SEPEDA = listOf(StatusSepeda.TERSEDIA, StatusSepeda.PERBAIKAN)
        private val STATUS_SEPEDA_VALID = setOf(
            StatusSepeda.TERSEDIA,
            StatusSepeda.DIPESAN,
            StatusSepeda.DIPINJAM,
            StatusSepeda.PERBAIKAN
        )
    }
}