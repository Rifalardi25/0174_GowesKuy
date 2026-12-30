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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Timer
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
import com.example.goweskuy.modeldata.DetailPengembalian
import com.example.goweskuy.modeldata.StatusPenyewaan
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.formatDurasi
import com.example.goweskuy.modeldata.formatWaktuWib
import com.example.goweskuy.uicontroller.route.DestinasiTransaksiSatpam
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.RingkasanTransaksi
import com.example.goweskuy.viewmodel.StatusAksiTransaksiSatpam
import com.example.goweskuy.viewmodel.TransaksiSatpamViewModel
import com.example.goweskuy.viewmodel.UiStateTransaksiSatpam

@Composable
fun HalamanTransaksiSatpam(
    onNavigateTab: (String) -> Unit,
    onProfilClick: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaksiSatpamViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val sembunyikanKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    val uiState = viewModel.uiStateTransaksi
    val ringkasan = viewModel.ringkasanTransaksi
    val statusAksi = viewModel.statusAksi
    val transaksiKembali = viewModel.transaksiDipilihUntukKembali
    val isSedangAksi = statusAksi is StatusAksiTransaksiSatpam.Loading

    var sudahPernahTampil by rememberSaveable { mutableStateOf(false) }
    var idKonfirmasiAmbil by rememberSaveable { mutableStateOf<Int?>(null) }
    var idTolakKonfirmasi by rememberSaveable { mutableStateOf<Int?>(null) }
    var idTransaksiDiproses by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        if (sudahPernahTampil) {
            viewModel.muatDataTransaksi()
        } else {
            sudahPernahTampil = true
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is UiStateTransaksiSatpam.Error && uiState.isSesiBerakhir) {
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
            is StatusAksiTransaksiSatpam.Sukses -> {
                idTransaksiDiproses = null
                Toast.makeText(context, statusAksi.pesan, Toast.LENGTH_SHORT).show()
                viewModel.resetStatusAksi()
            }
            is StatusAksiTransaksiSatpam.Error -> {
                idTransaksiDiproses = null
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
            is StatusAksiTransaksiSatpam.Idle -> {
                idTransaksiDiproses = null
            }
            is StatusAksiTransaksiSatpam.Loading -> Unit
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

    val dataSukses = uiState as? UiStateTransaksiSatpam.Sukses
    val penyewaanKonfirmasiAmbil = dataSukses
        ?.daftarPenyewaan
        ?.firstOrNull { it.penyewaanId == idKonfirmasiAmbil }
    val penyewaanTolakKonfirmasi = dataSukses
        ?.daftarPenyewaan
        ?.firstOrNull { it.penyewaanId == idTolakKonfirmasi }

    Scaffold(
        modifier = modifier.tutupKeyboardSaatSentuhLuar(focusManager, keyboardController),
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            HeaderGradasiGowesKuy(
                subjudul = "Verifikasi Operasional",
                judul = stringResource(DestinasiTransaksiSatpam.titleRes),
                onRefresh = {
                    sembunyikanKeyboard()
                    viewModel.resetStatusAksi()
                    viewModel.muatDataTransaksi()
                },
                onProfilClick = {
                    sembunyikanKeyboard()
                    onProfilClick()
                }
            ) {
                KolomPencarianGowesKuy(
                    nilai = viewModel.kataKunciPencarian,
                    onNilaiBerubah = { viewModel.ubahKataKunci(it) },
                    placeholder = "Cari NIM, nama, kode sepeda, atau stasiun..."
                )
            }
        },
        bottomBar = {
            BottomNavSatpam(
                ruteSaatIni = DestinasiTransaksiSatpam.route,
                onNavigasi = { ruteTujuan ->
                    sembunyikanKeyboard()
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
            KartuRingkasanTransaksiSatpam(
                ringkasan = ringkasan,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            BarisFilterChipGowesKuy(
                daftarOpsi = daftarFilterStatus,
                nilaiTerpilih = viewModel.filterStatus,
                onPilih = {
                    sembunyikanKeyboard()
                    viewModel.resetStatusAksi()
                    viewModel.ubahFilterStatus(it)
                },
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )

            when (uiState) {
                is UiStateTransaksiSatpam.Loading -> {
                    TampilanLoadingGowesKuy(pesan = "Memuat daftar transaksi penyewaan...")
                }

                is UiStateTransaksiSatpam.Error -> {
                    TampilanErrorGowesKuy(
                        pesan = uiState.pesan,
                        onCobaLagi = {
                            sembunyikanKeyboard()
                            viewModel.muatDataTransaksi()
                        }
                    )
                }

                is UiStateTransaksiSatpam.Sukses -> {
                    val adaFilter = viewModel.kataKunciPencarian.isNotBlank() ||
                            viewModel.filterStatus != null

                    if (uiState.daftarPenyewaan.isEmpty()) {
                        TampilanKosongGowesKuy(
                            judul = if (adaFilter) {
                                "Transaksi Tidak Ditemukan"
                            } else {
                                "Belum Ada Transaksi Penyewaan"
                            },
                            deskripsi = if (adaFilter) {
                                "Tidak ada transaksi yang cocok dengan kata kunci pencarian atau filter status saat ini."
                            } else {
                                "Pengajuan dan peminjaman sepeda dari mahasiswa akan tampil di sini untuk diverifikasi petugas."
                            },
                            ikon = if (adaFilter) {
                                Icons.Rounded.SearchOff
                            } else {
                                Icons.Rounded.ReceiptLong
                            },
                            teksTombol = if (adaFilter) "Reset Filter" else "Muat Ulang",
                            onTombolClick = {
                                sembunyikanKeyboard()
                                if (adaFilter) {
                                    viewModel.ubahKataKunci("")
                                    viewModel.ubahFilterStatus(null)
                                } else {
                                    viewModel.muatDataTransaksi()
                                }
                            }
                        )
                    } else {
                        val jumlahPerluTindakan = uiState.daftarPenyewaan.count {
                            val status = it.statusPenyewaan.trim()
                            status.equals(StatusPenyewaan.MENUNGGU_KONFIRMASI, ignoreCase = true) ||
                                    status.equals(StatusPenyewaan.AKTIF, ignoreCase = true) ||
                                    status.equals(StatusPenyewaan.MENUNGGU_PENGEMBALIAN, ignoreCase = true)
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
                                statusAksi is StatusAksiTransaksiSatpam.Error &&
                                !statusAksi.isSesiBerakhir &&
                                transaksiKembali == null
                            ) {
                                item(key = "error_aksi_transaksi") {
                                    BannerErrorGowesKuy(pesan = statusAksi.pesan)
                                }
                            }

                            item(key = "header_jumlah_transaksi") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daftar Transaksi (${uiState.daftarPenyewaan.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.teks_utama)
                                    )
                                    Text(
                                        text = if (jumlahPerluTindakan > 0) {
                                            "$jumlahPerluTindakan transaksi berjalan"
                                        } else {
                                            "Tidak ada transaksi berjalan"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (jumlahPerluTindakan > 0) {
                                            colorResource(R.color.kuning_tua)
                                        } else {
                                            colorResource(R.color.hijau_utama)
                                        }
                                    )
                                }
                            }

                            items(
                                items = uiState.daftarPenyewaan,
                                key = { it.penyewaanId }
                            ) { penyewaan ->
                                KartuTransaksiSatpam(
                                    penyewaan = penyewaan,
                                    isSedangAksi = isSedangAksi,
                                    isKartuIniDiproses = isSedangAksi &&
                                            idTransaksiDiproses == penyewaan.penyewaanId,
                                    onKonfirmasiAmbilClick = {
                                        sembunyikanKeyboard()
                                        viewModel.resetStatusAksi()
                                        idKonfirmasiAmbil = penyewaan.penyewaanId
                                    },
                                    onTolakPesananClick = {
                                        sembunyikanKeyboard()
                                        viewModel.resetStatusAksi()
                                        idTolakKonfirmasi = penyewaan.penyewaanId
                                    },
                                    onKonfirmasiKembaliClick = {
                                        sembunyikanKeyboard()
                                        viewModel.resetStatusAksi()
                                        viewModel.bukaDialogPengembalian(penyewaan)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (penyewaanKonfirmasiAmbil != null) {
        val namaPeminjam = penyewaanKonfirmasiAmbil.namaLengkap?.ifBlank { "Mahasiswa" }
            ?: "Mahasiswa"
        val nimPeminjam = penyewaanKonfirmasiAmbil.nim?.ifBlank { "-" } ?: "-"

        DialogKonfirmasiGowesKuy(
            judul = "Konfirmasi Pengambilan Sepeda",
            pesan = "Pastikan identitas peminjam $namaPeminjam ($nimPeminjam) dan fisik unit ${penyewaanKonfirmasiAmbil.kodeSepeda ?: "-"} di ${penyewaanKonfirmasiAmbil.namaStasiunAsal ?: "stasiun asal"} sudah sesuai sebelum menyerahkan sepeda.",
            teksKonfirmasi = "Ya, Serahkan",
            teksBatal = stringResource(R.string.no),
            isDestruktif = false,
            onKonfirmasi = {
                val targetId = penyewaanKonfirmasiAmbil.penyewaanId
                idKonfirmasiAmbil = null
                idTransaksiDiproses = targetId
                viewModel.konfirmasiPengambilan(targetId)
            },
            onBatal = { idKonfirmasiAmbil = null }
        )
    }

    if (penyewaanTolakKonfirmasi != null) {
        val namaPeminjam = penyewaanTolakKonfirmasi.namaLengkap?.ifBlank { "Mahasiswa" }
            ?: "Mahasiswa"
        val nimPeminjam = penyewaanTolakKonfirmasi.nim?.ifBlank { "-" } ?: "-"

        DialogKonfirmasiGowesKuy(
            judul = "Tolak Pengajuan Peminjaman?",
            pesan = "Pengajuan unit ${penyewaanTolakKonfirmasi.kodeSepeda ?: "-"} atas nama $namaPeminjam ($nimPeminjam) akan dibatalkan dan unit sepeda langsung dikembalikan ke status Tersedia.",
            teksKonfirmasi = "Ya, Tolak",
            teksBatal = stringResource(R.string.no),
            isDestruktif = true,
            onKonfirmasi = {
                val targetId = penyewaanTolakKonfirmasi.penyewaanId
                idTolakKonfirmasi = null
                idTransaksiDiproses = targetId
                viewModel.tolakPesanan(targetId)
            },
            onBatal = { idTolakKonfirmasi = null }
        )
    }

    if (transaksiKembali != null) {
        DialogKonfirmasiPengembalian(
            penyewaan = transaksiKembali,
            detailPengembalian = viewModel.detailPengembalian,
            daftarStasiunBuka = viewModel.daftarStasiunBuka,
            isSedangAksi = isSedangAksi,
            pesanError = (statusAksi as? StatusAksiTransaksiSatpam.Error)
                ?.takeIf { !it.isSesiBerakhir }
                ?.pesan,
            onPilihStasiun = { stasiun ->
                viewModel.pilihStasiunTujuan(
                    stasiunId = stasiun.stasiunId,
                    namaStasiun = stasiun.namaStasiun
                )
            },
            onUbahKondisiSepeda = { kondisi ->
                viewModel.ubahKondisiSepeda(kondisi)
            },
            onKonfirmasi = {
                idTransaksiDiproses = transaksiKembali.penyewaanId
                viewModel.selesaikanPenyewaan()
            },
            onTutup = {
                viewModel.resetStatusAksi()
                viewModel.tutupDialogPengembalian()
            }
        )
    }
}

@Composable
private fun KartuRingkasanTransaksiSatpam(
    ringkasan: RingkasanTransaksi,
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
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ItemMetrikTransaksi(
                label = "Ambil",
                nilai = "${ringkasan.jumlahMenungguKonfirmasi}",
                warnaAksen = colorResource(R.color.kuning_tua),
                warnaLatar = colorResource(R.color.kuning_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikTransaksi(
                label = "Aktif",
                nilai = "${ringkasan.jumlahAktif}",
                warnaAksen = colorResource(R.color.status_dipinjam),
                warnaLatar = colorResource(R.color.hijau_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikTransaksi(
                label = "Kembali",
                nilai = "${ringkasan.jumlahMenungguPengembalian}",
                warnaAksen = colorResource(R.color.kuning_tua),
                warnaLatar = colorResource(R.color.kuning_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikTransaksi(
                label = "Selesai",
                nilai = "${ringkasan.jumlahSelesai}",
                warnaAksen = colorResource(R.color.hijau_utama),
                warnaLatar = colorResource(R.color.latar_permukaan_hangat),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ItemMetrikTransaksi(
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
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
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
private fun KartuTransaksiSatpam(
    penyewaan: DataPenyewaan,
    isSedangAksi: Boolean,
    isKartuIniDiproses: Boolean,
    onKonfirmasiAmbilClick: () -> Unit,
    onTolakPesananClick: () -> Unit,
    onKonfirmasiKembaliClick: () -> Unit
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

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colorResource(R.color.latar_permukaan_hangat)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = colorResource(R.color.hijau_utama),
                        modifier = Modifier.size(18.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = penyewaan.namaLengkap?.ifBlank { "Mahasiswa" } ?: "Mahasiswa",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.teks_utama),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "NIM: ${penyewaan.nim?.ifBlank { "-" } ?: "-"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colorResource(R.color.teks_sekunder),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = colorResource(R.color.garis_pembatas))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BarisDetailTransaksiSatpam(
                    ikon = Icons.Rounded.LocationOn,
                    label = "Stasiun Asal",
                    nilai = penyewaan.namaStasiunAsal?.ifBlank { "-" } ?: "-"
                )

                if (!penyewaan.namaStasiunTujuan.isNullOrBlank()) {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.LocationOn,
                        label = "Stasiun Tujuan",
                        nilai = penyewaan.namaStasiunTujuan
                    )
                }

                if (!penyewaan.waktuPengajuan.isNullOrBlank()) {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Pengajuan",
                        nilai = formatWaktuWib(penyewaan.waktuPengajuan)
                    )
                }

                if (!penyewaan.waktuMulai.isNullOrBlank()) {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Mulai",
                        nilai = formatWaktuWib(penyewaan.waktuMulai)
                    )
                }

                if (!penyewaan.waktuSelesai.isNullOrBlank()) {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Selesai",
                        nilai = formatWaktuWib(penyewaan.waktuSelesai)
                    )
                }

                if (penyewaan.durasiMenit != null || isSelesai) {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.Timer,
                        label = "Durasi Sewa",
                        nilai = penyewaan.formatDurasi()
                    )
                }
            }

            when {
                isMenungguKonfirmasi -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onTolakPesananClick,
                            enabled = !isSedangAksi,
                            modifier = Modifier.weight(0.9f),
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
                            Icon(
                                imageVector = Icons.Rounded.Cancel,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tolak",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = onKonfirmasiAmbilClick,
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
                                Text(text = "Memproses...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Serahkan",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                isMenungguPengembalian -> {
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
                                text = "Mahasiswa mengajukan pengembalian ke ${penyewaan.namaStasiunTujuan ?: "stasiun tujuan"}. Periksa fisik unit dan kunci sebelum menyelesaikan transaksi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.teks_utama)
                            )
                        }
                    }

                    Button(
                        onClick = onKonfirmasiKembaliClick,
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
                        if (isKartuIniDiproses) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colorResource(R.color.white)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Menyelesaikan...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Verifikasi & Selesaikan",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                isAktif -> {
                    Button(
                        onClick = onKonfirmasiKembaliClick,
                        enabled = !isSedangAksi,
                        modifier = Modifier.fillMaxWidth(),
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
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Menyelesaikan...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Selesaikan Pengembalian",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisDetailTransaksiSatpam(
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
private fun DialogKonfirmasiPengembalian(
    penyewaan: DataPenyewaan,
    detailPengembalian: DetailPengembalian,
    daftarStasiunBuka: List<DataStasiun>,
    isSedangAksi: Boolean,
    pesanError: String?,
    onPilihStasiun: (DataStasiun) -> Unit,
    onUbahKondisiSepeda: (String) -> Unit,
    onKonfirmasi: () -> Unit,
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
                    text = "Selesaikan Pengembalian",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${penyewaan.kodeSepeda ?: "Unit"} • ${penyewaan.namaLengkap?.ifBlank { "Mahasiswa" } ?: "Mahasiswa"} (${penyewaan.nim?.ifBlank { "-" } ?: "-"})",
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
                    text = "Stasiun tujuan pengembalian (berstatus buka):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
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
                                text = "Saat ini belum ada stasiun berstatus buka. Buka minimal satu stasiun pada menu Armada terlebih dahulu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.teks_utama)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 190.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = daftarStasiunBuka,
                            key = { it.stasiunId }
                        ) { stasiun ->
                            val punyaSlot = stasiun.slotKosong > 0
                            val terpilih = detailPengembalian.stasiunTujuanId == stasiun.stasiunId
                            val isDiajukan = penyewaan.stasiunTujuanId == stasiun.stasiunId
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
                                            if (isDiajukan) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = colorResource(R.color.kuning_muda),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        colorResource(R.color.kuning_emas)
                                                    )
                                                ) {
                                                    Text(
                                                        text = "Diajukan",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colorResource(R.color.kuning_tua),
                                                        modifier = Modifier.padding(
                                                            horizontal = 6.dp,
                                                            vertical = 1.dp
                                                        )
                                                    )
                                                }
                                            } else if (isStasiunAsal) {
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

                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Kondisi Fisik Sepeda Saat Kembali:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TransaksiSatpamViewModel.OPSI_KONDISI_SEPEDA.forEach { opsi ->
                            val isPerbaikan = opsi.equals(StatusSepeda.PERBAIKAN, ignoreCase = true)
                            val terpilih = detailPengembalian.kondisiSepeda.trim().equals(
                                opsi,
                                ignoreCase = true
                            )
                            FilterChip(
                                selected = terpilih,
                                onClick = {
                                    if (!isSedangAksi) {
                                        onUbahKondisiSepeda(opsi)
                                    }
                                },
                                enabled = !isSedangAksi,
                                modifier = Modifier.weight(1f),
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isPerbaikan) {
                                            Icons.Rounded.Build
                                        } else {
                                            Icons.Rounded.CheckCircle
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isPerbaikan) "Perbaikan" else "Layak",
                                        style = MaterialTheme.typography.labelMedium,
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
                                    color = when {
                                        terpilih && isPerbaikan -> colorResource(R.color.merah_marun)
                                        terpilih -> colorResource(R.color.hijau_utama)
                                        else -> colorResource(R.color.garis_pembatas)
                                    }
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = colorResource(R.color.latar_krem),
                                    labelColor = colorResource(R.color.teks_sekunder),
                                    iconColor = colorResource(R.color.teks_sekunder),
                                    selectedContainerColor = if (isPerbaikan) {
                                        colorResource(R.color.merah_muda)
                                    } else {
                                        colorResource(R.color.hijau_muda)
                                    },
                                    selectedLabelColor = if (isPerbaikan) {
                                        colorResource(R.color.merah_marun)
                                    } else {
                                        colorResource(R.color.hijau_tua)
                                    },
                                    selectedLeadingIconColor = if (isPerbaikan) {
                                        colorResource(R.color.merah_marun)
                                    } else {
                                        colorResource(R.color.hijau_utama)
                                    }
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
                    text = "Batal",
                    color = colorResource(R.color.teks_sekunder)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onKonfirmasi,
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
                    Text(text = "Memproses...")
                } else {
                    Text(
                        text = "Selesaikan",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}