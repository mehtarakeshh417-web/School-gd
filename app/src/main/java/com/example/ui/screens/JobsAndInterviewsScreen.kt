package com.example.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AiTaskState
import com.example.data.model.FollowItem
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.InterviewExperience
import com.example.data.model.JobApplication
import com.example.data.model.JobListing
import com.example.data.model.School
import com.example.data.model.SchoolWithLiveMetrics
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.AiInsightCard
import com.example.ui.components.BoardChip
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.RatingPill
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JobsAndInterviewsScreen(
  jobsState: UiState<List<JobListing>>,
  applicationsState: UiState<List<JobApplication>>,
  interviewsState: UiState<List<InterviewExperience>>,
  schoolsWithMetrics: List<SchoolWithLiveMetrics>,
  userProfile: UserProfile?,
  follows: List<FollowItem>,
  savedJobIds: Set<String>,
  defaultApplicantName: String,
  defaultApplicantEmail: String,
  aiJobMatchState: AiTaskState,
  aiResumeCoachState: AiTaskState,
  onGenerateJobMatch: (List<JobListing>) -> Unit,
  onGenerateResumeCoach: () -> Unit,
  onSaveCareerProfile: (String, String, String, String, String, Long, String, Long, String, String, Boolean) -> Unit,
  onToggleFollowCategory: (String, String, String, Boolean) -> Unit,
  onToggleSaveJob: (JobListing) -> Unit,
  onApplyToJob: (JobListing, String, String, String, Long, String, String, () -> Unit) -> Unit,
  onSubmitInterview: (InterviewExperience, () -> Unit) -> Unit,
  onOpenSchool: (String) -> Unit,
  onOpenEmployerHub: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var jobSearch by remember { mutableStateOf("") }
  var selectedBoard by remember { mutableStateOf("All") }
  var selectedEmpType by remember { mutableStateOf("All") }

  var applyingJob by remember { mutableStateOf<JobListing?>(null) }
  var showInterviewSheet by remember { mutableStateOf(false) }

  val schoolRatings = remember(schoolsWithMetrics) { schoolsWithMetrics.associateBy { it.school.id } }
  val schools = remember(schoolsWithMetrics) { schoolsWithMetrics.map { it.school } }

  val allJobs = (jobsState as? UiState.Success)?.data.orEmpty()
  val filteredJobs = remember(allJobs, jobSearch, selectedBoard, selectedEmpType) {
    val q = jobSearch.trim().lowercase(Locale.ROOT)
    allJobs.filter { j ->
      val matchesQ = q.isBlank() ||
        j.title.lowercase(Locale.ROOT).contains(q) ||
        j.designation.lowercase(Locale.ROOT).contains(q) ||
        j.city.lowercase(Locale.ROOT).contains(q) ||
        j.schoolName.lowercase(Locale.ROOT).contains(q)
      val matchesBoard = selectedBoard == "All" || j.board.equals(selectedBoard, ignoreCase = true)
      val matchesType = selectedEmpType == "All" || j.employmentType.equals(selectedEmpType, ignoreCase = true)
      matchesQ && matchesBoard && matchesType
    }
  }

  val myApps = (applicationsState as? UiState.Success)?.data.orEmpty()
  val interviews = (interviewsState as? UiState.Success)?.data.orEmpty()
  val followedTargets = remember(follows) { follows.map { it.targetId }.toSet() }

  Scaffold(
    floatingActionButton = {
      if (selectedTab == 2) {
        FloatingActionButton(
          onClick = { showInterviewSheet = true },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.testTag("fab_add_interview"),
        ) {
          Icon(Icons.Filled.Add, contentDescription = "Share interview experience")
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 880.dp)
          .align(Alignment.TopCenter),
      ) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 8.dp) {
          Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Jobs (${allJobs.size})") })
          Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Applied (${myApps.size})") })
          Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Interviews (${interviews.size})") })
          Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Career Hub") })
        }

        when (selectedTab) {
          0 -> LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              OutlinedTextField(
                value = jobSearch,
                onValueChange = { jobSearch = it },
                placeholder = { Text("Search designation, subject, city, or school...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              )
            }
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All") + IndiaDirectoryData.boards) { b ->
                  FilterChip(selected = selectedBoard == b, onClick = { selectedBoard = b }, label = { Text(b) })
                }
              }
            }
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All") + IndiaDirectoryData.jobEmploymentTypes) { t ->
                  FilterChip(selected = selectedEmpType == t, onClick = { selectedEmpType = t }, label = { Text(t) })
                }
              }
            }
            if (allJobs.isNotEmpty()) {
              item {
                AiInsightCard(
                  title = "AI Teaching Job Recommendations",
                  state = aiJobMatchState,
                  actionLabel = "Match Jobs to My Profile",
                  onGenerate = { onGenerateJobMatch(allJobs) },
                )
              }
            }

            when (jobsState) {
              UiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                  CircularProgressIndicator()
                }
              }
              is UiState.Error -> item { Text(jobsState.message, color = MaterialTheme.colorScheme.error) }
              is UiState.Success -> {
                if (filteredJobs.isEmpty()) {
                  item {
                    EmptyStateBanner(
                      title = "No open vacancies match",
                      subtitle = "School employers can publish teaching & non-teaching positions from the Employer Management Centre in Hub.",
                      actionLabel = "Go to Employer Centre",
                      onAction = onOpenEmployerHub,
                    )
                  }
                } else {
                  items(filteredJobs, key = { it.id }) { job ->
                    val metrics = schoolRatings[job.schoolId]
                    val alreadyApplied = myApps.any { it.jobId == job.id }
                    JobListingCard(
                      job = job,
                      schoolRating = metrics?.overallRating ?: 0.0,
                      reviewCount = metrics?.employeeReviewCount ?: 0,
                      isSaved = savedJobIds.contains(job.id),
                      alreadyApplied = alreadyApplied,
                      onOpenSchool = { onOpenSchool(job.schoolId) },
                      onToggleSave = { onToggleSaveJob(job) },
                      onApply = { applyingJob = job },
                    )
                  }
                }
              }
            }
          }

          1 -> LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (myApps.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = "No applications yet",
                  subtitle = "Apply to open school roles from the Jobs tab and track shortlist/interview updates here.",
                  actionLabel = "Browse Open Jobs",
                  onAction = { selectedTab = 0 },
                )
              }
            } else {
              items(myApps, key = { it.id }) { app ->
                Card(
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(app.jobTitle, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                      Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                          text = app.status,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                      }
                    }
                    Text(app.schoolName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${app.designation} • ${app.experienceYears} yrs experience", style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
          }

          2 -> LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text("Indian School Interview Prep Guide", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  Text(
                    "Typical Indian school hiring rounds: 1) Written subject screening, 2) 15–20 min live Demo Class with lesson plan, 3) Principal & HOD panel on NEP 2020 pedagogy and classroom management.",
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
              }
            }

            if (interviews.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = "No interview experiences shared yet",
                  subtitle = "Help fellow teachers prepare for demo classes, subject tests, and Principal panels by sharing your anonymous interview story.",
                  actionLabel = "Share Interview Experience",
                  onAction = { showInterviewSheet = true },
                )
              }
            } else {
              items(interviews, key = { it.id }) { iv ->
                Card(
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text(iv.schoolName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                      BoardChip(iv.difficulty)
                    }
                    Text(
                      "${iv.designation} • ${iv.roundsCount} rounds • ${iv.outcome} • ${iv.overallExperience}",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                    Text("Process: ${iv.processSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("Questions: ${iv.questionsAsked}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (iv.salaryDiscussedInr != null && iv.salaryDiscussedInr > 0) {
                      Text(
                        "Salary Discussed: ${IndiaDirectoryData.formatInr(iv.salaryDiscussedInr)}/mo",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }
                }
              }
            }
            item { Spacer(Modifier.height(72.dp)) }
          }

          // 4. TEACHER CAREER HUB (Resume Builder, Zero-Permission PDF Picker, Job Alerts, AI Resume Coach)
          3 -> TeacherCareerHubTab(
            userProfile = userProfile,
            followedTargets = followedTargets,
            aiResumeCoachState = aiResumeCoachState,
            onGenerateResumeCoach = onGenerateResumeCoach,
            onSaveCareerProfile = onSaveCareerProfile,
            onToggleFollowCategory = onToggleFollowCategory,
          )
        }
      }
    }
  }

  applyingJob?.let { job ->
    ApplyToJobSheet(
      job = job,
      defaultName = defaultApplicantName,
      defaultEmail = defaultApplicantEmail,
      defaultRole = userProfile?.designation?.ifBlank { job.designation } ?: job.designation,
      defaultExp = (userProfile?.experienceYears ?: job.minExperienceYears).toString(),
      defaultResume = userProfile?.resumeSummary.orEmpty(),
      onDismiss = { applyingJob = null },
      onSubmit = { name, email, role, exp, resume, note ->
        onApplyToJob(job, name, email, role, exp, resume, note) {
          applyingJob = null
        }
      },
    )
  }

  if (showInterviewSheet) {
    SubmitInterviewSheet(
      schools = schools,
      onDismiss = { showInterviewSheet = false },
      onSubmit = { iv ->
        onSubmitInterview(iv) { showInterviewSheet = false }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun TeacherCareerHubTab(
  userProfile: UserProfile?,
  followedTargets: Set<String>,
  aiResumeCoachState: AiTaskState,
  onGenerateResumeCoach: () -> Unit,
  onSaveCareerProfile: (String, String, String, String, String, Long, String, Long, String, String, Boolean) -> Unit,
  onToggleFollowCategory: (String, String, String, Boolean) -> Unit,
) {
  val context = LocalContext.current
  var designation by remember(userProfile) { mutableStateOf(userProfile?.designation?.ifBlank { "PRT Teacher" } ?: "PRT Teacher") }
  var city by remember(userProfile) { mutableStateOf(userProfile?.city.orEmpty()) }
  var state by remember(userProfile) { mutableStateOf(userProfile?.state?.ifBlank { "Karnataka" } ?: "Karnataka") }
  var qualifications by remember(userProfile) { mutableStateOf(userProfile?.qualifications.orEmpty()) }
  var skills by remember(userProfile) { mutableStateOf(userProfile?.skillsSummary.orEmpty()) }
  var expYears by remember(userProfile) { mutableStateOf((userProfile?.experienceYears ?: 2L).toString()) }
  var preferredCities by remember(userProfile) { mutableStateOf(userProfile?.preferredLocations.orEmpty()) }
  var minSalary by remember(userProfile) { mutableStateOf((userProfile?.preferredMinSalaryInr ?: 35000L).toString()) }
  var resumeFileName by remember(userProfile) { mutableStateOf(userProfile?.resumeFileName.orEmpty()) }
  var resumeSummary by remember(userProfile) { mutableStateOf(userProfile?.resumeSummary.orEmpty()) }
  var emailAlerts by remember(userProfile) { mutableStateOf(userProfile?.emailNotificationsEnabled ?: true) }
  var roleExpanded by remember { mutableStateOf(false) }

  val resumePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
      }
      resumeFileName = name ?: uri.lastPathSegment ?: "Teacher_Resume.pdf"
    }
  }

  val completion = userProfile?.profileCompletionPercent() ?: 12

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Teacher Career Profile & Resume", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("$completion% Complete", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
          }
          LinearProgressIndicator(
            progress = { completion / 100f },
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            "Complete your qualifications, B.Ed/CTET credentials, and resume summary for 1-tap applications and personalized job matching.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      AiInsightCard(
        title = "AI Educator Resume & Career Coach",
        state = aiResumeCoachState,
        actionLabel = "Review My Resume & Match Readiness",
        onGenerate = onGenerateResumeCoach,
      )
    }

    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          ExposedDropdownMenuBox(expanded = roleExpanded, onExpandedChange = { roleExpanded = !roleExpanded }) {
            OutlinedTextField(
              value = designation,
              onValueChange = {},
              readOnly = true,
              label = { Text("Target Designation") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
              modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
              IndiaDirectoryData.designations.forEach { d ->
                DropdownMenuItem(text = { Text(d) }, onClick = { designation = d; roleExpanded = false })
              }
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Current City") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State / UT") }, modifier = Modifier.weight(1f))
          }
          OutlinedTextField(
            value = qualifications,
            onValueChange = { qualifications = it },
            label = { Text("Qualifications (e.g., M.Sc Physics, B.Ed, CTET Paper II)") },
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = skills,
            onValueChange = { skills = it },
            label = { Text("Subjects & Skills (CBSE Curriculum, Lab Management, NEP 2020)") },
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
              value = expYears,
              onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) expYears = it },
              label = { Text("Experience (Yrs)") },
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = minSalary,
              onValueChange = { if (it.all(Char::isDigit)) minSalary = it },
              label = { Text("Expected INR/mo") },
              modifier = Modifier.weight(1.3f),
            )
          }
          OutlinedTextField(
            value = preferredCities,
            onValueChange = { preferredCities = it },
            label = { Text("Preferred Work Cities (e.g., Bengaluru, Pune, Noida)") },
            modifier = Modifier.fillMaxWidth(),
          )

          // Zero-Permission Document Picker for Resume PDF/Doc
          OutlinedButton(
            onClick = { resumePickerLauncher.launch(arrayOf("application/pdf", "text/*")) },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (resumeFileName.isBlank()) "Attach Resume PDF / Document" else "Attached: $resumeFileName")
          }

          OutlinedTextField(
            value = resumeSummary,
            onValueChange = { resumeSummary = it },
            label = { Text("Resume Summary / Teaching Achievements") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Enable job alert & follow notifications", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Switch(checked = emailAlerts, onCheckedChange = { emailAlerts = it })
          }

          Button(
            onClick = {
              onSaveCareerProfile(
                designation,
                city.trim(),
                state.trim(),
                qualifications.trim(),
                skills.trim(),
                expYears.toLongOrNull() ?: 0L,
                preferredCities.trim(),
                minSalary.toLongOrNull() ?: 0L,
                resumeFileName.trim(),
                resumeSummary.trim(),
                emailAlerts,
              )
            },
            modifier = Modifier.fillMaxWidth().testTag("save_career_profile_button"),
          ) {
            Text("Save Career Profile")
          }
        }
      }
    }

    // Job Alerts / Follow Cities & Categories
    item {
      Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text("Follow Job Alerts by Role & City", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("PRT Teacher", "TGT Teacher", "PGT Teacher", "Principal", "Bengaluru", "New Delhi", "Mumbai", "Pune").forEach { tag ->
              val isCity = listOf("Bengaluru", "New Delhi", "Mumbai", "Pune").contains(tag)
              val targetId = if (isCity) "city_$tag" else "role_$tag"
              val followed = followedTargets.contains(targetId)
              FilterChip(
                selected = followed,
                onClick = { onToggleFollowCategory(targetId, if (isCity) "CITY" else "CATEGORY", tag, followed) },
                label = { Text(if (followed) "✓ $tag" else "+ $tag") },
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JobListingCard(
  job: JobListing,
  schoolRating: Double,
  reviewCount: Int,
  isSaved: Boolean,
  alreadyApplied: Boolean,
  onOpenSchool: () -> Unit,
  onToggleSave: () -> Unit,
  onApply: () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f)) {
          Text(job.title, style = MaterialTheme.typography.titleMedium)
          Text("${job.schoolName} • ${job.city}, ${job.state}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        IconButton(onClick = onToggleSave) {
          Icon(
            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (isSaved) "Remove saved job" else "Save job",
          )
        }
      }

      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        RatingPill(rating = schoolRating, reviewCount = reviewCount)
        BoardChip(job.board)
        BoardChip(job.employmentType)
        if (job.featured) BoardChip("Featured")
      }

      Text(
        "${IndiaDirectoryData.formatInr(job.minSalaryInr)} – ${IndiaDirectoryData.formatInr(job.maxSalaryInr)} / month • ${job.minExperienceYears}+ yrs exp",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
      )
      Text(job.description, style = MaterialTheme.typography.bodySmall)
      if (job.requirements.isNotBlank()) {
        Text("Requirements: ${job.requirements}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onOpenSchool, modifier = Modifier.weight(1f)) { Text("School Reviews") }
        Button(onClick = onApply, enabled = !alreadyApplied, modifier = Modifier.weight(1f)) {
          Text(if (alreadyApplied) "Applied" else "Apply Now")
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyToJobSheet(
  job: JobListing,
  defaultName: String,
  defaultEmail: String,
  defaultRole: String = job.designation,
  defaultExp: String = job.minExperienceYears.toString(),
  defaultResume: String = "",
  onDismiss: () -> Unit,
  onSubmit: (String, String, String, Long, String, String) -> Unit,
) {
  var name by remember { mutableStateOf(defaultName) }
  var email by remember { mutableStateOf(defaultEmail) }
  var role by remember { mutableStateOf(defaultRole) }
  var exp by remember { mutableStateOf(defaultExp) }
  var resumeSummary by remember { mutableStateOf(defaultResume) }
  var coverNote by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("Apply: ${job.title}", style = MaterialTheme.typography.titleLarge)
      Text("${job.schoolName} • ${job.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

      OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Contact Email *") }, modifier = Modifier.fillMaxWidth())
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Current Role *") }, modifier = Modifier.weight(1.3f))
        OutlinedTextField(
          value = exp,
          onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) exp = it },
          label = { Text("Years Exp") },
          modifier = Modifier.weight(0.7f),
        )
      }
      OutlinedTextField(
        value = resumeSummary,
        onValueChange = { resumeSummary = it },
        label = { Text("Resume Summary / Qualifications (B.Ed, TET/CTET, Subjects) *") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = coverNote,
        onValueChange = { coverNote = it },
        label = { Text("Cover Note (optional)") },
        minLines = 2,
        modifier = Modifier.fillMaxWidth(),
      )
      if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      Button(
        onClick = {
          when {
            name.trim().length < 2 -> error = "Enter your name."
            !email.contains("@") -> error = "Enter a valid email."
            resumeSummary.trim().length < 10 -> error = "Resume summary must be at least 10 characters."
            else -> onSubmit(name, email, role, exp.toLongOrNull() ?: 0L, resumeSummary, coverNote)
          }
        },
        modifier = Modifier.fillMaxWidth(),
      ) { Text("Submit Application") }
      Spacer(Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitInterviewSheet(
  schools: List<School>,
  onDismiss: () -> Unit,
  onSubmit: (InterviewExperience) -> Unit,
) {
  var selectedSchool by remember(schools) { mutableStateOf(schools.firstOrNull()) }
  var schoolExpanded by remember { mutableStateOf(false) }
  var designation by remember { mutableStateOf(IndiaDirectoryData.designations.first()) }
  var roleExpanded by remember { mutableStateOf(false) }
  var difficulty by remember { mutableStateOf("Moderate") }
  var rounds by remember { mutableStateOf("3") }
  var process by remember { mutableStateOf("") }
  var questions by remember { mutableStateOf("") }
  var salaryInr by remember { mutableStateOf("") }
  var outcome by remember { mutableStateOf("Selected") }
  var exp by remember { mutableStateOf("Positive") }
  var error by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("Share Anonymous Interview Experience", style = MaterialTheme.typography.titleLarge)

      if (schools.isEmpty()) {
        Text("Add or import a school first before posting an interview experience.", color = MaterialTheme.colorScheme.error)
      } else {
        ExposedDropdownMenuBox(expanded = schoolExpanded, onExpandedChange = { schoolExpanded = !schoolExpanded }) {
          OutlinedTextField(
            value = selectedSchool?.let { "${it.name} (${it.city})" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("School *") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = schoolExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
          )
          ExposedDropdownMenu(expanded = schoolExpanded, onDismissRequest = { schoolExpanded = false }) {
            schools.forEach { s ->
              DropdownMenuItem(text = { Text("${s.name} • ${s.city}") }, onClick = { selectedSchool = s; schoolExpanded = false })
            }
          }
        }

        ExposedDropdownMenuBox(expanded = roleExpanded, onExpandedChange = { roleExpanded = !roleExpanded }) {
          OutlinedTextField(
            value = designation,
            onValueChange = {},
            readOnly = true,
            label = { Text("Designation *") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
          )
          ExposedDropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
            IndiaDirectoryData.designations.forEach { r ->
              DropdownMenuItem(text = { Text(r) }, onClick = { designation = r; roleExpanded = false })
            }
          }
        }

        Text("Difficulty", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Easy", "Moderate", "Hard").forEach { d ->
            FilterChip(selected = difficulty == d, onClick = { difficulty = d }, label = { Text(d) })
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = rounds,
            onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) rounds = it },
            label = { Text("Rounds *") },
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = salaryInr,
            onValueChange = { if (it.all(Char::isDigit)) salaryInr = it },
            label = { Text("Salary Discussed INR") },
            modifier = Modifier.weight(1.4f),
          )
        }

        OutlinedTextField(value = process, onValueChange = { process = it }, label = { Text("Interview Process & Demo Class Details *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = questions, onValueChange = { questions = it }, label = { Text("Questions Asked *") }, minLines = 2, modifier = Modifier.fillMaxWidth())

        Text("Outcome", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(listOf("Selected", "Rejected", "Pending", "Declined Offer")) { o ->
            FilterChip(selected = outcome == o, onClick = { outcome = o }, label = { Text(o) })
          }
        }

        Text("Overall Experience", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Positive", "Neutral", "Negative").forEach { e ->
            FilterChip(selected = exp == e, onClick = { exp = e }, label = { Text(e) })
          }
        }

        if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

        Button(
          onClick = {
            val s = selectedSchool
            when {
              s == null -> error = "Select a school."
              process.trim().length < 10 -> error = "Describe the process (at least 10 characters)."
              questions.trim().length < 5 -> error = "Share questions asked (at least 5 characters)."
              else -> onSubmit(
                InterviewExperience(
                  schoolId = s.id,
                  schoolName = s.name,
                  designation = designation,
                  difficulty = difficulty,
                  roundsCount = (rounds.toLongOrNull() ?: 2L).coerceIn(1L, 10L),
                  processSummary = process.trim(),
                  questionsAsked = questions.trim(),
                  salaryDiscussedInr = salaryInr.toLongOrNull(),
                  outcome = outcome,
                  overallExperience = exp,
                ),
              )
            }
          },
          modifier = Modifier.fillMaxWidth(),
        ) { Text("Submit Interview Experience") }
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}
