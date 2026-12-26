package com.example.goweskuy.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.modeldata.DataLaporan
import com.example.goweskuy.modeldata.StatusLaporan
import com.example.goweskuy.modeldata.formatWaktuWib
import com.example.goweskuy.uicontroller.route.DestinasiLaporanMahasiswa
import com.example.goweskuy.viewmodel.LaporanMahasiswaViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.UiStateDaftarLaporanMahasiswa

@Composable
fun HalamanLaporanMahasiswa(
    onNavigateTab: (String) -> Unit,
    onProfilClick: () -> Unit,
    onBuatLaporanClick: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LaporanMahasiswaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val uiState = viewModel.uiStateLaporan
    var sudahPernahTampil by rememberSaveable { mutableStateOf(false) }
    var idLaporanDetail by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        if (sudahPernahTampil) {
            viewModel.muatLaporanSaya()
        } else {
            sudahPernahTampil = true
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UiStateDaftarLaporanMahasiswa.Error && uiState.isSesiBerakhir) {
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
        StatusLaporan.BARU to "Baru",
        StatusLaporan.DITINDAKLANJUTI to "Ditindaklanjuti",
        StatusLaporan.SELESAI to "Selesai"
    )

    val laporanDetail = (uiState as? UiStateDaftarLaporanMahasiswa.Sukses)
        ?.daftarLaporan
        ?.firstOrNull { it.laporanId == idLaporanDetail }

    val tampilkanFab = uiState is UiStateDaftarLaporanMahasiswa.Sukses &&
            (uiState.daftarLaporan.isNotEmpty() || viewModel.filterStatus != null)

    Scaffold(
        modifier = modifier,
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            HeaderGradasiGowesKuy(
                subjudul = "Pelaporan Armada",
                judul = stringResource(DestinasiLaporanMahasiswa.titleRes),
                onRefresh = { viewModel.muatLaporanSaya() },
                onProfilClick = onProfilClick
            )
        },
        bottomBar = {
            BottomNavMahasiswa(
                ruteSaatIni = DestinasiLaporanMahasiswa.route,
                onNavigasi = onNavigateTab
            )
        },
        floatingActionButton = {
            if (tampilkanFab) {
                ExtendedFloatingActionButton(
                    onClick = onBuatLaporanClick,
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
                            text = "Buat Laporan",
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
            BarisFilterChipGowesKuy(
                daftarOpsi = daftarFilterStatus,
                nilaiTerpilih = viewModel.filterStatus,
                onPilih = { viewModel.ubahFilterStatus(it) },
                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
            )

            when (uiState) {
                is UiStateDaftarLaporanMahasiswa.Loading -> {
                    TampilanLoadingGowesKuy(pesan = "Memuat daftar laporan kendala...")
                }

                is UiStateDaftarLaporanMahasiswa.Error -> {
                    TampilanErrorGowesKuy(
                        pesan = uiState.pesan,
                        onCobaLagi = { viewModel.muatLaporanSaya() }
                    )
                }

                is UiStateDaftarLaporanMahasiswa.Sukses -> {
                    val adaFilter = viewModel.filterStatus != null

                    if (uiState.daftarLaporan.isEmpty()) {
                        TampilanKosongGowesKuy(
                            judul = if (adaFilter) {
                                "Tidak Ada Laporan ${formatLabelStatus(viewModel.filterStatus.orEmpty())}"
                            } else {
                                "Belum Ada Laporan Kendala"
                            },
                            deskripsi = if (adaFilter) {
                                "Belum ada laporan Anda yang berada pada status tersebut saat ini."
                            } else {
                                "Menemukan sepeda rusak atau terkendala di stasiun? Kirim laporan agar segera ditangani petugas."
                            },
                            ikon = if (adaFilter) {
                                Icons.Rounded.SearchOff
                            } else {
                                Icons.Rounded.ReportProblem
                            },
                            teksTombol = if (adaFilter) "Tampilkan Semua" else "Buat Laporan",
                            onTombolClick = {
                                if (adaFilter) {
                                    viewModel.ubahFilterStatus(null)
                                } else {
                                    onBuatLaporanClick()
                                }
                            }
                        )
                    } else {
                        val jumlahAktif = uiState.daftarLaporan.count {
                            val status = it.statusLaporan.trim()
                            status.equals(StatusLaporan.BARU, ignoreCase = true) ||
                                    status.equals(StatusLaporan.DITINDAKLANJUTI, ignoreCase = true)
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 88.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item(key = "ringkasan_jumlah_laporan") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Laporan Anda (${uiState.daftarLaporan.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.teks_utama)
                                    )
                                    Text(
                                        text = if (jumlahAktif > 0) {
                                            "$jumlahAktif dalam penanganan"
                                        } else {
                                            "Semua tertangani"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (jumlahAktif > 0) {
                                            colorResource(R.color.kuning_tua)
                                        } else {
                                            colorResource(R.color.hijau_utama)
                                        }
                                    )
                                }
                            }

                            items(
                                items = uiState.daftarLaporan,
                                key = { it.laporanId }
                            ) { laporan ->
                                KartuLaporanMahasiswa(
                                    laporan = laporan,
                                    onClick = { idLaporanDetail = laporan.laporanId }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (laporanDetail != null) {
        DialogDetailLaporanMahasiswa(
            laporan = laporanDetail,
            onTutup = { idLaporanDetail = null }
        )
    }
}

@Composable
private fun KartuLaporanMahasiswa(
    laporan: DataLaporan,
    onClick: () -> Unit
) {
    val statusTrim = laporan.statusLaporan.trim()
    val isSelesai = statusTrim.equals(StatusLaporan.SELESAI, ignoreCase = true)
    val isDitindaklanjuti = statusTrim.equals(StatusLaporan.DITINDAKLANJUTI, ignoreCase = true)

    val ikonStatus = when {
        isSelesai -> Icons.Rounded.CheckCircle
        isDitindaklanjuti -> Icons.Rounded.Build
        else -> Icons.Rounded.ReportProblem
    }
    val warnaLatarIkon = when {
        isSelesai -> colorResource(R.color.hijau_muda)
        isDitindaklanjuti -> colorResource(R.color.kuning_muda)
        else -> colorResource(R.color.merah_muda)
    }
    val warnaIkon = when {
        isSelesai -> colorResource(R.color.hijau_utama)
        isDitindaklanjuti -> colorResource(R.color.kuning_tua)
        else -> colorResource(R.color.merah_marun)
    }

    val judulUnit = buildString {
        append(laporan.kodeSepeda?.ifBlank { null } ?: "Unit Sepeda")
        if (!laporan.merkSepeda.isNullOrBlank()) {
            append(" (${laporan.merkSepeda})")
        }
    }

    val infoLaporan = buildString {
        append("Laporan #${laporan.laporanId}")
        if (laporan.penyewaanId != null) {
            append(" • Sewa #${laporan.penyewaanId}")
        }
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = warnaLatarIkon,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = ikonStatus,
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
                        text = judulUnit,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = infoLaporan,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BadgeStatusGowesKuy(status = laporan.statusLaporan)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colorResource(R.color.latar_permukaan_hangat)
            ) {
                Text(
                    text = laporan.deskripsi.ifBlank { "Tidak ada keterangan tambahan." },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.teks_utama),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(12.dp)
                )
            }

            HorizontalDivider(color = colorResource(R.color.garis_pembatas))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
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
                        text = laporan.namaStasiun?.ifBlank { "Stasiun tidak tercatat" }
                            ?: "Stasiun tidak tercatat",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = colorResource(R.color.teks_petunjuk),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = formatWaktuWib(laporan.dibuatPada),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorResource(R.color.teks_petunjuk)
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogDetailLaporanMahasiswa(
    laporan: DataLaporan,
    onTutup: () -> Unit
) {
    val statusSepedaSaatIni = laporan.statusSepeda?.trim().orEmpty()

    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Detail Laporan #${laporan.laporanId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    BadgeStatusGowesKuy(status = laporan.statusLaporan)
                }
                Text(
                    text = buildString {
                        append(laporan.kodeSepeda?.ifBlank { "Unit Sepeda" } ?: "Unit Sepeda")
                        if (!laporan.merkSepeda.isNullOrBlank()) {
                            append(" (${laporan.merkSepeda})")
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.hijau_utama)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BarisDetailLaporan(
                    ikon = Icons.Rounded.PedalBike,
                    label = "Unit Sepeda",
                    nilai = buildString {
                        append(laporan.kodeSepeda?.ifBlank { "-" } ?: "-")
                        if (!laporan.merkSepeda.isNullOrBlank()) {
                            append(" (${laporan.merkSepeda})")
                        }
                    }
                )
                if (statusSepedaSaatIni.isNotBlank()) {
                    BarisDetailLaporan(
                        ikon = Icons.Rounded.Build,
                        label = "Status Unit",
                        nilai = formatLabelStatus(statusSepedaSaatIni)
                    )
                }
                BarisDetailLaporan(
                    ikon = Icons.Rounded.LocationOn,
                    label = "Stasiun",
                    nilai = laporan.namaStasiun?.ifBlank { "-" } ?: "-"
                )
                if (laporan.penyewaanId != null) {
                    BarisDetailLaporan(
                        ikon = Icons.Rounded.ReceiptLong,
                        label = "Transaksi",
                        nilai = "Penyewaan #${laporan.penyewaanId}"
                    )
                }
                BarisDetailLaporan(
                    ikon = Icons.Rounded.Schedule,
                    label = "Dilaporkan",
                    nilai = formatWaktuWib(laporan.dibuatPada)
                )

                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                Text(
                    text = "Deskripsi Kendala",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.teks_utama)
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colorResource(R.color.latar_krem),
                    border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
                ) {
                    Text(
                        text = laporan.deskripsi.ifBlank { "Tidak ada keterangan tambahan." },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_utama),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onTutup,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.hijau_utama),
                    contentColor = colorResource(R.color.white)
                )
            ) {
                Text(text = "Tutup")
            }
        }
    )
}

@Composable
private fun BarisDetailLaporan(
    ikon: ImageVector,
    label: String,
    nilai: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            tint = colorResource(R.color.teks_sekunder),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colorResource(R.color.teks_sekunder),
            modifier = Modifier.width(86.dp)
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.teks_utama),
            modifier = Modifier.weight(1f)
        )
    }
}