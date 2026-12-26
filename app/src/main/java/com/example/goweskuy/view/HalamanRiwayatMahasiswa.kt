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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DoneAll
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
import androidx.compose.material3.TextButton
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
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.DetailPengembalian
import com.example.goweskuy.modeldata.StatusPenyewaan
import com.example.goweskuy.modeldata.formatDurasi
import com.example.goweskuy.modeldata.formatWaktuWib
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
    val transaksiKembali = viewModel.transaksiDipilihUntukKembali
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
        StatusPenyewaan.MENUNGGU_KONFIRMASI to "Menunggu Konfirmasi",
        StatusPenyewaan.AKTIF to "Aktif",
        StatusPenyewaan.MENUNGGU_PENGEMBALIAN to "Menunggu Pengembalian",
        StatusPenyewaan.SELESAI to "Selesai",
        StatusPenyewaan.DIBATALKAN to "Dibatalkan"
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
                            if (
                                statusAksi is StatusAksiRiwayat.Error &&
                                !statusAksi.isSesiBerakhir &&
                                transaksiKembali == null
                            ) {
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
                                    onAjukanKembaliClick = {
                                        viewModel.resetStatusAksi()
                                        viewModel.bukaDialogAjukanPengembalian(penyewaan)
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
            pesan = "Pengajuan peminjaman unit ${penyewaanBatalKonfirmasi.kodeSepeda ?: "-"} di ${penyewaanBatalKonfirmasi.namaStasiunAsal ?: "stasiun"} akan dibatalkan dan unit kembali tersedia bagi mahasiswa lain.",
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

    if (transaksiKembali != null) {
        DialogAjukanPengembalianMahasiswa(
            penyewaan = transaksiKembali,
            detailPengembalian = viewModel.detailPengembalian,
            daftarStasiunBuka = viewModel.daftarStasiunBuka,
            isSedangAksi = isSedangAksi,
            pesanError = (statusAksi as? StatusAksiRiwayat.Error)
                ?.takeIf { !it.isSesiBerakhir }
                ?.pesan,
            onPilihStasiun = { stasiun ->
                viewModel.pilihStasiunTujuan(
                    stasiunId = stasiun.stasiunId,
                    namaStasiun = stasiun.namaStasiun
                )
            },
            onAjukan = {
                idAksiDiproses = transaksiKembali.penyewaanId
                viewModel.ajukanPengembalian()
            },
            onTutup = {
                viewModel.resetStatusAksi()
                viewModel.tutupDialogAjukanPengembalian()
            }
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
    onAjukanKembaliClick: () -> Unit,
    onSimpanBuktiClick: () -> Unit,
    onLihatBuktiClick: () -> Unit
) {
    val statusTrim = penyewaan.statusPenyewaan.trim()
    val isMenungguKonfirmasi = statusTrim.equals(
        StatusPenyewaan.MENUNGGU_KONFIRMASI,
        ignoreCase = true
    )
    val isAktif = statusTrim.equals(StatusPenyewaan.AKTIF, ignoreCase = true)
    val isMenungguPengembalian = statusTrim.equals(
        StatusPenyewaan.MENUNGGU_PENGEMBALIAN,
        ignoreCase = true
    )
    val isSelesai = statusTrim.equals(StatusPenyewaan.SELESAI, ignoreCase = true)
    val isDibatalkan = statusTrim.equals(StatusPenyewaan.DIBATALKAN, ignoreCase = true)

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
                    color = when {
                        isMenungguKonfirmasi || isMenungguPengembalian -> colorResource(R.color.kuning_muda)
                        isAktif || isSelesai -> colorResource(R.color.hijau_muda)
                        isDibatalkan -> colorResource(R.color.merah_muda)
                        else -> colorResource(R.color.latar_permukaan_hangat)
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PedalBike,
                            contentDescription = null,
                            tint = when {
                                isMenungguKonfirmasi || isMenungguPengembalian -> colorResource(R.color.kuning_tua)
                                isAktif -> colorResource(R.color.status_dipinjam)
                                isSelesai -> colorResource(R.color.hijau_utama)
                                isDibatalkan -> colorResource(R.color.merah_marun)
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
                        label = "Stasiun Tujuan",
                        nilai = penyewaan.namaStasiunTujuan
                    )
                }

                if (!penyewaan.waktuPengajuan.isNullOrBlank()) {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Pengajuan",
                        nilai = formatWaktuWib(penyewaan.waktuPengajuan)
                    )
                }

                if (!penyewaan.waktuMulai.isNullOrBlank()) {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Mulai",
                        nilai = formatWaktuWib(penyewaan.waktuMulai)
                    )
                }

                if (!penyewaan.waktuSelesai.isNullOrBlank()) {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Selesai",
                        nilai = formatWaktuWib(penyewaan.waktuSelesai)
                    )
                }

                if (penyewaan.durasiMenit != null || isSelesai) {
                    BarisDetailTransaksi(
                        ikon = Icons.Rounded.Timer,
                        label = "Durasi Sewa",
                        nilai = penyewaan.formatDurasi()
                    )
                }
            }

            when {
                isMenungguKonfirmasi -> {
                    KotakInfoStatusTransaksi(
                        pesan = "Tunjukkan pengajuan ini kepada petugas di ${penyewaan.namaStasiunAsal ?: "stasiun asal"} untuk konfirmasi pengambilan sepeda.",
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

                isAktif -> {
                    KotakInfoStatusTransaksi(
                        pesan = "Sepeda sedang digunakan. Pilih stasiun tujuan yang beroperasi dan masih memiliki slot kosong saat hendak mengembalikan sepeda.",
                        isPeringatan = false
                    )

                    Button(
                        onClick = onAjukanKembaliClick,
                        enabled = !isSedangAksi,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.hijau_utama),
                            contentColor = colorResource(R.color.white),
                            disabledContainerColor = colorResource(R.color.garis_pembatas),
                            disabledContentColor = colorResource(R.color.teks_petunjuk)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ajukan Pengembalian",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                isMenungguPengembalian -> {
                    KotakInfoStatusTransaksi(
                        pesan = "Pengajuan pengembalian ke ${penyewaan.namaStasiunTujuan ?: "stasiun tujuan"} sudah dikirim. Serahkan sepeda dan kunci kepada petugas di stasiun tujuan untuk verifikasi selesai.",
                        isPeringatan = true
                    )
                }

                isSelesai -> {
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
private fun DialogAjukanPengembalianMahasiswa(
    penyewaan: DataPenyewaan,
    detailPengembalian: DetailPengembalian,
    daftarStasiunBuka: List<DataStasiun>,
    isSedangAksi: Boolean,
    pesanError: String?,
    onPilihStasiun: (DataStasiun) -> Unit,
    onAjukan: () -> Unit,
    onTutup: () -> Unit
) {
    val stasiunTerpilihValid = daftarStasiunBuka.any {
        it.stasiunId == detailPengembalian.stasiunTujuanId && it.slotKosong > 0
    }

    AlertDialog(
        onDismissRequest = {
            if (!isSedangAksi) {
                onTutup()
            }
        },
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Ajukan Pengembalian",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${penyewaan.kodeSepeda ?: "Unit Sepeda"} • Dari ${penyewaan.namaStasiunAsal ?: "Stasiun Asal"}",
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
                if (!pesanError.isNullOrBlank()) {
                    BannerErrorGowesKuy(pesan = pesanError)
                }

                Text(
                    text = "Pilih stasiun tujuan pengembalian yang beroperasi dan masih memiliki slot kosong:",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.teks_utama)
                )

                if (daftarStasiunBuka.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colorResource(R.color.kuning_muda),
                        border = BorderStroke(1.dp, colorResource(R.color.kuning_emas))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = colorResource(R.color.kuning_tua),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Saat ini belum ada stasiun yang berstatus buka. Hubungi petugas kampus untuk informasi titik pengembalian.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.teks_utama)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = daftarStasiunBuka,
                            key = { it.stasiunId }
                        ) { stasiun ->
                            val punyaSlot = stasiun.slotKosong > 0
                            val terpilih = detailPengembalian.stasiunTujuanId == stasiun.stasiunId
                            val isStasiunAsal = stasiun.stasiunId == penyewaan.stasiunAsalId

                            Surface(
                                onClick = {
                                    if (!isSedangAksi && punyaSlot) {
                                        onPilihStasiun(stasiun)
                                    }
                                },
                                enabled = !isSedangAksi && punyaSlot,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    terpilih -> colorResource(R.color.hijau_muda)
                                    !punyaSlot -> colorResource(R.color.latar_permukaan_hangat)
                                    else -> colorResource(R.color.latar_krem)
                                },
                                border = BorderStroke(
                                    width = if (terpilih) 1.5.dp else 1.dp,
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
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = stasiun.namaStasiun,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (punyaSlot) {
                                                    colorResource(R.color.teks_utama)
                                                } else {
                                                    colorResource(R.color.teks_petunjuk)
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isStasiunAsal) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = colorResource(R.color.latar_permukaan_hangat),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        colorResource(R.color.garis_pembatas)
                                                    )
                                                ) {
                                                    Text(
                                                        text = "Asal",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colorResource(R.color.teks_sekunder),
                                                        modifier = Modifier.padding(
                                                            horizontal = 6.dp,
                                                            vertical = 1.dp
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = stasiun.keteranganLokasi,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorResource(R.color.teks_sekunder),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (punyaSlot) {
                                                "${stasiun.slotKosong} slot parkir kosong"
                                            } else {
                                                "Slot parkir penuh"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (punyaSlot) {
                                                colorResource(R.color.hijau_utama)
                                            } else {
                                                colorResource(R.color.merah_marun)
                                            }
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
                    text = "Batal",
                    color = colorResource(R.color.teks_sekunder)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAjukan,
                enabled = stasiunTerpilihValid && !isSedangAksi,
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
                    Text(text = "Mengirim...")
                } else {
                    Text(
                        text = "Ajukan",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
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
            modifier = Modifier.width(106.dp)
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