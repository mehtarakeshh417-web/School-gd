package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.AiInsightsRepository
import com.example.data.firebase.SchoolScopeRepository
import com.example.data.firebase.configureAppCheck
import com.example.data.model.JobListing
import com.example.data.model.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.screens.AccountHubScreen
import com.example.ui.screens.AddSchoolSheet
import com.example.ui.screens.ApplyToJobSheet
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CompareSchoolsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobsAndInterviewsScreen
import com.example.ui.screens.SalariesScreen
import com.example.ui.screens.SchoolDetailScreen
import com.example.ui.screens.SchoolMapScreen
import com.example.ui.screens.SchoolScopeAiScreen
import com.example.ui.screens.SchoolsScreen
import com.example.ui.screens.WriteReviewScreen
import com.example.ui.theme.SchoolScopeTheme
import com.example.ui.viewmodel.SchoolScopeViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val ROUTE_HOME = "home"
private const val ROUTE_SCHOOLS = "schools"
private const val ROUTE_SALARIES = "salaries"
private const val ROUTE_JOBS = "jobs"
private const val ROUTE_COMMUNITY = "community"
private const val ROUTE_HUB = "hub"
private const val ROUTE_MAP = "map"
private const val ROUTE_AI_ASSISTANT = "ai_assistant"
private const val ROUTE_SCHOOL_DETAIL = "school/{schoolId}"
private const val ROUTE_COMPARE = "compare"
private const val ROUTE_WRITE_REVIEW = "write_review?schoolId={schoolId}"

private data class TopNavItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TOP_NAV_ITEMS = listOf(
  TopNavItem(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
  TopNavItem(ROUTE_SCHOOLS, "Schools", Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance, "nav_schools"),
  TopNavItem(ROUTE_JOBS, "Jobs", Icons.Filled.Work, Icons.Outlined.WorkOutline, "nav_jobs"),
  TopNavItem(ROUTE_COMMUNITY, "Community", Icons.Filled.Forum, Icons.Outlined.Forum, "nav_community"),
  TopNavItem(ROUTE_HUB, "Hub", Icons.Filled.Person, Icons.Outlined.Person, "nav_hub"),
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    val deepLinkRoute = resolveDeepLinkRoute(intent?.data)
    setContent {
      SchoolScopeTheme {
        SchoolScopeRoot(initialDeepLinkRoute = deepLinkRoute)
      }
    }
  }
}

private fun resolveDeepLinkRoute(uri: Uri?): String? {
  if (uri == null) return null
  val path = uri.path.orEmpty()
  return when {
    path.startsWith("/schools") -> {
      val id = uri.getQueryParameter("id") ?: uri.lastPathSegment
      if (!id.isNullOrBlank() && id != "schools") "school/$id" else ROUTE_SCHOOLS
    }
    path.startsWith("/salaries") -> ROUTE_SALARIES
    path.startsWith("/jobs") -> ROUTE_JOBS
    else -> null
  }
}

@Composable
private fun SchoolScopeRoot(initialDeepLinkRoute: String?) {
  val auth = remember { Firebase.auth }
  var currentUser by remember { mutableStateOf(auth.currentUser) }

  DisposableEffect(auth) {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
      currentUser = firebaseAuth.currentUser
    }
    auth.addAuthStateListener(listener)
    onDispose { auth.removeAuthStateListener(listener) }
  }

  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
  } else {
    key(user.uid) {
      AuthenticatedAppShell(
        user = user,
        initialDeepLinkRoute = initialDeepLinkRoute,
        onSignedOut = { currentUser = null },
      )
    }
  }
}

