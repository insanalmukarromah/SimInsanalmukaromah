package com.example

import com.example.data.local.QuranHancaBookmark
import com.example.data.model.HancaStatus
import com.example.data.model.RamadhanLog
import com.example.data.model.YaumiyahLog
import com.example.data.remote.PrayerJadwalDto
import com.example.data.remote.QariOption
import com.example.domain.HijriCalendar
import com.example.domain.IqroCurriculum
import com.example.domain.NarrativeFormatter
import com.example.domain.PrayerTimeHelper
import com.example.notifications.AdzanNotificationManager
import com.example.notifications.AdzanPrayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class MadrasahDomainTest {

    @Test
    fun hancaNarrative_matchesExactPrdTemplates() {
        val lancar = NarrativeFormatter.formatHancaNarrative("Raihan", "Iqro 3 Hal. 14", HancaStatus.LANCAR)
        assertEquals(
            "Alhamdulillah ananda bernama Raihan membaca Iqro/Al-Qur’an Iqro 3 Hal. 14 dengan baik dan lancar. Lanjutkan latihan bersama Ayah/Bunda di rumah ya.",
            lancar
        )

        val belum = NarrativeFormatter.formatHancaNarrative("Raihan", "Iqro 3 Hal. 14", HancaStatus.BELUM_LANCAR)
        assertEquals(
            "Ananda bernama Raihan membaca Iqro/Al-Qur’an Iqro 3 Hal. 14 belum lancar. Tingkatkan latihan bersama Ayah/Bunda di rumah ya.",
            belum
        )

        val diulangi = NarrativeFormatter.formatHancaNarrative("Raihan", "QS. Al-Baqarah 1-5", HancaStatus.DIULANGI)
        assertEquals(
            "Ananda bernama Raihan membaca Iqro/Al-Qur’an QS. Al-Baqarah 1-5 harus diulangi. Tingkatkan latihan intensif bersama Ayah/Bunda di rumah ya.",
            diulangi
        )

        val bimbingan = NarrativeFormatter.formatHancaNarrative("Raihan", "Iqro 2 Hal. 5", HancaStatus.PERLU_BIMBINGAN)
        assertEquals(
            "Ananda bernama Raihan membaca Iqro/Al-Qur’an Iqro 2 Hal. 5 harus diulangi. Harus mendapatkan bimbingan secara intensif bersama Ayah/Bunda di rumah ya.",
            bimbingan
        )
    }

    @Test
    fun yaumiyahNarrative_detectsFullVsIncompleteAndShaum() {
        val fullNonRamadhan = YaumiyahLog(
            subuh = true, dzuhur = true, ashar = true, maghrib = true, isya = true,
            shaumActive = false, shaumDone = false
        )
        assertEquals(
            "Alhamdulillah Ayah Bunda sudah mendampingi ibadah ananda Raihan dengan baik.",
            NarrativeFormatter.formatYaumiyahNarrative("Raihan", fullNonRamadhan)
        )

        val missingShaumInRamadhan = fullNonRamadhan.copy(shaumActive = true, shaumDone = false)
        assertEquals(
            "Ayah/Bunda tetap semangat untuk terus mengingatkan dan mendampingi ibadah ananda Raihan ya..!",
            NarrativeFormatter.formatYaumiyahNarrative("Raihan", missingShaumInRamadhan)
        )
    }

    @Test
    fun hijriCalendar_convertsAndDetectsRamadhan() {
        val nonRamadhan = HijriCalendar.toHijri("2026-12-10")
        assertTrue(nonRamadhan.year >= 1448)
        assertFalse(nonRamadhan.isRamadhan)

        // Check offset shifts day
        val shifted = HijriCalendar.toHijri("2026-12-10", offsetDays = 1)
        assertTrue(shifted.day != nonRamadhan.day || shifted.month != nonRamadhan.month)
    }

    @Test
    fun hijriCalendar_monthlyGridProducesFullWeeksWithDualDates() {
        val cells = HijriCalendar.buildMonthlyCalendarGrid(2026, 12, hijriOffsetDays = 0, todayKey = "2026-12-10")
        assertTrue(cells.size >= 35 && cells.size % 7 == 0)
        val dec10 = cells.firstOrNull { it.dateKey == "2026-12-10" }
        assertNotNull(dec10)
        assertTrue(dec10!!.isToday)
        assertTrue(dec10.isCurrentMonth)
        assertTrue(dec10.hijriDate.day in 1..30)
        assertTrue(HijriCalendar.hijriMonthSpanLabel(cells).isNotBlank())
    }

    @Test
    fun ramadhanLog_filtersValidDaysAndCountsProperly() {
        val log = RamadhanLog(
            hijriYear = 1448L,
            studentId = "student_a",
            completedDays = listOf(1L, 2L, 2L, 0L, 31L, 15L, 30L)
        )
        assertEquals(setOf(1, 2, 15, 30), log.completedDaySet)
        assertEquals(4, log.completedCount)
    }

    @Test
    fun quranHancaBookmark_formatsShortLabel() {
        val bookmark = QuranHancaBookmark(
            surahNumber = 2,
            surahNameLatin = "Al-Baqarah",
            surahArabicName = "البقرة",
            ayahNumber = 255,
            updatedAtLabel = "10 Desember 2026"
        )
        assertEquals("QS. Al-Baqarah • Ayat 255", bookmark.shortLabel())
    }

    @Test
    fun prayerTimeHelper_andAdzanSchedule_coverAllSixPrayers() {
        val jadwal = PrayerJadwalDto(
            tanggal = "Kamis, 10/12/2026",
            imsak = "03:54",
            subuh = "04:04",
            terbit = "05:22",
            dhuha = "05:50",
            dzuhur = "11:44",
            ashar = "15:09",
            maghrib = "18:01",
            isya = "19:16",
            date = "2026-12-10"
        )

        // At 10:00 (600 mins), next prayer is Dzuhur at 11:44 (704 mins -> 104 mins remaining)
        val middayNext = PrayerTimeHelper.findNextPrayer(jadwal, nowMinutes = 10 * 60)
        assertNotNull(middayNext)
        assertEquals("Dzuhur", middayNext?.prayerLabel)
        assertEquals(104, middayNext?.remainingMinutes)
        assertEquals("1 jam 44 menit lagi", middayNext?.formattedCountdown)

        // At 23:00 (1380 mins), next prayer wraps to Subuh (04:04 = 244 mins -> 60 + 244 = 304 mins)
        val nightNext = PrayerTimeHelper.findNextPrayer(jadwal, nowMinutes = 23 * 60)
        assertNotNull(nightNext)
        assertEquals("Subuh", nightNext?.prayerLabel)
        assertEquals(304, nightNext?.remainingMinutes)

        // Verify all 6 Adzan prayers (Subuh, Syuruq/terbit, Dzuhur, Ashar, Maghrib, Isya) are scheduled
        val baseNow = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 3, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val allKeys = AdzanPrayer.entries.map { it.key }.toSet()
        val slots = AdzanNotificationManager.buildAdzanTriggerSchedule(jadwal, allKeys, nowMillis = baseNow)
        assertEquals(6, slots.size)
        assertTrue(slots.any { it.prayer == AdzanPrayer.SYURUQ && it.timeText == "05:22" })
        assertTrue(slots.all { it.triggerAtMillis > baseNow })
    }

    @Test
    fun stripHtmlAndQariMapping_workCorrectly() {
        assertEquals(
            "Surat Al-Fatihah terdiri atas 7 ayat.",
            PrayerTimeHelper.stripHtmlTags("Surat <i>Al-Fatihah</i> terdiri atas 7 ayat.")
        )
        assertEquals(QariOption.AL_AFASI, QariOption.fromId("05"))
        assertEquals(QariOption.AS_SUDAIS, QariOption.fromId("03"))
    }

    @Test
    fun iqroCurriculum_containsAllSixVolumesWithDrillsAndHancaLabel() {
        assertEquals(6, IqroCurriculum.volumes.size)
        for (vol in 1..6) {
            val page1 = IqroCurriculum.getPage(vol, 1)
            val page32 = IqroCurriculum.getPage(vol, 32)
            assertEquals(vol, page1.volume)
            assertEquals(1, page1.pageNumber)
            assertEquals(IqroCurriculum.MAX_LINES_PER_PAGE, page1.lines.size)
            assertEquals(IqroCurriculum.MAX_LINES_PER_PAGE, page32.lines.size)
            assertTrue(page1.topic.isNotBlank())
            assertTrue(page1.lines.all { it.arabicText.isNotBlank() && it.latinGuide.isNotBlank() })
        }
        assertEquals(
            "Iqro Jilid 3 Hal. 14 Baris 5",
            IqroCurriculum.formatHancaLabel(volume = 3, page = 14, line = 5)
        )
    }

    @Test
    fun yaumiyahLog_supportsTarawihAndIbadahSunnahFlags() {
        val log = YaumiyahLog(
            subuh = true,
            dzuhur = true,
            ashar = true,
            maghrib = true,
            isya = true,
            shaumActive = true,
            shaumDone = true,
            tarawih = true,
            shaumSunnahSeninKamis = true,
            sholatDuha = true,
            sholatTahajjud = true
        )
        assertTrue(log.tarawih)
        assertTrue(log.shaumSunnahSeninKamis)
        assertTrue(log.sholatDuha)
        assertTrue(log.sholatTahajjud)
        assertEquals(
            "Alhamdulillah Ayah Bunda sudah mendampingi ibadah ananda Aisyah dengan baik.",
            NarrativeFormatter.formatYaumiyahNarrative("Aisyah", log)
        )
    }
}
