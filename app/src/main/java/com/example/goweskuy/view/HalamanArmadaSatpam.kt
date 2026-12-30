package com.example.goweskuy.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.modeldata.DataSepeda
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.StatusStasiun
import com.example.goweskuy.uicontroller.route.DestinasiArmadaSatpam
import com.example.goweskuy.viewmodel.ArmadaSatpamViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.RingkasanArmada
import com.example.goweskuy.viewmodel.StatusAksiArmada
import com.example.goweskuy.viewmodel.TabArmadaSatpam
import com.example.goweskuy.viewmodel.UiStateArmadaSatpam

@Composable
fun HalamanArmadaSatpam(
    onNavigateTab: (String) -> Unit,
    onProfilClick: () -> Unit,
    onTambahStasiunClick: () -> Unit,
    onEditStasiunClick: (Int) -> Unit,
    onTambahSepedaClick: () -> Unit,
    onEditSepedaClick: (Int) -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArmadaSatpamViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val sembunyikanKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    val uiState = viewModel.uiStateArmada
    val tabAktif = viewModel.tabAktif
    val ringkasan = viewModel.ringkasanArmada
    val statusAksi = viewModel.statusAksi
    val isSedangAksi = statusAksi is StatusAksiArmada.Loading

    var sudahPernahTampil by rememberSaveable { mutableStateOf(false) }
    var idStasiunHapus by rememberSaveable { mutableStateOf<Int?>(null) }
    var idSepedaHapus by rememberSaveable { mutableStateOf<Int?>(null) }
    var idSepedaUbahStatus by rememberSaveable { mutableStateOf<Int?>(null) }
    var idStasiunDiproses by rememberSaveable { mutableStateOf<Int?>(null) }
    var idSepedaDiproses by rememberSaveable { mutableStateOf<Int?>(null) }
    var tampilDialogFilterStasiun by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (sudahPernahTampil) {
            viewModel.muatDataArmada(pakaiDelay = false)
        } else {
            sudahPernahTampil = true
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UiStateArmadaSatpam.Error && uiState.isSesiBerakhir) {
            Toast.makeText(
                context,
                "Sesi Anda telah berakhir. Silakan masuk kembali.",
                Toast.LENGTH_SHORT
            ).show()
            onSesiBerakhir()
        }
    }

    LaunchedEffect(statusAksi) {
        when (statusAksi) {
            is StatusAksiArmada.Sukses -> {
                idStasiunDiproses = null
                idSepedaDiproses = null
                Toast.makeText(context, statusAksi.pesan, Toast.LENGTH_SHORT).show()
                viewModel.resetStatusAksi()
            }
            is StatusAksiArmada.Error -> {
                idStasiunDiproses = null
                idSepedaDiproses = null
                if (statusAksi.isSesiBerakhir) {
                    Toast.makeText(
                        context,
                        "Sesi Anda telah berakhir. Silakan masuk kembali.",
                        Toast.LENGTH_SHORT
                    ).show()
                    viewModel.resetStatusAksi()
                    onSesiBerakhir()
                }
            }
            is StatusAksiArmada.Idle -> {
                idStasiunDiproses = null
                idSepedaDiproses = null
            }
            is StatusAksiArmada.Loading -> Unit
        }
    }

    val daftarFilterStatusStasiun = listOf(
        null to "Semua",
        StatusStasiun.BUKA to "Buka",
        StatusStasiun.TUTUP to "Tutup"
    )

    val daftarFilterStatusSepeda = listOf(
        null to "Semua",
        StatusSepeda.TERSEDIA to "Tersedia",
        StatusSepeda.DIPESAN to "Dipesan",
        StatusSepeda.DIPINJAM to "Dipinjam",
        StatusSepeda.PERBAIKAN to "Perbaikan"
    )

    val dataSukses = uiState as? UiStateArmadaSatpam.Sukses
    val stasiunHapus = dataSukses?.daftarStasiun?.firstOrNull { it.stasiunId == idStasiunHapus }
    val sepedaHapus = dataSukses?.daftarSepeda?.firstOrNull { it.sepedaId == idSepedaHapus }
    val sepedaUbahStatus = dataSukses?.daftarSepeda?.firstOrNull {
        it.sepedaId == idSepedaUbahStatus
    }
    val stasiunFilterTerpilih = dataSukses?.daftarStasiun?.firstOrNull {
        it.stasiunId == viewModel.filterStasiunIdSepeda
    }

    val tampilkanFab = if (dataSukses == null) {
        false
    } else {
        when (tabAktif) {
            TabArmadaSatpam.STASIUN -> {
                dataSukses.daftarStasiun.isNotEmpty() ||
                        viewModel.kataKunciPencarian.isNotBlank() ||
                        viewModel.filterStatusStasiun != null
            }
            TabArmadaSatpam.SEPEDA -> {
                dataSukses.daftarSepeda.isNotEmpty() ||
                        viewModel.kataKunciPencarian.isNotBlank() ||
                        viewModel.filterStatusSepeda != null ||
                        viewModel.filterStasiunIdSepeda != null
            }
        }
    }

    Scaffold(
        modifier = modifier.tutupKeyboardSaatSentuhLuar(focusManager, keyboardController),
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            HeaderGradasiGowesKuy(
                subjudul = "Petugas, ${viewModel.namaPetugas}",
                judul = stringResource(DestinasiArmadaSatpam.titleRes),
                onRefresh = {
                    sembunyikanKeyboard()
                    viewModel.resetStatusAksi()
                    viewModel.muatDataArmada(pakaiDelay = false)
                },
                onProfilClick = {
                    sembunyikanKeyboard()
                    onProfilClick()
                }
            ) {
                KolomPencarianGowesKuy(
                    nilai = viewModel.kataKunciPencarian,
                    onNilaiBerubah = { viewModel.ubahKataKunci(it) },
                    placeholder = if (tabAktif == TabArmadaSatpam.STASIUN) {
                        "Cari nama atau lokasi stasiun..."
                    } else {
                        "Cari kode atau merk sepeda..."
                    }
                )
            }
        },
        bottomBar = {
            BottomNavSatpam(
                ruteSaatIni = DestinasiArmadaSatpam.route,
                onNavigasi = { ruteTujuan ->
                    sembunyikanKeyboard()
                    onNavigateTab(ruteTujuan)
                }
            )
        },
        floatingActionButton = {
            if (tampilkanFab) {
                ExtendedFloatingActionButton(
                    onClick = {
                        sembunyikanKeyboard()
                        viewModel.resetStatusAksi()
                        if (tabAktif == TabArmadaSatpam.STASIUN) {
                            onTambahStasiunClick()
                        } else {
                            onTambahSepedaClick()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = colorResource(R.color.hijau_utama),
                    contentColor = colorResource(R.color.white),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = if (tabAktif == TabArmadaSatpam.STASIUN) {
                                "Tambah Stasiun"
                            } else {
                                "Tambah Sepeda"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            KartuRingkasanArmadaSatpam(
                ringkasan = ringkasan,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            PemilihTabArmadaSatpam(
                tabAktif = tabAktif,
                ringkasan = ringkasan,
                onPilihTab = { tabBaru ->
                    sembunyikanKeyboard()
                    viewModel.resetStatusAksi()
                    viewModel.ubahTabAktif(tabBaru)
                },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp)
            )

            if (tabAktif == TabArmadaSatpam.STASIUN) {
                BarisFilterChipGowesKuy(
                    daftarOpsi = daftarFilterStatusStasiun,
                    nilaiTerpilih = viewModel.filterStatusStasiun,
                    onPilih = {
                        sembunyikanKeyboard()
                        viewModel.resetStatusAksi()
                        viewModel.ubahFilterStatusStasiun(it)
                    },
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            } else {
                BarisFilterChipGowesKuy(
                    daftarOpsi = daftarFilterStatusSepeda,
                    nilaiTerpilih = viewModel.filterStatusSepeda,
                    onPilih = {
                        sembunyikanKeyboard()
                        viewModel.resetStatusAksi()
                        viewModel.ubahFilterStatusSepeda(it)
                    },
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )

                BarisFilterStasiunSepeda(
                    namaStasiunTerpilih = stasiunFilterTerpilih?.namaStasiun,
                    adaFilterStasiun = viewModel.filterStasiunIdSepeda != null,
                    enabled = dataSukses != null && !isSedangAksi,
                    onPilihStasiunClick = {
                        sembunyikanKeyboard()
                        tampilDialogFilterStasiun = true
                    },
                    onResetStasiunClick = {
                        sembunyikanKeyboard()
                        viewModel.resetStatusAksi()
                        viewModel.ubahFilterStasiunSepeda(null)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            when (uiState) {
                is UiStateArmadaSatpam.Loading -> {
                    TampilanLoadingGowesKuy(
                        pesan = if (tabAktif == TabArmadaSatpam.STASIUN) {
                            "Memuat data stasiun armada..."
                        } else {
                            "Memuat data unit sepeda..."
                        }
                    )
                }

                is UiStateArmadaSatpam.Error -> {
                    TampilanErrorGowesKuy(
                        pesan = uiState.pesan,
                        onCobaLagi = {
                            sembunyikanKeyboard()
                            viewModel.muatDataArmada(pakaiDelay = false)
                        }
                    )
                }

                is UiStateArmadaSatpam.Sukses -> {
                    when (tabAktif) {
                        TabArmadaSatpam.STASIUN -> {
                            val adaFilter = viewModel.kataKunciPencarian.isNotBlank() ||
                                    viewModel.filterStatusStasiun != null

                            if (uiState.daftarStasiun.isEmpty()) {
                                TampilanKosongGowesKuy(
                                    judul = if (adaFilter) {
                                        "Stasiun Tidak Ditemukan"
                                    } else {
                                        "Belum Ada Data Stasiun"
                                    },
                                    deskripsi = if (adaFilter) {
                                        "Ubah kata kunci pencarian atau pilih filter status stasiun lainnya."
                                    } else {
                                        "Tambahkan titik stasiun kampus pertama untuk mulai mengelola penempatan sepeda."
                                    },
                                    ikon = if (adaFilter) {
                                        Icons.Rounded.SearchOff
                                    } else {
                                        Icons.Rounded.DirectionsBike
                                    },
                                    teksTombol = if (adaFilter) "Reset Filter" else "Tambah Stasiun",
                                    onTombolClick = {
                                        sembunyikanKeyboard()
                                        if (adaFilter) {
                                            viewModel.ubahKataKunci("")
                                            viewModel.ubahFilterStatusStasiun(null)
                                        } else {
                                            onTambahStasiunClick()
                                        }
                                    }
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 6.dp,
                                        bottom = 88.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (statusAksi is StatusAksiArmada.Error && !statusAksi.isSesiBerakhir) {
                                        item(key = "error_aksi_stasiun") {
                                            BannerErrorGowesKuy(pesan = statusAksi.pesan)
                                        }
                                    }

                                    item(key = "header_jumlah_stasiun") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Daftar Stasiun (${uiState.daftarStasiun.size})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = colorResource(R.color.teks_utama)
                                            )
                                            val jumlahBuka = uiState.daftarStasiun.count {
                                                it.statusStasiun.trim().equals(
                                                    StatusStasiun.BUKA,
                                                    ignoreCase = true
                                                )
                                            }
                                            Text(
                                                text = "$jumlahBuka beroperasi",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colorResource(R.color.hijau_utama)
                                            )
                                        }
                                    }

                                    items(
                                        items = uiState.daftarStasiun,
                                        key = { it.stasiunId }
                                    ) { stasiun ->
                                        KartuStasiunSatpam(
                                            stasiun = stasiun,
                                            isSedangAksi = isSedangAksi,
                                            isKartuIniDiproses = isSedangAksi &&
                                                    idStasiunDiproses == stasiun.stasiunId,
                                            onLihatUnitClick = {
                                                sembunyikanKeyboard()
                                                viewModel.resetStatusAksi()
                                                viewModel.ubahTabAktif(TabArmadaSatpam.SEPEDA)
                                                viewModel.ubahFilterStasiunSepeda(stasiun.stasiunId)
                                            },
                                            onEditClick = {
                                                sembunyikanKeyboard()
                                                viewModel.resetStatusAksi()
                                                onEditStasiunClick(stasiun.stasiunId)
                                            },
                                            onHapusClick = {
                                                sembunyikanKeyboard()
                                                viewModel.resetStatusAksi()
                                                idStasiunHapus = stasiun.stasiunId
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        TabArmadaSatpam.SEPEDA -> {
                            val adaFilter = viewModel.kataKunciPencarian.isNotBlank() ||
                                    viewModel.filterStatusSepeda != null ||
                                    viewModel.filterStasiunIdSepeda != null

                            if (uiState.daftarSepeda.isEmpty()) {
                                TampilanKosongGowesKuy(
                                    judul = if (adaFilter) {
                                        "Unit Sepeda Tidak Ditemukan"
                                    } else {
                                        "Belum Ada Unit Sepeda"
                                    },
                                    deskripsi = if (adaFilter) {
                                        "Tidak ada sepeda yang cocok dengan pencarian, status, atau stasiun yang dipilih."
                                    } else {
                                        "Tambahkan unit sepeda baru agar tersedia untuk dipinjam oleh mahasiswa."
                                    },
                                    ikon = if (adaFilter) {
                                        Icons.Rounded.SearchOff
                                    } else {
                                        Icons.Rounded.PedalBike
                                    },
                                    teksTombol = if (adaFilter) "Reset Filter" else "Tambah Sepeda",
                                    onTombolClick = {
                                        sembunyikanKeyboard()
                                        if (adaFilter) {
                                            viewModel.ubahKataKunci("")
                                            viewModel.ubahFilterStatusSepeda(null)
                                            viewModel.ubahFilterStasiunSepeda(null)
                                        } else {
                                            onTambahSepedaClick()
                                        }
                                    }
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 6.dp,
                                        bottom = 88.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (statusAksi is StatusAksiArmada.Error && !statusAksi.isSesiBerakhir) {
                                        item(key = "error_aksi_sepeda") {
                                            BannerErrorGowesKuy(pesan = statusAksi.pesan)
                                        }
                                    }

                                    item(key = "header_jumlah_sepeda") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Daftar Unit (${uiState.daftarSepeda.size})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = colorResource(R.color.teks_utama)
                                            )
                                            val jumlahTersedia = uiState.daftarSepeda.count {
                                                it.statusSepeda.trim().equals(
                                                    StatusSepeda.TERSEDIA,
                                                    ignoreCase = true
                                                )
                                            }
                                            Text(
                                                text = "$jumlahTersedia siap pakai",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colorResource(R.color.hijau_utama)
                                            )
                                        }
                                    }

                                    items(
                                        items = uiState.daftarSepeda,
                                        key = { it.sepedaId }
                                    ) { sepeda ->
                                        KartuSepedaSatpam(
                                            sepeda = sepeda,
                                            isSedangAksi = isSedangAksi,
                                            isKartuIniDiproses = isSedangAksi &&
                                                    idSepedaDiproses == sepeda.sepedaId,
                                            onUbahStatusClick = {
                                                sembunyikanKeyboard()
                                                viewModel.resetStatusAksi()
                                                idSepedaUbahStatus = sepeda.sepedaId
                                            },
                                            onEditClick = {
                                                sembunyikanKeyboard()
                                                viewModel.resetStatusAksi()
                                                onEditSepedaClick(sepeda.sepedaId)
                                            },
                                            onHapusClick = {
                                                sembunyikanKeyboard()
                                                viewModel.resetStatusAksi()
                                                idSepedaHapus = sepeda.sepedaId
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (stasiunHapus != null) {
        DialogKonfirmasiGowesKuy(
            judul = "Hapus Stasiun?",
            pesan = "Stasiun ${stasiunHapus.namaStasiun} (${stasiunHapus.keteranganLokasi}) akan dihapus dari daftar armada. Pastikan tidak ada unit sepeda atau transaksi aktif yang masih terikat pada stasiun ini.",
            teksKonfirmasi = "Ya, Hapus",
            teksBatal = stringResource(R.string.no),
            isDestruktif = true,
            onKonfirmasi = {
                val targetId = stasiunHapus.stasiunId
                idStasiunHapus = null
                idStasiunDiproses = targetId
                viewModel.hapusStasiun(targetId)
            },
            onBatal = { idStasiunHapus = null }
        )
    }

    if (sepedaHapus != null) {
        DialogKonfirmasiGowesKuy(
            judul = "Hapus Unit Sepeda?",
            pesan = "Unit sepeda ${sepedaHapus.kodeSepeda} (${sepedaHapus.merk.ifBlank { "Sepeda Kampus" }}) akan dihapus permanen. Unit yang sedang dipesan atau dipinjam tidak dapat dihapus.",
            teksKonfirmasi = "Ya, Hapus",
            teksBatal = stringResource(R.string.no),
            isDestruktif = true,
            onKonfirmasi = {
                val targetId = sepedaHapus.sepedaId
                idSepedaHapus = null
                idSepedaDiproses = targetId
                viewModel.hapusSepeda(targetId)
            },
            onBatal = { idSepedaHapus = null }
        )
    }

    if (sepedaUbahStatus != null && dataSukses != null) {
        DialogUbahStatusSepeda(
            sepeda = sepedaUbahStatus,
            daftarStasiun = dataSukses.daftarStasiun,
            onSimpan = { statusBaru, stasiunTujuanId ->
                val targetId = sepedaUbahStatus.sepedaId
                idSepedaUbahStatus = null
                idSepedaDiproses = targetId
                viewModel.ubahStatusSepeda(
                    sepedaId = targetId,
                    statusBaru = statusBaru,
                    stasiunId = stasiunTujuanId
                )
            },
            onTutup = { idSepedaUbahStatus = null }
        )
    }

    if (tampilDialogFilterStasiun && dataSukses != null) {
        DialogFilterStasiunSepeda(
            daftarStasiun = dataSukses.daftarStasiun,
            stasiunIdTerpilih = viewModel.filterStasiunIdSepeda,
            onPilih = { stasiunId ->
                tampilDialogFilterStasiun = false
                viewModel.resetStatusAksi()
                viewModel.ubahFilterStasiunSepeda(stasiunId)
            },
            onTutup = { tampilDialogFilterStasiun = false }
        )
    }
}

@Composable
private fun KartuRingkasanArmadaSatpam(
    ringkasan: RingkasanArmada,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colorResource(R.color.latar_kartu),
        border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ItemMetrikArmada(
                label = "Stasiun Buka",
                nilai = "${ringkasan.stasiunBuka}/${ringkasan.totalStasiun}",
                warnaAksen = colorResource(R.color.hijau_utama),
                warnaLatar = colorResource(R.color.hijau_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikArmada(
                label = "Sepeda Siap",
                nilai = "${ringkasan.sepedaTersedia}/${ringkasan.totalSepeda}",
                warnaAksen = colorResource(R.color.kuning_tua),
                warnaLatar = colorResource(R.color.kuning_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikArmada(
                label = "Perbaikan",
                nilai = "${ringkasan.sepedaPerbaikan}",
                warnaAksen = colorResource(R.color.merah_marun),
                warnaLatar = colorResource(R.color.merah_muda),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ItemMetrikArmada(
    label: String,
    nilai: String,
    warnaAksen: Color,
    warnaLatar: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = warnaLatar
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = nilai,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = warnaAksen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colorResource(R.color.teks_sekunder),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PemilihTabArmadaSatpam(
    tabAktif: TabArmadaSatpam,
    ringkasan: RingkasanArmada,
    onPilihTab: (TabArmadaSatpam) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colorResource(R.color.latar_permukaan_hangat),
        border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TombolTabArmada(
                teks = "Stasiun (${ringkasan.totalStasiun})",
                terpilih = tabAktif == TabArmadaSatpam.STASIUN,
                onClick = { onPilihTab(TabArmadaSatpam.STASIUN) },
                modifier = Modifier.weight(1f)
            )
            TombolTabArmada(
                teks = "Sepeda (${ringkasan.totalSepeda})",
                terpilih = tabAktif == TabArmadaSatpam.SEPEDA,
                onClick = { onPilihTab(TabArmadaSatpam.SEPEDA) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TombolTabArmada(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (terpilih) {
            colorResource(R.color.hijau_utama)
        } else {
            Color.Transparent
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = teks,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (terpilih) FontWeight.Bold else FontWeight.Medium,
                color = if (terpilih) {
                    colorResource(R.color.white)
                } else {
                    colorResource(R.color.teks_sekunder)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BarisFilterStasiunSepeda(
    namaStasiunTerpilih: String?,
    adaFilterStasiun: Boolean,
    enabled: Boolean,
    onPilihStasiunClick: () -> Unit,
    onResetStasiunClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onPilihStasiunClick,
            enabled = enabled,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp),
            color = if (adaFilterStasiun) {
                colorResource(R.color.hijau_muda)
            } else {
                colorResource(R.color.latar_kartu)
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (adaFilterStasiun) {
                    colorResource(R.color.hijau_utama)
                } else {
                    colorResource(R.color.garis_pembatas)
                }
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FilterList,
                    contentDescription = null,
                    tint = if (adaFilterStasiun) {
                        colorResource(R.color.hijau_utama)
                    } else {
                        colorResource(R.color.teks_sekunder)
                    },
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (adaFilterStasiun) {
                        "Stasiun: ${namaStasiunTerpilih ?: "Terpilih"}"
                    } else {
                        "Semua Stasiun"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (adaFilterStasiun) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (adaFilterStasiun) {
                        colorResource(R.color.hijau_tua)
                    } else {
                        colorResource(R.color.teks_sekunder)
                    },
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Filter stasiun",
                    tint = colorResource(R.color.teks_sekunder),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (adaFilterStasiun) {
            TextButton(
                onClick = onResetStasiunClick,
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    color = colorResource(R.color.merah_marun),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun KartuStasiunSatpam(
    stasiun: DataStasiun,
    isSedangAksi: Boolean,
    isKartuIniDiproses: Boolean,
    onLihatUnitClick: () -> Unit,
    onEditClick: () -> Unit,
    onHapusClick: () -> Unit
) {
    val isBuka = stasiun.statusStasiun.trim().equals(StatusStasiun.BUKA, ignoreCase = true)
    val rasioKetersediaan = if (stasiun.kapasitas > 0) {
        (stasiun.jumlahTersedia.toFloat() / stasiun.kapasitas.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val warnaIndikator = when {
        !isBuka -> colorResource(R.color.status_tutup)
        stasiun.jumlahTersedia <= 0 -> colorResource(R.color.merah_marun)
        rasioKetersediaan <= 0.3f -> colorResource(R.color.kuning_emas)
        else -> colorResource(R.color.hijau_utama)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colorResource(R.color.latar_kartu),
        border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isBuka) {
                        colorResource(R.color.hijau_muda)
                    } else {
                        colorResource(R.color.latar_permukaan_hangat)
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsBike,
                            contentDescription = null,
                            tint = if (isBuka) {
                                colorResource(R.color.hijau_utama)
                            } else {
                                colorResource(R.color.status_tutup)
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stasiun.namaStasiun,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colorResource(R.color.teks_sekunder),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = stasiun.keteranganLokasi,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.teks_sekunder),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                BadgeStatusGowesKuy(status = stasiun.statusStasiun)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LinearProgressIndicator(
                    progress = { rasioKetersediaan },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = warnaIndikator,
                    trackColor = colorResource(R.color.latar_permukaan_hangat)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kapasitas ${stasiun.kapasitas} • ${stasiun.slotKosong} slot kosong",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorResource(R.color.teks_sekunder),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${stasiun.jumlahTersedia} tersedia",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.teks_utama)
                    )
                }
            }

            HorizontalDivider(color = colorResource(R.color.garis_pembatas))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onLihatUnitClick,
                    enabled = !isSedangAksi,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    border = BorderStroke(1.dp, colorResource(R.color.hijau_utama)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colorResource(R.color.hijau_utama)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Unit",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onEditClick,
                    enabled = !isSedangAksi,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    border = BorderStroke(1.dp, colorResource(R.color.kuning_emas)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorResource(R.color.kuning_muda),
                        contentColor = colorResource(R.color.kuning_tua)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onHapusClick,
                    enabled = !isSedangAksi,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    border = BorderStroke(1.dp, colorResource(R.color.merah_marun)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorResource(R.color.merah_muda),
                        contentColor = colorResource(R.color.merah_marun)
                    )
                ) {
                    if (isKartuIniDiproses) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = colorResource(R.color.merah_marun)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Hapus",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuSepedaSatpam(
    sepeda: DataSepeda,
    isSedangAksi: Boolean,
    isKartuIniDiproses: Boolean,
    onUbahStatusClick: () -> Unit,
    onEditClick: () -> Unit,
    onHapusClick: () -> Unit
) {
    val statusTrim = sepeda.statusSepeda.trim()
    val isPerbaikan = statusTrim.equals(StatusSepeda.PERBAIKAN, ignoreCase = true)

    val warnaLatarIkon = when {
        statusTrim.equals(StatusSepeda.TERSEDIA, ignoreCase = true) -> colorResource(R.color.hijau_muda)
        statusTrim.equals(StatusSepeda.DIPESAN, ignoreCase = true) -> colorResource(R.color.kuning_muda)
        statusTrim.equals(StatusSepeda.DIPINJAM, ignoreCase = true) -> colorResource(R.color.hijau_muda)
        isPerbaikan -> colorResource(R.color.merah_muda)
        else -> colorResource(R.color.latar_permukaan_hangat)
    }
    val warnaIkon = when {
        statusTrim.equals(StatusSepeda.TERSEDIA, ignoreCase = true) -> colorResource(R.color.status_tersedia)
        statusTrim.equals(StatusSepeda.DIPESAN, ignoreCase = true) -> colorResource(R.color.status_dipesan)
        statusTrim.equals(StatusSepeda.DIPINJAM, ignoreCase = true) -> colorResource(R.color.status_dipinjam)
        isPerbaikan -> colorResource(R.color.status_perbaikan)
        else -> colorResource(R.color.status_tutup)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colorResource(R.color.latar_kartu),
        border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = warnaLatarIkon,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPerbaikan) {
                                Icons.Rounded.Build
                            } else {
                                Icons.Rounded.PedalBike
                            },
                            contentDescription = null,
                            tint = warnaIkon,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = sepeda.kodeSepeda,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = sepeda.merk.ifBlank { "Sepeda Kampus" },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!sepeda.namaStasiun.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = colorResource(R.color.teks_petunjuk),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = sepeda.namaStasiun,
                                style = MaterialTheme.typography.labelSmall,
                                color = colorResource(R.color.teks_sekunder),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                BadgeStatusGowesKuy(status = sepeda.statusSepeda)
            }

            HorizontalDivider(color = colorResource(R.color.garis_pembatas))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onUbahStatusClick,
                    enabled = !isSedangAksi,
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.hijau_utama),
                        contentColor = colorResource(R.color.white)
                    )
                ) {
                    if (isKartuIniDiproses) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = colorResource(R.color.white)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Status",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onEditClick,
                    enabled = !isSedangAksi,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    border = BorderStroke(1.dp, colorResource(R.color.kuning_emas)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorResource(R.color.kuning_muda),
                        contentColor = colorResource(R.color.kuning_tua)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = onHapusClick,
                    enabled = !isSedangAksi,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    border = BorderStroke(1.dp, colorResource(R.color.merah_marun)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colorResource(R.color.merah_muda),
                        contentColor = colorResource(R.color.merah_marun)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Hapus",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogUbahStatusSepeda(
    sepeda: DataSepeda,
    daftarStasiun: List<DataStasiun>,
    onSimpan: (statusBaru: String, stasiunId: Int?) -> Unit,
    onTutup: () -> Unit
) {
    val statusTrim = sepeda.statusSepeda.trim()
    val isTerkunciTransaksi = statusTrim.equals(StatusSepeda.DIPESAN, ignoreCase = true) ||
            statusTrim.equals(StatusSepeda.DIPINJAM, ignoreCase = true)

    var statusDipilih by rememberSaveable(sepeda.sepedaId) {
        mutableStateOf(
            if (statusTrim.equals(StatusSepeda.PERBAIKAN, ignoreCase = true)) {
                StatusSepeda.TERSEDIA
            } else {
                StatusSepeda.PERBAIKAN
            }
        )
    }
    var stasiunTujuanId by rememberSaveable(sepeda.sepedaId) {
        mutableStateOf<Int?>(null)
    }

    val daftarOpsiStatus = listOf(
        StatusSepeda.TERSEDIA to "Tersedia",
        StatusSepeda.PERBAIKAN to "Perbaikan"
    )

    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Ubah Status Sepeda",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${sepeda.kodeSepeda} (${sepeda.merk.ifBlank { "Sepeda Kampus" }}) • Saat ini: ${formatLabelStatus(sepeda.statusSepeda)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.teks_sekunder)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isTerkunciTransaksi) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = colorResource(R.color.kuning_muda),
                        border = BorderStroke(1.dp, colorResource(R.color.kuning_emas))
                    ) {
                        Text(
                            text = "Unit ini sedang terikat transaksi aktif sehingga status dan lokasinya tidak dapat diubah manual. Selesaikan transaksi terkait pada menu Transaksi terlebih dahulu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.teks_utama),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Status Operasional Baru",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        daftarOpsiStatus.forEach { (nilai, label) ->
                            val terpilih = statusDipilih.equals(nilai, ignoreCase = true)
                            FilterChip(
                                selected = terpilih,
                                onClick = { statusDipilih = nilai },
                                enabled = !isTerkunciTransaksi,
                                modifier = Modifier.weight(1f),
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = if (terpilih) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (terpilih) {
                                        colorResource(R.color.hijau_utama)
                                    } else {
                                        colorResource(R.color.garis_pembatas)
                                    }
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = colorResource(R.color.latar_krem),
                                    labelColor = colorResource(R.color.teks_sekunder),
                                    selectedContainerColor = colorResource(R.color.hijau_muda),
                                    selectedLabelColor = colorResource(R.color.hijau_tua)
                                )
                            )
                        }
                    }
                }

                if (daftarStasiun.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Relokasi Stasiun (Opsional)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.teks_utama)
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item(key = "tetap_stasiun_saat_ini") {
                                ItemOpsiStasiunDialog(
                                    judul = "Pertahankan stasiun saat ini",
                                    subjudul = "Hanya perbarui status unit sepeda",
                                    terpilih = stasiunTujuanId == null,
                                    enabled = !isTerkunciTransaksi,
                                    onClick = { stasiunTujuanId = null }
                                )
                            }
                            items(
                                items = daftarStasiun,
                                key = { it.stasiunId }
                            ) { stasiun ->
                                val isStasiunSaatIni = stasiun.stasiunId == sepeda.stasiunId
                                val bisaDipilih = !isTerkunciTransaksi &&
                                        (isStasiunSaatIni || stasiun.slotKosong > 0)
                                val infoSlot = if (stasiun.slotKosong > 0) {
                                    "${stasiun.slotKosong} slot kosong"
                                } else {
                                    "Slot penuh"
                                }
                                ItemOpsiStasiunDialog(
                                    judul = stasiun.namaStasiun,
                                    subjudul = "${stasiun.keteranganLokasi} • $infoSlot",
                                    terpilih = stasiunTujuanId == stasiun.stasiunId,
                                    enabled = bisaDipilih,
                                    onClick = { stasiunTujuanId = stasiun.stasiunId }
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onTutup) {
                Text(
                    text = "Batal",
                    color = colorResource(R.color.teks_sekunder)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSimpan(statusDipilih, stasiunTujuanId) },
                enabled = !isTerkunciTransaksi,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.hijau_utama),
                    contentColor = colorResource(R.color.white),
                    disabledContainerColor = colorResource(R.color.garis_pembatas),
                    disabledContentColor = colorResource(R.color.teks_petunjuk)
                )
            ) {
                Text(
                    text = "Simpan",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun DialogFilterStasiunSepeda(
    daftarStasiun: List<DataStasiun>,
    stasiunIdTerpilih: Int?,
    onPilih: (Int?) -> Unit,
    onTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        title = {
            Text(
                text = "Filter Berdasarkan Stasiun",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "semua_stasiun") {
                    ItemOpsiStasiunDialog(
                        judul = "Semua Stasiun",
                        subjudul = "Tampilkan unit dari seluruh titik parkir",
                        terpilih = stasiunIdTerpilih == null,
                        onClick = { onPilih(null) }
                    )
                }
                items(
                    items = daftarStasiun,
                    key = { it.stasiunId }
                ) { stasiun ->
                    ItemOpsiStasiunDialog(
                        judul = stasiun.namaStasiun,
                        subjudul = "${stasiun.keteranganLokasi} • ${stasiun.jumlahTersedia}/${stasiun.kapasitas} siap • ${stasiun.slotKosong} slot kosong",
                        terpilih = stasiunIdTerpilih == stasiun.stasiunId,
                        onClick = { onPilih(stasiun.stasiunId) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onTutup) {
                Text(
                    text = "Tutup",
                    color = colorResource(R.color.teks_sekunder)
                )
            }
        }
    )
}

@Composable
private fun ItemOpsiStasiunDialog(
    judul: String,
    subjudul: String,
    terpilih: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = when {
            terpilih -> colorResource(R.color.hijau_muda)
            !enabled -> colorResource(R.color.latar_permukaan_hangat)
            else -> colorResource(R.color.latar_krem)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (terpilih) {
                colorResource(R.color.hijau_utama)
            } else {
                colorResource(R.color.garis_pembatas)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) {
                        colorResource(R.color.teks_utama)
                    } else {
                        colorResource(R.color.teks_petunjuk)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subjudul,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.teks_sekunder),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (terpilih) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Terpilih",
                    tint = colorResource(R.color.hijau_utama),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}