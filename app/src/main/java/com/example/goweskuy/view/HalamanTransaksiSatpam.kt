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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.DetailPengembalian
import com.example.goweskuy.modeldata.formatDurasi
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
    val uiState = viewModel.uiStateTransaksi
    val ringkasan = viewModel.ringkasanTransaksi
    val statusAksi = viewModel.statusAksi
    val transaksiKembali = viewModel.transaksiDipilihUntukKembali
    val isSedangAksi = statusAksi is StatusAksiTransaksiSatpam.Loading

    var sudahPernahTampil by rememberSaveable { mutableStateOf(false) }
    var idKonfirmasiAmbil by rememberSaveable { mutableStateOf<Int?>(null) }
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
        "dipesan" to "Dipesan",
        "dipinjam" to "Dipinjam",
        "selesai" to "Selesai",
        "dibatalkan" to "Dibatalkan"
    )

    val penyewaanKonfirmasiAmbil = (uiState as? UiStateTransaksiSatpam.Sukses)
        ?.daftarPenyewaan
        ?.firstOrNull { it.penyewaanId == idKonfirmasiAmbil }

    Scaffold(
        modifier = modifier,
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            HeaderGradasiGowesKuy(
                subjudul = "Verifikasi Operasional",
                judul = stringResource(DestinasiTransaksiSatpam.titleRes),
                onRefresh = {
                    viewModel.resetStatusAksi()
                    viewModel.muatDataTransaksi()
                },
                onProfilClick = onProfilClick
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
                onNavigasi = onNavigateTab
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
                        onCobaLagi = { viewModel.muatDataTransaksi() }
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
                                "Pesanan dan peminjaman sepeda dari mahasiswa akan tampil di sini untuk diverifikasi petugas."
                            },
                            ikon = if (adaFilter) {
                                Icons.Rounded.SearchOff
                            } else {
                                Icons.Rounded.ReceiptLong
                            },
                            teksTombol = if (adaFilter) "Reset Filter" else "Muat Ulang",
                            onTombolClick = {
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
                            val status = it.statusPenyewaan.trim().lowercase()
                            status == "dipesan" || status == "dipinjam"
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
                                            "$jumlahPerluTindakan transaksi aktif"
                                        } else {
                                            "Tidak ada transaksi aktif"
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
                                        viewModel.resetStatusAksi()
                                        idKonfirmasiAmbil = penyewaan.penyewaanId
                                    },
                                    onKonfirmasiKembaliClick = {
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
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ItemMetrikTransaksi(
                label = "Dipesan",
                nilai = "${ringkasan.jumlahDipesan}",
                warnaAksen = colorResource(R.color.kuning_tua),
                warnaLatar = colorResource(R.color.kuning_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikTransaksi(
                label = "Dipinjam",
                nilai = "${ringkasan.jumlahDipinjam}",
                warnaAksen = colorResource(R.color.status_dipinjam),
                warnaLatar = colorResource(R.color.hijau_muda),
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
private fun KartuTransaksiSatpam(
    penyewaan: DataPenyewaan,
    isSedangAksi: Boolean,
    isKartuIniDiproses: Boolean,
    onKonfirmasiAmbilClick: () -> Unit,
    onKonfirmasiKembaliClick: () -> Unit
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
                        label = "Stasiun Kembali",
                        nilai = penyewaan.namaStasiunTujuan
                    )
                }

                if (!penyewaan.waktuPesan.isNullOrBlank()) {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Pesan",
                        nilai = formatWaktuTransaksiSatpam(penyewaan.waktuPesan)
                    )
                }

                if (!penyewaan.waktuMulai.isNullOrBlank()) {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Mulai",
                        nilai = formatWaktuTransaksiSatpam(penyewaan.waktuMulai)
                    )
                }

                if (!penyewaan.waktuSelesai.isNullOrBlank()) {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.Schedule,
                        label = "Waktu Selesai",
                        nilai = formatWaktuTransaksiSatpam(penyewaan.waktuSelesai)
                    )
                }

                if (penyewaan.durasiMenit != null || statusNormal == "selesai") {
                    BarisDetailTransaksiSatpam(
                        ikon = Icons.Rounded.Timer,
                        label = "Durasi Sewa",
                        nilai = penyewaan.formatDurasi()
                    )
                }
            }

            when (statusNormal) {
                "dipesan" -> {
                    Button(
                        onClick = onKonfirmasiAmbilClick,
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
                            Text(text = "Memproses Pengambilan...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Konfirmasi Pengambilan",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                "dipinjam" -> {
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
private fun DialogKonfirmasiPengembalian(
    penyewaan: DataPenyewaan,
    detailPengembalian: DetailPengembalian,
    daftarStasiunBuka: List<DataStasiun>,
    isSedangAksi: Boolean,
    pesanError: String?,
    onPilihStasiun: (DataStasiun) -> Unit,
    onKonfirmasi: () -> Unit,
    onTutup: () -> Unit
) {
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
                    text = "Pilih stasiun tujuan (berstatus buka) tempat sepeda dikembalikan:",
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
                            .heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = daftarStasiunBuka,
                            key = { it.stasiunId }
                        ) { stasiun ->
                            val terpilih = detailPengembalian.stasiunTujuanId == stasiun.stasiunId
                            val isStasiunAsal = stasiun.stasiunId == penyewaan.stasiunAsalId

                            Surface(
                                onClick = {
                                    if (!isSedangAksi) {
                                        onPilihStasiun(stasiun)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (terpilih) {
                                    colorResource(R.color.hijau_muda)
                                } else {
                                    colorResource(R.color.latar_krem)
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
                                                color = colorResource(R.color.teks_utama),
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
                                            text = "${stasiun.lokasi} • ${stasiun.jumlahTersedia}/${stasiun.kapasitas} siap",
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
                enabled = detailPengembalian.stasiunTujuanId > 0 &&
                        daftarStasiunBuka.isNotEmpty() &&
                        !isSedangAksi,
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

private fun formatWaktuTransaksiSatpam(waktuMentah: String?): String {
    if (waktuMentah.isNullOrBlank()) return "-"
    return waktuMentah.trim()
        .replace("T", " ")
        .substringBefore(".")
        .removeSuffix("Z")
        .take(16)
}