package com.example.goweskuy.repositori

import android.app.Application
import android.content.Context
import com.example.goweskuy.apiservice.AuthInterceptor
import com.example.goweskuy.apiservice.ServiceApiGowesKuy
import com.example.goweskuy.local.BuktiSewaStorage
import com.example.goweskuy.local.SessionManager
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sessionManager: SessionManager
    val buktiSewaStorage: BuktiSewaStorage
    val repositoryGowesKuy: RepositoryGowesKuy
}

class DefaultContainerApp(
    private val context: Context
) : ContainerApp {

    private val baseUrl = "http://10.0.2.2/0174_API_GowesKuy/api/v1/"

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
        encodeDefaults = true
    }

    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    override val buktiSewaStorage: BuktiSewaStorage by lazy {
        BuktiSewaStorage(context)
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(sessionManager))
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(
            jsonConfig.asConverterFactory("application/json".toMediaType())
        )
        .client(klien)
        .build()

    private val retrofitService: ServiceApiGowesKuy by lazy {
        retrofit.create(ServiceApiGowesKuy::class.java)
    }

    override val repositoryGowesKuy: RepositoryGowesKuy by lazy {
        JaringanRepositoryGowesKuy(
            serviceApi = retrofitService,
            sessionManager = sessionManager,
            buktiSewaStorage = buktiSewaStorage,
            jsonConfig = jsonConfig
        )
    }
}

class AplikasiGowesKuy : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}