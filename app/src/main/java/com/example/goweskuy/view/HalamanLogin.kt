package com.example.goweskuy.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.viewmodel.AuthViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.StatusAksiAuth

@Composable
fun HalamanLogin(
    onLoginSukses: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val uiState = viewModel.uiStateLogin
    val statusAksi = viewModel.statusAksi
    val isLoading = statusAksi is StatusAksiAuth.Loading
    var sandiTerlihat by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(statusAksi) {
        if (statusAksi is StatusAksiAuth.SuksesLogin) {
            Toast.makeText(context, statusAksi.pesan, Toast.LENGTH_SHORT).show()
            val peranTujuan = statusAksi.peran
            viewModel.resetStatusAksi()
            onLoginSukses(peranTujuan)
        }
    }

    val brushHeader = Brush.verticalGradient(
        colors = listOf(
            colorResource(R.color.header_gradasi_atas),
            colorResource(R.color.header_gradasi_tengah),
            colorResource(R.color.header_gradasi_bawah)
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.latar_krem))
            .tutupKeyboardSaatSentuhLuar(focusManager, keyboardController)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(brushHeader)
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = colorResource(R.color.hijau_utama),
                border = BorderStroke(3.dp, colorResource(R.color.kuning_emas)),
                modifier = Modifier.size(76.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsBike,
                        contentDescription = stringResource(R.string.app_name),
                        tint = colorResource(R.color.white),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.teks_utama)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Layanan Berbagi Sepeda Kampus",
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.teks_sekunder),
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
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
                            text = stringResource(R.string.login_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.teks_utama)
                        )
                        Text(
                            text = "Masuk menggunakan NIM Mahasiswa atau Kode Petugas yang terdaftar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.teks_sekunder)
                        )
                    }

                    if (statusAksi is StatusAksiAuth.Error) {
                        BannerErrorGowesKuy(pesan = statusAksi.pesan)
                    }

                    OutlinedTextField(
                        value = uiState.nim,
                        onValueChange = { viewModel.updateLoginState(nim = it) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text(text = stringResource(R.string.nim_label)) },
                        placeholder = {
                            Text(
                                text = "Contoh: 20230140001 atau STP001",
                                color = colorResource(R.color.teks_petunjuk)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = colorResource(R.color.hijau_utama)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        colors = warnaFieldGowesKuy()
                    )

                    OutlinedTextField(
                        value = uiState.kataSandi,
                        onValueChange = { viewModel.updateLoginState(kataSandi = it) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        label = { Text(text = stringResource(R.string.password_label)) },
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
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                if (uiState.isEntryValid && !isLoading) {
                                    viewModel.login()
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
                            viewModel.login()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = uiState.isEntryValid && !isLoading,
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
                            Text(text = "Memproses...")
                        } else {
                            Text(
                                text = stringResource(R.string.btn_login),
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
                    text = "Belum memiliki akun mahasiswa?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorResource(R.color.teks_sekunder)
                )
                TextButton(
                    onClick = {
                        viewModel.resetStatusAksi()
                        onNavigateToRegister()
                    },
                    enabled = !isLoading
                ) {
                    Text(
                        text = stringResource(R.string.btn_register),
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.hijau_utama)
                    )
                }
            }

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
                        tint = colorResource(R.color.kuning_tua),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Pendaftaran mandiri hanya tersedia untuk Mahasiswa. Akun Petugas (Satpam) dikelola langsung oleh pengelola operasional kampus.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}