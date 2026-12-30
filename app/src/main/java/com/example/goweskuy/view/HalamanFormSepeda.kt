package com.example.goweskuy.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.uicontroller.route.DestinasiEditSepeda
import com.example.goweskuy.uicontroller.route.DestinasiTambahSepeda
import com.example.goweskuy.viewmodel.FormSepedaViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.StatusSimpanForm
import com.example.goweskuy.viewmodel.UiStateMuatForm

@Composable
fun HalamanFormSepeda(
    onNavigateBack: () -> Unit,
    onSimpanSukses: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormSepedaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isModeEdit = viewModel.isModeEdit
    val uiStateMuat = viewModel.uiStateMuat
    val daftarStasiun = viewModel.daftarStasiun
    val uiStateSepeda = viewModel.uiStateSepeda
    val detail = uiStateSepeda.detailSepeda
    val isStatusTerkunci = viewModel.isStatusTerkunciTransaksi
    val statusSimpan = viewModel.statusSimpan
    val isMenyimpan = statusSimpan is StatusSimpanForm.Loading

    var tampilDialogStasiun by rememberSaveable { mutableStateOf(false) }
    var stasiunIdAwal by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(uiStateMuat, detail.stasiunId) {
        if (
            isModeEdit &&
            uiStateMuat is UiStateMuatForm.Siap &&
            stasiunIdAwal == null &&
            detail.stasiunId > 0
        ) {
            stasiunIdAwal = detail.stasiunId
        }
    }

    LaunchedEffect(uiStateMuat) {
        if (uiStateMuat is UiStateMuatForm.Error && uiStateMuat.isSesiBerakhir) {
            Toast.makeText(
                context,
                "Sesi Anda telah berakhir. Silakan masuk kembali.",
                Toast.LENGTH_SHORT
            ).show()
            onSesiBerakhir()
        }
    }

    LaunchedEffect(statusSimpan) {
        when (statusSimpan) {
            is StatusSimpanForm.Sukses -> {
                Toast.makeText(context, statusSimpan.pesan, Toast.LENGTH_SHORT).show()
                viewModel.resetStatusSimpan()
                onSimpanSukses()
            }
            is StatusSimpanForm.Error -> {
                if (statusSimpan.isSesiBerakhir) {
                    Toast.makeText(
                        context,
                        "Sesi Anda telah berakhir. Silakan masuk kembali.",
                        Toast.LENGTH_SHORT
                    ).show()
                    viewModel.resetStatusSimpan()
                    onSesiBerakhir()
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        modifier = modifier.tutupKeyboardSaatSentuhLuar(focusManager, keyboardController),
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            TopBarGowesKuy(
                judul = if (isModeEdit) {
                    stringResource(DestinasiEditSepeda.titleRes)
                } else {
                    stringResource(DestinasiTambahSepeda.titleRes)
                },
                canNavigateBack = true,
                onNavigateBack = {
                    viewModel.resetStatusSimpan()
                    onNavigateBack()
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.resetStatusSimpan()
                            viewModel.muatDataAwal()
                        },
                        enabled = !isMenyimpan && uiStateMuat !is UiStateMuatForm.Loading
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
        when (uiStateMuat) {
            is UiStateMuatForm.Loading -> {
                TampilanLoadingGowesKuy(
                    pesan = if (isModeEdit) {
                        "Memuat rincian sepeda dan daftar stasiun..."
                    } else {
                        "Memuat daftar stasiun penempatan..."
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is UiStateMuatForm.Error -> {
                TampilanErrorGowesKuy(
                    pesan = uiStateMuat.pesan,
                    onCobaLagi = { viewModel.muatDataAwal() },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is UiStateMuatForm.Siap -> {
                if (daftarStasiun.isEmpty() && detail.stasiunId <= 0) {
                    TampilanKosongGowesKuy(
                        judul = "Belum Ada Stasiun Terdaftar",
                        deskripsi = "Tambahkan minimal satu stasiun terlebih dahulu sebelum mendaftarkan unit sepeda baru.",
                        ikon = Icons.Rounded.DirectionsBike,
                        teksTombol = stringResource(R.string.retry),
                        onTombolClick = { viewModel.muatDataAwal() },
                        modifier = Modifier.padding(innerPadding)
                    )
                } else {
                    val stasiunTerpilih = daftarStasiun.firstOrNull {
                        it.stasiunId == detail.stasiunId
                    }
                    val kodeKurang = detail.kodeSepeda.isNotEmpty() &&
                            detail.kodeSepeda.trim().length < 3
                    val merkKurang = detail.merk.isNotEmpty() &&
                            detail.merk.trim().length < 2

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
                                    text = if (isModeEdit) {
                                        "Perbarui kode unit, merk, titik penempatan stasiun, atau kondisi operasional sepeda sesuai hasil pemeriksaan lapangan."
                                    } else {
                                        "Daftarkan unit sepeda baru dengan kode unik dan tentukan stasiun awal penempatannya."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorResource(R.color.teks_sekunder)
                                )
                            }
                        }

                        if (statusSimpan is StatusSimpanForm.Error && !statusSimpan.isSesiBerakhir) {
                            BannerErrorGowesKuy(pesan = statusSimpan.pesan)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = colorResource(R.color.latar_kartu),
                            border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Identitas Unit Sepeda",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(R.color.teks_utama)
                                )

                                OutlinedTextField(
                                    value = detail.kodeSepeda,
                                    onValueChange = { viewModel.ubahKodeSepeda(it) },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isMenyimpan,
                                    isError = kodeKurang,
                                    label = { Text(text = "Kode Sepeda *") },
                                    placeholder = {
                                        Text(
                                            text = "Contoh: GK-001",
                                            color = colorResource(R.color.teks_petunjuk)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.PedalBike,
                                            contentDescription = null,
                                            tint = colorResource(R.color.hijau_utama)
                                        )
                                    },
                                    supportingText = {
                                        Text(
                                            text = if (kodeKurang) {
                                                "Kode sepeda minimal terdiri dari 3 karakter."
                                            } else {
                                                "Gunakan kode unik yang tercetak pada rangka sepeda."
                                            },
                                            color = if (kodeKurang) {
                                                colorResource(R.color.merah_marun)
                                            } else {
                                                colorResource(R.color.teks_sekunder)
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        imeAction = ImeAction.Next
                                    ),
                                    colors = warnaFieldGowesKuy()
                                )

                                OutlinedTextField(
                                    value = detail.merk,
                                    onValueChange = { viewModel.ubahMerk(it) },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isMenyimpan,
                                    isError = merkKurang,
                                    label = { Text(text = "Merk Sepeda *") },
                                    placeholder = {
                                        Text(
                                            text = "Contoh: Polygon Sierra",
                                            color = colorResource(R.color.teks_petunjuk)
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Label,
                                            contentDescription = null,
                                            tint = colorResource(R.color.hijau_utama)
                                        )
                                    },
                                    supportingText = {
                                        Text(
                                            text = if (merkKurang) {
                                                "Merk sepeda minimal terdiri dari 2 karakter."
                                            } else {
                                                "Cantumkan merk atau tipe sepeda untuk memudahkan identifikasi."
                                            },
                                            color = if (merkKurang) {
                                                colorResource(R.color.merah_marun)
                                            } else {
                                                colorResource(R.color.teks_sekunder)
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                        }
                                    ),
                                    colors = warnaFieldGowesKuy()
                                )

                                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Stasiun Penempatan *",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.teks_utama)
                                    )

                                    KartuPemilihStasiunForm(
                                        stasiunTerpilih = stasiunTerpilih,
                                        namaStasiunCadangan = detail.namaStasiun,
                                        enabled = !isMenyimpan && !isStatusTerkunci && daftarStasiun.isNotEmpty(),
                                        isTerkunci = isStatusTerkunci,
                                        onClick = {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            tampilDialogStasiun = true
                                        }
                                    )

                                    if (isStatusTerkunci) {
                                        Text(
                                            text = "Lokasi stasiun tidak dapat dipindahkan secara manual selama unit terikat transaksi aktif.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorResource(R.color.kuning_tua)
                                        )
                                    }
                                }

                                HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Status Operasional *",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.teks_utama)
                                    )

                                    if (isStatusTerkunci) {
                                        KartuStatusTerkunciTransaksi(
                                            statusSaatIni = detail.statusSepeda
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            FormSepedaViewModel.OPSI_STATUS_SEPEDA.forEach { opsi ->
                                                val isTerpilih = detail.statusSepeda.trim().equals(
                                                    opsi,
                                                    ignoreCase = true
                                                )
                                                KartuOpsiStatusSepeda(
                                                    status = opsi,
                                                    terpilih = isTerpilih,
                                                    enabled = !isMenyimpan,
                                                    onClick = { viewModel.ubahStatusSepeda(opsi) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                viewModel.simpanSepeda()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            enabled = uiStateSepeda.isEntryValid && !isMenyimpan,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.hijau_utama),
                                contentColor = colorResource(R.color.white),
                                disabledContainerColor = colorResource(R.color.garis_pembatas),
                                disabledContentColor = colorResource(R.color.teks_petunjuk)
                            )
                        ) {
                            if (isMenyimpan) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                    color = colorResource(R.color.white)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (isModeEdit) {
                                        "Menyimpan Perubahan..."
                                    } else {
                                        "Menambahkan Sepeda..."
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isModeEdit) {
                                        "Simpan Perubahan Sepeda"
                                    } else {
                                        "Simpan Sepeda Baru"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (tampilDialogStasiun) {
                        DialogPilihStasiunForm(
                            daftarStasiun = daftarStasiun,
                            stasiunIdTerpilih = detail.stasiunId,
                            stasiunIdAwal = stasiunIdAwal,
                            onPilih = { stasiun ->
                                viewModel.pilihStasiun(
                                    stasiunId = stasiun.stasiunId,
                                    namaStasiun = stasiun.namaStasiun
                                )
                                tampilDialogStasiun = false
                            },
                            onTutup = { tampilDialogStasiun = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuPemilihStasiunForm(
    stasiunTerpilih: DataStasiun?,
    namaStasiunCadangan: String,
    enabled: Boolean,
    isTerkunci: Boolean,
    onClick: () -> Unit
) {
    val sudahTerpilih = stasiunTerpilih != null || namaStasiunCadangan.isNotBlank()

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = when {
            isTerkunci -> colorResource(R.color.latar_permukaan_hangat)
            sudahTerpilih -> colorResource(R.color.hijau_muda).copy(alpha = 0.45f)
            else -> colorResource(R.color.latar_krem)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (!isTerkunci && sudahTerpilih) {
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
                color = if (!isTerkunci && sudahTerpilih) {
                    colorResource(R.color.hijau_muda)
                } else {
                    colorResource(R.color.latar_permukaan_hangat)
                },
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isTerkunci) {
                            Icons.Rounded.Lock
                        } else {
                            Icons.Rounded.LocationOn
                        },
                        contentDescription = null,
                        tint = if (!isTerkunci && sudahTerpilih) {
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
                if (stasiunTerpilih != null) {
                    val infoSlot = if (stasiunTerpilih.slotKosong > 0) {
                        "${stasiunTerpilih.slotKosong} slot kosong"
                    } else {
                        "Slot penuh"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stasiunTerpilih.namaStasiun,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.teks_utama),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        BadgeStatusGowesKuy(status = stasiunTerpilih.statusStasiun)
                    }
                    Text(
                        text = "${stasiunTerpilih.keteranganLokasi} • $infoSlot",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (namaStasiunCadangan.isNotBlank()) {
                    Text(
                        text = namaStasiunCadangan,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isTerkunci) {
                            "Stasiun terkunci selama transaksi berlangsung"
                        } else {
                            "Ketuk untuk mengganti titik stasiun penempatan"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "Pilih Stasiun Penempatan",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.teks_utama)
                    )
                    Text(
                        text = "Ketuk untuk mencari nama atau lokasi stasiun",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_petunjuk)
                    )
                }
            }

            if (!isTerkunci) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Pilih stasiun",
                    tint = colorResource(R.color.teks_sekunder)
                )
            }
        }
    }
}

@Composable
private fun KartuStatusTerkunciTransaksi(statusSaatIni: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colorResource(R.color.kuning_muda),
        border = BorderStroke(1.dp, colorResource(R.color.kuning_emas))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = colorResource(R.color.kuning_tua),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Status Terkunci Transaksi",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.kuning_tua),
                    modifier = Modifier.weight(1f)
                )
                BadgeStatusGowesKuy(status = statusSaatIni)
            }
            Text(
                text = "Status dan lokasi sepeda sedang terikat transaksi aktif sehingga tidak dapat diubah manual dari formulir ini. Selesaikan atau batalkan transaksi terkait pada menu Transaksi terlebih dahulu.",
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.teks_utama)
            )
        }
    }
}

@Composable
private fun KartuOpsiStatusSepeda(
    status: String,
    terpilih: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTersedia = status.trim().equals(StatusSepeda.TERSEDIA, ignoreCase = true)
    val warnaAksen = if (isTersedia) {
        colorResource(R.color.hijau_utama)
    } else {
        colorResource(R.color.merah_marun)
    }
    val warnaLatarAktif = if (isTersedia) {
        colorResource(R.color.hijau_muda)
    } else {
        colorResource(R.color.merah_muda)
    }
    val warnaGarisAktif = if (isTersedia) {
        colorResource(R.color.hijau_utama)
    } else {
        colorResource(R.color.merah_marun)
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (terpilih) warnaLatarAktif else colorResource(R.color.latar_krem),
        border = BorderStroke(
            width = if (terpilih) 1.5.dp else 1.dp,
            color = if (terpilih) warnaGarisAktif else colorResource(R.color.garis_pembatas)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (terpilih) {
                        colorResource(R.color.latar_kartu)
                    } else {
                        colorResource(R.color.latar_permukaan_hangat)
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isTersedia) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.Build
                            },
                            contentDescription = null,
                            tint = if (terpilih) {
                                warnaAksen
                            } else {
                                colorResource(R.color.teks_sekunder)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = formatLabelStatus(status),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (terpilih) {
                        warnaAksen
                    } else {
                        colorResource(R.color.teks_utama)
                    }
                )
            }

            Text(
                text = if (isTersedia) {
                    "Unit siap dipesan mahasiswa"
                } else {
                    "Unit ditarik untuk perawatan"
                },
                style = MaterialTheme.typography.labelSmall,
                color = colorResource(R.color.teks_sekunder)
            )
        }
    }
}

@Composable
private fun DialogPilihStasiunForm(
    daftarStasiun: List<DataStasiun>,
    stasiunIdTerpilih: Int,
    stasiunIdAwal: Int?,
    onPilih: (DataStasiun) -> Unit,
    onTutup: () -> Unit
) {
    var kataKunci by rememberSaveable { mutableStateOf("") }
    val hasilFilter = daftarStasiun.filter { stasiun ->
        val query = kataKunci.trim().lowercase()
        if (query.isBlank()) {
            true
        } else {
            stasiun.namaStasiun.lowercase().contains(query) ||
                    stasiun.keteranganLokasi.lowercase().contains(query) ||
                    stasiun.statusStasiun.lowercase().contains(query)
        }
    }

    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        title = {
            Text(
                text = "Pilih Stasiun Penempatan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            val dialogFocusManager = LocalFocusManager.current
            val dialogKeyboardController = LocalSoftwareKeyboardController.current

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .tutupKeyboardSaatSentuhLuar(dialogFocusManager, dialogKeyboardController),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KolomPencarianGowesKuy(
                    nilai = kataKunci,
                    onNilaiBerubah = { kataKunci = it },
                    placeholder = "Cari nama atau lokasi stasiun..."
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
                            text = "Stasiun tidak ditemukan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.teks_sekunder)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = hasilFilter,
                            key = { it.stasiunId }
                        ) { stasiun ->
                            val terpilih = stasiun.stasiunId == stasiunIdTerpilih
                            val isStasiunAsalUnit = stasiunIdAwal != null &&
                                    stasiun.stasiunId == stasiunIdAwal
                            val bisaDipilih = stasiun.slotKosong > 0 || isStasiunAsalUnit || terpilih

                            Surface(
                                onClick = {
                                    if (bisaDipilih) {
                                        dialogFocusManager.clearFocus()
                                        dialogKeyboardController?.hide()
                                        onPilih(stasiun)
                                    }
                                },
                                enabled = bisaDipilih,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    terpilih -> colorResource(R.color.hijau_muda)
                                    !bisaDipilih -> colorResource(R.color.latar_permukaan_hangat)
                                    else -> colorResource(R.color.latar_krem)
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
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = stasiun.namaStasiun,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (bisaDipilih) {
                                                colorResource(R.color.teks_utama)
                                            } else {
                                                colorResource(R.color.teks_petunjuk)
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = stasiun.keteranganLokasi,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorResource(R.color.teks_sekunder),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (stasiun.slotKosong > 0) {
                                                "${stasiun.jumlahTersedia}/${stasiun.kapasitas} siap • ${stasiun.slotKosong} slot kosong"
                                            } else if (isStasiunAsalUnit) {
                                                "Lokasi saat ini • Slot penuh"
                                            } else {
                                                "Slot parkir penuh"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (stasiun.slotKosong > 0) {
                                                colorResource(R.color.hijau_utama)
                                            } else {
                                                colorResource(R.color.merah_marun)
                                            }
                                        )
                                    }
                                    BadgeStatusGowesKuy(status = stasiun.statusStasiun)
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
            val dialogFocusManager = LocalFocusManager.current
            val dialogKeyboardController = LocalSoftwareKeyboardController.current

            TextButton(
                onClick = {
                    dialogFocusManager.clearFocus()
                    dialogKeyboardController?.hide()
                    onTutup()
                }
            ) {
                Text(
                    text = "Tutup",
                    color = colorResource(R.color.teks_sekunder)
                )
            }
        }
    )
}