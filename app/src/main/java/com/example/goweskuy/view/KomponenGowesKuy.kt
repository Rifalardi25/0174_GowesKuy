package com.example.goweskuy.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.goweskuy.R
import com.example.goweskuy.modeldata.StatusLaporan
import com.example.goweskuy.modeldata.StatusPenyewaan
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.StatusStasiun
import com.example.goweskuy.uicontroller.route.DestinasiArmadaSatpam
import com.example.goweskuy.uicontroller.route.DestinasiBerandaMahasiswa
import com.example.goweskuy.uicontroller.route.DestinasiLaporanMahasiswa
import com.example.goweskuy.uicontroller.route.DestinasiLaporanSatpam
import com.example.goweskuy.uicontroller.route.DestinasiRiwayatMahasiswa
import com.example.goweskuy.uicontroller.route.DestinasiTransaksiSatpam
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.SoftwareKeyboardController

private data class ItemNavigasiBawah(
    val route: String,
    val label: String,
    val ikon: ImageVector
)

fun formatLabelStatus(status: String): String {
    return status.trim()
        .replace("_", " ")
        .split(" ")
        .filter { it.isNotBlank() }
        .joinToString(" ") { kata ->
            kata.lowercase().replaceFirstChar { it.uppercase() }
        }
        .ifBlank { "-" }
}

@Composable
fun HeaderGradasiGowesKuy(
    judul: String,
    subjudul: String? = null,
    onRefresh: (() -> Unit)? = null,
    onProfilClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    kontenTambahan: (@Composable ColumnScope.() -> Unit)? = null
) {
    val brushGradasi = Brush.verticalGradient(
        colors = listOf(
            colorResource(R.color.header_gradasi_atas),
            colorResource(R.color.header_gradasi_tengah),
            colorResource(R.color.header_gradasi_bawah)
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(brushGradasi)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (!subjudul.isNullOrBlank()) {
                    Text(
                        text = subjudul,
                        style = MaterialTheme.typography.labelLarge,
                        color = colorResource(R.color.teks_sekunder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = judul,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.teks_utama),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onRefresh != null) {
                    Surface(
                        shape = CircleShape,
                        color = colorResource(R.color.latar_kartu),
                        border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
                    ) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.retry),
                                tint = colorResource(R.color.hijau_utama)
                            )
                        }
                    }
                }

                if (onProfilClick != null) {
                    Surface(
                        shape = CircleShape,
                        color = colorResource(R.color.hijau_utama)
                    ) {
                        IconButton(
                            onClick = onProfilClick,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = stringResource(R.string.profil_akun),
                                tint = colorResource(R.color.white)
                            )
                        }
                    }
                }
            }
        }

        if (kontenTambahan != null) {
            Spacer(modifier = Modifier.height(14.dp))
            kontenTambahan()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarGowesKuy(
    judul: String,
    canNavigateBack: Boolean = true,
    onNavigateBack: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column {
        TopAppBar(
            title = {
                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.teks_utama),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                if (canNavigateBack) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = colorResource(R.color.teks_utama)
                        )
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colorResource(R.color.header_gradasi_atas),
                titleContentColor = colorResource(R.color.teks_utama),
                navigationIconContentColor = colorResource(R.color.teks_utama),
                actionIconContentColor = colorResource(R.color.hijau_utama)
            )
        )
        HorizontalDivider(color = colorResource(R.color.garis_pembatas))
    }
}

