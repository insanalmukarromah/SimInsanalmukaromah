package com.example.domain

import com.example.data.remote.PrayerJadwalDto
import java.util.Calendar

data class PrayerSlot(
    val key: String,
    val label: String,
    val timeText: String,
    val isFardhu: Boolean
)

data class NextPrayerStatus(
    val prayerKey: String,
    val prayerLabel: String,
    val timeText: String,
    val remainingMinutes: Int,
    val formattedCountdown: String
)

object PrayerTimeHelper {

    fun stripHtmlTags(raw: String): String {
        if (raw.isBlank()) return ""
        return raw
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]*>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
    }

    fun toPrayerSlots(jadwal: PrayerJadwalDto): List<PrayerSlot> = listOf(
        PrayerSlot("imsak", "Imsak", jadwal.imsak, isFardhu = false),
        PrayerSlot("subuh", "Subuh", jadwal.subuh, isFardhu = true),
        PrayerSlot("terbit", "Syuruq (Terbit)", jadwal.terbit, isFardhu = false),
        PrayerSlot("dhuha", "Dhuha", jadwal.dhuha, isFardhu = false),
        PrayerSlot("dzuhur", "Dzuhur", jadwal.dzuhur, isFardhu = true),
        PrayerSlot("ashar", "Ashar", jadwal.ashar, isFardhu = true),
        PrayerSlot("maghrib", "Maghrib", jadwal.maghrib, isFardhu = true),
        PrayerSlot("isya", "Isya", jadwal.isya, isFardhu = true)
    )

    fun parseMinutesOfDay(hhmm: String): Int? {
        val parts = hhmm.trim().split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun currentMinutesOfDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun findNextPrayer(
        jadwal: PrayerJadwalDto,
        nowMinutes: Int = currentMinutesOfDay()
    ): NextPrayerStatus? {
        val candidates = listOf(
            PrayerSlot("subuh", "Subuh", jadwal.subuh, true),
            PrayerSlot("dzuhur", "Dzuhur", jadwal.dzuhur, true),
            PrayerSlot("ashar", "Ashar", jadwal.ashar, true),
            PrayerSlot("maghrib", "Maghrib", jadwal.maghrib, true),
            PrayerSlot("isya", "Isya", jadwal.isya, true)
        ).mapNotNull { slot ->
            val mins = parseMinutesOfDay(slot.timeText) ?: return@mapNotNull null
            slot to mins
        }
        if (candidates.isEmpty()) return null

        val upcomingToday = candidates.firstOrNull { (_, mins) -> mins > nowMinutes }
        val (targetSlot, remaining) = if (upcomingToday != null) {
            upcomingToday.first to (upcomingToday.second - nowMinutes)
        } else {
            val firstTomorrow = candidates.first()
            firstTomorrow.first to ((24 * 60 - nowMinutes) + firstTomorrow.second)
        }

        return NextPrayerStatus(
            prayerKey = targetSlot.key,
            prayerLabel = targetSlot.label,
            timeText = targetSlot.timeText,
            remainingMinutes = remaining,
            formattedCountdown = formatRemainingDuration(remaining)
        )
    }

    fun formatRemainingDuration(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return when {
            hours > 0 && mins > 0 -> "$hours jam $mins menit lagi"
            hours > 0 -> "$hours jam lagi"
            mins > 0 -> "$mins menit lagi"
            else -> "Sedang memasuki waktu"
        }
    }
}
