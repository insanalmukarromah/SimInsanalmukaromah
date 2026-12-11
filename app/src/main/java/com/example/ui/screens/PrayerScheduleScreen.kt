package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SchoolProfile
import com.example.data.model.UiState
import com.example.data.remote.PrayerCityDto
import com.example.data.remote.PrayerScheduleDataDto
import com.example.domain.HijriCalendar
import com.example.domain.PrayerSlot
import com.example.domain.PrayerTimeHelper
import com.example.notifications.AdzanNotificationManager
import com.example.notifications.AdzanPrayer
import com.example.notifications.AdzanSettings
import com.example.ui.theme.MadrasahBlue
import com.example.ui.theme.MadrasahBlueDark
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.MadrasahGoldContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerScheduleScreen(
    selectedDateKey: String,
    schoolProfile: SchoolProfile,
    citiesState: UiState<List<PrayerCityDto>>,
    selectedCity: PrayerCityDto?,
    scheduleState: UiState<PrayerScheduleDataDto>,
    adzanSettings: AdzanSettings,
    onToggleAdzanMaster: (Boolean) -> Unit,
    onToggleAdzanPrayer: (String, Boolean) -> Unit,
    onSelectCity: (PrayerCityDto) -> Unit,
    onRefresh: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }
    var nowMinutes by remember { mutableIntStateOf(PrayerTimeHelper.currentMinutesOfDay()) }
    var pendingActionAfterPermission by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingActionAfterPermission?.invoke()
        } else {
            onMessage("Izin notifikasi ditolak. Aktifkan izin notifikasi di pengaturan agar Adzan berbunyi.")
        }
        pendingActionAfterPermission = null
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMinutes = PrayerTimeHelper.currentMinutesOfDay()
        }
    }

    val scheduleData = (scheduleState as? UiState.Success)?.data
    val cityName = selectedCity?.lokasi ?: scheduleData?.lokasi ?: "KOTA BANDUNG"

    LaunchedEffect(adzanSettings, scheduleData?.jadwal, cityName) {
        AdzanNotificationManager.syncAlarms(
            context = context,
            jadwal = scheduleData?.jadwal,
            cityName = cityName,
            settings = adzanSettings
        )
    }

    val hijriToday = remember(selectedDateKey, schoolProfile.hijriOffsetDays) {
        HijriCalendar.toHijri(selectedDateKey, schoolProfile.hijriOffsetDays.toInt())
    }
    val gregorianToday = remember(selectedDateKey) {
        HijriCalendar.formatGregorianIndonesian(selectedDateKey)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Lokasi Jadwal Sholat",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedCity?.lokasi ?: "KOTA BANDUNG",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Tervalidasi Kemenag RI",
                                tint = StatusSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Bimas Islam Kementerian Agama RI",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusSuccess
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { showCityPicker = true },
                        enabled = citiesState is UiState.Success,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("change_prayer_city_button")
                    ) {
                        Text("Ganti Kota")
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("refresh_prayer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Segarkan Jadwal Sholat",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        when (scheduleState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Memuat Jadwal Sholat Kemenag RI...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Mosque,
                        title = "Jadwal Sholat Belum Termuat",
                        subtitle = scheduleState.message,
                        actionLabel = "Coba Lagi",
                        onAction = onRefresh
                    )
                }
            }
            is UiState.Success -> {
                val data = scheduleState.data
                val jadwal = data.jadwal
                if (jadwal == null) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Mosque,
                            title = "Data Jadwal Kosong",
                            subtitle = "Tidak ada data jadwal sholat Kemenag RI untuk tanggal ini.",
                            actionLabel = "Muat Ulang",
                            onAction = onRefresh
                        )
                    }
                } else {
                    val isTodaySelected = selectedDateKey == HijriCalendar.todayDateKey()
                    val nextPrayer = if (isTodaySelected) PrayerTimeHelper.findNextPrayer(jadwal, nowMinutes) else null
                    val slots = PrayerTimeHelper.toPrayerSlots(jadwal)

                    item {
                        Card(
                            border = BorderStroke(1.5.dp, MadrasahGold),
                            colors = CardDefaults.cardColors(containerColor = MadrasahBlueDark)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(listOf(MadrasahBlueDark, MadrasahBlue))
                                    )
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${hijriToday.formatted()} • $gregorianToday",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MadrasahGoldContainer
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MadrasahGold
                                    ) {
                                        Text(
                                            text = "Kemenag RI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                if (nextPrayer != null) {
                                    Text(
                                        text = "Waktu Sholat Berikutnya",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFD8EEFC)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${nextPrayer.prayerLabel} • ${nextPrayer.timeText}",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = nextPrayer.formattedCountdown,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MadrasahGoldContainer
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "${data.lokasi} (${data.daerah.ifBlank { "Indonesia" }})",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "Jadwal Imsakiyah & Sholat Fardhu — ${jadwal.tanggal}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFD8EEFC)
                                    )
                                }
                            }
                        }
                    }

                    items(slots, key = { it.key }) { slot ->
                        val isNext = nextPrayer?.prayerKey == slot.key
                        PrayerSlotCard(slot = slot, isHighlighted = isNext)
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, MadrasahGold)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = "Notifikasi Adzan",
                                            tint = MadrasahGold
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Notifikasi Adzan Otomatis",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "Subuh, Syuruq, Dzuhur, Ashar, Maghrib & Isya",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = adzanSettings.masterEnabled,
                                        onCheckedChange = { enable ->
                                            if (!enable) {
                                                onToggleAdzanMaster(false)
                                                onMessage("Notifikasi Adzan dimatikan")
                                            } else if (AdzanNotificationManager.hasNotificationPermission(context) ||
                                                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                                            ) {
                                                onToggleAdzanMaster(true)
                                                onMessage("Pengingat Adzan Kemenag RI diaktifkan")
                                            } else {
                                                pendingActionAfterPermission = {
                                                    onToggleAdzanMaster(true)
                                                    onMessage("Pengingat Adzan Kemenag RI diaktifkan")
                                                }
                                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        modifier = Modifier.testTag("adzan_master_switch")
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AdzanPrayer.entries.forEach { prayer ->
                                        val isEnabled = prayer.key in adzanSettings.enabledPrayerKeys
                                        val prayerTime = when (prayer) {
                                            AdzanPrayer.SUBUH -> jadwal.subuh
                                            AdzanPrayer.SYURUQ -> jadwal.terbit
                                            AdzanPrayer.DZUHUR -> jadwal.dzuhur
                                            AdzanPrayer.ASHAR -> jadwal.ashar
                                            AdzanPrayer.MAGHRIB -> jadwal.maghrib
                                            AdzanPrayer.ISYA -> jadwal.isya
                                        }
                                        FilterChip(
                                            selected = isEnabled,
                                            onClick = { onToggleAdzanPrayer(prayer.key, !isEnabled) },
                                            label = { Text("${prayer.label} ($prayerTime)") },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("adzan_toggle_${prayer.key}"),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = PureWhite
                                            )
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val nextLabel = nextPrayer?.prayerLabel ?: "Dzuhur"
                                        val nextTime = nextPrayer?.timeText ?: jadwal.dzuhur
                                        if (AdzanNotificationManager.hasNotificationPermission(context) ||
                                            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                                        ) {
                                            AdzanNotificationManager.showAdzanNotification(
                                                context = context,
                                                prayerKey = nextPrayer?.prayerKey ?: AdzanPrayer.DZUHUR.key,
                                                prayerLabel = nextLabel,
                                                timeText = nextTime,
                                                cityName = cityName
                                            )
                                            onMessage("Tes notifikasi Adzan $nextLabel dikirim")
                                        } else {
                                            pendingActionAfterPermission = {
                                                AdzanNotificationManager.showAdzanNotification(
                                                    context = context,
                                                    prayerKey = nextPrayer?.prayerKey ?: AdzanPrayer.DZUHUR.key,
                                                    prayerLabel = nextLabel,
                                                    timeText = nextTime,
                                                    cityName = cityName
                                                )
                                                onMessage("Tes notifikasi Adzan $nextLabel dikirim")
                                            }
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("test_adzan_notification_button")
                                ) {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = "Tes Notifikasi")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Tes Notifikasi Adzan Sekarang")
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MadrasahGoldContainer),
                            border = BorderStroke(1.dp, MadrasahGold)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mosque,
                                    contentDescription = "Pengingat Yaumiyah",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Data jadwal sholat di atas bersumber resmi dari Direktorat Jenderal Bimas Islam Kementerian Agama Republik Indonesia dan selaras dengan ceklis Ibadah Yaumiyah santri.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker && citiesState is UiState.Success) {
        CityPickerDialog(
            cities = citiesState.data,
            selectedCityId = selectedCity?.id,
            onDismiss = { showCityPicker = false },
            onSelect = { city ->
                showCityPicker = false
                onSelectCity(city)
            }
        )
    }
}

@Composable
private fun PrayerSlotCard(
    slot: PrayerSlot,
    isHighlighted: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) MadrasahGold else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = slot.label,
                tint = if (isHighlighted) MadrasahGold else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = slot.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (slot.isFardhu) "Sholat Wajib" else "Waktu Sunnah / Imsakiyah",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isHighlighted) {
                Surface(
                    color = StatusSuccessContainer,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "Berikutnya",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusSuccess,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = slot.timeText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CityPickerDialog(
    cities: List<PrayerCityDto>,
    selectedCityId: String?,
    onDismiss: () -> Unit,
    onSelect: (PrayerCityDto) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(cities, query) {
        val q = query.trim()
        val list = if (q.isEmpty()) cities else cities.filter { it.lokasi.contains(q, ignoreCase = true) }
        list.take(60)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Kota/Kabupaten (Kemenag RI)") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Cari nama kota/kabupaten...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari Kota") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered, key = { it.id }) { city ->
                        val isSelected = city.id == selectedCityId
                        Surface(
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(city) }
                        ) {
                            Text(
                                text = city.lokasi,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
