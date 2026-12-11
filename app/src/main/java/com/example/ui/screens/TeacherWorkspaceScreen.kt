package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuranHancaBookmark
import com.example.data.model.AttendanceStatus
import com.example.data.model.BookType
import com.example.data.model.HancaRecord
import com.example.data.model.HancaStatus
import com.example.data.model.LearningProgress
import com.example.data.model.MadrasahClass
import com.example.data.model.RamadhanLog
import com.example.data.model.RaporRecord
import com.example.data.model.RaporStatus
import com.example.data.model.SchoolProfile
import com.example.data.model.Student
import com.example.data.model.StudentAttendance
import com.example.data.model.SyllabusCategory
import com.example.data.model.SyllabusItem
import com.example.data.model.YaumiyahLog
import com.example.domain.HijriCalendar
import com.example.domain.IqroCurriculum
import com.example.pdf.RaporPdfExporter
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.MadrasahGoldContainer
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TeacherWorkspaceScreen(
    classes: List<MadrasahClass>,
    students: List<Student>,
    syllabusItems: List<SyllabusItem>,
    selectedClassId: String?,
    selectedDateKey: String,
    schoolProfile: SchoolProfile,
    teacherDisplayName: String,
    hancaBookmark: QuranHancaBookmark?,
    studentAttendance: List<StudentAttendance>,
    hancaRecords: List<HancaRecord>,
    learningProgress: List<LearningProgress>,
    yaumiyahLogs: List<YaumiyahLog>,
    ramadhanLogs: List<RamadhanLog>,
    raporRecords: List<RaporRecord>,
    onSelectClass: (String?) -> Unit,
    onRecordAttendance: (Student, AttendanceStatus) -> Unit,
    onSaveHanca: (Student, BookType, Long, Long, Long, String, String, String, HancaStatus, String) -> Unit,
    onSaveLearning: (Student, SyllabusCategory, String, String, String, String) -> Unit,
    onToggleSyllabus: (String, Boolean) -> Unit,
    onSaveYaumiyah: (Student, YaumiyahLog) -> Unit,
    onSaveRamadhan: (Long, Student, Set<Int>, Boolean) -> Unit,
    onSaveRapor: (RaporRecord, Student) -> Unit,
    onMessage: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    val activeClass = classes.firstOrNull { it.id == selectedClassId } ?: classes.firstOrNull()
    val classStudents = remember(students, activeClass) {
        if (activeClass == null) students else students.filter { it.classId == activeClass.id }
    }
    var selectedStudentId by remember(classStudents) { mutableStateOf(classStudents.firstOrNull()?.id) }
    val activeStudent = classStudents.firstOrNull { it.id == selectedStudentId } ?: classStudents.firstOrNull()
    val hijriToday = remember(selectedDateKey, schoolProfile.hijriOffsetDays) {
        HijriCalendar.toHijri(selectedDateKey, schoolProfile.hijriOffsetDays.toInt())
    }
    val isRamadhan = hijriToday.isRamadhan

    Column(modifier = Modifier.fillMaxSize()) {
        if (classes.isNotEmpty()) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                classes.forEach { cls ->
                    FilterChip(
                        selected = cls.id == activeClass?.id,
                        onClick = { onSelectClass(cls.id) },
                        label = { Text(cls.name) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        PrimaryScrollableTabRow(
            selectedTabIndex = activeTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Absensi") },
                modifier = Modifier.testTag("guru_tab_attendance")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Hanca") },
                modifier = Modifier.testTag("guru_tab_hanca")
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("Materi & Hafalan") },
                modifier = Modifier.testTag("guru_tab_materi")
            )
            Tab(
                selected = activeTab == 3,
                onClick = { activeTab = 3 },
                text = { Text("Yaumiyah") },
                modifier = Modifier.testTag("guru_tab_yaumiyah")
            )
            Tab(
                selected = activeTab == 4,
                onClick = { activeTab = 4 },
                text = { Text("e-Rapor") },
                modifier = Modifier.testTag("guru_tab_rapor")
            )
        }

        if (classStudents.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.School,
                        title = "Belum Ada Santri di Kelas Ini",
                        subtitle = "Admin dapat menambahkan data santri ke kelas ${activeClass?.name ?: "ini"} terlebih dahulu."
                    )
                }
            }
            return
        }

        when (activeTab) {
            0 -> TeacherAttendanceTab(
                students = classStudents,
                dateKey = selectedDateKey,
                records = studentAttendance,
                onRecord = onRecordAttendance
            )
            1 -> TeacherHancaTab(
                students = classStudents,
                activeStudent = activeStudent!!,
                dateKey = selectedDateKey,
                hancaBookmark = hancaBookmark,
                records = hancaRecords,
                onSelectStudent = { selectedStudentId = it },
                onSaveHanca = onSaveHanca
            )
            2 -> TeacherLearningTab(
                students = classStudents,
                activeStudent = activeStudent!!,
                activeClassId = activeClass?.id.orEmpty(),
                dateKey = selectedDateKey,
                syllabusItems = syllabusItems,
                learningProgress = learningProgress,
                onSelectStudent = { selectedStudentId = it },
                onSaveLearning = onSaveLearning,
                onToggleSyllabus = onToggleSyllabus
            )
            3 -> TeacherYaumiyahTab(
                students = classStudents,
                activeStudent = activeStudent!!,
                dateKey = selectedDateKey,
                hijriYear = hijriToday.year.toLong(),
                isRamadhan = isRamadhan,
                logs = yaumiyahLogs,
                ramadhanLogs = ramadhanLogs,
                onSelectStudent = { selectedStudentId = it },
                onSaveYaumiyah = onSaveYaumiyah,
                onSaveRamadhan = onSaveRamadhan
            )
            4 -> TeacherRaporTab(
                students = classStudents,
                activeStudent = activeStudent!!,
                schoolProfile = schoolProfile,
                teacherName = teacherDisplayName,
                rapors = raporRecords,
                onSelectStudent = { selectedStudentId = it },
                onSaveRapor = onSaveRapor,
                onMessage = onMessage
            )
        }
    }
}

