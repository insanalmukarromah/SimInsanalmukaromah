package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CalendarEvent
import com.example.data.model.MadrasahClass
import com.example.data.model.RoleAssignment
import com.example.data.model.SarprasItem
import com.example.data.model.SchoolProfile
import com.example.data.model.Student
import com.example.data.model.SyllabusItem
import com.example.data.model.Teacher
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.domain.HijriCalendar
import com.example.ui.theme.MadrasahGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWorkspaceScreen(
    schoolProfile: SchoolProfile,
    selectedDateKey: String,
    classes: List<MadrasahClass>,
    teachers: List<Teacher>,
    students: List<Student>,
    sarprasItems: List<SarprasItem>,
    syllabusItems: List<SyllabusItem>,
    calendarEvents: List<CalendarEvent>,
    users: List<UserProfile>,
    roleAssignments: List<RoleAssignment>,
    initialTab: Int = 0,
    onSelectDate: (String) -> Unit,
    onSaveSchoolProfile: (SchoolProfile) -> Unit,
    onSaveClass: (MadrasahClass) -> Unit,
    onSaveTeacher: (Teacher) -> Unit,
    onSaveStudent: (Student) -> Unit,
    onSaveSarpras: (SarprasItem) -> Unit,
    onSaveSyllabus: (SyllabusItem) -> Unit,
    onSaveCalendarEvent: (CalendarEvent) -> Unit,
    onDeleteDocument: (String, String) -> Unit,
    onAssignRole: (String, String, UserRole, String, String, List<String>, String?) -> Unit
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    var showProfileDialog by remember { mutableStateOf(false) }
    var editingClass by remember { mutableStateOf<MadrasahClass?>(null) }
    var showClassDialog by remember { mutableStateOf(false) }
    var editingTeacher by remember { mutableStateOf<Teacher?>(null) }
    var showTeacherDialog by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<Student?>(null) }
    var showStudentDialog by remember { mutableStateOf(false) }
    var editingSarpras by remember { mutableStateOf<SarprasItem?>(null) }
    var showSarprasDialog by remember { mutableStateOf(false) }
    var editingSyllabus by remember { mutableStateOf<SyllabusItem?>(null) }
    var showSyllabusDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var showEventDialog by remember { mutableStateOf(false) }

    var roleDialogTarget by remember { mutableStateOf<RoleAssignment?>(null) }
    var roleDialogExistingUid by remember { mutableStateOf<String?>(null) }
    var showNewRoleDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Data Master") },
                modifier = Modifier.testTag("admin_tab_master")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Kurikulum & Kalender") },
                modifier = Modifier.testTag("admin_tab_curriculum")
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("Akun & Peran") },
                modifier = Modifier.testTag("admin_tab_rbac")
            )
        }

        when (activeTab) {
            0 -> AdminMasterTab(
                schoolProfile = schoolProfile,
                classes = classes,
                teachers = teachers,
                students = students,
                sarprasItems = sarprasItems,
                onEditProfile = { showProfileDialog = true },
                onAddClass = { editingClass = null; showClassDialog = true },
                onEditClass = { editingClass = it; showClassDialog = true },
                onDeleteClass = { onDeleteDocument("classes", it) },
                onAddTeacher = { editingTeacher = null; showTeacherDialog = true },
                onEditTeacher = { editingTeacher = it; showTeacherDialog = true },
                onDeleteTeacher = { onDeleteDocument("teachers", it) },
                onAddStudent = { editingStudent = null; showStudentDialog = true },
                onEditStudent = { editingStudent = it; showStudentDialog = true },
                onDeleteStudent = { onDeleteDocument("students", it) },
                onAddSarpras = { editingSarpras = null; showSarprasDialog = true },
                onEditSarpras = { editingSarpras = it; showSarprasDialog = true },
                onDeleteSarpras = { onDeleteDocument("sarpras", it) }
            )
            1 -> AdminCurriculumCalendarTab(
                schoolProfile = schoolProfile,
                selectedDateKey = selectedDateKey,
                syllabusItems = syllabusItems,
                calendarEvents = calendarEvents,
                onSelectDate = onSelectDate,
                onAddSyllabus = { editingSyllabus = null; showSyllabusDialog = true },
                onEditSyllabus = { editingSyllabus = it; showSyllabusDialog = true },
                onDeleteSyllabus = { onDeleteDocument("syllabus", it) },
                onAddEvent = { editingEvent = null; showEventDialog = true },
                onEditEvent = { editingEvent = it; showEventDialog = true },
                onDeleteEvent = { onDeleteDocument("calendar_events", it) }
            )
            2 -> AdminRbacTab(
                users = users,
                roleAssignments = roleAssignments,
                onAddWithRole = { presetRole ->
                    roleDialogTarget = RoleAssignment(role = presetRole.name)
                    roleDialogExistingUid = null
                    showNewRoleDialog = true
                },
                onEditUserRole = { user ->
                    roleDialogTarget = RoleAssignment(
                        email = user.email,
                        displayName = user.displayName,
                        role = user.role,
                        teacherId = user.teacherId,
                        assignedClassId = user.assignedClassId,
                        linkedStudentIds = user.linkedStudentIds
                    )
                    roleDialogExistingUid = user.userId
                    showNewRoleDialog = true
                },
                onEditAssignment = { assignment ->
                    roleDialogTarget = assignment
                    roleDialogExistingUid = users.firstOrNull {
                        it.email.equals(assignment.email, ignoreCase = true)
                    }?.userId
                    showNewRoleDialog = true
                },
                onDeleteInvite = { onDeleteDocument("role_assignments", it) }
            )
        }
    }

    if (showProfileDialog) {
        SchoolProfileDialog(
            initial = schoolProfile,
            onDismiss = { showProfileDialog = false },
            onSave = { onSaveSchoolProfile(it); showProfileDialog = false }
        )
    }
    if (showClassDialog) {
        ClassEditorDialog(
            initial = editingClass,
            teachers = teachers,
            onDismiss = { showClassDialog = false },
            onSave = { onSaveClass(it); showClassDialog = false }
        )
    }
    if (showTeacherDialog) {
        TeacherEditorDialog(
            initial = editingTeacher,
            classes = classes,
            onDismiss = { showTeacherDialog = false },
            onSave = { onSaveTeacher(it); showTeacherDialog = false }
        )
    }
    if (showStudentDialog) {
        StudentEditorDialog(
            initial = editingStudent,
            classes = classes,
            users = users,
            onDismiss = { showStudentDialog = false },
            onSave = { onSaveStudent(it); showStudentDialog = false }
        )
    }
    if (showSarprasDialog) {
        SarprasEditorDialog(
            initial = editingSarpras,
            onDismiss = { showSarprasDialog = false },
            onSave = { onSaveSarpras(it); showSarprasDialog = false }
        )
    }
    if (showSyllabusDialog) {
        SyllabusEditorDialog(
            initial = editingSyllabus,
            classes = classes,
            onDismiss = { showSyllabusDialog = false },
            onSave = { onSaveSyllabus(it); showSyllabusDialog = false }
        )
    }
    if (showEventDialog) {
        CalendarEventDialog(
            initial = editingEvent,
            hijriOffset = schoolProfile.hijriOffsetDays.toInt(),
            onDismiss = { showEventDialog = false },
            onSave = { onSaveCalendarEvent(it); showEventDialog = false }
        )
    }
    if (showNewRoleDialog) {
        val target = roleDialogTarget
        RoleAssignmentDialog(
            initialEmail = target?.email ?: "",
            initialName = target?.displayName ?: "",
            initialRole = target?.roleEnum ?: UserRole.GURU,
            initialTeacherId = target?.teacherId ?: "",
            initialClassId = target?.assignedClassId ?: "",
            initialStudentIds = target?.linkedStudentIds ?: emptyList(),
            existingUserUid = roleDialogExistingUid,
            teachers = teachers,
            classes = classes,
            students = students,
            onDismiss = { showNewRoleDialog = false },
            onSave = { email, name, role, teacherId, classId, studentIds, uid ->
                onAssignRole(email, name, role, teacherId, classId, studentIds, uid)
                showNewRoleDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminMasterTab(
    schoolProfile: SchoolProfile,
    classes: List<MadrasahClass>,
    teachers: List<Teacher>,
    students: List<Student>,
    sarprasItems: List<SarprasItem>,
    onEditProfile: () -> Unit,
    onAddClass: () -> Unit,
    onEditClass: (MadrasahClass) -> Unit,
    onDeleteClass: (String) -> Unit,
    onAddTeacher: () -> Unit,
    onEditTeacher: (Teacher) -> Unit,
    onDeleteTeacher: (String) -> Unit,
    onAddStudent: () -> Unit,
    onEditStudent: (Student) -> Unit,
    onDeleteStudent: (String) -> Unit,
    onAddSarpras: () -> Unit,
    onEditSarpras: (SarprasItem) -> Unit,
    onDeleteSarpras: (String) -> Unit
) {
    var section by remember { mutableIntStateOf(0) }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = schoolProfile.schoolName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(text = "Tahun Ajaran: ${schoolProfile.academicYear}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Offset Hijriyah: ${schoolProfile.hijriOffsetDays} hari • Kepsek: ${schoolProfile.headmasterName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(onClick = onEditProfile, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Ubah")
                    }
                }
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = section == 0, onClick = { section = 0 }, label = { Text("Kelas (${classes.size})") }, modifier = Modifier.heightIn(min = 48.dp))
                FilterChip(selected = section == 1, onClick = { section = 1 }, label = { Text("Guru (${teachers.size})") }, modifier = Modifier.heightIn(min = 48.dp))
                FilterChip(selected = section == 2, onClick = { section = 2 }, label = { Text("Santri (${students.size})") }, modifier = Modifier.heightIn(min = 48.dp))
                FilterChip(selected = section == 3, onClick = { section = 3 }, label = { Text("Sarpras (${sarprasItems.size})") }, modifier = Modifier.heightIn(min = 48.dp))
            }
        }

        when (section) {
            0 -> {
                item {
                    Button(onClick = onAddClass, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_add_class_button")) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Kelas")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah Kelas")
                    }
                }
                if (classes.isEmpty()) {
                    item { EmptyStateCard(Icons.Default.Class, "Belum Ada Kelas", "Tambahkan kelas rombel madrasah seperti Iqro 1 atau Al-Qur'an.") }
                } else {
                    items(classes, key = { it.id }) { cls ->
                        MasterRowCard(
                            title = cls.name,
                            subtitle = "Tingkat: ${cls.level} • Wali: ${cls.homeroomTeacherName.ifBlank { "-" }}",
                            onEdit = { onEditClass(cls) },
                            onDelete = { onDeleteClass(cls.id) }
                        )
                    }
                }
            }
            1 -> {
                item {
                    Button(onClick = onAddTeacher, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_add_teacher_button")) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Guru")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah Data Guru")
                    }
                }
                if (teachers.isEmpty()) {
                    item { EmptyStateCard(Icons.Default.Badge, "Belum Ada Guru", "Tambahkan data ustadz/ustadzah beserta ID Guru.") }
                } else {
                    items(teachers, key = { it.id }) { t ->
                        MasterRowCard(
                            title = "${t.fullName} (${t.teacherCode})",
                            subtitle = "${t.assignedClassName.ifBlank { "Non-Wali" }} • ${t.email}",
                            onEdit = { onEditTeacher(t) },
                            onDelete = { onDeleteTeacher(t.id) }
                        )
                    }
                }
            }
            2 -> {
                item {
                    Button(onClick = onAddStudent, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_add_student_button")) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Santri")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah Data Santri")
                    }
                }
                if (students.isEmpty()) {
                    item { EmptyStateCard(Icons.Default.People, "Belum Ada Santri", "Tambahkan santri ke kelas dan tautkan email orang tuanya.") }
                } else {
                    items(students, key = { it.id }) { s ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudentAvatar(
                                    fullName = s.fullName,
                                    photoBase64 = s.photoBase64,
                                    gender = s.gender,
                                    size = 44.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "${s.fullName} (${s.studentCode})", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Kelas ${s.className} • Wali: ${s.parentName.ifBlank { s.parentEmail }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onEditStudent(s) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit ${s.fullName}", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onDeleteStudent(s.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus ${s.fullName}", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                item {
                    Button(onClick = onAddSarpras, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("admin_add_sarpras_button")) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah Sarpras")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tambah Sarana & Prasarana")
                    }
                }
                if (sarprasItems.isEmpty()) {
                    item { EmptyStateCard(Icons.Default.Inventory, "Inventaris Sarpras Kosong", "Catat ruang kelas, kitab Iqro, meja ngaji, dan perlengkapan madrasah.") }
                } else {
                    items(sarprasItems, key = { it.id }) { item ->
                        MasterRowCard(
                            title = "${item.name} (${item.quantity} unit)",
                            subtitle = "${item.category} • Kondisi: ${item.conditionEnum.label}",
                            onEdit = { onEditSarpras(item) },
                            onDelete = { onDeleteSarpras(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCurriculumCalendarTab(
    schoolProfile: SchoolProfile,
    selectedDateKey: String,
    syllabusItems: List<SyllabusItem>,
    calendarEvents: List<CalendarEvent>,
    onSelectDate: (String) -> Unit,
    onAddSyllabus: () -> Unit,
    onEditSyllabus: (SyllabusItem) -> Unit,
    onDeleteSyllabus: (String) -> Unit,
    onAddEvent: () -> Unit,
    onEditEvent: (CalendarEvent) -> Unit,
    onDeleteEvent: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DualDateCalendarPanel(
                selectedDateKey = selectedDateKey,
                hijriOffsetDays = schoolProfile.hijriOffsetDays.toInt(),
                events = calendarEvents,
                onSelectDate = onSelectDate
            )
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Kalender Akademik Dual-Date", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Button(onClick = onAddEvent, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Agenda")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Agenda")
                }
            }
        }
        if (calendarEvents.isEmpty()) {
            item { EmptyStateCard(Icons.Default.CalendarMonth, "Kalender Kosong", "Tambahkan agenda kegiatan madrasah dengan konversi Masehi-Hijriyah otomatis.") }
        } else {
            items(calendarEvents.sortedBy { it.dateKey }, key = { it.id }) { ev ->
                MasterRowCard(
                    title = ev.title,
                    subtitle = "${ev.hijriLabel} • ${HijriCalendar.formatGregorianIndonesian(ev.dateKey)}",
                    onEdit = { onEditEvent(ev) },
                    onDelete = { onDeleteEvent(ev.id) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Silabus & Materi Ajar", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Button(onClick = onAddSyllabus, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Silabus")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah")
                }
            }
        }
        if (syllabusItems.isEmpty()) {
            item { EmptyStateCard(Icons.AutoMirrored.Filled.MenuBook, "Silabus Kosong", "Tambahkan silabus Fiqh Ibadah, Sejarah Islam, Hafalan Qur'an & Do'a.") }
        } else {
            items(syllabusItems, key = { it.id }) { item ->
                MasterRowCard(
                    title = item.title,
                    subtitle = "${item.categoryEnum.label} • ${item.className} • ${item.targetPeriod}",
                    onEdit = { onEditSyllabus(item) },
                    onDelete = { onDeleteSyllabus(item.id) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminRbacTab(
    users: List<UserProfile>,
    roleAssignments: List<RoleAssignment>,
    onAddWithRole: (UserRole) -> Unit,
    onEditUserRole: (UserProfile) -> Unit,
    onEditAssignment: (RoleAssignment) -> Unit,
    onDeleteInvite: (String) -> Unit
) {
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Penetapan Akun & Peran Madrasah",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tetapkan akun Google untuk Admin, Kepala Madrasah, Guru Kelas, atau Orang Tua Santri. Peran langsung aktif saat pengguna masuk atau menyegarkan profil.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UserRole.entries.forEach { role ->
                            OutlinedButton(
                                onClick = { onAddWithRole(role) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_quick_assign_${role.name}")
                            ) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = role.label)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+ ${role.label}")
                            }
                        }
                    }
                    Button(
                        onClick = { onAddWithRole(UserRole.GURU) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_assign_role_button")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Tugaskan Peran")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tugaskan Peran / Tautkan Email Akun")
                    }
                }
            }
        }
        item {
            Text("Pengguna Terdaftar (${users.size})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        items(users, key = { it.userId }) { u ->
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
                        Text(text = u.displayName, style = MaterialTheme.typography.titleSmall)
                        Text(text = u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "Peran: ${u.roleEnum.label}", style = MaterialTheme.typography.labelMedium, color = MadrasahGold)
                    }
                    OutlinedButton(onClick = { onEditUserRole(u) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Ubah Peran")
                    }
                }
            }
        }
        if (roleAssignments.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Daftar Penugasan Email (${roleAssignments.size})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            items(roleAssignments, key = { it.id }) { ra ->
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
                            Text(text = ra.email, style = MaterialTheme.typography.titleSmall)
                            Text(text = "${ra.displayName} • ${ra.roleEnum.label}", style = MaterialTheme.typography.bodySmall, color = MadrasahGold)
                        }
                        IconButton(onClick = { onEditAssignment(ra) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Penugasan", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteInvite(ra.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus Penugasan", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MasterRowCard(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onEdit, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Default.Edit, contentDescription = "Edit $title", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus $title", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
