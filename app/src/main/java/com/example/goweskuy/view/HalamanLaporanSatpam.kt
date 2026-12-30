package com.example.goweskuy.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SearchOff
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.modeldata.DataLaporan
import com.example.goweskuy.modeldata.StatusLaporan
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.formatWaktuWib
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
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val sembunyikanKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }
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
        StatusLaporan.BARU to "Baru",
        StatusLaporan.DITINDAKLANJUTI to "Ditindaklanjuti",
        StatusLaporan.SELESAI to "Selesai"
    )

    Scaffold(
        modifier = modifier.tutupKeyboardSaatSentuhLuar(focusManager, keyboardController),
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            HeaderGradasiGowesKuy(
                subjudul = "Tindak Lanjut Armada",
                judul = stringResource(DestinasiLaporanSatpam.titleRes),
                onRefresh = {
                    sembunyikanKeyboard()
                    viewModel.resetStatusAksi()
                    viewModel.muatDataLaporan()
                },
                onProfilClick = {
                    sembunyikanKeyboard()
                    onProfilClick()
                }
            ) {
                KolomPencarianGowesKuy(
                    nilai = viewModel.kataKunciPencarian,
                    onNilaiBerubah = { viewModel.ubahKataKunci(it) },
                    placeholder = "Cari deskripsi, pelapor, kode sepeda, atau stasiun..."
                )
            }
        },
        bottomBar = {
            BottomNavSatpam(
                ruteSaatIni = DestinasiLaporanSatpam.route,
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
            KartuRingkasanLaporanSatpam(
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
                is UiStateLaporanSatpam.Loading -> {
                    TampilanLoadingGowesKuy(pesan = "Memuat daftar laporan kendala armada...")
                }

                is UiStateLaporanSatpam.Error -> {
                    TampilanErrorGowesKuy(
                        pesan = uiState.pesan,
                        onCobaLagi = {
                            sembunyikanKeyboard()
                            viewModel.muatDataLaporan()
                        }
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
                                sembunyikanKeyboard()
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
                                        sembunyikanKeyboard()
                                        viewModel.pilihLaporanUntukDetail(laporan)
                                    },
                                    onUbahStatusCepat = { statusBaru ->
                                        sembunyikanKeyboard()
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
            onSimpanStatus = { statusBaru, statusSepedaBaru ->
                idLaporanDiproses = laporanDipilih.laporanId
                viewModel.ubahStatusLaporan(
                    laporanId = laporanDipilih.laporanId,
                    statusBaru = statusBaru,
                    statusSepeda = statusSepedaBaru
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
                label = "Baru",
                nilai = "${ringkasan.jumlahBaru}",
                warnaAksen = colorResource(R.color.merah_marun),
                warnaLatar = colorResource(R.color.merah_muda),
                modifier = Modifier.weight(1f)
            )
            ItemMetrikLaporan(
                label = "Ditindaklanjuti",
                nilai = "${ringkasan.jumlahDitindaklanjuti}",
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
    val statusTrim = laporan.statusLaporan.trim()
    val isSelesai = statusTrim.equals(StatusLaporan.SELESAI, ignoreCase = true)
    val isDitindaklanjuti = statusTrim.equals(StatusLaporan.DITINDAKLANJUTI, ignoreCase = true)
    val isBaru = statusTrim.equals(StatusLaporan.BARU, ignoreCase = true)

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
        if (!laporan.statusSepeda.isNullOrBlank()) {
            append(" • Unit: ${formatLabelStatus(laporan.statusSepeda)}")
        }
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
                        text = formatWaktuWib(laporan.dibuatPada),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorResource(R.color.teks_petunjuk)
                    )
                }
            }

            HorizontalDivider(color = colorResource(R.color.garis_pembatas))

            when {
                isBaru -> {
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
                            onClick = { onUbahStatusCepat(StatusLaporan.DITINDAKLANJUTI) },
                            enabled = !isSedangAksi,
                            modifier = Modifier.weight(1.35f),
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
                                    text = "Tindak Lanjuti",
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                isDitindaklanjuti -> {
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
                            onClick = { onUbahStatusCepat(StatusLaporan.SELESAI) },
                            enabled = !isSedangAksi,
                            modifier = Modifier.weight(1.35f),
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
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogDetailLaporanSatpam(
    laporan: DataLaporan,
    isSedangAksi: Boolean,
    pesanError: String?,
    onSimpanStatus: (statusLaporan: String, statusSepeda: String?) -> Unit,
    onTutup: () -> Unit
) {
    val statusSaatIni = when {
        laporan.statusLaporan.trim().equals(StatusLaporan.DITINDAKLANJUTI, ignoreCase = true) -> {
            StatusLaporan.DITINDAKLANJUTI
        }
        laporan.statusLaporan.trim().equals(StatusLaporan.SELESAI, ignoreCase = true) -> {
            StatusLaporan.SELESAI
        }
        else -> StatusLaporan.BARU
    }

    val statusSepedaSaatIni = laporan.statusSepeda?.trim().orEmpty()
    val isUnitTerkunciTransaksi = statusSepedaSaatIni.equals(
        StatusSepeda.DIPESAN,
        ignoreCase = true
    ) || statusSepedaSaatIni.equals(
        StatusSepeda.DIPINJAM,
        ignoreCase = true
    )

    var statusDipilih by rememberSaveable(laporan.laporanId, statusSaatIni) {
        mutableStateOf(statusSaatIni)
    }
    var statusSepedaDipilih by rememberSaveable(laporan.laporanId, statusSepedaSaatIni) {
        mutableStateOf<String?>(null)
    }

    val opsiStatusSepeda = listOf(
        null to "Tetap",
        StatusSepeda.PERBAIKAN to "Perbaikan",
        StatusSepeda.TERSEDIA to "Tersedia"
    )

    val adaPerubahan = !statusDipilih.equals(statusSaatIni, ignoreCase = true) ||
            (!isUnitTerkunciTransaksi && statusSepedaDipilih != null)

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
                if (statusSepedaSaatIni.isNotBlank()) {
                    BarisDetailLaporanSatpam(
                        ikon = Icons.Rounded.Build,
                        label = "Status Unit",
                        nilai = formatLabelStatus(statusSepedaSaatIni)
                    )
                }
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

                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Status Penanganan Laporan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama)
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LaporanSatpamViewModel.OPSI_STATUS_LAPORAN.forEach { opsi ->
                            val terpilih = statusDipilih.equals(opsi, ignoreCase = true)
                            FilterChip(
                                selected = terpilih,
                                onClick = {
                                    if (!isSedangAksi) {
                                        statusDipilih = opsi
                                    }
                                },
                                enabled = !isSedangAksi,
                                label = {
                                    Text(
                                        text = formatLabelStatus(opsi),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (terpilih) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Normal
                                        }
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

                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Status Unit Sepeda (Opsional)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama)
                    )

                    if (isUnitTerkunciTransaksi) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = colorResource(R.color.kuning_muda),
                            border = BorderStroke(1.dp, colorResource(R.color.kuning_emas))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = colorResource(R.color.kuning_tua),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Unit sedang berstatus ${formatLabelStatus(statusSepedaSaatIni)} sehingga status sepeda tidak dapat diubah manual sampai transaksi selesai.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorResource(R.color.teks_utama)
                                )
                            }
                        }
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            opsiStatusSepeda.forEach { (nilai, label) ->
                                val terpilih = if (nilai == null) {
                                    statusSepedaDipilih == null
                                } else {
                                    statusSepedaDipilih.equals(nilai, ignoreCase = true)
                                }
                                val isPerbaikan = nilai == StatusSepeda.PERBAIKAN

                                FilterChip(
                                    selected = terpilih,
                                    onClick = {
                                        if (!isSedangAksi) {
                                            statusSepedaDipilih = nilai
                                        }
                                    },
                                    enabled = !isSedangAksi,
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (terpilih) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            }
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
                                        selectedContainerColor = if (isPerbaikan) {
                                            colorResource(R.color.merah_muda)
                                        } else {
                                            colorResource(R.color.hijau_muda)
                                        },
                                        selectedLabelColor = if (isPerbaikan) {
                                            colorResource(R.color.merah_marun)
                                        } else {
                                            colorResource(R.color.hijau_tua)
                                        }
                                    )
                                )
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
                    text = "Tutup",
                    color = colorResource(R.color.teks_sekunder)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val statusSepedaKirim = if (isUnitTerkunciTransaksi) null else statusSepedaDipilih
                    onSimpanStatus(statusDipilih, statusSepedaKirim)
                },
                enabled = adaPerubahan && !isSedangAksi,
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
                        text = "Simpan",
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