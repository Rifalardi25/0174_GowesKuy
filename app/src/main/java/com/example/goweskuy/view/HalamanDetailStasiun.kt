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
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.goweskuy.modeldata.DataSepeda
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.StatusStasiun
import com.example.goweskuy.uicontroller.route.DestinasiDetailStasiun
import com.example.goweskuy.viewmodel.DetailStasiunViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.StatusPesanSepeda
import com.example.goweskuy.viewmodel.UiStateDetailStasiun

@Composable
fun HalamanDetailStasiun(
    onNavigateBack: () -> Unit,
    onPesanSukses: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailStasiunViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val uiState = viewModel.uiStateDetail
    val statusPesan = viewModel.statusPesan
    val isSedangMemesan = statusPesan is StatusPesanSepeda.Loading

    var idSepedaKonfirmasi by rememberSaveable { mutableStateOf<Int?>(null) }
    var idSepedaDiproses by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(uiState) {
        if (uiState is UiStateDetailStasiun.Error && uiState.isSesiBerakhir) {
            Toast.makeText(
                context,
                "Sesi Anda telah berakhir. Silakan masuk kembali.",
                Toast.LENGTH_SHORT
            ).show()
            onSesiBerakhir()
        }
    }

    LaunchedEffect(statusPesan) {
        when (statusPesan) {
            is StatusPesanSepeda.Sukses -> {
                idSepedaDiproses = null
                Toast.makeText(context, statusPesan.pesan, Toast.LENGTH_SHORT).show()
                viewModel.resetStatusPesan()
                onPesanSukses()
            }
            is StatusPesanSepeda.Error -> {
                idSepedaDiproses = null
                if (statusPesan.isSesiBerakhir) {
                    Toast.makeText(
                        context,
                        "Sesi Anda telah berakhir. Silakan masuk kembali.",
                        Toast.LENGTH_SHORT
                    ).show()
                    viewModel.resetStatusPesan()
                    onSesiBerakhir()
                }
            }
            else -> Unit
        }
    }

    val daftarFilterSepeda = listOf(
        null to "Semua",
        StatusSepeda.TERSEDIA to "Tersedia",
        StatusSepeda.DIPESAN to "Dipesan",
        StatusSepeda.DIPINJAM to "Dipinjam",
        StatusSepeda.PERBAIKAN to "Perbaikan"
    )

    val sepedaKonfirmasi = (uiState as? UiStateDetailStasiun.Sukses)
        ?.daftarSepeda
        ?.firstOrNull { it.sepedaId == idSepedaKonfirmasi }

    Scaffold(
        modifier = modifier.tutupKeyboardSaatSentuhLuar(focusManager, keyboardController),
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            TopBarGowesKuy(
                judul = stringResource(DestinasiDetailStasiun.titleRes),
                canNavigateBack = true,
                onNavigateBack = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    onNavigateBack()
                },
                actions = {
                    IconButton(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            viewModel.resetStatusPesan()
                            viewModel.muatDetailStasiun()
                        },
                        enabled = !isSedangMemesan
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.retry),
                            tint = colorResource(R.color.hijau_utama)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (uiState) {
            is UiStateDetailStasiun.Loading -> {
                TampilanLoadingGowesKuy(
                    pesan = "Memuat detail stasiun dan daftar sepeda...",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is UiStateDetailStasiun.Error -> {
                TampilanErrorGowesKuy(
                    pesan = uiState.pesan,
                    onCobaLagi = { viewModel.muatDetailStasiun() },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is UiStateDetailStasiun.Sukses -> {
                val isStasiunBuka = uiState.stasiun.statusStasiun.trim().equals(
                    StatusStasiun.BUKA,
                    ignoreCase = true
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "ringkasan_stasiun") {
                        KartuRingkasanStasiunDetail(stasiun = uiState.stasiun)
                    }

                    if (!isStasiunBuka) {
                        item(key = "info_stasiun_tutup") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = colorResource(R.color.kuning_muda),
                                border = BorderStroke(1.dp, colorResource(R.color.kuning_emas))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = colorResource(R.color.kuning_tua),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Stasiun ini sedang ditutup sementara sehingga pemesanan sepeda dinonaktifkan hingga stasiun kembali dibuka oleh petugas.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorResource(R.color.teks_utama)
                                    )
                                }
                            }
                        }
                    }

                    if (statusPesan is StatusPesanSepeda.Error && !statusPesan.isSesiBerakhir) {
                        item(key = "error_pesan_sepeda") {
                            BannerErrorGowesKuy(pesan = statusPesan.pesan)
                        }
                    }

                    item(key = "filter_sepeda") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Unit Sepeda (${uiState.daftarSepeda.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(R.color.teks_utama)
                                )
                                Text(
                                    text = "${uiState.stasiun.jumlahTersedia} siap dipesan",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorResource(R.color.hijau_utama)
                                )
                            }

                            KolomPencarianGowesKuy(
                                nilai = viewModel.kataKunciPencarian,
                                onNilaiBerubah = { viewModel.ubahKataKunci(it) },
                                placeholder = "Cari kode atau merk sepeda..."
                            )

                            BarisFilterChipGowesKuy(
                                daftarOpsi = daftarFilterSepeda,
                                nilaiTerpilih = viewModel.filterStatusSepeda,
                                onPilih = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    viewModel.ubahFilterStatusSepeda(it)
                                },
                                contentPadding = PaddingValues(0.dp)
                            )
                        }
                    }

                    if (uiState.daftarSepeda.isEmpty()) {
                        item(key = "daftar_sepeda_kosong") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = colorResource(R.color.latar_kartu),
                                border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
                            ) {
                                val adaFilter = viewModel.filterStatusSepeda != null ||
                                        viewModel.kataKunciPencarian.isNotBlank()
                                TampilanKosongGowesKuy(
                                    judul = if (adaFilter) {
                                        "Tidak Ada Unit Sesuai Pencarian"
                                    } else {
                                        "Belum Ada Sepeda di Stasiun Ini"
                                    },
                                    deskripsi = if (adaFilter) {
                                        "Tidak ditemukan unit sepeda yang sesuai dengan kata kunci atau filter status saat ini."
                                    } else {
                                        "Saat ini belum ada armada sepeda yang ditempatkan di stasiun ini."
                                    },
                                    ikon = if (adaFilter) {
                                        Icons.Rounded.SearchOff
                                    } else {
                                        Icons.Rounded.PedalBike
                                    },
                                    teksTombol = if (adaFilter) "Reset Filter" else null,
                                    onTombolClick = if (adaFilter) {
                                        {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            viewModel.ubahKataKunci("")
                                            viewModel.ubahFilterStatusSepeda(null)
                                        }
                                    } else {
                                        null
                                    },
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                        }
                    } else {
                        items(
                            items = uiState.daftarSepeda,
                            key = { it.sepedaId }
                        ) { sepeda ->
                            KartuSepedaMahasiswa(
                                sepeda = sepeda,
                                isStasiunBuka = isStasiunBuka,
                                isSedangMemesan = isSedangMemesan,
                                isUnitIniDiproses = isSedangMemesan &&
                                        idSepedaDiproses == sepeda.sepedaId,
                                onPesanClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    viewModel.resetStatusPesan()
                                    idSepedaKonfirmasi = sepeda.sepedaId
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (sepedaKonfirmasi != null && uiState is UiStateDetailStasiun.Sukses) {
        DialogKonfirmasiGowesKuy(
            judul = "Konfirmasi Pesan Sepeda",
            pesan = "Anda akan memesan sepeda ${sepedaKonfirmasi.kodeSepeda} (${sepedaKonfirmasi.merk}) di ${uiState.stasiun.namaStasiun}. Setelah dipesan, segera temui petugas di stasiun untuk verifikasi pengambilan unit.",
            teksKonfirmasi = "Pesan Sekarang",
            teksBatal = stringResource(R.string.no),
            isDestruktif = false,
            onKonfirmasi = {
                idSepedaDiproses = sepedaKonfirmasi.sepedaId
                idSepedaKonfirmasi = null
                viewModel.pesanSepeda(sepedaKonfirmasi.sepedaId)
            },
            onBatal = { idSepedaKonfirmasi = null }
        )
    }
}

@Composable
private fun KartuRingkasanStasiunDetail(stasiun: DataStasiun) {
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
        shape = RoundedCornerShape(20.dp),
        color = colorResource(R.color.latar_kartu),
        border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isBuka) {
                        colorResource(R.color.hijau_muda)
                    } else {
                        colorResource(R.color.latar_permukaan_hangat)
                    },
                    modifier = Modifier.size(50.dp)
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
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stasiun.namaStasiun,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colorResource(R.color.teks_sekunder),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stasiun.keteranganLokasi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.teks_sekunder)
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
                        .height(8.dp)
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
                        text = "Ketersediaan Armada",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorResource(R.color.teks_sekunder)
                    )
                    Text(
                        text = "${stasiun.jumlahTersedia} / ${stasiun.kapasitas} unit",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sisa Slot Parkir",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorResource(R.color.teks_sekunder)
                    )
                    Text(
                        text = "${stasiun.slotKosong} slot kosong",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (stasiun.slotKosong > 0) {
                            colorResource(R.color.hijau_utama)
                        } else {
                            colorResource(R.color.merah_marun)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuSepedaMahasiswa(
    sepeda: DataSepeda,
    isStasiunBuka: Boolean,
    isSedangMemesan: Boolean,
    isUnitIniDiproses: Boolean,
    onPesanClick: () -> Unit
) {
    val statusTrim = sepeda.statusSepeda.trim()
    val isTersedia = statusTrim.equals(StatusSepeda.TERSEDIA, ignoreCase = true)
    val bisaDipesan = isStasiunBuka && isTersedia

    val warnaLatarIkon = when {
        statusTrim.equals(StatusSepeda.TERSEDIA, ignoreCase = true) -> colorResource(R.color.hijau_muda)
        statusTrim.equals(StatusSepeda.DIPESAN, ignoreCase = true) -> colorResource(R.color.kuning_muda)
        statusTrim.equals(StatusSepeda.DIPINJAM, ignoreCase = true) -> colorResource(R.color.hijau_muda)
        statusTrim.equals(StatusSepeda.PERBAIKAN, ignoreCase = true) -> colorResource(R.color.merah_muda)
        else -> colorResource(R.color.latar_permukaan_hangat)
    }

    val warnaIkon = when {
        statusTrim.equals(StatusSepeda.TERSEDIA, ignoreCase = true) -> colorResource(R.color.status_tersedia)
        statusTrim.equals(StatusSepeda.DIPESAN, ignoreCase = true) -> colorResource(R.color.status_dipesan)
        statusTrim.equals(StatusSepeda.DIPINJAM, ignoreCase = true) -> colorResource(R.color.status_dipinjam)
        statusTrim.equals(StatusSepeda.PERBAIKAN, ignoreCase = true) -> colorResource(R.color.status_perbaikan)
        else -> colorResource(R.color.status_tutup)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colorResource(R.color.latar_kartu),
        border = BorderStroke(
            width = 1.dp,
            color = if (bisaDipesan) {
                colorResource(R.color.garis_pembatas)
            } else {
                colorResource(R.color.garis_pembatas).copy(alpha = 0.7f)
            }
        )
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
                color = warnaLatarIkon,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PedalBike,
                        contentDescription = null,
                        tint = warnaIkon,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                Spacer(modifier = Modifier.height(2.dp))
                BadgeStatusGowesKuy(status = sepeda.statusSepeda)
            }

            if (bisaDipesan) {
                Button(
                    onClick = onPesanClick,
                    enabled = !isSedangMemesan,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.hijau_utama),
                        contentColor = colorResource(R.color.white),
                        disabledContainerColor = colorResource(R.color.garis_pembatas),
                        disabledContentColor = colorResource(R.color.teks_petunjuk)
                    )
                ) {
                    if (isUnitIniDiproses) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colorResource(R.color.white)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Proses",
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        Text(
                            text = "Pesan",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colorResource(R.color.latar_permukaan_hangat),
                    border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
                ) {
                    Text(
                        text = if (!isStasiunBuka) "Tutup" else "Tidak Siap",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorResource(R.color.teks_petunjuk),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}