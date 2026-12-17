package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AiTaskState
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.InterviewExperience
import com.example.data.model.JobListing
import com.example.data.model.ReviewEditHistory
import com.example.data.model.SalaryReport
import com.example.data.model.School
import com.example.data.model.SchoolBenefit
import com.example.data.model.SchoolReview
import com.example.data.model.SchoolVerification
import com.example.data.model.SchoolWithLiveMetrics
import com.example.ui.components.AiInsightCard
import com.example.ui.components.BoardChip
import com.example.ui.components.CultureIndexGauge
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.FlagsInsightPanel
import com.example.ui.components.RatingDistributionChart
import com.example.ui.components.RatingMetricBar
import com.example.ui.components.RatingPill
import com.example.ui.components.SalaryRangeVisual
import com.example.ui.components.SchoolLogoEmblem
import com.example.ui.components.StarRatingSelector
import com.example.ui.components.VerifiedEmployerBadge
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun SchoolDetailScreen(
  item: SchoolWithLiveMetrics?,
  allReviews: List<SchoolReview>,
  allSalaries: List<SalaryReport>,
  allBenefits: List<SchoolBenefit>,
  allJobs: List<JobListing>,
  allInterviews: List<InterviewExperience>,
  currentUserId: String,
  isSaved: Boolean,
  isFollowed: Boolean,
  isCompared: Boolean,
  aiSummaryState: AiTaskState,
  onClearAiSummary: () -> Unit,
  onGenerateAiSummary: (School, List<SchoolReview>) -> Unit,
  onRecordView: (String) -> Unit,
  onBack: () -> Unit,
  onToggleSave: () -> Unit,
  onToggleFollow: () -> Unit,
  onToggleCompare: () -> Unit,
  onWriteReview: (String) -> Unit,
  onMarkHelpful: (String) -> Unit,
  onReportReview: (String, String, String) -> Unit,
  onPostManagementReply: (String, String) -> Unit,
  onObserveEditHistory: (String) -> Flow<List<ReviewEditHistory>>,
  onEditMyReview: (SchoolReview, String, Long, Long, Long, Long, Long, Long, Long, String, String, String, Boolean, String, () -> Unit) -> Unit,
  onSubmitBenefit: (SchoolBenefit, () -> Unit) -> Unit,
  onSubmitVerification: (SchoolVerification) -> Unit,
  onApplyJob: (JobListing) -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current

  if (item == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text("School Profile") },
          navigationIcon = {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
        )
      },
    ) { padding ->
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        Text("School not found.")
      }
    }
    return
  }

  val school = item.school
  LaunchedEffect(school.id) {
    onClearAiSummary()
    onRecordView(school.id)
  }

  val schoolReviews = remember(allReviews, school.id) { allReviews.filter { it.schoolId == school.id } }
  val employeeReviews = remember(schoolReviews) { schoolReviews.filter { it.employeeReview } }
  val parentReviews = remember(schoolReviews) { schoolReviews.filter { !it.employeeReview } }
  val schoolSalaries = remember(allSalaries, school.id) { allSalaries.filter { it.schoolId == school.id } }
  val schoolBenefits = remember(allBenefits, school.id) { allBenefits.filter { it.schoolId == school.id } }
  val schoolJobs = remember(allJobs, school.id) { allJobs.filter { it.schoolId == school.id } }
  val schoolInterviews = remember(allInterviews, school.id) { allInterviews.filter { it.schoolId == school.id } }

  var selectedTab by remember { mutableIntStateOf(0) }
  var reviewFilterEmployee by remember { mutableStateOf(true) }
  var reportingReview by remember { mutableStateOf<SchoolReview?>(null) }
  var replyingReview by remember { mutableStateOf<SchoolReview?>(null) }
  var editingReview by remember { mutableStateOf<SchoolReview?>(null) }
  var historyReviewId by remember { mutableStateOf<String?>(null) }
  var showClaimDialog by remember { mutableStateOf(false) }
  var showAddBenefitDialog by remember { mutableStateOf(false) }

  val isClaimedEmployer = school.claimedByUid == currentUserId && school.verified

  val tabs = listOf(
    "Overview",
    "Reviews (${schoolReviews.size})",
    "Salaries (${schoolSalaries.size})",
    "Jobs (${schoolJobs.size})",
    "Interviews (${schoolInterviews.size})",
    "Benefits (${schoolBenefits.size})",
    "Photos",
    "About",
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(school.name, maxLines = 1) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = {
            val link = IndiaDirectoryData.buildSchoolDeepLink(school)
            val intent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(
                Intent.EXTRA_TEXT,
                "Check ${school.name} (${school.city}) employee reviews & salaries on SchoolScope:\n$link",
              )
            }
            context.startActivity(Intent.createChooser(intent, "Share School Profile"))
          }) {
            Icon(Icons.Filled.Share, contentDescription = "Share school profile")
          }
          IconButton(onClick = onToggleSave) {
            Icon(
              imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = if (isSaved) "Unsave school" else "Save school",
            )
          }
          IconButton(onClick = onToggleCompare) {
            Icon(
              imageVector = Icons.Filled.CompareArrows,
              contentDescription = "Compare school",
              tint = if (isCompared) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 880.dp)
          .align(Alignment.TopCenter),
      ) {
        // Rich Editorial School Header
        item {
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column {
              Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                Image(
                  painter = painterResource(id = R.drawable.img_school_cover),
                  contentDescription = "${school.name} campus cover",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC0B1F3B)))),
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
                ) {
                  SchoolLogoEmblem(initials = school.logoInitials)
                  Column {
                    Text(school.name, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                      "${school.city}, ${school.district}, ${school.state} • ${school.pinCode}",
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFFE2E8F0),
                    )
                  }
                }
              }

              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  RatingPill(rating = item.overallRating, reviewCount = item.employeeReviewCount)
                  BoardChip(school.board)
                  BoardChip(school.schoolType)
                  if (school.verified) VerifiedEmployerBadge()
                  if (item.cultureIndex.hasSufficientData) {
                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                      Text(
                        text = "Culture Index ${item.cultureIndex.score}/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                  }
                }

                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = { onWriteReview(school.id) },
                    modifier = Modifier.testTag("school_write_review_button"),
                  ) {
                    Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Write Review")
                  }
                  FilledTonalButton(
                    onClick = onToggleFollow,
                    modifier = Modifier.testTag("school_follow_button"),
                  ) {
                    Icon(
                      imageVector = if (isFollowed) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                      contentDescription = null,
                      modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (isFollowed) "Following" else "Follow School")
                  }
                  OutlinedButton(onClick = onToggleCompare) {
                    Text(if (isCompared) "Compared" else "Compare")
                  }
                  if (!school.verified) {
                    OutlinedButton(onClick = { showClaimDialog = true }) {
                      Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Claim")
                    }
                  }
                }
              }
            }
          }
        }

        // Sticky 8-Tab Navigation Bar
        stickyHeader {
          Surface(color = MaterialTheme.colorScheme.background) {
            ScrollableTabRow(
              selectedTabIndex = selectedTab,
              edgePadding = 0.dp,
              containerColor = MaterialTheme.colorScheme.surface,
            ) {
              tabs.forEachIndexed { index, title ->
                Tab(
                  selected = selectedTab == index,
                  onClick = { selectedTab = index },
                  text = { Text(title, maxLines = 1) },
                )
              }
            }
          }
        }

        when (selectedTab) {
          // 1. OVERVIEW
          0 -> {
            item {
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text("Employee Workplace Ratings", style = MaterialTheme.typography.titleMedium)
                    if (item.employeeReviewCount > 0) {
                      Text(
                        "${item.recommendPercent}% recommend",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                      )
                    }
                  }
                  RatingMetricBar("Work-Life Balance", item.workLifeRating)
                  RatingMetricBar("Salary & Benefits", item.salaryRating)
                  RatingMetricBar("School Management", item.managementRating)
                  RatingMetricBar("Career Growth", item.careerGrowthRating)
                  RatingMetricBar("Job Security", item.jobSecurityRating)
                  RatingMetricBar("Infrastructure & Environment", item.infrastructureRating)
                }
              }
            }

            item { CultureIndexGauge(cultureIndex = item.cultureIndex) }

            item { RatingDistributionChart(reviews = employeeReviews) }

            item {
              FlagsInsightPanel(
                greenFlags = item.greenFlags,
                redFlags = item.redFlags,
                sampleCount = item.employeeReviewCount,
              )
            }

            item {
              AiInsightCard(
                title = "SchoolScope AI Workplace Summary",
                state = aiSummaryState,
                actionLabel = if (employeeReviews.isEmpty()) "Waiting for first review" else "Analyze ${employeeReviews.size} Employee Reviews",
                onGenerate = { onGenerateAiSummary(school, employeeReviews) },
              )
            }
          }

          // 2. REVIEWS (Separated Employee & Parent + Edit + History)
          1 -> {
            item {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = reviewFilterEmployee,
                  onClick = { reviewFilterEmployee = true },
                  label = { Text("Employees (${employeeReviews.size})") },
                )
                FilterChip(
                  selected = !reviewFilterEmployee,
                  onClick = { reviewFilterEmployee = false },
                  label = { Text("Parents (${parentReviews.size})") },
                )
              }
            }
            if (!reviewFilterEmployee) {
              item {
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                  shape = MaterialTheme.shapes.small,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    "Parent reviews are displayed separately from employee ratings so educators get an unfiltered view of workplace culture.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp),
                  )
                }
              }
            }

            val visibleReviews = if (reviewFilterEmployee) employeeReviews else parentReviews
            if (visibleReviews.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = if (reviewFilterEmployee) "No anonymous staff reviews yet" else "No parent reviews yet",
                  subtitle = "Share honest feedback anonymously without revealing your name, email, or phone.",
                  actionLabel = "Write Review",
                  onAction = { onWriteReview(school.id) },
                )
              }
            } else {
              items(visibleReviews, key = { it.id }) { review ->
                ReviewItemCard(
                  review = review,
                  isAuthor = review.authorUid == currentUserId,
                  canReplyAsEmployer = isClaimedEmployer,
                  onHelpful = { onMarkHelpful(review.id) },
                  onReport = { reportingReview = review },
                  onReply = { replyingReview = review },
                  onEdit = { editingReview = review },
                  onViewHistory = { historyReviewId = review.id },
                )
              }
            }
          }

          // 3. SALARIES
          2 -> {
            if (schoolSalaries.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = "No salary reports for ${school.name} yet",
                  subtitle = "Visit the Salary Explorer to submit an anonymous INR salary entry for this school.",
                )
              }
            } else {
              item {
                val sorted = schoolSalaries.map { it.monthlySalaryInr }.sorted()
                Card(
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Reported Monthly Compensation (${schoolSalaries.size} entries)", style = MaterialTheme.typography.titleMedium)
                    SalaryRangeVisual(
                      minInr = sorted.first(),
                      medianInr = sorted[sorted.size / 2],
                      maxInr = sorted.last(),
                    )
                  }
                }
              }
              items(schoolSalaries, key = { it.id }) { sal ->
                SalaryRecordCard(sal)
              }
            }
          }

          // 4. JOBS
          3 -> {
            if (schoolJobs.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = "No active vacancies listed",
                  subtitle = "Verified school employers can publish teaching & staff openings from the Employer Management Centre.",
                )
              }
            } else {
              items(schoolJobs, key = { it.id }) { job ->
                Card(
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(job.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                      "${job.designation} • ${job.employmentType} • ${IndiaDirectoryData.formatInr(job.minSalaryInr)}–${IndiaDirectoryData.formatInr(job.maxSalaryInr)}/mo",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(job.description, style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { onApplyJob(job) }) { Text("Apply Now") }
                  }
                }
              }
            }
          }

          // 5. INTERVIEWS
          4 -> {
            if (schoolInterviews.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = "No interview experiences shared yet",
                  subtitle = "Candidates can share demo class topics, rounds, and interview outcomes from the Jobs hub.",
                )
              }
            } else {
              items(schoolInterviews, key = { it.id }) { iv ->
                Card(
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${iv.designation} • ${iv.difficulty} • ${iv.roundsCount} rounds", style = MaterialTheme.typography.titleSmall)
                    Text("Outcome: ${iv.outcome} (${iv.overallExperience})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(iv.processSummary, style = MaterialTheme.typography.bodySmall)
                    Text("Questions: ${iv.questionsAsked}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            }
          }

          // 6. BENEFITS (Employer-Confirmed vs Employee-Reported across 13 Indian categories)
          5 -> {
            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Staff Benefits & Perks", style = MaterialTheme.typography.titleMedium)
                  Text(
                    "Distinguishes verified employer-confirmed perks from anonymous staff reports.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                FilledTonalButton(onClick = { showAddBenefitDialog = true }) {
                  Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Report")
                }
              }
            }
            if (schoolBenefits.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = "No benefits reported yet",
                  subtitle = "Report PF, Gratuity, Paid Leaves, Fee Concessions, Medical Insurance, or Housing perks.",
                  actionLabel = "Report a Benefit",
                  onAction = { showAddBenefitDialog = true },
                )
              }
            } else {
              val confirmed = schoolBenefits.filter { it.employerConfirmed }
              val reported = schoolBenefits.filter { !it.employerConfirmed }
              if (confirmed.isNotEmpty()) {
                item { Text("Employer-Confirmed Benefits (${confirmed.size})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary) }
                items(confirmed, key = { it.id }) { b -> BenefitItemCard(b) }
              }
              if (reported.isNotEmpty()) {
                item { Text("Employee-Reported Benefits (${reported.size})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
                items(reported, key = { it.id }) { b -> BenefitItemCard(b) }
              }
            }
          }

          // 7. PHOTOS (Campus Showcase)
          6 -> {
            item {
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  Text("Campus & Institutional Gallery", style = MaterialTheme.typography.titleMedium)
                  Image(
                    painter = painterResource(id = R.drawable.img_school_cover),
                    contentDescription = "${school.name} exterior campus",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp)),
                  )
                  Image(
                    painter = painterResource(id = R.drawable.img_hero_campus),
                    contentDescription = "${school.name} courtyard view",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(10.dp)),
                  )
                  Text(
                    "Verified school administrators can customize official campus details after verification approval.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          // 8. ABOUT (Full Address, Contact, Native Open in Maps)
          7 -> {
            item {
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Text("About ${school.name}", style = MaterialTheme.typography.titleMedium)
                  Text("Affiliation Board: ${school.board}", style = MaterialTheme.typography.bodyMedium)
                  Text("Institution Type: ${school.schoolType}", style = MaterialTheme.typography.bodyMedium)
                  Text("Classes Offered: ${school.classesOffered}", style = MaterialTheme.typography.bodyMedium)
                  Text("Established: ${school.establishedYear}", style = MaterialTheme.typography.bodyMedium)
                  HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                  Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                      "${school.address}, ${school.city}, ${school.district}, ${school.state} - ${school.pinCode}",
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  }
                  if (school.website.isNotBlank() || school.contactEmail.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                      Text(
                        listOf(school.website, school.contactEmail).filter { it.isNotBlank() }.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                  OutlinedButton(
                    onClick = {
                      val q = Uri.encode("${school.name}, ${school.address}, ${school.city} ${school.pinCode}, India")
                      val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$q"))
                      try {
                        context.startActivity(intent)
                      } catch (_: ActivityNotFoundException) {
                        onShowMessage("No maps application found on device.")
                      }
                    },
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open Campus Location in Maps")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  reportingReview?.let { rev ->
    var reason by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { reportingReview = null },
      title = { Text("Report Review") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            "Report only defamatory, abusive, fraudulent, or PII-leaking reviews. Honest negative feedback cannot be removed.",
            style = MaterialTheme.typography.bodySmall,
          )
          OutlinedTextField(
            value = reason,
            onValueChange = { reason = it },
            label = { Text("Reason (min 5 characters)") },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(onClick = {
          if (reason.trim().length >= 5) {
            onReportReview(rev.id, rev.schoolId, reason)
            reportingReview = null
          }
        }) { Text("Submit Report") }
      },
      dismissButton = { TextButton(onClick = { reportingReview = null }) { Text("Cancel") } },
    )
  }

  replyingReview?.let { rev ->
    var reply by remember { mutableStateOf(rev.managementReply) }
    AlertDialog(
      onDismissRequest = { replyingReview = null },
      title = { Text("Official School Response") },
      text = {
        OutlinedTextField(
          value = reply,
          onValueChange = { reply = it },
          label = { Text("Public management reply") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(onClick = {
          if (reply.trim().length >= 5) {
            onPostManagementReply(rev.id, reply)
            replyingReview = null
          }
        }) { Text("Post Reply") }
      },
      dismissButton = { TextButton(onClick = { replyingReview = null }) { Text("Cancel") } },
    )
  }

  editingReview?.let { rev ->
    EditReviewDialog(
      review = rev,
      onDismiss = { editingReview = null },
      onSave = { title, overall, wlb, sal, mgmt, career, env, sec, pros, cons, advice, rec, note ->
        onEditMyReview(rev, title, overall, wlb, sal, mgmt, career, env, sec, pros, cons, advice, rec, note) {
          editingReview = null
        }
      },
    )
  }

  historyReviewId?.let { revId ->
    val history by onObserveEditHistory(revId).collectAsStateWithLifecycle(initialValue = emptyList())
    AlertDialog(
      onDismissRequest = { historyReviewId = null },
      title = { Text("Immutable Edit History") },
      text = {
        if (history.isEmpty()) {
          Text("No prior edit snapshots found.", style = MaterialTheme.typography.bodySmall)
        } else {
          Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            history.forEach { entry ->
              Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text("Previous Rating: ${entry.previousOverallRating}/5", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                  if (entry.editNote.isNotBlank()) Text("Note: ${entry.editNote}", style = MaterialTheme.typography.labelSmall)
                  Text("Pros: ${entry.previousPros}", style = MaterialTheme.typography.bodySmall)
                  Text("Cons: ${entry.previousCons}", style = MaterialTheme.typography.bodySmall)
                }
              }
            }
          }
        }
      },
      confirmButton = { TextButton(onClick = { historyReviewId = null }) { Text("Close") } },
    )
  }

  if (showAddBenefitDialog) {
    AddBenefitDialog(
      school = school,
      isEmployer = isClaimedEmployer,
      onDismiss = { showAddBenefitDialog = false },
      onSubmit = { benefit ->
        onSubmitBenefit(benefit) { showAddBenefitDialog = false }
      },
    )
  }

  if (showClaimDialog) {
    ClaimSchoolDialog(
      school = school,
      onDismiss = { showClaimDialog = false },
      onSubmit = { verification ->
        onSubmitVerification(verification)
        showClaimDialog = false
      },
    )
  }
}

@Composable
private fun BenefitItemCard(benefit: SchoolBenefit) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(benefit.category, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = if (benefit.employerConfirmed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          ) {
            if (benefit.employerConfirmed) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(13.dp))
            }
            Text(
              text = if (benefit.employerConfirmed) "Employer Confirmed" else "Employee Reported",
              style = MaterialTheme.typography.labelSmall,
              color = if (benefit.employerConfirmed) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Text(benefit.details, style = MaterialTheme.typography.bodySmall)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBenefitDialog(
  school: School,
  isEmployer: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (SchoolBenefit) -> Unit,
) {
  var category by remember { mutableStateOf(IndiaDirectoryData.benefitCategories.first()) }
  var catExpanded by remember { mutableStateOf(false) }
  var details by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (isEmployer) "Confirm Official School Benefit" else "Report Staff Benefit Anonymously") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
          OutlinedTextField(
            value = category,
            onValueChange = {},
            readOnly = true,
            label = { Text("Benefit Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
          )
          ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
            IndiaDirectoryData.benefitCategories.forEach { cat ->
              DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; catExpanded = false })
            }
          }
        }
        OutlinedTextField(
          value = details,
          onValueChange = { details = it },
          label = { Text("Details (e.g., 12% EPF, 50% ward fee waiver)") },
          minLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
        if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }
    },
    confirmButton = {
      Button(onClick = {
        if (details.trim().length < 5) {
          error = "Enter at least 5 characters."
        } else {
          onSubmit(
            SchoolBenefit(
              schoolId = school.id,
              schoolName = school.name,
              category = category,
              details = details.trim(),
              employerConfirmed = isEmployer,
            ),
          )
        }
      }) { Text("Save Benefit") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun ReviewItemCard(
  review: SchoolReview,
  isAuthor: Boolean,
  canReplyAsEmployer: Boolean,
  onHelpful: () -> Unit,
  onReport: () -> Unit,
  onReply: () -> Unit,
  onEdit: () -> Unit,
  onViewHistory: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          if (review.title.isNotBlank()) {
            Text(review.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          }
          Text(
            text = "${review.designation} • Anonymous" + if (review.edited) " • Edited (${review.editCount}x)" else "",
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = "${review.employeeStatus} • ${review.employmentDuration} • ${review.employmentType}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        RatingPill(rating = review.overallRating.toDouble(), reviewCount = 1)
      }

      Text(
        text = if (review.recommendsSchool) "Recommends this school" else "Does not recommend",
        style = MaterialTheme.typography.labelMedium,
        color = if (review.recommendsSchool) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
      )

      Text("Pros", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
      Text(review.pros, style = MaterialTheme.typography.bodyMedium)

      Text("Cons", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
      Text(review.cons, style = MaterialTheme.typography.bodyMedium)

      if (review.adviceToManagement.isNotBlank()) {
        Text("Advice to Management", style = MaterialTheme.typography.labelLarge)
        Text(review.adviceToManagement, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      if (review.managementReply.isNotBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Official School Management Response", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(review.managementReply, style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(onClick = onHelpful) {
          Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Helpful (${review.helpfulCount})")
        }
        Row {
          if (isAuthor) {
            TextButton(onClick = onEdit) {
              Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Edit")
            }
          }
          if (review.edited) {
            TextButton(onClick = onViewHistory) {
              Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("History")
            }
          }
          if (canReplyAsEmployer) {
            TextButton(onClick = onReply) {
              Icon(Icons.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Reply")
            }
          }
          TextButton(onClick = onReport) {
            Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Report")
          }
        }
      }
    }
  }
}

@Composable
fun EditReviewDialog(
  review: SchoolReview,
  onDismiss: () -> Unit,
  onSave: (String, Long, Long, Long, Long, Long, Long, Long, String, String, String, Boolean, String) -> Unit,
) {
  var title by remember { mutableStateOf(review.title) }
  var overall by remember { mutableIntStateOf(review.overallRating.toInt()) }
  var wlb by remember { mutableIntStateOf(review.workLifeRating.toInt()) }
  var sal by remember { mutableIntStateOf(review.salaryRating.toInt()) }
  var mgmt by remember { mutableIntStateOf(review.managementRating.toInt()) }
  var career by remember { mutableIntStateOf(review.careerGrowthRating.toInt()) }
  var env by remember { mutableIntStateOf(review.workEnvironmentRating.toInt()) }
  var sec by remember { mutableIntStateOf(review.jobSecurityRating.toInt()) }
  var pros by remember { mutableStateOf(review.pros) }
  var cons by remember { mutableStateOf(review.cons) }
  var advice by remember { mutableStateOf(review.adviceToManagement) }
  var rec by remember { mutableStateOf(review.recommendsSchool) }
  var editNote by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Edit Your Anonymous Review") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Previous content is preserved in immutable edit history.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Headline (optional)") }, modifier = Modifier.fillMaxWidth())
        StarRatingSelector("Overall", overall, { overall = it })
        StarRatingSelector("Work-Life", wlb, { wlb = it })
        StarRatingSelector("Salary", sal, { sal = it })
        StarRatingSelector("Management", mgmt, { mgmt = it })
        StarRatingSelector("Growth", career, { career = it })
        StarRatingSelector("Environment", env, { env = it })
        StarRatingSelector("Job Security", sec, { sec = it })
        OutlinedTextField(value = pros, onValueChange = { pros = it }, label = { Text("Pros *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = cons, onValueChange = { cons = it }, label = { Text("Cons *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = advice, onValueChange = { advice = it }, label = { Text("Advice to Management") }, minLines = 2, modifier = Modifier.fillMaxWidth())
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Recommends school", style = MaterialTheme.typography.bodySmall)
          Switch(checked = rec, onCheckedChange = { rec = it })
        }
        OutlinedTextField(value = editNote, onValueChange = { editNote = it }, label = { Text("Reason for edit (optional)") }, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(onClick = {
        if (pros.trim().length >= 5 && cons.trim().length >= 5) {
          onSave(
            title.trim(),
            overall.toLong(),
            wlb.toLong(),
            sal.toLong(),
            mgmt.toLong(),
            career.toLong(),
            env.toLong(),
            sec.toLong(),
            pros.trim(),
            cons.trim(),
            advice.trim(),
            rec,
            editNote.trim(),
          )
        }
      }) { Text("Save Update") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
fun SalaryRecordCard(sal: SalaryReport) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(sal.designation, style = MaterialTheme.typography.titleSmall)
          Text(
            "${sal.schoolName} • ${sal.city}, ${sal.state}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = if (sal.verified) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = if (sal.verified) "Verified Salary" else "Self-Reported",
            style = MaterialTheme.typography.labelSmall,
            color = if (sal.verified) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
      Text(
        text = "${IndiaDirectoryData.formatInr(sal.monthlySalaryInr)} / month • ${IndiaDirectoryData.formatInr(sal.annualCtcInr)} CTC",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = "${sal.experienceYears} yrs exp • ${sal.employmentType}" +
          if (sal.benefits.isNotBlank()) " • ${sal.benefits}" else "",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ClaimSchoolDialog(
  school: School,
  onDismiss: () -> Unit,
  onSubmit: (SchoolVerification) -> Unit,
) {
  var role by remember { mutableStateOf("Principal / HR Director") }
  var officialEmail by remember { mutableStateOf("") }
  var websiteDomain by remember { mutableStateOf(school.website) }
  var docNote by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Claim ${school.name}") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          "Verified school representatives can update official school info, publish jobs, confirm benefits, and post public replies—never edit or delete reviews.",
          style = MaterialTheme.typography.bodySmall,
        )
        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Your Official Role") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = officialEmail, onValueChange = { officialEmail = it }, label = { Text("Official School Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = websiteDomain, onValueChange = { websiteDomain = it }, label = { Text("Official School Website Domain") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = docNote, onValueChange = { docNote = it }, label = { Text("Affiliation / UDISE / Authorization Reference") }, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(onClick = {
        if (officialEmail.contains("@") && docNote.trim().length >= 5) {
          onSubmit(
            SchoolVerification(
              schoolId = school.id,
              schoolName = school.name,
              requesterRole = role.trim(),
              officialEmail = officialEmail.trim(),
              websiteDomain = websiteDomain.trim().ifBlank { "school.edu.in" },
              documentNote = docNote.trim(),
            ),
          )
        }
      }) { Text("Submit Claim") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
