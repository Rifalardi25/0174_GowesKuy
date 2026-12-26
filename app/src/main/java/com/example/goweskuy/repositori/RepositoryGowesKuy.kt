package com.example.goweskuy.repositori

import com.example.goweskuy.apiservice.ServiceApiGowesKuy
import com.example.goweskuy.local.BuktiSewaStorage
import com.example.goweskuy.local.SessionManager
import com.example.goweskuy.modeldata.DataLaporan
import com.example.goweskuy.modeldata.DataPengguna
import com.example.goweskuy.modeldata.DataPenyewaan
import com.example.goweskuy.modeldata.DataSepeda
import com.example.goweskuy.modeldata.DataStasiun
import com.example.goweskuy.modeldata.ErrorResponse
import com.example.goweskuy.modeldata.RequestAjukanKembali
import com.example.goweskuy.modeldata.RequestLaporan
import com.example.goweskuy.modeldata.RequestLogin
import com.example.goweskuy.modeldata.RequestPesanSepeda
import com.example.goweskuy.modeldata.RequestRefreshToken
import com.example.goweskuy.modeldata.RequestRegister
import com.example.goweskuy.modeldata.RequestSelesaiSewa
import com.example.goweskuy.modeldata.RequestSepeda
import com.example.goweskuy.modeldata.RequestStasiun
import com.example.goweskuy.modeldata.RequestStatusLaporan
import com.example.goweskuy.modeldata.RequestStatusSepeda
import com.example.goweskuy.modeldata.StatusPenyewaan
import com.example.goweskuy.modeldata.StatusSepeda
import com.example.goweskuy.modeldata.formatDurasi
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

interface RepositoryGowesKuy {
    // Pengelolaan sesi lokal
    fun isSudahLogin(): Boolean
    fun getPenggunaId(): Int
    fun getNim(): String
    fun getNamaLengkap(): String
    fun getPeran(): String

    // Pengelolaan bukti sewa luring (.txt)
    fun cekBuktiSewaAda(penyewaanId: Int): Boolean
    fun simpanBuktiSewa(penyewaan: DataPenyewaan): Boolean
    fun bacaBuktiSewa(penyewaanId: Int): String?

    // Autentikasi
    suspend fun login(nim: String, kataSandi: String): HasilApi<DataPengguna>
    suspend fun register(nim: String, namaLengkap: String, kataSandi: String): HasilApi<String>
    suspend fun logout()

    // Stasiun
    suspend fun getSemuaStasiun(
        search: String? = null,
        status: String? = null
    ): HasilApi<List<DataStasiun>>
    suspend fun getSatuStasiun(id: Int): HasilApi<DataStasiun>
    suspend fun tambahStasiun(request: RequestStasiun): HasilApi<DataStasiun>
    suspend fun editStasiun(id: Int, request: RequestStasiun): HasilApi<DataStasiun>
    suspend fun hapusStasiun(id: Int): HasilApi<String>

    // Sepeda
    suspend fun getSemuaSepeda(
        stasiunId: Int? = null,
        status: String? = null,
        search: String? = null
    ): HasilApi<List<DataSepeda>>
    suspend fun getSatuSepeda(id: Int): HasilApi<DataSepeda>
    suspend fun tambahSepeda(request: RequestSepeda): HasilApi<DataSepeda>
    suspend fun editSepeda(id: Int, request: RequestSepeda): HasilApi<DataSepeda>
    suspend fun ubahStatusSepeda(id: Int, request: RequestStatusSepeda): HasilApi<DataSepeda>
    suspend fun hapusSepeda(id: Int): HasilApi<String>

    // Penyewaan
    suspend fun getSemuaPenyewaan(
        status: String? = null,
        search: String? = null
    ): HasilApi<List<DataPenyewaan>>
    suspend fun getPenyewaanSaya(status: String? = null): HasilApi<List<DataPenyewaan>>
    suspend fun getSatuPenyewaan(id: Int): HasilApi<DataPenyewaan>
    suspend fun pesanSepeda(sepedaId: Int): HasilApi<DataPenyewaan>
    suspend fun batalkanPesanan(id: Int): HasilApi<DataPenyewaan>
    suspend fun tolakPesanan(id: Int): HasilApi<DataPenyewaan>
    suspend fun konfirmasiPengambilan(id: Int): HasilApi<DataPenyewaan>
    suspend fun ajukanPengembalian(id: Int, stasiunTujuanId: Int): HasilApi<DataPenyewaan>
    suspend fun selesaikanPenyewaan(
        id: Int,
        stasiunTujuanId: Int? = null,
        kondisiSepeda: String = StatusSepeda.TERSEDIA
    ): HasilApi<DataPenyewaan>

