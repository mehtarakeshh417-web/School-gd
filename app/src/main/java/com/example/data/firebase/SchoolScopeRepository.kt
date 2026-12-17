package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.AccountMode
import com.example.data.model.AuditLog
import com.example.data.model.CommunityPost
import com.example.data.model.CommunityReply
import com.example.data.model.FollowItem
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.InterviewExperience
import com.example.data.model.JobApplication
import com.example.data.model.JobListing
import com.example.data.model.ReviewEditHistory
import com.example.data.model.ReviewReport
import com.example.data.model.SalaryReport
import com.example.data.model.SavedItem
import com.example.data.model.School
import com.example.data.model.SchoolBenefit
import com.example.data.model.SchoolReview
import com.example.data.model.SchoolVerification
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SchoolScopeRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id),
    ),
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
  }

  private fun <T> Flow<T>.logAndRethrow(op: OperationType, path: String, uid: String): Flow<T> =
    catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val exceptionToLog = firestoreError ?: (error as? Exception)
      if (exceptionToLog != null && auth.currentUser?.uid == uid) {
        handleFirestoreError(exceptionToLog, op, path)
      }
      throw error
    }

  // --- User Profile, Saved Items & Follows ---
  fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
    require(uid.isNotBlank())
    val path = "users/$uid"
    emitAll(
      db.collection("users").document(uid)
        .snapshots()
        .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.GET, path, uid),
    )
  }

  suspend fun ensureUserProfile(uid: String, displayName: String): Result<Unit> =
    runCatchingFirestore(OperationType.WRITE, "users/$uid") {
      val activeUid = requireUserId()
      check(activeUid == uid)
      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val cleanName = displayName.ifBlank { "SchoolScope Member" }.take(80)
        val profile = UserProfile(
          userId = uid,
          displayName = cleanName,
          accountMode = AccountMode.TEACHER.name,
        )
        docRef.set(profile.toCreateMap()).await()
      }
    }

  suspend fun updateUserProfile(
    uid: String,
    accountMode: AccountMode,
    designation: String,
    city: String,
    state: String,
  ): Result<Unit> = runCatchingFirestore(OperationType.UPDATE, "users/$uid") {
    val activeUid = requireUserId()
    check(activeUid == uid)
    val updates = mapOf(
      "accountMode" to accountMode.name,
      "designation" to designation.trim().take(80),
      "city" to city.trim().take(80),
      "state" to state.trim().take(80),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    db.collection("users").document(uid).update(updates).await()
  }

  suspend fun updateCareerAndPrivacySettings(
    uid: String,
    designation: String,
    city: String,
    state: String,
    qualifications: String,
    skillsSummary: String,
    experienceYears: Long,
    preferredLocations: String,
    preferredMinSalaryInr: Long,
    resumeFileName: String,
    resumeSummary: String,
    emailNotificationsEnabled: Boolean,
  ): Result<Unit> = runCatchingFirestore(OperationType.UPDATE, "users/$uid") {
    val activeUid = requireUserId()
    check(activeUid == uid)
    val updates = mapOf(
      "designation" to designation.trim().take(80),
      "city" to city.trim().take(80),
      "state" to state.trim().take(80),
      "qualifications" to qualifications.trim().take(300),
      "skillsSummary" to skillsSummary.trim().take(400),
      "experienceYears" to experienceYears.coerceIn(0L, 60L),
      "preferredLocations" to preferredLocations.trim().take(200),
      "preferredMinSalaryInr" to preferredMinSalaryInr.coerceIn(0L, 2_000_000L),
      "resumeFileName" to resumeFileName.trim().take(160),
      "resumeSummary" to resumeSummary.trim().take(2500),
      "emailNotificationsEnabled" to emailNotificationsEnabled,
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    db.collection("users").document(uid).update(updates).await()
  }

  fun observeSavedItems(uid: String): Flow<List<SavedItem>> = flow {
    require(uid.isNotBlank())
    val path = "users/$uid/saved_items"
    emitAll(
      db.collection("users").document(uid).collection("saved_items")
        .snapshots()
        .map { snap -> snap.toObjects(SavedItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, path, uid),
    )
  }

  suspend fun toggleSavedItem(
    uid: String,
    itemId: String,
    itemType: String,
    title: String,
    subtitle: String,
    currentlySaved: Boolean,
  ): Result<Boolean> {
    val safeItemKey = itemId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(90)
    val docId = "${itemType.lowercase()}_$safeItemKey"
    val path = "users/$uid/saved_items/$docId"
    return runCatchingFirestore(OperationType.WRITE, path) {
      val activeUid = requireUserId()
      check(activeUid == uid)
      val ref = db.collection("users").document(uid).collection("saved_items").document(docId)
      if (currentlySaved) {
        ref.delete().await()
        false
      } else {
        val item = SavedItem(
          itemId = itemId.take(160),
          itemType = itemType,
          title = title.take(160),
          subtitle = subtitle.take(300),
        )
        ref.set(item.toCreateMap()).await()
        true
      }
    }
  }

  fun observeFollows(uid: String): Flow<List<FollowItem>> = flow {
    require(uid.isNotBlank())
    val path = "users/$uid/follows"
    emitAll(
      db.collection("users").document(uid).collection("follows")
        .snapshots()
        .map { snap -> snap.toObjects(FollowItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, path, uid),
    )
  }

  suspend fun toggleFollowItem(
    uid: String,
    targetId: String,
    followType: String,
    label: String,
    currentlyFollowed: Boolean,
  ): Result<Boolean> {
    val safeTarget = targetId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(90)
    val docId = "${followType.lowercase()}_$safeTarget"
    val path = "users/$uid/follows/$docId"
    return runCatchingFirestore(OperationType.WRITE, path) {
      val activeUid = requireUserId()
      check(activeUid == uid)
      val ref = db.collection("users").document(uid).collection("follows").document(docId)
      if (currentlyFollowed) {
        ref.delete().await()
        false
      } else {
        val follow = FollowItem(
          targetId = targetId.take(160),
          followType = followType,
          label = label.take(160),
        )
        ref.set(follow.toCreateMap()).await()
        true
      }
    }
  }

  // --- Schools ---
  fun observeActiveSchools(uid: String): Flow<List<School>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("schools")
        .whereEqualTo("active", true)
        .snapshots()
        .map { snap -> snap.toObjects(School::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "schools", uid),
    )
  }

  suspend fun addSchool(school: School): Result<String> {
    val docRef = db.collection("schools").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(school.name.trim().length in 2..160) { "School name must be 2–160 characters." }
      require(school.pinCode.matches(Regex("^[0-9]{6}$"))) { "PIN code must be 6 digits." }
      val initials = school.name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(3)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "SS" }
      val payload = school.copy(
        ownerUid = uid,
        claimedByUid = "",
        logoInitials = school.logoInitials.ifBlank { initials }.take(6),
        verified = false,
        sponsored = false,
        active = true,
        avgOverall = 0.0,
        avgWorkLife = 0.0,
        avgSalary = 0.0,
        avgManagement = 0.0,
        avgCareerGrowth = 0.0,
        avgJobSecurity = 0.0,
        avgInfrastructure = 0.0,
        reviewCount = 0L,
        parentRating = 0.0,
        parentReviewCount = 0L,
        activeVacanciesCount = 0L,
      )
      docRef.set(payload.toCreateMap()).await()
      docRef.id
    }
  }

  suspend fun importStarterSchools(): Result<Int> =
    runCatchingFirestore(OperationType.CREATE, "schools") {
      val uid = requireUserId()
      val batch = db.batch()
      val entries = IndiaDirectoryData.starterCatalogSchools(uid)
      entries.forEach { (docId, school) ->
        val ref = db.collection("schools").document(docId)
        batch.set(ref, school.toCreateMap())
      }
      batch.commit().await()
      entries.size
    }

  suspend fun updateSchoolInfoAsEmployer(
    schoolId: String,
    city: String,
    district: String,
    state: String,
    pinCode: String,
    address: String,
    classesOffered: String,
    website: String,
    contactEmail: String,
  ): Result<Unit> = runCatchingFirestore(OperationType.UPDATE, "schools/$schoolId") {
    requireUserId()
    require(pinCode.matches(Regex("^[0-9]{6}$"))) { "PIN code must be 6 digits." }
    val updates = mapOf(
      "city" to city.trim().take(80),
      "district" to district.trim().take(80),
      "state" to state.trim().take(80),
      "pinCode" to pinCode.trim(),
      "address" to address.trim().take(300),
      "classesOffered" to classesOffered.trim().take(80),
      "website" to website.trim().take(200),
      "contactEmail" to contactEmail.trim().take(160),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    db.collection("schools").document(schoolId).update(updates).await()
  }

  // --- Anonymous Reviews & Edit History ---
  fun observeApprovedReviews(uid: String): Flow<List<SchoolReview>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("reviews")
        .whereEqualTo("moderationStatus", "APPROVED")
        .snapshots()
        .map { snap -> snap.toObjects(SchoolReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "reviews", uid),
    )
  }

  fun observeMyReviews(uid: String): Flow<List<SchoolReview>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("reviews")
        .whereEqualTo("authorUid", uid)
        .snapshots()
        .map { snap -> snap.toObjects(SchoolReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "reviews", uid),
    )
  }

  fun observeAllReviewsForAdmin(uid: String): Flow<List<SchoolReview>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("reviews")
        .snapshots()
        .map { snap -> snap.toObjects(SchoolReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "reviews", uid),
    )
  }

  fun observeReviewEditHistory(reviewId: String): Flow<List<ReviewEditHistory>> = flow {
    require(reviewId.isNotBlank())
    val uid = requireUserId()
    emitAll(
      db.collection("reviews").document(reviewId).collection("edit_history")
        .snapshots()
        .map { snap -> snap.toObjects(ReviewEditHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "reviews/$reviewId/edit_history", uid),
    )
  }

  suspend fun submitReview(review: SchoolReview): Result<String> {
    val docRef = db.collection("reviews").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(review.pros.trim().length in 5..1500) { "Pros must be at least 5 characters." }
      require(review.cons.trim().length in 5..1500) { "Cons must be at least 5 characters." }
      val piiWarnings = IndiaDirectoryData.detectPiiWarnings(
        review.title,
        review.pros,
        review.cons,
        review.adviceToManagement,
      )
      val payload = review.copy(
        authorUid = uid,
        piiFlagged = piiWarnings.isNotEmpty() || review.piiFlagged,
        moderationStatus = if (piiWarnings.isNotEmpty() || review.piiFlagged) "PENDING" else "APPROVED",
        helpfulCount = 0L,
        reportCount = 0L,
        managementReply = "",
        edited = false,
        editCount = 0L,
      )
      docRef.set(payload.toCreateMap()).await()
      payload.moderationStatus
    }
  }

  suspend fun updateMyReviewWithHistory(
    existing: SchoolReview,
    updatedTitle: String,
    updatedOverallRating: Long,
    updatedWorkLife: Long,
    updatedSalary: Long,
    updatedManagement: Long,
    updatedCareer: Long,
    updatedEnvironment: Long,
    updatedSecurity: Long,
    updatedPros: String,
    updatedCons: String,
    updatedAdvice: String,
    updatedRecommends: Boolean,
    editNote: String,
  ): Result<String> = runCatchingFirestore(OperationType.UPDATE, "reviews/${existing.id}") {
    val uid = requireUserId()
    check(existing.authorUid == uid) { "Only the review author can edit this review." }
    require(updatedPros.trim().length in 5..1500) { "Pros must be at least 5 characters." }
    require(updatedCons.trim().length in 5..1500) { "Cons must be at least 5 characters." }

    val piiWarnings = IndiaDirectoryData.detectPiiWarnings(updatedTitle, updatedPros, updatedCons, updatedAdvice)
    val nextStatus = if (piiWarnings.isNotEmpty()) "PENDING" else "APPROVED"

    val historyDoc = db.collection("reviews").document(existing.id).collection("edit_history").document()
    val history = ReviewEditHistory(
      previousTitle = existing.title.take(120),
      previousPros = existing.pros.ifBlank { "-" }.take(1500),
      previousCons = existing.cons.ifBlank { "-" }.take(1500),
      previousOverallRating = existing.overallRating.coerceIn(1L, 5L),
      editNote = editNote.trim().ifBlank { "Updated review details" }.take(200),
    )

    val batch = db.batch()
    batch.set(historyDoc, history.toCreateMap())
    batch.update(
      db.collection("reviews").document(existing.id),
      mapOf(
        "title" to updatedTitle.trim().take(120),
        "overallRating" to updatedOverallRating,
        "workLifeRating" to updatedWorkLife,
        "salaryRating" to updatedSalary,
        "managementRating" to updatedManagement,
        "careerGrowthRating" to updatedCareer,
        "workEnvironmentRating" to updatedEnvironment,
        "jobSecurityRating" to updatedSecurity,
        "pros" to updatedPros.trim().take(1500),
        "cons" to updatedCons.trim().take(1500),
        "adviceToManagement" to updatedAdvice.trim().take(1000),
        "recommendsSchool" to updatedRecommends,
        "edited" to true,
        "editCount" to existing.editCount + 1L,
        "piiFlagged" to piiWarnings.isNotEmpty(),
        "moderationStatus" to nextStatus,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch.commit().await()
    nextStatus
  }

  suspend fun markReviewHelpful(reviewId: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "reviews/$reviewId") {
      val uid = requireUserId()
      val voteRef = db.collection("reviews").document(reviewId).collection("helpful_votes").document(uid)
      val existingVote = voteRef.get().await()
      if (existingVote.exists()) {
        throw IllegalStateException("You have already voted this review as helpful.")
      }
      val batch = db.batch()
      batch.set(
        voteRef,
        mapOf(
          "voterUid" to uid,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.update(
        db.collection("reviews").document(reviewId),
        mapOf(
          "helpfulCount" to FieldValue.increment(1L),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
    }

  suspend fun reportReview(reviewId: String, schoolId: String, reason: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "reviews/$reviewId") {
      val uid = requireUserId()
      require(reason.trim().length >= 5) { "Please describe the reason (min 5 characters)." }
      val reportRef = db.collection("review_reports").document()
      val report = ReviewReport(
        reviewId = reviewId,
        schoolId = schoolId,
        reporterUid = uid,
        reason = reason.trim().take(500),
        status = "OPEN",
      )
      val batch = db.batch()
      batch.set(reportRef, report.toCreateMap())
      batch.update(
        db.collection("reviews").document(reviewId),
        mapOf(
          "reportCount" to FieldValue.increment(1L),
          "moderationStatus" to "FLAGGED",
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
    }

  suspend fun postManagementReply(reviewId: String, reply: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "reviews/$reviewId") {
      requireUserId()
      require(reply.trim().length in 5..1500) { "Reply must be 5–1500 characters." }
      db.collection("reviews").document(reviewId).update(
        mapOf(
          "managementReply" to reply.trim(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
    }

  suspend fun moderateReview(reviewId: String, newStatus: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "reviews/$reviewId") {
      val uid = requireUserId()
      val email = auth.currentUser?.email.orEmpty().ifBlank { "admin@schoolscope.in" }
      val batch = db.batch()
      batch.update(
        db.collection("reviews").document(reviewId),
        mapOf(
          "moderationStatus" to newStatus,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      val logRef = db.collection("audit_logs").document()
      batch.set(
        logRef,
        AuditLog(
          actorUid = uid,
          actorEmail = email,
          action = "MODERATE_REVIEW",
          targetType = "REVIEW",
          targetId = reviewId,
          summary = "Updated review moderation status to $newStatus",
        ).toCreateMap(),
      )
      batch.commit().await()
    }

  // --- Salaries & Benefits ---
  fun observePublishedSalaries(uid: String): Flow<List<SalaryReport>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("salaries")
        .whereEqualTo("published", true)
        .snapshots()
        .map { snap -> snap.toObjects(SalaryReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "salaries", uid),
    )
  }

  suspend fun submitSalary(salary: SalaryReport, isVerifiedEmployerForSchool: Boolean = false): Result<Unit> {
    val docRef = db.collection("salaries").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(salary.monthlySalaryInr in 1000L..2_000_000L) { "Enter a valid monthly salary in INR." }
      val annual = if (salary.annualCtcInr >= 12000L) salary.annualCtcInr else salary.monthlySalaryInr * 12L
      val payload = salary.copy(
        authorUid = uid,
        annualCtcInr = annual,
        verified = isVerifiedEmployerForSchool && salary.verified,
        published = true,
      )
      docRef.set(payload.toCreateMap()).await()
    }
  }

  fun observePublishedBenefits(uid: String): Flow<List<SchoolBenefit>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("benefits")
        .whereEqualTo("published", true)
        .snapshots()
        .map { snap -> snap.toObjects(SchoolBenefit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "benefits", uid),
    )
  }

  suspend fun submitBenefit(benefit: SchoolBenefit): Result<Unit> {
    val docRef = db.collection("benefits").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(benefit.details.trim().length in 3..400) { "Describe benefit details (min 3 characters)." }
      val payload = benefit.copy(
        authorUid = uid,
        published = true,
      )
      docRef.set(payload.toCreateMap()).await()
    }
  }

  // --- Jobs & Applications ---
  fun observeOpenJobs(uid: String): Flow<List<JobListing>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("jobs")
        .whereEqualTo("open", true)
        .snapshots()
        .map { snap -> snap.toObjects(JobListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "jobs", uid),
    )
  }

  fun observeEmployerJobs(uid: String): Flow<List<JobListing>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("jobs")
        .whereEqualTo("employerUid", uid)
        .snapshots()
        .map { snap -> snap.toObjects(JobListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "jobs", uid),
    )
  }

  suspend fun postJobListing(job: JobListing): Result<Unit> {
    val docRef = db.collection("jobs").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(job.title.trim().length >= 3) { "Job title must be at least 3 characters." }
      require(job.description.trim().length >= 10) { "Job description must be at least 10 characters." }
      require(job.maxSalaryInr >= job.minSalaryInr) { "Max salary cannot be less than min salary." }
      val payload = job.copy(
        employerUid = uid,
        featured = false,
        open = true,
        applicantsCount = 0L,
      )
      docRef.set(payload.toCreateMap()).await()
    }
  }

  suspend fun setJobOpenStatus(jobId: String, open: Boolean): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "jobs/$jobId") {
      requireUserId()
      db.collection("jobs").document(jobId).update(
        mapOf(
          "open" to open,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
    }

  fun observeMyApplications(uid: String): Flow<List<JobApplication>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("job_applications")
        .whereEqualTo("applicantId", uid)
        .snapshots()
        .map { snap -> snap.toObjects(JobApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "job_applications", uid),
    )
  }

  fun observeEmployerApplications(uid: String): Flow<List<JobApplication>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("job_applications")
        .whereEqualTo("employerUid", uid)
        .snapshots()
        .map { snap -> snap.toObjects(JobApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "job_applications", uid),
    )
  }

  suspend fun applyToJob(
    job: JobListing,
    applicantName: String,
    applicantEmail: String,
    designation: String,
    experienceYears: Long,
    resumeSummary: String,
    coverNote: String,
  ): Result<Unit> {
    val docRef = db.collection("job_applications").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(resumeSummary.trim().length >= 10) { "Resume summary must be at least 10 characters." }
      val app = JobApplication(
        jobId = job.id,
        schoolId = job.schoolId,
        schoolName = job.schoolName,
        jobTitle = job.title,
        applicantId = uid,
        employerUid = job.employerUid,
        applicantName = applicantName.trim().take(100),
        applicantEmail = applicantEmail.trim().take(160),
        designation = designation.trim().take(80),
        experienceYears = experienceYears.coerceIn(0L, 50L),
        resumeSummary = resumeSummary.trim().take(2500),
        coverNote = coverNote.trim().take(1000),
        status = "APPLIED",
      )
      val batch = db.batch()
      batch.set(docRef, app.toCreateMap())
      batch.update(
        db.collection("jobs").document(job.id),
        mapOf(
          "applicantsCount" to FieldValue.increment(1L),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
    }
  }

  suspend fun updateApplicationStatus(applicationId: String, status: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "job_applications/$applicationId") {
      requireUserId()
      db.collection("job_applications").document(applicationId).update(
        mapOf(
          "status" to status,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
    }

  // --- Interviews ---
  fun observeInterviews(uid: String): Flow<List<InterviewExperience>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("interviews")
        .whereEqualTo("published", true)
        .snapshots()
        .map { snap -> snap.toObjects(InterviewExperience::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "interviews", uid),
    )
  }

  suspend fun submitInterview(interview: InterviewExperience): Result<Unit> {
    val docRef = db.collection("interviews").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(interview.processSummary.trim().length >= 10) { "Process summary must be at least 10 characters." }
      require(interview.questionsAsked.trim().length >= 5) { "Questions asked must be at least 5 characters." }
      val payload = interview.copy(
        authorUid = uid,
        published = true,
      )
      docRef.set(payload.toCreateMap()).await()
    }
  }

  // --- Community & Knowledge Hub ---
  fun observeApprovedCommunityPosts(uid: String): Flow<List<CommunityPost>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("community_posts")
        .whereEqualTo("moderationStatus", "APPROVED")
        .snapshots()
        .map { snap -> snap.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "community_posts", uid),
    )
  }

  fun observeCommunityReplies(postId: String): Flow<List<CommunityReply>> = flow {
    require(postId.isNotBlank())
    val uid = requireUserId()
    emitAll(
      db.collection("community_posts").document(postId).collection("replies")
        .snapshots()
        .map { snap -> snap.toObjects(CommunityReply::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "community_posts/$postId/replies", uid),
    )
  }

  suspend fun createCommunityPost(
    topic: String,
    title: String,
    body: String,
    anonymous: Boolean,
    displayName: String,
  ): Result<String> {
    val docRef = db.collection("community_posts").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(title.trim().length in 5..140) { "Discussion title must be 5–140 characters." }
      require(body.trim().length in 10..2500) { "Discussion body must be 10–2500 characters." }
      val piiWarnings = IndiaDirectoryData.detectPiiWarnings(title, body)
      val status = if (piiWarnings.isNotEmpty()) "PENDING" else "APPROVED"
      val post = CommunityPost(
        authorUid = uid,
        authorDisplayLabel = if (anonymous) "Anonymous Educator" else displayName.ifBlank { "Educator" }.take(80),
        anonymous = anonymous,
        topic = topic,
        title = title.trim().take(140),
        body = body.trim().take(2500),
        moderationStatus = status,
      )
      docRef.set(post.toCreateMap()).await()
      status
    }
  }

  suspend fun upvoteCommunityPost(postId: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "community_posts/$postId") {
      val uid = requireUserId()
      val voteRef = db.collection("community_posts").document(postId).collection("upvotes").document(uid)
      if (voteRef.get().await().exists()) {
        throw IllegalStateException("You have already upvoted this discussion.")
      }
      val batch = db.batch()
      batch.set(voteRef, mapOf("voterUid" to uid, "createdAt" to FieldValue.serverTimestamp()))
      batch.update(
        db.collection("community_posts").document(postId),
        mapOf(
          "upvotesCount" to FieldValue.increment(1L),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch.commit().await()
    }

  suspend fun addCommunityReply(
    postId: String,
    body: String,
    anonymous: Boolean,
    displayName: String,
  ): Result<Unit> = runCatchingFirestore(OperationType.CREATE, "community_posts/$postId/replies") {
    val uid = requireUserId()
    require(body.trim().length in 3..1200) { "Reply must be 3–1200 characters." }
    val replyRef = db.collection("community_posts").document(postId).collection("replies").document()
    val reply = CommunityReply(
      authorUid = uid,
      authorDisplayLabel = if (anonymous) "Anonymous Educator" else displayName.ifBlank { "Educator" }.take(80),
      anonymous = anonymous,
      body = body.trim().take(1200),
    )
    val batch = db.batch()
    batch.set(replyRef, reply.toCreateMap())
    batch.update(
      db.collection("community_posts").document(postId),
      mapOf(
        "repliesCount" to FieldValue.increment(1L),
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch.commit().await()
  }

  suspend fun reportCommunityPost(postId: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "community_posts/$postId") {
      requireUserId()
      db.collection("community_posts").document(postId).update(
        mapOf(
          "reportCount" to FieldValue.increment(1L),
          "moderationStatus" to "FLAGGED",
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
    }

  // --- School Verification & Admin ---
  fun observeMyVerifications(uid: String): Flow<List<SchoolVerification>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("school_verifications")
        .whereEqualTo("requesterUid", uid)
        .snapshots()
        .map { snap -> snap.toObjects(SchoolVerification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "school_verifications", uid),
    )
  }

  fun observeAllVerificationsForAdmin(uid: String): Flow<List<SchoolVerification>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("school_verifications")
        .snapshots()
        .map { snap -> snap.toObjects(SchoolVerification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "school_verifications", uid),
    )
  }

  fun observeReviewReportsForAdmin(uid: String): Flow<List<ReviewReport>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("review_reports")
        .snapshots()
        .map { snap -> snap.toObjects(ReviewReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "review_reports", uid),
    )
  }

  fun observeAllUsersForAdmin(uid: String): Flow<List<UserProfile>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("users")
        .snapshots()
        .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "users", uid),
    )
  }

  fun observeAuditLogsForAdmin(uid: String): Flow<List<AuditLog>> = flow {
    require(uid.isNotBlank())
    emitAll(
      db.collection("audit_logs")
        .snapshots()
        .map { snap -> snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "audit_logs", uid),
    )
  }

  suspend fun submitVerificationRequest(verification: SchoolVerification): Result<Unit> {
    val docRef = db.collection("school_verifications").document()
    return runCatchingFirestore(OperationType.CREATE, docRef.path) {
      val uid = requireUserId()
      require(verification.officialEmail.contains("@")) { "Enter a valid official school email." }
      require(verification.documentNote.trim().length >= 5) { "Describe supporting verification details." }
      val payload = verification.copy(
        requesterUid = uid,
        status = "PENDING",
      )
      docRef.set(payload.toCreateMap()).await()
    }
  }

  suspend fun resolveVerificationRequest(
    verification: SchoolVerification,
    approve: Boolean,
  ): Result<Unit> = runCatchingFirestore(OperationType.UPDATE, "school_verifications/${verification.id}") {
    val uid = requireUserId()
    val email = auth.currentUser?.email.orEmpty().ifBlank { "admin@schoolscope.in" }
    val batch = db.batch()
    val vRef = db.collection("school_verifications").document(verification.id)
    batch.update(
      vRef,
      mapOf(
        "status" to if (approve) "APPROVED" else "REJECTED",
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    if (approve) {
      val sRef = db.collection("schools").document(verification.schoolId)
      batch.update(
        sRef,
        mapOf(
          "verified" to true,
          "claimedByUid" to verification.requesterUid,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
    }
    val logRef = db.collection("audit_logs").document()
    batch.set(
      logRef,
      AuditLog(
        actorUid = uid,
        actorEmail = email,
        action = if (approve) "APPROVE_VERIFICATION" else "REJECT_VERIFICATION",
        targetType = "SCHOOL",
        targetId = verification.schoolId,
        summary = "${if (approve) "Approved" else "Rejected"} claim for ${verification.schoolName}",
      ).toCreateMap(),
    )
    batch.commit().await()
  }

  private suspend inline fun <T> runCatchingFirestore(
    op: OperationType,
    path: String,
    crossinline block: suspend () -> T,
  ): Result<T> =
    try {
      Result.success(block())
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, op, path)
      Result.failure(e)
    }
}
