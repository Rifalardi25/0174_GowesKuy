package com.example.goweskuy.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.modeldata.formatDurasi
import com.example.goweskuy.uicontroller.route.DestinasiRiwayatMahasiswa
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.PreviewBuktiSewa
import com.example.goweskuy.viewmodel.RiwayatMahasiswaViewModel
import com.example.goweskuy.viewmodel.StatusAksiRiwayat
import com.example.goweskuy.viewmodel.UiStateRiwayatMahasiswa

@Composable
fun HalamanRiwayatMahasiswa(
    onNavigateTab: (String) -> Unit,
    onProfilClick: () -> Unit,
    onCariStasiunClick: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RiwayatMahasiswaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val uiState = viewModel.uiStateRiwayat
    val statusAksi = viewModel.statusAksi
    val previewBukti = viewModel.previewBuktiSewa
    val isSedangAksi = statusAksi is StatusAksiRiwayat.Loading

    var sudahPernahTampil by rememberSaveable { mutableStateOf(false) }
    var idBatalKonfirmasi by rememberSaveable { mutableStateOf<Int?>(null) }
    var idAksiDiproses by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        if (sudahPernahTampil) {
            viewModel.muatRiwayatPenyewaan()
        } else {
            sudahPernahTampil = true
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UiStateRiwayatMahasiswa.Error && uiState.isSesiBerakhir) {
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
            is StatusAksiRiwayat.Sukses -> {
                idAksiDiproses = null
                Toast.makeText(context, statusAksi.pesan, Toast.LENGTH_SHORT).show()
                viewModel.resetStatusAksi()
            }
            is StatusAksiRiwayat.Error -> {
                idAksiDiproses = null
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
            is StatusAksiRiwayat.Idle -> {
                idAksiDiproses = null
            }
            is StatusAksiRiwayat.Loading -> Unit
        }
    }

    val daftarFilterStatus = listOf(
        null to "Semua",
        "dipesan" to "Dipesan",
        "dipinjam" to "Dipinjam",
        "selesai" to "Selesai",
        "dibatalkan" to "Dibatalkan"
    )

    val penyewaanBatalKonfirmasi = (uiState as? UiStateRiwayatMahasiswa.Sukses)
        ?.daftarPenyewaan
        ?.firstOrNull { it.penyewaanId == idBatalKonfirmasi }

    Scaffold(
        modifier = modifier,
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            HeaderGradasiGowesKuy(
                subjudul = "Aktivitas Penyewaan",
                judul = stringResource(DestinasiRiwayatMahasiswa.titleRes),
                onRefresh = {
                    viewModel.resetStatusAksi()
                    viewModel.muatRiwayatPenyewaan()
                },
                onProfilClick = onProfilClick
            )
        },
        bottomBar = {
            BottomNavMahasiswa(
                ruteSaatIni = DestinasiRiwayatMahasiswa.route,
                onNavigasi = onNavigateTab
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
                    viewModel.resetStatusAksi()
                    viewModel.ubahFilterStatus(it)
                },
                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
            )

            when (uiState) {
                is UiStateRiwayatMahasiswa.Loading -> {
                    TampilanLoadingGowesKuy(pesan = "Memuat riwayat penyewaan Anda...")
                }

                is UiStateRiwayatMahasiswa.Error -> {
                    TampilanErrorGowesKuy(
                        pesan = uiState.pesan,
                        onCobaLagi = { viewModel.muatRiwayatPenyewaan() }
                    )
                }

                is UiStateRiwayatMahasiswa.Sukses -> {
                    val adaFilter = viewModel.filterStatus != null

                    if (uiState.daftarPenyewaan.isEmpty()) {
                        TampilanKosongGowesKuy(
                            judul = if (adaFilter) {
                                "Tidak Ada Transaksi ${formatLabelStatus(viewModel.filterStatus.orEmpty())}"
                            } else {
                                "Belum Ada Riwayat Penyewaan"
                            },
                            deskripsi = if (adaFilter) {
                                "Belum ada riwayat penyewaan dengan status yang dipilih."
                            } else {
                                "Mulai pesan sepeda dari stasiun terdekat untuk melihat aktivitas dan bukti sewa di sini."
                            },
                            ikon = if (adaFilter) {
                                Icons.Rounded.SearchOff
                            } else {
                                Icons.Rounded.History
                            },
                            teksTombol = if (adaFilter) "Tampilkan Semua" else "Cari Stasiun",
                            onTombolClick = {
                                if (adaFilter) {
                                    viewModel.ubahFilterStatus(null)
                                } else {
                                    onCariStasiunClick()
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
                            if (statusAksi is StatusAksiRiwayat.Error && !statusAksi.isSesiBerakhir) {
                                item(key = "error_aksi_riwayat") {
                                    BannerErrorGowesKuy(pesan = statusAksi.pesan)
                                }
                            }

                            item(key = "ringkasan_jumlah_riwayat") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Riwayat Transaksi (${uiState.daftarPenyewaan.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.teks_utama)
                                    )
                                    Text(
                                        text = "${uiState.daftarIdBuktiTersimpan.size} bukti luring",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorResource(R.color.hijau_utama)
                                    )
                                }
                            }

                            items(
                                items = uiState.daftarPenyewaan,
                                key = { it.penyewaanId }
                            ) { penyewaan ->
                                val buktiTersimpan =
                                    penyewaan.penyewaanId in uiState.daftarIdBuktiTersimpan
                                KartuRiwayatMahasiswa(
                                    penyewaan = penyewaan,
                                    buktiTersimpan = buktiTersimpan,
                                    isSedangAksi = isSedangAksi,
                                    isKartuIniDiproses = isSedangAksi &&
                                            idAksiDiproses == penyewaan.penyewaanId,
                                    onBatalkanClick = {
                                        viewModel.resetStatusAksi()
                                        idBatalKonfirmasi = penyewaan.penyewaanId
                                    },
                                    onSimpanBuktiClick = {
                                        viewModel.resetStatusAksi()
                                        idAksiDiproses = penyewaan.penyewaanId
                                        viewModel.simpanDanLihatBuktiSewa(penyewaan)
                                    },
                                    onLihatBuktiClick = {
                                        viewModel.resetStatusAksi()
                                        idAksiDiproses = penyewaan.penyewaanId
                                        viewModel.lihatBuktiSewaTersimpan(penyewaan)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (penyewaanBatalKonfirmasi != null) {
        DialogKonfirmasiGowesKuy(
            judul = "Batalkan Pesanan Sepeda?",
            pesan = "Pesanan unit ${penyewaanBatalKonfirmasi.kodeSepeda ?: "-"} di ${penyewaanBatalKonfirmasi.namaStasiunAsal ?: "stasiun"} akan dibatalkan dan unit kembali tersedia bagi mahasiswa lain.",
            teksKonfirmasi = "Ya, Batalkan",
            teksBatal = stringResource(R.string.no),
            isDestruktif = true,
            onKonfirmasi = {
                val targetId = penyewaanBatalKonfirmasi.penyewaanId
                idBatalKonfirmasi = null
                idAksiDiproses = targetId
                viewModel.batalkanPesanan(targetId)
            },
            onBatal = { idBatalKonfirmasi = null }
        )
    }

    if (previewBukti != null) {
        DialogPreviewBuktiSewa(
            preview = previewBukti,
            onTutup = { viewModel.tutupPreviewBuktiSewa() }
        )
    }
}

@Composable
private fun KartuRiwayatMahasiswa(
    penyewaan: DataPenyewaan,
    buktiTersimpan: Boolean,
    isSedangAksi: Boolean,
    isKartuIniDiproses: Boolean,
    onBatalkanClick: () -> Unit,
    onSimpanBuktiClick: () -> Unit,
    onLihatBuktiClick: () -> Unit
) {
    val statusNormal = penyewaan.statusPenyewaan.trim().lowercase()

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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (statusNormal) {
                        "dipesan" -> colorResource(R.color.kuning_muda)
                        "dipinjam", "selesai" -> colorResource(R.color.hijau_muda)
                        "dibatalkan" -> colorResource(R.color.merah_muda)
                        else -> colorResource(R.color.latar_permukaan_hangat)
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PedalBike,
                            contentDescription = null,
                            tint = when (statusNormal) {
                                "dipesan" -> colorResource(R.color.kuning_tua)
                                "dipinjam" -> colorResource(R.color.status_dipinjam)
                                "selesai" -> colorResource(R.color.hijau_utama)
                                "dibatalkan" -> colorResource(R.color.merah_marun)
                                else -> colorResource(R.color.teks_sekunder)
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = penyewaan.kodeSepeda?.ifBlank { "Unit Sepeda" } ?: "Unit Sepeda",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subInfo = buildString {
                        append("Transaksi #${penyewaan.penyewaanId}")
                        if (!penyewaan.merkSepeda.isNullOrBlank()) {
                            append(" • ${penyewaan.merkSepeda}")
                        }
                    }
                    Text(
                        text = subInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BadgeStatusGowesKuy(status = penyewaan.statusPenyewaan)
            }

            HorizontalDivider(color = colorResource(R.color.garis_pembatas))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BarisDetailTransaksi(
                    ikon = Icons.Rounded.LocationOn,
                    label = "Stasiun Asal",
                    nilai = penyewaan.namaStasiunAsal?.ifBlank { "-" } ?: "-"
                )

                if (!penyewaan.namaStasiunTujuan.isNullOrBlank()) {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.LocationOn,
                        label = "Stasiun Kembali",
                        nilai = penyewaan.namaStasiunTujuan
                    )
                }

                if (!penyewaan.waktuPesan.isNullOrBlank()) {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Pesan",
                        nilai = formatWaktuRingkas(penyewaan.waktuPesan)
                    )
                }

                if (!penyewaan.waktuMulai.isNullOrBlank()) {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Mulai",
                        nilai = formatWaktuRingkas(penyewaan.waktuMulai)
                    )
                }

                if (!penyewaan.waktuSelesai.isNullOrBlank()) {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Selesai",
                        nilai = formatWaktuRingkas(penyewaan.waktuSelesai)
                    )
                }

                if (penyewaan.durasiMenit != null || statusNormal == "selesai") {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.Timer,
                        label = "Durasi Sewa",
                        nilai = penyewaan.formatDurasi()
                    )
                }
            }

            when (statusNormal) {
                "dipesan" -> {
                    KotakInfoStatusTransaksi(
                        pesan = "Tunjukkan pesanan ini kepada petugas di stasiun asal untuk konfirmasi pengambilan sepeda.",
                        isPeringatan = true
                    )

                    OutlinedButton(
                        onClick = onBatalkanClick,
                        enabled = !isSedangAksi,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (!isSedangAksi) {
                                colorResource(R.color.merah_marun)
                            } else {
                                colorResource(R.color.garis_pembatas)
                            }
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colorResource(R.color.merah_muda),
                            contentColor = colorResource(R.color.merah_marun),
                            disabledContentColor = colorResource(R.color.teks_petunjuk)
                        )
                    ) {
                        if (isKartuIniDiproses) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colorResource(R.color.merah_marun)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Membatalkan...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Batalkan Pesanan",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                "dipinjam" -> {
                    KotakInfoStatusTransaksi(
                        pesan = "Sepeda sedang dalam masa pinjam. Kembalikan unit ke petugas di stasiun yang beroperasi untuk menyelesaikan transaksi.",
                        isPeringatan = false
                    )
                }

                "selesai" -> {
                    if (buktiTersimpan) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onLihatBuktiClick,
                                enabled = !isSedangAksi,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorResource(R.color.hijau_utama),
                                    contentColor = colorResource(R.color.white)
                                )
                            ) {
                                if (isKartuIniDiproses) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colorResource(R.color.white)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Membuka...")
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Lihat Bukti (.txt)",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onSimpanBuktiClick,
                                enabled = !isSedangAksi,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                border = BorderStroke(1.dp, colorResource(R.color.hijau_utama)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = colorResource(R.color.hijau_utama)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Simpan ulang bukti sewa",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onSimpanBuktiClick,
                            enabled = !isSedangAksi,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.hijau_utama),
                                contentColor = colorResource(R.color.white)
                            )
                        ) {
                            if (isKartuIniDiproses) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colorResource(R.color.white)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Menyimpan Bukti...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Simpan & Lihat Bukti (.txt)",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisDetailTransaksi(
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
            modifier = Modifier.width(102.dp)
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.teks_utama),
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun KotakInfoStatusTransaksi(
    pesan: String,
    isPeringatan: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isPeringatan) {
            colorResource(R.color.kuning_muda)
        } else {
            colorResource(R.color.latar_permukaan_hangat)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isPeringatan) {
                colorResource(R.color.kuning_emas)
            } else {
                colorResource(R.color.garis_pembatas)
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = if (isPeringatan) {
                    colorResource(R.color.kuning_tua)
                } else {
                    colorResource(R.color.hijau_utama)
                },
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.teks_utama)
            )
        }
    }
}

@Composable
private fun DialogPreviewBuktiSewa(
    preview: PreviewBuktiSewa,
    onTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colorResource(R.color.hijau_muda),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = colorResource(R.color.hijau_utama),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Bukti Sewa #${preview.penyewaanId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Unit ${preview.kodeSepeda} • Tersimpan Luring (.txt)",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorResource(R.color.teks_sekunder)
                    )
                }
            }
        },
        text = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                shape = RoundedCornerShape(12.dp),
                color = colorResource(R.color.latar_krem),
                border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
            ) {
                Box(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = preview.isiBukti,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = colorResource(R.color.teks_utama)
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

private fun formatWaktuRingkas(waktuMentah: String?): String {
    if (waktuMentah.isNullOrBlank()) return "-"
    return waktuMentah.trim()
        .replace("T", " ")
        .substringBefore(".")
        .removeSuffix("Z")
        .take(16)
}