@Composable
fun BadgeStatusGowesKuy(
    status: String,
    modifier: Modifier = Modifier
) {
    val statusTrim = status.trim()
    val warnaTeks: Color
    val warnaLatar: Color

    when {
        statusTrim.equals(StatusSepeda.TERSEDIA, ignoreCase = true) ||
                statusTrim.equals(StatusStasiun.BUKA, ignoreCase = true) -> {
            warnaTeks = colorResource(R.color.status_tersedia)
            warnaLatar = colorResource(R.color.hijau_muda)
        }
        statusTrim.equals(StatusPenyewaan.SELESAI, ignoreCase = true) ||
                statusTrim.equals(StatusLaporan.SELESAI, ignoreCase = true) -> {
            warnaTeks = colorResource(R.color.hijau_utama)
            warnaLatar = colorResource(R.color.hijau_muda)
        }
        statusTrim.equals(StatusSepeda.DIPINJAM, ignoreCase = true) ||
                statusTrim.equals(StatusPenyewaan.AKTIF, ignoreCase = true) -> {
            warnaTeks = colorResource(R.color.status_dipinjam)
            warnaLatar = colorResource(R.color.hijau_muda)
        }
        statusTrim.equals(StatusSepeda.DIPESAN, ignoreCase = true) ||
                statusTrim.equals(StatusPenyewaan.MENUNGGU_KONFIRMASI, ignoreCase = true) ||
                statusTrim.equals(StatusPenyewaan.MENUNGGU_PENGEMBALIAN, ignoreCase = true) ||
                statusTrim.equals(StatusLaporan.DITINDAKLANJUTI, ignoreCase = true) -> {
            warnaTeks = colorResource(R.color.status_dipesan)
            warnaLatar = colorResource(R.color.kuning_muda)
        }
        statusTrim.equals(StatusLaporan.BARU, ignoreCase = true) ||
                statusTrim.equals(StatusSepeda.PERBAIKAN, ignoreCase = true) ||
                statusTrim.equals(StatusPenyewaan.DIBATALKAN, ignoreCase = true) -> {
            warnaTeks = colorResource(R.color.status_perbaikan)
            warnaLatar = colorResource(R.color.merah_muda)
        }
        else -> {
            warnaTeks = colorResource(R.color.status_tutup)
            warnaLatar = colorResource(R.color.latar_permukaan_hangat)
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = warnaLatar,
        border = BorderStroke(1.dp, warnaTeks.copy(alpha = 0.25f))
    ) {
        Text(
            text = formatLabelStatus(status),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = warnaTeks,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun KolomPencarianGowesKuy(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.teks_petunjuk),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = colorResource(R.color.teks_sekunder)
            )
        },
        trailingIcon = {
            if (nilai.isNotEmpty()) {
                IconButton(onClick = { onNilaiBerubah("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus pencarian",
                        tint = colorResource(R.color.teks_sekunder)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colorResource(R.color.latar_kartu),
            unfocusedContainerColor = colorResource(R.color.latar_kartu),
            focusedBorderColor = colorResource(R.color.hijau_utama),
            unfocusedBorderColor = colorResource(R.color.garis_pembatas),
            focusedTextColor = colorResource(R.color.teks_utama),
            unfocusedTextColor = colorResource(R.color.teks_utama),
            cursorColor = colorResource(R.color.hijau_utama)
        )
    )
}

@Composable
fun BarisFilterChipGowesKuy(
    daftarOpsi: List<Pair<String?, String>>,
    nilaiTerpilih: String?,
    onPilih: (String?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(daftarOpsi, key = { it.first ?: "semua" }) { (nilai, label) ->
            val terpilih = if (nilaiTerpilih == null || nilai == null) {
                nilaiTerpilih == nilai
            } else {
                nilaiTerpilih.trim().equals(nilai.trim(), ignoreCase = true)
            }
            FilterChip(
                selected = terpilih,
                onClick = { onPilih(nilai) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (terpilih) FontWeight.SemiBold else FontWeight.Normal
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
}

@Composable
fun KartuStatistikRingkas(
    label: String,
    nilai: String,
    warnaAksen: Color,
    warnaLatarAksen: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = colorResource(R.color.latar_kartu),
        border = BorderStroke(1.dp, colorResource(R.color.garis_pembatas))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(warnaLatarAksen, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = nilai,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = warnaAksen
                )
            }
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
fun BottomNavMahasiswa(
    ruteSaatIni: String?,
    onNavigasi: (String) -> Unit
) {
    val daftarTab = listOf(
        ItemNavigasiBawah(
            route = DestinasiBerandaMahasiswa.route,
            label = "Stasiun",
            ikon = Icons.Rounded.DirectionsBike
        ),
        ItemNavigasiBawah(
            route = DestinasiRiwayatMahasiswa.route,
            label = "Riwayat",
            ikon = Icons.Rounded.History
        ),
        ItemNavigasiBawah(
            route = DestinasiLaporanMahasiswa.route,
            label = "Laporan",
            ikon = Icons.Rounded.ReportProblem
        )
    )
    BottomNavGowesKuy(
        daftarTab = daftarTab,
        ruteSaatIni = ruteSaatIni,
        onNavigasi = onNavigasi
    )
}

@Composable
fun BottomNavSatpam(
    ruteSaatIni: String?,
    onNavigasi: (String) -> Unit
) {
    val daftarTab = listOf(
        ItemNavigasiBawah(
            route = DestinasiArmadaSatpam.route,
            label = "Armada",
            ikon = Icons.Rounded.PedalBike
        ),
        ItemNavigasiBawah(
            route = DestinasiTransaksiSatpam.route,
            label = "Transaksi",
            ikon = Icons.Rounded.ReceiptLong
        ),
        ItemNavigasiBawah(
            route = DestinasiLaporanSatpam.route,
            label = "Laporan",
            ikon = Icons.Rounded.Assignment
        )
    )
    BottomNavGowesKuy(
        daftarTab = daftarTab,
        ruteSaatIni = ruteSaatIni,
        onNavigasi = onNavigasi
    )
}

@Composable
private fun BottomNavGowesKuy(
    daftarTab: List<ItemNavigasiBawah>,
    ruteSaatIni: String?,
    onNavigasi: (String) -> Unit
) {
    Column {
        HorizontalDivider(color = colorResource(R.color.garis_pembatas))
        NavigationBar(
            containerColor = colorResource(R.color.latar_kartu),
            tonalElevation = 0.dp
        ) {
            daftarTab.forEach { item ->
                val terpilih = ruteSaatIni == item.route
                NavigationBarItem(
                    selected = terpilih,
                    onClick = {
                        if (!terpilih) {
                            onNavigasi(item.route)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = item.ikon,
                            contentDescription = item.label
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (terpilih) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorResource(R.color.hijau_tua),
                        selectedTextColor = colorResource(R.color.hijau_tua),
                        indicatorColor = colorResource(R.color.hijau_muda),
                        unselectedIconColor = colorResource(R.color.teks_sekunder),
                        unselectedTextColor = colorResource(R.color.teks_sekunder)
                    )
                )
            }
        }
    }
}

@Composable
fun TampilanLoadingGowesKuy(
    pesan: String = stringResource(R.string.loading),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            color = colorResource(R.color.hijau_utama),
            trackColor = colorResource(R.color.hijau_muda)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.teks_sekunder),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TampilanErrorGowesKuy(
    pesan: String,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = colorResource(R.color.merah_muda),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = colorResource(R.color.merah_marun),
                    modifier = Modifier.size(34.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Terjadi Kendala",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.teks_utama),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.teks_sekunder),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(
            onClick = onCobaLagi,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.hijau_utama),
                contentColor = colorResource(R.color.white)
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.retry))
        }
    }
}

@Composable
fun TampilanKosongGowesKuy(
    judul: String,
    deskripsi: String,
    ikon: ImageVector = Icons.Rounded.Inbox,
    teksTombol: String? = null,
    onTombolClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = colorResource(R.color.latar_permukaan_hangat),
            modifier = Modifier.size(64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = colorResource(R.color.teks_sekunder),
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = judul,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.teks_utama),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = deskripsi,
            style = MaterialTheme.typography.bodyMedium,
            color = colorResource(R.color.teks_sekunder),
            textAlign = TextAlign.Center
        )
        if (!teksTombol.isNullOrBlank() && onTombolClick != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onTombolClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.hijau_utama),
                    contentColor = colorResource(R.color.white)
                )
            ) {
                Text(text = teksTombol)
            }
        }
    }
}

