package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AccountMode(val label: String, val subtitle: String) {
  TEACHER("Teacher / Staff", "Share anonymous reviews, salaries & community insights"),
  JOB_SEEKER("Job Seeker", "Build teacher resume, track applications & get AI matches"),
  PARENT("Parent", "Read separate parent insights & verified school profiles"),
  EMPLOYER("School Employer", "Manage reputation, benefits, vacancies & applicants");

  companion object {
    fun fromRaw(raw: String?): AccountMode =
      entries.firstOrNull { it.name == raw } ?: TEACHER
  }
}

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState {
  data object Idle : AiTaskState
  data object Loading : AiTaskState
  data class Streaming(val text: String) : AiTaskState
  data class Success(val text: String) : AiTaskState
  data class Error(val message: String) : AiTaskState
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val displayName: String = "",
  val accountMode: String = AccountMode.TEACHER.name,
  val designation: String = "",
  val city: String = "",
  val state: String = "",
  val qualifications: String = "",
  val skillsSummary: String = "",
  val experienceYears: Long = 0L,
  val preferredLocations: String = "",
  val preferredMinSalaryInr: Long = 0L,
  val resumeFileName: String = "",
  val resumeSummary: String = "",
  val emailNotificationsEnabled: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "userId" to userId,
      "displayName" to displayName,
      "accountMode" to accountMode,
      "designation" to designation.ifBlank { null },
      "city" to city.ifBlank { null },
      "state" to state.ifBlank { null },
      "qualifications" to qualifications.ifBlank { null },
      "skillsSummary" to skillsSummary.ifBlank { null },
      "experienceYears" to experienceYears,
      "preferredLocations" to preferredLocations.ifBlank { null },
      "preferredMinSalaryInr" to preferredMinSalaryInr,
      "resumeFileName" to resumeFileName.ifBlank { null },
      "resumeSummary" to resumeSummary.ifBlank { null },
      "emailNotificationsEnabled" to emailNotificationsEnabled,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }

  fun profileCompletionPercent(): Int {
    val checks = listOf(
      displayName.isNotBlank(),
      designation.isNotBlank(),
      city.isNotBlank(),
      state.isNotBlank(),
      qualifications.isNotBlank(),
      skillsSummary.isNotBlank(),
      preferredLocations.isNotBlank(),
      resumeSummary.isNotBlank() || resumeFileName.isNotBlank(),
    )
    return (checks.count { it } * 100) / checks.size
  }
}

@Keep
@IgnoreExtraProperties
data class SavedItem(
  @DocumentId val id: String = "",
  val itemId: String = "",
  val itemType: String = "SCHOOL", // SCHOOL, JOB, REVIEW, COMPARISON
  val title: String = "",
  val subtitle: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "itemId" to itemId,
      "itemType" to itemType,
      "title" to title,
      "subtitle" to subtitle,
      "createdAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class FollowItem(
  @DocumentId val id: String = "",
  val targetId: String = "",
  val followType: String = "SCHOOL", // SCHOOL, CITY, CATEGORY
  val label: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "targetId" to targetId,
      "followType" to followType,
      "label" to label,
      "createdAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class School(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val claimedByUid: String = "",
  val name: String = "",
  val city: String = "",
  val district: String = "",
  val state: String = "",
  val pinCode: String = "",
  val address: String = "",
  val board: String = "CBSE",
  val schoolType: String = "Private",
  val classesOffered: String = "Nursery - Class XII",
  val establishedYear: Long = 2000L,
  val website: String = "",
  val contactEmail: String = "",
  val logoInitials: String = "SS",
  val verified: Boolean = false,
  val sponsored: Boolean = false,
  val active: Boolean = true,
  val avgOverall: Double = 0.0,
  val avgWorkLife: Double = 0.0,
  val avgSalary: Double = 0.0,
  val avgManagement: Double = 0.0,
  val avgCareerGrowth: Double = 0.0,
  val avgJobSecurity: Double = 0.0,
  val avgInfrastructure: Double = 0.0,
  val reviewCount: Long = 0L,
  val parentRating: Double = 0.0,
  val parentReviewCount: Long = 0L,
  val activeVacanciesCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "ownerUid" to ownerUid,
      "claimedByUid" to claimedByUid.ifBlank { null },
      "name" to name,
      "city" to city,
      "district" to district,
      "state" to state,
      "pinCode" to pinCode,
      "address" to address,
      "board" to board,
      "schoolType" to schoolType,
      "classesOffered" to classesOffered,
      "establishedYear" to establishedYear,
      "website" to website.ifBlank { null },
      "contactEmail" to contactEmail.ifBlank { null },
      "logoInitials" to logoInitials,
      "verified" to verified,
      "sponsored" to sponsored,
      "active" to active,
      "avgOverall" to avgOverall,
      "avgWorkLife" to avgWorkLife,
      "avgSalary" to avgSalary,
      "avgManagement" to avgManagement,
      "avgCareerGrowth" to avgCareerGrowth,
      "avgJobSecurity" to avgJobSecurity,
      "avgInfrastructure" to avgInfrastructure,
      "reviewCount" to reviewCount,
      "parentRating" to parentRating,
      "parentReviewCount" to parentReviewCount,
      "activeVacanciesCount" to activeVacanciesCount,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
}

