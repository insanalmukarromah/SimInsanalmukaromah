package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import com.example.util.StudentPhotoHelper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttendanceStatus
import com.example.data.model.HancaStatus
import com.example.data.model.SchoolProfile
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.domain.HijriCalendar
import com.example.domain.NarrativeFormatter
import com.example.ui.theme.MadrasahBlue
import com.example.ui.theme.MadrasahBlueDark
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.MadrasahGoldContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusAlertContainer
import com.example.ui.theme.StatusRepeat
import com.example.ui.theme.StatusRepeatContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer

@Composable
fun MadrasahTopHeader(
    profile: UserProfile,
    effectiveRole: UserRole,
    schoolProfile: SchoolProfile,
    selectedDateKey: String,
    isSubstituteMode: Boolean,
    substituteClassName: String?,
    showHomeButton: Boolean = false,
    onNavigateHome: () -> Unit = {},
    onDateShift: (Int) -> Unit,
    onOpenDualCalendar: () -> Unit,
    onPreviewRoleSelected: (UserRole?) -> Unit,
    onRefreshRole: () -> Unit,
    onExitSubstituteMode: () -> Unit,
    onSignOut: () -> Unit
) {
    val hijri = remember(selectedDateKey, schoolProfile.hijriOffsetDays) {
        HijriCalendar.toHijri(selectedDateKey, schoolProfile.hijriOffsetDays.toInt())
    }
    val gregorianLabel = remember(selectedDateKey) {
        HijriCalendar.formatGregorianIndonesian(selectedDateKey)
    }
    var showRoleMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(listOf(MadrasahBlueDark, MadrasahBlue))
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = PureWhite,
                border = BorderStroke(2.dp, MadrasahGold),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(enabled = showHomeButton, onClick = onNavigateHome)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_insan_al_mukaromah),
                    contentDescription = "Logo Insan Al Mukaromah",
                    modifier = Modifier
                        .padding(4.dp)
                        .clip(CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = schoolProfile.schoolName,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${profile.displayName} • ${effectiveRole.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD8EEFC),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (profile.roleEnum == UserRole.ADMIN) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MadrasahGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, MadrasahGoldContainer),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { showRoleMenu = true }
                            .testTag("admin_role_preview_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Ganti Peran",
                                tint = MadrasahGoldContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Peran",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MadrasahGoldContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showRoleMenu,
                        onDismissRequest = { showRoleMenu = false }
                    ) {
                        UserRole.entries.forEach { targetRole ->
                            val isSelected = effectiveRole == targetRole
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (targetRole == UserRole.ADMIN) {
                                            "Mode Admin (Utama)"
                                        } else {
                                            "Beralih ke: ${targetRole.label}"
                                        }
                                    )
                                },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Aktif",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                } else null,
                                onClick = {
                                    showRoleMenu = false
                                    onPreviewRoleSelected(if (targetRole == UserRole.ADMIN) null else targetRole)
                                }
                            )
                        }
                    }
                }
            } else {
                IconButton(
                    onClick = onRefreshRole,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_role_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Segarkan Peran Akun",
                        tint = MadrasahGoldContainer
                    )
                }
            }

            if (showHomeButton) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MadrasahGoldContainer),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onNavigateHome)
                        .testTag("header_home_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Kembali ke Home",
                            tint = MadrasahGoldContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Home",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite
                        )
                    }
                }
            }

            IconButton(
                onClick = onSignOut,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Keluar Akun",
                    tint = PureWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Dual-Date Strip (Masehi & Hijriyah)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = PureWhite.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, MadrasahGold.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onDateShift(-1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("prev_day_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Hari Sebelumnya",
                        tint = PureWhite
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenDualCalendar)
                        .padding(vertical = 2.dp)
                        .testTag("header_dual_calendar_button"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Kalender Dual-Date",
                            tint = MadrasahGoldContainer,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = hijri.formatted(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MadrasahGoldContainer
                        )
                        if (hijri.isRamadhan) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MadrasahGold
                            ) {
                                Text(
                                    text = "Ramadhan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = gregorianLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE3F2FD)
                    )
                }
                IconButton(
                    onClick = { onDateShift(1) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("next_day_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Hari Berikutnya",
                        tint = PureWhite
                    )
                }
            }
        }

        if (isSubstituteMode) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MadrasahGoldContainer,
                border = BorderStroke(1.dp, MadrasahGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Mode Guru Pengganti",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Mode Guru Pengganti Aktif (${substituteClassName ?: "Kelas"})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onExitSubstituteMode) {
                        Text("Tutup")
                    }
                }
            }
        }
    }
}

@Composable
fun HancaStatusBadge(status: HancaStatus) {
    val (bg, fg) = when (status) {
        HancaStatus.LANCAR -> StatusSuccessContainer to StatusSuccess
        HancaStatus.BELUM_LANCAR -> StatusWarningContainer to StatusWarning
        HancaStatus.DIULANGI -> StatusRepeatContainer to StatusRepeat
        HancaStatus.PERLU_BIMBINGAN -> StatusAlertContainer to StatusAlert
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.3f))
    ) {
        Text(
            text = status.label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AttendanceStatusBadge(status: AttendanceStatus) {
    val (bg, fg) = when (status) {
        AttendanceStatus.HADIR -> StatusSuccessContainer to StatusSuccess
        AttendanceStatus.IZIN -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        AttendanceStatus.SAKIT -> StatusWarningContainer to StatusWarning
        AttendanceStatus.ALPA -> StatusAlertContainer to StatusAlert
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = status.label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttendanceQuickChips(
    selected: AttendanceStatus?,
    onSelect: (AttendanceStatus) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AttendanceStatus.entries.forEach { status ->
            val isSelected = selected == status
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(status) },
                label = { Text(status.label) },
                modifier = Modifier.heightIn(min = 48.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
fun ClosingPrayerCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MadrasahGoldContainer),
        border = BorderStroke(1.5.dp, MadrasahGold),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Doa Penutup",
                    tint = MadrasahGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Do'a & Harapan Madrasah",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "“${NarrativeFormatter.CLOSING_PRAYER_MESSAGE}”",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = onAction,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun StatMetricCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun StudentAvatar(
    fullName: String,
    photoBase64: String,
    gender: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(photoBase64) {
        StudentPhotoHelper.decodeBase64ToImageBitmap(photoBase64)
    }
    val initials = remember(fullName) {
        fullName.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "S" }
    }
    Surface(
        shape = CircleShape,
        color = if (gender == "P") MadrasahGoldContainer else MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MadrasahGold),
        modifier = modifier.size(size)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto Profil $fullName",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = initials,
                    style = if (size >= 56.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (gender == "P") MadrasahGold else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

