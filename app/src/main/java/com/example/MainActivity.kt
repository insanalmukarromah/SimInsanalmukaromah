package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.QuranBookmarkStore
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.MadrasahReadRepository
import com.example.data.repository.MadrasahWriteRepository
import com.example.data.repository.signOutUser
import com.example.domain.HijriCalendar
import com.example.notifications.AdzanNotificationManager
import com.example.notifications.AdzanPreferencesStore
import com.example.ui.screens.AdminWorkspaceScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DualDateCalendarDialog
import com.example.ui.screens.EmptyStateCard
import com.example.ui.screens.HeadmasterWorkspaceScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MadrasahTopHeader
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.PrayerScheduleScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.TeacherWorkspaceScreen
import com.example.ui.theme.InsanAlMukaromahTheme
import com.example.ui.viewmodel.IslamicContentViewModel
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppDestination(
    val label: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Default.Home, "nav_home"),
    MADRASAH("Madrasah", Icons.Default.School, "nav_madrasah"),
    QURAN("Al-Qur'an", Icons.AutoMirrored.Filled.MenuBook, "nav_quran"),
    PRAYER("Jadwal Sholat", Icons.Default.Mosque, "nav_prayer")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            InsanAlMukaromahTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedMadrasahApp(currentUserId = user.uid)
        }
    }
}

