package com.example.ui.screens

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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.local.QuranHancaBookmark
import com.example.data.model.UiState
import com.example.data.remote.AyahDto
import com.example.data.remote.QariOption
import com.example.data.remote.SurahDetailDto
import com.example.data.remote.SurahSummaryDto
import com.example.domain.PrayerTimeHelper
import com.example.ui.theme.MadrasahBlue
import com.example.ui.theme.MadrasahBlueDark
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.MadrasahGoldContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer

@Composable
fun QuranScreen(
    surahsState: UiState<List<SurahSummaryDto>>,
    surahDetailState: UiState<SurahDetailDto>?,
    selectedQari: QariOption,
    autoPlayNext: Boolean,
    audioState: AudioPlaybackState,
    hancaBookmark: QuranHancaBookmark?,
    pendingScrollToAyah: Int?,
    onRetrySurahs: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenHancaBookmark: (QuranHancaBookmark) -> Unit,
    onClearHancaBookmark: () -> Unit,
    onMarkHancaBookmark: (SurahDetailDto, Int) -> Unit,
    onRequestJumpToHanca: (Int) -> Unit,
    onConsumedScrollToAyah: () -> Unit,
    onRetrySurahDetail: () -> Unit,
    onCloseSurahDetail: () -> Unit,
    onSelectQari: (QariOption) -> Unit,
    onToggleAutoPlay: (Boolean) -> Unit,
    onPlayFullSurah: (SurahDetailDto) -> Unit,
    onPlayAyah: (SurahDetailDto, AyahDto) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStepAyah: (Int) -> Unit,
    onStopAudio: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            if (surahDetailState == null) {
                SurahCatalogContent(
                    surahsState = surahsState,
                    hancaBookmark = hancaBookmark,
                    onRetry = onRetrySurahs,
                    onSelectSurah = { onOpenSurah(it.nomor) },
                    onOpenHanca = onOpenHancaBookmark,
                    onClearHanca = onClearHancaBookmark
                )
            } else {
                SurahReaderContent(
                    detailState = surahDetailState,
                    selectedQari = selectedQari,
                    autoPlayNext = autoPlayNext,
                    audioState = audioState,
                    hancaBookmark = hancaBookmark,
                    pendingScrollToAyah = pendingScrollToAyah,
                    onBack = onCloseSurahDetail,
                    onRetry = onRetrySurahDetail,
                    onSelectQari = onSelectQari,
                    onToggleAutoPlay = onToggleAutoPlay,
                    onMarkHanca = onMarkHancaBookmark,
                    onJumpToHanca = onRequestJumpToHanca,
                    onConsumedScrollToAyah = onConsumedScrollToAyah,
                    onPlayFullSurah = onPlayFullSurah,
                    onPlayAyah = onPlayAyah
                )
            }
        }

        if (audioState.hasActiveTrack || audioState.errorMessage != null) {
            MiniAudioPlayerBar(
                audioState = audioState,
                onTogglePlayPause = onTogglePlayPause,
                onPrevAyah = { onStepAyah(-1) },
                onNextAyah = { onStepAyah(1) },
                onStop = onStopAudio
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahCatalogContent(
    surahsState: UiState<List<SurahSummaryDto>>,
    hancaBookmark: QuranHancaBookmark?,
    onRetry: () -> Unit,
    onSelectSurah: (SurahSummaryDto) -> Unit,
    onOpenHanca: (QuranHancaBookmark) -> Unit,
    onClearHanca: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(0) } // 0=Semua, 1=Juz Amma, 2=Makkiyah, 3=Madaniyah

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MadrasahGold.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(MadrasahBlueDark, MadrasahBlue)
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MadrasahGoldContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Al-Qur'an Digital",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Al-Qur'an Digital & Murottal",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Tervalidasi Kemenag RI",
                                tint = MadrasahGoldContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Terjemah Bahasa Indonesia Resmi Kemenag RI",
                                style = MaterialTheme.typography.bodySmall,
                                color = MadrasahGoldContainer
                            )
                        }
                    }
                }
            }
        }

        if (hancaBookmark != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MadrasahGoldContainer),
                    border = BorderStroke(1.5.dp, MadrasahGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_catalog_hanca_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Tanda Hanca Bacaan",
                            tint = MadrasahGold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tanda Hanca Bacaan",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = hancaBookmark.shortLabel(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (hancaBookmark.updatedAtLabel.isNotBlank()) {
                                Text(
                                    text = "Ditandai: ${hancaBookmark.updatedAtLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onClearHanca,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Tanda Hanca",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onOpenHanca(hancaBookmark) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quran_continue_hanca_button")
                        ) {
                            Text("Lanjut")
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cari surat (contoh: Al-Fatihah, Yasin, 36)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input")
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = filterMode == 0,
                    onClick = { filterMode = 0 },
                    label = { Text("Semua (114)") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = filterMode == 1,
                    onClick = { filterMode = 1 },
                    label = { Text("Juz 'Amma") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = filterMode == 2,
                    onClick = { filterMode = 2 },
                    label = { Text("Makkiyah") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                FilterChip(
                    selected = filterMode == 3,
                    onClick = { filterMode = 3 },
                    label = { Text("Madaniyah") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }

        when (surahsState) {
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
                                text = "Memuat 114 Surat Al-Qur'an (Kemenag RI)...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = "Gagal Memuat Al-Qur'an",
                        subtitle = surahsState.message,
                        actionLabel = "Coba Lagi",
                        onAction = onRetry
                    )
                }
            }
            is UiState.Success -> {
                val filtered = surahsState.data.filter { s ->
                    val matchesFilter = when (filterMode) {
                        1 -> s.nomor >= 78
                        2 -> s.tempatTurun.equals("Mekah", ignoreCase = true)
                        3 -> s.tempatTurun.equals("Madinah", ignoreCase = true)
                        else -> true
                    }
                    val q = searchQuery.trim()
                    val matchesQuery = q.isEmpty() ||
                        s.namaLatin.contains(q, ignoreCase = true) ||
                        s.arti.contains(q, ignoreCase = true) ||
                        s.nomor.toString() == q
                    matchesFilter && matchesQuery
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Search,
                            title = "Surat Tidak Ditemukan",
                            subtitle = "Coba gunakan kata kunci nama surat atau nomor surat lainnya."
                        )
                    }
                } else {
                    items(filtered, key = { it.nomor }) { surah ->
                        val hancaAyah = hancaBookmark?.takeIf { it.surahNumber == surah.nomor }?.ayahNumber
                        SurahSummaryCard(
                            surah = surah,
                            hancaAyah = hancaAyah,
                            onClick = { onSelectSurah(surah) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahSummaryCard(
    surah: SurahSummaryDto,
    hancaAyah: Int?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("surah_card_${surah.nomor}"),
        colors = CardDefaults.cardColors(
            containerColor = if (hancaAyah != null) MadrasahGoldContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(if (hancaAyah != null) 1.5.dp else 1.dp, if (hancaAyah != null) MadrasahGold else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.5.dp, MadrasahGold),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = surah.nomor.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.namaLatin,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${surah.arti} • ${surah.jumlahAyat} Ayat • ${surah.tempatTurun}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (hancaAyah != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = MadrasahGold,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "Tanda Hanca",
                                tint = PureWhite,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Hanca: Ayat $hancaAyah",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = surah.nama,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahReaderContent(
    detailState: UiState<SurahDetailDto>,
    selectedQari: QariOption,
    autoPlayNext: Boolean,
    audioState: AudioPlaybackState,
    hancaBookmark: QuranHancaBookmark?,
    pendingScrollToAyah: Int?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSelectQari: (QariOption) -> Unit,
    onToggleAutoPlay: (Boolean) -> Unit,
    onMarkHanca: (SurahDetailDto, Int) -> Unit,
    onJumpToHanca: (Int) -> Unit,
    onConsumedScrollToAyah: () -> Unit,
    onPlayFullSurah: (SurahDetailDto) -> Unit,
    onPlayAyah: (SurahDetailDto, AyahDto) -> Unit
) {
    var showLatin by remember { mutableStateOf(true) }
    var largeArabic by remember { mutableStateOf(false) }
    var showQariMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("quran_back_to_list_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali ke Daftar Surat",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    val title = (detailState as? UiState.Success)?.data?.namaLatin ?: "Memuat Surat"
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Terjemah Resmi Kementerian Agama RI",
                        style = MaterialTheme.typography.labelSmall,
                        color = MadrasahGold
                    )
                }
                Box {
                    OutlinedButton(
                        onClick = { showQariMenu = true },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Pilih Qari",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedQari.displayName.substringAfterLast(" "),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    DropdownMenu(
                        expanded = showQariMenu,
                        onDismissRequest = { showQariMenu = false }
                    ) {
                        QariOption.entries.forEach { qari ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (qari == selectedQari) "✓ ${qari.displayName}" else qari.displayName
                                    )
                                },
                                onClick = {
                                    showQariMenu = false
                                    onSelectQari(qari)
                                }
                            )
                        }
                    }
                }
            }
        }

        when (detailState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Memuat ayat & audio murottal...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = "Gagal Memuat Surat",
                        subtitle = detailState.message,
                        actionLabel = "Muat Ulang",
                        onAction = onRetry
                    )
                }
            }
            is UiState.Success -> {
                val surah = detailState.data
                val isPlayingFull = audioState.surahNumber == surah.nomor && audioState.ayahNumber == null && audioState.isPlaying
                val isPreparingFull = audioState.surahNumber == surah.nomor && audioState.ayahNumber == null && audioState.isPreparing
                val surahHancaAyah = hancaBookmark?.takeIf { it.surahNumber == surah.nomor }?.ayahNumber

                LaunchedEffect(surah.nomor, surah.ayat.size, pendingScrollToAyah) {
                    val target = pendingScrollToAyah
                    if (target != null && surah.ayat.isNotEmpty()) {
                        val idx = surah.ayat.indexOfFirst { it.nomorAyat == target }
                        if (idx >= 0) {
                            listState.animateScrollToItem(2 + idx)
                        }
                        onConsumedScrollToAyah()
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MadrasahBlueDark),
                            border = BorderStroke(1.5.dp, MadrasahGold)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = surah.nama,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MadrasahGoldContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${surah.nomor}. ${surah.namaLatin} (${surah.arti})",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${surah.tempatTurun} • ${surah.jumlahAyat} Ayat • Qari: ${selectedQari.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = pureLightBlueText(),
                                    textAlign = TextAlign.Center
                                )
                                val cleanDesc = remember(surah.deskripsi) {
                                    PrayerTimeHelper.stripHtmlTags(surah.deskripsi)
                                }
                                if (cleanDesc.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = cleanDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = pureLightBlueText(),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { onPlayFullSurah(surah) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MadrasahGold,
                                        contentColor = PureWhite
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("play_full_surah_button")
                                ) {
                                    if (isPreparingFull) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = PureWhite,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Menyiapkan Audio...")
                                    } else {
                                        Icon(
                                            imageVector = if (isPlayingFull) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Putar Surat Penuh"
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(if (isPlayingFull) "Jeda Murottal Full Surat" else "Putar Murottal Full Surat")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = showLatin,
                                onClick = { showLatin = !showLatin },
                                label = { Text("Transliterasi Latin") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = largeArabic,
                                onClick = { largeArabic = !largeArabic },
                                label = { Text(if (largeArabic) "Arab: Besar" else "Arab: Normal") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = autoPlayNext,
                                onClick = { onToggleAutoPlay(!autoPlayNext) },
                                label = { Text("Putar Ayat Berurutan") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            if (surahHancaAyah != null) {
                                OutlinedButton(
                                    onClick = { onJumpToHanca(surahHancaAyah) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("jump_to_hanca_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = "Ke Hanca",
                                        tint = MadrasahGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ke Hanca (Ayat $surahHancaAyah)")
                                }
                            }
                        }
                    }

                    items(surah.ayat, key = { it.nomorAyat }) { ayah ->
                        val isActiveAyah = audioState.surahNumber == surah.nomor && audioState.ayahNumber == ayah.nomorAyat
                        val isHanca = surahHancaAyah == ayah.nomorAyat
                        AyahCard(
                            ayah = ayah,
                            showLatin = showLatin,
                            largeArabic = largeArabic,
                            isActive = isActiveAyah,
                            isPlaying = isActiveAyah && audioState.isPlaying,
                            isPreparing = isActiveAyah && audioState.isPreparing,
                            isHanca = isHanca,
                            onMarkHanca = { onMarkHanca(surah, ayah.nomorAyat) },
                            onPlayClick = { onPlayAyah(surah, ayah) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahCard(
    ayah: AyahDto,
    showLatin: Boolean,
    largeArabic: Boolean,
    isActive: Boolean,
    isPlaying: Boolean,
    isPreparing: Boolean,
    isHanca: Boolean,
    onMarkHanca: () -> Unit,
    onPlayClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = when {
                isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                isHanca -> MadrasahGoldContainer.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isActive || isHanca) 1.5.dp else 1.dp,
            color = if (isActive || isHanca) MadrasahGold else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isActive || isHanca) MadrasahGoldContainer else MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MadrasahGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (isHanca) "Ayat ${ayah.nomorAyat} • Hanca" else "Ayat ${ayah.nomorAyat}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isHanca) MadrasahGold else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onMarkHanca,
                        border = BorderStroke(1.dp, if (isHanca) MadrasahGold else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("mark_hanca_ayah_${ayah.nomorAyat}")
                    ) {
                        Icon(
                            imageVector = if (isHanca) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Tandai Hanca Ayat ${ayah.nomorAyat}",
                            tint = if (isHanca) MadrasahGold else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isHanca) "Hanca" else "Tandai",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isHanca) MadrasahGold else MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    IconButton(
                        onClick = onPlayClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("play_ayah_${ayah.nomorAyat}")
                    ) {
                        if (isPreparing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Jeda Ayat ${ayah.nomorAyat}" else "Putar Ayat ${ayah.nomorAyat}",
                                tint = if (isActive) MadrasahGold else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = ayah.teksArab,
                    fontSize = if (largeArabic) 30.sp else 25.sp,
                    lineHeight = if (largeArabic) 48.sp else 40.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (showLatin && ayah.teksLatin.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.teksLatin,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = ayah.teksIndonesia,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MiniAudioPlayerBar(
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        color = MadrasahBlueDark,
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, MadrasahGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (audioState.errorMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = audioState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MadrasahGoldContainer,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onStop, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = PureWhite)
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MadrasahGold,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Pemutar Audio",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val trackTitle = if (audioState.ayahNumber != null) {
                        "${audioState.surahName} • Ayat ${audioState.ayahNumber}"
                    } else {
                        "${audioState.surahName} • Full Surat"
                    }
                    Text(
                        text = trackTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (audioState.isPreparing) "Memuat audio..." else audioState.qariName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MadrasahGoldContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (audioState.ayahNumber != null) {
                    IconButton(onClick = onPrevAyah, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Ayat Sebelumnya", tint = PureWhite)
                    }
                }
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.minimumInteractiveComponentSize()) {
                    if (audioState.isPreparing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "Jeda" else "Putar",
                            tint = PureWhite
                        )
                    }
                }
                if (audioState.ayahNumber != null) {
                    IconButton(onClick = onNextAyah, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Ayat Berikutnya", tint = PureWhite)
                    }
                }
                IconButton(onClick = onStop, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Default.Stop, contentDescription = "Hentikan Audio", tint = MadrasahGoldContainer)
                }
            }
        }
    }
}

@Composable
private fun pureLightBlueText() = androidx.compose.ui.graphics.Color(0xFFDCEEFB)