data class SchoolCultureIndex(
  val score: Int,
  val hasSufficientData: Boolean,
  val sampleCount: Int,
  val managementTransparency: Double,
  val teacherRespect: Double,
  val workloadFairness: Double,
  val staffCollaboration: Double,
  val professionalDevelopment: Double,
  val workplaceSafety: Double,
  val workLifeBalance: Double,
)

data class SchoolWithLiveMetrics(
  val school: School,
  val overallRating: Double,
  val workLifeRating: Double,
  val salaryRating: Double,
  val managementRating: Double,
  val careerGrowthRating: Double,
  val jobSecurityRating: Double,
  val infrastructureRating: Double,
  val employeeReviewCount: Int,
  val parentRating: Double,
  val parentReviewCount: Int,
  val recommendPercent: Int,
  val openVacanciesCount: Int,
  val cultureIndex: SchoolCultureIndex,
  val greenFlags: List<String>,
  val redFlags: List<String>,
)

@Keep
@IgnoreExtraProperties
data class SchoolReview(
  @DocumentId val id: String = "",
  val schoolId: String = "",
  val schoolName: String = "",
  val authorUid: String = "",
  val employeeReview: Boolean = true,
  val employeeStatus: String = "Current Employee",
  val designation: String = "",
  val employmentDuration: String = "",
  val employmentType: String = "Permanent",
  val title: String = "",
  val overallRating: Long = 4L,
  val workLifeRating: Long = 4L,
  val salaryRating: Long = 4L,
  val managementRating: Long = 4L,
  val careerGrowthRating: Long = 4L,
  val workEnvironmentRating: Long = 4L,
  val jobSecurityRating: Long = 4L,
  // Extended 12-dimension educator feedback
  val workloadRating: Long? = null,
  val autonomyRating: Long? = null,
  val studentBehaviourRating: Long? = null,
  val parentInteractionRating: Long? = null,
  val staffCooperationRating: Long? = null,
  val leavePolicyRating: Long? = null,
  val salaryRegularityRating: Long? = null,
  val profDevRating: Long? = null,
  val politicsRating: Long? = null,
  val staffFacilitiesRating: Long? = null,
  val pros: String = "",
  val cons: String = "",
  val adviceToManagement: String = "",
  val recommendsSchool: Boolean = true,
  val optionalMonthlyInr: Long? = null,
  val managementReply: String = "",
  val moderationStatus: String = "APPROVED",
  val piiFlagged: Boolean = false,
  val helpfulCount: Long = 0L,
  val reportCount: Long = 0L,
  val edited: Boolean = false,
  val editCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "schoolId" to schoolId,
      "schoolName" to schoolName,
      "authorUid" to authorUid,
      "employeeReview" to employeeReview,
      "employeeStatus" to employeeStatus,
      "designation" to designation,
      "employmentDuration" to employmentDuration,
      "employmentType" to employmentType,
      "title" to title.ifBlank { null },
      "overallRating" to overallRating,
      "workLifeRating" to workLifeRating,
      "salaryRating" to salaryRating,
      "managementRating" to managementRating,
      "careerGrowthRating" to careerGrowthRating,
      "workEnvironmentRating" to workEnvironmentRating,
      "jobSecurityRating" to jobSecurityRating,
      "workloadRating" to workloadRating,
      "autonomyRating" to autonomyRating,
      "studentBehaviourRating" to studentBehaviourRating,
      "parentInteractionRating" to parentInteractionRating,
      "staffCooperationRating" to staffCooperationRating,
      "leavePolicyRating" to leavePolicyRating,
      "salaryRegularityRating" to salaryRegularityRating,
      "profDevRating" to profDevRating,
      "politicsRating" to politicsRating,
      "staffFacilitiesRating" to staffFacilitiesRating,
      "pros" to pros,
      "cons" to cons,
      "adviceToManagement" to adviceToManagement,
      "recommendsSchool" to recommendsSchool,
      "optionalMonthlyInr" to optionalMonthlyInr,
      "managementReply" to managementReply.ifBlank { null },
      "moderationStatus" to moderationStatus,
      "piiFlagged" to piiFlagged,
      "helpfulCount" to helpfulCount,
      "reportCount" to reportCount,
      "edited" to edited,
      "editCount" to editCount,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class ReviewEditHistory(
  @DocumentId val id: String = "",
  val previousTitle: String = "",
  val previousPros: String = "",
  val previousCons: String = "",
  val previousOverallRating: Long = 4L,
  val editNote: String = "",
  @ServerTimestamp val editedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "previousTitle" to previousTitle,
      "previousPros" to previousPros,
      "previousCons" to previousCons,
      "previousOverallRating" to previousOverallRating,
      "editNote" to editNote,
      "editedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class SalaryReport(
  @DocumentId val id: String = "",
  val schoolId: String = "",
  val schoolName: String = "",
  val authorUid: String = "",
  val city: String = "",
  val state: String = "",
  val designation: String = "",
  val experienceYears: Long = 0L,
  val monthlySalaryInr: Long = 0L,
  val annualCtcInr: Long = 0L,
  val employmentType: String = "Permanent",
  val benefits: String = "",
  val verified: Boolean = false,
  val published: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "schoolId" to schoolId,
      "schoolName" to schoolName,
      "authorUid" to authorUid,
      "city" to city,
      "state" to state,
      "designation" to designation,
      "experienceYears" to experienceYears,
      "monthlySalaryInr" to monthlySalaryInr,
      "annualCtcInr" to annualCtcInr,
      "employmentType" to employmentType,
      "benefits" to benefits,
      "verified" to verified,
      "published" to published,
      "createdAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class SchoolBenefit(
  @DocumentId val id: String = "",
  val schoolId: String = "",
  val schoolName: String = "",
  val authorUid: String = "",
  val category: String = "Paid Leaves",
  val details: String = "",
  val employerConfirmed: Boolean = false,
  val published: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "schoolId" to schoolId,
      "schoolName" to schoolName,
      "authorUid" to authorUid,
      "category" to category,
      "details" to details,
      "employerConfirmed" to employerConfirmed,
      "published" to published,
      "createdAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class JobListing(
  @DocumentId val id: String = "",
  val schoolId: String = "",
  val schoolName: String = "",
  val employerUid: String = "",
  val city: String = "",
  val state: String = "",
  val board: String = "CBSE",
  val title: String = "",
  val designation: String = "",
  val employmentType: String = "Full-time",
  val minSalaryInr: Long = 0L,
  val maxSalaryInr: Long = 0L,
  val minExperienceYears: Long = 0L,
  val description: String = "",
  val requirements: String = "",
  val featured: Boolean = false,
  val open: Boolean = true,
  val applicantsCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "schoolId" to schoolId,
      "schoolName" to schoolName,
      "employerUid" to employerUid,
      "city" to city,
      "state" to state,
      "board" to board,
      "title" to title,
      "designation" to designation,
      "employmentType" to employmentType,
      "minSalaryInr" to minSalaryInr,
      "maxSalaryInr" to maxSalaryInr,
      "minExperienceYears" to minExperienceYears,
      "description" to description,
      "requirements" to requirements,
      "featured" to featured,
      "open" to open,
      "applicantsCount" to applicantsCount,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class JobApplication(
  @DocumentId val id: String = "",
  val jobId: String = "",
  val schoolId: String = "",
  val schoolName: String = "",
  val jobTitle: String = "",
  val applicantId: String = "",
  val employerUid: String = "",
  val applicantName: String = "",
  val applicantEmail: String = "",
  val designation: String = "",
  val experienceYears: Long = 0L,
  val resumeSummary: String = "",
  val coverNote: String = "",
  val status: String = "APPLIED",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "jobId" to jobId,
      "schoolId" to schoolId,
      "schoolName" to schoolName,
      "jobTitle" to jobTitle,
      "applicantId" to applicantId,
      "employerUid" to employerUid,
      "applicantName" to applicantName,
      "applicantEmail" to applicantEmail,
      "designation" to designation,
      "experienceYears" to experienceYears,
      "resumeSummary" to resumeSummary,
      "coverNote" to coverNote.ifBlank { null },
      "status" to status,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class InterviewExperience(
  @DocumentId val id: String = "",
  val schoolId: String = "",
  val schoolName: String = "",
  val authorUid: String = "",
  val designation: String = "",
  val difficulty: String = "Moderate",
  val roundsCount: Long = 2L,
  val processSummary: String = "",
  val questionsAsked: String = "",
  val salaryDiscussedInr: Long? = null,
  val outcome: String = "Selected",
  val overallExperience: String = "Positive",
  val published: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "schoolId" to schoolId,
      "schoolName" to schoolName,
      "authorUid" to authorUid,
      "designation" to designation,
      "difficulty" to difficulty,
      "roundsCount" to roundsCount,
      "processSummary" to processSummary,
      "questionsAsked" to questionsAsked,
      "salaryDiscussedInr" to salaryDiscussedInr,
      "outcome" to outcome,
      "overallExperience" to overallExperience,
      "published" to published,
      "createdAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class CommunityPost(
  @DocumentId val id: String = "",
  val authorUid: String = "",
  val authorDisplayLabel: String = "Anonymous Educator",
  val anonymous: Boolean = true,
  val topic: String = "Teacher Discussions",
  val title: String = "",
  val body: String = "",
  val upvotesCount: Long = 0L,
  val repliesCount: Long = 0L,
  val reportCount: Long = 0L,
  val moderationStatus: String = "APPROVED",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "authorUid" to authorUid,
      "authorDisplayLabel" to authorDisplayLabel,
      "anonymous" to anonymous,
      "topic" to topic,
      "title" to title,
      "body" to body,
      "upvotesCount" to upvotesCount,
      "repliesCount" to repliesCount,
      "reportCount" to reportCount,
      "moderationStatus" to moderationStatus,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class CommunityReply(
  @DocumentId val id: String = "",
  val authorUid: String = "",
  val authorDisplayLabel: String = "Educator",
  val anonymous: Boolean = false,
  val body: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "authorUid" to authorUid,
      "authorDisplayLabel" to authorDisplayLabel,
      "anonymous" to anonymous,
      "body" to body,
      "createdAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class SchoolVerification(
  @DocumentId val id: String = "",
  val schoolId: String = "",
  val schoolName: String = "",
  val requesterUid: String = "",
  val requesterRole: String = "",
  val officialEmail: String = "",
  val websiteDomain: String = "",
  val documentNote: String = "",
  val status: String = "PENDING",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "schoolId" to schoolId,
      "schoolName" to schoolName,
      "requesterUid" to requesterUid,
      "requesterRole" to requesterRole,
      "officialEmail" to officialEmail,
      "websiteDomain" to websiteDomain,
      "documentNote" to documentNote,
      "status" to status,
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class ReviewReport(
  @DocumentId val id: String = "",
  val reviewId: String = "",
  val schoolId: String = "",
  val reporterUid: String = "",
  val reason: String = "",
  val status: String = "OPEN",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "reviewId" to reviewId,
      "schoolId" to schoolId,
      "reporterUid" to reporterUid,
      "reason" to reason,
      "status" to status,
      "createdAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class AuditLog(
  @DocumentId val id: String = "",
  val actorUid: String = "",
  val actorEmail: String = "",
  val action: String = "",
  val targetType: String = "",
  val targetId: String = "",
  val summary: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> =
    mapOf(
      "actorUid" to actorUid,
      "actorEmail" to actorEmail,
      "action" to action,
      "targetType" to targetType,
      "targetId" to targetId,
      "summary" to summary,
      "createdAt" to FieldValue.serverTimestamp(),
    )
}

data class AiChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
)
