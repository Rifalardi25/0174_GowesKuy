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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.modeldata.StatusStasiun
import com.example.goweskuy.uicontroller.route.DestinasiEditStasiun
import com.example.goweskuy.uicontroller.route.DestinasiTambahStasiun
import com.example.goweskuy.viewmodel.FormStasiunViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.StatusSimpanForm
import com.example.goweskuy.viewmodel.UiStateMuatForm

@Composable
fun HalamanFormStasiun(
    onNavigateBack: () -> Unit,
    onSimpanSukses: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormStasiunViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isModeEdit = viewModel.isModeEdit
    val uiStateMuat = viewModel.uiStateMuat
    val uiStateStasiun = viewModel.uiStateStasiun
    val detail = uiStateStasiun.detailStasiun
    val statusSimpan = viewModel.statusSimpan
    val isMenyimpan = statusSimpan is StatusSimpanForm.Loading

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
                    stringResource(DestinasiEditStasiun.titleRes)
                } else {
                    stringResource(DestinasiTambahStasiun.titleRes)
                },
                canNavigateBack = true,
                onNavigateBack = {
                    viewModel.resetStatusSimpan()
                    onNavigateBack()
                },
                actions = {
                    if (isModeEdit) {
                        IconButton(
                            onClick = {
                                viewModel.resetStatusSimpan()
                                viewModel.muatDetailStasiun()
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
                }
            )
        }
    ) { innerPadding ->
        when (uiStateMuat) {
            is UiStateMuatForm.Loading -> {
                TampilanLoadingGowesKuy(
                    pesan = "Memuat rincian data stasiun...",
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is UiStateMuatForm.Error -> {
                TampilanErrorGowesKuy(
                    pesan = uiStateMuat.pesan,
                    onCobaLagi = { viewModel.muatDetailStasiun() },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is UiStateMuatForm.Siap -> {
                val namaKurang = detail.namaStasiun.isNotEmpty() &&
                        detail.namaStasiun.trim().length < 3
                val lokasiKurang = detail.keteranganLokasi.isNotEmpty() &&
                        detail.keteranganLokasi.trim().length < 3
                val kapasitasAngka = detail.kapasitas.trim().toIntOrNull()
                val kapasitasTidakValid = detail.kapasitas.isNotEmpty() &&
                        (kapasitasAngka == null || kapasitasAngka <= 0)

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
                                    "Perbarui nama, keterangan lokasi, kapasitas rak, atau status operasional stasiun sesuai kondisi lapangan terbaru."
                                } else {
                                    "Lengkapi identitas titik parkir sepeda kampus yang baru agar segera tampil pada daftar armada mahasiswa."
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
                                text = "Informasi Stasiun",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(R.color.teks_utama)
                            )

                            OutlinedTextField(
                                value = detail.namaStasiun,
                                onValueChange = { viewModel.ubahNamaStasiun(it) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isMenyimpan,
                                isError = namaKurang,
                                label = { Text(text = "Nama Stasiun *") },
                                placeholder = {
                                    Text(
                                        text = "Contoh: Stasiun Masjid Kampus",
                                        color = colorResource(R.color.teks_petunjuk)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.DirectionsBike,
                                        contentDescription = null,
                                        tint = colorResource(R.color.hijau_utama)
                                    )
                                },
                                supportingText = {
                                    Text(
                                        text = if (namaKurang) {
                                            "Nama stasiun minimal terdiri dari 3 karakter."
                                        } else {
                                            "Gunakan nama titik kampus yang mudah dikenali mahasiswa."
                                        },
                                        color = if (namaKurang) {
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
                                    imeAction = ImeAction.Next
                                ),
                                colors = warnaFieldGowesKuy()
                            )

                            OutlinedTextField(
                                value = detail.keteranganLokasi,
                                onValueChange = { viewModel.ubahKeteranganLokasi(it) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isMenyimpan,
                                isError = lokasiKurang,
                                label = { Text(text = "Keterangan Lokasi *") },
                                placeholder = {
                                    Text(
                                        text = "Contoh: Sisi timur lobi Gedung AR Fachruddin B",
                                        color = colorResource(R.color.teks_petunjuk)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = colorResource(R.color.hijau_utama)
                                    )
                                },
                                supportingText = {
                                    Text(
                                        text = if (lokasiKurang) {
                                            "Keterangan lokasi stasiun minimal terdiri dari 3 karakter."
                                        } else {
                                            "Tuliskan patokan gedung atau area terdekat."
                                        },
                                        color = if (lokasiKurang) {
                                            colorResource(R.color.merah_marun)
                                        } else {
                                            colorResource(R.color.teks_sekunder)
                                        }
                                    )
                                },
                                minLines = 2,
                                maxLines = 3,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = ImeAction.Next
                                ),
                                colors = warnaFieldGowesKuy()
                            )

                            OutlinedTextField(
                                value = detail.kapasitas,
                                onValueChange = { viewModel.ubahKapasitas(it) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isMenyimpan,
                                isError = kapasitasTidakValid,
                                label = { Text(text = "Kapasitas Rak Sepeda *") },
                                placeholder = {
                                    Text(
                                        text = "Contoh: 15",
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
                                suffix = {
                                    Text(
                                        text = "unit",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorResource(R.color.teks_sekunder)
                                    )
                                },
                                supportingText = {
                                    Text(
                                        text = if (kapasitasTidakValid) {
                                            "Kapasitas harus berupa angka lebih dari 0."
                                        } else {
                                            "Jumlah maksimal sepeda yang dapat terparkir di stasiun ini."
                                        },
                                        color = if (kapasitasTidakValid) {
                                            colorResource(R.color.merah_marun)
                                        } else {
                                            colorResource(R.color.teks_sekunder)
                                        }
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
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
                                    text = "Status Operasional *",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(R.color.teks_utama)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FormStasiunViewModel.OPSI_STATUS_STASIUN.forEach { opsi ->
                                        val isTerpilih = detail.statusStasiun.trim().equals(
                                            opsi,
                                            ignoreCase = true
                                        )
                                        KartuOpsiStatusStasiun(
                                            status = opsi,
                                            terpilih = isTerpilih,
                                            enabled = !isMenyimpan,
                                            onClick = { viewModel.ubahStatusStasiun(opsi) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            viewModel.simpanStasiun()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = uiStateStasiun.isEntryValid && !isMenyimpan,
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
                                    "Menambahkan Stasiun..."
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
                                    "Simpan Perubahan Stasiun"
                                } else {
                                    "Simpan Stasiun Baru"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun KartuOpsiStatusStasiun(
    status: String,
    terpilih: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBuka = status.trim().equals(StatusStasiun.BUKA, ignoreCase = true)
    val warnaAksen = if (isBuka) {
        colorResource(R.color.hijau_utama)
    } else {
        colorResource(R.color.kuning_tua)
    }
    val warnaLatarAktif = if (isBuka) {
        colorResource(R.color.hijau_muda)
    } else {
        colorResource(R.color.kuning_muda)
    }
    val warnaGarisAktif = if (isBuka) {
        colorResource(R.color.hijau_utama)
    } else {
        colorResource(R.color.kuning_emas)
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
                            imageVector = if (isBuka) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.Lock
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
                text = if (isBuka) {
                    "Mahasiswa bisa memesan unit"
                } else {
                    "Pemesanan ditutup sementara"
                },
                style = MaterialTheme.typography.labelSmall,
                color = colorResource(R.color.teks_sekunder)
            )
        }
    }
}