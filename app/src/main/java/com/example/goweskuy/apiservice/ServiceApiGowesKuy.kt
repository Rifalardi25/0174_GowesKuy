package com.example.goweskuy.apiservice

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
import com.example.goweskuy.modeldata.ResponseListLaporan
import com.example.goweskuy.modeldata.ResponseListPenyewaan
import com.example.goweskuy.modeldata.ResponseListSepeda
import com.example.goweskuy.modeldata.ResponseListStasiun
import com.example.goweskuy.modeldata.ResponseLogin
import com.example.goweskuy.modeldata.ResponsePesan
import com.example.goweskuy.modeldata.ResponseRefreshToken
import com.example.goweskuy.modeldata.ResponseRegister
import com.example.goweskuy.modeldata.ResponseSingleLaporan
import com.example.goweskuy.modeldata.ResponseSinglePenyewaan
import com.example.goweskuy.modeldata.ResponseSingleSepeda
import com.example.goweskuy.modeldata.ResponseSingleStasiun
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiGowesKuy {

    // Autentikasi dan manajemen token JWT
    @POST("auth/register")
    suspend fun register(@Body request: RequestRegister): Response<ResponseRegister>

    @POST("auth/login")
    suspend fun login(@Body request: RequestLogin): Response<ResponseLogin>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RequestRefreshToken): Response<ResponseRefreshToken>

    @POST("auth/logout")
    suspend fun logout(@Body request: RequestRefreshToken): Response<ResponsePesan>

    // Manajemen dan informasi stasiun sepeda
    @GET("stasiun")
    suspend fun getSemuaStasiun(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ResponseListStasiun>

    @GET("stasiun/{id}")
    suspend fun getSatuStasiun(@Path("id") id: Int): Response<ResponseSingleStasiun>

    @POST("stasiun")
    suspend fun tambahStasiun(@Body request: RequestStasiun): Response<ResponseSingleStasiun>

    @PUT("stasiun/{id}")
    suspend fun editStasiun(
        @Path("id") id: Int,
        @Body request: RequestStasiun
    ): Response<ResponseSingleStasiun>

    @DELETE("stasiun/{id}")
    suspend fun hapusStasiun(@Path("id") id: Int): Response<ResponsePesan>

    // Manajemen dan informasi armada sepeda
    @GET("sepeda")
    suspend fun getSemuaSepeda(
        @Query("stasiun_id") stasiunId: Int? = null,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ResponseListSepeda>

    @GET("sepeda/{id}")
    suspend fun getSatuSepeda(@Path("id") id: Int): Response<ResponseSingleSepeda>

    @POST("sepeda")
    suspend fun tambahSepeda(@Body request: RequestSepeda): Response<ResponseSingleSepeda>

    @PUT("sepeda/{id}")
    suspend fun editSepeda(
        @Path("id") id: Int,
        @Body request: RequestSepeda
    ): Response<ResponseSingleSepeda>

    @PATCH("sepeda/{id}/status")
    suspend fun ubahStatusSepeda(
        @Path("id") id: Int,
        @Body request: RequestStatusSepeda
    ): Response<ResponseSingleSepeda>

    @DELETE("sepeda/{id}")
    suspend fun hapusSepeda(@Path("id") id: Int): Response<ResponsePesan>

    // Transaksi pemesanan, peminjaman aktif, dan pengembalian sepeda
    @GET("penyewaan")
    suspend fun getSemuaPenyewaan(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ResponseListPenyewaan>

    @GET("penyewaan/saya")
    suspend fun getPenyewaanSaya(
        @Query("status") status: String? = null
    ): Response<ResponseListPenyewaan>

    @GET("penyewaan/{id}")
    suspend fun getSatuPenyewaan(@Path("id") id: Int): Response<ResponseSinglePenyewaan>

    @POST("penyewaan")
    suspend fun pesanSepeda(@Body request: RequestPesanSepeda): Response<ResponseSinglePenyewaan>

    @PATCH("penyewaan/{id}/batal")
    suspend fun batalkanPesanan(@Path("id") id: Int): Response<ResponseSinglePenyewaan>

    @PATCH("penyewaan/{id}/tolak")
    suspend fun tolakPesanan(@Path("id") id: Int): Response<ResponseSinglePenyewaan>

    @PATCH("penyewaan/{id}/konfirmasi-ambil")
    suspend fun konfirmasiPengambilan(@Path("id") id: Int): Response<ResponseSinglePenyewaan>

    @PATCH("penyewaan/{id}/ajukan-kembali")
    suspend fun ajukanPengembalian(
        @Path("id") id: Int,
        @Body request: RequestAjukanKembali
    ): Response<ResponseSinglePenyewaan>

    @PATCH("penyewaan/{id}/selesai")
    suspend fun selesaikanPenyewaan(
        @Path("id") id: Int,
        @Body request: RequestSelesaiSewa
    ): Response<ResponseSinglePenyewaan>

    // Pelaporan dan penanganan kendala sepeda
    @GET("laporan")
    suspend fun getSemuaLaporan(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ResponseListLaporan>

    @GET("laporan/saya")
    suspend fun getLaporanSaya(
        @Query("status") status: String? = null
    ): Response<ResponseListLaporan>

    @GET("laporan/{id}")
    suspend fun getSatuLaporan(@Path("id") id: Int): Response<ResponseSingleLaporan>

    @POST("laporan")
    suspend fun buatLaporan(@Body request: RequestLaporan): Response<ResponseSingleLaporan>

    @PATCH("laporan/{id}/status")
    suspend fun ubahStatusLaporan(
        @Path("id") id: Int,
        @Body request: RequestStatusLaporan
    ): Response<ResponseSingleLaporan>
}