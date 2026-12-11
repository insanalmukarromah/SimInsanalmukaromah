package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.HancaRecord
import com.example.data.model.HancaStatus
import com.example.data.model.MadrasahClass
import com.example.data.model.RaporRecord
import com.example.data.model.RaporStatus
import com.example.data.model.SchoolProfile
import com.example.data.model.Student
import com.example.data.model.StudentAttendance
import com.example.data.model.SyllabusItem
import com.example.data.model.Teacher
import com.example.data.model.TeacherAttendance
import com.example.pdf.RaporPdfExporter
import com.example.ui.theme.MadrasahGold
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusRepeat
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeadmasterWorkspaceScreen(
    approverName: String,
    selectedDateKey: String,
    schoolProfile: SchoolProfile,
    classes: List<MadrasahClass>,
    teachers: List<Teacher>,
    students: List<Student>,
    syllabusItems: List<SyllabusItem>,
    teacherAttendance: List<TeacherAttendance>,
    studentAttendance: List<StudentAttendance>,
    hancaRecords: List<HancaRecord>,
    raporRecords: List<RaporRecord>,
    onRecordTeacherAttendance: (Teacher, AttendanceStatus) -> Unit,
    onEnterSubstituteMode: (String) -> Unit,
    onApproveRapor: (RaporRecord, String) -> Unit,
    onMessage: (String) -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Eksekutif") },
                modifier = Modifier.testTag("kepala_tab_dashboard")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Guru & Pengganti") },
                modifier = Modifier.testTag("kepala_tab_teachers")
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("Pengesahan Rapor") },
                modifier = Modifier.testTag("kepala_tab_rapor")
            )
        }

        when (activeTab) {
            0 -> HeadmasterExecutiveTab(
                selectedDateKey = selectedDateKey,
                classes = classes,
                teachers = teachers,
                students = students,
                syllabusItems = syllabusItems,
                teacherAttendance = teacherAttendance,
                studentAttendance = studentAttendance,
                hancaRecords = hancaRecords,
                raporRecords = raporRecords
            )
            1 -> HeadmasterTeachersAndSubstituteTab(
                selectedDateKey = selectedDateKey,
                classes = classes,
                teachers = teachers,
                teacherAttendance = teacherAttendance,
                onRecordTeacherAttendance = onRecordTeacherAttendance,
                onEnterSubstituteMode = onEnterSubstituteMode
            )
            2 -> HeadmasterRaporApprovalTab(
                approverName = approverName,
                schoolProfile = schoolProfile,
                raporRecords = raporRecords,
                onApproveRapor = onApproveRapor,
                onMessage = onMessage
            )
        }
    }
}

