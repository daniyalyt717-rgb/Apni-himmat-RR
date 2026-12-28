const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_UID = "student_1";
const TEACHER_UID = "teacher_1";
const OTHER_UID = "other_user";
const INST_UID = "inst_owner_1";
const ADMIN_EMAIL = "daniyalyt717@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast() {
  return new Date(Date.now() - 2000);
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function adminCtx() {
  return testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

test("Unauthenticated users are denied everywhere", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("courses").where("status", "==", "PUBLISHED").get());
  await assertFails(db.collection("categories").get());
  await assertFails(db.collection("users").doc(STUDENT_UID).get());
  await assertFails(db.collection("teacher_applications").doc("app1").get());
});

test("User profile prevents self-assigned ADMIN role and cross-user reads", async () => {
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const ts = nowPast();

  // Self-assigned ADMIN must fail
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Sneaky Admin",
      role: "ADMIN",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid STUDENT profile creation succeeds
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Amina Tariq",
      email: "amina@example.com",
      role: "STUDENT",
      preferredLanguage: "ur",
      darkMode: true,
      onboardingCompleted: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Updating own preferences succeeds, escalating role fails
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).update({
      preferredLanguage: "ar",
      updatedAt: nowPast(),
    })
  );
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "ADMIN",
      updatedAt: nowPast(),
    })
  );

  // Cross-user read denied
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).get());
});

