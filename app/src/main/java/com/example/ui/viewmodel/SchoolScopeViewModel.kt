package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AiInsightsRepository
import com.example.data.firebase.NaturalSearchFilters
import com.example.data.firebase.SchoolScopeRepository
import com.example.data.model.AccountMode
import com.example.data.model.AiChatMessage
import com.example.data.model.AiTaskState
import com.example.data.model.AuditLog
import com.example.data.model.CommunityPost
import com.example.data.model.CommunityReply
import com.example.data.model.FollowItem
import com.example.data.model.InterviewExperience
import com.example.data.model.JobApplication
import com.example.data.model.JobListing
import com.example.data.model.ReviewEditHistory
import com.example.data.model.ReviewReport
import com.example.data.model.SalaryReport
import com.example.data.model.SavedItem
import com.example.data.model.School
import com.example.data.model.SchoolBenefit
import com.example.data.model.SchoolCultureIndex
import com.example.data.model.SchoolReview
import com.example.data.model.SchoolVerification
import com.example.data.model.SchoolWithLiveMetrics
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SchoolSortOption(val label: String) {
  TOP_RATED("Highest Rated"),
  MOST_REVIEWED("Most Reviewed"),
  CULTURE_SCORE("Culture Index"),
  OPEN_JOBS("Most Vacancies"),
  NEWEST("Recently Added"),
}

data class SchoolFilterState(
  val query: String = "",
  val board: String = "All",
  val schoolType: String = "All",
  val state: String = "All India",
  val minRating: Double = 0.0,
  val onlyWithJobs: Boolean = false,
  val benefitCategory: String = "All",
  val sortBy: SchoolSortOption = SchoolSortOption.TOP_RATED,
)