    // Laporan
    suspend fun getSemuaLaporan(
        status: String? = null,
        search: String? = null
    ): HasilApi<List<DataLaporan>>
    suspend fun getLaporanSaya(status: String? = null): HasilApi<List<DataLaporan>>
    suspend fun getSatuLaporan(id: Int): HasilApi<DataLaporan>
    suspend fun buatLaporan(request: RequestLaporan): HasilApi<DataLaporan>
    suspend fun ubahStatusLaporan(
        id: Int,
        statusLaporan: String,
        statusSepeda: String? = null
    ): HasilApi<DataLaporan>
}

class JaringanRepositoryGowesKuy(
    private val serviceApi: ServiceApiGowesKuy,
    private val sessionManager: SessionManager,
    private val buktiSewaStorage: BuktiSewaStorage,
    private val jsonConfig: Json
) : RepositoryGowesKuy {

    override fun isSudahLogin(): Boolean = sessionManager.isLoggedIn()

    override fun getPenggunaId(): Int = sessionManager.getPenggunaId()

    override fun getNim(): String = sessionManager.getNim()

    override fun getNamaLengkap(): String =
        sessionManager.getNamaLengkap().ifBlank { "Pengguna" }

    override fun getPeran(): String = sessionManager.getPeran()

    override fun cekBuktiSewaAda(penyewaanId: Int): Boolean =
        buktiSewaStorage.cekBerkasAda(penyewaanId)

    override fun simpanBuktiSewa(penyewaan: DataPenyewaan): Boolean {
        if (penyewaan.statusPenyewaan != StatusPenyewaan.SELESAI) {
            return false
        }
        return try {
            buktiSewaStorage.simpanBuktiSewa(
                penyewaanId = penyewaan.penyewaanId,
                nim = penyewaan.nim ?: sessionManager.getNim(),
                namaLengkap = penyewaan.namaLengkap ?: sessionManager.getNamaLengkap(),
                kodeSepeda = penyewaan.kodeSepeda ?: "-",
                stasiunAsal = penyewaan.namaStasiunAsal ?: "-",
                stasiunTujuan = penyewaan.namaStasiunTujuan ?: "-",
                waktuMulai = penyewaan.waktuMulai,
                waktuSelesai = penyewaan.waktuSelesai,
                durasi = penyewaan.formatDurasi(),
                statusPenyewaan = penyewaan.statusPenyewaan
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun bacaBuktiSewa(penyewaanId: Int): String? =
        buktiSewaStorage.bacaBuktiSewa(penyewaanId)

    override suspend fun login(nim: String, kataSandi: String): HasilApi<DataPengguna> {
        return eksekusiAman {
            val response = serviceApi.login(RequestLogin(nim.trim(), kataSandi))
            val body = response.body()
            val pengguna = body?.pengguna
            if (response.isSuccessful && body != null && pengguna != null && body.accessToken.isNotBlank()) {
                sessionManager.simpanSesi(
                    accessToken = body.accessToken,
                    refreshToken = body.refreshToken,
                    penggunaId = pengguna.penggunaId,
                    nim = pengguna.nim,
                    namaLengkap = pengguna.namaLengkap,
                    peran = pengguna.peran
                )
                HasilApi.Sukses(pengguna, body.message)
            } else {
                val pesan = body?.message?.takeIf { response.isSuccessful && it.isNotBlank() }
                    ?: ambilPesanError(response)
                HasilApi.Gagal(pesan)
            }
        }
    }

    override suspend fun register(
        nim: String,
        namaLengkap: String,
        kataSandi: String
    ): HasilApi<String> {
        return eksekusiAman {
            val response = serviceApi.register(
                RequestRegister(
                    nim = nim.trim(),
                    namaLengkap = namaLengkap.trim(),
                    kataSandi = kataSandi
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                HasilApi.Sukses(body.message, body.message)
            } else {
                HasilApi.Gagal(ambilPesanError(response))
            }
        }
    }

    override suspend fun logout() {
        val refreshToken = sessionManager.getRefreshToken()
        try {
            if (!refreshToken.isNullOrBlank()) {
                serviceApi.logout(RequestRefreshToken(refreshToken))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        } finally {
            sessionManager.hapusSesi()
        }
    }

    override suspend fun getSemuaStasiun(
        search: String?,
        status: String?
    ): HasilApi<List<DataStasiun>> {
        val kataKunci = search?.trim()?.ifBlank { null }
        val filterStatus = status?.trim()?.ifBlank { null }
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getSemuaStasiun(kataKunci, filterStatus) },
            prosesSukses = { body -> HasilApi.Sukses(body.data, body.message) }
        )
    }

    override suspend fun getSatuStasiun(id: Int): HasilApi<DataStasiun> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getSatuStasiun(id) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Data stasiun tidak ditemukan." })
                }
            }
        )
    }

    override suspend fun tambahStasiun(request: RequestStasiun): HasilApi<DataStasiun> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.tambahStasiun(request) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal menambahkan data stasiun." })
                }
            }
        )
    }

    override suspend fun editStasiun(id: Int, request: RequestStasiun): HasilApi<DataStasiun> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.editStasiun(id, request) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal memperbarui data stasiun." })
                }
            }
        )
    }

    override suspend fun hapusStasiun(id: Int): HasilApi<String> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.hapusStasiun(id) },
            prosesSukses = { body -> HasilApi.Sukses(body.message, body.message) }
        )
    }

    override suspend fun getSemuaSepeda(
        stasiunId: Int?,
        status: String?,
        search: String?
    ): HasilApi<List<DataSepeda>> {
        val filterStatus = status?.trim()?.ifBlank { null }
        val kataKunci = search?.trim()?.ifBlank { null }
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getSemuaSepeda(stasiunId, filterStatus, kataKunci) },
            prosesSukses = { body -> HasilApi.Sukses(body.data, body.message) }
        )
    }

    override suspend fun getSatuSepeda(id: Int): HasilApi<DataSepeda> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getSatuSepeda(id) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Data sepeda tidak ditemukan." })
                }
            }
        )
    }

    override suspend fun tambahSepeda(request: RequestSepeda): HasilApi<DataSepeda> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.tambahSepeda(request) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal menambahkan data sepeda." })
                }
            }
        )
    }

    override suspend fun editSepeda(id: Int, request: RequestSepeda): HasilApi<DataSepeda> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.editSepeda(id, request) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal memperbarui data sepeda." })
                }
            }
        )
    }

    override suspend fun ubahStatusSepeda(
        id: Int,
        request: RequestStatusSepeda
    ): HasilApi<DataSepeda> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.ubahStatusSepeda(id, request) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal mengubah status sepeda." })
                }
            }
        )
    }

    override suspend fun hapusSepeda(id: Int): HasilApi<String> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.hapusSepeda(id) },
            prosesSukses = { body -> HasilApi.Sukses(body.message, body.message) }
        )
    }

    override suspend fun getSemuaPenyewaan(
        status: String?,
        search: String?
    ): HasilApi<List<DataPenyewaan>> {
        val filterStatus = status?.trim()?.ifBlank { null }
        val kataKunci = search?.trim()?.ifBlank { null }
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getSemuaPenyewaan(filterStatus, kataKunci) },
            prosesSukses = { body -> HasilApi.Sukses(body.data, body.message) }
        )
    }

    override suspend fun getPenyewaanSaya(status: String?): HasilApi<List<DataPenyewaan>> {
        val filterStatus = status?.trim()?.ifBlank { null }
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getPenyewaanSaya(filterStatus) },
            prosesSukses = { body -> HasilApi.Sukses(body.data, body.message) }
        )
    }

    override suspend fun getSatuPenyewaan(id: Int): HasilApi<DataPenyewaan> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getSatuPenyewaan(id) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Data penyewaan tidak ditemukan." })
                }
            }
        )
    }

    override suspend fun pesanSepeda(sepedaId: Int): HasilApi<DataPenyewaan> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.pesanSepeda(RequestPesanSepeda(sepedaId)) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal memesan sepeda." })
                }
            }
        )
    }

    override suspend fun batalkanPesanan(id: Int): HasilApi<DataPenyewaan> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.batalkanPesanan(id) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal membatalkan pesanan." })
                }
            }
        )
    }

    override suspend fun tolakPesanan(id: Int): HasilApi<DataPenyewaan> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.tolakPesanan(id) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal menolak pengajuan peminjaman." })
                }
            }
        )
    }

    override suspend fun konfirmasiPengambilan(id: Int): HasilApi<DataPenyewaan> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.konfirmasiPengambilan(id) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal mengonfirmasi pengambilan sepeda." })
                }
            }
        )
    }

    override suspend fun ajukanPengembalian(
        id: Int,
        stasiunTujuanId: Int
    ): HasilApi<DataPenyewaan> {
        return eksekusiTerautentikasi(
            panggilApi = {
                serviceApi.ajukanPengembalian(id, RequestAjukanKembali(stasiunTujuanId))
            },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal mengajukan pengembalian sepeda." })
                }
            }
        )
    }

    override suspend fun selesaikanPenyewaan(
        id: Int,
        stasiunTujuanId: Int?,
        kondisiSepeda: String
    ): HasilApi<DataPenyewaan> {
        return eksekusiTerautentikasi(
            panggilApi = {
                serviceApi.selesaikanPenyewaan(
                    id,
                    RequestSelesaiSewa(
                        stasiunTujuanId = stasiunTujuanId?.takeIf { it > 0 },
                        kondisiSepeda = kondisiSepeda
                    )
                )
            },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal menyelesaikan penyewaan." })
                }
            }
        )
    }

    override suspend fun getSemuaLaporan(
        status: String?,
        search: String?
    ): HasilApi<List<DataLaporan>> {
        val filterStatus = status?.trim()?.ifBlank { null }
        val kataKunci = search?.trim()?.ifBlank { null }
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getSemuaLaporan(filterStatus, kataKunci) },
            prosesSukses = { body -> HasilApi.Sukses(body.data, body.message) }
        )
    }

    override suspend fun getLaporanSaya(status: String?): HasilApi<List<DataLaporan>> {
        val filterStatus = status?.trim()?.ifBlank { null }
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getLaporanSaya(filterStatus) },
            prosesSukses = { body -> HasilApi.Sukses(body.data, body.message) }
        )
    }

    override suspend fun getSatuLaporan(id: Int): HasilApi<DataLaporan> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.getSatuLaporan(id) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Data laporan tidak ditemukan." })
                }
            }
        )
    }

    override suspend fun buatLaporan(request: RequestLaporan): HasilApi<DataLaporan> {
        return eksekusiTerautentikasi(
            panggilApi = { serviceApi.buatLaporan(request) },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal mengirim laporan kendala." })
                }
            }
        )
    }

    override suspend fun ubahStatusLaporan(
        id: Int,
        statusLaporan: String,
        statusSepeda: String?
    ): HasilApi<DataLaporan> {
        return eksekusiTerautentikasi(
            panggilApi = {
                serviceApi.ubahStatusLaporan(
                    id,
                    RequestStatusLaporan(
                        statusLaporan = statusLaporan,
                        statusSepeda = statusSepeda
                    )
                )
            },
            prosesSukses = { body ->
                val data = body.data
                if (data != null) {
                    HasilApi.Sukses(data, body.message)
                } else {
                    HasilApi.Gagal(body.message.ifBlank { "Gagal memperbarui status laporan." })
                }
            }
        )
    }

    private suspend fun <T, R> eksekusiTerautentikasi(
        panggilApi: suspend () -> Response<T>,
        prosesSukses: (T) -> HasilApi<R>
    ): HasilApi<R> {
        return eksekusiAman {
            var response = panggilApi()
            if (response.code() == 401 && cobaRefreshToken()) {
                response = panggilApi()
            }
            val body = response.body()
            if (response.isSuccessful && body != null) {
                prosesSukses(body)
            } else {
                buatHasilGagal(response, cekSesiBerakhir = true)
            }
        }
    }

    private suspend fun cobaRefreshToken(): Boolean {
        val refreshToken = sessionManager.getRefreshToken()
        if (refreshToken.isNullOrBlank()) return false

        return try {
            val response = serviceApi.refreshToken(RequestRefreshToken(refreshToken))
            val body = response.body()
            if (response.isSuccessful && body != null && body.accessToken.isNotBlank()) {
                sessionManager.updateAccessToken(body.accessToken)
                true
            } else {
                false
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun <T> eksekusiAman(
        aksi: suspend () -> HasilApi<T>
    ): HasilApi<T> {
        return try {
            aksi()
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            HasilApi.Gagal("Tidak dapat terhubung ke server. Pastikan koneksi dan server berjalan.")
        } catch (e: Exception) {
            HasilApi.Gagal(e.localizedMessage ?: "Terjadi kesalahan tidak terduga.")
        }
    }

    private fun buatHasilGagal(response: Response<*>, cekSesiBerakhir: Boolean): HasilApi.Gagal {
        val sesiHabis = cekSesiBerakhir && response.code() == 401
        if (sesiHabis) {
            sessionManager.hapusSesi()
        }
        return HasilApi.Gagal(
            pesan = ambilPesanError(response),
            isSesiBerakhir = sesiHabis
        )
    }

    private fun ambilPesanError(response: Response<*>): String {
        val rawError = response.errorBody()?.string()
        if (!rawError.isNullOrBlank()) {
            try {
                val parsed = jsonConfig.decodeFromString<ErrorResponse>(rawError)
                if (!parsed.message.isNullOrBlank()) {
                    return parsed.message
                }
                val pesanValidasi = parsed.errors?.firstOrNull()?.msg
                if (!pesanValidasi.isNullOrBlank()) {
                    return pesanValidasi
                }
            } catch (_: Exception) {
            }
        }
        return "Permintaan gagal (Kode HTTP ${response.code()})"
    }
}