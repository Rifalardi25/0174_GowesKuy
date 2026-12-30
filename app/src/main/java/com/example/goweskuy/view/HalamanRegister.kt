package com.example.goweskuy.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.uicontroller.route.DestinasiRegister
import com.example.goweskuy.viewmodel.AuthViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.StatusAksiAuth

@Composable
fun HalamanRegister(
    onRegisterSukses: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val uiState = viewModel.uiStateRegister
    val statusAksi = viewModel.statusAksi
    val isLoading = statusAksi is StatusAksiAuth.Loading
    var sandiTerlihat by rememberSaveable { mutableStateOf(false) }
    var konfirmasiTerlihat by rememberSaveable { mutableStateOf(false) }

    val nimTrim = uiState.nim.trim()
    val nimBukanAngka = nimTrim.isNotEmpty() && !nimTrim.all { it.isDigit() }
    val nimTerlaluPendek = nimTrim.isNotEmpty() && !nimBukanAngka && nimTrim.length < 5
    val nimError = nimBukanAngka || nimTerlaluPendek

    val konfirmasiTidakCocok = uiState.konfirmasiKataSandi.isNotEmpty() &&
            uiState.kataSandi != uiState.konfirmasiKataSandi
    val formRegisterValid = uiState.isEntryValid && !nimError

    LaunchedEffect(statusAksi) {
        if (statusAksi is StatusAksiAuth.SuksesRegister) {
            Toast.makeText(context, statusAksi.pesan, Toast.LENGTH_SHORT).show()
            viewModel.resetStatusAksi()
            onRegisterSukses()
        }
    }

    Scaffold(
        modifier = modifier.tutupKeyboardSaatSentuhLuar(focusManager, keyboardController),
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            TopBarGowesKuy(
                judul = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                onNavigateBack = {
                    viewModel.resetStatusAksi()
                    onNavigateBack()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colorResource(R.color.latar_kartu),
                border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Buat Akun Baru",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.teks_utama)
                        )
                        Text(
                            text = "Lengkapi identitas mahasiswa berikut agar dapat memesan sepeda di seluruh stasiun.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.teks_sekunder)
                        )
                    }

                    if (statusAksi is StatusAksiAuth.Error) {
                        BannerErrorGowesKuy(pesan = statusAksi.pesan)
                    }

                    OutlinedTextField(
                        value = uiState.nim,
                        onValueChange = { viewModel.updateRegisterState(nim = it) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        isError = nimError,
                        label = { Text(text = "NIM Mahasiswa") },
                        placeholder = {
                            Text(
                                text = "Contoh: 20240140174",
                                color = colorResource(R.color.teks_petunjuk)
                            )
                        },
                        supportingText = {
                            when {
                                nimBukanAngka -> Text(
                                    text = "NIM hanya boleh berisi angka.",
                                    color = colorResource(R.color.merah_marun)
                                )
                                nimTerlaluPendek -> Text(
                                    text = "NIM minimal 5 digit angka.",
                                    color = colorResource(R.color.merah_marun)
                                )
                                else -> Text(
                                    text = "Hanya angka, minimal 5 digit",
                                    color = colorResource(R.color.teks_sekunder)
                                )
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = if (nimError) {
                                    colorResource(R.color.merah_marun)
                                } else {
                                    colorResource(R.color.hijau_utama)
                                }
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        colors = warnaFieldGowesKuy()
                    )

                    OutlinedTextField(
                        value = uiState.namaLengkap,
                        onValueChange = { viewModel.updateRegisterState(namaLengkap = it) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text(text = stringResource(R.string.nama_label)) },
                        placeholder = {
                            Text(
                                text = "Masukkan nama sesuai kartu mahasiswa",
                                color = colorResource(R.color.teks_petunjuk)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = colorResource(R.color.hijau_utama)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        colors = warnaFieldGowesKuy()
                    )

                    OutlinedTextField(
                        value = uiState.kataSandi,
                        onValueChange = { viewModel.updateRegisterState(kataSandi = it) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text(text = stringResource(R.string.password_label)) },
                        supportingText = {
                            Text(
                                text = "Minimal 6 karakter",
                                color = colorResource(R.color.teks_sekunder)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = colorResource(R.color.hijau_utama)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { sandiTerlihat = !sandiTerlihat }) {
                                Icon(
                                    imageVector = if (sandiTerlihat) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (sandiTerlihat) {
                                        "Sembunyikan kata sandi"
                                    } else {
                                        "Tampilkan kata sandi"
                                    },
                                    tint = colorResource(R.color.teks_sekunder)
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (sandiTerlihat) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        colors = warnaFieldGowesKuy()
                    )

                    OutlinedTextField(
                        value = uiState.konfirmasiKataSandi,
                        onValueChange = {
                            viewModel.updateRegisterState(konfirmasiKataSandi = it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        isError = konfirmasiTidakCocok,
                        label = { Text(text = "Konfirmasi Kata Sandi") },
                        supportingText = if (konfirmasiTidakCocok) {
                            {
                                Text(
                                    text = "Konfirmasi kata sandi belum sama.",
                                    color = colorResource(R.color.merah_marun)
                                )
                            }
                        } else {
                            null
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (konfirmasiTidakCocok) {
                                    colorResource(R.color.merah_marun)
                                } else {
                                    colorResource(R.color.hijau_utama)
                                }
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { konfirmasiTerlihat = !konfirmasiTerlihat }) {
                                Icon(
                                    imageVector = if (konfirmasiTerlihat) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (konfirmasiTerlihat) {
                                        "Sembunyikan konfirmasi kata sandi"
                                    } else {
                                        "Tampilkan konfirmasi kata sandi"
                                    },
                                    tint = colorResource(R.color.teks_sekunder)
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (konfirmasiTerlihat) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                if (formRegisterValid && !isLoading) {
                                    viewModel.register()
                                }
                            }
                        ),
                        colors = warnaFieldGowesKuy()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            viewModel.register()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = formRegisterValid && !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.hijau_utama),
                            contentColor = colorResource(R.color.white),
                            disabledContainerColor = colorResource(R.color.garis_pembatas),
                            disabledContentColor = colorResource(R.color.teks_petunjuk)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = colorResource(R.color.white)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Mendaftarkan...")
                        } else {
                            Text(
                                text = stringResource(R.string.btn_register),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sudah memiliki akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorResource(R.color.teks_sekunder)
                )
                TextButton(
                    onClick = {
                        viewModel.resetStatusAksi()
                        onNavigateBack()
                    },
                    enabled = !isLoading
                ) {
                    Text(
                        text = stringResource(R.string.btn_login),
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.hijau_utama)
                    )
                }
            }
        }
    }
}