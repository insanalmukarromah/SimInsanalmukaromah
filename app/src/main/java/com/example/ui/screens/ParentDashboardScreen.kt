package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BookType
import com.example.data.model.CalendarEvent
import com.example.data.model.HancaRecord
import com.example.data.model.LearningProgress
import com.example.data.model.RamadhanLog
import com.example.data.model.RaporRecord
import com.example.data.model.RaporStatus
import com.example.data.model.SchoolProfile
import com.example.data.model.Student
import com.example.data.model.StudentAttendance
import com.example.data.model.SyllabusItem
import com.example.data.model.YaumiyahLog
import com.example.domain.HijriCalendar
import com.example.domain.IqroCurriculum
import com.example.domain.NarrativeFormatter
import com.example.pdf.RaporPdfExporter
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.MadrasahGoldContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ParentDashboardScreen(
    students: List<Student>,
    selectedDateKey: String,
    schoolProfile: SchoolProfile,
    studentAttendance: List<StudentAttendance>,
    hancaRecords: List<HancaRecord>,
    learningProgress: List<LearningProgress>,
    yaumiyahLogs: List<YaumiyahLog>,
    ramadhanLogs: List<RamadhanLog>,
    syllabusItems: List<SyllabusItem>,
    calendarEvents: List<CalendarEvent>,
    raporRecords: List<RaporRecord>,
    onSelectDate: (String) -> Unit,
    onMessage: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedStudentId by remember(students) { mutableStateOf(students.firstOrNull()?.id) }
    val activeStudent = students.firstOrNull { it.id == selectedStudentId } ?: students.firstOrNull()
    val hijriToday = remember(selectedDateKey, schoolProfile.hijriOffsetDays) {
        HijriCalendar.toHijri(selectedDateKey, schoolProfile.hijriOffsetDays.toInt())
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (students.size > 1) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                students.forEach { student ->
                    FilterChip(
                        selected = student.id == activeStudent?.id,
                        onClick = { selectedStudentId = student.id },
                        leadingIcon = {
                            StudentAvatar(
                                fullName = student.fullName,
                                photoBase64 = student.photoBase64,
                                gender = student.gender,
                                size = 24.dp
                            )
                        },
                        label = { Text("${student.fullName} (${student.className})") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Laporan Harian") },
                modifier = Modifier.testTag("parent_tab_daily")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Kalender & Silabus") },
                modifier = Modifier.testTag("parent_tab_calendar")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("e-Rapor PDF") },
                modifier = Modifier.testTag("parent_tab_rapor")
            )
        }

        if (activeStudent == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.ChildCare,
                        title = "Data Santri Belum Tertaut",
                        subtitle = "Akun Ayah/Bunda sudah aktif. Silakan hubungi Admin Madrasah Insan Al Mukaromah untuk menautkan akun Anda dengan profil santri."
                    )
                }
                item { ClosingPrayerCard() }
            }
            return
        }

        when (selectedTab) {
            0 -> ParentDailyReportTab(
                student = activeStudent,
                selectedDateKey = selectedDateKey,
                hijriYear = hijriToday.year.toLong(),
                isRamadhan = hijriToday.isRamadhan,
                attendance = studentAttendance.firstOrNull { it.studentId == activeStudent.id && it.dateKey == selectedDateKey },
                hanca = hancaRecords.firstOrNull { it.studentId == activeStudent.id && it.dateKey == selectedDateKey }
                    ?: hancaRecords.filter { it.studentId == activeStudent.id }.maxByOrNull { it.dateKey },
                learning = learningProgress.firstOrNull { it.studentId == activeStudent.id && it.dateKey == selectedDateKey }
                    ?: learningProgress.filter { it.studentId == activeStudent.id }.maxByOrNull { it.dateKey },
                yaumiyah = yaumiyahLogs.firstOrNull { it.studentId == activeStudent.id && it.dateKey == selectedDateKey }
                    ?: YaumiyahLog(
                        dateKey = selectedDateKey,
                        studentId = activeStudent.id,
                        studentName = activeStudent.fullName,
                        classId = activeStudent.classId,
                        shaumActive = hijriToday.isRamadhan
                    ),
                ramadhanLog = ramadhanLogs.firstOrNull {
                    it.studentId == activeStudent.id && it.hijriYear == hijriToday.year.toLong()
                }
            )
            1 -> ParentCalendarSyllabusTab(
                student = activeStudent,
                selectedDateKey = selectedDateKey,
                hijriOffsetDays = schoolProfile.hijriOffsetDays.toInt(),
                calendarEvents = calendarEvents,
                syllabusItems = syllabusItems.filter { it.classId.isBlank() || it.classId == activeStudent.classId },
                onSelectDate = onSelectDate
            )
            2 -> ParentRaporTab(
                student = activeStudent,
                schoolProfile = schoolProfile,
                rapors = raporRecords.filter { it.studentId == activeStudent.id },
                onMessage = onMessage
            )
        }
    }
}

