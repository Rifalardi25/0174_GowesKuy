package com.example.goweskuy.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.goweskuy.local.SessionManager
import com.example.goweskuy.repositori.AplikasiGowesKuy
import com.example.goweskuy.uicontroller.route.DestinasiArmadaSatpam
import com.example.goweskuy.uicontroller.route.DestinasiBerandaMahasiswa
import com.example.goweskuy.uicontroller.route.DestinasiBuatLaporan
import com.example.goweskuy.uicontroller.route.DestinasiDetailStasiun
import com.example.goweskuy.uicontroller.route.DestinasiEditSepeda
import com.example.goweskuy.uicontroller.route.DestinasiEditStasiun
import com.example.goweskuy.uicontroller.route.DestinasiLaporanMahasiswa
import com.example.goweskuy.uicontroller.route.DestinasiLaporanSatpam
import com.example.goweskuy.uicontroller.route.DestinasiLogin
import com.example.goweskuy.uicontroller.route.DestinasiProfil
import com.example.goweskuy.uicontroller.route.DestinasiRegister
import com.example.goweskuy.uicontroller.route.DestinasiRiwayatMahasiswa
import com.example.goweskuy.uicontroller.route.DestinasiTambahSepeda
import com.example.goweskuy.uicontroller.route.DestinasiTambahStasiun
import com.example.goweskuy.uicontroller.route.DestinasiTransaksiSatpam
import com.example.goweskuy.view.HalamanArmadaSatpam
import com.example.goweskuy.view.HalamanBerandaMahasiswa
import com.example.goweskuy.view.HalamanBuatLaporan
import com.example.goweskuy.view.HalamanDetailStasiun
import com.example.goweskuy.view.HalamanFormSepeda
import com.example.goweskuy.view.HalamanFormStasiun
import com.example.goweskuy.view.HalamanLaporanMahasiswa
import com.example.goweskuy.view.HalamanLaporanSatpam
import com.example.goweskuy.view.HalamanLogin
import com.example.goweskuy.view.HalamanProfil
import com.example.goweskuy.view.HalamanRegister
import com.example.goweskuy.view.HalamanRiwayatMahasiswa
import com.example.goweskuy.view.HalamanTransaksiSatpam

