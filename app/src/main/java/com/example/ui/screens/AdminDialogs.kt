package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.CalendarCategory
import com.example.data.model.CalendarEvent
import com.example.data.model.MadrasahClass
import com.example.data.model.SarprasCondition
import com.example.data.model.SarprasItem
import com.example.data.model.SchoolProfile
import com.example.data.model.Student
import com.example.data.model.SyllabusCategory
import com.example.data.model.SyllabusItem
import com.example.data.model.Teacher
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.domain.HijriCalendar
import com.example.util.StudentPhotoHelper
import kotlinx.coroutines.launch

@Composable
fun SchoolProfileDialog(
    initial: SchoolProfile,
    onDismiss: () -> Unit,
    onSave: (SchoolProfile) -> Unit
) {
    var name by remember { mutableStateOf(initial.schoolName) }
    var nslpq by remember { mutableStateOf(initial.nslpq) }
    var address by remember { mutableStateOf(initial.address) }
    var headmaster by remember { mutableStateOf(initial.headmasterName) }
    var year by remember { mutableStateOf(initial.academicYear) }
    var offset by remember { mutableStateOf(initial.hijriOffsetDays) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profil Madrasah & Kalender Hijriyah") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Madrasah") })
                OutlinedTextField(value = nslpq, onValueChange = { nslpq = it }, label = { Text("NSLPQ / Kode Lembaga") })
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat") })
                OutlinedTextField(value = headmaster, onValueChange = { headmaster = it }, label = { Text("Nama Kepala Madrasah") })
                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Tahun Ajaran") })
                Text("Penyesuaian Tanggal Hijriyah (Kemenag RI)", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(-1L, 0L, 1L).forEach { value ->
                        FilterChip(
                            selected = offset == value,
                            onClick = { offset = value },
                            label = { Text(if (value > 0) "+$value H" else "$value H") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    initial.copy(
                        schoolName = name,
                        nslpq = nslpq,
                        address = address,
                        headmasterName = headmaster,
                        academicYear = year,
                        hijriOffsetDays = offset
                    )
                )
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClassEditorDialog(
    initial: MadrasahClass?,
    teachers: List<Teacher>,
    onDismiss: () -> Unit,
    onSave: (MadrasahClass) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var level by remember { mutableStateOf(initial?.level ?: "Iqro 1") }
    var selectedTeacherId by remember { mutableStateOf(initial?.homeroomTeacherId ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kelas" else "Edit Kelas") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kelas (mis. Iqro 1A)") })
                OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Tingkatan") })
                if (teachers.isNotEmpty()) {
                    Text("Wali Kelas:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        teachers.forEach { t ->
                            FilterChip(
                                selected = selectedTeacherId == t.id,
                                onClick = { selectedTeacherId = t.id },
                                label = { Text(t.fullName) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val teacher = teachers.firstOrNull { it.id == selectedTeacherId }
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: MadrasahClass()).copy(
                            name = name,
                            level = level,
                            homeroomTeacherId = teacher?.id ?: "",
                            homeroomTeacherName = teacher?.fullName ?: "",
                            homeroomTeacherUid = teacher?.userUid ?: ""
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherEditorDialog(
    initial: Teacher?,
    classes: List<MadrasahClass>,
    onDismiss: () -> Unit,
    onSave: (Teacher) -> Unit
) {
    var code by remember { mutableStateOf(initial?.teacherCode ?: "GUR-001") }
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var classId by remember { mutableStateOf(initial?.assignedClassId ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Data Guru" else "Edit Data Guru") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("ID Guru") })
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nama Lengkap Ustadz/ah") })
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Google Guru") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. Telepon") })
                if (classes.isNotEmpty()) {
                    Text("Wali Kelas:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        classes.forEach { cls ->
                            FilterChip(
                                selected = classId == cls.id,
                                onClick = { classId = cls.id },
                                label = { Text(cls.name) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val cls = classes.firstOrNull { it.id == classId }
            TextButton(
                enabled = code.isNotBlank() && fullName.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: Teacher()).copy(
                            teacherCode = code,
                            fullName = fullName,
                            email = email,
                            phone = phone,
                            assignedClassId = cls?.id ?: "",
                            assignedClassName = cls?.name ?: ""
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentEditorDialog(
    initial: Student?,
    classes: List<MadrasahClass>,
    users: List<UserProfile>,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf(initial?.studentCode ?: "STR-001") }
    var fullName by remember { mutableStateOf(initial?.fullName ?: "") }
    var classId by remember { mutableStateOf(initial?.classId ?: classes.firstOrNull()?.id.orEmpty()) }
    var gender by remember { mutableStateOf(initial?.gender ?: "L") }
    var birthInfo by remember { mutableStateOf(initial?.birthInfo ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var entryYear by remember { mutableStateOf(initial?.entryYear ?: "2026") }
    var readingTarget by remember { mutableStateOf(initial?.readingTarget ?: "") }
    var parentName by remember { mutableStateOf(initial?.parentName ?: "") }
    var parentEmail by remember { mutableStateOf(initial?.parentEmail ?: "") }
    var parentPhone by remember { mutableStateOf(initial?.parentPhone ?: "") }
    var photoBase64 by remember { mutableStateOf(initial?.photoBase64 ?: "") }
    var photoError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = StudentPhotoHelper.encodeUriToBase64(context, uri)
                if (res.isSuccess) {
                    photoBase64 = res.getOrDefault("")
                    photoError = null
                } else {
                    photoError = res.exceptionOrNull()?.localizedMessage ?: "Gagal memproses foto"
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Santri" else "Edit Profil Santri") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StudentAvatar(
                        fullName = fullName.ifBlank { "Santri" },
                        photoBase64 = photoBase64,
                        gender = gender,
                        size = 64.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text(if (photoBase64.isBlank()) "Pilih Foto Santri" else "Ganti Foto")
                        }
                        if (photoBase64.isNotBlank()) {
                            TextButton(onClick = { photoBase64 = "" }) {
                                Text("Hapus Foto", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                if (photoError != null) {
                    Text(
                        text = photoError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("ID Santri") })
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nama Lengkap Santri") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki") })
                    FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan") })
                }
                if (classes.isNotEmpty()) {
                    Text("Pilih Kelas:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        classes.forEach { cls ->
                            FilterChip(
                                selected = classId == cls.id,
                                onClick = { classId = cls.id },
                                label = { Text(cls.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = birthInfo,
                    onValueChange = { birthInfo = it },
                    label = { Text("Tempat, Tanggal Lahir (mis. Bandung, 12 Mei 2016)") }
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat Tempat Tinggal") }
                )
                OutlinedTextField(
                    value = entryYear,
                    onValueChange = { entryYear = it },
                    label = { Text("Tahun Masuk") }
                )
                OutlinedTextField(
                    value = readingTarget,
                    onValueChange = { readingTarget = it },
                    label = { Text("Target Bacaan (mis. Iqro Jilid 4 / Juz 30)") }
                )
                OutlinedTextField(value = parentName, onValueChange = { parentName = it }, label = { Text("Nama Orang Tua / Wali") })
                OutlinedTextField(value = parentEmail, onValueChange = { parentEmail = it }, label = { Text("Email Google Orang Tua") })
                OutlinedTextField(value = parentPhone, onValueChange = { parentPhone = it }, label = { Text("No. HP / WhatsApp Orang Tua") })
            }
        },
        confirmButton = {
            val cls = classes.firstOrNull { it.id == classId }
            val matchedParentUid = users.firstOrNull {
                it.email.equals(parentEmail.trim(), ignoreCase = true)
            }?.userId
            val updatedParentUids = buildList {
                addAll(initial?.parentUids.orEmpty())
                if (!matchedParentUid.isNullOrBlank()) add(matchedParentUid)
            }.distinct()

            TextButton(
                enabled = code.isNotBlank() && fullName.isNotBlank() && classId.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: Student()).copy(
                            studentCode = code,
                            fullName = fullName,
                            classId = classId,
                            className = cls?.name ?: "",
                            parentName = parentName,
                            parentEmail = parentEmail,
                            parentUids = updatedParentUids,
                            gender = gender,
                            birthInfo = birthInfo,
                            address = address,
                            entryYear = entryYear,
                            readingTarget = readingTarget,
                            parentPhone = parentPhone,
                            photoBase64 = photoBase64
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SarprasEditorDialog(
    initial: SarprasItem?,
    onDismiss: () -> Unit,
    onSave: (SarprasItem) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Kitab & Iqro") }
    var qty by remember { mutableStateOf((initial?.quantity ?: 1L).toString()) }
    var condition by remember { mutableStateOf(initial?.conditionEnum ?: SarprasCondition.BAIK) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Sarpras" else "Edit Sarpras") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Barang / Fasilitas") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Kategori") })
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it.filter(Char::isDigit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("Jumlah") }
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SarprasCondition.entries.forEach { cond ->
                        FilterChip(
                            selected = condition == cond,
                            onClick = { condition = cond },
                            label = { Text(cond.label) }
                        )
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Keterangan") })
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && category.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: SarprasItem()).copy(
                            name = name,
                            category = category,
                            quantity = qty.toLongOrNull() ?: 0L,
                            condition = condition.name,
                            notes = notes
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SyllabusEditorDialog(
    initial: SyllabusItem?,
    classes: List<MadrasahClass>,
    onDismiss: () -> Unit,
    onSave: (SyllabusItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var period by remember { mutableStateOf(initial?.targetPeriod ?: "Semester 1") }
    var category by remember { mutableStateOf(initial?.categoryEnum ?: SyllabusCategory.HAFALAN_DOA) }
    var classId by remember { mutableStateOf(initial?.classId ?: classes.firstOrNull()?.id.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Materi Silabus" else "Edit Materi Silabus") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SyllabusCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                if (classes.isNotEmpty()) {
                    Text("Untuk Kelas:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        classes.forEach { cls ->
                            FilterChip(
                                selected = classId == cls.id,
                                onClick = { classId = cls.id },
                                label = { Text(cls.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Materi / Hafalan") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Deskripsi / Ayat") })
                OutlinedTextField(value = period, onValueChange = { period = it }, label = { Text("Target Periode") })
            }
        },
        confirmButton = {
            val cls = classes.firstOrNull { it.id == classId }
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: SyllabusItem()).copy(
                            classId = classId,
                            className = cls?.name ?: "Semua Kelas",
                            category = category.name,
                            title = title,
                            description = desc,
                            targetPeriod = period
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarEventDialog(
    initial: CalendarEvent?,
    hijriOffset: Int,
    onDismiss: () -> Unit,
    onSave: (CalendarEvent) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var dateKey by remember { mutableStateOf(initial?.dateKey ?: HijriCalendar.todayDateKey()) }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.categoryEnum ?: CalendarCategory.KEGIATAN) }
    val previewHijri = remember(dateKey, hijriOffset) {
        HijriCalendar.toHijri(dateKey, hijriOffset).formatted()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Agenda Kalender" else "Edit Agenda") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Judul Kegiatan / Hari Besar") })
                OutlinedTextField(value = dateKey, onValueChange = { dateKey = it }, label = { Text("Tanggal Masehi (YYYY-MM-DD)") })
                Text("Konversi Hijriyah: $previewHijri", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalendarCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Keterangan") })
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && HijriCalendar.parseDateKey(dateKey) != null,
                onClick = {
                    onSave(
                        (initial ?: CalendarEvent()).copy(
                            title = title,
                            dateKey = dateKey,
                            hijriLabel = previewHijri,
                            category = category.name,
                            description = desc
                        )
                    )
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoleAssignmentDialog(
    initialEmail: String,
    initialName: String,
    initialRole: UserRole,
    initialTeacherId: String,
    initialClassId: String,
    initialStudentIds: List<String>,
    existingUserUid: String?,
    teachers: List<Teacher>,
    classes: List<MadrasahClass>,
    students: List<Student>,
    onDismiss: () -> Unit,
    onSave: (String, String, UserRole, String, String, List<String>, String?) -> Unit
) {
    var email by remember { mutableStateOf(initialEmail) }
    var name by remember { mutableStateOf(initialName) }
    var role by remember { mutableStateOf(initialRole) }
    var teacherId by remember { mutableStateOf(initialTeacherId) }
    var classId by remember { mutableStateOf(initialClassId) }
    var linkedStudents by remember { mutableStateOf(initialStudentIds) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Penugasan Peran & Relasi") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    enabled = existingUserUid == null,
                    label = { Text("Email Akun Google") }
                )
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Pengguna") })
                Text("Pilih Peran (RBAC):", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UserRole.entries.forEach { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r.label) }
                        )
                    }
                }
                if (role == UserRole.GURU && teachers.isNotEmpty()) {
                    Text("Tautkan Profil Guru:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        teachers.forEach { t ->
                            FilterChip(
                                selected = teacherId == t.id,
                                onClick = {
                                    teacherId = t.id
                                    classId = t.assignedClassId
                                },
                                label = { Text(t.fullName) }
                            )
                        }
                    }
                }
                if (role == UserRole.GURU && classes.isNotEmpty()) {
                    Text("Kelas Binaan:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        classes.forEach { c ->
                            FilterChip(
                                selected = classId == c.id,
                                onClick = { classId = c.id },
                                label = { Text(c.name) }
                            )
                        }
                    }
                }
                if (role == UserRole.ORANG_TUA && students.isNotEmpty()) {
                    Text("Tautkan Santri (Anak):", style = MaterialTheme.typography.labelMedium)
                    students.forEach { s ->
                        val checked = s.id in linkedStudents
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    linkedStudents = if (isChecked) {
                                        (linkedStudents + s.id).distinct()
                                    } else {
                                        linkedStudents - s.id
                                    }
                                }
                            )
                            Text("${s.fullName} (${s.className})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            TextButton(
                enabled = email.contains("@"),
                onClick = {
                    onSave(email, name, role, teacherId, classId, linkedStudents, existingUserUid)
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
