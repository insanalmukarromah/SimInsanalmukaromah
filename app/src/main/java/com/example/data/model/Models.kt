package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val label: String) {
    ADMIN("Admin"),
    KEPALA_MADRASAH("Kepala Madrasah"),
    GURU("Guru Kelas"),
    ORANG_TUA("Orang Tua Santri");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: ORANG_TUA
    }
}

enum class AttendanceStatus(val label: String) {
    HADIR("Hadir"),
    SAKIT("Sakit"),
    IZIN("Izin"),
    ALPA("Alpa");

    companion object {
        fun fromRaw(raw: String?): AttendanceStatus =
            entries.firstOrNull { it.name == raw } ?: HADIR
    }
}

enum class BookType(val label: String) {
    IQRO("Iqro"),
    AL_QURAN("Al-Qur'an");

    companion object {
        fun fromRaw(raw: String?): BookType =
            entries.firstOrNull { it.name == raw } ?: IQRO
    }
}

enum class HancaStatus(val label: String) {
    LANCAR("Lancar"),
    BELUM_LANCAR("Belum Lancar"),
    DIULANGI("Diulangi"),
    PERLU_BIMBINGAN("Perlu Bimbingan");

    companion object {
        fun fromRaw(raw: String?): HancaStatus =
            entries.firstOrNull { it.name == raw } ?: LANCAR
    }
}

enum class SyllabusCategory(val label: String) {
    FIQH_IBADAH("Fiqh Ibadah"),
    SEJARAH_ISLAM("Sejarah Islam"),
    HAFALAN_QURAN("Hafalan Qur'an"),
    HAFALAN_DOA("Hafalan Do'a");

    companion object {
        fun fromRaw(raw: String?): SyllabusCategory =
            entries.firstOrNull { it.name == raw } ?: HAFALAN_DOA
    }
}

enum class SarprasCondition(val label: String) {
    BAIK("Baik"),
    PERLU_PERBAIKAN("Perlu Perbaikan"),
    RUSAK("Rusak");

    companion object {
        fun fromRaw(raw: String?): SarprasCondition =
            entries.firstOrNull { it.name == raw } ?: BAIK
    }
}

enum class CalendarCategory(val label: String) {
    KEGIATAN("Kegiatan Madrasah"),
    HARI_BESAR("Hari Besar Islam"),
    RAMADHAN("Agenda Ramadhan"),
    UJIAN("Ujian / Evaluasi"),
    LIBUR("Hari Libur");

    companion object {
        fun fromRaw(raw: String?): CalendarCategory =
            entries.firstOrNull { it.name == raw } ?: KEGIATAN
    }
}

enum class RaporStatus(val label: String) {
    DRAFT("Draf Guru"),
    SUBMITTED("Menunggu Pengesahan"),
    APPROVED("Disahkan Kepala Madrasah");

