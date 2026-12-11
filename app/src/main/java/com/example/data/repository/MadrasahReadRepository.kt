package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.CalendarEvent
import com.example.data.model.HancaRecord
import com.example.data.model.LearningProgress
import com.example.data.model.MadrasahClass
import com.example.data.model.RamadhanLog
import com.example.data.model.RaporRecord
import com.example.data.model.RoleAssignment
import com.example.data.model.SarprasItem
import com.example.data.model.SchoolProfile
import com.example.data.model.Student
import com.example.data.model.StudentAttendance
import com.example.data.model.SyllabusItem
import com.example.data.model.Teacher
import com.example.data.model.TeacherAttendance
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.YaumiyahLog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MadrasahReadRepository(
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

    private fun isBootstrapAdminSession(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun ensureCurrentUserProfile(): Result<UserProfile> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum masuk"))
        val docPath = "users/$uid"
        return try {
            val user = auth.currentUser!!
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val email = user.email?.lowercase() ?: ""
            val displayName = user.displayName?.takeIf { it.isNotBlank() }
                ?: email.substringBefore("@").ifBlank { "Pengguna Madrasah" }
            val isBootstrap = user.isEmailVerified && email == BOOTSTRAP_ADMIN_EMAIL

            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(userId = uid)

                if (isBootstrap && existing.role != UserRole.ADMIN.name) {
                    val mergedAdmins = (existing.adminUids + uid).filter { it.isNotBlank() }.distinct().take(20)
                    userRef.update(
                        mapOf(
                            "role" to UserRole.ADMIN.name,
                            "adminUids" to mergedAdmins,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    val refreshed = userRef.get().await()
                        .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: existing.copy(role = UserRole.ADMIN.name, adminUids = mergedAdmins)
                    return Result.success(refreshed)
                }

                if (!isBootstrap && user.isEmailVerified && email.isNotBlank()) {
                    try {
                        val assignSnap = db.collection("role_assignments").document(email).get().await()
                        if (assignSnap.exists()) {
                            val assignment = assignSnap.toObject(
                                RoleAssignment::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                            if (assignment != null && (
                                    existing.role != assignment.role ||
                                        existing.teacherId != assignment.teacherId ||
                                        existing.assignedClassId != assignment.assignedClassId ||
                                        existing.linkedStudentIds != assignment.linkedStudentIds
                                    )
                            ) {
                                userRef.update(
                                    mapOf(
                                        "role" to assignment.role,
                                        "teacherId" to assignment.teacherId,
                                        "assignedClassId" to assignment.assignedClassId,
                                        "linkedStudentIds" to assignment.linkedStudentIds,
                                        "adminUids" to (existing.adminUids + assignment.adminUids).distinct().take(20),
                                        "displayName" to assignment.displayName.ifBlank { existing.displayName }.take(100),
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    )
                                ).await()
                                val refreshed = userRef.get().await()
                                    .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                    ?: existing.copy(
                                        role = assignment.role,
                                        teacherId = assignment.teacherId,
                                        assignedClassId = assignment.assignedClassId,
                                        linkedStudentIds = assignment.linkedStudentIds
                                    )
                                return Result.success(refreshed)
                            }
                        }
                    } catch (_: Exception) {
                        // Ignore assignment sync lookup errors; retain existing profile
                    }
                }
                return Result.success(existing)
            }
            var role = if (isBootstrap) UserRole.ADMIN.name else UserRole.ORANG_TUA.name
            var teacherId = ""
            var assignedClassId = ""
            var linkedStudentIds = emptyList<String>()
            var adminUids = if (isBootstrap) listOf(uid) else emptyList()

            if (!isBootstrap && email.isNotBlank()) {
                try {
                    val assignSnap = db.collection("role_assignments").document(email).get().await()
                    if (assignSnap.exists()) {
                        val assignment = assignSnap.toObject(
                            RoleAssignment::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                        if (assignment != null) {
                            role = assignment.role
                            teacherId = assignment.teacherId
                            assignedClassId = assignment.assignedClassId
                            linkedStudentIds = assignment.linkedStudentIds
                            adminUids = assignment.adminUids
                        }
                    }
                } catch (_: Exception) {
                    // No pre-assigned role found; fall back to least-privilege ORANG_TUA
                }
            }

            val payload = mapOf(
                "userId" to uid,
                "email" to email,
                "displayName" to displayName.take(100),
                "role" to role,
                "teacherId" to teacherId,
                "assignedClassId" to assignedClassId,
                "linkedStudentIds" to linkedStudentIds,
                "adminUids" to adminUids,
                "phone" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(payload).await()

            if (isBootstrap) {
                val profileRef = db.collection("school_profile").document("main")
                val schoolSnap = profileRef.get().await()
                if (!schoolSnap.exists()) {
                    profileRef.set(
                        mapOf(
                            "schoolName" to "Madrasah Insan Al Mukaromah",
                            "nslpq" to "LPQ-IAM-CIBIRU",
                            "address" to "Cibiru, Kota Bandung, Jawa Barat",
                            "headmasterName" to "Kepala Madrasah",
                            "academicYear" to "2026/2027 M - 1448 H",
                            "hijriOffsetDays" to 0L,
                            "updatedByUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val created = userRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(id = uid, userId = uid, email = email, displayName = displayName, role = role)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeMyProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logAndRethrow(error, OperationType.GET, path, uid) }
        )
    }

    fun observeSchoolProfile(): Flow<SchoolProfile> = flow {
        val uid = requireUserId()
        val path = "school_profile/main"
        emitAll(
            db.collection("school_profile").document("main")
                .snapshots()
                .map {
                    it.toObject(SchoolProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: SchoolProfile()
                }
                .catch { error -> logAndRethrow(error, OperationType.GET, path, uid) }
        )
    }

    fun observeUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val query: Query = if (isBootstrapAdminSession()) {
            db.collection("users")
        } else {
            db.collection("users").whereArrayContains("adminUids", uid)
        }
        emitAll(observeList(query, "users", uid, UserProfile::class.java))
    }

    fun observeRoleAssignmentsForAdmin(): Flow<List<RoleAssignment>> = flow {
        val uid = requireUserId()
        val query: Query = if (isBootstrapAdminSession()) {
            db.collection("role_assignments")
        } else {
            db.collection("role_assignments").whereArrayContains("adminUids", uid)
        }
        emitAll(observeList(query, "role_assignments", uid, RoleAssignment::class.java))
    }

    fun observeClasses(isParentScope: Boolean): Flow<List<MadrasahClass>> =
        observeScopedCollection("classes", isParentScope, MadrasahClass::class.java)

    fun observeTeachers(): Flow<List<Teacher>> =
        observeScopedCollection("teachers", isParentScope = false, Teacher::class.java)

    fun observeStudents(isParentScope: Boolean): Flow<List<Student>> =
        observeScopedCollection("students", isParentScope, Student::class.java)

    fun observeSarpras(): Flow<List<SarprasItem>> =
        observeScopedCollection("sarpras", isParentScope = false, SarprasItem::class.java)

    fun observeSyllabus(isParentScope: Boolean): Flow<List<SyllabusItem>> =
        observeScopedCollection("syllabus", isParentScope, SyllabusItem::class.java)

    fun observeCalendarEvents(isParentScope: Boolean): Flow<List<CalendarEvent>> =
        observeScopedCollection("calendar_events", isParentScope, CalendarEvent::class.java)

    fun observeTeacherAttendance(): Flow<List<TeacherAttendance>> =
        observeScopedCollection("attendance_teachers", isParentScope = false, TeacherAttendance::class.java)

    fun observeStudentAttendance(isParentScope: Boolean): Flow<List<StudentAttendance>> =
        observeScopedCollection("attendance_students", isParentScope, StudentAttendance::class.java)

    fun observeHancaRecords(isParentScope: Boolean): Flow<List<HancaRecord>> =
        observeScopedCollection("hanca_records", isParentScope, HancaRecord::class.java)

    fun observeLearningProgress(isParentScope: Boolean): Flow<List<LearningProgress>> =
        observeScopedCollection("learning_progress", isParentScope, LearningProgress::class.java)

    fun observeYaumiyahLogs(isParentScope: Boolean): Flow<List<YaumiyahLog>> =
        observeScopedCollection("yaumiyah_logs", isParentScope, YaumiyahLog::class.java)

    fun observeRamadhanLogs(isParentScope: Boolean): Flow<List<RamadhanLog>> =
        observeScopedCollection("ramadhan_logs", isParentScope, RamadhanLog::class.java)

    fun observeRaporRecords(isParentScope: Boolean): Flow<List<RaporRecord>> =
        observeScopedCollection("rapor_records", isParentScope, RaporRecord::class.java)

    private fun <T : Any> observeScopedCollection(
        collectionName: String,
        isParentScope: Boolean,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val query: Query = when {
            isParentScope -> db.collection(collectionName).whereArrayContains("parentUids", uid)
            isBootstrapAdminSession() -> db.collection(collectionName)
            else -> db.collection(collectionName).whereArrayContains("staffUids", uid)
        }
        emitAll(observeList(query, collectionName, uid, clazz))
    }

    private fun <T : Any> observeList(
        query: Query,
        path: String,
        uid: String,
        clazz: Class<T>
    ): Flow<List<T>> =
        query.snapshots()
            .map { snapshot ->
                snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error -> logAndRethrow(error, OperationType.LIST, path, uid) }

    private fun logAndRethrow(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }
}
