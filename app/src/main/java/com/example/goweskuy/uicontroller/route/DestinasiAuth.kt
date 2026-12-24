package com.example.goweskuy.uicontroller.route

import com.example.goweskuy.R

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.login_title
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.register_title
}

object DestinasiProfil : DestinasiNavigasi {
    override val route = "profil_akun"
    override val titleRes = R.string.profil_akun
}