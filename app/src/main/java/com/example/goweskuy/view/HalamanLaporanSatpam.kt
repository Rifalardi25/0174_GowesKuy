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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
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
import com.example.goweskuy.uicontroller.route.DestinasiLaporanSatpam
import com.example.goweskuy.viewmodel.LaporanSatpamViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.RingkasanLaporan
import com.example.goweskuy.viewmodel.StatusAksiLaporanSatpam
import com.example.goweskuy.viewmodel.UiStateLaporanSatpam

@Composable
fun HalamanLaporanSatpam(
    onNavigateTab: (String) -> Unit,
    onProfilClick: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LaporanSatpamViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val uiState = viewModel.uiStateLaporan
    val ringkasan = viewModel.ringkasanLaporan
    val laporanDipilih = viewModel.laporanDipilih
    val statusAksi = viewModel.statusAksi
    val isSedangAksi = statusAksi is StatusAksiLaporanSatpam.Loading

    var sudahPernahTampil by rememberSaveable { mutableStateOf(false) }
    var idLaporanDiproses by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        if (sudahPernahTampil) {
            viewModel.muatDataLaporan()
        } else {
            sudahPernahTampil = true
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UiStateLaporanSatpam.Error && uiState.isSesiBerakhir) {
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
            is StatusAksiLaporanSatpam.Sukses -> {
                idLaporanDiproses = null
                Toast.makeText(context, statusAksi.pesan, Toast.LENGTH_SHORT).show()
                viewModel.resetStatusAksi()
            }
            is StatusAksiLaporanSatpam.Error -> {
                idLaporanDiproses = null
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
            is StatusAksiLaporanSatpam.Idle -> {
                idLaporanDiproses = null
            }
            is StatusAksiLaporanSatpam.Loading -> Unit
        }
    }

    val daftarFilterStatus = listOf(
        null to "Semua",
        "menunggu" to "Menunggu",
        "diproses" to "Diproses",
        "selesai" to "Selesai"
    )

    Scaffold(
        modifier = modifier,
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            HeaderGradasiGowesKuy(
                subjudul = "Tindak Lanjut Armada",
                judul = stringResource(DestinasiLaporanSatpam.titleRes),
                onRefresh = {
                    viewModel.resetStatusAksi()
                    viewModel.muatDataLaporan()
                },
                onProfilClick = onProfilClick
            ) {
                KolomPencarianGowesKuy(
                    nilai = viewModel.kataKunciPencarian,
                    onNilaiBerubah = { viewModel.ubahKataKunci(it) },
                    placeholder = "Cari kendala, pelapor, kode sepeda, atau stasiun..."
                )
            }
        },
        bottomBar = {
            BottomNavSatpam(
                ruteSaatIni = DestinasiLaporanSatpam.route,
                onNavigasi = onNavigateTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            KartuRingkasanLaporanSatpam(
                ringkasan = ringkasan,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            BarisFilterChipGowesKuy(
                daftarOpsi = daftarFilterStatus,
                nilaiTerpilih = viewModel.filterStatus,
                onPilih = {
                    viewModel.resetStatusAksi()
                    viewModel.ubahFilterStatus(it)
                },
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            when (uiState) {
                is UiStateLaporanSatpam.Loading -> {
                    TampilanLoadingGowesKuy(pesan = "Memuat daftar laporan kendala armada...")
                }

                is UiStateLaporanSatpam.Error -> {
                    TampilanErrorGowesKuy(
                        pesan = uiState.pesan,
                        onCobaLagi = { viewModel.muatDataLaporan() }
                    )
                }

                is UiStateLaporanSatpam.Sukses -> {
                    val adaFilter = viewModel.kataKunciPencarian.isNotBlank() ||
                            viewModel.filterStatus != null

                    if (uiState.daftarLaporan.isEmpty()) {
                        TampilanKosongGowesKuy(
                            judul = if (adaFilter) {
                                "Laporan Tidak Ditemukan"
                            } else {
                                "Belum Ada Laporan Kendala"
                            },
                            deskripsi = if (adaFilter) {
                                "Tidak ada laporan yang cocok dengan kata kunci pencarian atau filter status saat ini."
                            } else {
                                "Laporan kerusakan atau kendala sepeda yang dikirim mahasiswa akan tampil di sini."
                            },
                            ikon = if (adaFilter) {
                                Icons.Rounded.SearchOff
                            } else {
                                Icons.Rounded.ReportProblem
                            },
                            teksTombol = if (adaFilter) "Reset Filter" else "Muat Ulang",
                            onTombolClick = {
                                if (adaFilter) {
                                    viewModel.ubahKataKunci("")
                                    viewModel.ubahFilterStatus(null)
                                } else {
                                    viewModel.muatDataLaporan()
                                }
                            }
                        )
                    } else {
                        val jumlahPerluTindakLanjut = uiState.daftarLaporan.count {
                            val status = it.statusLaporan.trim().lowercase()
                            status == "menunggu" || status == "diproses"
                        }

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
                            if (
                                statusAksi is StatusAksiLaporanSatpam.Error &&
                                !statusAksi.isSesiBerakhir &&
                                laporanDipilih == null
                            ) {
                                item(key = "error_aksi_laporan") {
                                    BannerErrorGowesKuy(pesan = statusAksi.pesan)
                                }
                            }

                            item(key = "header_jumlah_laporan_satpam") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daftar Laporan (${uiState.daftarLaporan.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.teks_utama)
                                    )
                                    Text(
                                        text = if (jumlahPerluTindakLanjut > 0) {
                                            "$jumlahPerluTindakLanjut perlu ditangani"
                                        } else {
                                            "Semua telah selesai"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (jumlahPerluTindakLanjut > 0) {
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
                                KartuLaporanSatpam(
                                    laporan = laporan,
                                    isSedangAksi = isSedangAksi,
                                    isKartuIniDiproses = isSedangAksi &&
                                            idLaporanDiproses == laporan.laporanId,
                                    onDetailClick = {
                                        viewModel.pilihLaporanUntukDetail(laporan)
                                    },
                                    onUbahStatusCepat = { statusBaru ->
                                        viewModel.resetStatusAksi()
                                        idLaporanDiproses = laporan.laporanId
                                        viewModel.ubahStatusLaporan(
                                            laporanId = laporan.laporanId,
                                            statusBaru = statusBaru
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (laporanDipilih != null) {
        DialogDetailLaporanSatpam(
            laporan = laporanDipilih,
            isSedangAksi = isSedangAksi,
            pesanError = (statusAksi as? StatusAksiLaporanSatpam.Error)
                ?.takeIf { !it.isSesiBerakhir }
                ?.pesan,
            onSimpanStatus = { statusBaru ->
                idLaporanDiproses = laporanDipilih.laporanId
                viewModel.ubahStatusLaporan(
                    laporanId = laporanDipilih.laporanId,
                    statusBaru = statusBaru
                )
            },
            onTutup = {
                viewModel.resetStatusAksi()
                viewModel.tutupDetailLaporan()
            }
        )
    }
}

@Composable
private fun KartuRingkasanLaporanSatpam(
    ringkasan: RingkasanLaporan,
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
            ItemMetrikLaporan(
                label = "Menunggu",
                nilai = "${ringkasan.jumlahMenunggu}",
                warnaAksen = colorResource(R.color.merah_marun),
                warnaLatar = colorResource(R.color.merah_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikLaporan(
                label = "Diproses",
                nilai = "${ringkasan.jumlahDiproses}",
                warnaAksen = colorResource(R.color.kuning_tua),
                warnaLatar = colorResource(R.color.kuning_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikLaporan(
                label = "Selesai",
                nilai = "${ringkasan.jumlahSelesai}",
                warnaAksen = colorResource(R.color.hijau_utama),
                warnaLatar = colorResource(R.color.hijau_muda),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ItemMetrikLaporan(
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
private fun KartuLaporanSatpam(
    laporan: DataLaporan,
    isSedangAksi: Boolean,
    isKartuIniDiproses: Boolean,
    onDetailClick: () -> Unit,
    onUbahStatusCepat: (String) -> Unit
) {
    val statusNormal = laporan.statusLaporan.trim().lowercase()
    val ikonStatus = when (statusNormal) {
        "selesai" -> Icons.Rounded.CheckCircle
        "diproses" -> Icons.Rounded.Build
        else -> Icons.Rounded.ReportProblem
    }
    val warnaLatarIkon = when (statusNormal) {
        "selesai" -> colorResource(R.color.hijau_muda)
        "diproses" -> colorResource(R.color.kuning_muda)
        else -> colorResource(R.color.merah_muda)
    }
    val warnaIkon = when (statusNormal) {
        "selesai" -> colorResource(R.color.hijau_utama)
        "diproses" -> colorResource(R.color.kuning_tua)
        else -> colorResource(R.color.merah_marun)
    }

    Surface(
        onClick = onDetailClick,
        enabled = !isSedangAksi,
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
                        text = laporan.jenisKendala.ifBlank { "Kendala Sepeda" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val infoUnit = buildString {
                        append("Laporan #${laporan.laporanId}")
                        val kode = laporan.kodeSepeda?.ifBlank { null }
                        if (kode != null) {
                            append(" • $kode")
                        }
                        if (!laporan.merkSepeda.isNullOrBlank()) {
                            append(" (${laporan.merkSepeda})")
                        }
                    }
                    Text(
                        text = infoUnit,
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
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = colorResource(R.color.hijau_utama),
                            modifier = Modifier.size(16.dp)
                        )
                        val infoPelapor = buildString {
                            append(laporan.namaLengkap?.ifBlank { "Mahasiswa" } ?: "Mahasiswa")
                            val nim = laporan.nim?.ifBlank { null }
                            if (nim != null) {
                                append(" ($nim)")
                            }
                        }
                        Text(
                            text = infoPelapor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.teks_utama),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = laporan.deskripsi.ifBlank { "Tidak ada keterangan tambahan." },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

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
                        text = formatWaktuLaporanSatpam(laporan.dibuatPada),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorResource(R.color.teks_petunjuk)
                    )
                }
            }

            HorizontalDivider(color = colorResource(R.color.garis_pembatas))

            when (statusNormal) {
                "menunggu" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDetailClick,
                            enabled = !isSedangAksi,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colorResource(R.color.teks_utama)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Detail",
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = { onUbahStatusCepat("diproses") },
                            enabled = !isSedangAksi,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.kuning_tua),
                                contentColor = colorResource(R.color.white),
                                disabledContainerColor = colorResource(R.color.garis_pembatas),
                                disabledContentColor = colorResource(R.color.teks_petunjuk)
                            )
                        ) {
                            if (isKartuIniDiproses) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colorResource(R.color.white)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Memproses...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Build,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Proses Laporan",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                "diproses" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDetailClick,
                            enabled = !isSedangAksi,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colorResource(R.color.teks_utama)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Detail",
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = { onUbahStatusCepat("selesai") },
                            enabled = !isSedangAksi,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.hijau_utama),
                                contentColor = colorResource(R.color.white),
                                disabledContainerColor = colorResource(R.color.garis_pembatas),
                                disabledContentColor = colorResource(R.color.teks_petunjuk)
                            )
                        ) {
                            if (isKartuIniDiproses) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colorResource(R.color.white)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Menyimpan...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Tandai Selesai",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                else -> {
                    OutlinedButton(
                        onClick = onDetailClick,
                        enabled = !isSedangAksi,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colorResource(R.color.hijau_utama)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colorResource(R.color.hijau_utama)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Lihat Detail & Status",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogDetailLaporanSatpam(
    laporan: DataLaporan,
    isSedangAksi: Boolean,
    pesanError: String?,
    onSimpanStatus: (String) -> Unit,
    onTutup: () -> Unit
) {
    val statusSaatIni = laporan.statusLaporan.trim().lowercase()
    var statusDipilih by rememberSaveable(laporan.laporanId, statusSaatIni) {
        mutableStateOf(statusSaatIni)
    }
    val adaPerubahanStatus = statusDipilih != statusSaatIni

    AlertDialog(
        onDismissRequest = {
            if (!isSedangAksi) {
                onTutup()
            }
        },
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
                        text = "Laporan #${laporan.laporanId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    BadgeStatusGowesKuy(status = laporan.statusLaporan)
                }
                Text(
                    text = laporan.jenisKendala.ifBlank { "Kendala Sepeda" },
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
                if (!pesanError.isNullOrBlank()) {
                    BannerErrorGowesKuy(pesan = pesanError)
                }

                BarisDetailLaporanSatpam(
                    ikon = Icons.Rounded.Person,
                    label = "Pelapor",
                    nilai = buildString {
                        append(laporan.namaLengkap?.ifBlank { "Mahasiswa" } ?: "Mahasiswa")
                        val nim = laporan.nim?.ifBlank { null }
                        if (nim != null) {
                            append(" ($nim)")
                        }
                    }
                )
                BarisDetailLaporanSatpam(
                    ikon = Icons.Rounded.PedalBike,
                    label = "Unit Sepeda",
                    nilai = buildString {
                        append(laporan.kodeSepeda?.ifBlank { "-" } ?: "-")
                        if (!laporan.merkSepeda.isNullOrBlank()) {
                            append(" (${laporan.merkSepeda})")
                        }
                    }
                )
                BarisDetailLaporanSatpam(
                    ikon = Icons.Rounded.LocationOn,
                    label = "Stasiun",
                    nilai = laporan.namaStasiun?.ifBlank { "-" } ?: "-"
                )
                if (laporan.penyewaanId != null) {
                    BarisDetailLaporanSatpam(
                        ikon = Icons.Rounded.ReceiptLong,
                        label = "Transaksi",
                        nilai = "Penyewaan #${laporan.penyewaanId}"
                    )
                }
                BarisDetailLaporanSatpam(
                    ikon = Icons.Rounded.Schedule,
                    label = "Dilaporkan",
                    nilai = formatWaktuLaporanSatpam(laporan.dibuatPada)
                )
                if (!laporan.diperbaruiPada.isNullOrBlank()) {
                    BarisDetailLaporanSatpam(
                        ikon = Icons.Rounded.Update,
                        label = "Diperbarui",
                        nilai = formatWaktuLaporanSatpam(laporan.diperbaruiPada)
                    )
                }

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

                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Ubah Status Penanganan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LaporanSatpamViewModel.OPSI_STATUS_LAPORAN.forEach { opsi ->
                            val terpilih = statusDipilih == opsi
                            FilterChip(
                                selected = terpilih,
                                onClick = {
                                    if (!isSedangAksi) {
                                        statusDipilih = opsi
                                    }
                                },
                                enabled = !isSedangAksi,
                                modifier = Modifier.weight(1f),
                                label = {
                                    Text(
                                        text = formatLabelStatus(opsi),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (terpilih) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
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
            }
        },
        dismissButton = {
            TextButton(
                onClick = onTutup,
                enabled = !isSedangAksi
            ) {
                Text(
                    text = "Tutup",
                    color = colorResource(R.color.teks_sekunder)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSimpanStatus(statusDipilih) },
                enabled = adaPerubahanStatus && !isSedangAksi,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.hijau_utama),
                    contentColor = colorResource(R.color.white),
                    disabledContainerColor = colorResource(R.color.garis_pembatas),
                    disabledContentColor = colorResource(R.color.teks_petunjuk)
                )
            ) {
                if (isSedangAksi) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colorResource(R.color.white)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Menyimpan...")
                } else {
                    Text(
                        text = "Simpan Status",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}

@Composable
private fun BarisDetailLaporanSatpam(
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

private fun formatWaktuLaporanSatpam(waktuMentah: String?): String {
    if (waktuMentah.isNullOrBlank()) return "-"
    return waktuMentah.trim()
        .replace("T", " ")
        .substringBefore(".")
        .removeSuffix("Z")
        .take(16)
}