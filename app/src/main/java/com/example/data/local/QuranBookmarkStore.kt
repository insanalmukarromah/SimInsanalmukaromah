package com.example.data.local

import android.content.Context
import android.content.SharedPreferences

data class QuranHancaBookmark(
    val surahNumber: Int,
    val surahNameLatin: String,
    val surahArabicName: String,
    val ayahNumber: Int,
    val updatedAtLabel: String
) {
    fun shortLabel(): String = "QS. $surahNameLatin • Ayat $ayahNumber"
}

class QuranBookmarkStore(
    context: Context? = null,
    userKey: String = "default"
) {
    private val prefs: SharedPreferences? = context?.applicationContext?.getSharedPreferences(
        "quran_hanca_prefs_$userKey",
        Context.MODE_PRIVATE
    )

    fun loadBookmark(): QuranHancaBookmark? {
        val p = prefs ?: return null
        val surahNum = p.getInt(KEY_SURAH_NUM, 0)
        val ayahNum = p.getInt(KEY_AYAH_NUM, 0)
        if (surahNum <= 0 || ayahNum <= 0) return null
        return QuranHancaBookmark(
            surahNumber = surahNum,
            surahNameLatin = p.getString(KEY_SURAH_LATIN, "") ?: "",
            surahArabicName = p.getString(KEY_SURAH_ARAB, "") ?: "",
            ayahNumber = ayahNum,
            updatedAtLabel = p.getString(KEY_UPDATED_LABEL, "") ?: ""
        )
    }

    fun saveBookmark(bookmark: QuranHancaBookmark) {
        prefs?.edit()
            ?.putInt(KEY_SURAH_NUM, bookmark.surahNumber)
            ?.putString(KEY_SURAH_LATIN, bookmark.surahNameLatin)
            ?.putString(KEY_SURAH_ARAB, bookmark.surahArabicName)
            ?.putInt(KEY_AYAH_NUM, bookmark.ayahNumber)
            ?.putString(KEY_UPDATED_LABEL, bookmark.updatedAtLabel)
            ?.apply()
    }

    fun clearBookmark() {
        prefs?.edit()?.clear()?.apply()
    }

    private companion object {
        const val KEY_SURAH_NUM = "surah_num"
        const val KEY_SURAH_LATIN = "surah_latin"
        const val KEY_SURAH_ARAB = "surah_arab"
        const val KEY_AYAH_NUM = "ayah_num"
        const val KEY_UPDATED_LABEL = "updated_label"
    }
}