@Composable
private fun HeadmasterExecutiveTab(
    selectedDateKey: String,
    classes: List<MadrasahClass>,
    teachers: List<Teacher>,
    students: List<Student>,
    syllabusItems: List<SyllabusItem>,
    teacherAttendance: List<TeacherAttendance>,
    studentAttendance: List<StudentAttendance>,
    hancaRecords: List<HancaRecord>,
    raporRecords: List<RaporRecord>
) {
    val todayTeacherAtt = teacherAttendance.filter { it.dateKey == selectedDateKey }
    val teacherPresentPct = if (teachers.isEmpty()) 0 else {
        (todayTeacherAtt.count { it.statusEnum == AttendanceStatus.HADIR } * 100) / teachers.size
    }

    val todayStudentAtt = studentAttendance.filter { it.dateKey == selectedDateKey }
    val studentPresentPct = if (students.isEmpty()) 0 else {
        (todayStudentAtt.count { it.statusEnum == AttendanceStatus.HADIR } * 100) / students.size
    }

    val hancaToday = hancaRecords.filter { it.dateKey == selectedDateKey }.ifEmpty { hancaRecords }
    val hancaTotal = hancaToday.size.coerceAtLeast(1)

    val pendingRapors = raporRecords.count { it.statusEnum != RaporStatus.APPROVED }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = "Kehadiran Guru",
                    value = "$teacherPresentPct%",
                    subtitle = "${todayTeacherAtt.count { it.statusEnum == AttendanceStatus.HADIR }}/${teachers.size} guru hadir",
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "Kehadiran Santri",
                    value = "$studentPresentPct%",
                    subtitle = "${todayStudentAtt.count { it.statusEnum == AttendanceStatus.HADIR }}/${students.size} santri hadir",
                    accentColor = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = "Total Kelas",
                    value = "${classes.size}",
                    subtitle = "${students.size} santri aktif",
                    accentColor = MadrasahGold,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "Rapor Menunggu",
                    value = "$pendingRapors",
                    subtitle = "${raporRecords.count { it.statusEnum == RaporStatus.APPROVED }} disahkan",
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Capaian Bacaan Al-Qur'an / Iqro (Hanca)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HancaProgressBar(
                        label = HancaStatus.LANCAR.label,
                        count = hancaToday.count { it.statusEnum == HancaStatus.LANCAR },
                        total = hancaTotal,
                        color = StatusSuccess
                    )
                    HancaProgressBar(
                        label = HancaStatus.BELUM_LANCAR.label,
                        count = hancaToday.count { it.statusEnum == HancaStatus.BELUM_LANCAR },
                        total = hancaTotal,
                        color = StatusWarning
                    )
                    HancaProgressBar(
                        label = HancaStatus.DIULANGI.label,
                        count = hancaToday.count { it.statusEnum == HancaStatus.DIULANGI },
                        total = hancaTotal,
                        color = StatusRepeat
                    )
                    HancaProgressBar(
                        label = HancaStatus.PERLU_BIMBINGAN.label,
                        count = hancaToday.count { it.statusEnum == HancaStatus.PERLU_BIMBINGAN },
                        total = hancaTotal,
                        color = StatusAlert
                    )
                }
            }
        }

        item {
            Text(
                text = "Kesesuaian Progres Materi Ajar Kelas",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(classes, key = { it.id }) { cls ->
            val clsSyllabus = syllabusItems.filter { it.classId == cls.id }
            val completed = clsSyllabus.count { it.completedStatus }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = cls.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Wali Kelas: ${cls.homeroomTeacherName.ifBlank { "Belum ditugaskan" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "$completed/${clsSyllabus.size} Materi",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun HancaProgressBar(
    label: String,
    count: Int,
    total: Int,
    color: Color
) {
    val fraction = (count.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall)
            Text(text = "$count santri", style = MaterialTheme.typography.labelMedium, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}

@Composable
private fun HeadmasterTeachersAndSubstituteTab(
    selectedDateKey: String,
    classes: List<MadrasahClass>,
    teachers: List<Teacher>,
    teacherAttendance: List<TeacherAttendance>,
    onRecordTeacherAttendance: (Teacher, AttendanceStatus) -> Unit,
    onEnterSubstituteMode: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Fitur Substitusi: Gantikan Guru Kelas",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Jika guru kelas berhalangan hadir, pilih kelas untuk mengisi absensi, hanca, dan materi atas nama kelas tersebut.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (classes.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.SupervisorAccount,
                    title = "Belum Ada Kelas",
                    subtitle = "Admin belum menambahkan data kelas madrasah."
                )
            }
        } else {
            items(classes, key = { it.id }) { cls ->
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
                            Text(text = cls.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Wali Kelas: ${cls.homeroomTeacherName.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onEnterSubstituteMode(cls.id) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("substitute_class_${cls.id}")
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Gantikan Guru")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gantikan")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Monitoring & Absensi Guru Harian",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (teachers.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Badge,
                    title = "Belum Ada Data Guru",
                    subtitle = "Admin dapat menambahkan profil & ID Guru di menu Data Master."
                )
            }
        } else {
            items(teachers, key = { it.id }) { teacher ->
                val att = teacherAttendance.firstOrNull {
                    it.teacherId == teacher.id && it.dateKey == selectedDateKey
                }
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = teacher.fullName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "ID Guru: ${teacher.teacherCode} • ${teacher.assignedClassName.ifBlank { "Non-Wali" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (att != null) {
                                AttendanceStatusBadge(att.statusEnum)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        AttendanceQuickChips(
                            selected = att?.statusEnum,
                            onSelect = { status -> onRecordTeacherAttendance(teacher, status) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeadmasterRaporApprovalTab(
    approverName: String,
    schoolProfile: SchoolProfile,
    raporRecords: List<RaporRecord>,
    onApproveRapor: (RaporRecord, String) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (raporRecords.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Verified,
                    title = "Belum Ada Pengajuan e-Rapor",
                    subtitle = "Rapor yang diisi oleh Guru Kelas akan tampil di sini untuk diperiksa dan disahkan."
                )
            }
        } else {
            items(raporRecords, key = { it.id }) { rapor ->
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = rapor.studentName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${rapor.className} • Rata-rata: ${"%.1f".format(rapor.averageScore)}",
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
                        if (rapor.teacherNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Catatan Guru: ${rapor.teacherNote}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (rapor.statusEnum != RaporStatus.APPROVED) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onApproveRapor(rapor, approverName) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("approve_rapor_${rapor.id}")
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = "Sahkan Rapor")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sahkan Rapor Digital")
                            }
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Disahkan: ${rapor.approvedByName} (${rapor.approvedAtText})",
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusSuccess
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                try {
                                    RaporPdfExporter.printRapor(context, rapor, schoolProfile)
                                } catch (e: Exception) {
                                    onMessage("Gagal mencetak e-Rapor: ${e.localizedMessage}")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("headmaster_print_rapor_${rapor.id}")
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
}
