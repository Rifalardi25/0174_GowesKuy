package com.example.goweskuy.repositori

sealed class HasilApi<out T> {
    data class Sukses<T>(
        val data: T,
        val pesan: String = ""
    ) : HasilApi<T>()

    data class Gagal(
        val pesan: String,
        val isSesiBerakhir: Boolean = false
    ) : HasilApi<Nothing>()
}