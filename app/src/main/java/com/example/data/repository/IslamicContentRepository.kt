package com.example.data.repository

import com.example.data.remote.EquranApiService
import com.example.data.remote.KemenagNetworkClient
import com.example.data.remote.MyQuranPrayerApiService
import com.example.data.remote.PrayerCityDto
import com.example.data.remote.PrayerScheduleDataDto
import com.example.data.remote.SurahDetailDto
import com.example.data.remote.SurahSummaryDto
import com.example.domain.HijriCalendar
import kotlinx.coroutines.CancellationException
import java.util.concurrent.ConcurrentHashMap

class IslamicContentRepository(
    private val equranApi: EquranApiService = KemenagNetworkClient.equranApi,
    private val prayerApi: MyQuranPrayerApiService = KemenagNetworkClient.prayerApi
) {
    @Volatile
    private var cachedSurahs: List<SurahSummaryDto>? = null

    private val cachedSurahDetails = ConcurrentHashMap<Int, SurahDetailDto>()

    @Volatile
    private var cachedCities: List<PrayerCityDto>? = null

    private val cachedSchedules = ConcurrentHashMap<String, PrayerScheduleDataDto>()

    suspend fun getAllSurahs(forceRefresh: Boolean = false): Result<List<SurahSummaryDto>> {
        if (!forceRefresh) {
            cachedSurahs?.let { return Result.success(it) }
        }
        return try {
            val response = equranApi.getAllSurahs()
            if (response.code == 200 && response.data.isNotEmpty()) {
                cachedSurahs = response.data
                Result.success(response.data)
            } else {
                Result.failure(IllegalStateException(response.message.ifBlank { "Gagal memuat daftar surat Al-Qur'an." }))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke layanan Al-Qur'an Kemenag: ${e.localizedMessage ?: "periksa koneksi internet"}", e))
        }
    }

    suspend fun getSurahDetail(nomor: Int, forceRefresh: Boolean = false): Result<SurahDetailDto> {
        if (!forceRefresh) {
            cachedSurahDetails[nomor]?.let { return Result.success(it) }
        }
        return try {
            val response = equranApi.getSurahDetail(nomor)
            val detail = response.data
            if (response.code == 200 && detail != null) {
                cachedSurahDetails[nomor] = detail
                Result.success(detail)
            } else {
                Result.failure(IllegalStateException(response.message.ifBlank { "Gagal memuat ayat surat." }))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat isi surat: ${e.localizedMessage ?: "periksa koneksi internet"}", e))
        }
    }

    suspend fun getPrayerCities(forceRefresh: Boolean = false): Result<List<PrayerCityDto>> {
        if (!forceRefresh) {
            cachedCities?.let { return Result.success(it) }
        }
        return try {
            val response = prayerApi.getAllCities()
            if (response.status && response.data.isNotEmpty()) {
                cachedCities = response.data
                Result.success(response.data)
            } else {
                Result.failure(IllegalStateException("Daftar kota Kemenag RI tidak tersedia."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat daftar kota Kemenag: ${e.localizedMessage ?: "periksa koneksi internet"}", e))
        }
    }

    suspend fun getDailyPrayerSchedule(
        kotaId: String,
        dateKey: String,
        forceRefresh: Boolean = false
    ): Result<PrayerScheduleDataDto> {
        val cacheKey = "${kotaId}_$dateKey"
        if (!forceRefresh) {
            cachedSchedules[cacheKey]?.let { return Result.success(it) }
        }
        val parsed = HijriCalendar.parseDateKey(dateKey)
            ?: return Result.failure(IllegalArgumentException("Format tanggal tidak valid: $dateKey"))
        val year = parsed.first.toString()
        val month = parsed.second.toString().padStart(2, '0')
        val day = parsed.third.toString().padStart(2, '0')

        return try {
            val response = prayerApi.getDailySchedule(kotaId, year, month, day)
            val data = response.data
            if (response.status && data != null && data.jadwal != null) {
                cachedSchedules[cacheKey] = data
                Result.success(data)
            } else {
                Result.failure(IllegalStateException("Jadwal sholat Kemenag RI tidak ditemukan untuk tanggal ini."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat jadwal sholat Kemenag: ${e.localizedMessage ?: "periksa koneksi internet"}", e))
        }
    }
}
