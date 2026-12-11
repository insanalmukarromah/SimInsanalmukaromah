package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AttendanceStatus
import com.example.data.model.BookType
import com.example.data.model.CalendarEvent
import com.example.data.model.HancaRecord
import com.example.data.model.HancaStatus
import com.example.data.model.LearningProgress
import com.example.data.model.MadrasahClass
import com.example.data.model.RamadhanLog
import com.example.data.model.RaporRecord
import com.example.data.model.RoleAssignment
import com.example.data.model.SarprasItem
import com.example.data.model.SchoolProfile
import com.example.data.model.Student
import com.example.data.model.StudentAttendance
import com.example.data.model.SyllabusCategory
import com.example.data.model.SyllabusItem
import com.example.data.model.Teacher
import com.example.data.model.TeacherAttendance
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.YaumiyahLog
import com.example.data.repository.MadrasahReadRepository
import com.example.data.repository.MadrasahWriteRepository
import com.example.domain.HijriCalendar
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val readRepo: MadrasahReadRepository,
    private val writeRepo: MadrasahWriteRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedDateKey = MutableStateFlow(HijriCalendar.todayDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _selectedClassId = MutableStateFlow<String?>(null)
    val selectedClassId: StateFlow<String?> = _selectedClassId.asStateFlow()

    private val _previewRole = MutableStateFlow<UserRole?>(null)
    val previewRole: StateFlow<UserRole?> = _previewRole.asStateFlow()

    private val _substituteClassId = MutableStateFlow<String?>(null)
    val substituteClassId: StateFlow<String?> = _substituteClassId.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _profileBootstrapped = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            val res = readRepo.ensureCurrentUserProfile()
            if (res.isFailure) {
                _snackbarMessage.value = res.exceptionOrNull()?.localizedMessage ?: "Gagal memuat profil akun"
            }
            _profileBootstrapped.value = true
        }
    }

    val userProfile: StateFlow<UiState<UserProfile?>> = _profileBootstrapped
        .flatMapLatest { ready ->
            if (!ready) flowOf<UiState<UserProfile?>>(UiState.Loading)
            else readRepo.observeMyProfile().toUiState("profil")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val schoolProfile: StateFlow<SchoolProfile> = _profileBootstrapped
        .flatMapLatest { ready ->
            if (!ready) flowOf(SchoolProfile())
            else readRepo.observeSchoolProfile().catch { emit(SchoolProfile()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SchoolProfile())

    private data class ProfileScopeKey(val uid: String, val role: UserRole)

    private val resolvedProfileFlow: Flow<ProfileScopeKey?> = userProfile
        .map { state ->
            val profile = (state as? UiState.Success)?.data
            if (profile == null) null else ProfileScopeKey(profile.userId, profile.roleEnum)
        }
        .distinctUntilChanged()

    val classesState: StateFlow<UiState<List<MadrasahClass>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeClasses(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("kelas")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val teachersState: StateFlow<UiState<List<Teacher>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else if (scope.role == UserRole.ORANG_TUA) flowOf(UiState.Success(emptyList()))
            else readRepo.observeTeachers().toUiState("data guru")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val studentsState: StateFlow<UiState<List<Student>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeStudents(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("data santri")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val sarprasState: StateFlow<UiState<List<SarprasItem>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else if (scope.role == UserRole.ORANG_TUA) flowOf(UiState.Success(emptyList()))
            else readRepo.observeSarpras().toUiState("sarpras")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val syllabusState: StateFlow<UiState<List<SyllabusItem>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeSyllabus(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("silabus")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val calendarState: StateFlow<UiState<List<CalendarEvent>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeCalendarEvents(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("kalender")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val teacherAttendanceState: StateFlow<UiState<List<TeacherAttendance>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else if (scope.role == UserRole.ORANG_TUA) flowOf(UiState.Success(emptyList()))
            else readRepo.observeTeacherAttendance().toUiState("absensi guru")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val studentAttendanceState: StateFlow<UiState<List<StudentAttendance>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeStudentAttendance(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("absensi santri")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val hancaState: StateFlow<UiState<List<HancaRecord>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeHancaRecords(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("hanca")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val learningProgressState: StateFlow<UiState<List<LearningProgress>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeLearningProgress(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("materi ajar")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val yaumiyahState: StateFlow<UiState<List<YaumiyahLog>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeYaumiyahLogs(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("ibadah yaumiyah")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val ramadhanState: StateFlow<UiState<List<RamadhanLog>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeRamadhanLogs(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("shaum ramadhan")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val raporState: StateFlow<UiState<List<RaporRecord>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else readRepo.observeRaporRecords(isParentScope = scope.role == UserRole.ORANG_TUA).toUiState("e-rapor")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val allUsersState: StateFlow<UiState<List<UserProfile>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else if (scope.role != UserRole.ADMIN) flowOf(UiState.Success(emptyList()))
            else readRepo.observeUsersForAdmin().toUiState("daftar akun")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val roleAssignmentsState: StateFlow<UiState<List<RoleAssignment>>> = resolvedProfileFlow
        .flatMapLatest { scope ->
            if (scope == null) flowOf(UiState.Loading)
            else if (scope.role != UserRole.ADMIN) flowOf(UiState.Success(emptyList()))
            else readRepo.observeRoleAssignmentsForAdmin().toUiState("penugasan role")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    fun selectDate(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun selectClass(classId: String?) {
        _selectedClassId.value = classId
    }

    fun setPreviewRole(role: UserRole?) {
        _previewRole.value = role
    }

    fun setSubstituteClassId(classId: String?) {
        _substituteClassId.value = classId
        if (classId != null) {
            _selectedClassId.value = classId
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun refreshRoleProfile() {
        viewModelScope.launch {
            val result = readRepo.ensureCurrentUserProfile()
            if (result.isSuccess) {
                val p = result.getOrNull()
                _snackbarMessage.value = "Peran akun tersinkron: ${p?.roleEnum?.label ?: "Aktif"}"
            } else {
                _snackbarMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menyegarkan peran akun"
            }
        }
    }

    private fun currentStaffUids(): List<String> {
        val fromUsers = (allUsersState.value as? UiState.Success)?.data
            ?.filter { it.roleEnum != UserRole.ORANG_TUA }
            ?.map { it.userId }
            ?: emptyList()
        val fromTeachers = (teachersState.value as? UiState.Success)?.data
            ?.mapNotNull { it.userUid.takeIf(String::isNotBlank) }
            ?: emptyList()
        return (fromUsers + fromTeachers + currentUserId).filter { it.isNotBlank() }.distinct()
    }

    private fun currentParentUids(): List<String> {
        val fromStudents = (studentsState.value as? UiState.Success)?.data
            ?.flatMap { it.parentUids }
            ?: emptyList()
        return fromStudents.filter { it.isNotBlank() }.distinct()
    }

    private fun currentAdminUids(): List<String> {
        val fromUsers = (allUsersState.value as? UiState.Success)?.data
            ?.filter { it.roleEnum == UserRole.ADMIN }
            ?.map { it.userId }
            ?: emptyList()
        return (fromUsers + currentUserId).filter { it.isNotBlank() }.distinct()
    }

    fun saveSchoolProfile(profile: SchoolProfile) = launchWrite("Profil Madrasah disimpan") {
        writeRepo.saveSchoolProfile(profile)
    }

    fun saveClass(item: MadrasahClass) = launchWrite("Data Kelas disimpan") {
        writeRepo.saveClass(item, currentStaffUids(), currentParentUids())
    }

    fun saveTeacher(item: Teacher) = launchWrite("Data Guru disimpan") {
        writeRepo.saveTeacher(item, currentStaffUids())
    }

    fun saveStudent(item: Student) = launchWrite("Data Santri disimpan") {
        writeRepo.saveStudent(item, currentStaffUids())
    }

    fun saveSarpras(item: SarprasItem) = launchWrite("Data Sarpras disimpan") {
        writeRepo.saveSarpras(item, currentStaffUids())
    }

    fun saveSyllabus(item: SyllabusItem) = launchWrite("Materi Silabus disimpan") {
        writeRepo.saveSyllabus(item, currentStaffUids(), currentParentUids())
    }

    fun toggleSyllabusCompleted(syllabusId: String, completed: Boolean) = launchWrite("Status silabus diperbarui") {
        writeRepo.toggleSyllabusCompleted(syllabusId, completed)
    }

    fun saveCalendarEvent(item: CalendarEvent) = launchWrite("Agenda Kalender disimpan") {
        writeRepo.saveCalendarEvent(item, currentStaffUids(), currentParentUids())
    }

    fun deleteDocument(collection: String, docId: String) = launchWrite("Data berhasil dihapus") {
        writeRepo.deleteDocument(collection, docId)
    }

    fun assignRoleAndLinks(
        email: String,
        displayName: String,
        role: UserRole,
        teacherId: String,
        assignedClassId: String,
        linkedStudentIds: List<String>,
        existingUserUid: String?
    ) = launchWrite("Penugasan peran berhasil disimpan") {
        val cleanEmail = email.trim().lowercase()
        val matchedUid = existingUserUid?.takeIf { it.isNotBlank() }
            ?: (allUsersState.value as? UiState.Success)?.data
                ?.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
                ?.userId
        writeRepo.assignUserRoleAndLinks(
            email = email,
            displayName = displayName,
            role = role,
            teacherId = teacherId,
            assignedClassId = assignedClassId,
            linkedStudentIds = linkedStudentIds,
            existingUserUid = matchedUid,
            adminUids = currentAdminUids()
        )
    }

    fun recordTeacherAttendance(teacher: Teacher, status: AttendanceStatus, notes: String = "") =
        launchWrite("Absensi ${teacher.fullName}: ${status.label}") {
            writeRepo.recordTeacherAttendance(_selectedDateKey.value, teacher, status, notes, currentStaffUids())
        }

    fun recordStudentAttendance(student: Student, status: AttendanceStatus, notes: String = "") =
        launchWrite("Absensi ${student.fullName}: ${status.label}") {
            val isSub = _substituteClassId.value != null
            writeRepo.recordStudentAttendance(_selectedDateKey.value, student, status, notes, isSub, currentStaffUids())
        }

    fun saveHancaEvaluation(
        student: Student,
        bookType: BookType,
        iqroVolume: Long,
        iqroPage: Long,
        iqroLine: Long,
        quranSurah: String,
        quranAyah: String,
        materialDetail: String,
        status: HancaStatus,
        notes: String
    ) = launchWrite("Evaluasi Hanca ${student.fullName} terkirim ke Orang Tua") {
        val isSub = _substituteClassId.value != null
        writeRepo.saveHancaEvaluation(
            dateKey = _selectedDateKey.value,
            student = student,
            bookType = bookType,
            iqroVolume = iqroVolume,
            iqroPage = iqroPage,
            iqroLine = iqroLine,
            quranSurah = quranSurah,
            quranAyah = quranAyah,
            materialDetail = materialDetail,
            status = status,
            notes = notes,
            isSubstituteMode = isSub,
            staffUids = currentStaffUids()
        )
    }

    fun saveLearningProgress(
        student: Student,
        category: SyllabusCategory,
        memorizationTopic: String,
        fiqhTopic: String,
        historyTopic: String,
        notes: String
    ) = launchWrite("Progres materi ${student.fullName} disimpan") {
        val isSub = _substituteClassId.value != null
        writeRepo.saveLearningProgress(
            dateKey = _selectedDateKey.value,
            student = student,
            category = category,
            memorizationTopic = memorizationTopic,
            fiqhTopic = fiqhTopic,
            historyTopic = historyTopic,
            notes = notes,
            isSubstituteMode = isSub,
            staffUids = currentStaffUids()
        )
    }

    fun saveYaumiyahChecklist(student: Student, log: YaumiyahLog, isParentActor: Boolean) =
        launchWrite("Ceklis Ibadah Yaumiyah ${student.fullName} disimpan") {
            writeRepo.saveYaumiyahChecklist(_selectedDateKey.value, student, log, isParentActor, currentStaffUids())
        }

    fun saveRamadhanChecklist(
        hijriYear: Long,
        student: Student,
        completedDays: Set<Int>,
        validatedByTeacher: Boolean,
        isParentActor: Boolean
    ) = launchWrite("Ceklis Shaum Ramadhan ${student.fullName} ($hijriYear H) disimpan") {
        writeRepo.saveRamadhanChecklist(
            hijriYear = hijriYear,
            student = student,
            completedDays = completedDays,
            validatedByTeacher = validatedByTeacher,
            isParentActor = isParentActor,
            staffUids = currentStaffUids()
        )
    }

    fun saveRapor(rapor: RaporRecord, student: Student) =
        launchWrite("e-Rapor ${student.fullName} disimpan (${rapor.statusEnum.label})") {
            writeRepo.saveRaporRecord(rapor, student, currentStaffUids())
        }

    fun approveRapor(rapor: RaporRecord, approverName: String) {
        val today = _selectedDateKey.value
        val gregorian = HijriCalendar.formatGregorianIndonesian(today)
        launchWrite("e-Rapor ${rapor.studentName} disahkan secara digital") {
            writeRepo.approveRapor(rapor.id, approverName, gregorian)
        }
    }

    private fun launchWrite(successMsg: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            val result = block()
            if (result.isSuccess) {
                _snackbarMessage.value = successMsg
            } else {
                _snackbarMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan data"
            }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Gagal memuat $label", rootError)
                emit(UiState.Error(rootError.message ?: "Gagal memuat $label"))
            }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
