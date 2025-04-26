package com.arafinsandbox.e_presensikotasolok.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object RetrofitInstance {
    private const val API_LIVE_BASE_URL = "https://eattend-thesis.site/api/"
    private const val API_DEV_REAL_DEVICE_BASE_URL = "http://192.168.1.15:8000/api/" // real device - ipv4
//    private const val API_DEV_REAL_DEVICE_BASE_URL = "https://wheat-crocodile-697838.hostingersite.com/api/" // real api

//    private const val API_DEV_EMULATOR_BASE_URL = "http://10.0.2.2:8000/api/" // emulator
//    private const val BASE_URL = BuildConfig.BASE_URL


    private val client: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(API_DEV_REAL_DEVICE_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