@Composable
private fun AuthenticatedAppShell(
  user: FirebaseUser,
  initialDeepLinkRoute: String?,
  onSignedOut: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val databaseId = remember(context) {
    context.getString(R.string.firestore_database_id)
  }
  val firestore = remember(databaseId) {
    FirebaseFirestore.getInstance(databaseId)
  }
  val isAdmin = remember(user.uid, user.email, user.isEmailVerified) {
    user.isEmailVerified && user.email.equals("mehta.rakesh417777@gmail.com", ignoreCase = true)
  }

  val viewModel: SchoolScopeViewModel = viewModel(
    key = user.uid,
    factory = viewModelFactory {
      initializer {
        SchoolScopeViewModel(
          repository = SchoolScopeRepository(firestore),
          aiRepository = AiInsightsRepository(),
          currentUserId = user.uid,
          currentUserEmail = user.email.orEmpty(),
          currentUserName = user.displayName?.ifBlank { "Indian Educator" } ?: "Indian Educator",
          isAdmin = isAdmin,
        )
      }
    },
  )

  val schoolsWithMetricsState by viewModel.schoolsWithMetricsState.collectAsStateWithLifecycle()
  val approvedReviewsState by viewModel.approvedReviewsState.collectAsStateWithLifecycle()
  val myReviewsState by viewModel.myReviewsState.collectAsStateWithLifecycle()
  val salariesState by viewModel.salariesState.collectAsStateWithLifecycle()
  val benefitsState by viewModel.benefitsState.collectAsStateWithLifecycle()
  val openJobsState by viewModel.openJobsState.collectAsStateWithLifecycle()
  val employerJobsState by viewModel.employerJobsState.collectAsStateWithLifecycle()
  val myApplicationsState by viewModel.myApplicationsState.collectAsStateWithLifecycle()
  val employerApplicationsState by viewModel.employerApplicationsState.collectAsStateWithLifecycle()
  val interviewsState by viewModel.interviewsState.collectAsStateWithLifecycle()
  val communityPostsState by viewModel.communityPostsState.collectAsStateWithLifecycle()
  val myVerificationsState by viewModel.myVerificationsState.collectAsStateWithLifecycle()
  val savedItemsState by viewModel.savedItemsState.collectAsStateWithLifecycle()
  val followsState by viewModel.followsState.collectAsStateWithLifecycle()
  val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
  val filterState by viewModel.filterState.collectAsStateWithLifecycle()
  val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
  val recentlyViewedIds by viewModel.recentlyViewedSchoolIds.collectAsStateWithLifecycle()
  val comparedIds by viewModel.compareSchoolIds.collectAsStateWithLifecycle()
  val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

  val aiSearchState by viewModel.aiSearchState.collectAsStateWithLifecycle()
  val aiReviewSummaryState by viewModel.aiReviewSummaryState.collectAsStateWithLifecycle()
  val aiSalaryInsightState by viewModel.aiSalaryInsightState.collectAsStateWithLifecycle()
  val aiJobMatchState by viewModel.aiJobMatchState.collectAsStateWithLifecycle()
  val aiResumeCoachState by viewModel.aiResumeCoachState.collectAsStateWithLifecycle()
  val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
  val aiChatLoading by viewModel.aiChatLoading.collectAsStateWithLifecycle()

  val adminAllReviewsState by viewModel.adminAllReviewsState.collectAsStateWithLifecycle()
  val adminVerificationsState by viewModel.adminVerificationsState.collectAsStateWithLifecycle()
  val adminReportsState by viewModel.adminReportsState.collectAsStateWithLifecycle()
  val adminAllUsersState by viewModel.adminAllUsersState.collectAsStateWithLifecycle()
  val adminAuditLogsState by viewModel.adminAuditLogsState.collectAsStateWithLifecycle()

  val savedItems = (savedItemsState as? UiState.Success)?.data.orEmpty()
  val savedSchoolIds = remember(savedItems) { savedItems.filter { it.itemType == "SCHOOL" }.map { it.itemId }.toSet() }
  val savedJobIds = remember(savedItems) { savedItems.filter { it.itemType == "JOB" }.map { it.itemId }.toSet() }
  val savedSearchItems = remember(savedItems) { savedItems.filter { it.itemType == "SEARCH" } }
  val follows = (followsState as? UiState.Success)?.data.orEmpty()
  val followedSchoolIds = remember(follows) { follows.filter { it.followType == "SCHOOL" }.map { it.targetId }.toSet() }

  val schoolsWithMetrics = (schoolsWithMetricsState as? UiState.Success)?.data.orEmpty()
  val schools = remember(schoolsWithMetrics) { schoolsWithMetrics.map { it.school } }
  val approvedReviews = (approvedReviewsState as? UiState.Success)?.data.orEmpty()
  val allSalaries = (salariesState as? UiState.Success)?.data.orEmpty()
  val allBenefits = (benefitsState as? UiState.Success)?.data.orEmpty()
  val openJobs = (openJobsState as? UiState.Success)?.data.orEmpty()
  val interviews = (interviewsState as? UiState.Success)?.data.orEmpty()

  var showAddSchoolSheet by remember { mutableStateOf(false) }
  var applyingJobFromDetail by remember { mutableStateOf<JobListing?>(null) }

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(bannerMessage) {
    val msg = bannerMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearBanner()
    }
  }

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route
  val isTopLevelRoute = TOP_NAV_ITEMS.any { it.route == currentRoute }

  LaunchedEffect(initialDeepLinkRoute) {
    if (!initialDeepLinkRoute.isNullOrBlank()) {
      navController.navigate(initialDeepLinkRoute)
    }
  }

  fun navigateToTopTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavRail && isTopLevelRoute) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier.fillMaxHeight(),
        ) {
          TOP_NAV_ITEMS.forEach { item ->
            val selected = currentRoute == item.route
            NavigationRailItem(
              selected = selected,
              onClick = { navigateToTopTab(item.route) },
              icon = {
                Icon(
                  imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = item.label,
                )
              },
              label = { Text(item.label) },
              modifier = Modifier.testTag(item.testTag),
            )
          }
        }
      }

      Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!useNavRail && isTopLevelRoute) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              windowInsets = WindowInsets.navigationBars,
            ) {
              TOP_NAV_ITEMS.forEach { item ->
                val selected = currentRoute == item.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateToTopTab(item.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = item.label,
                    )
                  },
                  label = { Text(item.label) },
                  modifier = Modifier.testTag(item.testTag),
                )
              }
            }
          }
        },
        modifier = Modifier.weight(1f),
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
          ) {
            composable(ROUTE_HOME) {
              HomeScreen(
                schoolsState = schoolsWithMetricsState,
                reviewsState = approvedReviewsState,
                salariesState = salariesState,
                jobsState = openJobsState,
                userProfile = userProfile,
                isAdmin = isAdmin,
                savedIds = savedSchoolIds,
                comparedIds = comparedIds,
                onSearchSubmit = { query ->
                  viewModel.recordSearchQuery(query)
                  viewModel.updateFilter { it.copy(query = query) }
                  navigateToTopTab(ROUTE_SCHOOLS)
                },
                onAiSearchSubmit = { query ->
                  viewModel.runAiNaturalSearch(query)
                  navigateToTopTab(ROUTE_SCHOOLS)
                },
                onCitySelected = { city ->
                  viewModel.updateFilter { it.copy(query = city) }
                  navigateToTopTab(ROUTE_SCHOOLS)
                },
                onStateSelected = { state ->
                  viewModel.updateFilter { it.copy(state = state) }
                  navigateToTopTab(ROUTE_SCHOOLS)
                },
                onBoardSelected = { board ->
                  viewModel.updateFilter { it.copy(board = board) }
                  navigateToTopTab(ROUTE_SCHOOLS)
                },
                onDesignationSelected = { _ -> navigateToTopTab(ROUTE_JOBS) },
                onWriteReview = { navController.navigate("write_review") },
                onFindJobs = { navigateToTopTab(ROUTE_JOBS) },
                onOpenSalaries = { navController.navigate(ROUTE_SALARIES) },
                onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                onOpenMap = { navController.navigate(ROUTE_MAP) },
                onOpenAiAssistant = { navController.navigate(ROUTE_AI_ASSISTANT) },
                onOpenSchool = { id -> navController.navigate("school/$id") },
                onToggleSaveSchool = { s ->
                  viewModel.toggleSaveItem(
                    itemId = s.school.id,
                    itemType = "SCHOOL",
                    title = s.school.name,
                    subtitle = "${s.school.city} • ${s.school.board}",
                    currentlySaved = savedSchoolIds.contains(s.school.id),
                  )
                },
                onToggleCompareSchool = viewModel::toggleCompareSchool,
                onImportStarterSchools = viewModel::importStarterSchools,
                onAddSchool = { showAddSchoolSheet = true },
              )
            }

            composable(ROUTE_SCHOOLS) {
              SchoolsScreen(
                schoolsState = schoolsWithMetricsState,
                benefits = allBenefits,
                filterState = filterState,
                recentSearches = recentSearches,
                savedSearchItems = savedSearchItems,
                aiSearchState = aiSearchState,
                savedIds = savedSchoolIds,
                comparedIds = comparedIds,
                onUpdateFilter = viewModel::updateFilter,
                onRecordSearch = viewModel::recordSearchQuery,
                onSaveSearch = { query ->
                  viewModel.toggleSaveItem(
                    itemId = "search_${query.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
                    itemType = "SEARCH",
                    title = query.trim(),
                    subtitle = "Saved directory search",
                    currentlySaved = false,
                  )
                },
                onResetFilters = viewModel::resetFilters,
                onAiSearch = viewModel::runAiNaturalSearch,
                onOpenSchool = { id -> navController.navigate("school/$id") },
                onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                onOpenMap = { navController.navigate(ROUTE_MAP) },
                onToggleSave = { s ->
                  viewModel.toggleSaveItem(
                    itemId = s.school.id,
                    itemType = "SCHOOL",
                    title = s.school.name,
                    subtitle = "${s.school.city} • ${s.school.board}",
                    currentlySaved = savedSchoolIds.contains(s.school.id),
                  )
                },
                onToggleCompare = viewModel::toggleCompareSchool,
                onAddSchool = { school -> viewModel.addSchool(school) },
                onImportStarterSchools = viewModel::importStarterSchools,
              )
            }

            composable(ROUTE_SALARIES) {
              SalariesScreen(
                salariesState = salariesState,
                schools = schools,
                benefits = allBenefits,
                aiSalaryState = aiSalaryInsightState,
                onGenerateAiSalaryInsights = viewModel::generateSalaryInsights,
                onSubmitSalary = { sal, done -> viewModel.submitSalary(sal, onSuccess = done) },
                onGoToSchools = { navigateToTopTab(ROUTE_SCHOOLS) },
              )
            }

            composable(ROUTE_JOBS) {
              JobsAndInterviewsScreen(
                jobsState = openJobsState,
                applicationsState = myApplicationsState,
                interviewsState = interviewsState,
                schoolsWithMetrics = schoolsWithMetrics,
                userProfile = userProfile,
                follows = follows,
                savedJobIds = savedJobIds,
                defaultApplicantName = user.displayName.orEmpty(),
                defaultApplicantEmail = user.email.orEmpty(),
                aiJobMatchState = aiJobMatchState,
                aiResumeCoachState = aiResumeCoachState,
                onGenerateJobMatch = viewModel::generateJobRecommendations,
                onGenerateResumeCoach = viewModel::generateResumeCoachFeedback,
                onSaveCareerProfile = { role, city, st, qual, skills, exp, prefLoc, minSal, fileName, resSum, alerts ->
                  viewModel.updateCareerAndPrivacySettings(
                    designation = role,
                    city = city,
                    state = st,
                    qualifications = qual,
                    skillsSummary = skills,
                    experienceYears = exp,
                    preferredLocations = prefLoc,
                    preferredMinSalaryInr = minSal,
                    resumeFileName = fileName,
                    resumeSummary = resSum,
                    emailNotificationsEnabled = alerts,
                  )
                },
                onToggleFollowCategory = viewModel::toggleFollowItem,
                onToggleSaveJob = { job ->
                  viewModel.toggleSaveItem(
                    itemId = job.id,
                    itemType = "JOB",
                    title = job.title,
                    subtitle = "${job.schoolName} • ${job.city}",
                    currentlySaved = savedJobIds.contains(job.id),
                  )
                },
                onApplyToJob = viewModel::applyToJob,
                onSubmitInterview = viewModel::submitInterview,
                onOpenSchool = { id -> navController.navigate("school/$id") },
                onOpenEmployerHub = { navigateToTopTab(ROUTE_HUB) },
              )
            }

            composable(ROUTE_COMMUNITY) {
              CommunityScreen(
                postsState = communityPostsState,
                onObserveReplies = viewModel::observeCommunityReplies,
                onCreatePost = viewModel::createCommunityPost,
                onUpvotePost = viewModel::upvoteCommunityPost,
                onAddReply = viewModel::addCommunityReply,
                onReportPost = viewModel::reportCommunityPost,
              )
            }

            composable(ROUTE_HUB) {
              AccountHubScreen(
                userName = user.displayName?.ifBlank { "Indian Educator" } ?: "Indian Educator",
                userEmail = user.email.orEmpty(),
                userProfile = userProfile,
                isAdmin = isAdmin,
                currentUserId = user.uid,
                schoolsWithMetrics = schoolsWithMetrics,
                approvedReviews = approvedReviews,
                openJobs = openJobs,
                recentlyViewedIds = recentlyViewedIds,
                followsState = followsState,
                savedItemsState = savedItemsState,
                myReviewsState = myReviewsState,
                employerJobsState = employerJobsState,
                employerAppsState = employerApplicationsState,
                myVerificationsState = myVerificationsState,
                adminAllReviewsState = adminAllReviewsState,
                adminVerificationsState = adminVerificationsState,
                adminReportsState = adminReportsState,
                adminAllUsersState = adminAllUsersState,
                adminAuditLogsState = adminAuditLogsState,
                comparedCount = comparedIds.size,
                onSwitchAccountMode = { mode -> viewModel.updateAccountMode(mode) },
                onToggleEmailNotifications = { enabled ->
                  val p = userProfile
                  viewModel.updateCareerAndPrivacySettings(
                    designation = p?.designation.orEmpty(),
                    city = p?.city.orEmpty(),
                    state = p?.state.orEmpty(),
                    qualifications = p?.qualifications.orEmpty(),
                    skillsSummary = p?.skillsSummary.orEmpty(),
                    experienceYears = p?.experienceYears ?: 0L,
                    preferredLocations = p?.preferredLocations.orEmpty(),
                    preferredMinSalaryInr = p?.preferredMinSalaryInr ?: 0L,
                    resumeFileName = p?.resumeFileName.orEmpty(),
                    resumeSummary = p?.resumeSummary.orEmpty(),
                    emailNotificationsEnabled = enabled,
                  )
                },
                onToggleUnfollow = { follow ->
                  viewModel.toggleFollowItem(follow.targetId, follow.followType, follow.label, currentlyFollowed = true)
                },
                onWriteReview = { navController.navigate("write_review") },
                onEditMyReview = viewModel::updateMyReviewWithHistory,
                onOpenCompare = { navController.navigate(ROUTE_COMPARE) },
                onOpenSalaries = { navController.navigate(ROUTE_SALARIES) },
                onOpenMap = { navController.navigate(ROUTE_MAP) },
                onOpenAiAssistant = { navController.navigate(ROUTE_AI_ASSISTANT) },
                onOpenSchool = { id -> navController.navigate("school/$id") },
                onPostJob = viewModel::postJob,
                onToggleJobStatus = viewModel::toggleJobStatus,
                onUpdateApplicationStatus = viewModel::updateApplicationStatus,
                onPostManagementReply = viewModel::postManagementReply,
                onModerateReview = viewModel::moderateReview,
                onResolveVerification = viewModel::resolveVerification,
                onImportStarterSchools = viewModel::importStarterSchools,
                onSignOut = {
                  signOutUser(
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = onSignedOut,
                  )
                },
              )
            }

            composable(ROUTE_MAP) {
              SchoolMapScreen(
                schoolsWithMetrics = schoolsWithMetrics,
                onOpenSchool = { id -> navController.navigate("school/$id") },
                onShowMessage = viewModel::showMessage,
                onBack = { navController.popBackStack() },
              )
            }

            composable(ROUTE_AI_ASSISTANT) {
              SchoolScopeAiScreen(
                messages = aiChatMessages,
                isLoading = aiChatLoading,
                schoolsCount = schools.size,
                reviewsCount = approvedReviews.size,
                salariesCount = allSalaries.size,
                onSendQuestion = viewModel::askSchoolScopeAi,
                onBack = { navController.popBackStack() },
              )
            }

            composable(
              route = ROUTE_SCHOOL_DETAIL,
              arguments = listOf(navArgument("schoolId") { type = NavType.StringType }),
            ) { entry ->
              val schoolId = entry.arguments?.getString("schoolId").orEmpty()
              val item = schoolsWithMetrics.firstOrNull { it.school.id == schoolId }
              SchoolDetailScreen(
                item = item,
                allReviews = approvedReviews,
                allSalaries = allSalaries,
                allBenefits = allBenefits,
                allJobs = openJobs,
                allInterviews = interviews,
                currentUserId = user.uid,
                isSaved = savedSchoolIds.contains(schoolId),
                isFollowed = followedSchoolIds.contains(schoolId),
                isCompared = comparedIds.contains(schoolId),
                aiSummaryState = aiReviewSummaryState,
                onClearAiSummary = viewModel::clearSchoolReviewSummary,
                onGenerateAiSummary = viewModel::generateSchoolReviewSummary,
                onRecordView = viewModel::recordSchoolView,
                onBack = { navController.popBackStack() },
                onToggleSave = {
                  item?.let {
                    viewModel.toggleSaveItem(
                      itemId = it.school.id,
                      itemType = "SCHOOL",
                      title = it.school.name,
                      subtitle = "${it.school.city} • ${it.school.board}",
                      currentlySaved = savedSchoolIds.contains(it.school.id),
                    )
                  }
                },
                onToggleFollow = {
                  item?.let {
                    viewModel.toggleFollowItem(
                      targetId = it.school.id,
                      followType = "SCHOOL",
                      label = it.school.name,
                      currentlyFollowed = followedSchoolIds.contains(it.school.id),
                    )
                  }
                },
                onToggleCompare = { viewModel.toggleCompareSchool(schoolId) },
                onWriteReview = { id -> navController.navigate("write_review?schoolId=$id") },
                onMarkHelpful = viewModel::markHelpful,
                onReportReview = viewModel::reportReview,
                onPostManagementReply = viewModel::postManagementReply,
                onObserveEditHistory = viewModel::observeEditHistory,
                onEditMyReview = viewModel::updateMyReviewWithHistory,
                onSubmitBenefit = viewModel::submitBenefit,
                onSubmitVerification = { ver -> viewModel.submitVerification(ver) {} },
                onApplyJob = { job -> applyingJobFromDetail = job },
                onShowMessage = viewModel::showMessage,
              )
            }

            composable(ROUTE_COMPARE) {
              val comparedSchools = schoolsWithMetrics.filter { comparedIds.contains(it.school.id) }
              CompareSchoolsScreen(
                comparedSchools = comparedSchools,
                allSalaries = allSalaries,
                allBenefits = allBenefits,
                onRemoveSchool = viewModel::toggleCompareSchool,
                onSaveComparison = viewModel::saveComparison,
                onOpenSchool = { id -> navController.navigate("school/$id") },
                onBrowseSchools = {
                  navController.popBackStack()
                  navigateToTopTab(ROUTE_SCHOOLS)
                },
                onBack = { navController.popBackStack() },
              )
            }

            composable(
              route = ROUTE_WRITE_REVIEW,
              arguments = listOf(
                navArgument("schoolId") {
                  type = NavType.StringType
                  nullable = true
                  defaultValue = null
                },
              ),
            ) { entry ->
              val preselectedSchoolId = entry.arguments?.getString("schoolId")
              WriteReviewScreen(
                schools = schools,
                preselectedSchoolId = preselectedSchoolId,
                onSubmitReview = { review ->
                  viewModel.submitReview(review) {
                    navController.popBackStack()
                  }
                },
                onAddSchoolFirst = { showAddSchoolSheet = true },
                onBack = { navController.popBackStack() },
              )
            }
          }
        }
      }
    }
  }

  if (showAddSchoolSheet) {
    AddSchoolSheet(
      onDismiss = { showAddSchoolSheet = false },
      onSubmit = { school ->
        viewModel.addSchool(school) {
          showAddSchoolSheet = false
        }
      },
    )
  }

  applyingJobFromDetail?.let { job ->
    ApplyToJobSheet(
      job = job,
      defaultName = user.displayName.orEmpty(),
      defaultEmail = user.email.orEmpty(),
      defaultRole = userProfile?.designation?.ifBlank { job.designation } ?: job.designation,
      defaultExp = (userProfile?.experienceYears ?: job.minExperienceYears).toString(),
      defaultResume = userProfile?.resumeSummary.orEmpty(),
      onDismiss = { applyingJobFromDetail = null },
      onSubmit = { name, email, role, exp, resume, note ->
        viewModel.applyToJob(job, name, email, role, exp, resume, note) {
          applyingJobFromDetail = null
        }
      },
    )
  }
}
