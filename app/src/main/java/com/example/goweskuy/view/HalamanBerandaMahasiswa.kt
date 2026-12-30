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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.StatusPenyewaan
import com.example.goweskuy.modeldata.StatusStasiun
import com.example.goweskuy.uicontroller.route.DestinasiBerandaMahasiswa
import com.example.goweskuy.viewmodel.BerandaMahasiswaViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.UiStateDaftarStasiun

@Composable
fun HalamanBerandaMahasiswa(
    onStasiunClick: (Int) -> Unit,
    onNavigateTab: (String) -> Unit,
    onProfilClick: () -> Unit,
    onLihatSewaAktif: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaMahasiswaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val uiState = viewModel.uiStateStasiun
    val sewaAktif = viewModel.sewaAktif
    var sudahPernahTampil by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (sudahPernahTampil) {
            viewModel.muatDaftarStasiun(pakaiDelay = false)
        } else {
            sudahPernahTampil = true
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UiStateDaftarStasiun.Error && uiState.isSesiBerakhir) {
            Toast.makeText(
                context,
                "Sesi Anda telah berakhir. Silakan masuk kembali.",
                Toast.LENGTH_SHORT
            ).show()
            onSesiBerakhir()
        }
    }

    val daftarFilterStatus = listOf(
        null to "Semua",
        StatusStasiun.BUKA to "Buka",
        StatusStasiun.TUTUP to "Tutup"
    )

    Scaffold(
        modifier = modifier.tutupKeyboardSaatSentuhLuar(focusManager, keyboardController),
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            HeaderGradasiGowesKuy(
                subjudul = "Halo, ${viewModel.namaPengguna}",
                judul = stringResource(DestinasiBerandaMahasiswa.titleRes),
                onRefresh = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    viewModel.muatDaftarStasiun(pakaiDelay = false)
                },
                onProfilClick = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    onProfilClick()
                }
            ) {
                KolomPencarianGowesKuy(
                    nilai = viewModel.kataKunciPencarian,
                    onNilaiBerubah = { viewModel.ubahKataKunci(it) },
                    placeholder = "Cari nama atau lokasi stasiun..."
                )
            }
        },
        bottomBar = {
            BottomNavMahasiswa(
                ruteSaatIni = DestinasiBerandaMahasiswa.route,
                onNavigasi = { ruteTujuan ->
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    onNavigateTab(ruteTujuan)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            BarisFilterChipGowesKuy(
                daftarOpsi = daftarFilterStatus,
                nilaiTerpilih = viewModel.filterStatus,
                onPilih = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    viewModel.ubahFilterStatus(it)
                },
                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
            )

            when (uiState) {
                is UiStateDaftarStasiun.Loading -> {
                    TampilanLoadingGowesKuy(pesan = "Memuat daftar stasiun sepeda...")
                }

                is UiStateDaftarStasiun.Error -> {
                    TampilanErrorGowesKuy(
                        pesan = uiState.pesan,
                        onCobaLagi = { viewModel.muatDaftarStasiun(pakaiDelay = false) }
                    )
                }

                is UiStateDaftarStasiun.Sukses -> {
                    val adaFilterAktif = viewModel.kataKunciPencarian.isNotBlank() ||
                            viewModel.filterStatus != null

                    if (uiState.daftarStasiun.isEmpty() && sewaAktif == null) {
                        TampilanKosongGowesKuy(
                            judul = if (adaFilterAktif) {
                                "Stasiun Tidak Ditemukan"
                            } else {
                                "Belum Ada Data Stasiun"
                            },
                            deskripsi = if (adaFilterAktif) {
                                "Coba ubah kata kunci pencarian atau pilih filter status lainnya."
                            } else {
                                "Daftar stasiun sepeda kampus belum tersedia saat ini."
                            },
                            ikon = if (adaFilterAktif) {
                                Icons.Rounded.SearchOff
                            } else {
                                Icons.Rounded.DirectionsBike
                            },
                            teksTombol = if (adaFilterAktif) "Reset Pencarian" else "Muat Ulang",
                            onTombolClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                if (adaFilterAktif) {
                                    viewModel.ubahKataKunci("")
                                    viewModel.ubahFilterStatus(null)
                                } else {
                                    viewModel.muatDaftarStasiun(pakaiDelay = false)
                                }
                            }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 20.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (sewaAktif != null) {
                                item(key = "banner_sewa_aktif") {
                                    KartuSewaAktifMahasiswa(
                                        sewa = sewaAktif,
                                        onClick = {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            onLihatSewaAktif()
                                        }
                                    )
                                }
                            }

                            if (uiState.daftarStasiun.isEmpty()) {
                                item(key = "stasiun_kosong_dengan_banner") {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        color = colorResource(R.color.latar_kartu),
                                        border = BorderStroke(
                                            1.dp,
                                            colorResource(R.color.garis_pembatas)
                                        )
                                    ) {
                                        TampilanKosongGowesKuy(
                                            judul = "Stasiun Tidak Ditemukan",
                                            deskripsi = "Tidak ada stasiun yang sesuai dengan pencarian atau filter saat ini.",
                                            ikon = Icons.Rounded.SearchOff,
                                            teksTombol = "Reset Filter",
                                            onTombolClick = {
                                                focusManager.clearFocus()
                                                keyboardController?.hide()
                                                viewModel.ubahKataKunci("")
                                                viewModel.ubahFilterStatus(null)
                                            },
                                            modifier = Modifier.padding(vertical = 12.dp)
                                        )
                                    }
                                }
                            } else {
                                item(key = "ringkasan_jumlah_stasiun") {
                                    val jumlahBuka = uiState.daftarStasiun.count {
                                        it.statusStasiun.trim().equals(
                                            StatusStasiun.BUKA,
                                            ignoreCase = true
                                        )
                                    }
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
                                        Text(
                                            text = "$jumlahBuka stasiun buka",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorResource(R.color.hijau_utama),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                items(
                                    items = uiState.daftarStasiun,
                                    key = { it.stasiunId }
                                ) { stasiun ->
                                    KartuStasiunMahasiswa(
                                        stasiun = stasiun,
                                        onClick = {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            onStasiunClick(stasiun.stasiunId)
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

@Composable
private fun KartuSewaAktifMahasiswa(
    sewa: DataPenyewaan,
    onClick: () -> Unit
) {
    val statusTrim = sewa.statusPenyewaan.trim()
    val isAktif = statusTrim.equals(StatusPenyewaan.AKTIF, ignoreCase = true)
    val isMenungguPengembalian = statusTrim.equals(
        StatusPenyewaan.MENUNGGU_PENGEMBALIAN,
        ignoreCase = true
    )

    val warnaLatar = if (isAktif) {
        colorResource(R.color.hijau_muda)
    } else {
        colorResource(R.color.kuning_muda)
    }
    val warnaAksen = if (isAktif) {
        colorResource(R.color.hijau_utama)
    } else {
        colorResource(R.color.kuning_tua)
    }
    val warnaGaris = if (isAktif) {
        colorResource(R.color.hijau_utama).copy(alpha = 0.45f)
    } else {
        colorResource(R.color.kuning_emas)
    }

    val judulStatus = when {
        isAktif -> "Sedang Dipinjam"
        isMenungguPengembalian -> "Pengembalian Diajukan"
        else -> "Pesanan Menunggu"
    }

    val keteranganStatus = when {
        isAktif -> "Ketuk untuk mengajukan pengembalian atau memantau detail di menu Riwayat."
        isMenungguPengembalian -> "Serahkan sepeda dan kunci kepada petugas di ${sewa.namaStasiunTujuan ?: "stasiun tujuan"}."
        else -> "Segera temui petugas di ${sewa.namaStasiunAsal ?: "stasiun asal"} untuk konfirmasi pengambilan unit."
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = warnaLatar,
        border = BorderStroke(1.dp, warnaGaris)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colorResource(R.color.latar_kartu),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PedalBike,
                        contentDescription = null,
                        tint = warnaAksen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = judulStatus,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = warnaAksen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    BadgeStatusGowesKuy(status = sewa.statusPenyewaan)
                }

                val infoUnit = buildString {
                    append(sewa.kodeSepeda?.ifBlank { "-" } ?: "-")
                    if (!sewa.merkSepeda.isNullOrBlank()) {
                        append(" (${sewa.merkSepeda})")
                    }
                }
                val infoRute = if (isMenungguPengembalian && !sewa.namaStasiunTujuan.isNullOrBlank()) {
                    "$infoUnit • ke ${sewa.namaStasiunTujuan}"
                } else {
                    "$infoUnit di ${sewa.namaStasiunAsal ?: "Stasiun"}"
                }
                Text(
                    text = infoRute,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.teks_utama),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = keteranganStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.teks_sekunder),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Lihat riwayat",
                tint = warnaAksen
            )
        }
    }
}

@Composable
private fun KartuStasiunMahasiswa(
    stasiun: DataStasiun,
    onClick: () -> Unit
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

    val warnaTeksKetersediaan = when {
        !isBuka -> colorResource(R.color.status_tutup)
        stasiun.jumlahTersedia <= 0 -> colorResource(R.color.merah_marun)
        rasioKetersediaan <= 0.3f -> colorResource(R.color.kuning_tua)
        else -> colorResource(R.color.hijau_utama)
    }

    Surface(
        onClick = onClick,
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
                    modifier = Modifier.size(46.dp)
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
                            modifier = Modifier.size(24.dp)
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

            HorizontalDivider(color = colorResource(R.color.garis_pembatas))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        text = if (isBuka) {
                            "${stasiun.jumlahTersedia}/${stasiun.kapasitas} siap • ${stasiun.slotKosong} slot kosong"
                        } else {
                            "Stasiun ditutup • ${stasiun.slotKosong} slot kosong"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = warnaTeksKetersediaan,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lihat Unit",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(R.color.hijau_utama)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colorResource(R.color.hijau_utama),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}