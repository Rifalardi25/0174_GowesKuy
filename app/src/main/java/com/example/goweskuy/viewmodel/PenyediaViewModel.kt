package com.example.goweskuy.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.goweskuy.repositori.AplikasiGowesKuy

object PenyediaViewModel {
    val Factory = viewModelFactory {
        // Autentikasi dan Profil
        initializer {
            AuthViewModel(
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }

        // Fitur Mahasiswa
        initializer {
            BerandaMahasiswaViewModel(
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
        initializer {
            DetailStasiunViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
        initializer {
            RiwayatMahasiswaViewModel(
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
        initializer {
            LaporanMahasiswaViewModel(
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
        initializer {
            BuatLaporanViewModel(
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }

        // Fitur Satpam
        initializer {
            ArmadaSatpamViewModel(
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
        initializer {
            FormStasiunViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
        initializer {
            FormSepedaViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
        initializer {
            TransaksiSatpamViewModel(
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
        initializer {
            LaporanSatpamViewModel(
                repositoryGowesKuy = aplikasiGowesKuy().container.repositoryGowesKuy
            )
        }
    }
}

fun CreationExtras.aplikasiGowesKuy(): AplikasiGowesKuy =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiGowesKuy)