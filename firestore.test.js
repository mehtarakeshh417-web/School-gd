const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_teacher_1";
const BOB_UID = "bob_employer_2";
const ADMIN_UID = "admin_rakesh";
const ADMIN_EMAIL = "mehta.rakesh417777@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

function makeSchoolPayload(ownerUid, overrides = {}) {
  const now = pastDate();
  return {
    ownerUid,
    name: "National Public School Indiranagar",
    city: "Bengaluru",
    district: "Bengaluru Urban",
    state: "Karnataka",
    pinCode: "560038",
    address: "12th A Main, HAL 2nd Stage, Indiranagar, Bengaluru",
    board: "CBSE",
    schoolType: "Private",
    classesOffered: "Nursery - Class XII",
    establishedYear: 1982,
    website: "https://npsinr.com",
    contactEmail: "info@npsinr.com",
    logoInitials: "NPS",
    verified: false,
    sponsored: false,
    active: true,
    avgOverall: 0,
    avgWorkLife: 0,
    avgSalary: 0,
    avgManagement: 0,
    avgCareerGrowth: 0,
    avgJobSecurity: 0,
    avgInfrastructure: 0,
    reviewCount: 0,
    parentRating: 0,
    parentReviewCount: 0,
    activeVacanciesCount: 0,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("schools").where("active", "==", true).get());
  await assertFails(unauthDb.collection("reviews").where("moderationStatus", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("User profile & saved_items enforce strict ownership and reject PII cross-read", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anita Sharma",
      accountMode: "TEACHER",
      designation: "PGT Physics",
      city: "Bengaluru",
      state: "Karnataka",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountMode: "JOB_SEEKER",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" }));

  // Saved items subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_items").doc("school_1").set({
      itemId: "school_1",
      itemType: "SCHOOL",
      title: "NPS Indiranagar",
      subtitle: "Bengaluru, Karnataka",
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saved_items").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saved_items").get());
});

