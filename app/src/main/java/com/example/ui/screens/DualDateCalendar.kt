package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CalendarEvent
import com.example.domain.HijriCalendar
import com.example.ui.theme.MadrasahBlue
import com.example.ui.theme.MadrasahBlueDark
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.MadrasahGoldContainer
import com.example.ui.theme.PureWhite

private val DAY_HEADERS = listOf("Ahd", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

@Composable
fun DualDateCalendarPanel(
    selectedDateKey: String,
    hijriOffsetDays: Int,
    events: List<CalendarEvent>,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayKey = remember { HijriCalendar.todayDateKey() }
    val initialParsed = remember(selectedDateKey) {
        HijriCalendar.parseDateKey(selectedDateKey) ?: HijriCalendar.parseDateKey(todayKey) ?: Triple(2026, 12, 10)
    }
    var visibleYear by remember(selectedDateKey) { mutableIntStateOf(initialParsed.first) }
    var visibleMonth by remember(selectedDateKey) { mutableIntStateOf(initialParsed.second) }

    val cells = remember(visibleYear, visibleMonth, hijriOffsetDays, todayKey) {
        HijriCalendar.buildMonthlyCalendarGrid(visibleYear, visibleMonth, hijriOffsetDays, todayKey)
    }
    val hijriSpan = remember(cells) { HijriCalendar.hijriMonthSpanLabel(cells) }
    val eventsByDate = remember(events) { events.groupBy { it.dateKey } }

    val selectedHijri = remember(selectedDateKey, hijriOffsetDays) {
        HijriCalendar.toHijri(selectedDateKey, hijriOffsetDays)
    }
    val selectedGregorian = remember(selectedDateKey) {
        HijriCalendar.formatGregorianIndonesian(selectedDateKey)
    }
    val selectedEvents = eventsByDate[selectedDateKey].orEmpty()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MadrasahGold.copy(alpha = 0.65f))
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(MadrasahBlueDark, MadrasahBlue)))
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val (ny, nm) = HijriCalendar.shiftMonth(visibleYear, visibleMonth, -1)
                        visibleYear = ny
                        visibleMonth = nm
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("calendar_prev_month")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Bulan Sebelumnya",
                        tint = PureWhite
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = HijriCalendar.formatGregorianMonthYear(visibleYear, visibleMonth),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = hijriSpan,
                        style = MaterialTheme.typography.labelMedium,
                        color = MadrasahGoldContainer
                    )
                }

                IconButton(
                    onClick = {
                        val (ty, tm, _) = HijriCalendar.parseDateKey(todayKey) ?: return@IconButton
                        visibleYear = ty
                        visibleMonth = tm
                        onSelectDate(todayKey)
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = "Ke Hari Ini",
                        tint = MadrasahGoldContainer
                    )
                }

                IconButton(
                    onClick = {
                        val (ny, nm) = HijriCalendar.shiftMonth(visibleYear, visibleMonth, 1)
                        visibleYear = ny
                        visibleMonth = nm
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("calendar_next_month")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Bulan Berikutnya",
                        tint = PureWhite
                    )
                }
            }

            // Weekday Headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                DAY_HEADERS.forEachIndexed { index, label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (index == 0 || index == 5) MadrasahGold else MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Responsive 7-column weeks grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                cells.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        week.forEach { cell ->
                            val isSelected = cell.dateKey == selectedDateKey
                            val hasEvents = eventsByDate.containsKey(cell.dateKey)
                            val isRamadhanDay = cell.hijriDate.isRamadhan

                            val containerColor = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                cell.isToday -> MaterialTheme.colorScheme.primaryContainer
                                isRamadhanDay && cell.isCurrentMonth -> MadrasahGoldContainer.copy(alpha = 0.55f)
                                else -> Color.Transparent
                            }
                            val borderColor = when {
                                isSelected -> MadrasahGold
                                cell.isToday -> MaterialTheme.colorScheme.primary
                                isRamadhanDay && cell.isCurrentMonth -> MadrasahGold.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            }
                            val gregorianColor = when {
                                isSelected -> PureWhite
                                !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                            val hijriColor = when {
                                isSelected -> MadrasahGoldContainer
                                !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                isRamadhanDay -> MadrasahGold
                                else -> MaterialTheme.colorScheme.primary
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = containerColor,
                                border = BorderStroke(if (isSelected || cell.isToday) 1.5.dp else 0.75.dp, borderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        HijriCalendar.parseDateKey(cell.dateKey)?.let { (cy, cm, _) ->
                                            visibleYear = cy
                                            visibleMonth = cm
                                        }
                                        onSelectDate(cell.dateKey)
                                    }
                                    .testTag("calendar_cell_${cell.dateKey}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 2.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = cell.gregorianDay.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isSelected || cell.isToday) FontWeight.Bold else FontWeight.SemiBold,
                                        color = gregorianColor,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (cell.hijriDate.day == 1) {
                                            "1 ${cell.hijriDate.monthName.take(3)}"
                                        } else {
                                            "${cell.hijriDate.day} H"
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = hijriColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                    if (hasEvents) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) MadrasahGoldContainer else MadrasahGold)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(5.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            // Selected date summary & events
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Tanggal Terpilih",
                            tint = MadrasahGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedHijri.formatted(),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (selectedHijri.isRamadhan) {
                        Surface(shape = RoundedCornerShape(50), color = MadrasahGold) {
                            Text(
                                text = "Bulan Ramadhan",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = selectedGregorian,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (selectedEvents.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    selectedEvents.forEach { ev ->
                        Surface(
                            color = MadrasahGoldContainer.copy(alpha = 0.7f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "• ${ev.title} (${ev.categoryEnum.label})",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DualDateCalendarDialog(
    selectedDateKey: String,
    hijriOffsetDays: Int,
    events: List<CalendarEvent>,
    onSelectDate: (String) -> Unit,
    onDismiss: () -> Unit,
    onNavigateHome: (() -> Unit)? = null
) {
    val upcomingEvents = remember(events) { events.sortedBy { it.dateKey } }
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 16.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kalender Hijriyah & Masehi",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup Kalender")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DualDateCalendarPanel(
                    selectedDateKey = selectedDateKey,
                    hijriOffsetDays = hijriOffsetDays,
                    events = events,
                    onSelectDate = onSelectDate
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Agenda Kegiatan Insan Al Mukaromah (${upcomingEvents.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (upcomingEvents.isEmpty()) {
                            Text(
                                text = "Belum ada agenda kegiatan madrasah tercatat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            upcomingEvents.take(8).forEach { ev ->
                                Surface(
                                    color = MadrasahGoldContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectDate(ev.dateKey) }
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "${ev.hijriLabel} • ${HijriCalendar.formatGregorianIndonesian(ev.dateKey)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MadrasahGold,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = ev.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (ev.description.isNotBlank()) {
                                            Text(
                                                text = ev.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = if (onNavigateHome != null) {
            {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onNavigateHome()
                    },
                    modifier = Modifier.testTag("calendar_dialog_home_button")
                ) {
                    Icon(Icons.Default.Home, contentDescription = "Kembali ke Home", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Home")
                }
            }
        } else null,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Pilih & Tutup")
            }
        }
    )
}
