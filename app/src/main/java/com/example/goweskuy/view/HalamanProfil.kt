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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.goweskuy.R
import com.example.goweskuy.uicontroller.route.DestinasiProfil
import com.example.goweskuy.viewmodel.AuthViewModel
import com.example.goweskuy.viewmodel.PenyediaViewModel
import com.example.goweskuy.viewmodel.StatusAksiAuth

@Composable
fun HalamanProfil(
    onNavigateBack: () -> Unit,
    onLogoutSukses: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val profil = viewModel.uiStateProfil
    val statusAksi = viewModel.statusAksi
    val isLoading = statusAksi is StatusAksiAuth.Loading
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.muatInfoProfil()
    }

    LaunchedEffect(statusAksi) {
        if (statusAksi is StatusAksiAuth.SuksesLogout) {
            Toast.makeText(context, "Berhasil keluar dari akun.", Toast.LENGTH_SHORT).show()
            viewModel.resetStatusAksi()
            onLogoutSukses()
        }
    }

    val isSatpam = profil.peran.trim().lowercase() == "satpam"

    Scaffold(
        modifier = modifier,
        containerColor = colorResource(R.color.latar_krem),
        topBar = {
            TopBarGowesKuy(
                judul = stringResource(DestinasiProfil.titleRes),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colorResource(R.color.latar_kartu),
                border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isSatpam) {
                            colorResource(R.color.kuning_muda)
                        } else {
                            colorResource(R.color.hijau_muda)
                        },
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (isSatpam) {
                                colorResource(R.color.kuning_emas)
                            } else {
                                colorResource(R.color.hijau_utama)
                            }
                        ),
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ambilInisialNama(profil.namaLengkap),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSatpam) {
                                    colorResource(R.color.kuning_tua)
                                } else {
                                    colorResource(R.color.hijau_tua)
                                }
                            )
                        }
                    }

                    Text(
                        text = profil.namaLengkap.ifBlank { "Pengguna" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama),
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSatpam) {
                            colorResource(R.color.kuning_muda)
                        } else {
                            colorResource(R.color.hijau_muda)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSatpam) {
                                colorResource(R.color.kuning_emas)
                            } else {
                                colorResource(R.color.hijau_utama)
                            }
                        )
                    ) {
                        Text(
                            text = if (isSatpam) {
                                "Petugas (Satpam)"
                            } else {
                                formatLabelStatus(profil.peran)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSatpam) {
                                colorResource(R.color.kuning_tua)
                            } else {
                                colorResource(R.color.hijau_tua)
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }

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
                    Text(
                        text = "Informasi Akun",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorResource(R.color.teks_utama)
                    )

                    BarisInfoProfil(
                        ikon = Icons.Rounded.Badge,
                        label = if (isSatpam) "Kode Petugas" else "NIM Mahasiswa",
                        nilai = profil.nim.ifBlank { "-" }
                    )
                    HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                    BarisInfoProfil(
                        ikon = Icons.Rounded.Person,
                        label = stringResource(R.string.nama_label),
                        nilai = profil.namaLengkap.ifBlank { "-" }
                    )
                    HorizontalDivider(color = colorResource(R.color.garis_pembatas))

                    BarisInfoProfil(
                        ikon = Icons.Rounded.VerifiedUser,
                        label = "Hak Akses",
                        nilai = if (isSatpam) {
                            "Petugas Operasional (Satpam)"
                        } else {
                            "Mahasiswa Peminjam"
                        }
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colorResource(R.color.latar_permukaan_hangat),
                border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = colorResource(R.color.hijau_utama),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isSatpam) {
                            "Anda masuk sebagai Petugas. Anda dapat mengelola data stasiun dan armada sepeda, memverifikasi pengambilan serta pengembalian, dan menindaklanjuti laporan kendala."
                        } else {
                            "Anda masuk sebagai Mahasiswa. Anda dapat memantau ketersediaan stasiun, memesan sepeda, menyimpan bukti sewa luring (.txt), dan melaporkan kendala armada."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.teks_sekunder)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { tampilDialogLogout = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colorResource(R.color.merah_marun)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.merah_muda),
                    contentColor = colorResource(R.color.merah_marun)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = colorResource(R.color.merah_marun)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "Keluar...")
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.logout),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (tampilDialogLogout) {
        DialogKonfirmasiGowesKuy(
            judul = stringResource(R.string.logout),
            pesan = stringResource(R.string.tanya_logout),
            teksKonfirmasi = "Ya, Keluar",
            teksBatal = stringResource(R.string.no),
            isDestruktif = true,
            onKonfirmasi = {
                tampilDialogLogout = false
                viewModel.logout()
            },
            onBatal = { tampilDialogLogout = false }
        )
    }
}

@Composable
private fun BarisInfoProfil(
    ikon: ImageVector,
    label: String,
    nilai: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colorResource(R.color.hijau_muda),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = colorResource(R.color.hijau_utama),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colorResource(R.color.teks_sekunder)
            )
            Text(
                text = nilai,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorResource(R.color.teks_utama)
            )
        }
    }
}

private fun ambilInisialNama(nama: String): String {
    val namaBersih = nama.replace(Regex("""\([^)]*\)"""), " ")
    val potongan = namaBersih.trim()
        .split(Regex("""\s+"""))
        .map { it.filter { karakter -> karakter.isLetterOrDigit() } }
        .filter { it.isNotBlank() }
    return when {
        potongan.isEmpty() -> "GK"
        potongan.size == 1 -> potongan[0].take(2).uppercase()
        else -> "${potongan.first().first()}${potongan.last().first()}".uppercase()
    }
}