test("Schools: create blocks self-verification, unfiltered list rejected, verified employer limited to info fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Reject shadow-verified school creation by normal user
  await assertFails(
    aliceDb.collection("schools").doc("sch_bad").set(
      makeSchoolPayload(ALICE_UID, { verified: true })
    )
  );

  // Reject @DocumentId 'id' inside document payload
  await assertFails(
    aliceDb.collection("schools").doc("sch_bad_id").set({
      id: "sch_bad_id",
      ...makeSchoolPayload(ALICE_UID),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("schools").doc("sch_future").set(
      makeSchoolPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Valid school creation succeeds
  await assertSucceeds(
    aliceDb.collection("schools").doc("sch_nps").set(makeSchoolPayload(ALICE_UID))
  );

  // Filtered list succeeds; unfiltered list fails
  await assertSucceeds(aliceDb.collection("schools").where("active", "==", true).get());
  await assertFails(aliceDb.collection("schools").get());

  // Claim school via admin approval
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("schools").doc("sch_nps").update({
      claimedByUid: BOB_UID,
      verified: true,
    });
  });

  // Claimed employer can update contact/address info
  await assertSucceeds(
    bobDb.collection("schools").doc("sch_nps").update({
      website: "https://nps-blr.edu.in",
      updatedAt: pastDate(500),
    })
  );

  // Claimed employer CANNOT manipulate ratings or sponsored flag
  await assertFails(
    bobDb.collection("schools").doc("sch_nps").update({
      avgOverall: 5.0,
      updatedAt: pastDate(500),
    })
  );
});

test("Reviews: anonymous create, helpfulness/report, employer reply-only, and moderation", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("schools").doc("sch_nps").set(
      makeSchoolPayload(BOB_UID, { claimedByUid: BOB_UID, verified: true })
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const now = pastDate();
  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_1").set({
      schoolId: "sch_nps",
      schoolName: "National Public School Indiranagar",
      authorUid: ALICE_UID,
      employeeReview: true,
      employeeStatus: "Current Employee",
      designation: "TGT Mathematics",
      employmentDuration: "3 years",
      employmentType: "Permanent",
      overallRating: 4,
      workLifeRating: 4,
      salaryRating: 4,
      managementRating: 3,
      careerGrowthRating: 4,
      workEnvironmentRating: 5,
      jobSecurityRating: 4,
      pros: "Strong academic standards and supportive peers.",
      cons: "Saturday parent meetings can stretch late.",
      adviceToManagement: "Reduce non-teaching administrative paperwork.",
      recommendsSchool: true,
      moderationStatus: "APPROVED",
      piiFlagged: false,
      helpfulCount: 0,
      reportCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Public filtered list query succeeds; unfiltered fails for regular user
  await assertSucceeds(aliceDb.collection("reviews").where("moderationStatus", "==", "APPROVED").get());
  await assertFails(aliceDb.collection("reviews").get());

  // Verified employer can add managementReply ONLY
  await assertSucceeds(
    bobDb.collection("reviews").doc("rev_1").update({
      managementReply: "Thank you for the feedback; we are streamlining admin duties.",
      updatedAt: pastDate(500),
    })
  );

  // Employer CANNOT edit pros, ratings, or delete negative reviews
  await assertFails(
    bobDb.collection("reviews").doc("rev_1").update({
      pros: "Edited by school",
      updatedAt: pastDate(400),
    })
  );
  await assertFails(bobDb.collection("reviews").doc("rev_1").delete());

  // Spoofed unverified admin email CANNOT moderate
  await assertFails(
    spoofAdminDb.collection("reviews").doc("rev_1").update({
      moderationStatus: "REMOVED",
      updatedAt: pastDate(300),
    })
  );

  // Verified Super Admin CAN moderate
  await assertSucceeds(
    adminDb.collection("reviews").doc("rev_1").update({
      moderationStatus: "REMOVED",
      updatedAt: pastDate(200),
    })
  );
});

test("Salaries, Jobs, Job Applications PII isolation, Interviews & Verifications", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("schools").doc("sch_kv").set(
      makeSchoolPayload(BOB_UID, { name: "KV Hebbal", schoolType: "Kendriya Vidyalaya" })
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  // Salary report
  await assertSucceeds(
    aliceDb.collection("salaries").doc("sal_1").set({
      schoolId: "sch_kv",
      schoolName: "KV Hebbal",
      authorUid: ALICE_UID,
      city: "Bengaluru",
      state: "Karnataka",
      designation: "TGT Science",
      experienceYears: 5,
      monthlySalaryInr: 68000,
      annualCtcInr: 816000,
      employmentType: "Permanent",
      benefits: "7th CPC Pay Matrix, Medical, NPS",
      verified: false,
      published: true,
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("salaries").where("published", "==", true).get());

  // Job listing
  await assertSucceeds(
    bobDb.collection("jobs").doc("job_1").set({
      schoolId: "sch_kv",
      schoolName: "KV Hebbal",
      employerUid: BOB_UID,
      city: "Bengaluru",
      state: "Karnataka",
      board: "CBSE",
      title: "PGT Computer Science Teacher",
      designation: "PGT Teacher",
      employmentType: "Full-time",
      minSalaryInr: 55000,
      maxSalaryInr: 75000,
      minExperienceYears: 2,
      description: "Teach Class XI & XII Python and SQL under CBSE curriculum.",
      requirements: "MCA / M.Sc CS with B.Ed",
      featured: false,
      open: true,
      applicantsCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("jobs").where("open", "==", true).get());

  // Job Application isolated between applicant & employer
  await assertSucceeds(
    aliceDb.collection("job_applications").doc("app_1").set({
      jobId: "job_1",
      schoolId: "sch_kv",
      schoolName: "KV Hebbal",
      jobTitle: "PGT Computer Science Teacher",
      applicantId: ALICE_UID,
      employerUid: BOB_UID,
      applicantName: "Anita Sharma",
      applicantEmail: "anita@example.com",
      designation: "PGT Teacher",
      experienceYears: 4,
      resumeSummary: "4 years CBSE PGT Computer Science with 100% board pass rate.",
      status: "APPLIED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Applicant and employer queries succeed; third-party fails
  const charlieDb = testEnv.authenticatedContext("charlie_3").firestore();
  await assertSucceeds(
    aliceDb.collection("job_applications").where("applicantId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("job_applications").where("employerUid", "==", BOB_UID).get()
  );
  await assertFails(charlieDb.collection("job_applications").doc("app_1").get());

  // Employer can shortlist applicant
  await assertSucceeds(
    bobDb.collection("job_applications").doc("app_1").update({
      status: "SHORTLISTED",
      updatedAt: pastDate(200),
    })
  );

  // Interview experience
  await assertSucceeds(
    aliceDb.collection("interviews").doc("int_1").set({
      schoolId: "sch_kv",
      schoolName: "KV Hebbal",
      authorUid: ALICE_UID,
      designation: "PGT Teacher",
      difficulty: "Moderate",
      roundsCount: 3,
      processSummary: "Written subject test, 20-minute demo class, and Principal panel.",
      questionsAsked: "Classroom management scenarios and NEP 2020 pedagogy.",
      salaryDiscussedInr: 65000,
      outcome: "Selected",
      overallExperience: "Positive",
      published: true,
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("interviews").where("published", "==", true).get());
});

test("Duplicate vote prevention, review edit history, benefits, community, follows & audit logs", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("schools").doc("sch_1").set(
      makeSchoolPayload(BOB_UID, { claimedByUid: BOB_UID, verified: true })
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_edit").set({
      schoolId: "sch_1",
      schoolName: "NPS Indiranagar",
      authorUid: ALICE_UID,
      employeeReview: true,
      employeeStatus: "Current Employee",
      designation: "PGT Physics",
      employmentDuration: "3–5 years",
      employmentType: "Permanent",
      title: "Supportive science department",
      overallRating: 4,
      workLifeRating: 4,
      salaryRating: 4,
      managementRating: 4,
      careerGrowthRating: 4,
      workEnvironmentRating: 5,
      jobSecurityRating: 4,
      workloadRating: 4,
      autonomyRating: 5,
      pros: "Great labs and supportive HOD.",
      cons: "Exam season is quite busy.",
      adviceToManagement: "Keep lab budgets healthy.",
      recommendsSchool: true,
      moderationStatus: "APPROVED",
      piiFlagged: false,
      helpfulCount: 0,
      reportCount: 0,
      edited: false,
      editCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Author can update own review and record edit history
  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_edit").update({
      title: "Updated: Great labs",
      pros: "Great labs, supportive HOD, and timely pay.",
      edited: true,
      editCount: 1,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_edit").collection("edit_history").doc("h_1").set({
      previousTitle: "Supportive science department",
      previousPros: "Great labs and supportive HOD.",
      previousCons: "Exam season is quite busy.",
      previousOverallRating: 4,
      editNote: "Added pay regularity context",
      editedAt: pastDate(400),
    })
  );

  // Bob can vote helpful ONCE via batch (vote doc + helpfulCount increment)
  const bobBatch = bobDb.batch();
  bobBatch.set(bobDb.collection("reviews").doc("rev_edit").collection("helpful_votes").doc(BOB_UID), {
    voterUid: BOB_UID,
    createdAt: pastDate(300),
  });
  bobBatch.update(bobDb.collection("reviews").doc("rev_edit"), {
    helpfulCount: 1,
    updatedAt: pastDate(300),
  });
  await assertSucceeds(bobBatch.commit());

  // Duplicate vote by Bob MUST fail
  await assertFails(
    bobDb.collection("reviews").doc("rev_edit").update({
      helpfulCount: 2,
      updatedAt: pastDate(200),
    })
  );

  // Benefits: teacher can only report unconfirmed; verified employer can confirm
  await assertFails(
    aliceDb.collection("benefits").doc("ben_bad").set({
      schoolId: "sch_1",
      schoolName: "NPS Indiranagar",
      authorUid: ALICE_UID,
      category: "Medical Insurance",
      details: "Family floater cover",
      employerConfirmed: true,
      published: true,
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("benefits").doc("ben_1").set({
      schoolId: "sch_1",
      schoolName: "NPS Indiranagar",
      authorUid: ALICE_UID,
      category: "Provident Fund",
      details: "EPF 12% employer contribution",
      employerConfirmed: false,
      published: true,
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("benefits").doc("ben_2").set({
      schoolId: "sch_1",
      schoolName: "NPS Indiranagar",
      authorUid: BOB_UID,
      category: "Training Allowances",
      details: "Annual CBSE NEP workshop sponsorship",
      employerConfirmed: true,
      published: true,
      createdAt: now,
    })
  );

  // Community Hub post + reply
  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_1").set({
      authorUid: ALICE_UID,
      authorDisplayLabel: "Anonymous Educator",
      anonymous: true,
      topic: "Salary Discussions",
      title: "Standard PGT pay scales in Bengaluru?",
      body: "Curious how CBSE schools compare for 5 years PGT experience.",
      upvotesCount: 0,
      repliesCount: 0,
      reportCount: 0,
      moderationStatus: "APPROVED",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").collection("replies").doc("rep_1").set({
      authorUid: BOB_UID,
      authorDisplayLabel: "School HR",
      anonymous: false,
      body: "Most CBSE schools in Bengaluru pay 50k-75k depending on subject.",
      createdAt: pastDate(200),
    })
  );

  // Follows subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("follows").doc("school_sch_1").set({
      targetId: "sch_1",
      followType: "SCHOOL",
      label: "NPS Indiranagar",
      createdAt: now,
    })
  );

  // Audit logs restricted to admin
  await assertFails(
    aliceDb.collection("audit_logs").doc("log_bad").set({
      actorUid: ALICE_UID,
      actorEmail: "alice@example.com",
      action: "TEST",
      targetType: "SCHOOL",
      targetId: "sch_1",
      summary: "Unauthorized log",
      createdAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: ADMIN_EMAIL,
      action: "VERIFY_SCHOOL",
      targetType: "SCHOOL",
      targetId: "sch_1",
      summary: "Approved school verification claim",
      createdAt: now,
    })
  );
});