@Composable
fun DialogKonfirmasiGowesKuy(
    judul: String,
    pesan: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit,
    teksKonfirmasi: String = stringResource(R.string.yes),
    teksBatal: String = stringResource(R.string.no),
    isDestruktif: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onBatal,
        containerColor = colorResource(R.color.latar_kartu),
        titleContentColor = colorResource(R.color.teks_utama),
        textContentColor = colorResource(R.color.teks_sekunder),
        title = {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onKonfirmasi,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestruktif) {
                        colorResource(R.color.merah_marun)
                    } else {
                        colorResource(R.color.hijau_utama)
                    },
                    contentColor = colorResource(R.color.white)
                )
            ) {
                Text(text = teksKonfirmasi)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onBatal,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = colorResource(R.color.teks_sekunder)
                )
            ) {
                Text(text = teksBatal)
            }
        }
    )
}

@Composable
fun BannerErrorGowesKuy(
    pesan: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colorResource(R.color.merah_muda),
        border = BorderStroke(1.dp, colorResource(R.color.merah_marun).copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = colorResource(R.color.merah_marun),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.merah_tua)
            )
        }
    }
}

@Composable
fun warnaFieldGowesKuy(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = colorResource(R.color.latar_kartu),
    unfocusedContainerColor = colorResource(R.color.latar_kartu),
    focusedBorderColor = colorResource(R.color.hijau_utama),
    unfocusedBorderColor = colorResource(R.color.garis_pembatas),
    errorBorderColor = colorResource(R.color.merah_marun),
    focusedLabelColor = colorResource(R.color.hijau_utama),
    unfocusedLabelColor = colorResource(R.color.teks_sekunder),
    errorLabelColor = colorResource(R.color.merah_marun),
    focusedTextColor = colorResource(R.color.teks_utama),
    unfocusedTextColor = colorResource(R.color.teks_utama),
    cursorColor = colorResource(R.color.hijau_utama)
)

fun Modifier.tutupKeyboardSaatSentuhLuar(
    focusManager: FocusManager,
    keyboardController: SoftwareKeyboardController? = null
): Modifier = this.pointerInput(focusManager, keyboardController) {
    detectTapGestures(
        onTap = {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    )
}