@Composable
private fun TeacherAttendanceTab(
    students: List<Student>,
    dateKey: String,
    records: List<StudentAttendance>,
    onRecord: (Student, AttendanceStatus) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "One-Tap Absensi Santri",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        items(students, key = { it.id }) { student ->
            val current = records.firstOrNull { it.studentId == student.id && it.dateKey == dateKey }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StudentAvatar(
                                fullName = student.fullName,
                                photoBase64 = student.photoBase64,
                                gender = student.gender,
                                size = 40.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = student.fullName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "ID: ${student.studentCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (current != null) {
                            AttendanceStatusBadge(current.statusEnum)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AttendanceQuickChips(
                        selected = current?.statusEnum,
                        onSelect = { status -> onRecord(student, status) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentSelectorRow(
    students: List<Student>,
    activeId: String,
    onSelect: (String) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        students.forEach { student ->
            FilterChip(
                selected = student.id == activeId,
                onClick = { onSelect(student.id) },
                leadingIcon = {
                    StudentAvatar(
                        fullName = student.fullName,
                        photoBase64 = student.photoBase64,
                        gender = student.gender,
                        size = 24.dp
                    )
                },
                label = { Text(student.fullName) },
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeacherHancaTab(
    students: List<Student>,
    activeStudent: Student,
    dateKey: String,
    hancaBookmark: QuranHancaBookmark?,
    records: List<HancaRecord>,
    onSelectStudent: (String) -> Unit,
    onSaveHanca: (Student, BookType, Long, Long, Long, String, String, String, HancaStatus, String) -> Unit
) {
    val todayRecord = records.firstOrNull { it.studentId == activeStudent.id && it.dateKey == dateKey }
    val lastRecord = todayRecord ?: records.filter { it.studentId == activeStudent.id }.maxByOrNull { it.dateKey }

    var bookType by remember(activeStudent.id, dateKey, todayRecord) {
        mutableStateOf(lastRecord?.bookTypeEnum ?: BookType.IQRO)
    }
    var iqroVolume by remember(activeStudent.id, dateKey, todayRecord) {
        mutableIntStateOf((lastRecord?.iqroVolume?.takeIf { it in 1L..6L } ?: 1L).toInt())
    }
    var iqroPage by remember(activeStudent.id, dateKey, todayRecord) {
        mutableIntStateOf((lastRecord?.iqroPage?.takeIf { it in 1L..32L } ?: 1L).toInt())
    }
    var iqroLine by remember(activeStudent.id, dateKey, todayRecord) {
        mutableIntStateOf((lastRecord?.iqroLine?.takeIf { it in 1L..10L } ?: 1L).toInt())
    }
    var quranSurah by remember(activeStudent.id, dateKey, todayRecord) {
        mutableStateOf(lastRecord?.quranSurah?.ifBlank { "" } ?: "")
    }
    var quranAyah by remember(activeStudent.id, dateKey, todayRecord) {
        mutableStateOf(lastRecord?.quranAyah?.ifBlank { "" } ?: "")
    }
    var status by remember(activeStudent.id, dateKey, todayRecord) {
        mutableStateOf(todayRecord?.statusEnum ?: HancaStatus.LANCAR)
    }
    var notes by remember(activeStudent.id, dateKey, todayRecord) {
        mutableStateOf(todayRecord?.notes ?: "")
    }

    val iqroPageContent = remember(iqroVolume, iqroPage) {
        IqroCurriculum.getPage(iqroVolume, iqroPage)
    }
    val volumeInfo = remember(iqroVolume) { IqroCurriculum.volumeInfo(iqroVolume) }
    val computedMaterialDetail = remember(bookType, iqroVolume, iqroPage, iqroLine, quranSurah, quranAyah) {
        if (bookType == BookType.IQRO) {
            IqroCurriculum.formatHancaLabel(iqroVolume, iqroPage, iqroLine)
        } else {
            val s = quranSurah.trim()
            val a = quranAyah.trim()
            when {
                s.isNotEmpty() && a.isNotEmpty() -> "QS. $s Ayat $a"
                s.isNotEmpty() -> "QS. $s"
                else -> ""
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Pilih Santri", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            StudentSelectorRow(students, activeStudent.id, onSelectStudent)
        }

        // Book Type Selector + Tanda Hanca Setup
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Hanca Belajar Baca — ${activeStudent.fullName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pilih Jenis Bacaan:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilterChip(
                            selected = bookType == BookType.IQRO,
                            onClick = { bookType = BookType.IQRO },
                            label = { Text("Iqro (Jilid 1–6)") },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hanca_book_iqro"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = PureWhite
                            )
                        )
                        FilterChip(
                            selected = bookType == BookType.AL_QURAN,
                            onClick = { bookType = BookType.AL_QURAN },
                            label = { Text("Al-Qur'an") },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hanca_book_quran"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (bookType == BookType.IQRO) {
                        Text(
                            text = "Pilih Jilid Iqro (KH. As'ad Humam):",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..6).forEach { vol ->
                                FilterChip(
                                    selected = iqroVolume == vol,
                                    onClick = {
                                        iqroVolume = vol
                                        iqroPage = 1
                                        iqroLine = 1
                                    },
                                    label = { Text("Jilid $vol") },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("iqro_volume_$vol"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MadrasahGold,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${volumeInfo.title}: ${volumeInfo.focusSummary}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Tanda Hanca Aktif: $computedMaterialDetail",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MadrasahGold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        // Halaman & Baris selectors
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (iqroPage > 1) iqroPage -= 1
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Halaman Sebelumnya")
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Halaman", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "$iqroPage / ${IqroCurriculum.MAX_PAGES_PER_VOLUME}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (iqroPage < IqroCurriculum.MAX_PAGES_PER_VOLUME) iqroPage += 1
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Halaman Berikutnya")
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (iqroLine > 1) iqroLine -= 1
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Baris Sebelumnya")
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Baris", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "Baris $iqroLine",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (iqroLine < 10) iqroLine += 1
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Baris Berikutnya")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        // Embedded Iqro KH. As'ad Humam interactive lesson card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = BorderStroke(1.dp, MadrasahGold.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Materi Iqro Standar KH. As'ad Humam",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MadrasahGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = iqroPageContent.topic,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = iqroPageContent.instruction,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                                iqroPageContent.lines.forEach { lineItem ->
                                    val isMarked = lineItem.lineNumber == iqroLine
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isMarked) MadrasahGoldContainer else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            width = if (isMarked) 1.5.dp else 1.dp,
                                            color = if (isMarked) MadrasahGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { iqroLine = lineItem.lineNumber }
                                            .testTag("iqro_line_${lineItem.lineNumber}")
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Baris ${lineItem.lineNumber}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isMarked) MadrasahGold else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (isMarked) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Default.Bookmark,
                                                            contentDescription = "Tanda Hanca",
                                                            tint = MadrasahGold,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "Tanda Hanca",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MadrasahGold
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = lineItem.arabicText,
                                                    fontSize = 22.sp,
                                                    lineHeight = 32.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            Text(
                                                text = lineItem.latinGuide,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        if (hancaBookmark != null) {
                            OutlinedButton(
                                onClick = {
                                    quranSurah = hancaBookmark.surahNameLatin
                                    quranAyah = hancaBookmark.ayahNumber.toString()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = MadrasahGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gunakan Hanca Al-Qur'an: ${hancaBookmark.shortLabel()}")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        OutlinedTextField(
                            value = quranSurah,
                            onValueChange = { quranSurah = it },
                            label = { Text("Nama Surat Al-Qur'an (mis. Al-Baqarah)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hanca_quran_surah_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = quranAyah,
                            onValueChange = { quranAyah = it },
                            label = { Text("Ayat / Rentang Hanca (mis. 1-5 atau 255)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hanca_quran_ayah_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "Keterangan Hasil Belajar Baca:", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HancaStatus.entries.forEach { option ->
                            FilterChip(
                                selected = status == option,
                                onClick = { status = option },
                                label = { Text(option.label) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("hanca_status_${option.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = PureWhite
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Keterangan Tambahan dari Guru") },
                        placeholder = { Text("Tulis catatan tajwid, makhraj, atau arahan latihan santri...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hanca_teacher_notes_input"),
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            onSaveHanca(
                                activeStudent,
                                bookType,
                                if (bookType == BookType.IQRO) iqroVolume.toLong() else 0L,
                                if (bookType == BookType.IQRO) iqroPage.toLong() else 0L,
                                if (bookType == BookType.IQRO) iqroLine.toLong() else 0L,
                                quranSurah,
                                quranAyah,
                                computedMaterialDetail,
                                status,
                                notes
                            )
                        },
                        enabled = computedMaterialDetail.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("save_hanca_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Simpan Hanca")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Hanca & Kirim Laporan")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeacherLearningTab(
    students: List<Student>,
    activeStudent: Student,
    activeClassId: String,
    dateKey: String,
    syllabusItems: List<SyllabusItem>,
    learningProgress: List<LearningProgress>,
    onSelectStudent: (String) -> Unit,
    onSaveLearning: (Student, SyllabusCategory, String, String, String, String) -> Unit,
    onToggleSyllabus: (String, Boolean) -> Unit
) {
    val existing = learningProgress.firstOrNull { it.studentId == activeStudent.id && it.dateKey == dateKey }
    var category by remember(activeStudent.id, existing) {
        mutableStateOf(existing?.categoryEnum ?: SyllabusCategory.HAFALAN_DOA)
    }
    var memorizationTopic by remember(activeStudent.id, existing) { mutableStateOf(existing?.memorizationTopic ?: "") }
    var fiqhTopic by remember(activeStudent.id, existing) { mutableStateOf(existing?.fiqhTopic ?: "") }
    var historyTopic by remember(activeStudent.id, existing) { mutableStateOf(existing?.historyTopic ?: "") }
    var notes by remember(activeStudent.id, existing) { mutableStateOf(existing?.notes ?: "") }

    val classSyllabus = syllabusItems.filter { it.classId.isBlank() || it.classId == activeClassId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Pilih Santri", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            StudentSelectorRow(students, activeStudent.id, onSelectStudent)
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Progres Hafalan & Materi — ${activeStudent.fullName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SyllabusCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.label) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = memorizationTopic,
                        onValueChange = { memorizationTopic = it },
                        label = { Text("Target Hafalan (Nama Do'a / Surat & Ayat)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = fiqhTopic,
                        onValueChange = { fiqhTopic = it },
                        label = { Text("Materi Fiqh Ibadah (Opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = historyTopic,
                        onValueChange = { historyTopic = it },
                        label = { Text("Materi Sejarah Islam (Opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Catatan (Opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onSaveLearning(activeStudent, category, memorizationTopic, fiqhTopic, historyTopic, notes)
                        },
                        enabled = memorizationTopic.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Simpan Progres Materi & Hafalan")
                    }
                }
            }
        }
        if (classSyllabus.isNotEmpty()) {
            item {
                Text(
                    text = "Checklist Progres Silabus Kelas",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(classSyllabus, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.categoryEnum.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(text = item.title, style = MaterialTheme.typography.bodyLarge)
                        }
                        Checkbox(
                            checked = item.completedStatus,
                            onCheckedChange = { onToggleSyllabus(item.id, it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherYaumiyahTab(
    students: List<Student>,
    activeStudent: Student,
    dateKey: String,
    hijriYear: Long,
    isRamadhan: Boolean,
    logs: List<YaumiyahLog>,
    ramadhanLogs: List<RamadhanLog>,
    onSelectStudent: (String) -> Unit,
    onSaveYaumiyah: (Student, YaumiyahLog) -> Unit,
    onSaveRamadhan: (Long, Student, Set<Int>, Boolean) -> Unit
) {
    val existing = logs.firstOrNull { it.studentId == activeStudent.id && it.dateKey == dateKey }
        ?: YaumiyahLog(
            dateKey = dateKey,
            studentId = activeStudent.id,
            studentName = activeStudent.fullName,
            classId = activeStudent.classId,
            shaumActive = isRamadhan
        )

    var subuh by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.subuh) }
    var dzuhur by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.dzuhur) }
    var ashar by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.ashar) }
    var maghrib by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.maghrib) }
    var isya by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.isya) }
    var shaumDone by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.shaumDone) }
    var tarawih by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.tarawih) }
    var shaumSunnah by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.shaumSunnahSeninKamis) }
    var sholatDuha by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.sholatDuha) }
    var sholatTahajjud by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.sholatTahajjud) }
    var validated by remember(activeStudent.id, dateKey, existing) { mutableStateOf(existing.validatedByTeacher) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Pilih Santri", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            StudentSelectorRow(students, activeStudent.id, onSelectStudent)
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ceklis Ibadah Yaumiyah — ${activeStudent.fullName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sholat Wajib 5 Waktu",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    YaumiyahCheckRow("Sholat Subuh", subuh) { subuh = it }
                    YaumiyahCheckRow("Sholat Dzuhur", dzuhur) { dzuhur = it }
                    YaumiyahCheckRow("Sholat Ashar", ashar) { ashar = it }
                    YaumiyahCheckRow("Sholat Maghrib", maghrib) { maghrib = it }
                    YaumiyahCheckRow("Sholat Isya", isya) { isya = it }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "Ibadah Sunnah",
                        style = MaterialTheme.typography.labelLarge,
                        color = MadrasahGold
                    )
                    YaumiyahCheckRow("Shaum Sunnah Senin / Kamis", shaumSunnah) { shaumSunnah = it }
                    YaumiyahCheckRow("Sholat Duha", sholatDuha) { sholatDuha = it }
                    YaumiyahCheckRow("Sholat Tahajjud", sholatTahajjud) { sholatTahajjud = it }

                    if (isRamadhan) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = "Ibadah Bulan Ramadhan",
                            style = MaterialTheme.typography.labelLarge,
                            color = MadrasahGold
                        )
                        YaumiyahCheckRow("Shaum Ramadhan", shaumDone) { shaumDone = it }
                        YaumiyahCheckRow("Sholat Tarawih", tarawih) { tarawih = it }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Validasi Guru Kelas", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = validated, onCheckedChange = { validated = it })
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onSaveYaumiyah(
                                activeStudent,
                                existing.copy(
                                    subuh = subuh,
                                    dzuhur = dzuhur,
                                    ashar = ashar,
                                    maghrib = maghrib,
                                    isya = isya,
                                    shaumActive = isRamadhan,
                                    shaumDone = if (isRamadhan) shaumDone else false,
                                    tarawih = if (isRamadhan) tarawih else false,
                                    shaumSunnahSeninKamis = shaumSunnah,
                                    sholatDuha = sholatDuha,
                                    sholatTahajjud = sholatTahajjud,
                                    validatedByTeacher = validated
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("teacher_save_yaumiyah_button")
                    ) {
                        Text("Simpan & Validasi Yaumiyah")
                    }
                }
            }
        }
        if (isRamadhan) {
            item {
                RamadhanFullMonthChecklistCard(
                    student = activeStudent,
                    hijriYear = hijriYear,
                    ramadhanLog = ramadhanLogs.firstOrNull {
                        it.studentId == activeStudent.id && it.hijriYear == hijriYear
                    },
                    isTeacherMode = true,
                    readOnly = false,
                    onSave = { days, isValid -> onSaveRamadhan(hijriYear, activeStudent, days, isValid) }
                )
            }
        }
    }
}

@Composable
private fun TeacherRaporTab(
    students: List<Student>,
    activeStudent: Student,
    schoolProfile: SchoolProfile,
    teacherName: String,
    rapors: List<RaporRecord>,
    onSelectStudent: (String) -> Unit,
    onSaveRapor: (RaporRecord, Student) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val academicYear = schoolProfile.academicYear
    val existing = rapors.firstOrNull { it.studentId == activeStudent.id }
    val isLocked = existing?.statusEnum == RaporStatus.APPROVED

    var quran by remember(activeStudent.id, existing) { mutableStateOf((existing?.quranScore ?: 85L).toString()) }
    var memo by remember(activeStudent.id, existing) { mutableStateOf((existing?.memorizationScore ?: 85L).toString()) }
    var fiqh by remember(activeStudent.id, existing) { mutableStateOf((existing?.fiqhScore ?: 85L).toString()) }
    var history by remember(activeStudent.id, existing) { mutableStateOf((existing?.historyScore ?: 85L).toString()) }
    var character by remember(activeStudent.id, existing) { mutableStateOf((existing?.characterScore ?: 90L).toString()) }
    var note by remember(activeStudent.id, existing) { mutableStateOf(existing?.teacherNote ?: "") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Pilih Santri", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            StudentSelectorRow(students, activeStudent.id, onSelectStudent)
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Pengisian e-Rapor — ${activeStudent.fullName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isLocked) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Rapor telah disahkan Kepala Madrasah (${existing.approvedByName}). Nilai terkunci.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ScoreInputField("Nilai Al-Qur'an / Iqro (0-100)", quran, !isLocked) { quran = it }
                    ScoreInputField("Nilai Hafalan Qur'an & Do'a", memo, !isLocked) { memo = it }
                    ScoreInputField("Nilai Fiqh Ibadah", fiqh, !isLocked) { fiqh = it }
                    ScoreInputField("Nilai Sejarah Islam", history, !isLocked) { history = it }
                    ScoreInputField("Nilai Akhlak & Ibadah", character, !isLocked) { character = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        enabled = !isLocked,
                        label = { Text("Catatan Perkembangan Karakter") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (!isLocked) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onSaveRapor(
                                        buildRaporPayload(
                                            existing, academicYear, activeStudent, teacherName,
                                            quran, memo, fiqh, history, character, note, RaporStatus.DRAFT
                                        ),
                                        activeStudent
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Simpan Draf")
                            }
                            Button(
                                onClick = {
                                    onSaveRapor(
                                        buildRaporPayload(
                                            existing, academicYear, activeStudent, teacherName,
                                            quran, memo, fiqh, history, character, note, RaporStatus.SUBMITTED
                                        ),
                                        activeStudent
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("submit_rapor_button")
                            ) {
                                Icon(Icons.Default.AssignmentTurnedIn, contentDescription = "Ajukan Rapor")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ajukan Rapor")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            try {
                                val payload = buildRaporPayload(
                                    existing, academicYear, activeStudent, teacherName,
                                    quran, memo, fiqh, history, character, note,
                                    existing?.statusEnum ?: RaporStatus.DRAFT
                                )
                                RaporPdfExporter.printRapor(context, payload, schoolProfile)
                            } catch (e: Exception) {
                                onMessage("Gagal mencetak e-Rapor: ${e.localizedMessage}")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("teacher_print_rapor_button")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = "Cetak e-Rapor")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cetak / Print e-Rapor")
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreInputField(
    label: String,
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw -> onValueChange(raw.filter(Char::isDigit).take(3)) },
        enabled = enabled,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

private fun buildRaporPayload(
    existing: RaporRecord?,
    academicYear: String,
    student: Student,
    teacherName: String,
    quran: String,
    memo: String,
    fiqh: String,
    history: String,
    character: String,
    note: String,
    status: RaporStatus
): RaporRecord {
    return (existing ?: RaporRecord()).copy(
        academicYear = academicYear,
        studentId = student.id,
        studentName = student.fullName,
        studentCode = student.studentCode,
        classId = student.classId,
        className = student.className,
        quranScore = (quran.toLongOrNull() ?: 0L).coerceIn(0L, 100L),
        memorizationScore = (memo.toLongOrNull() ?: 0L).coerceIn(0L, 100L),
        fiqhScore = (fiqh.toLongOrNull() ?: 0L).coerceIn(0L, 100L),
        historyScore = (history.toLongOrNull() ?: 0L).coerceIn(0L, 100L),
        characterScore = (character.toLongOrNull() ?: 0L).coerceIn(0L, 100L),
        teacherNote = note,
        teacherName = teacherName,
        status = status.name
    )
}