    companion object {
        fun fromRaw(raw: String?): RaporStatus =
            entries.firstOrNull { it.name == raw } ?: DRAFT
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = UserRole.ORANG_TUA.name,
    val teacherId: String = "",
    val assignedClassId: String = "",
    val linkedStudentIds: List<String> = emptyList(),
    val adminUids: List<String> = emptyList(),
    val phone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val roleEnum: UserRole get() = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class RoleAssignment(
    @DocumentId val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = UserRole.ORANG_TUA.name,
    val teacherId: String = "",
    val assignedClassId: String = "",
    val linkedStudentIds: List<String> = emptyList(),
    val adminUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val roleEnum: UserRole get() = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class SchoolProfile(
    @DocumentId val id: String = "",
    val schoolName: String = "Madrasah Insan Al Mukaromah",
    val nslpq: String = "",
    val address: String = "Cibiru, Bandung",
    val headmasterName: String = "",
    val academicYear: String = "2026/2027 M - 1448 H",
    val hijriOffsetDays: Long = 0L,
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MadrasahClass(
    @DocumentId val id: String = "",
    val name: String = "",
    val level: String = "",
    val homeroomTeacherId: String = "",
    val homeroomTeacherName: String = "",
    val homeroomTeacherUid: String = "",
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Teacher(
    @DocumentId val id: String = "",
    val teacherCode: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val userUid: String = "",
    val assignedClassId: String = "",
    val assignedClassName: String = "",
    val staffUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Student(
    @DocumentId val id: String = "",
    val studentCode: String = "",
    val fullName: String = "",
    val classId: String = "",
    val className: String = "",
    val parentName: String = "",
    val parentEmail: String = "",
    val parentUids: List<String> = emptyList(),
    val staffUids: List<String> = emptyList(),
    val gender: String = "L",
    val birthInfo: String = "",
    val address: String = "",
    val entryYear: String = "",
    val readingTarget: String = "",
    val parentPhone: String = "",
    val photoBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SarprasItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "",
    val quantity: Long = 0L,
    val condition: String = SarprasCondition.BAIK.name,
    val notes: String = "",
    val staffUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val conditionEnum: SarprasCondition get() = SarprasCondition.fromRaw(condition)
}

@Keep
@IgnoreExtraProperties
data class SyllabusItem(
    @DocumentId val id: String = "",
    val classId: String = "",
    val className: String = "",
    val category: String = SyllabusCategory.HAFALAN_DOA.name,
    val title: String = "",
    val description: String = "",
    val targetPeriod: String = "",
    val completedStatus: Boolean = false,
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: SyllabusCategory get() = SyllabusCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class CalendarEvent(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val dateKey: String = "",
    val hijriLabel: String = "",
    val category: String = CalendarCategory.KEGIATAN.name,
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: CalendarCategory get() = CalendarCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class TeacherAttendance(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val teacherUid: String = "",
    val status: String = AttendanceStatus.HADIR.name,
    val notes: String = "",
    val recordedByUid: String = "",
    val staffUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: AttendanceStatus get() = AttendanceStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class StudentAttendance(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val status: String = AttendanceStatus.HADIR.name,
    val notes: String = "",
    val recordedByUid: String = "",
    val substituteTeacherFlag: Boolean = false,
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: AttendanceStatus get() = AttendanceStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class HancaRecord(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val bookType: String = BookType.IQRO.name,
    val iqroVolume: Long = 0L,
    val iqroPage: Long = 0L,
    val iqroLine: Long = 0L,
    val quranSurah: String = "",
    val quranAyah: String = "",
    val materialDetail: String = "",
    val status: String = HancaStatus.LANCAR.name,
    val notes: String = "",
    val recordedByUid: String = "",
    val substituteTeacherFlag: Boolean = false,
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val bookTypeEnum: BookType get() = BookType.fromRaw(bookType)
    val statusEnum: HancaStatus get() = HancaStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class LearningProgress(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val category: String = SyllabusCategory.HAFALAN_DOA.name,
    val memorizationTopic: String = "",
    val fiqhTopic: String = "",
    val historyTopic: String = "",
    val notes: String = "",
    val recordedByUid: String = "",
    val substituteTeacherFlag: Boolean = false,
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: SyllabusCategory get() = SyllabusCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class YaumiyahLog(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val subuh: Boolean = false,
    val dzuhur: Boolean = false,
    val ashar: Boolean = false,
    val maghrib: Boolean = false,
    val isya: Boolean = false,
    val shaumActive: Boolean = false,
    val shaumDone: Boolean = false,
    val tarawih: Boolean = false,
    val shaumSunnahSeninKamis: Boolean = false,
    val sholatDuha: Boolean = false,
    val sholatTahajjud: Boolean = false,
    val validatedByTeacher: Boolean = false,
    val updatedByUid: String = "",
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RamadhanLog(
    @DocumentId val id: String = "",
    val hijriYear: Long = 1448L,
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val completedDays: List<Long> = emptyList(),
    val validatedByTeacher: Boolean = false,
    val updatedByUid: String = "",
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val completedDaySet: Set<Int>
        get() = completedDays.mapNotNull { it.toInt().takeIf { d -> d in 1..30 } }.toSet()

    val completedCount: Int
        get() = completedDaySet.size
}

@Keep
@IgnoreExtraProperties
data class RaporRecord(
    @DocumentId val id: String = "",
    val academicYear: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val studentCode: String = "",
    val classId: String = "",
    val className: String = "",
    val quranScore: Long = 0L,
    val memorizationScore: Long = 0L,
    val fiqhScore: Long = 0L,
    val historyScore: Long = 0L,
    val characterScore: Long = 0L,
    val teacherNote: String = "",
    val teacherName: String = "",
    val status: String = RaporStatus.DRAFT.name,
    val approvedByName: String = "",
    val approvedAtText: String = "",
    val staffUids: List<String> = emptyList(),
    val parentUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: RaporStatus get() = RaporStatus.fromRaw(status)
    val averageScore: Double
        get() = (quranScore + memorizationScore + fiqhScore + historyScore + characterScore) / 5.0
}