class SchoolScopeViewModel(
  private val repository: SchoolScopeRepository,
  private val aiRepository: AiInsightsRepository,
  val currentUserId: String,
  val currentUserEmail: String,
  val currentUserName: String,
  val isAdmin: Boolean,
) : ViewModel() {

  private companion object {
    const val TAG = "SchoolScopeVM"
    const val STOP_TIMEOUT_MS = 5000L
  }

  private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $label", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load $label"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = UiState.Loading,
      )

  private val _bannerMessage = MutableStateFlow<String?>(null)
  val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

  private val _filterState = MutableStateFlow(SchoolFilterState())
  val filterState: StateFlow<SchoolFilterState> = _filterState.asStateFlow()

  private val _recentSearches = MutableStateFlow<List<String>>(emptyList())
  val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

  private val _recentlyViewedSchoolIds = MutableStateFlow<List<String>>(emptyList())
  val recentlyViewedSchoolIds: StateFlow<List<String>> = _recentlyViewedSchoolIds.asStateFlow()

  private val _compareSchoolIds = MutableStateFlow<List<String>>(emptyList())
  val compareSchoolIds: StateFlow<List<String>> = _compareSchoolIds.asStateFlow()

  private val _aiSearchState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
  val aiSearchState: StateFlow<AiTaskState> = _aiSearchState.asStateFlow()

  private val _aiReviewSummaryState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
  val aiReviewSummaryState: StateFlow<AiTaskState> = _aiReviewSummaryState.asStateFlow()

  private val _aiSalaryInsightState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
  val aiSalaryInsightState: StateFlow<AiTaskState> = _aiSalaryInsightState.asStateFlow()

  private val _aiJobMatchState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
  val aiJobMatchState: StateFlow<AiTaskState> = _aiJobMatchState.asStateFlow()

  private val _aiResumeCoachState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
  val aiResumeCoachState: StateFlow<AiTaskState> = _aiResumeCoachState.asStateFlow()

  private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
  val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

  private val _aiChatLoading = MutableStateFlow(false)
  val aiChatLoading: StateFlow<Boolean> = _aiChatLoading.asStateFlow()

  val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Failed to observe user profile", firestoreError ?: error)
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

  val savedItemsState: StateFlow<UiState<List<SavedItem>>> =
    repository.observeSavedItems(currentUserId).toUiState("saved items")

  val followsState: StateFlow<UiState<List<FollowItem>>> =
    repository.observeFollows(currentUserId).toUiState("follows")

  val schoolsRawState: StateFlow<UiState<List<School>>> =
    repository.observeActiveSchools(currentUserId).toUiState("schools")

  val approvedReviewsState: StateFlow<UiState<List<SchoolReview>>> =
    repository.observeApprovedReviews(currentUserId).toUiState("reviews")

  val myReviewsState: StateFlow<UiState<List<SchoolReview>>> =
    repository.observeMyReviews(currentUserId).toUiState("my reviews")

  val salariesState: StateFlow<UiState<List<SalaryReport>>> =
    repository.observePublishedSalaries(currentUserId).toUiState("salaries")

  val benefitsState: StateFlow<UiState<List<SchoolBenefit>>> =
    repository.observePublishedBenefits(currentUserId).toUiState("benefits")

  val openJobsState: StateFlow<UiState<List<JobListing>>> =
    repository.observeOpenJobs(currentUserId).toUiState("jobs")

  val employerJobsState: StateFlow<UiState<List<JobListing>>> =
    repository.observeEmployerJobs(currentUserId).toUiState("employer jobs")

  val myApplicationsState: StateFlow<UiState<List<JobApplication>>> =
    repository.observeMyApplications(currentUserId).toUiState("my applications")

  val employerApplicationsState: StateFlow<UiState<List<JobApplication>>> =
    repository.observeEmployerApplications(currentUserId).toUiState("employer applications")

  val interviewsState: StateFlow<UiState<List<InterviewExperience>>> =
    repository.observeInterviews(currentUserId).toUiState("interviews")

  val communityPostsState: StateFlow<UiState<List<CommunityPost>>> =
    repository.observeApprovedCommunityPosts(currentUserId).toUiState("community posts")

  val myVerificationsState: StateFlow<UiState<List<SchoolVerification>>> =
    repository.observeMyVerifications(currentUserId).toUiState("verifications")

  // Admin-only streams
  val adminAllReviewsState: StateFlow<UiState<List<SchoolReview>>> =
    if (isAdmin) repository.observeAllReviewsForAdmin(currentUserId).toUiState("admin reviews")
    else flowOf<UiState<List<SchoolReview>>>(UiState.Success(emptyList()))
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

  val adminVerificationsState: StateFlow<UiState<List<SchoolVerification>>> =
    if (isAdmin) repository.observeAllVerificationsForAdmin(currentUserId).toUiState("admin verifications")
    else flowOf<UiState<List<SchoolVerification>>>(UiState.Success(emptyList()))
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

  val adminReportsState: StateFlow<UiState<List<ReviewReport>>> =
    if (isAdmin) repository.observeReviewReportsForAdmin(currentUserId).toUiState("admin reports")
    else flowOf<UiState<List<ReviewReport>>>(UiState.Success(emptyList()))
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

  val adminAllUsersState: StateFlow<UiState<List<UserProfile>>> =
    if (isAdmin) repository.observeAllUsersForAdmin(currentUserId).toUiState("admin users")
    else flowOf<UiState<List<UserProfile>>>(UiState.Success(emptyList()))
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

  val adminAuditLogsState: StateFlow<UiState<List<AuditLog>>> =
    if (isAdmin) repository.observeAuditLogsForAdmin(currentUserId).toUiState("admin audit logs")
    else flowOf<UiState<List<AuditLog>>>(UiState.Success(emptyList()))
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Success(emptyList()))

  // Live aggregated school metrics + Culture Index + Evidence-gated Green & Red Flags
  val schoolsWithMetricsState: StateFlow<UiState<List<SchoolWithLiveMetrics>>> =
    combine(schoolsRawState, approvedReviewsState, openJobsState) { sState, rState, jState ->
      when {
        sState is UiState.Error -> UiState.Error(sState.message)
        sState is UiState.Loading -> UiState.Loading
        sState is UiState.Success -> {
          val reviews = (rState as? UiState.Success)?.data.orEmpty()
          val jobs = (jState as? UiState.Success)?.data.orEmpty()
          val reviewsBySchool = reviews.groupBy { it.schoolId }
          val jobsBySchool = jobs.groupBy { it.schoolId }
          val enriched = sState.data.map { school ->
            val schoolReviews = reviewsBySchool[school.id].orEmpty()
            val empReviews = schoolReviews.filter { it.employeeReview }
            val parentReviews = schoolReviews.filter { !it.employeeReview }
            val vacancies = jobsBySchool[school.id]?.size ?: 0
            val empCount = empReviews.size
            val recommendPct = if (empCount > 0) {
              ((empReviews.count { it.recommendsSchool } * 100.0) / empCount).toInt()
            } else 0
            val culture = computeCultureIndex(empReviews)
            val (greenFlags, redFlags) = computeEvidenceFlags(empReviews)
            SchoolWithLiveMetrics(
              school = school,
              overallRating = if (empCount > 0) empReviews.map { it.overallRating }.average() else school.avgOverall,
              workLifeRating = if (empCount > 0) empReviews.map { it.workLifeRating }.average() else school.avgWorkLife,
              salaryRating = if (empCount > 0) empReviews.map { it.salaryRating }.average() else school.avgSalary,
              managementRating = if (empCount > 0) empReviews.map { it.managementRating }.average() else school.avgManagement,
              careerGrowthRating = if (empCount > 0) empReviews.map { it.careerGrowthRating }.average() else school.avgCareerGrowth,
              jobSecurityRating = if (empCount > 0) empReviews.map { it.jobSecurityRating }.average() else school.avgJobSecurity,
              infrastructureRating = if (empCount > 0) empReviews.map { it.workEnvironmentRating }.average() else school.avgInfrastructure,
              employeeReviewCount = empCount,
              parentRating = if (parentReviews.isNotEmpty()) parentReviews.map { it.overallRating }.average() else school.parentRating,
              parentReviewCount = parentReviews.size,
              recommendPercent = recommendPct,
              openVacanciesCount = vacancies,
              cultureIndex = culture,
              greenFlags = greenFlags,
              redFlags = redFlags,
            )
          }
          UiState.Success(enriched)
        }
        else -> UiState.Loading
      }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

  init {
    viewModelScope.launch {
      repository.ensureUserProfile(currentUserId, currentUserName)
        .onFailure { Log.w(TAG, "Profile bootstrap failed: ${it.message}") }
    }
  }

  private fun computeCultureIndex(empReviews: List<SchoolReview>): SchoolCultureIndex {
    if (empReviews.size < 2) {
      return SchoolCultureIndex(
        score = 0,
        hasSufficientData = false,
        sampleCount = empReviews.size,
        managementTransparency = 0.0,
        teacherRespect = 0.0,
        workloadFairness = 0.0,
        staffCollaboration = 0.0,
        professionalDevelopment = 0.0,
        workplaceSafety = 0.0,
        workLifeBalance = 0.0,
      )
    }
    val mgmtTransparency = empReviews.map { (it.managementRating + (it.leavePolicyRating ?: it.managementRating)) / 2.0 }.average()
    val teacherRespect = empReviews.map { (it.autonomyRating ?: it.managementRating).toDouble() }.average()
    val workloadFairness = empReviews.map { (it.workloadRating ?: it.workLifeRating).toDouble() }.average()
    val staffCollab = empReviews.map { (it.staffCooperationRating ?: it.workEnvironmentRating).toDouble() }.average()
    val profDev = empReviews.map { (it.profDevRating ?: it.careerGrowthRating).toDouble() }.average()
    val safety = empReviews.map { (it.staffFacilitiesRating ?: it.workEnvironmentRating).toDouble() }.average()
    val workLife = empReviews.map { it.workLifeRating.toDouble() }.average()

    val avgOf7 = listOf(
      mgmtTransparency, teacherRespect, workloadFairness,
      staffCollab, profDev, safety, workLife,
    ).average()
    val score = ((avgOf7 / 5.0) * 100.0).roundToInt().coerceIn(0, 100)
    return SchoolCultureIndex(
      score = score,
      hasSufficientData = true,
      sampleCount = empReviews.size,
      managementTransparency = mgmtTransparency,
      teacherRespect = teacherRespect,
      workloadFairness = workloadFairness,
      staffCollaboration = staffCollab,
      professionalDevelopment = profDev,
      workplaceSafety = safety,
      workLifeBalance = workLife,
    )
  }

  private fun computeEvidenceFlags(empReviews: List<SchoolReview>): Pair<List<String>, List<String>> {
    if (empReviews.size < 2) return emptyList<String>() to emptyList()
    val greens = mutableListOf<String>()
    val reds = mutableListOf<String>()

    val avgPayReg = empReviews.map { (it.salaryRegularityRating ?: it.salaryRating).toDouble() }.average()
    val avgMgmt = empReviews.map { it.managementRating.toDouble() }.average()
    val avgWorkload = empReviews.map { (it.workloadRating ?: it.workLifeRating).toDouble() }.average()
    val avgGrowth = empReviews.map { (it.profDevRating ?: it.careerGrowthRating).toDouble() }.average()
    val avgCollab = empReviews.map { (it.staffCooperationRating ?: it.workEnvironmentRating).toDouble() }.average()
    val avgSecurity = empReviews.map { it.jobSecurityRating.toDouble() }.average()

    if (avgPayReg >= 3.8) greens += "Reportedly timely & predictable salary disbursement"
    else if (avgPayReg <= 2.4) reds += "Reported salary delays or irregular payout concerns"

    if (avgMgmt >= 3.8) greens += "Respectful leadership & transparent school policies"
    else if (avgMgmt <= 2.4) reds += "Reported management communication concerns"

    if (avgWorkload >= 3.8) greens += "Balanced teaching & non-teaching workload"
    else if (avgWorkload <= 2.4) reds += "Reportedly heavy administrative or extra-duty workload"

    if (avgGrowth >= 3.7) greens += "Active professional development & CBSE/ICSE training"
    if (avgCollab >= 3.9) greens += "Collaborative faculty & supportive colleagues"
    if (avgSecurity <= 2.4) reds += "Reported contract renewal or staff retention concerns"

    return greens to reds
  }

  fun clearBanner() {
    _bannerMessage.value = null
  }

  fun showMessage(msg: String) {
    _bannerMessage.value = msg
  }

  fun recordSchoolView(schoolId: String) {
    val updated = (listOf(schoolId) + _recentlyViewedSchoolIds.value.filterNot { it == schoolId }).take(8)
    _recentlyViewedSchoolIds.value = updated
  }

  fun recordSearchQuery(query: String) {
    val clean = query.trim()
    if (clean.length < 2) return
    _recentSearches.value = (listOf(clean) + _recentSearches.value.filterNot { it.equals(clean, ignoreCase = true) }).take(6)
  }

  fun updateFilter(transform: (SchoolFilterState) -> SchoolFilterState) {
    _filterState.value = transform(_filterState.value)
  }

  fun resetFilters() {
    _filterState.value = SchoolFilterState()
    _aiSearchState.value = AiTaskState.Idle
  }

  fun toggleCompareSchool(schoolId: String) {
    val current = _compareSchoolIds.value.toMutableList()
    if (current.contains(schoolId)) {
      current.remove(schoolId)
    } else if (current.size < 4) {
      current.add(schoolId)
    } else {
      _bannerMessage.value = "You can compare up to 4 schools side-by-side."
      return
    }
    _compareSchoolIds.value = current
  }

  fun saveComparison(schools: List<SchoolWithLiveMetrics>) {
    if (schools.size < 2) {
      _bannerMessage.value = "Select at least 2 schools to save a comparison."
      return
    }
    val idsKey = schools.joinToString("_") { it.school.id }.take(80)
    val title = schools.joinToString(" vs ") { it.school.logoInitials }.take(160)
    val subtitle = schools.joinToString(" | ") { "${it.school.name} (${String.format("%.1f", it.overallRating)}★)" }.take(300)
    toggleSaveItem(idsKey, "COMPARISON", title, subtitle, currentlySaved = false)
  }

  fun updateAccountMode(mode: AccountMode, designation: String = "", city: String = "", state: String = "") {
    viewModelScope.launch {
      val current = userProfile.value
      repository.updateUserProfile(
        uid = currentUserId,
        accountMode = mode,
        designation = designation.ifBlank { current?.designation.orEmpty() },
        city = city.ifBlank { current?.city.orEmpty() },
        state = state.ifBlank { current?.state.orEmpty() },
      ).onSuccess {
        _bannerMessage.value = "Switched workspace mode to ${mode.label}"
      }.onFailure {
        _bannerMessage.value = it.localizedMessage ?: "Could not update account mode"
      }
    }
  }

  fun updateCareerAndPrivacySettings(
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
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      repository.updateCareerAndPrivacySettings(
        uid = currentUserId,
        designation = designation,
        city = city,
        state = state,
        qualifications = qualifications,
        skillsSummary = skillsSummary,
        experienceYears = experienceYears,
        preferredLocations = preferredLocations,
        preferredMinSalaryInr = preferredMinSalaryInr,
        resumeFileName = resumeFileName,
        resumeSummary = resumeSummary,
        emailNotificationsEnabled = emailNotificationsEnabled,
      ).onSuccess {
        _bannerMessage.value = "Career profile & privacy preferences saved."
        onDone()
      }.onFailure {
        _bannerMessage.value = it.localizedMessage ?: "Could not save profile"
      }
    }
  }

  fun toggleSaveItem(itemId: String, itemType: String, title: String, subtitle: String, currentlySaved: Boolean) {
    viewModelScope.launch {
      repository.toggleSavedItem(currentUserId, itemId, itemType, title, subtitle, currentlySaved)
        .onSuccess { saved ->
          _bannerMessage.value = if (saved) "Saved $title" else "Removed from saved items"
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not update saved item" }
    }
  }

  fun toggleFollowItem(targetId: String, followType: String, label: String, currentlyFollowed: Boolean) {
    viewModelScope.launch {
      repository.toggleFollowItem(currentUserId, targetId, followType, label, currentlyFollowed)
        .onSuccess { followed ->
          _bannerMessage.value = if (followed) "Following $label" else "Unfollowed $label"
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Follow update failed" }
    }
  }

  fun importStarterSchools() {
    viewModelScope.launch {
      repository.importStarterSchools()
        .onSuccess { count ->
          _bannerMessage.value = "Imported $count Indian schools into directory. Reviews & salaries stay 100% user-submitted."
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Bulk import failed" }
    }
  }

  fun addSchool(school: School, onDone: (String) -> Unit = {}) {
    viewModelScope.launch {
      repository.addSchool(school)
        .onSuccess { id ->
          _bannerMessage.value = "School added to SchoolScope directory."
          onDone(id)
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to add school" }
    }
  }

  fun updateClaimedSchoolInfo(
    schoolId: String,
    city: String,
    district: String,
    state: String,
    pinCode: String,
    address: String,
    classesOffered: String,
    website: String,
    contactEmail: String,
  ) {
    viewModelScope.launch {
      repository.updateSchoolInfoAsEmployer(
        schoolId, city, district, state, pinCode, address, classesOffered, website, contactEmail,
      ).onSuccess {
        _bannerMessage.value = "School profile updated."
      }.onFailure {
        _bannerMessage.value = it.localizedMessage ?: "Failed to update school info"
      }
    }
  }

  fun observeEditHistory(reviewId: String): Flow<List<ReviewEditHistory>> =
    repository.observeReviewEditHistory(reviewId).catch { emit(emptyList()) }

  fun submitReview(review: SchoolReview, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository.submitReview(review)
        .onSuccess { status ->
          _bannerMessage.value = if (status == "PENDING") {
            "Review queued for moderator PII safety check before publishing."
          } else {
            "Anonymous review published. Thank you for helping Indian educators!"
          }
          onSuccess()
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to submit review" }
    }
  }

  fun updateMyReviewWithHistory(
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
    onSuccess: () -> Unit,
  ) {
    viewModelScope.launch {
      repository.updateMyReviewWithHistory(
        existing = existing,
        updatedTitle = updatedTitle,
        updatedOverallRating = updatedOverallRating,
        updatedWorkLife = updatedWorkLife,
        updatedSalary = updatedSalary,
        updatedManagement = updatedManagement,
        updatedCareer = updatedCareer,
        updatedEnvironment = updatedEnvironment,
        updatedSecurity = updatedSecurity,
        updatedPros = updatedPros,
        updatedCons = updatedCons,
        updatedAdvice = updatedAdvice,
        updatedRecommends = updatedRecommends,
        editNote = editNote,
      ).onSuccess {
        _bannerMessage.value = "Review updated with edit history recorded."
        onSuccess()
      }.onFailure {
        _bannerMessage.value = it.localizedMessage ?: "Failed to update review"
      }
    }
  }

  fun markHelpful(reviewId: String) {
    viewModelScope.launch {
      repository.markReviewHelpful(reviewId)
        .onSuccess { _bannerMessage.value = "Marked review as helpful." }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not mark helpful" }
    }
  }

  fun reportReview(reviewId: String, schoolId: String, reason: String) {
    viewModelScope.launch {
      repository.reportReview(reviewId, schoolId, reason)
        .onSuccess { _bannerMessage.value = "Review flagged for moderator audit." }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Report failed" }
    }
  }

  fun postManagementReply(reviewId: String, reply: String) {
    viewModelScope.launch {
      repository.postManagementReply(reviewId, reply)
        .onSuccess { _bannerMessage.value = "Official management response posted." }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not post reply" }
    }
  }

  fun moderateReview(reviewId: String, status: String) {
    viewModelScope.launch {
      repository.moderateReview(reviewId, status)
        .onSuccess { _bannerMessage.value = "Review marked $status" }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Moderation action failed" }
    }
  }

  fun submitSalary(salary: SalaryReport, isVerifiedEmployerForSchool: Boolean = false, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository.submitSalary(salary, isVerifiedEmployerForSchool)
        .onSuccess {
          _bannerMessage.value = "Salary insight submitted."
          onSuccess()
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Salary submission failed" }
    }
  }

  fun submitBenefit(benefit: SchoolBenefit, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository.submitBenefit(benefit)
        .onSuccess {
          _bannerMessage.value = if (benefit.employerConfirmed) "Verified school benefit published." else "Benefit report submitted anonymously."
          onSuccess()
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to add benefit" }
    }
  }

  fun postJob(job: JobListing, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository.postJobListing(job)
        .onSuccess {
          _bannerMessage.value = "Vacancy published to SchoolScope Jobs."
          onSuccess()
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not post job" }
    }
  }

  fun toggleJobStatus(jobId: String, open: Boolean) {
    viewModelScope.launch {
      repository.setJobOpenStatus(jobId, open)
        .onSuccess { _bannerMessage.value = if (open) "Job reopened" else "Job position closed" }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not update job" }
    }
  }

  fun applyToJob(
    job: JobListing,
    applicantName: String,
    applicantEmail: String,
    designation: String,
    experienceYears: Long,
    resumeSummary: String,
    coverNote: String,
    onSuccess: () -> Unit,
  ) {
    viewModelScope.launch {
      repository.applyToJob(job, applicantName, applicantEmail, designation, experienceYears, resumeSummary, coverNote)
        .onSuccess {
          _bannerMessage.value = "Application submitted to ${job.schoolName}."
          onSuccess()
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Application failed" }
    }
  }

  fun updateApplicationStatus(applicationId: String, status: String) {
    viewModelScope.launch {
      repository.updateApplicationStatus(applicationId, status)
        .onSuccess { _bannerMessage.value = "Applicant status updated to $status" }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Status update failed" }
    }
  }

  fun submitInterview(interview: InterviewExperience, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository.submitInterview(interview)
        .onSuccess {
          _bannerMessage.value = "Interview experience shared anonymously."
          onSuccess()
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not submit interview" }
    }
  }

  // --- Community Hub ---
  fun observeCommunityReplies(postId: String): Flow<List<CommunityReply>> =
    repository.observeCommunityReplies(postId).catch { emit(emptyList()) }

  fun createCommunityPost(topic: String, title: String, body: String, anonymous: Boolean, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository.createCommunityPost(topic, title, body, anonymous, currentUserName)
        .onSuccess { status ->
          _bannerMessage.value = if (status == "PENDING") "Post held for PII safety review." else "Discussion published to Educator Community."
          onSuccess()
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not publish discussion" }
    }
  }

  fun upvoteCommunityPost(postId: String) {
    viewModelScope.launch {
      repository.upvoteCommunityPost(postId)
        .onSuccess { _bannerMessage.value = "Upvoted discussion." }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not upvote" }
    }
  }

  fun addCommunityReply(postId: String, body: String, anonymous: Boolean, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository.addCommunityReply(postId, body, anonymous, currentUserName)
        .onSuccess { onSuccess() }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not post reply" }
    }
  }

  fun reportCommunityPost(postId: String) {
    viewModelScope.launch {
      repository.reportCommunityPost(postId)
        .onSuccess { _bannerMessage.value = "Discussion flagged for moderation review." }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Report failed" }
    }
  }

  fun submitVerification(verification: SchoolVerification, onSuccess: () -> Unit) {
    viewModelScope.launch {
      repository.submitVerificationRequest(verification)
        .onSuccess {
          _bannerMessage.value = "Verification claim submitted for review."
          onSuccess()
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Verification request failed" }
    }
  }

  fun resolveVerification(verification: SchoolVerification, approve: Boolean) {
    viewModelScope.launch {
      repository.resolveVerificationRequest(verification, approve)
        .onSuccess {
          _bannerMessage.value = if (approve) "School verified & claimed!" else "Verification rejected."
        }
        .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to resolve verification" }
    }
  }

  // --- AI-Powered Features & SchoolScope AI Assistant ---
  fun runAiNaturalSearch(query: String) {
    recordSearchQuery(query)
    viewModelScope.launch {
      _aiSearchState.value = AiTaskState.Loading
      aiRepository.parseNaturalLanguageSchoolSearch(query)
        .onSuccess { filters: NaturalSearchFilters ->
          _filterState.value = _filterState.value.copy(
            query = filters.queryText.ifBlank { filters.city },
            board = if (filters.board.isNotBlank()) filters.board else "All",
            schoolType = if (filters.schoolType.isNotBlank()) filters.schoolType else "All",
            state = if (filters.state.isNotBlank()) filters.state else "All India",
            minRating = filters.minRating,
          )
          _aiSearchState.value = AiTaskState.Success(
            filters.summaryNote.ifBlank { "Applied smart filters for \"$query\"" },
          )
        }
        .onFailure { e ->
          _aiSearchState.value = AiTaskState.Error(e.localizedMessage ?: "AI search failed")
        }
    }
  }

  fun generateSchoolReviewSummary(school: School, reviews: List<SchoolReview>) {
    if (reviews.isEmpty()) {
      _aiReviewSummaryState.value = AiTaskState.Error(
        "No reviews submitted yet for ${school.name}. AI insights are strictly generated from real employee reviews.",
      )
      return
    }
    viewModelScope.launch {
      _aiReviewSummaryState.value = AiTaskState.Loading
      try {
        var finalOutput = ""
        aiRepository.streamReviewSummary(school, reviews).collect { text ->
          finalOutput = text
          _aiReviewSummaryState.value = AiTaskState.Streaming(text)
        }
        _aiReviewSummaryState.value = AiTaskState.Success(finalOutput)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _aiReviewSummaryState.value = AiTaskState.Error(e.localizedMessage ?: "Failed to generate summary")
      }
    }
  }

  fun clearSchoolReviewSummary() {
    _aiReviewSummaryState.value = AiTaskState.Idle
  }

  fun generateSalaryInsights(salaries: List<SalaryReport>, label: String) {
    if (salaries.isEmpty()) {
      _aiSalaryInsightState.value = AiTaskState.Error("No salary records match this filter yet.")
      return
    }
    viewModelScope.launch {
      _aiSalaryInsightState.value = AiTaskState.Loading
      try {
        var finalOutput = ""
        aiRepository.streamSalaryInsights(salaries, label).collect { text ->
          finalOutput = text
          _aiSalaryInsightState.value = AiTaskState.Streaming(text)
        }
        _aiSalaryInsightState.value = AiTaskState.Success(finalOutput)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _aiSalaryInsightState.value = AiTaskState.Error(e.localizedMessage ?: "Salary analysis failed")
      }
    }
  }

  fun generateJobRecommendations(jobs: List<JobListing>) {
    if (jobs.isEmpty()) {
      _aiJobMatchState.value = AiTaskState.Error("No open school jobs available right now.")
      return
    }
    val profile = userProfile.value
    val designation = profile?.designation?.ifBlank { "PRT / TGT / PGT Teacher" } ?: "PRT / TGT / PGT Teacher"
    val city = profile?.city?.ifBlank { "India" } ?: "India"
    viewModelScope.launch {
      _aiJobMatchState.value = AiTaskState.Loading
      try {
        var finalOutput = ""
        aiRepository.streamJobRecommendations(designation, city, jobs).collect { text ->
          finalOutput = text
          _aiJobMatchState.value = AiTaskState.Streaming(text)
        }
        _aiJobMatchState.value = AiTaskState.Success(finalOutput)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _aiJobMatchState.value = AiTaskState.Error(e.localizedMessage ?: "Job match failed")
      }
    }
  }

  fun generateResumeCoachFeedback() {
    val profile = userProfile.value ?: UserProfile(displayName = currentUserName)
    val jobs = (openJobsState.value as? UiState.Success)?.data.orEmpty()
    viewModelScope.launch {
      _aiResumeCoachState.value = AiTaskState.Loading
      try {
        var finalOutput = ""
        aiRepository.streamResumeCoachFeedback(profile, jobs).collect { text ->
          finalOutput = text
          _aiResumeCoachState.value = AiTaskState.Streaming(text)
        }
        _aiResumeCoachState.value = AiTaskState.Success(finalOutput)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _aiResumeCoachState.value = AiTaskState.Error(e.localizedMessage ?: "Resume feedback failed")
      }
    }
  }

  fun askSchoolScopeAi(question: String) {
    val clean = question.trim()
    if (clean.isBlank() || _aiChatLoading.value) return
    val schools = (schoolsWithMetricsState.value as? UiState.Success)?.data.orEmpty()
    val reviews = (approvedReviewsState.value as? UiState.Success)?.data.orEmpty()
    val salaries = (salariesState.value as? UiState.Success)?.data.orEmpty()
    val jobs = (openJobsState.value as? UiState.Success)?.data.orEmpty()

    val userMsg = AiChatMessage("u_${System.currentTimeMillis()}", isUser = true, text = clean)
    val replyId = "a_${System.currentTimeMillis() + 1}"
    _aiChatMessages.value = _aiChatMessages.value + userMsg + AiChatMessage(replyId, isUser = false, text = "Analyzing SchoolScope records...")
    _aiChatLoading.value = true

    viewModelScope.launch {
      try {
        aiRepository.streamSchoolScopeAssistantReply(
          question = clean,
          schools = schools,
          reviews = reviews,
          salaries = salaries,
          jobs = jobs,
          userProfile = userProfile.value,
        ).collect { partial ->
          _aiChatMessages.value = _aiChatMessages.value.map {
            if (it.id == replyId) it.copy(text = partial) else it
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _aiChatMessages.value = _aiChatMessages.value.map {
          if (it.id == replyId) it.copy(text = e.localizedMessage ?: "Unable to reach SchoolScope AI right now.") else it
        }
      } finally {
        _aiChatLoading.value = false
      }
    }
  }
}
