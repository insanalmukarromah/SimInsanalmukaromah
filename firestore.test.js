const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_1";
const ADMIN_EMAIL = "insan.almukarromah@gmail.com";
const KEPALA_UID = "kepala_uid_1";
const GURU_UID = "guru_uid_1";
const PARENT_A_UID = "parent_a_uid";
const PARENT_B_UID = "parent_b_uid";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

async function seedUsersAndStudent() {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const ts = pastDate(10000);
    await db.collection("users").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      email: ADMIN_EMAIL,
      displayName: "Admin Madrasah",
      role: "ADMIN",
      teacherId: "",
      assignedClassId: "",
      linkedStudentIds: [],
      adminUids: [ADMIN_UID],
      phone: "",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(KEPALA_UID).set({
      userId: KEPALA_UID,
      email: "kepala@madrasah.id",
      displayName: "Ustadz Kepala",
      role: "KEPALA_MADRASAH",
      teacherId: "",
      assignedClassId: "",
      linkedStudentIds: [],
      adminUids: [ADMIN_UID],
      phone: "",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(GURU_UID).set({
      userId: GURU_UID,
      email: "guru@madrasah.id",
      displayName: "Ustadzah Fatimah",
      role: "GURU",
      teacherId: "teacher_1",
      assignedClassId: "class_1",
      linkedStudentIds: [],
      adminUids: [ADMIN_UID],
      phone: "",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("teachers").doc("teacher_1").set({
      teacherCode: "GUR-001",
      fullName: "Ustadzah Fatimah",
      email: "guru@madrasah.id",
      phone: "08123456789",
      userUid: GURU_UID,
      assignedClassId: "class_1",
      assignedClassName: "Iqro 1",
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("students").doc("student_a").set({
      studentCode: "STR-001",
      fullName: "Raihan Ahmad",
      classId: "class_1",
      className: "Iqro 1",
      parentName: "Bapak Ahmad",
      parentEmail: "parenta@example.com",
      parentUids: [PARENT_A_UID],
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      gender: "L",
      birthInfo: "Bandung, 10 Mei 2018",
      address: "Jl. Cibiru Indah No. 12",
      entryYear: "2025",
      readingTarget: "Iqro Jilid 3",
      parentPhone: "08123456000",
      photoBase64: "",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("students").doc("student_b").set({
      studentCode: "STR-002",
      fullName: "Aisyah Putri",
      classId: "class_1",
      className: "Iqro 1",
      parentName: "Ibu Aisyah",
      parentEmail: "parentb@example.com",
      parentUids: [PARENT_B_UID],
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      gender: "P",
      birthInfo: "Bandung, 15 Juni 2018",
      address: "Jl. Cibiru Asri No. 4",
      entryYear: "2025",
      readingTarget: "Iqro Jilid 2",
      parentPhone: "08123456001",
      photoBase64: "",
      createdAt: ts,
      updatedAt: ts,
    });
  });
}

test("Unauthenticated users are denied across all collections", async () => {
  await seedUsersAndStudent();
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("students").doc("student_a").get());
  await assertFails(unauth.collection("students").get());
  await assertFails(unauth.collection("hanca_records").get());
  await assertFails(unauth.collection("school_profile").doc("main").get());
});

test("Email spoofing & privilege escalation on user registration are rejected", async () => {
  const ts = pastDate(2000);
  // Spoofed unverified admin email must fail
  const spoofedAdmin = testEnv
    .authenticatedContext("attacker_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  await assertFails(
    spoofedAdmin.collection("users").doc("attacker_uid").set({
      userId: "attacker_uid",
      email: ADMIN_EMAIL,
      displayName: "Attacker",
      role: "ADMIN",
      teacherId: "",
      assignedClassId: "",
      linkedStudentIds: [],
      adminUids: [],
      phone: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Normal user cannot self-assign GURU role or link students
  const normalUser = testEnv
    .authenticatedContext("normal_uid", {
      email: "normal@example.com",
      email_verified: true,
    })
    .firestore();
  await assertFails(
    normalUser.collection("users").doc("normal_uid").set({
      userId: "normal_uid",
      email: "normal@example.com",
      displayName: "Normal",
      role: "GURU",
      teacherId: "",
      assignedClassId: "",
      linkedStudentIds: [],
      adminUids: [],
      phone: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Default least-privilege ORANG_TUA self-registration succeeds
  await assertSucceeds(
    normalUser.collection("users").doc("normal_uid").set({
      userId: "normal_uid",
      email: "normal@example.com",
      displayName: "Bapak Normal",
      role: "ORANG_TUA",
      teacherId: "",
      assignedClassId: "",
      linkedStudentIds: [],
      adminUids: [],
      phone: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // User cannot escalate own role via update
  await assertFails(
    normalUser.collection("users").doc("normal_uid").update({
      role: "ADMIN",
      updatedAt: pastDate(500),
    })
  );
});

test("Verified bootstrap admin can create school profile, students, and assign roles", async () => {
  const ts = pastDate(2000);
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    adminDb.collection("school_profile").doc("main").set({
      schoolName: "Madrasah Insan Al Mukaromah",
      nslpq: "411232730001",
      address: "Cibiru, Bandung",
      headmasterName: "Ustadz Kepala",
      academicYear: "2026/2027 M - 1448 H",
      hijriOffsetDays: 0,
      updatedByUid: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Ghost field must be rejected
  await assertFails(
    adminDb.collection("classes").doc("class_1").set({
      name: "Iqro 1",
      level: "Jilid 1",
      homeroomTeacherId: "",
      homeroomTeacherName: "",
      homeroomTeacherUid: "",
      staffUids: [ADMIN_UID],
      parentUids: [],
      ghostField: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Future timestamp must be rejected
  await assertFails(
    adminDb.collection("classes").doc("class_1").set({
      name: "Iqro 1",
      level: "Jilid 1",
      homeroomTeacherId: "",
      homeroomTeacherName: "",
      homeroomTeacherUid: "",
      staffUids: [ADMIN_UID],
      parentUids: [],
      createdAt: new Date(Date.now() + 60000),
      updatedAt: ts,
    })
  );
});

test("Strict parent isolation: Parent A only lists/reads own child and cannot read Parent B's child", async () => {
  await seedUsersAndStudent();
  const parentADb = testEnv.authenticatedContext(PARENT_A_UID).firestore();

  // Filtered query matching parentUids succeeds
  await assertSucceeds(
    parentADb.collection("students").where("parentUids", "array-contains", PARENT_A_UID).get()
  );

  // Unfiltered list query fails
  await assertFails(parentADb.collection("students").get());

  // Reading another parent's child fails
  await assertFails(parentADb.collection("students").doc("student_b").get());
});

test("Guru can record Hanca and Rapor DRAFT, Kepala Madrasah approves Rapor (locks Guru edits)", async () => {
  await seedUsersAndStudent();
  const ts = pastDate(3000);
  const guruDb = testEnv.authenticatedContext(GURU_UID).firestore();
  const kepalaDb = testEnv.authenticatedContext(KEPALA_UID).firestore();
  const parentADb = testEnv.authenticatedContext(PARENT_A_UID).firestore();

  const parentBDb = testEnv.authenticatedContext(PARENT_B_UID).firestore();

  // Guru records Hanca with Iqro volume, page, and line markers
  await assertSucceeds(
    guruDb.collection("hanca_records").doc("2026-12-10_student_a").set({
      dateKey: "2026-12-10",
      studentId: "student_a",
      studentName: "Raihan Ahmad",
      classId: "class_1",
      bookType: "IQRO",
      iqroVolume: 3,
      iqroPage: 14,
      iqroLine: 5,
      quranSurah: "",
      quranAyah: "",
      materialDetail: "Iqro Jilid 3 Hal. 14 Baris 5",
      status: "LANCAR",
      notes: "Bacaan jelas",
      recordedByUid: GURU_UID,
      substituteTeacherFlag: false,
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      parentUids: [PARENT_A_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Parent cannot overwrite Hanca
  await assertFails(
    parentADb.collection("hanca_records").doc("2026-12-10_student_a").update({
      status: "LANCAR",
      updatedAt: pastDate(500),
    })
  );

  // Parent CANNOT create or update Yaumiyah checklist (Guru/Staff only)
  await assertFails(
    parentADb.collection("yaumiyah_logs").doc("2026-12-10_student_a").set({
      dateKey: "2026-12-10",
      studentId: "student_a",
      studentName: "Raihan Ahmad",
      classId: "class_1",
      subuh: true,
      dzuhur: true,
      ashar: true,
      maghrib: true,
      isya: true,
      shaumActive: false,
      shaumDone: false,
      tarawih: false,
      shaumSunnahSeninKamis: true,
      sholatDuha: true,
      sholatTahajjud: false,
      validatedByTeacher: false,
      updatedByUid: PARENT_A_UID,
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      parentUids: [PARENT_A_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Guru CAN create & update Yaumiyah checklist including Ibadah Sunnah & Tarawih
  await assertSucceeds(
    guruDb.collection("yaumiyah_logs").doc("2026-12-10_student_a").set({
      dateKey: "2026-12-10",
      studentId: "student_a",
      studentName: "Raihan Ahmad",
      classId: "class_1",
      subuh: true,
      dzuhur: true,
      ashar: true,
      maghrib: true,
      isya: true,
      shaumActive: true,
      shaumDone: true,
      tarawih: true,
      shaumSunnahSeninKamis: true,
      sholatDuha: true,
      sholatTahajjud: true,
      validatedByTeacher: true,
      updatedByUid: GURU_UID,
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      parentUids: [PARENT_A_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Parent A cannot update Guru's Yaumiyah record
  await assertFails(
    parentADb.collection("yaumiyah_logs").doc("2026-12-10_student_a").update({
      subuh: false,
      updatedByUid: PARENT_A_UID,
      updatedAt: pastDate(500),
    })
  );

  // Parent A CAN read own child's Yaumiyah, Parent B CANNOT
  await assertSucceeds(
    parentADb.collection("yaumiyah_logs").where("parentUids", "array-contains", PARENT_A_UID).get()
  );
  await assertFails(
    parentBDb.collection("yaumiyah_logs").doc("2026-12-10_student_a").get()
  );

  // Guru cannot create an already APPROVED Rapor
  await assertFails(
    guruDb.collection("rapor_records").doc("2026_student_a").set({
      academicYear: "2026/2027 M",
      studentId: "student_a",
      studentName: "Raihan Ahmad",
      studentCode: "STR-001",
      classId: "class_1",
      className: "Iqro 1",
      quranScore: 90,
      memorizationScore: 88,
      fiqhScore: 92,
      historyScore: 85,
      characterScore: 95,
      teacherNote: "Rajin mengaji",
      teacherName: "Ustadzah Fatimah",
      status: "APPROVED",
      approvedByName: "",
      approvedAtText: "",
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      parentUids: [PARENT_A_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Guru creates SUBMITTED Rapor
  await assertSucceeds(
    guruDb.collection("rapor_records").doc("2026_student_a").set({
      academicYear: "2026/2027 M",
      studentId: "student_a",
      studentName: "Raihan Ahmad",
      studentCode: "STR-001",
      classId: "class_1",
      className: "Iqro 1",
      quranScore: 90,
      memorizationScore: 88,
      fiqhScore: 92,
      historyScore: 85,
      characterScore: 95,
      teacherNote: "Rajin mengaji",
      teacherName: "Ustadzah Fatimah",
      status: "SUBMITTED",
      approvedByName: "",
      approvedAtText: "",
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      parentUids: [PARENT_A_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Kepala Madrasah approves Rapor
  await assertSucceeds(
    kepalaDb.collection("rapor_records").doc("2026_student_a").update({
      status: "APPROVED",
      approvedByName: "Ustadz Kepala",
      approvedAtText: "10 Desember 2026",
      updatedAt: pastDate(400),
    })
  );

  // Once APPROVED, Guru can no longer modify Rapor (Terminal State Locking)
  await assertFails(
    guruDb.collection("rapor_records").doc("2026_student_a").update({
      quranScore: 99,
      updatedAt: pastDate(200),
    })
  );

  // Kepala Madrasah can record teacher attendance
  await assertSucceeds(
    kepalaDb.collection("attendance_teachers").doc("2026-12-10_teacher_1").set({
      dateKey: "2026-12-10",
      teacherId: "teacher_1",
      teacherName: "Ustadzah Fatimah",
      teacherUid: GURU_UID,
      status: "HADIR",
      notes: "Tepat waktu",
      recordedByUid: KEPALA_UID,
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Role assignment self-sync allows verified email owner and rejects mismatch, plus 30-day Ramadhan checklist rules", async () => {
  await seedUsersAndStudent();
  const ts = pastDate(3000);
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Admin creates role assignment for a new teacher email
  await assertSucceeds(
    adminDb.collection("role_assignments").doc("ustadz.baru@madrasah.id").set({
      email: "ustadz.baru@madrasah.id",
      displayName: "Ustadz Baru",
      role: "GURU",
      teacherId: "teacher_2",
      assignedClassId: "class_1",
      linkedStudentIds: [],
      adminUids: [ADMIN_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // User with matching verified email can self-sync their user profile to GURU
  const newGuruDb = testEnv.authenticatedContext("new_guru_uid", {
    email: "ustadz.baru@madrasah.id",
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    newGuruDb.collection("users").doc("new_guru_uid").set({
      userId: "new_guru_uid",
      email: "ustadz.baru@madrasah.id",
      displayName: "Ustadz Baru",
      role: "GURU",
      teacherId: "teacher_2",
      assignedClassId: "class_1",
      linkedStudentIds: [],
      adminUids: [ADMIN_UID],
      phone: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Same user CANNOT escalate to KEPALA_MADRASAH or ADMIN
  await assertFails(
    newGuruDb.collection("users").doc("new_guru_uid").set({
      userId: "new_guru_uid",
      email: "ustadz.baru@madrasah.id",
      displayName: "Ustadz Baru",
      role: "KEPALA_MADRASAH",
      teacherId: "",
      assignedClassId: "",
      linkedStudentIds: [],
      adminUids: [ADMIN_UID],
      phone: "",
      createdAt: ts,
      updatedAt: pastDate(500),
    })
  );

  // Parent A CANNOT create or update 30-day Ramadhan log (Guru/Staff only; Parent read-only)
  const parentADb = testEnv.authenticatedContext(PARENT_A_UID).firestore();
  const guruDb = testEnv.authenticatedContext(GURU_UID).firestore();
  const parentBDb = testEnv.authenticatedContext(PARENT_B_UID).firestore();

  await assertFails(
    parentADb.collection("ramadhan_logs").doc("1448_student_a").set({
      hijriYear: 1448,
      studentId: "student_a",
      studentName: "Raihan Ahmad",
      classId: "class_1",
      completedDays: [1, 2, 3, 4, 5],
      validatedByTeacher: false,
      updatedByUid: PARENT_A_UID,
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      parentUids: [PARENT_A_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Guru CAN create and update Student A's 30-day Ramadhan log
  await assertSucceeds(
    guruDb.collection("ramadhan_logs").doc("1448_student_a").set({
      hijriYear: 1448,
      studentId: "student_a",
      studentName: "Raihan Ahmad",
      classId: "class_1",
      completedDays: [1, 2, 3, 4, 5],
      validatedByTeacher: true,
      updatedByUid: GURU_UID,
      staffUids: [ADMIN_UID, KEPALA_UID, GURU_UID],
      parentUids: [PARENT_A_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Parent A cannot modify Ramadhan log created by Guru
  await assertFails(
    parentADb.collection("ramadhan_logs").doc("1448_student_a").update({
      completedDays: [1, 2, 3],
      updatedByUid: PARENT_A_UID,
      updatedAt: pastDate(400),
    })
  );

  // Parent A CAN read own child's Ramadhan log, Parent B CANNOT
  await assertSucceeds(
    parentADb.collection("ramadhan_logs").doc("1448_student_a").get()
  );
  await assertFails(
    parentBDb.collection("ramadhan_logs").doc("1448_student_a").get()
  );

  // Guru CAN update Student A's 30-day Ramadhan log
  await assertSucceeds(
    guruDb.collection("ramadhan_logs").doc("1448_student_a").update({
      completedDays: [1, 2, 3, 4, 5, 6],
      validatedByTeacher: true,
      updatedByUid: GURU_UID,
      updatedAt: pastDate(200),
    })
  );
});
