package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AttendanceStatus
import com.example.data.model.BookType
import com.example.data.model.CalendarCategory
import com.example.data.model.CalendarEvent
import com.example.data.model.HancaStatus
import com.example.data.model.MadrasahClass
import com.example.data.model.RaporRecord
import com.example.data.model.RaporStatus
import com.example.data.model.SarprasCondition
import com.example.data.model.SarprasItem
import com.example.data.model.SchoolProfile
import com.example.data.model.Student
import com.example.data.model.SyllabusCategory
import com.example.data.model.SyllabusItem
import com.example.data.model.Teacher
import com.example.data.model.UserRole
import com.example.data.model.YaumiyahLog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class MadrasahWriteRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
    }

    suspend fun saveSchoolProfile(profile: SchoolProfile): Result<Unit> {
        val docPath = "school_profile/main"
        return try {
            val uid = requireUserId()
            require(profile.schoolName.trim().isNotEmpty()) { "Nama madrasah wajib diisi." }
            val docRef = db.collection("school_profile").document("main")
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "schoolName" to profile.schoolName.trim().take(120),
                        "nslpq" to profile.nslpq.trim().take(50),
                        "address" to profile.address.trim().take(250),
                        "headmasterName" to profile.headmasterName.trim().take(100),
                        "academicYear" to profile.academicYear.trim().ifBlank { "2026/2027 M - 1448 H" }.take(40),
                        "hijriOffsetDays" to profile.hijriOffsetDays.coerceIn(-2L, 2L),
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "schoolName" to profile.schoolName.trim().take(120),
                        "nslpq" to profile.nslpq.trim().take(50),
                        "address" to profile.address.trim().take(250),
                        "headmasterName" to profile.headmasterName.trim().take(100),
                        "academicYear" to profile.academicYear.trim().ifBlank { "2026/2027 M - 1448 H" }.take(40),
                        "hijriOffsetDays" to profile.hijriOffsetDays.coerceIn(-2L, 2L),
                        "updatedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveClass(item: MadrasahClass, staffUids: List<String>, parentUids: List<String>): Result<Unit> {
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection("classes").document() else db.collection("classes").document(item.id)
        return try {
            val uid = requireUserId()
            require(item.name.trim().isNotEmpty()) { "Nama kelas wajib diisi." }
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val mergedParents = parentUids.distinct().take(200)
            if (isNew) {
                docRef.set(
                    mapOf(
                        "name" to item.name.trim().take(80),
                        "level" to item.level.trim().ifBlank { "Umum" }.take(50),
                        "homeroomTeacherId" to item.homeroomTeacherId.take(64),
                        "homeroomTeacherName" to item.homeroomTeacherName.take(100),
                        "homeroomTeacherUid" to item.homeroomTeacherUid.take(128),
                        "staffUids" to mergedStaff,
                        "parentUids" to mergedParents,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to item.name.trim().take(80),
                        "level" to item.level.trim().ifBlank { "Umum" }.take(50),
                        "homeroomTeacherId" to item.homeroomTeacherId.take(64),
                        "homeroomTeacherName" to item.homeroomTeacherName.take(100),
                        "homeroomTeacherUid" to item.homeroomTeacherUid.take(128),
                        "staffUids" to mergedStaff,
                        "parentUids" to mergedParents,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveTeacher(item: Teacher, staffUids: List<String>): Result<Unit> {
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection("teachers").document() else db.collection("teachers").document(item.id)
        return try {
            val uid = requireUserId()
            require(item.teacherCode.trim().isNotEmpty() && item.fullName.trim().isNotEmpty()) {
                "ID Guru dan Nama Guru wajib diisi."
            }
            val mergedStaff = (staffUids + uid + item.userUid).filter { it.isNotBlank() }.distinct().take(50)
            if (isNew) {
                docRef.set(
                    mapOf(
                        "teacherCode" to item.teacherCode.trim().take(40),
                        "fullName" to item.fullName.trim().take(100),
                        "email" to item.email.trim().lowercase().take(150),
                        "phone" to item.phone.trim().take(30),
                        "userUid" to item.userUid.take(128),
                        "assignedClassId" to item.assignedClassId.take(64),
                        "assignedClassName" to item.assignedClassName.take(80),
                        "staffUids" to mergedStaff,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "teacherCode" to item.teacherCode.trim().take(40),
                        "fullName" to item.fullName.trim().take(100),
                        "email" to item.email.trim().lowercase().take(150),
                        "phone" to item.phone.trim().take(30),
                        "userUid" to item.userUid.take(128),
                        "assignedClassId" to item.assignedClassId.take(64),
                        "assignedClassName" to item.assignedClassName.take(80),
                        "staffUids" to mergedStaff,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveStudent(item: Student, staffUids: List<String>): Result<Unit> {
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection("students").document() else db.collection("students").document(item.id)
        return try {
            val uid = requireUserId()
            require(item.studentCode.trim().isNotEmpty() && item.fullName.trim().isNotEmpty() && item.classId.isNotBlank()) {
                "ID Santri, Nama Santri, dan Kelas wajib diisi."
            }
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val gender = if (item.gender == "P") "P" else "L"
            val safePhoto = item.photoBase64.take(260000)
            if (isNew) {
                docRef.set(
                    mapOf(
                        "studentCode" to item.studentCode.trim().take(40),
                        "fullName" to item.fullName.trim().take(100),
                        "classId" to item.classId.take(64),
                        "className" to item.className.take(80),
                        "parentName" to item.parentName.trim().take(100),
                        "parentEmail" to item.parentEmail.trim().lowercase().take(150),
                        "parentUids" to item.parentUids.distinct().take(10),
                        "staffUids" to mergedStaff,
                        "gender" to gender,
                        "birthInfo" to item.birthInfo.trim().take(100),
                        "address" to item.address.trim().take(250),
                        "entryYear" to item.entryYear.trim().take(20),
                        "readingTarget" to item.readingTarget.trim().take(150),
                        "parentPhone" to item.parentPhone.trim().take(30),
                        "photoBase64" to safePhoto,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "studentCode" to item.studentCode.trim().take(40),
                        "fullName" to item.fullName.trim().take(100),
                        "classId" to item.classId.take(64),
                        "className" to item.className.take(80),
                        "parentName" to item.parentName.trim().take(100),
                        "parentEmail" to item.parentEmail.trim().lowercase().take(150),
                        "parentUids" to item.parentUids.distinct().take(10),
                        "staffUids" to mergedStaff,
                        "gender" to gender,
                        "birthInfo" to item.birthInfo.trim().take(100),
                        "address" to item.address.trim().take(250),
                        "entryYear" to item.entryYear.trim().take(20),
                        "readingTarget" to item.readingTarget.trim().take(150),
                        "parentPhone" to item.parentPhone.trim().take(30),
                        "photoBase64" to safePhoto,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveSarpras(item: SarprasItem, staffUids: List<String>): Result<Unit> {
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection("sarpras").document() else db.collection("sarpras").document(item.id)
        return try {
            val uid = requireUserId()
            require(item.name.trim().isNotEmpty() && item.category.trim().isNotEmpty()) {
                "Nama sarana dan kategori wajib diisi."
            }
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val condition = SarprasCondition.fromRaw(item.condition).name
            if (isNew) {
                docRef.set(
                    mapOf(
                        "name" to item.name.trim().take(100),
                        "category" to item.category.trim().take(50),
                        "quantity" to item.quantity.coerceIn(0L, 100000L),
                        "condition" to condition,
                        "notes" to item.notes.trim().take(250),
                        "staffUids" to mergedStaff,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to item.name.trim().take(100),
                        "category" to item.category.trim().take(50),
                        "quantity" to item.quantity.coerceIn(0L, 100000L),
                        "condition" to condition,
                        "notes" to item.notes.trim().take(250),
                        "staffUids" to mergedStaff,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveSyllabus(
        item: SyllabusItem,
        staffUids: List<String>,
        parentUids: List<String>
    ): Result<Unit> {
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection("syllabus").document() else db.collection("syllabus").document(item.id)
        return try {
            val uid = requireUserId()
            require(item.title.trim().isNotEmpty()) { "Judul materi ajar wajib diisi." }
            val category = SyllabusCategory.fromRaw(item.category).name
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val mergedParents = parentUids.distinct().take(200)
            if (isNew) {
                docRef.set(
                    mapOf(
                        "classId" to item.classId.take(64),
                        "className" to item.className.take(80),
                        "category" to category,
                        "title" to item.title.trim().take(150),
                        "description" to item.description.trim().take(400),
                        "targetPeriod" to item.targetPeriod.trim().take(60),
                        "completedStatus" to item.completedStatus,
                        "staffUids" to mergedStaff,
                        "parentUids" to mergedParents,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "classId" to item.classId.take(64),
                        "className" to item.className.take(80),
                        "category" to category,
                        "title" to item.title.trim().take(150),
                        "description" to item.description.trim().take(400),
                        "targetPeriod" to item.targetPeriod.trim().take(60),
                        "completedStatus" to item.completedStatus,
                        "staffUids" to mergedStaff,
                        "parentUids" to mergedParents,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleSyllabusCompleted(syllabusId: String, completed: Boolean): Result<Unit> {
        val docRef = db.collection("syllabus").document(syllabusId)
        return try {
            requireUserId()
            require(syllabusId.isNotBlank())
            docRef.update(
                mapOf(
                    "completedStatus" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCalendarEvent(
        item: CalendarEvent,
        staffUids: List<String>,
        parentUids: List<String>
    ): Result<Unit> {
        val isNew = item.id.isBlank()
        val docRef = if (isNew) db.collection("calendar_events").document() else db.collection("calendar_events").document(item.id)
        return try {
            val uid = requireUserId()
            require(item.title.trim().isNotEmpty() && item.dateKey.length == 10) {
                "Judul kegiatan dan tanggal Masehi (YYYY-MM-DD) wajib valid."
            }
            val category = CalendarCategory.fromRaw(item.category).name
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val mergedParents = parentUids.distinct().take(200)
            if (isNew) {
                docRef.set(
                    mapOf(
                        "title" to item.title.trim().take(120),
                        "description" to item.description.trim().take(400),
                        "dateKey" to item.dateKey,
                        "hijriLabel" to item.hijriLabel.ifBlank { "-" }.take(80),
                        "category" to category,
                        "staffUids" to mergedStaff,
                        "parentUids" to mergedParents,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to item.title.trim().take(120),
                        "description" to item.description.trim().take(400),
                        "dateKey" to item.dateKey,
                        "hijriLabel" to item.hijriLabel.ifBlank { "-" }.take(80),
                        "category" to category,
                        "staffUids" to mergedStaff,
                        "parentUids" to mergedParents,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(collection: String, docId: String): Result<Unit> {
        val docRef = db.collection(collection).document(docId)
        return try {
            requireUserId()
            require(docId.isNotBlank())
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun assignUserRoleAndLinks(
        email: String,
        displayName: String,
        role: UserRole,
        teacherId: String,
        assignedClassId: String,
        linkedStudentIds: List<String>,
        existingUserUid: String?,
        adminUids: List<String>
    ): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        val docRef = db.collection("role_assignments").document(cleanEmail)
        return try {
            val uid = requireUserId()
            require(cleanEmail.contains("@") && cleanEmail.length <= 150) { "Format email tidak valid." }
            val mergedAdmins = (adminUids + uid).distinct().take(20)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "displayName" to displayName.trim().ifBlank { cleanEmail.substringBefore("@") }.take(100),
                        "role" to role.name,
                        "teacherId" to teacherId.take(64),
                        "assignedClassId" to assignedClassId.take(64),
                        "linkedStudentIds" to linkedStudentIds.distinct().take(20),
                        "adminUids" to mergedAdmins,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "email" to cleanEmail,
                        "displayName" to displayName.trim().ifBlank { cleanEmail.substringBefore("@") }.take(100),
                        "role" to role.name,
                        "teacherId" to teacherId.take(64),
                        "assignedClassId" to assignedClassId.take(64),
                        "linkedStudentIds" to linkedStudentIds.distinct().take(20),
                        "adminUids" to mergedAdmins,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val resolvedUserUid = existingUserUid?.takeIf { it.isNotBlank() } ?: runCatching {
                db.collection("users")
                    .whereEqualTo("email", cleanEmail)
                    .limit(1)
                    .get()
                    .await()
                    .documents
                    .firstOrNull()
                    ?.id
            }.getOrNull()

            if (!resolvedUserUid.isNullOrBlank()) {
                db.collection("users").document(resolvedUserUid).update(
                    mapOf(
                        "role" to role.name,
                        "teacherId" to teacherId.take(64),
                        "assignedClassId" to assignedClassId.take(64),
                        "linkedStudentIds" to linkedStudentIds.distinct().take(20),
                        "adminUids" to mergedAdmins,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                // Synchronize staffUids or parentUids on related documents
                if (role == UserRole.ORANG_TUA && linkedStudentIds.isNotEmpty()) {
                    syncParentAccessForStudents(resolvedUserUid, linkedStudentIds)
                } else if (role != UserRole.ORANG_TUA) {
                    syncStaffAccessAcrossCollections(resolvedUserUid)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    private suspend fun syncParentAccessForStudents(parentUid: String, studentIds: List<String>) {
        val batch = db.batch()
        for (sid in studentIds) {
            batch.update(db.collection("students").document(sid), "parentUids", FieldValue.arrayUnion(parentUid))
        }
        val collectionsToSync = listOf("classes", "syllabus", "calendar_events")
        for (col in collectionsToSync) {
            val docs = db.collection(col).get().await()
            for (d in docs.documents) {
                batch.update(d.reference, "parentUids", FieldValue.arrayUnion(parentUid))
            }
        }
        val studentScoped = listOf("attendance_students", "hanca_records", "learning_progress", "yaumiyah_logs", "ramadhan_logs", "rapor_records")
        for (col in studentScoped) {
            val docs = db.collection(col).whereIn("studentId", studentIds.take(10)).get().await()
            for (d in docs.documents) {
                batch.update(d.reference, "parentUids", FieldValue.arrayUnion(parentUid))
            }
        }
        batch.commit().await()
    }

    private suspend fun syncStaffAccessAcrossCollections(staffUid: String) {
        val batch = db.batch()
        val collections = listOf(
            "classes", "teachers", "students", "sarpras", "syllabus", "calendar_events",
            "attendance_teachers", "attendance_students", "hanca_records", "learning_progress",
            "yaumiyah_logs", "ramadhan_logs", "rapor_records"
        )
        for (col in collections) {
            val docs = db.collection(col).get().await()
            for (d in docs.documents) {
                batch.update(d.reference, "staffUids", FieldValue.arrayUnion(staffUid))
            }
        }
        batch.commit().await()
    }

    suspend fun recordTeacherAttendance(
        dateKey: String,
        teacher: Teacher,
        status: AttendanceStatus,
        notes: String,
        staffUids: List<String>
    ): Result<Unit> {
        val docId = "${dateKey}_${teacher.id}"
        val docRef = db.collection("attendance_teachers").document(docId)
        return try {
            val uid = requireUserId()
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "status" to status.name,
                        "notes" to notes.trim().take(250),
                        "recordedByUid" to uid,
                        "staffUids" to mergedStaff,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "dateKey" to dateKey,
                        "teacherId" to teacher.id,
                        "teacherName" to teacher.fullName.take(100),
                        "teacherUid" to teacher.userUid,
                        "status" to status.name,
                        "notes" to notes.trim().take(250),
                        "recordedByUid" to uid,
                        "staffUids" to mergedStaff,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordStudentAttendance(
        dateKey: String,
        student: Student,
        status: AttendanceStatus,
        notes: String,
        isSubstituteMode: Boolean,
        staffUids: List<String>
    ): Result<Unit> {
        val docId = "${dateKey}_${student.id}"
        val docRef = db.collection("attendance_students").document(docId)
        return try {
            val uid = requireUserId()
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "status" to status.name,
                        "notes" to notes.trim().take(250),
                        "recordedByUid" to uid,
                        "substituteTeacherFlag" to isSubstituteMode,
                        "staffUids" to mergedStaff,
                        "parentUids" to student.parentUids.take(10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "dateKey" to dateKey,
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(100),
                        "classId" to student.classId,
                        "status" to status.name,
                        "notes" to notes.trim().take(250),
                        "recordedByUid" to uid,
                        "substituteTeacherFlag" to isSubstituteMode,
                        "staffUids" to mergedStaff,
                        "parentUids" to student.parentUids.take(10),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveHancaEvaluation(
        dateKey: String,
        student: Student,
        bookType: BookType,
        iqroVolume: Long,
        iqroPage: Long,
        iqroLine: Long,
        quranSurah: String,
        quranAyah: String,
        materialDetail: String,
        status: HancaStatus,
        notes: String,
        isSubstituteMode: Boolean,
        staffUids: List<String>
    ): Result<Unit> {
        val docId = "${dateKey}_${student.id}"
        val docRef = db.collection("hanca_records").document(docId)
        return try {
            val uid = requireUserId()
            require(materialDetail.trim().isNotEmpty()) { "Halaman Iqro atau Surat/Ayat wajib diisi." }
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val safeVolume = if (bookType == BookType.IQRO) iqroVolume.coerceIn(1L, 6L) else 0L
            val safePage = if (bookType == BookType.IQRO) iqroPage.coerceIn(1L, 40L) else 0L
            val safeLine = if (bookType == BookType.IQRO) iqroLine.coerceIn(1L, 15L) else 0L
            val safeSurah = if (bookType == BookType.AL_QURAN) quranSurah.trim().take(80) else ""
            val safeAyah = if (bookType == BookType.AL_QURAN) quranAyah.trim().take(40) else ""
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "bookType" to bookType.name,
                        "iqroVolume" to safeVolume,
                        "iqroPage" to safePage,
                        "iqroLine" to safeLine,
                        "quranSurah" to safeSurah,
                        "quranAyah" to safeAyah,
                        "materialDetail" to materialDetail.trim().take(150),
                        "status" to status.name,
                        "notes" to notes.trim().take(300),
                        "recordedByUid" to uid,
                        "substituteTeacherFlag" to isSubstituteMode,
                        "staffUids" to mergedStaff,
                        "parentUids" to student.parentUids.take(10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "dateKey" to dateKey,
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(100),
                        "classId" to student.classId,
                        "bookType" to bookType.name,
                        "iqroVolume" to safeVolume,
                        "iqroPage" to safePage,
                        "iqroLine" to safeLine,
                        "quranSurah" to safeSurah,
                        "quranAyah" to safeAyah,
                        "materialDetail" to materialDetail.trim().take(150),
                        "status" to status.name,
                        "notes" to notes.trim().take(300),
                        "recordedByUid" to uid,
                        "substituteTeacherFlag" to isSubstituteMode,
                        "staffUids" to mergedStaff,
                        "parentUids" to student.parentUids.take(10),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveLearningProgress(
        dateKey: String,
        student: Student,
        category: SyllabusCategory,
        memorizationTopic: String,
        fiqhTopic: String,
        historyTopic: String,
        notes: String,
        isSubstituteMode: Boolean,
        staffUids: List<String>
    ): Result<Unit> {
        val docId = "${dateKey}_${student.id}"
        val docRef = db.collection("learning_progress").document(docId)
        return try {
            val uid = requireUserId()
            require(memorizationTopic.trim().isNotEmpty()) { "Target hafalan (Surat/Do'a) wajib diisi." }
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "category" to category.name,
                        "memorizationTopic" to memorizationTopic.trim().take(150),
                        "fiqhTopic" to fiqhTopic.trim().take(150),
                        "historyTopic" to historyTopic.trim().take(150),
                        "notes" to notes.trim().take(300),
                        "recordedByUid" to uid,
                        "substituteTeacherFlag" to isSubstituteMode,
                        "staffUids" to mergedStaff,
                        "parentUids" to student.parentUids.take(10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "dateKey" to dateKey,
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(100),
                        "classId" to student.classId,
                        "category" to category.name,
                        "memorizationTopic" to memorizationTopic.trim().take(150),
                        "fiqhTopic" to fiqhTopic.trim().take(150),
                        "historyTopic" to historyTopic.trim().take(150),
                        "notes" to notes.trim().take(300),
                        "recordedByUid" to uid,
                        "substituteTeacherFlag" to isSubstituteMode,
                        "staffUids" to mergedStaff,
                        "parentUids" to student.parentUids.take(10),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveYaumiyahChecklist(
        dateKey: String,
        student: Student,
        log: YaumiyahLog,
        isParentActor: Boolean,
        staffUids: List<String>
    ): Result<Unit> {
        val docId = "${dateKey}_${student.id}"
        val docRef = db.collection("yaumiyah_logs").document(docId)
        return try {
            val uid = requireUserId()
            require(!isParentActor) { "Ceklis Ibadah Yaumiyah hanya dapat diisi dan divalidasi oleh Guru." }
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "subuh" to log.subuh,
                        "dzuhur" to log.dzuhur,
                        "ashar" to log.ashar,
                        "maghrib" to log.maghrib,
                        "isya" to log.isya,
                        "shaumActive" to log.shaumActive,
                        "shaumDone" to log.shaumDone,
                        "tarawih" to log.tarawih,
                        "shaumSunnahSeninKamis" to log.shaumSunnahSeninKamis,
                        "sholatDuha" to log.sholatDuha,
                        "sholatTahajjud" to log.sholatTahajjud,
                        "validatedByTeacher" to log.validatedByTeacher,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val mergedStaff = (staffUids + uid).distinct().take(50)
                val mergedParents = student.parentUids.distinct().take(10)
                docRef.set(
                    mapOf(
                        "dateKey" to dateKey,
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(100),
                        "classId" to student.classId,
                        "subuh" to log.subuh,
                        "dzuhur" to log.dzuhur,
                        "ashar" to log.ashar,
                        "maghrib" to log.maghrib,
                        "isya" to log.isya,
                        "shaumActive" to log.shaumActive,
                        "shaumDone" to log.shaumDone,
                        "tarawih" to log.tarawih,
                        "shaumSunnahSeninKamis" to log.shaumSunnahSeninKamis,
                        "sholatDuha" to log.sholatDuha,
                        "sholatTahajjud" to log.sholatTahajjud,
                        "validatedByTeacher" to log.validatedByTeacher,
                        "updatedByUid" to uid,
                        "staffUids" to mergedStaff,
                        "parentUids" to mergedParents,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveRamadhanChecklist(
        hijriYear: Long,
        student: Student,
        completedDays: Set<Int>,
        validatedByTeacher: Boolean,
        isParentActor: Boolean,
        staffUids: List<String>
    ): Result<Unit> {
        val safeYear = hijriYear.coerceIn(1400L, 1600L)
        val docId = "${safeYear}_${student.id}"
        val docRef = db.collection("ramadhan_logs").document(docId)
        return try {
            val uid = requireUserId()
            val sortedDays = completedDays.filter { it in 1..30 }.sorted().map { it.toLong() }
            val exists = docRef.get().await().exists()
            if (exists) {
                val updateMap = mutableMapOf<String, Any>(
                    "completedDays" to sortedDays,
                    "updatedByUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!isParentActor) {
                    updateMap["validatedByTeacher"] = validatedByTeacher
                }
                docRef.update(updateMap).await()
            } else {
                val mergedStaff = (staffUids + if (!isParentActor) listOf(uid) else emptyList()).distinct().take(50)
                val mergedParents = (student.parentUids + if (isParentActor) listOf(uid) else emptyList()).distinct().take(10)
                docRef.set(
                    mapOf(
                        "hijriYear" to safeYear,
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(100),
                        "classId" to student.classId,
                        "completedDays" to sortedDays,
                        "validatedByTeacher" to if (isParentActor) false else validatedByTeacher,
                        "updatedByUid" to uid,
                        "staffUids" to mergedStaff,
                        "parentUids" to mergedParents,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveRaporRecord(
        rapor: RaporRecord,
        student: Student,
        staffUids: List<String>
    ): Result<Unit> {
        val docId = if (rapor.id.isNotBlank()) rapor.id else "2026_${student.id}"
        val docRef = db.collection("rapor_records").document(docId)
        return try {
            val uid = requireUserId()
            val mergedStaff = (staffUids + uid).distinct().take(50)
            val exists = docRef.get().await().exists()
            val safeStatus = if (rapor.status == RaporStatus.SUBMITTED.name) RaporStatus.SUBMITTED.name else RaporStatus.DRAFT.name
            if (exists) {
                docRef.update(
                    mapOf(
                        "quranScore" to rapor.quranScore.coerceIn(0L, 100L),
                        "memorizationScore" to rapor.memorizationScore.coerceIn(0L, 100L),
                        "fiqhScore" to rapor.fiqhScore.coerceIn(0L, 100L),
                        "historyScore" to rapor.historyScore.coerceIn(0L, 100L),
                        "characterScore" to rapor.characterScore.coerceIn(0L, 100L),
                        "teacherNote" to rapor.teacherNote.trim().take(600),
                        "teacherName" to rapor.teacherName.trim().take(100),
                        "status" to safeStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "academicYear" to rapor.academicYear.ifBlank { "2026/2027 M - 1448 H" }.take(40),
                        "studentId" to student.id,
                        "studentName" to student.fullName.take(100),
                        "studentCode" to student.studentCode.take(40),
                        "classId" to student.classId,
                        "className" to student.className.ifBlank { "Madrasah" }.take(80),
                        "quranScore" to rapor.quranScore.coerceIn(0L, 100L),
                        "memorizationScore" to rapor.memorizationScore.coerceIn(0L, 100L),
                        "fiqhScore" to rapor.fiqhScore.coerceIn(0L, 100L),
                        "historyScore" to rapor.historyScore.coerceIn(0L, 100L),
                        "characterScore" to rapor.characterScore.coerceIn(0L, 100L),
                        "teacherNote" to rapor.teacherNote.trim().take(600),
                        "teacherName" to rapor.teacherName.trim().take(100),
                        "status" to safeStatus,
                        "approvedByName" to "",
                        "approvedAtText" to "",
                        "staffUids" to mergedStaff,
                        "parentUids" to student.parentUids.take(10),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun approveRapor(raporId: String, approverName: String, approvedDateText: String): Result<Unit> {
        val docRef = db.collection("rapor_records").document(raporId)
        return try {
            requireUserId()
            require(raporId.isNotBlank())
            docRef.update(
                mapOf(
                    "status" to RaporStatus.APPROVED.name,
                    "approvedByName" to approverName.trim().ifBlank { "Kepala Madrasah" }.take(100),
                    "approvedAtText" to approvedDateText.take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }
}