@Composable
private fun ParentDailyReportTab(
    student: Student,
    selectedDateKey: String,
    hijriYear: Long,
    isRamadhan: Boolean,
    attendance: StudentAttendance?,
    hanca: HancaRecord?,
    learning: LearningProgress?,
    yaumiyah: YaumiyahLog,
    ramadhanLog: RamadhanLog?
) {
    var profileExpanded by remember(student.id) { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Elaborated Student Profile Card with Photo
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MadrasahGold.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("parent_student_profile_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudentAvatar(
                            fullName = student.fullName,
                            photoBase64 = student.photoBase64,
                            gender = student.gender,
                            size = 64.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "ID Santri: ${student.studentCode} • Kelas ${student.className}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            if (attendance != null) {
                                AttendanceStatusBadge(attendance.statusEnum)
                            } else {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Kehadiran: Belum Diabsen Guru",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { profileExpanded = !profileExpanded }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Profil Lengkap Santri",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (profileExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Lihat Detail Profil Santri",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (profileExpanded) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(8.dp))
                        BiodataRow("Jenis Kelamin", if (student.gender == "P") "Perempuan" else "Laki-laki")
                        BiodataRow("Tempat, Tanggal Lahir", student.birthInfo.ifBlank { "-" })
                        BiodataRow("Alamat", student.address.ifBlank { "-" })
                        BiodataRow("Tahun Masuk", student.entryYear.ifBlank { "-" })
                        BiodataRow("Target Bacaan", student.readingTarget.ifBlank { "Sesuai Kelas ${student.className}" })
                        BiodataRow("Nama Orang Tua / Wali", student.parentName.ifBlank { "-" })
                        BiodataRow("Kontak Wali", student.parentPhone.ifBlank { student.parentEmail.ifBlank { "-" } })
                    }
                }
            }
        }

        // 2. Hanca Narrative Card (Strictly Read-Only from Teacher)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Evaluasi Hanca",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Laporan Hanca Iqro / Al-Qur'an",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (hanca != null) {
                            HancaStatusBadge(hanca.statusEnum)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (hanca != null) {
                        if (hanca.bookTypeEnum == BookType.IQRO && hanca.iqroVolume > 0L) {
                            Surface(
                                color = MadrasahGoldContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = IqroCurriculum.formatHancaLabel(
                                        hanca.iqroVolume.toInt(),
                                        hanca.iqroPage.toInt().coerceAtLeast(1),
                                        hanca.iqroLine.toInt().coerceAtLeast(1)
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MadrasahGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        val narrative = NarrativeFormatter.formatHancaNarrative(
                            studentName = student.fullName,
                            materialDetail = hanca.materialDetail,
                            status = hanca.statusEnum
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = narrative,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        if (hanca.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Keterangan Guru: ${hanca.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (hanca.dateKey != selectedDateKey) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Catatan terakhir: ${HijriCalendar.formatGregorianIndonesian(hanca.dateKey)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Text(
                            text = "Belum ada pencatatan hanca Iqro/Al-Qur'an untuk ${student.fullName}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Religious Subject & Memorization Narrative Card (Read-Only)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = "Hafalan dan Materi",
                            tint = MadrasahGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Materi Keagamaan & Hafalan",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (learning != null) {
                        Text(
                            text = NarrativeFormatter.formatMemorizationNarrative(
                                studentName = student.fullName,
                                topic = learning.memorizationTopic
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (learning.fiqhTopic.isNotBlank() || learning.historyTopic.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (learning.fiqhTopic.isNotBlank()) {
                                Text(
                                    text = "• Fiqh Ibadah: ${learning.fiqhTopic}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (learning.historyTopic.isNotBlank()) {
                                Text(
                                    text = "• Sejarah Islam: ${learning.historyTopic}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Belum ada pembaruan target hafalan & materi keagamaan hari ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 4. Strictly Read-Only Daily Yaumiyah Summary (Teacher-Entered Only)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Mosque,
                                contentDescription = "Ibadah Yaumiyah",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hasil Ibadah Yaumiyah",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Surface(
                            color = if (yaumiyah.validatedByTeacher) StatusSuccessContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (yaumiyah.validatedByTeacher) "Divalidasi Guru" else "Khusus Guru",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (yaumiyah.validatedByTeacher) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = NarrativeFormatter.formatYaumiyahNarrative(
                                student.fullName,
                                yaumiyah.copy(shaumActive = isRamadhan)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Sholat Wajib 5 Waktu",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    YaumiyahReadOnlyRow("Sholat Subuh", yaumiyah.subuh)
                    YaumiyahReadOnlyRow("Sholat Dzuhur", yaumiyah.dzuhur)
                    YaumiyahReadOnlyRow("Sholat Ashar", yaumiyah.ashar)
                    YaumiyahReadOnlyRow("Sholat Maghrib", yaumiyah.maghrib)
                    YaumiyahReadOnlyRow("Sholat Isya", yaumiyah.isya)

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Text(
                        text = "Ibadah Sunnah",
                        style = MaterialTheme.typography.labelLarge,
                        color = MadrasahGold
                    )
                    YaumiyahReadOnlyRow("Shaum Sunnah Senin / Kamis", yaumiyah.shaumSunnahSeninKamis)
                    YaumiyahReadOnlyRow("Sholat Duha", yaumiyah.sholatDuha)
                    YaumiyahReadOnlyRow("Sholat Tahajjud", yaumiyah.sholatTahajjud)

                    if (isRamadhan) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Text(
                            text = "Ibadah Bulan Ramadhan",
                            style = MaterialTheme.typography.labelLarge,
                            color = MadrasahGold
                        )
                        YaumiyahReadOnlyRow("Shaum Ramadhan", yaumiyah.shaumDone)
                        YaumiyahReadOnlyRow("Sholat Tarawih", yaumiyah.tarawih)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Catatan: Ceklis Ibadah Yaumiyah hanya diisi dan divalidasi oleh Guru Madrasah.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 5. Full-Month Ramadhan Fasting Checklist (Strictly Ramadhan Only + Read-Only)
        if (isRamadhan) {
            item {
                RamadhanFullMonthChecklistCard(
                    student = student,
                    hijriYear = hijriYear,
                    ramadhanLog = ramadhanLog,
                    isTeacherMode = false,
                    readOnly = true,
                    onSave = { _, _ -> }
                )
            }
        }

        // 6. Mandatory Closing Prayer Card (PRD 5.4)
        item {
            ClosingPrayerCard()
        }
    }
}

@Composable
private fun BiodataRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
private fun YaumiyahReadOnlyRow(
    label: String,
    done: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = if (done) "$label Sudah" else "$label Belum",
                tint = if (done) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (done) "Sudah" else "Belum",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (done) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun YaumiyahCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun ParentCalendarSyllabusTab(
    student: Student,
    selectedDateKey: String,
    hijriOffsetDays: Int,
    calendarEvents: List<CalendarEvent>,
    syllabusItems: List<SyllabusItem>,
    onSelectDate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DualDateCalendarPanel(
                selectedDateKey = selectedDateKey,
                hijriOffsetDays = hijriOffsetDays,
                events = calendarEvents,
                onSelectDate = onSelectDate
            )
        }
        item {
            Text(
                text = "Agenda Kegiatan Madrasah (Hanya Lihat)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (calendarEvents.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.CalendarMonth,
                    title = "Belum Ada Agenda Kalender",
                    subtitle = "Agenda kegiatan Masehi dan Hijriyah madrasah akan tampil di sini."
                )
            }
        } else {
            items(calendarEvents.sortedBy { it.dateKey }, key = { it.id }) { event ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${event.hijriLabel} • ${HijriCalendar.formatGregorianIndonesian(event.dateKey)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MadrasahGold,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = event.title, style = MaterialTheme.typography.titleMedium)
                        if (event.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = event.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Silabus Materi ${student.className} (Diisi Guru)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (syllabusItems.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.AutoStories,
                    title = "Silabus Kelas Belum Diisi",
                    subtitle = "Materi Fiqh, Sejarah Islam, dan target hafalan akan tampil di sini."
                )
            }
        } else {
            items(syllabusItems, key = { it.id }) { item ->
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.categoryEnum.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                            if (item.description.isNotBlank()) {
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            color = if (item.completedStatus) StatusSuccessContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (item.completedStatus) "Tercapai" else "Berjalan",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (item.completedStatus) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
        item { ClosingPrayerCard() }
    }
}

@Composable
private fun ParentRaporTab(
    student: Student,
    schoolProfile: SchoolProfile,
    rapors: List<RaporRecord>,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var pendingPdfRapor by remember { mutableStateOf<RaporRecord?>(null) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val target = pendingPdfRapor
        if (uri != null && target != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    RaporPdfExporter.writePdfToStream(context, target, schoolProfile, out)
                }
                onMessage("PDF e-Rapor berhasil disimpan")
            } catch (e: Exception) {
                onMessage("Gagal menyimpan PDF: ${e.localizedMessage}")
            }
        }
        pendingPdfRapor = null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (rapors.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Verified,
                    title = "e-Rapor Tahunan Belum Tersedia",
                    subtitle = "Rapor akhir tahun ${student.fullName} diisi oleh wali kelas dan dapat dilihat serta dicetak di sini."
                )
            }
        } else {
            items(rapors, key = { it.id }) { rapor ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "e-Rapor ${rapor.academicYear}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${rapor.studentName} • ${rapor.className}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = if (rapor.statusEnum == RaporStatus.APPROVED) StatusSuccessContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = rapor.statusEnum.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (rapor.statusEnum == RaporStatus.APPROVED) StatusSuccess else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        ScoreRow("Bacaan Al-Qur'an / Iqro", rapor.quranScore)
                        ScoreRow("Hafalan Qur'an & Do'a", rapor.memorizationScore)
                        ScoreRow("Fiqh Ibadah", rapor.fiqhScore)
                        ScoreRow("Sejarah Islam", rapor.historyScore)
                        ScoreRow("Akhlak & Karakter", rapor.characterScore)

                        if (rapor.teacherNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Catatan Guru: ${rapor.teacherNote}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (rapor.statusEnum == RaporStatus.APPROVED) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Disahkan oleh ${rapor.approvedByName} (${rapor.approvedAtText})",
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusSuccess
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    pendingPdfRapor = rapor
                                    savePdfLauncher.launch("eRapor_${rapor.studentName.replace(" ", "_")}.pdf")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("parent_download_pdf_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Unduh PDF")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Simpan PDF")
                            }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        RaporPdfExporter.printRapor(context, rapor, schoolProfile)
                                    } catch (e: Exception) {
                                        onMessage("Gagal mencetak e-Rapor: ${e.localizedMessage}")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("parent_print_rapor_button")
                            ) {
                                Icon(Icons.Default.Print, contentDescription = "Cetak e-Rapor")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Cetak / Print")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                try {
                                    val intent = RaporPdfExporter.exportToCacheAndShareIntent(
                                        context,
                                        rapor,
                                        schoolProfile
                                    )
                                    context.startActivity(Intent.createChooser(intent, "Bagikan e-Rapor PDF"))
                                } catch (e: Exception) {
                                    onMessage("Gagal membuat PDF: ${e.localizedMessage}")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("parent_share_pdf_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Bagikan PDF")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bagikan PDF e-Rapor")
                        }
                    }
                }
            }
        }
        item { ClosingPrayerCard() }
    }
}

@Composable
private fun ScoreRow(label: String, score: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = score.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
