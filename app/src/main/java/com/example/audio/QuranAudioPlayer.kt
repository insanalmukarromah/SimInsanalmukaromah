package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AudioPlaybackState(
    val surahNumber: Int? = null,
    val surahName: String = "",
    val ayahNumber: Int? = null, // null when playing full surah
    val qariName: String = "",
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val errorMessage: String? = null
) {
    val hasActiveTrack: Boolean get() = surahNumber != null && (isPlaying || isPreparing || paused)
    val paused: Boolean get() = surahNumber != null && !isPlaying && !isPreparing && errorMessage == null
}

class QuranAudioPlayer(
    private val onTrackCompleted: ((surahNumber: Int, ayahNumber: Int?) -> Unit)? = null
) {
    private var mediaPlayer: MediaPlayer? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playUrl(
        url: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int?,
        qariName: String
    ) {
        if (url.isBlank()) {
            _state.value = AudioPlaybackState(errorMessage = "Tautan audio murottal tidak tersedia untuk Qari ini.")
            return
        }

        releasePlayerInternal()
        _state.value = AudioPlaybackState(
            surahNumber = surahNumber,
            surahName = surahName,
            ayahNumber = ayahNumber,
            qariName = qariName,
            isPlaying = false,
            isPreparing = true,
            errorMessage = null
        )

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = _state.value.copy(
                        isPlaying = true,
                        isPreparing = false,
                        errorMessage = null
                    )
                }
                setOnCompletionListener {
                    val finishedSurah = _state.value.surahNumber
                    val finishedAyah = _state.value.ayahNumber
                    _state.value = _state.value.copy(isPlaying = false, isPreparing = false)
                    if (finishedSurah != null) {
                        onTrackCompleted?.invoke(finishedSurah, finishedAyah)
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.w("QuranAudioPlayer", "MediaPlayer error what=$what extra=$extra")
                    _state.value = AudioPlaybackState(
                        errorMessage = "Audio murottal gagal diputar. Periksa koneksi internet Anda."
                    )
                    true
                }
                setDataSource(url)
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e("QuranAudioPlayer", "Failed to initialize MediaPlayer", e)
            releasePlayerInternal()
            _state.value = AudioPlaybackState(
                errorMessage = "Tidak dapat memutar audio: ${e.localizedMessage ?: "kesalahan pemutar"}"
            )
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        val current = _state.value
        if (current.isPreparing) return
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.value = current.copy(isPlaying = false)
            } else {
                mp.start()
                _state.value = current.copy(isPlaying = true)
            }
        } catch (e: Exception) {
            Log.w("QuranAudioPlayer", "togglePlayPause failed", e)
        }
    }

    fun stop() {
        releasePlayerInternal()
        _state.value = AudioPlaybackState()
    }

    private fun releasePlayerInternal() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {
            }
            try {
                mp.reset()
                mp.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        releasePlayerInternal()
        _state.value = AudioPlaybackState()
    }
}
