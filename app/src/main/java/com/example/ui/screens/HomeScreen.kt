package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.QuranHancaBookmark
import com.example.data.model.CalendarEvent
import com.example.data.model.SchoolProfile
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.remote.PrayerScheduleDataDto
import com.example.domain.HijriCalendar
import com.example.domain.PrayerTimeHelper
import com.example.notifications.AdzanSettings
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.MadrasahGoldContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profile: UserProfile,
    effectiveRole: UserRole,
    schoolProfile: SchoolProfile,
    selectedDateKey: String,
    calendarEvents: List<CalendarEvent>,
    hancaBookmark: QuranHancaBookmark?,
    prayerScheduleState: UiState<PrayerScheduleDataDto>,
    adzanSettings: AdzanSettings,
    onOpenMadrasah: () -> Unit,
    onOpenAccountAssignment: () -> Unit,
    onOpenQuran: () -> Unit,
    onResumeHanca: (QuranHancaBookmark) -> Unit,
    onOpenPrayerSchedule: () -> Unit,
    onOpenDualCalendar: () -> Unit,
    onPreviewRoleSelected: (UserRole?) -> Unit,
    onRefreshRole: () -> Unit
) {
    val hijriToday = remember(selectedDateKey, schoolProfile.hijriOffsetDays) {
        HijriCalendar.toHijri(selectedDateKey, schoolProfile.hijriOffsetDays.toInt())
    }
    val scheduleData = (prayerScheduleState as? UiState.Success)?.data
    val nextPrayer = remember(scheduleData) {
        scheduleData?.jadwal?.let { PrayerTimeHelper.findNextPrayer(it) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Icon-Only Hub Grid (2 x 2) for the 4 requested core features
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Menu Utama",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeIconTile(
                        icon = Icons.Default.School,
                        label = "Madrasah",
                        badgeText = effectiveRole.label,
                        testTag = "home_card_madrasah",
                        onClick = onOpenMadrasah,
                        modifier = Modifier.weight(1f)
                    )
                    HomeIconTile(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = "Al-Qur'an",
                        badgeText = if (hancaBookmark != null) "Ayat ${hancaBookmark.ayahNumber}" else "Kemenag RI",
                        testTag = "home_card_quran",
                        onClick = {
                            if (hancaBookmark != null) onResumeHanca(hancaBookmark) else onOpenQuran()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HomeIconTile(
                        icon = Icons.Default.Mosque,
                        label = "Jadwal Sholat",
                        badgeText = nextPrayer?.let { "${it.prayerLabel} ${it.timeText}" }
                            ?: if (adzanSettings.masterEnabled) "Adzan Aktif" else "Kemenag RI",
                        badgeSuccess = adzanSettings.masterEnabled,
                        testTag = "home_card_prayer",
                        onClick = onOpenPrayerSchedule,
                        modifier = Modifier.weight(1f)
                    )
                    HomeIconTile(
                        icon = Icons.Default.CalendarMonth,
                        label = "Kalender Hijriyah & Masehi",
                        badgeText = if (calendarEvents.isNotEmpty()) {
                            "${calendarEvents.size} Agenda Kegiatan"
                        } else {
                            "${hijriToday.day} ${hijriToday.monthName}"
                        },
                        testTag = "home_card_calendar",
                        onClick = onOpenDualCalendar,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Compact Role Switcher & Account Assignment Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Pergantian Peran",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (profile.roleEnum == UserRole.ADMIN) {
                                "Pergantian Peran & Penetapan Akun"
                            } else {
                                "Peran Aktif: ${profile.roleEnum.label}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (profile.roleEnum == UserRole.ADMIN) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            UserRole.entries.forEach { role ->
                                val selected = effectiveRole == role
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onPreviewRoleSelected(if (role == UserRole.ADMIN) null else role)
                                    },
                                    label = { Text(role.label) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_switch_role_${role.name}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAccountAssignment,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("home_manage_accounts_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Kelola Akun")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tetapkan Akun Admin / Kepsek / Guru / Orang Tua")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onRefreshRole,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("home_refresh_role_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Segarkan Peran")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sinkronkan Status Peran")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeIconTile(
    icon: ImageVector,
    label: String,
    badgeText: String,
    badgeSuccess: Boolean = false,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MadrasahGold.copy(alpha = 0.75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(2.dp, MadrasahGold),
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = if (badgeSuccess) StatusSuccessContainer else MadrasahGoldContainer
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (badgeSuccess) StatusSuccess else MadrasahGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
    }
}
