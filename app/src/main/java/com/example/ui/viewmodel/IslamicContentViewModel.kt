package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioPlayer
import com.example.data.local.QuranBookmarkStore
import com.example.data.local.QuranHancaBookmark
import com.example.data.model.UiState
import com.example.data.remote.AyahDto
import com.example.data.remote.PrayerCityDto
import com.example.data.remote.PrayerScheduleDataDto
import com.example.data.remote.QariOption
import com.example.data.remote.SurahDetailDto
import com.example.data.remote.SurahSummaryDto
import com.example.data.repository.IslamicContentRepository
import com.example.domain.HijriCalendar
import com.example.notifications.AdzanPreferencesStore
import com.example.notifications.AdzanSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IslamicContentViewModel(
    private val repository: IslamicContentRepository = IslamicContentRepository(),
    private val bookmarkStore: QuranBookmarkStore = QuranBookmarkStore(),
    private val adzanPrefsStore: AdzanPreferencesStore = AdzanPreferencesStore()
) : ViewModel() {

    private val _surahsState = MutableStateFlow<UiState<List<SurahSummaryDto>>>(UiState.Loading)
    val surahsState: StateFlow<UiState<List<SurahSummaryDto>>> = _surahsState.asStateFlow()

    private val _surahDetailState = MutableStateFlow<UiState<SurahDetailDto>?>(null)
    val surahDetailState: StateFlow<UiState<SurahDetailDto>?> = _surahDetailState.asStateFlow()

    private val _selectedQari = MutableStateFlow(QariOption.AL_AFASI)
    val selectedQari: StateFlow<QariOption> = _selectedQari.asStateFlow()

    private val _autoPlayNextAyah = MutableStateFlow(true)
    val autoPlayNextAyah: StateFlow<Boolean> = _autoPlayNextAyah.asStateFlow()

    private val _hancaBookmark = MutableStateFlow(bookmarkStore.loadBookmark())
    val hancaBookmark: StateFlow<QuranHancaBookmark?> = _hancaBookmark.asStateFlow()

    private val _pendingScrollToAyah = MutableStateFlow<Int?>(null)
    val pendingScrollToAyah: StateFlow<Int?> = _pendingScrollToAyah.asStateFlow()

    private val _adzanSettings = MutableStateFlow(adzanPrefsStore.loadSettings())
    val adzanSettings: StateFlow<AdzanSettings> = _adzanSettings.asStateFlow()

    private val _citiesState = MutableStateFlow<UiState<List<PrayerCityDto>>>(UiState.Loading)
    val citiesState: StateFlow<UiState<List<PrayerCityDto>>> = _citiesState.asStateFlow()

    private val _selectedCity = MutableStateFlow<PrayerCityDto?>(null)
    val selectedCity: StateFlow<PrayerCityDto?> = _selectedCity.asStateFlow()

    private val _prayerScheduleState = MutableStateFlow<UiState<PrayerScheduleDataDto>>(UiState.Loading)
    val prayerScheduleState: StateFlow<UiState<PrayerScheduleDataDto>> = _prayerScheduleState.asStateFlow()

    private var lastLoadedSurahNumber: Int? = null
    private var hasInitializedSurahs = false
    private var hasInitializedCities = false

    private val audioPlayer = QuranAudioPlayer { finishedSurah, finishedAyah ->
        if (_autoPlayNextAyah.value && finishedAyah != null) {
            val detail = (_surahDetailState.value as? UiState.Success)?.data
            if (detail != null && detail.nomor == finishedSurah) {
                val nextAyah = detail.ayat.firstOrNull { it.nomorAyat == finishedAyah + 1 }
                if (nextAyah != null) {
                    playAyah(detail, nextAyah)
                }
            }
        }
    }

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    fun ensureSurahsLoaded(forceRefresh: Boolean = false) {
        if (hasInitializedSurahs && !forceRefresh && _surahsState.value is UiState.Success) return
        hasInitializedSurahs = true
        viewModelScope.launch {
            _surahsState.value = UiState.Loading
            val res = repository.getAllSurahs(forceRefresh)
            _surahsState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Gagal memuat daftar surat.") }
            )
        }
    }

    fun openSurah(nomor: Int, forceRefresh: Boolean = false, targetAyah: Int? = null) {
        lastLoadedSurahNumber = nomor
        _pendingScrollToAyah.value = targetAyah
        viewModelScope.launch {
            _surahDetailState.value = UiState.Loading
            val res = repository.getSurahDetail(nomor, forceRefresh)
            _surahDetailState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Gagal memuat ayat surat.") }
            )
        }
    }

    fun openSurahAtHanca(bookmark: QuranHancaBookmark) {
        openSurah(
            nomor = bookmark.surahNumber,
            forceRefresh = false,
            targetAyah = bookmark.ayahNumber
        )
    }

    fun requestScrollToAyah(ayahNumber: Int) {
        _pendingScrollToAyah.value = ayahNumber
    }

    fun consumePendingScrollToAyah() {
        _pendingScrollToAyah.value = null
    }

    fun markHancaBookmark(surah: SurahDetailDto, ayahNumber: Int) {
        val label = HijriCalendar.formatGregorianIndonesian(HijriCalendar.todayDateKey())
        val bookmark = QuranHancaBookmark(
            surahNumber = surah.nomor,
            surahNameLatin = surah.namaLatin,
            surahArabicName = surah.nama,
            ayahNumber = ayahNumber,
            updatedAtLabel = label
        )
        bookmarkStore.saveBookmark(bookmark)
        _hancaBookmark.value = bookmark
    }

    fun clearHancaBookmark() {
        bookmarkStore.clearBookmark()
        _hancaBookmark.value = null
    }

    fun setAdzanMasterEnabled(enabled: Boolean) {
        val updated = _adzanSettings.value.copy(masterEnabled = enabled)
        adzanPrefsStore.saveSettings(updated)
        _adzanSettings.value = updated
    }

    fun toggleAdzanPrayer(prayerKey: String, enabled: Boolean) {
        val current = _adzanSettings.value
        val nextKeys = if (enabled) {
            current.enabledPrayerKeys + prayerKey
        } else {
            current.enabledPrayerKeys - prayerKey
        }
        val updated = current.copy(enabledPrayerKeys = nextKeys)
        adzanPrefsStore.saveSettings(updated)
        _adzanSettings.value = updated
    }

    fun retryOpenSurah() {
        val nomor = lastLoadedSurahNumber ?: return
        openSurah(nomor, forceRefresh = true)
    }

    fun closeSurahDetail() {
        _surahDetailState.value = null
        _pendingScrollToAyah.value = null
    }

    fun selectQari(qari: QariOption) {
        _selectedQari.value = qari
    }

    fun toggleAutoPlayNext(enabled: Boolean) {
        _autoPlayNextAyah.value = enabled
    }

    fun playFullSurah(surah: SurahDetailDto) {
        val current = audioState.value
        if (current.surahNumber == surah.nomor && current.ayahNumber == null && (current.isPlaying || current.paused)) {
            audioPlayer.togglePlayPause()
            return
        }
        val qari = _selectedQari.value
        val url = surah.audioFull[qari.id].orEmpty().ifBlank { surah.audioFull.values.firstOrNull().orEmpty() }
        audioPlayer.playUrl(
            url = url,
            surahNumber = surah.nomor,
            surahName = surah.namaLatin,
            ayahNumber = null,
            qariName = qari.displayName
        )
    }

    fun playAyah(surah: SurahDetailDto, ayah: AyahDto) {
        val current = audioState.value
        if (current.surahNumber == surah.nomor && current.ayahNumber == ayah.nomorAyat && (current.isPlaying || current.paused)) {
            audioPlayer.togglePlayPause()
            return
        }
        val qari = _selectedQari.value
        val url = ayah.audio[qari.id].orEmpty().ifBlank { ayah.audio.values.firstOrNull().orEmpty() }
        audioPlayer.playUrl(
            url = url,
            surahNumber = surah.nomor,
            surahName = surah.namaLatin,
            ayahNumber = ayah.nomorAyat,
            qariName = qari.displayName
        )
    }

    fun stepAyah(delta: Int) {
        val current = audioState.value
        val surahNum = current.surahNumber ?: return
        val currentAyahNum = current.ayahNumber ?: return
        val detail = (_surahDetailState.value as? UiState.Success)?.data
            ?.takeIf { it.nomor == surahNum }
            ?: return
        val target = detail.ayat.firstOrNull { it.nomorAyat == currentAyahNum + delta } ?: return
        playAyah(detail, target)
    }

    fun toggleAudioPlayPause() {
        audioPlayer.togglePlayPause()
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    fun ensurePrayerLoaded(dateKey: String, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (!hasInitializedCities || forceRefresh || _citiesState.value !is UiState.Success) {
                hasInitializedCities = true
                _citiesState.value = UiState.Loading
                val citiesRes = repository.getPrayerCities(forceRefresh)
                citiesRes.fold(
                    onSuccess = { cities ->
                        _citiesState.value = UiState.Success(cities)
                        if (_selectedCity.value == null) {
                            val defaultCity = cities.firstOrNull {
                                it.lokasi.equals("KOTA BANDUNG", ignoreCase = true)
                            } ?: cities.firstOrNull {
                                it.lokasi.contains("BANDUNG", ignoreCase = true)
                            } ?: cities.firstOrNull()
                            _selectedCity.value = defaultCity
                        }
                    },
                    onFailure = { err ->
                        _citiesState.value = UiState.Error(err.localizedMessage ?: "Gagal memuat daftar kota Kemenag.")
                        if (_selectedCity.value == null) {
                            _prayerScheduleState.value = UiState.Error(
                                err.localizedMessage ?: "Gagal memuat jadwal sholat Kemenag."
                            )
                        }
                        return@launch
                    }
                )
            }

            val city = _selectedCity.value ?: return@launch
            loadScheduleForCity(city.id, dateKey, forceRefresh)
        }
    }

    fun selectCity(city: PrayerCityDto, dateKey: String) {
        _selectedCity.value = city
        viewModelScope.launch {
            loadScheduleForCity(city.id, dateKey, forceRefresh = false)
        }
    }

    fun reloadPrayerForDate(dateKey: String, forceRefresh: Boolean = false) {
        val city = _selectedCity.value
        if (city == null) {
            ensurePrayerLoaded(dateKey, forceRefresh)
        } else {
            viewModelScope.launch {
                loadScheduleForCity(city.id, dateKey, forceRefresh)
            }
        }
    }

    private suspend fun loadScheduleForCity(kotaId: String, dateKey: String, forceRefresh: Boolean) {
        _prayerScheduleState.value = UiState.Loading
        val res = repository.getDailyPrayerSchedule(kotaId, dateKey, forceRefresh)
        _prayerScheduleState.value = res.fold(
            onSuccess = { UiState.Success(it) },
            onFailure = { UiState.Error(it.localizedMessage ?: "Gagal memuat jadwal sholat Kemenag RI.") }
        )
    }

    override fun onCleared() {
        audioPlayer.release()
        super.onCleared()
    }
}