test("Admin email spoofing with unverified email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const ts = nowPast();
  await assertFails(
    spoofDb.collection("categories").doc("hindi").set({
      name: "Hindi",
      slug: "hindi",
      enabled: true,
      comingSoon: false,
      sortOrder: 9,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Teacher cannot self-publish courses; Admin approves after all halal checks pass", async () => {
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const admDb = adminCtx().firestore();
  const ts = nowPast();

  // Direct publish by teacher fails
  await assertFails(
    teacherDb.collection("courses").doc("c1").set({
      title: "Prompt Engineering Mastery",
      categoryId: "ai_masterclass",
      teacherId: TEACHER_UID,
      teacherName: "Ustad Bilal",
      status: "PUBLISHED",
      halalApproved: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Pending halal review creation succeeds
  await assertSucceeds(
    teacherDb.collection("courses").doc("c1").set({
      title: "Prompt Engineering Mastery",
      categoryId: "ai_masterclass",
      teacherId: TEACHER_UID,
      teacherName: "Ustad Bilal",
      status: "PENDING_HALAL_REVIEW",
      halalApproved: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student filtered published query succeeds, but pending doc get fails
  await assertSucceeds(studentDb.collection("courses").where("status", "==", "PUBLISHED").get());
  await assertFails(studentDb.collection("courses").doc("c1").get());
  // Unfiltered query by student fails
  await assertFails(studentDb.collection("courses").get());

  // Teacher cannot approve own course
  await assertFails(
    teacherDb.collection("courses").doc("c1").update({
      status: "PUBLISHED",
      halalApproved: true,
      updatedAt: nowPast(),
    })
  );

  // Admin cannot approve halal log if any check failed
  await assertFails(
    admDb.collection("halal_review_logs").doc("log_bad").set({
      courseId: "c1",
      courseTitle: "Prompt Engineering Mastery",
      reviewerId: "admin_1",
      checkRespectfulLanguage: true,
      checkAppropriateVisuals: false,
      checkAppropriateAudio: true,
      checkEducationalAccuracy: true,
      checkNoVulgarMaterial: true,
      checkNoMisleadingClaims: true,
      checkNoSpam: true,
      checkNoHarmfulContent: true,
      allChecksPassed: false,
      decision: "APPROVED",
      createdAt: nowPast(),
    })
  );

  // Admin creates valid halal log and publishes
  await assertSucceeds(
    admDb.collection("halal_review_logs").doc("log_ok").set({
      courseId: "c1",
      courseTitle: "Prompt Engineering Mastery",
      reviewerId: "admin_1",
      checkRespectfulLanguage: true,
      checkAppropriateVisuals: true,
      checkAppropriateAudio: true,
      checkEducationalAccuracy: true,
      checkNoVulgarMaterial: true,
      checkNoMisleadingClaims: true,
      checkNoSpam: true,
      checkNoHarmfulContent: true,
      allChecksPassed: true,
      decision: "APPROVED",
      createdAt: nowPast(),
    })
  );
  await assertSucceeds(
    admDb.collection("courses").doc("c1").update({
      status: "PUBLISHED",
      halalApproved: true,
      updatedAt: nowPast(),
    })
  );
  await assertSucceeds(studentDb.collection("courses").doc("c1").get());
});

test("Teacher applications protect private resumes from other users", async () => {
  const teacherDb = testEnv.authenticatedContext(TEACHER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const admDb = adminCtx().firestore();
  const ts = nowPast();

  await assertSucceeds(
    teacherDb.collection("teacher_applications").doc("ta1").set({
      applicantId: TEACHER_UID,
      fullName: "Zainab Malik",
      email: "zainab@example.com",
      subject: "Urdu",
      qualification: "MA Urdu",
      experienceYears: 5,
      resumeFileName: "zainab_cv.pdf",
      status: "SUBMITTED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Other user cannot read or list
  await assertFails(otherDb.collection("teacher_applications").doc("ta1").get());
  await assertFails(otherDb.collection("teacher_applications").get());

  // Applicant can query own applications
  await assertSucceeds(
    teacherDb.collection("teacher_applications").where("applicantId", "==", TEACHER_UID).get()
  );

  // Applicant cannot self-approve
  await assertFails(
    teacherDb.collection("teacher_applications").doc("ta1").update({
      status: "APPROVED",
      updatedAt: nowPast(),
    })
  );

  // Admin can shortlist & schedule interview
  await assertSucceeds(
    admDb.collection("teacher_applications").doc("ta1").update({
      status: "SHORTLISTED",
      adminNotes: "Strong teaching portfolio",
      interviewDate: "2027-01-10 11:00 AM",
      updatedAt: nowPast(),
    })
  );
});

test("Only verified institutions can publish job vacancies", async () => {
  const instDb = testEnv.authenticatedContext(INST_UID).firestore();
  const admDb = adminCtx().firestore();
  const ts = nowPast();

  await assertSucceeds(
    instDb.collection("institutions").doc("inst1").set({
      ownerId: INST_UID,
      name: "Al-Noor College",
      institutionType: "College",
      email: "hr@alnoor.edu",
      representativeName: "Dr. Farooq",
      status: "PENDING_VERIFICATION",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Unverified institution CANNOT publish job post directly
  await assertFails(
    instDb.collection("job_posts").doc("j1").set({
      institutionId: "inst1",
      institutionOwnerId: INST_UID,
      institutionName: "Al-Noor College",
      title: "Senior AI Lecturer",
      subject: "AI",
      workMode: "HYBRID",
      employmentType: "FULL_TIME",
      status: "PUBLISHED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin verifies institution
  await assertSucceeds(
    admDb.collection("institutions").doc("inst1").update({
      status: "VERIFIED",
      updatedAt: nowPast(),
    })
  );

  // Verified institution CAN publish job post
  await assertSucceeds(
    instDb.collection("job_posts").doc("j1").set({
      institutionId: "inst1",
      institutionOwnerId: INST_UID,
      institutionName: "Al-Noor College",
      title: "Senior AI Lecturer",
      subject: "AI",
      workMode: "HYBRID",
      employmentType: "FULL_TIME",
      status: "PUBLISHED",
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("First verified user can claim Founder/Admin bootstrap once; second user denied", async () => {
  const firstDb = testEnv.authenticatedContext("founder_first", {
    email: "first.founder@example.com",
    email_verified: true,
  }).firestore();
  const secondDb = testEnv.authenticatedContext("late_user", {
    email: "second@example.com",
    email_verified: true,
  }).firestore();
  const unverifiedDb = testEnv.authenticatedContext("unverified_user", {
    email: "unverified@example.com",
    email_verified: false,
  }).firestore();
  const ts = nowPast();

  // Unverified user cannot claim bootstrap
  await assertFails(
    unverifiedDb.collection("config").doc("bootstrap").set({
      founderUid: "unverified_user",
      founderEmail: "unverified@example.com",
      createdAt: ts,
    })
  );

  // First verified user succeeds
  await assertSucceeds(
    firstDb.collection("config").doc("bootstrap").set({
      founderUid: "founder_first",
      founderEmail: "first.founder@example.com",
      createdAt: ts,
    })
  );

  // First verified user now holds ADMIN role
  await assertSucceeds(
    firstDb.collection("users").doc("founder_first").set({
      userId: "founder_first",
      displayName: "First Founder",
      email: "first.founder@example.com",
      role: "ADMIN",
      preferredLanguage: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Second user CANNOT overwrite bootstrap or self-assign ADMIN
  await assertFails(
    secondDb.collection("config").doc("bootstrap").set({
      founderUid: "late_user",
      founderEmail: "second@example.com",
      createdAt: nowPast(),
    })
  );
  await assertFails(
    secondDb.collection("users").doc("late_user").set({
      userId: "late_user",
      displayName: "Second User",
      email: "second@example.com",
      role: "ADMIN",
      preferredLanguage: "en",
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});
