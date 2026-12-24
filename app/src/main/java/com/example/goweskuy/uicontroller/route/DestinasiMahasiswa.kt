package com.example.goweskuy.uicontroller.route

import com.example.goweskuy.R

object DestinasiBerandaMahasiswa : DestinasiNavigasi {
    override val route = "beranda_mahasiswa"
    override val titleRes = R.string.beranda_mahasiswa
}

object DestinasiDetailStasiun : DestinasiNavigasi {
    override val route = "detail_stasiun"
    override val titleRes = R.string.detail_stasiun
    const val stasiunIdArg = "stasiunId"
    val routeWithArgs = "$route/{$stasiunIdArg}"
}

object DestinasiRiwayatMahasiswa : DestinasiNavigasi {
    override val route = "riwayat_mahasiswa"
    override val titleRes = R.string.riwayat_transaksi
}

object DestinasiLaporanMahasiswa : DestinasiNavigasi {
    override val route = "laporan_mahasiswa"
    override val titleRes = R.string.lapor_kendala
}

object DestinasiBuatLaporan : DestinasiNavigasi {
    override val route = "buat_laporan"
    override val titleRes = R.string.buat_laporan
}