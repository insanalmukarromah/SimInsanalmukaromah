package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface EquranApiService {
    @GET("api/v2/surat")
    suspend fun getAllSurahs(): EquranListResponse

    @GET("api/v2/surat/{nomor}")
    suspend fun getSurahDetail(@Path("nomor") nomor: Int): EquranDetailResponse
}

interface MyQuranPrayerApiService {
    @GET("v2/sholat/kota/semua")
    suspend fun getAllCities(): PrayerCitiesResponse

    @GET("v2/sholat/kota/cari/{keyword}")
    suspend fun searchCities(@Path("keyword") keyword: String): PrayerCitiesResponse

    @GET("v2/sholat/jadwal/{kotaId}/{year}/{month}/{day}")
    suspend fun getDailySchedule(
        @Path("kotaId") kotaId: String,
        @Path("year") year: String,
        @Path("month") month: String,
        @Path("day") day: String
    ): PrayerScheduleResponse
}

object KemenagNetworkClient {
    private const val EQURAN_BASE_URL = "https://equran.id/"
    private const val MYQURAN_BASE_URL = "https://api.myquran.com/"

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    val equranApi: EquranApiService by lazy {
        Retrofit.Builder()
            .baseUrl(EQURAN_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(EquranApiService::class.java)
    }

    val prayerApi: MyQuranPrayerApiService by lazy {
        Retrofit.Builder()
            .baseUrl(MYQURAN_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(MyQuranPrayerApiService::class.java)
    }
}
