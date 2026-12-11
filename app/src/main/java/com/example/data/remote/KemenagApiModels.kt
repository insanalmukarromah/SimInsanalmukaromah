package com.example.data.remote

import androidx.annotation.Keep

@Keep
data class EquranListResponse(
    val code: Int = 0,
    val message: String = "",
    val data: List<SurahSummaryDto> = emptyList()
)

@Keep
data class EquranDetailResponse(
    val code: Int = 0,
    val message: String = "",
    val data: SurahDetailDto? = null
)

@Keep
data class SurahSummaryDto(
    val nomor: Int = 0,
    val nama: String = "",
    val namaLatin: String = "",
    val jumlahAyat: Int = 0,
    val tempatTurun: String = "",
    val arti: String = "",
    val deskripsi: String = "",
    val audioFull: Map<String, String> = emptyMap()
)

@Keep
data class SurahDetailDto(
    val nomor: Int = 0,
    val nama: String = "",
    val namaLatin: String = "",
    val jumlahAyat: Int = 0,
    val tempatTurun: String = "",
    val arti: String = "",
    val deskripsi: String = "",
    val audioFull: Map<String, String> = emptyMap(),
    val ayat: List<AyahDto> = emptyList()
)

@Keep
data class AyahDto(
    val nomorAyat: Int = 0,
    val teksArab: String = "",
    val teksLatin: String = "",
    val teksIndonesia: String = "",
    val audio: Map<String, String> = emptyMap()
)

enum class QariOption(val id: String, val displayName: String) {
    AL_AFASI("05", "Misyari Rasyid Al-Afasi"),
    AS_SUDAIS("03", "Abdurrahman as-Sudais"),
    AL_JUHANY("01", "Abdullah Al-Juhany"),
    AL_QASIM("02", "Abdul Muhsin Al-Qasim"),
    AL_DOSSARI("04", "Ibrahim Al-Dossari"),
    AL_DOSARI("06", "Yasser Al-Dosari");

    companion object {
        fun fromId(id: String): QariOption =
            entries.firstOrNull { it.id == id } ?: AL_AFASI
    }
}

@Keep
data class PrayerCitiesResponse(
    val status: Boolean = false,
    val data: List<PrayerCityDto> = emptyList()
)

@Keep
data class PrayerCityDto(
    val id: String = "",
    val lokasi: String = ""
)

@Keep
data class PrayerScheduleResponse(
    val status: Boolean = false,
    val data: PrayerScheduleDataDto? = null
)

@Keep
data class PrayerScheduleDataDto(
    val id: String = "",
    val lokasi: String = "",
    val daerah: String = "",
    val jadwal: PrayerJadwalDto? = null
)

@Keep
data class PrayerJadwalDto(
    val tanggal: String = "",
    val imsak: String = "",
    val subuh: String = "",
    val terbit: String = "",
    val dhuha: String = "",
    val dzuhur: String = "",
    val ashar: String = "",
    val maghrib: String = "",
    val isya: String = "",
    val date: String = ""
)
