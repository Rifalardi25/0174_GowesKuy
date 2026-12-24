package com.example.goweskuy.uicontroller.route

import com.example.goweskuy.R

object DestinasiArmadaSatpam : DestinasiNavigasi {
    override val route = "armada_satpam"
    override val titleRes = R.string.kelola_armada
}

object DestinasiTransaksiSatpam : DestinasiNavigasi {
    override val route = "transaksi_satpam"
    override val titleRes = R.string.kelola_transaksi
}

object DestinasiLaporanSatpam : DestinasiNavigasi {
    override val route = "laporan_satpam"
    override val titleRes = R.string.kelola_laporan
}

object DestinasiTambahStasiun : DestinasiNavigasi {
    override val route = "tambah_stasiun"
    override val titleRes = R.string.tambah_stasiun
}

object DestinasiEditStasiun : DestinasiNavigasi {
    override val route = "edit_stasiun"
    override val titleRes = R.string.edit_stasiun
    const val stasiunIdArg = "stasiunId"
    val routeWithArgs = "$route/{$stasiunIdArg}"
}

object DestinasiTambahSepeda : DestinasiNavigasi {
    override val route = "tambah_sepeda"
    override val titleRes = R.string.tambah_sepeda
}

object DestinasiEditSepeda : DestinasiNavigasi {
    override val route = "edit_sepeda"
    override val titleRes = R.string.edit_sepeda
    const val sepedaIdArg = "sepedaId"
    val routeWithArgs = "$route/{$sepedaIdArg}"
}