@Composable
fun GowesKuyApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val sessionManager = remember(context) {
        (context.applicationContext as AplikasiGowesKuy).container.sessionManager
    }
    val startDestination = remember(sessionManager) {
        tentukanRuteAwal(sessionManager)
    }

    HostNavigasi(
        navController = navController,
        startDestination = startDestination,
        sessionManager = sessionManager,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    sessionManager: SessionManager,
    modifier: Modifier = Modifier
) {
    val navigasiKeBerandaPeran: (String) -> Unit = { peran ->
        val ruteTujuan = tujuanBerandaPeran(peran) ?: DestinasiLogin.route
        navController.navigate(ruteTujuan) {
            popUpTo(navController.graph.id) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    val kembaliKeLogin: (Boolean) -> Unit = { hapusSesiLokal ->
        if (hapusSesiLokal) {
            sessionManager.hapusSesi()
        }
        navController.navigate(DestinasiLogin.route) {
            popUpTo(navController.graph.id) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    val pindahTabUtama: (String, String) -> Unit = { ruteTujuan, ruteAkarPeran ->
        if (navController.currentDestination?.route != ruteTujuan) {
            navController.navigate(ruteTujuan) {
                popUpTo(ruteAkarPeran) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val bukaProfil: () -> Unit = {
        navController.navigate(DestinasiProfil.route) {
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginSukses = { peran ->
                    navigasiKeBerandaPeran(peran)
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegisterSukses = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.navigateUp()
                }
            )
        }

        composable(DestinasiProfil.route) {
            HalamanProfil(
                onNavigateBack = {
                    navController.navigateUp()
                },
                onLogoutSukses = {
                    kembaliKeLogin(false)
                }
            )
        }

        composable(DestinasiBerandaMahasiswa.route) {
            HalamanBerandaMahasiswa(
                onStasiunClick = { stasiunId ->
                    navController.navigate("${DestinasiDetailStasiun.route}/$stasiunId") {
                        launchSingleTop = true
                    }
                },
                onNavigateTab = { ruteTujuan ->
                    pindahTabUtama(ruteTujuan, DestinasiBerandaMahasiswa.route)
                },
                onProfilClick = bukaProfil,
                onLihatSewaAktif = {
                    pindahTabUtama(
                        DestinasiRiwayatMahasiswa.route,
                        DestinasiBerandaMahasiswa.route
                    )
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(
            route = DestinasiDetailStasiun.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailStasiun.stasiunIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            HalamanDetailStasiun(
                onNavigateBack = {
                    navController.navigateUp()
                },
                onPesanSukses = {
                    pindahTabUtama(
                        DestinasiRiwayatMahasiswa.route,
                        DestinasiBerandaMahasiswa.route
                    )
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(DestinasiRiwayatMahasiswa.route) {
            HalamanRiwayatMahasiswa(
                onNavigateTab = { ruteTujuan ->
                    pindahTabUtama(ruteTujuan, DestinasiBerandaMahasiswa.route)
                },
                onProfilClick = bukaProfil,
                onCariStasiunClick = {
                    pindahTabUtama(
                        DestinasiBerandaMahasiswa.route,
                        DestinasiBerandaMahasiswa.route
                    )
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(DestinasiLaporanMahasiswa.route) {
            HalamanLaporanMahasiswa(
                onNavigateTab = { ruteTujuan ->
                    pindahTabUtama(ruteTujuan, DestinasiBerandaMahasiswa.route)
                },
                onProfilClick = bukaProfil,
                onBuatLaporanClick = {
                    navController.navigate(DestinasiBuatLaporan.route) {
                        launchSingleTop = true
                    }
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(DestinasiBuatLaporan.route) {
            HalamanBuatLaporan(
                onNavigateBack = {
                    navController.navigateUp()
                },
                onLaporanTerkirim = {
                    navController.popBackStack()
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(DestinasiArmadaSatpam.route) {
            HalamanArmadaSatpam(
                onNavigateTab = { ruteTujuan ->
                    pindahTabUtama(ruteTujuan, DestinasiArmadaSatpam.route)
                },
                onProfilClick = bukaProfil,
                onTambahStasiunClick = {
                    navController.navigate(DestinasiTambahStasiun.route) {
                        launchSingleTop = true
                    }
                },
                onEditStasiunClick = { stasiunId ->
                    navController.navigate("${DestinasiEditStasiun.route}/$stasiunId") {
                        launchSingleTop = true
                    }
                },
                onTambahSepedaClick = {
                    navController.navigate(DestinasiTambahSepeda.route) {
                        launchSingleTop = true
                    }
                },
                onEditSepedaClick = { sepedaId ->
                    navController.navigate("${DestinasiEditSepeda.route}/$sepedaId") {
                        launchSingleTop = true
                    }
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(DestinasiTambahStasiun.route) {
            HalamanFormStasiun(
                onNavigateBack = {
                    navController.navigateUp()
                },
                onSimpanSukses = {
                    navController.popBackStack()
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(
            route = DestinasiEditStasiun.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEditStasiun.stasiunIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            HalamanFormStasiun(
                onNavigateBack = {
                    navController.navigateUp()
                },
                onSimpanSukses = {
                    navController.popBackStack()
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(DestinasiTambahSepeda.route) {
            HalamanFormSepeda(
                onNavigateBack = {
                    navController.navigateUp()
                },
                onSimpanSukses = {
                    navController.popBackStack()
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(
            route = DestinasiEditSepeda.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEditSepeda.sepedaIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            HalamanFormSepeda(
                onNavigateBack = {
                    navController.navigateUp()
                },
                onSimpanSukses = {
                    navController.popBackStack()
                },
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(DestinasiTransaksiSatpam.route) {
            HalamanTransaksiSatpam(
                onNavigateTab = { ruteTujuan ->
                    pindahTabUtama(ruteTujuan, DestinasiArmadaSatpam.route)
                },
                onProfilClick = bukaProfil,
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }

        composable(DestinasiLaporanSatpam.route) {
            HalamanLaporanSatpam(
                onNavigateTab = { ruteTujuan ->
                    pindahTabUtama(ruteTujuan, DestinasiArmadaSatpam.route)
                },
                onProfilClick = bukaProfil,
                onSesiBerakhir = {
                    kembaliKeLogin(true)
                }
            )
        }
    }
}

private fun tentukanRuteAwal(sessionManager: SessionManager): String {
    if (!sessionManager.isLoggedIn()) return DestinasiLogin.route
    return tujuanBerandaPeran(sessionManager.getPeran()) ?: DestinasiLogin.route
}

private fun tujuanBerandaPeran(peran: String): String? {
    return when (peran.trim().lowercase()) {
        "satpam" -> DestinasiArmadaSatpam.route
        "mahasiswa" -> DestinasiBerandaMahasiswa.route
        else -> null
    }
}