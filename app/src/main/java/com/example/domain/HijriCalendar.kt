package com.example.domain

import java.util.Calendar
import java.util.Locale

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthName: String
) {
    val isRamadhan: Boolean get() = month == 9
    fun formatted(): String = "$day $monthName $year H"
}

object HijriCalendar {
    private val hijriMonths = listOf(
        "Muharram",
        "Safar",
        "Rabi'ul Awal",
        "Rabi'ul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Sya'ban",
        "Ramadhan",
        "Syawal",
        "Dzulqa'dah",
        "Dzulhijjah"
    )

    private val indonesianMonths = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private val indonesianDays = mapOf(
        Calendar.SUNDAY to "Ahad",
        Calendar.MONDAY to "Senin",
        Calendar.TUESDAY to "Selasa",
        Calendar.WEDNESDAY to "Rabu",
        Calendar.THURSDAY to "Kamis",
        Calendar.FRIDAY to "Jum'at",
        Calendar.SATURDAY to "Sabtu"
    )

    fun todayDateKey(): String {
        val cal = Calendar.getInstance()
        return formatDateKey(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatDateKey(year: Int, month1Based: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, day)

    fun parseDateKey(dateKey: String): Triple<Int, Int, Int>? {
        val parts = dateKey.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return Triple(y, m, d)
    }

    fun formatGregorianIndonesian(dateKey: String): String {
        val (y, m, d) = parseDateKey(dateKey) ?: return dateKey
        val cal = Calendar.getInstance().apply {
            set(y, m - 1, d)
        }
        val dayName = indonesianDays[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val monthName = indonesianMonths.getOrElse(m - 1) { "" }
        return if (dayName.isNotEmpty()) "$dayName, $d $monthName $y M" else "$d $monthName $y M"
    }

    /**
     * Converts a Gregorian date (YYYY-MM-DD) to Hijri using the standard Kuwaiti/Umm-al-Qura
     * astronomical tabular formula with configurable Kemenag RI manual offset (-2..+2 days).
     */
    fun toHijri(dateKey: String, offsetDays: Int = 0): HijriDate {
        val parsed = parseDateKey(dateKey)
        val cal = Calendar.getInstance()
        if (parsed != null) {
            cal.set(parsed.first, parsed.second - 1, parsed.third)
        }
        if (offsetDays != 0) {
            cal.add(Calendar.DAY_OF_MONTH, offsetDays)
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val jd = gregorianToJulianDay(year, month, day)
        val l0 = jd - 1948440 + 10632
        val n = (l0 - 1) / 10631
        val l1 = l0 - 10631 * n + 354
        val j = ((10985 - l1) / 5316) * ((50 * l1) / 17719) + (l1 / 5670) * ((43 * l1) / 15238)
        val l2 = l1 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = (24 * l2) / 709
        val hDay = l2 - (709 * hMonth) / 24
        val hYear = 30 * n + j - 30

        val monthName = hijriMonths.getOrElse(hMonth - 1) { "Muharram" }
        return HijriDate(day = hDay, month = hMonth, year = hYear, monthName = monthName)
    }

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Int {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + (a / 4)
        return ((365.25 * (y + 4716)).toInt()) + ((30.6001 * (m + 1)).toInt()) + day + b - 1524
    }

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        val parsed = parseDateKey(dateKey) ?: return todayDateKey()
        val cal = Calendar.getInstance().apply {
            set(parsed.first, parsed.second - 1, parsed.third)
            add(Calendar.DAY_OF_MONTH, deltaDays)
        }
        return formatDateKey(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatGregorianMonthYear(year: Int, month1Based: Int): String {
        val monthName = indonesianMonths.getOrElse(month1Based - 1) { "Januari" }
        return "$monthName $year"
    }

    fun shiftMonth(year: Int, month1Based: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            set(year, month1Based - 1, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    fun buildMonthlyCalendarGrid(
        year: Int,
        month1Based: Int,
        hijriOffsetDays: Int = 0,
        todayKey: String = todayDateKey()
    ): List<MonthCalendarCell> {
        val firstDayCal = Calendar.getInstance().apply {
            set(year, month1Based - 1, 1)
        }
        val leadingEmpty = firstDayCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        val daysInMonth = firstDayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val totalCells = if (leadingEmpty + daysInMonth > 35) 42 else 35

        val gridStart = (firstDayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, -leadingEmpty)
        }

        return (0 until totalCells).map { idx ->
            val cellCal = (gridStart.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, idx)
            }
            val cy = cellCal.get(Calendar.YEAR)
            val cm = cellCal.get(Calendar.MONTH) + 1
            val cd = cellCal.get(Calendar.DAY_OF_MONTH)
            val dateKey = formatDateKey(cy, cm, cd)
            MonthCalendarCell(
                dateKey = dateKey,
                gregorianDay = cd,
                isCurrentMonth = cy == year && cm == month1Based,
                hijriDate = toHijri(dateKey, hijriOffsetDays),
                isToday = dateKey == todayKey
            )
        }
    }

    fun hijriMonthSpanLabel(cells: List<MonthCalendarCell>): String {
        val inMonth = cells.filter { it.isCurrentMonth }.ifEmpty { cells }
        val first = inMonth.firstOrNull()?.hijriDate ?: return ""
        val last = inMonth.lastOrNull()?.hijriDate ?: return first.formatted()
        return if (first.month == last.month && first.year == last.year) {
            "${first.monthName} ${first.year} H"
        } else if (first.year == last.year) {
            "${first.monthName} – ${last.monthName} ${last.year} H"
        } else {
            "${first.monthName} ${first.year} – ${last.monthName} ${last.year} H"
        }
    }
}

data class MonthCalendarCell(
    val dateKey: String,
    val gregorianDay: Int,
    val isCurrentMonth: Boolean,
    val hijriDate: HijriDate,
    val isToday: Boolean
)