@Composable
fun AuthenticatedMadrasahApp(currentUserId: String) {
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    readRepo = MadrasahReadRepository(db),
                    writeRepo = MadrasahWriteRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val islamicViewModel: IslamicContentViewModel = viewModel(
        key = "islamic_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                IslamicContentViewModel(
                    bookmarkStore = QuranBookmarkStore(app, currentUserId),
                    adzanPrefsStore = AdzanPreferencesStore(app)
                )
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    var activeDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var showDualCalendarDialog by rememberSaveable { mutableStateOf(false) }
    var adminInitialTab by rememberSaveable { mutableIntStateOf(0) }

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val schoolProfile by viewModel.schoolProfile.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val selectedClassId by viewModel.selectedClassId.collectAsStateWithLifecycle()
    val previewRole by viewModel.previewRole.collectAsStateWithLifecycle()
    val substituteClassId by viewModel.substituteClassId.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val classesState by viewModel.classesState.collectAsStateWithLifecycle()
    val teachersState by viewModel.teachersState.collectAsStateWithLifecycle()
    val studentsState by viewModel.studentsState.collectAsStateWithLifecycle()
    val sarprasState by viewModel.sarprasState.collectAsStateWithLifecycle()
    val syllabusState by viewModel.syllabusState.collectAsStateWithLifecycle()
    val calendarState by viewModel.calendarState.collectAsStateWithLifecycle()
    val teacherAttState by viewModel.teacherAttendanceState.collectAsStateWithLifecycle()
    val studentAttState by viewModel.studentAttendanceState.collectAsStateWithLifecycle()
    val hancaState by viewModel.hancaState.collectAsStateWithLifecycle()
    val learningState by viewModel.learningProgressState.collectAsStateWithLifecycle()
    val yaumiyahState by viewModel.yaumiyahState.collectAsStateWithLifecycle()
    val ramadhanState by viewModel.ramadhanState.collectAsStateWithLifecycle()
    val raporState by viewModel.raporState.collectAsStateWithLifecycle()
    val allUsersState by viewModel.allUsersState.collectAsStateWithLifecycle()
    val roleAssignmentsState by viewModel.roleAssignmentsState.collectAsStateWithLifecycle()

    val surahsState by islamicViewModel.surahsState.collectAsStateWithLifecycle()
    val surahDetailState by islamicViewModel.surahDetailState.collectAsStateWithLifecycle()
    val selectedQari by islamicViewModel.selectedQari.collectAsStateWithLifecycle()
    val autoPlayNext by islamicViewModel.autoPlayNextAyah.collectAsStateWithLifecycle()
    val audioState by islamicViewModel.audioState.collectAsStateWithLifecycle()
    val hancaBookmark by islamicViewModel.hancaBookmark.collectAsStateWithLifecycle()
    val pendingScrollToAyah by islamicViewModel.pendingScrollToAyah.collectAsStateWithLifecycle()
    val adzanSettings by islamicViewModel.adzanSettings.collectAsStateWithLifecycle()
    val citiesState by islamicViewModel.citiesState.collectAsStateWithLifecycle()
    val selectedCity by islamicViewModel.selectedCity.collectAsStateWithLifecycle()
    val prayerScheduleState by islamicViewModel.prayerScheduleState.collectAsStateWithLifecycle()

    LaunchedEffect(activeDestination) {
        if (activeDestination == AppDestination.QURAN) {
            islamicViewModel.ensureSurahsLoaded()
        }
    }

    LaunchedEffect(profileState, activeDestination, selectedDateKey) {
        if (profileState is UiState.Success &&
            (activeDestination == AppDestination.HOME || activeDestination == AppDestination.PRAYER)
        ) {
            islamicViewModel.reloadPrayerForDate(selectedDateKey)
        }
    }

    val loadedPrayerData = (prayerScheduleState as? UiState.Success)?.data
    LaunchedEffect(adzanSettings, loadedPrayerData) {
        if (loadedPrayerData != null) {
            AdzanNotificationManager.syncAlarms(
                context = context,
                jadwal = loadedPrayerData.jadwal,
                cityName = loadedPrayerData.lokasi,
                settings = adzanSettings
            )
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val canNavigateBack = showDualCalendarDialog ||
        (activeDestination == AppDestination.QURAN && surahDetailState != null) ||
        activeDestination != AppDestination.HOME ||
        substituteClassId != null ||
        previewRole != null

    BackHandler(enabled = canNavigateBack) {
        when {
            showDualCalendarDialog -> {
                showDualCalendarDialog = false
            }
            activeDestination == AppDestination.QURAN && surahDetailState != null -> {
                islamicViewModel.closeSurahDetail()
            }
            activeDestination != AppDestination.HOME -> {
                activeDestination = AppDestination.HOME
            }
            substituteClassId != null -> {
                viewModel.setSubstituteClassId(null)
            }
            previewRole != null -> {
                viewModel.setPreviewRole(null)
            }
        }
    }

    val showNavigation = profileState is UiState.Success

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showNavigation && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        AppDestination.entries.forEach { dest ->
                            NavigationBarItem(
                                selected = activeDestination == dest,
                                onClick = { activeDestination = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showNavigation && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { dest ->
                            NavigationRailItem(
                                selected = activeDestination == dest,
                                onClick = { activeDestination = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 860.dp)
                    ) {
                        when (val pState = profileState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "Memuat data Madrasah Insan Al Mukaromah...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                            }
                        }
                    }
                    is UiState.Error -> {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(
                                icon = Icons.Default.ErrorOutline,
                                title = "Terjadi Kendala Koneksi",
                                subtitle = pState.message,
                                actionLabel = "Keluar & Masuk Ulang",
                                onAction = { signOutUser(credentialManager, scope) }
                            )
                        }
                    }
                    is UiState.Success -> {
                        val profile = pState.data ?: UserProfile(userId = currentUserId)
                        val effectiveRole = if (profile.roleEnum == UserRole.ADMIN && previewRole != null) {
                            previewRole!!
                        } else {
                            profile.roleEnum
                        }

                        val classes = (classesState as? UiState.Success)?.data.orEmpty()
                        val teachers = (teachersState as? UiState.Success)?.data.orEmpty()
                        val students = (studentsState as? UiState.Success)?.data.orEmpty()
                        val sarpras = (sarprasState as? UiState.Success)?.data.orEmpty()
                        val syllabus = (syllabusState as? UiState.Success)?.data.orEmpty()
                        val calendar = (calendarState as? UiState.Success)?.data.orEmpty()
                        val teacherAtt = (teacherAttState as? UiState.Success)?.data.orEmpty()
                        val studentAtt = (studentAttState as? UiState.Success)?.data.orEmpty()
                        val hanca = (hancaState as? UiState.Success)?.data.orEmpty()
                        val learning = (learningState as? UiState.Success)?.data.orEmpty()
                        val yaumiyah = (yaumiyahState as? UiState.Success)?.data.orEmpty()
                        val ramadhanLogs = (ramadhanState as? UiState.Success)?.data.orEmpty()
                        val rapor = (raporState as? UiState.Success)?.data.orEmpty()
                        val allUsers = (allUsersState as? UiState.Success)?.data.orEmpty()
                        val roleAssignments = (roleAssignmentsState as? UiState.Success)?.data.orEmpty()

                        val subClassName = classes.firstOrNull { it.id == substituteClassId }?.name
                        val isSubMode = substituteClassId != null

                        MadrasahTopHeader(
                            profile = profile,
                            effectiveRole = effectiveRole,
                            schoolProfile = schoolProfile,
                            selectedDateKey = selectedDateKey,
                            isSubstituteMode = isSubMode,
                            substituteClassName = subClassName,
                            showHomeButton = activeDestination != AppDestination.HOME,
                            onNavigateHome = { activeDestination = AppDestination.HOME },
                            onDateShift = { delta ->
                                viewModel.selectDate(HijriCalendar.shiftDateKey(selectedDateKey, delta))
                            },
                            onOpenDualCalendar = { showDualCalendarDialog = true },
                            onPreviewRoleSelected = { role ->
                                viewModel.setSubstituteClassId(null)
                                viewModel.setPreviewRole(role)
                            },
                            onRefreshRole = viewModel::refreshRoleProfile,
                            onExitSubstituteMode = { viewModel.setSubstituteClassId(null) },
                            onSignOut = { signOutUser(credentialManager, scope) }
                        )

                        if (showDualCalendarDialog) {
                            DualDateCalendarDialog(
                                selectedDateKey = selectedDateKey,
                                hijriOffsetDays = schoolProfile.hijriOffsetDays.toInt(),
                                events = calendar,
                                onSelectDate = { dateKey -> viewModel.selectDate(dateKey) },
                                onDismiss = { showDualCalendarDialog = false },
                                onNavigateHome = if (activeDestination != AppDestination.HOME) {
                                    { activeDestination = AppDestination.HOME }
                                } else null
                            )
                        }

                        when (activeDestination) {
                            AppDestination.HOME -> HomeScreen(
                                profile = profile,
                                effectiveRole = effectiveRole,
                                schoolProfile = schoolProfile,
                                selectedDateKey = selectedDateKey,
                                calendarEvents = calendar,
                                hancaBookmark = hancaBookmark,
                                prayerScheduleState = prayerScheduleState,
                                adzanSettings = adzanSettings,
                                onOpenMadrasah = {
                                    adminInitialTab = 0
                                    activeDestination = AppDestination.MADRASAH
                                },
                                onOpenAccountAssignment = {
                                    viewModel.setSubstituteClassId(null)
                                    viewModel.setPreviewRole(null)
                                    adminInitialTab = 2
                                    activeDestination = AppDestination.MADRASAH
                                },
                                onOpenQuran = {
                                    islamicViewModel.ensureSurahsLoaded()
                                    activeDestination = AppDestination.QURAN
                                },
                                onResumeHanca = { bm ->
                                    islamicViewModel.ensureSurahsLoaded()
                                    islamicViewModel.openSurahAtHanca(bm)
                                    activeDestination = AppDestination.QURAN
                                },
                                onOpenPrayerSchedule = {
                                    activeDestination = AppDestination.PRAYER
                                },
                                onOpenDualCalendar = { showDualCalendarDialog = true },
                                onPreviewRoleSelected = { role ->
                                    viewModel.setSubstituteClassId(null)
                                    viewModel.setPreviewRole(role)
                                },
                                onRefreshRole = viewModel::refreshRoleProfile
                            )
                            AppDestination.QURAN -> QuranScreen(
                                surahsState = surahsState,
                                surahDetailState = surahDetailState,
                                selectedQari = selectedQari,
                                autoPlayNext = autoPlayNext,
                                audioState = audioState,
                                hancaBookmark = hancaBookmark,
                                pendingScrollToAyah = pendingScrollToAyah,
                                onRetrySurahs = { islamicViewModel.ensureSurahsLoaded(forceRefresh = true) },
                                onOpenSurah = { nomor -> islamicViewModel.openSurah(nomor) },
                                onOpenHancaBookmark = { bm -> islamicViewModel.openSurahAtHanca(bm) },
                                onClearHancaBookmark = {
                                    islamicViewModel.clearHancaBookmark()
                                    viewModel.showMessage("Tanda hanca bacaan dihapus")
                                },
                                onMarkHancaBookmark = { surah, ayahNo ->
                                    islamicViewModel.markHancaBookmark(surah, ayahNo)
                                    viewModel.showMessage("Tanda hanca disimpan: QS. ${surah.namaLatin} Ayat $ayahNo")
                                },
                                onRequestJumpToHanca = islamicViewModel::requestScrollToAyah,
                                onConsumedScrollToAyah = islamicViewModel::consumePendingScrollToAyah,
                                onRetrySurahDetail = islamicViewModel::retryOpenSurah,
                                onCloseSurahDetail = islamicViewModel::closeSurahDetail,
                                onSelectQari = islamicViewModel::selectQari,
                                onToggleAutoPlay = islamicViewModel::toggleAutoPlayNext,
                                onPlayFullSurah = islamicViewModel::playFullSurah,
                                onPlayAyah = islamicViewModel::playAyah,
                                onTogglePlayPause = islamicViewModel::toggleAudioPlayPause,
                                onStepAyah = islamicViewModel::stepAyah,
                                onStopAudio = islamicViewModel::stopAudio
                            )
                            AppDestination.PRAYER -> PrayerScheduleScreen(
                                selectedDateKey = selectedDateKey,
                                schoolProfile = schoolProfile,
                                citiesState = citiesState,
                                selectedCity = selectedCity,
                                scheduleState = prayerScheduleState,
                                adzanSettings = adzanSettings,
                                onToggleAdzanMaster = islamicViewModel::setAdzanMasterEnabled,
                                onToggleAdzanPrayer = islamicViewModel::toggleAdzanPrayer,
                                onSelectCity = { city -> islamicViewModel.selectCity(city, selectedDateKey) },
                                onRefresh = { islamicViewModel.reloadPrayerForDate(selectedDateKey, forceRefresh = true) },
                                onMessage = viewModel::showMessage
                            )
                            AppDestination.MADRASAH -> if (isSubMode) {
                                TeacherWorkspaceScreen(
                                    classes = classes,
                                    students = students,
                                    syllabusItems = syllabus,
                                    selectedClassId = substituteClassId,
                                    selectedDateKey = selectedDateKey,
                                    schoolProfile = schoolProfile,
                                    teacherDisplayName = "${profile.displayName} (Pengganti)",
                                    hancaBookmark = hancaBookmark,
                                    studentAttendance = studentAtt,
                                    hancaRecords = hanca,
                                    learningProgress = learning,
                                    yaumiyahLogs = yaumiyah,
                                    ramadhanLogs = ramadhanLogs,
                                    raporRecords = rapor,
                                    onSelectClass = { viewModel.setSubstituteClassId(it) },
                                    onRecordAttendance = viewModel::recordStudentAttendance,
                                    onSaveHanca = viewModel::saveHancaEvaluation,
                                    onSaveLearning = viewModel::saveLearningProgress,
                                    onToggleSyllabus = viewModel::toggleSyllabusCompleted,
                                    onSaveYaumiyah = { st, log -> viewModel.saveYaumiyahChecklist(st, log, isParentActor = false) },
                                    onSaveRamadhan = { hijriYr, st, days, valid ->
                                        viewModel.saveRamadhanChecklist(hijriYr, st, days, valid, isParentActor = false)
                                    },
                                    onSaveRapor = viewModel::saveRapor,
                                    onMessage = viewModel::showMessage
                                )
                            } else {
                                when (effectiveRole) {
                                    UserRole.ADMIN -> AdminWorkspaceScreen(
                                        schoolProfile = schoolProfile,
                                        selectedDateKey = selectedDateKey,
                                        classes = classes,
                                        teachers = teachers,
                                        students = students,
                                        sarprasItems = sarpras,
                                        syllabusItems = syllabus,
                                        calendarEvents = calendar,
                                        users = allUsers,
                                        roleAssignments = roleAssignments,
                                        initialTab = adminInitialTab,
                                        onSelectDate = viewModel::selectDate,
                                        onSaveSchoolProfile = viewModel::saveSchoolProfile,
                                        onSaveClass = viewModel::saveClass,
                                        onSaveTeacher = viewModel::saveTeacher,
                                        onSaveStudent = viewModel::saveStudent,
                                        onSaveSarpras = viewModel::saveSarpras,
                                        onSaveSyllabus = viewModel::saveSyllabus,
                                        onSaveCalendarEvent = viewModel::saveCalendarEvent,
                                        onDeleteDocument = viewModel::deleteDocument,
                                        onAssignRole = viewModel::assignRoleAndLinks
                                    )
                                    UserRole.KEPALA_MADRASAH -> HeadmasterWorkspaceScreen(
                                        approverName = profile.displayName,
                                        selectedDateKey = selectedDateKey,
                                        schoolProfile = schoolProfile,
                                        classes = classes,
                                        teachers = teachers,
                                        students = students,
                                        syllabusItems = syllabus,
                                        teacherAttendance = teacherAtt,
                                        studentAttendance = studentAtt,
                                        hancaRecords = hanca,
                                        raporRecords = rapor,
                                        onRecordTeacherAttendance = viewModel::recordTeacherAttendance,
                                        onEnterSubstituteMode = { classId -> viewModel.setSubstituteClassId(classId) },
                                        onApproveRapor = viewModel::approveRapor,
                                        onMessage = viewModel::showMessage
                                    )
                                    UserRole.GURU -> TeacherWorkspaceScreen(
                                        classes = classes,
                                        students = students,
                                        syllabusItems = syllabus,
                                        selectedClassId = selectedClassId ?: profile.assignedClassId.takeIf { it.isNotBlank() },
                                        selectedDateKey = selectedDateKey,
                                        schoolProfile = schoolProfile,
                                        teacherDisplayName = profile.displayName,
                                        hancaBookmark = hancaBookmark,
                                        studentAttendance = studentAtt,
                                        hancaRecords = hanca,
                                        learningProgress = learning,
                                        yaumiyahLogs = yaumiyah,
                                        ramadhanLogs = ramadhanLogs,
                                        raporRecords = rapor,
                                        onSelectClass = viewModel::selectClass,
                                        onRecordAttendance = viewModel::recordStudentAttendance,
                                        onSaveHanca = viewModel::saveHancaEvaluation,
                                        onSaveLearning = viewModel::saveLearningProgress,
                                        onToggleSyllabus = viewModel::toggleSyllabusCompleted,
                                        onSaveYaumiyah = { st, log -> viewModel.saveYaumiyahChecklist(st, log, isParentActor = false) },
                                        onSaveRamadhan = { hijriYr, st, days, valid ->
                                            viewModel.saveRamadhanChecklist(hijriYr, st, days, valid, isParentActor = false)
                                        },
                                        onSaveRapor = viewModel::saveRapor,
                                        onMessage = viewModel::showMessage
                                    )
                                    UserRole.ORANG_TUA -> ParentDashboardScreen(
                                        students = students,
                                        selectedDateKey = selectedDateKey,
                                        schoolProfile = schoolProfile,
                                        studentAttendance = studentAtt,
                                        hancaRecords = hanca,
                                        learningProgress = learning,
                                        yaumiyahLogs = yaumiyah,
                                        ramadhanLogs = ramadhanLogs,
                                        syllabusItems = syllabus,
                                        calendarEvents = calendar,
                                        raporRecords = rapor,
                                        onSelectDate = viewModel::selectDate,
                                        onMessage = viewModel::showMessage
                                    )
                                }
                            }
                        }
                    }
                }
                    }
                }
            }
        }
    }
}
