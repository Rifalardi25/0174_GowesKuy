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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.modeldata.DataSepeda
import com.example.goweskuy.uicontroller.route.DestinasiBuatLaporan
import com.example.goweskuy.viewmodel.BuatLaporanViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.StatusKirimLaporan
import com.example.goweskuy.viewmodel.UiStateReferensiLaporan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HalamanBuatLaporan(
    onNavigateBack: () -> Unit,
    onLaporanTerkirim: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BuatLaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val uiStateReferensi = viewModel.uiStateReferensi
    val uiStateLaporan = viewModel.uiStateLaporan
    val detail = uiStateLaporan.detailLaporan
    val statusKirim = viewModel.statusKirim
    val isMengirim = statusKirim is StatusKirimLaporan.Loading

    var tampilDialogSepeda by rememberSaveable { mutableStateOf(false) }
    var tampilDialogPenyewaan by rememberSaveable { mutableStateOf(false) }
    var modeKendalaLainnya by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiStateReferensi) {
        if (uiStateReferensi is UiStateReferensiLaporan.Error && uiStateReferensi.isSesiBerakhir) {
            Toast.makeText(
                context,
                "Sesi Anda telah berakhir. Silakan masuk kembali.",
                Toast.LENGTH_SHORT
            ).show()
            onSesiBerakhir()
        }
    }

    LaunchedEffect(statusKirim) {
        when (statusKirim) {
            is StatusKirimLaporan.Sukses -> {
                modeKendalaLainnya = false
                Toast.makeText(context, statusKirim.pesan, Toast.LENGTH_SHORT).show()
                viewModel.resetStatusKirim()
                onLaporanTerkirim()
            }
            is StatusKirimLaporan.Error -> {
                if (statusKirim.isSesiBerakhir) {
                    Toast.makeText(
                        context,
                        "Sesi Anda telah berakhir. Silakan masuk kembali.",
                        Toast.LENGTH_SHORT
                    ).show()
                    viewModel.resetStatusKirim()
                    onSesiBerakhir()
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            TopBarGowesKuy(
                judul = stringResource(DestinasiBuatLaporan.titleRes),
                canNavigateBack = true,
                onNavigateBack = {
                    viewModel.resetStatusKirim()
                    onNavigateBack()
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.resetStatusKirim()
                            viewModel.muatDataReferensi()
                        },
                        enabled = !isMengirim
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
        when (uiStateReferensi) {
            is UiStateReferensiLaporan.Loading -> {
                TampilanLoadingGowesKuy(
                    pesan = "Memuat daftar unit sepeda dan riwayat sewa...",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is UiStateReferensiLaporan.Error -> {
                TampilanErrorGowesKuy(
                    pesan = uiStateReferensi.pesan,
                    onCobaLagi = { viewModel.muatDataReferensi() },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is UiStateReferensiLaporan.Sukses -> {
                if (uiStateReferensi.daftarSepeda.isEmpty()) {
                    TampilanKosongGowesKuy(
                        judul = "Data Armada Belum Tersedia",
                        deskripsi = "Saat ini belum ada unit sepeda yang terdaftar sehingga laporan kendala belum dapat dibuat.",
                        ikon = Icons.Rounded.DirectionsBike,
                        teksTombol = stringResource(R.string.retry),
                        onTombolClick = { viewModel.muatDataReferensi() },
                        modifier = Modifier.padding(innerPadding)
                    )
                } else {
                    val sepedaTerpilih = uiStateReferensi.daftarSepeda.firstOrNull {
                        it.sepedaId == detail.sepedaId
                    }
                    val daftarPenyewaanTerkait = if (detail.sepedaId > 0) {
                        uiStateReferensi.daftarPenyewaan.filter {
                            it.sepedaId == detail.sepedaId
                        }
                    } else {
                        emptyList()
                    }
                    val penyewaanTerpilih = daftarPenyewaanTerkait.firstOrNull {
                        it.penyewaanId == detail.penyewaanId
                    }
                    val panjangDeskripsi = detail.deskripsi.trim().length
                    val deskripsiKurang = detail.deskripsi.isNotEmpty() && panjangDeskripsi < 10

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .verticalScroll(rememberScrollState())
                            .imePadding()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = colorResource(R.color.latar_permukaan_hangat),
                            border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = colorResource(R.color.hijau_utama),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Pilih unit sepeda yang bermasalah dan tuliskan kronologi atau titik kerusakan secara jelas agar petugas segera menindaklanjuti.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorResource(R.color.teks_sekunder)
                                )
                            }
                        }

                        if (statusKirim is StatusKirimLaporan.Error && !statusKirim.isSesiBerakhir) {
                            BannerErrorGowesKuy(pesan = statusKirim.pesan)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = colorResource(R.color.latar_kartu),
                            border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Unit Sepeda *",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.teks_utama)
                                    )

                                    KartuPemilihSepeda(
                                        sepedaTerpilih = sepedaTerpilih,
                                        enabled = !isMengirim,
                                        onClick = { tampilDialogSepeda = true }
                                    )
                                }

                                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Tautkan Transaksi (Opsional)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colorResource(R.color.teks_utama)
                                        )
                                        if (penyewaanTerpilih != null) {
                                            TextButton(
                                                onClick = { viewModel.pilihPenyewaan(null) },
                                                enabled = !isMengirim,
                                                contentPadding = PaddingValues(
                                                    horizontal = 8.dp,
                                                    vertical = 0.dp
                                                )
                                            ) {
                                                Text(
                                                    text = "Lepas",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = colorResource(R.color.merah_marun)
                                                )
                                            }
                                        }
                                    }

                                    when {
                                        sepedaTerpilih == null -> {
                                            Text(
                                                text = "Pilih unit sepeda terlebih dahulu untuk menautkan riwayat penyewaan terkait.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorResource(R.color.teks_sekunder)
                                            )
                                        }

                                        daftarPenyewaanTerkait.isEmpty() -> {
                                            Text(
                                                text = "Tidak ada riwayat penyewaan Anda pada unit ini. Laporan tetap dapat dikirim tanpa tautan transaksi.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorResource(R.color.teks_sekunder)
                                            )
                                        }

                                        else -> {
                                            KartuPemilihPenyewaan(
                                                penyewaanTerpilih = penyewaanTerpilih,
                                                jumlahOpsi = daftarPenyewaanTerkait.size,
                                                enabled = !isMengirim,
                                                onClick = { tampilDialogPenyewaan = true }
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Jenis Kendala *",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.teks_utama)
                                    )

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        BuatLaporanViewModel.OPSI_JENIS_KENDALA.forEach { opsi ->
                                            val isOpsiLainnya = opsi.equals("Lainnya", ignoreCase = true)
                                            val terpilih = if (isOpsiLainnya) {
                                                modeKendalaLainnya
                                            } else {
                                                !modeKendalaLainnya && detail.jenisKendala == opsi
                                            }

                                            FilterChip(
                                                selected = terpilih,
                                                onClick = {
                                                    if (!isMengirim) {
                                                        if (isOpsiLainnya) {
                                                            modeKendalaLainnya = true
                                                            if (detail.jenisKendala in BuatLaporanViewModel.OPSI_JENIS_KENDALA) {
                                                                viewModel.ubahJenisKendala("")
                                                            }
                                                        } else {
                                                            modeKendalaLainnya = false
                                                            viewModel.ubahJenisKendala(opsi)
                                                        }
                                                    }
                                                },
                                                enabled = !isMengirim,
                                                label = {
                                                    Text(
                                                        text = opsi,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (terpilih) {
                                                            FontWeight.SemiBold
                                                        } else {
                                                            FontWeight.Normal
                                                        }
                                                    )
                                                },
                                                shape = RoundedCornerShape(50),
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (terpilih) {
                                                        colorResource(R.color.hijau_utama)
                                                    } else {
                                                        colorResource(R.color.garis_pembatas)
                                                    }
                                                ),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    containerColor = colorResource(R.color.latar_kartu),
                                                    labelColor = colorResource(R.color.teks_sekunder),
                                                    selectedContainerColor = colorResource(R.color.hijau_muda),
                                                    selectedLabelColor = colorResource(R.color.hijau_tua)
                                                )
                                            )
                                        }
                                    }

                                    if (modeKendalaLainnya) {
                                        OutlinedTextField(
                                            value = detail.jenisKendala,
                                            onValueChange = { viewModel.ubahJenisKendala(it) },
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !isMengirim,
                                            label = { Text(text = "Tuliskan jenis kendala lainnya") },
                                            placeholder = {
                                                Text(
                                                    text = "Contoh: Pedal patah atau bel tidak berbunyi",
                                                    color = colorResource(R.color.teks_petunjuk)
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.ReportProblem,
                                                    contentDescription = null,
                                                    tint = colorResource(R.color.hijau_utama)
                                                )
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            keyboardOptions = KeyboardOptions(
                                                capitalization = KeyboardCapitalization.Sentences
                                            ),
                                            colors = warnaFieldGowesKuy()
                                        )
                                    }
                                }

                                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Deskripsi Kendala *",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colorResource(R.color.teks_utama)
                                        )
                                        Text(
                                            text = if (panjangDeskripsi >= 10) {
                                                "$panjangDeskripsi karakter"
                                            } else {
                                                "$panjangDeskripsi / 10 minimal"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = when {
                                                panjangDeskripsi >= 10 -> colorResource(R.color.hijau_utama)
                                                deskripsiKurang -> colorResource(R.color.merah_marun)
                                                else -> colorResource(R.color.teks_sekunder)
                                            }
                                        )
                                    }

                                    OutlinedTextField(
                                        value = detail.deskripsi,
                                        onValueChange = { viewModel.ubahDeskripsi(it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !isMengirim,
                                        isError = deskripsiKurang,
                                        placeholder = {
                                            Text(
                                                text = "Jelaskan kondisi kerusakan, posisi sepeda, atau gejala yang dialami saat berkendara...",
                                                color = colorResource(R.color.teks_petunjuk)
                                            )
                                        },
                                        supportingText = {
                                            Text(
                                                text = if (deskripsiKurang) {
                                                    "Tambahkan minimal ${10 - panjangDeskripsi} karakter lagi agar deskripsi jelas."
                                                } else {
                                                    "Minimal 10 karakter agar petugas mudah menindaklanjuti."
                                                },
                                                color = if (deskripsiKurang) {
                                                    colorResource(R.color.merah_marun)
                                                } else {
                                                    colorResource(R.color.teks_sekunder)
                                                }
                                            )
                                        },
                                        minLines = 4,
                                        maxLines = 6,
                                        shape = RoundedCornerShape(14.dp),
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences
                                        ),
                                        colors = warnaFieldGowesKuy()
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.kirimLaporan()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            enabled = uiStateLaporan.isEntryValid && !isMengirim,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.hijau_utama),
                                contentColor = colorResource(R.color.white),
                                disabledContainerColor = colorResource(R.color.garis_pembatas),
                                disabledContentColor = colorResource(R.color.teks_petunjuk)
                            )
                        ) {
                            if (isMengirim) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                    color = colorResource(R.color.white)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Mengirim Laporan...",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Kirim Laporan Kendala",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (tampilDialogSepeda) {
                        DialogPilihSepeda(
                            daftarSepeda = uiStateReferensi.daftarSepeda,
                            sepedaIdTerpilih = detail.sepedaId,
                            onPilih = { sepeda ->
                                viewModel.pilihSepeda(
                                    sepedaId = sepeda.sepedaId,
                                    kodeSepeda = sepeda.kodeSepeda
                                )
                                tampilDialogSepeda = false
                            },
                            onTutup = { tampilDialogSepeda = false }
                        )
                    }

                    if (tampilDialogPenyewaan) {
                        DialogPilihPenyewaan(
                            daftarPenyewaan = daftarPenyewaanTerkait,
                            penyewaanIdTerpilih = detail.penyewaanId,
                            onPilih = { idTerpilih ->
                                viewModel.pilihPenyewaan(idTerpilih)
                                tampilDialogPenyewaan = false
                            },
                            onTutup = { tampilDialogPenyewaan = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuPemilihSepeda(
    sepedaTerpilih: DataSepeda?,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (sepedaTerpilih != null) {
            colorResource(R.color.hijau_muda).copy(alpha = 0.45f)
        } else {
            colorResource(R.color.latar_krem)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (sepedaTerpilih != null) {
                colorResource(R.color.hijau_utama)
            } else {
                colorResource(R.color.garis_pembatas)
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
                shape = RoundedCornerShape(10.dp),
                color = if (sepedaTerpilih != null) {
                    colorResource(R.color.hijau_muda)
                } else {
                    colorResource(R.color.latar_permukaan_hangat)
                },
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PedalBike,
                        contentDescription = null,
                        tint = if (sepedaTerpilih != null) {
                            colorResource(R.color.hijau_utama)
                        } else {
                            colorResource(R.color.teks_sekunder)
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (sepedaTerpilih != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = sepedaTerpilih.kodeSepeda,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.teks_utama),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        BadgeStatusGowesKuy(status = sepedaTerpilih.statusSepeda)
                    }
                    Text(
                        text = sepedaTerpilih.merk.ifBlank { "Sepeda Kampus" },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "Pilih Unit Sepeda",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.teks_utama)
                    )
                    Text(
                        text = "Ketuk untuk mencari kode atau merk sepeda",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_petunjuk)
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Pilih sepeda",
                tint = colorResource(R.color.teks_sekunder)
            )
        }
    }
}

@Composable
private fun KartuPemilihPenyewaan(
    penyewaanTerpilih: DataPenyewaan?,
    jumlahOpsi: Int,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colorResource(R.color.latar_krem),
        border = BorderStroke(
            width = 1.dp,
            color = if (penyewaanTerpilih != null) {
                colorResource(R.color.kuning_emas)
            } else {
                colorResource(R.color.garis_pembatas)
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
                shape = RoundedCornerShape(10.dp),
                color = if (penyewaanTerpilih != null) {
                    colorResource(R.color.kuning_muda)
                } else {
                    colorResource(R.color.latar_permukaan_hangat)
                },
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = if (penyewaanTerpilih != null) {
                            colorResource(R.color.kuning_tua)
                        } else {
                            colorResource(R.color.teks_sekunder)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (penyewaanTerpilih != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Transaksi #${penyewaanTerpilih.penyewaanId}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.teks_utama)
                        )
                        BadgeStatusGowesKuy(status = penyewaanTerpilih.statusPenyewaan)
                    }
                    Text(
                        text = penyewaanTerpilih.namaStasiunAsal?.ifBlank { "Stasiun asal" }
                            ?: "Stasiun asal",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "Tanpa tautan transaksi",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorResource(R.color.teks_utama)
                    )
                    Text(
                        text = "$jumlahOpsi riwayat sewa unit ini tersedia untuk ditautkan",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder)
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Pilih transaksi",
                tint = colorResource(R.color.teks_sekunder)
            )
        }
    }
}

@Composable
private fun DialogPilihSepeda(
    daftarSepeda: List<DataSepeda>,
    sepedaIdTerpilih: Int,
    onPilih: (DataSepeda) -> Unit,
    onTutup: () -> Unit
) {
    var kataKunci by rememberSaveable { mutableStateOf("") }
    val hasilFilter = daftarSepeda.filter { sepeda ->
        val query = kataKunci.trim().lowercase()
        if (query.isBlank()) {
            true
        } else {
            sepeda.kodeSepeda.lowercase().contains(query) ||
                    sepeda.merk.lowercase().contains(query) ||
                    sepeda.statusSepeda.lowercase().contains(query)
        }
    }

    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        title = {
            Text(
                text = "Pilih Unit Sepeda",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KolomPencarianGowesKuy(
                    nilai = kataKunci,
                    onNilaiBerubah = { kataKunci = it },
                    placeholder = "Cari kode, merk, atau status..."
                )

                if (hasilFilter.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = colorResource(R.color.teks_sekunder),
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "Unit sepeda tidak ditemukan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.teks_sekunder)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = hasilFilter,
                            key = { it.sepedaId }
                        ) { sepeda ->
                            val terpilih = sepeda.sepedaId == sepedaIdTerpilih
                            Surface(
                                onClick = { onPilih(sepeda) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (terpilih) {
                                    colorResource(R.color.hijau_muda)
                                } else {
                                    colorResource(R.color.latar_krem)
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
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = sepeda.kodeSepeda,
                                            style = MaterialTheme.typography.titleSmall,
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
                                    }
                                    BadgeStatusGowesKuy(status = sepeda.statusSepeda)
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
private fun DialogPilihPenyewaan(
    daftarPenyewaan: List<DataPenyewaan>,
    penyewaanIdTerpilih: Int?,
    onPilih: (Int?) -> Unit,
    onTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        title = {
            Text(
                text = "Pilih Transaksi Terkait",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "tanpa_transaksi") {
                    val terpilih = penyewaanIdTerpilih == null
                    Surface(
                        onClick = { onPilih(null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (terpilih) {
                            colorResource(R.color.hijau_muda)
                        } else {
                            colorResource(R.color.latar_krem)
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
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = colorResource(R.color.teks_sekunder),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Tanpa tautan transaksi",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(R.color.teks_utama),
                                modifier = Modifier.weight(1f)
                            )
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

                items(
                    items = daftarPenyewaan,
                    key = { it.penyewaanId }
                ) { sewa ->
                    val terpilih = sewa.penyewaanId == penyewaanIdTerpilih
                    Surface(
                        onClick = { onPilih(sewa.penyewaanId) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (terpilih) {
                            colorResource(R.color.hijau_muda)
                        } else {
                            colorResource(R.color.latar_krem)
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
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Transaksi #${sewa.penyewaanId}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(R.color.teks_utama)
                                )
                                Text(
                                    text = "${sewa.namaStasiunAsal ?: "Stasiun"} • ${formatLabelStatus(sewa.statusPenyewaan)}",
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