package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Reply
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AccountMode
import com.example.data.model.AuditLog
import com.example.data.model.FollowItem
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.JobApplication
import com.example.data.model.JobListing
import com.example.data.model.ReviewReport
import com.example.data.model.SavedItem
import com.example.data.model.School
import com.example.data.model.SchoolReview
import com.example.data.model.SchoolVerification
import com.example.data.model.SchoolWithLiveMetrics
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AccountHubScreen(
  userName: String,
  userEmail: String,
  userProfile: UserProfile?,
  isAdmin: Boolean,
  currentUserId: String,
  schoolsWithMetrics: List<SchoolWithLiveMetrics>,
  approvedReviews: List<SchoolReview>,
  openJobs: List<JobListing>,
  recentlyViewedIds: List<String>,
  followsState: UiState<List<FollowItem>>,
  savedItemsState: UiState<List<SavedItem>>,
  myReviewsState: UiState<List<SchoolReview>>,
  employerJobsState: UiState<List<JobListing>>,
  employerAppsState: UiState<List<JobApplication>>,
  myVerificationsState: UiState<List<SchoolVerification>>,
  adminAllReviewsState: UiState<List<SchoolReview>>,
  adminVerificationsState: UiState<List<SchoolVerification>>,
  adminReportsState: UiState<List<ReviewReport>>,
  adminAllUsersState: UiState<List<UserProfile>>,
  adminAuditLogsState: UiState<List<AuditLog>>,
  comparedCount: Int,
  onSwitchAccountMode: (AccountMode) -> Unit,
  onToggleEmailNotifications: (Boolean) -> Unit,
  onToggleUnfollow: (FollowItem) -> Unit,
  onWriteReview: () -> Unit,
  onEditMyReview: (SchoolReview, String, Long, Long, Long, Long, Long, Long, Long, String, String, String, Boolean, String, () -> Unit) -> Unit,
  onOpenCompare: () -> Unit,
  onOpenSalaries: () -> Unit,
  onOpenMap: () -> Unit,
  onOpenAiAssistant: () -> Unit,
  onOpenSchool: (String) -> Unit,
  onPostJob: (JobListing, () -> Unit) -> Unit,
  onToggleJobStatus: (String, Boolean) -> Unit,
  onUpdateApplicationStatus: (String, String) -> Unit,
  onPostManagementReply: (String, String) -> Unit,
  onModerateReview: (String, String) -> Unit,
  onResolveVerification: (SchoolVerification, Boolean) -> Unit,
  onImportStarterSchools: () -> Unit,
  onSignOut: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var showPostJobSheet by remember { mutableStateOf(false) }
  var editingReview by remember { mutableStateOf<SchoolReview?>(null) }
  var replyingReview by remember { mutableStateOf<SchoolReview?>(null) }

  val currentMode = AccountMode.fromRaw(userProfile?.accountMode)
  val schools = remember(schoolsWithMetrics) { schoolsWithMetrics.map { it.school } }
  val schoolLookup = remember(schoolsWithMetrics) { schoolsWithMetrics.associateBy { it.school.id } }

  val savedItems = (savedItemsState as? UiState.Success)?.data.orEmpty()
  val follows = (followsState as? UiState.Success)?.data.orEmpty()
  val myReviews = (myReviewsState as? UiState.Success)?.data.orEmpty()
  val employerJobs = (employerJobsState as? UiState.Success)?.data.orEmpty()
  val employerApps = (employerAppsState as? UiState.Success)?.data.orEmpty()
  val myVerifications = (myVerificationsState as? UiState.Success)?.data.orEmpty()
  val claimedSchools = remember(schools, currentUserId) { schools.filter { it.claimedByUid == currentUserId && it.verified } }
  val claimedIds = remember(claimedSchools) { claimedSchools.map { it.id }.toSet() }
  val unrepliedReviews = remember(approvedReviews, claimedIds) {
    approvedReviews.filter { claimedIds.contains(it.schoolId) && it.managementReply.isBlank() }
  }

  val recentlyViewedSchools = remember(recentlyViewedIds, schoolLookup) {
    recentlyViewedIds.mapNotNull { schoolLookup[it] }
  }

  val recommendedJobs = remember(openJobs, userProfile, follows) {
    val prefCity = userProfile?.city.orEmpty()
    val prefRole = userProfile?.designation.orEmpty()
    val followedCities = follows.filter { it.followType == "CITY" }.map { it.label }.toSet()
    openJobs.filter { job ->
      (prefCity.isNotBlank() && job.city.equals(prefCity, ignoreCase = true)) ||
        (prefRole.isNotBlank() && job.designation.equals(prefRole, ignoreCase = true)) ||
        followedCities.any { it.equals(job.city, ignoreCase = true) }
    }.ifEmpty { openJobs.take(3) }.take(4)
  }

  val adminReviews = (adminAllReviewsState as? UiState.Success)?.data.orEmpty()
  val adminVerifications = (adminVerificationsState as? UiState.Success)?.data.orEmpty()
  val adminReports = (adminReportsState as? UiState.Success)?.data.orEmpty()
  val adminUsers = (adminAllUsersState as? UiState.Success)?.data.orEmpty()
  val adminLogs = (adminAuditLogsState as? UiState.Success)?.data.orEmpty()

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 880.dp)
        .align(Alignment.TopCenter),
    ) {
      val tabs = buildList {
        add("For You")
        add("Employer")
        if (isAdmin) add("Admin")
      }
      TabRow(selectedTabIndex = selectedTab.coerceAtMost(tabs.lastIndex)) {
        tabs.forEachIndexed { idx, title ->
          Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
        }
      }

      when (selectedTab) {
        // PERSONALIZED FEED & ROLE WORKSPACE
        0 -> LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(userName.ifBlank { "SchoolScope Member" }, style = MaterialTheme.typography.titleLarge)
                    Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  OutlinedButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out")
                  }
                }

                HorizontalDivider()
                Text("Active Role Workspace", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  AccountMode.entries.forEach { mode ->
                    FilterChip(
                      selected = currentMode == mode,
                      onClick = { onSwitchAccountMode(mode) },
                      label = { Text(mode.label) },
                    )
                  }
                }
                Text(currentMode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("Email alerts for followed schools & jobs", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                  Switch(
                    checked = userProfile?.emailNotificationsEnabled ?: true,
                    onCheckedChange = onToggleEmailNotifications,
                  )
                }
              }
            }
          }

          // Quick Utility Strip
          item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(onClick = onWriteReview) {
                Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Write Review")
              }
              FilledTonalButton(onClick = onOpenCompare) {
                Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Compare ($comparedCount)")
              }
              OutlinedButton(onClick = onOpenSalaries) {
                Icon(Icons.Filled.CurrencyRupee, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Salaries")
              }
              OutlinedButton(onClick = onOpenMap) {
                Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Geo Map")
              }
              OutlinedButton(onClick = onOpenAiAssistant) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("SchoolScope AI")
              }
            }
          }

          // Personalized Feed: Recently Viewed Schools
          if (recentlyViewedSchools.isNotEmpty()) {
            item { Text("Recently Viewed Schools", style = MaterialTheme.typography.titleMedium) }
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recentlyViewedSchools, key = { "rv_${it.school.id}" }) { s ->
                  Card(
                    onClick = { onOpenSchool(s.school.id) },
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.width(220.dp),
                  ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                      Text(s.school.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                      Text("${s.school.city} • ${s.school.board}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                  }
                }
              }
            }
          }

          // Personalized Feed: Recommended Jobs
          if (recommendedJobs.isNotEmpty()) {
            item { Text("Recommended Teaching & Staff Roles", style = MaterialTheme.typography.titleMedium) }
            items(recommendedJobs, key = { "recjob_${it.id}" }) { job ->
              Card(
                onClick = { onOpenSchool(job.schoolId) },
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(job.title, style = MaterialTheme.typography.titleSmall)
                  Text(
                    "${job.schoolName} • ${job.city} • ${IndiaDirectoryData.formatInr(job.minSalaryInr)}–${IndiaDirectoryData.formatInr(job.maxSalaryInr)}/mo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }

          // Following Schools, Cities & Job Categories
          item { Text("Following (${follows.size})", style = MaterialTheme.typography.titleMedium) }
          if (follows.isEmpty()) {
            item {
              Text(
                "Follow any school profile or job category in Career Hub to track updates here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            item {
              FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                follows.forEach { f ->
                  FilterChip(
                    selected = true,
                    onClick = { onToggleUnfollow(f) },
                    label = { Text("${f.label} (${f.followType}) ✕") },
                  )
                }
              }
            }
          }

          // Saved Schools, Jobs, Comparisons & Searches
          item { Text("Saved Watchlist (${savedItems.size})", style = MaterialTheme.typography.titleMedium) }
          if (savedItems.isEmpty()) {
            item {
              Text(
                "Bookmark schools, jobs, comparisons, or search queries to revisit them here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            items(savedItems, key = { it.id }) { item ->
              Card(
                onClick = { if (item.itemType == "SCHOOL") onOpenSchool(item.itemId) },
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(item.itemType, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                  }
                }
              }
            }
          }

          // My Submitted Reviews (with Edit button)
          item { Text("My Submitted Reviews (${myReviews.size})", style = MaterialTheme.typography.titleMedium) }
          items(myReviews, key = { it.id }) { rev ->
            Card(
              onClick = { onOpenSchool(rev.schoolId) },
              shape = MaterialTheme.shapes.small,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(rev.schoolName, style = MaterialTheme.typography.titleSmall)
                  Text("${rev.designation} • ${rev.overallRating}/5 ★ • ${rev.moderationStatus}", style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = { editingReview = rev }) {
                  Icon(Icons.Filled.Edit, contentDescription = "Edit review", modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Edit")
                }
              }
            }
          }
        }

        // SCHOOL MANAGEMENT RESPONSE CENTRE (EMPLOYER HUB)
        1 -> LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Filled.Business, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                  Text("School Management Response Centre", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                  "Respond respectfully to employee & parent reviews, publish teaching vacancies, confirm official benefits, and manage applicants. Reviews cannot be deleted or edited by employers.",
                  style = MaterialTheme.typography.bodySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                  KpiBox("Claimed", "${claimedSchools.size}", Modifier.weight(1f))
                  KpiBox("Unreplied", "${unrepliedReviews.size}", Modifier.weight(1f))
                  KpiBox("Open Jobs", "${employerJobs.count { it.open }}", Modifier.weight(1f))
                  KpiBox("Applicants", "${employerApps.size}", Modifier.weight(1f))
                }
                Button(
                  onClick = { showPostJobSheet = true },
                  enabled = schools.isNotEmpty(),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text("Publish New Job Vacancy")
                }
              }
            }
          }

          if (claimedSchools.isNotEmpty()) {
            item { Text("Verified School Profile Completeness", style = MaterialTheme.typography.titleMedium) }
            items(claimedSchools, key = { it.id }) { sch ->
              val checks = listOf(
                sch.address.isNotBlank(),
                sch.website.isNotBlank(),
                sch.contactEmail.isNotBlank(),
                sch.classesOffered.isNotBlank(),
                sch.verified,
              )
              val pct = (checks.count { it } * 100) / checks.size
              val metrics = schoolLookup[sch.id]
              Card(
                onClick = { onOpenSchool(sch.id) },
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(sch.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    Text("$pct% Complete", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                  }
                  LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)))
                  Text(
                    "Rating: ${String.format(Locale.US, "%.1f", metrics?.overallRating ?: 0.0)}★ • ${metrics?.employeeReviewCount ?: 0} staff reviews • Tap to confirm benefits or reply",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          if (unrepliedReviews.isNotEmpty()) {
            item { Text("Awaiting Official Response (${unrepliedReviews.size})", style = MaterialTheme.typography.titleMedium) }
            items(unrepliedReviews.take(10), key = { "unrep_${it.id}" }) { rev ->
              Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("${rev.schoolName} • ${rev.designation} (${rev.overallRating}/5 ★)", style = MaterialTheme.typography.titleSmall)
                  Text("Pros: ${rev.pros}", style = MaterialTheme.typography.bodySmall, maxLines = 2)
                  Text("Cons: ${rev.cons}", style = MaterialTheme.typography.bodySmall, maxLines = 2)
                  FilledTonalButton(onClick = { replyingReview = rev }) {
                    Icon(Icons.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Write Official Response")
                  }
                }
              }
            }
          }

          if (myVerifications.isNotEmpty()) {
            item { Text("My Verification Claims", style = MaterialTheme.typography.titleMedium) }
            items(myVerifications, key = { it.id }) { v ->
              Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                  Column(Modifier.weight(1f)) {
                    Text(v.schoolName, style = MaterialTheme.typography.titleSmall)
                    Text("${v.officialEmail} • ${v.requesterRole}", style = MaterialTheme.typography.bodySmall)
                  }
                  Text(v.status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
              }
            }
          }

          item { Text("Posted Vacancies (${employerJobs.size})", style = MaterialTheme.typography.titleMedium) }
          items(employerJobs, key = { it.id }) { job ->
            Card(
              shape = MaterialTheme.shapes.small,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(Modifier.weight(1f)) {
                  Text(job.title, style = MaterialTheme.typography.titleSmall)
                  Text("${job.schoolName} • ${job.applicantsCount} applicants", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(onClick = { onToggleJobStatus(job.id, !job.open) }) {
                  Text(if (job.open) "Close" else "Reopen")
                }
              }
            }
          }

          item { Text("Candidate Applications (${employerApps.size})", style = MaterialTheme.typography.titleMedium) }
          items(employerApps, key = { it.id }) { app ->
            Card(
              shape = MaterialTheme.shapes.small,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("${app.applicantName} • ${app.jobTitle}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                  Text(app.status, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                Text("${app.applicantEmail} • ${app.experienceYears} yrs exp", style = MaterialTheme.typography.bodySmall)
                Text(app.resumeSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  FilledTonalButton(onClick = { onUpdateApplicationStatus(app.id, "SHORTLISTED") }) { Text("Shortlist") }
                  FilledTonalButton(onClick = { onUpdateApplicationStatus(app.id, "INTERVIEW") }) { Text("Interview") }
                  OutlinedButton(onClick = { onUpdateApplicationStatus(app.id, "REJECTED") }) { Text("Reject") }
                }
              }
            }
          }
        }

        // SUPER ADMIN CONSOLE (Users, Verifications, Moderation, Audit Logs)
        2 -> {
          val pendingOrFlaggedReviews = adminReviews.filter { it.moderationStatus == "PENDING" || it.moderationStatus == "FLAGGED" }
          val pendingVerifications = adminVerifications.filter { it.status == "PENDING" }
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            item {
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                    Text("Super Admin & Audit Console", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiBox("Schools", "${schools.size}", Modifier.weight(1f))
                    KpiBox("Verified", "${schools.count { it.verified }}", Modifier.weight(1f))
                    KpiBox("Reviews", "${approvedReviews.size}", Modifier.weight(1f))
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiBox("Users", "${adminUsers.size}", Modifier.weight(1f))
                    KpiBox("Claims", "${pendingVerifications.size}", Modifier.weight(1f))
                    KpiBox("Moderation", "${pendingOrFlaggedReviews.size}", Modifier.weight(1f))
                  }
                  Button(onClick = onImportStarterSchools, modifier = Modifier.fillMaxWidth()) {
                    Text("Admin Bulk Import: Starter Indian Schools")
                  }
                }
              }
            }

            item { Text("Pending School Verifications (${pendingVerifications.size})", style = MaterialTheme.typography.titleMedium) }
            if (pendingVerifications.isEmpty()) {
              item { Text("No pending verification claims.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
              items(pendingVerifications, key = { it.id }) { v ->
                Card(
                  shape = MaterialTheme.shapes.small,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(v.schoolName, style = MaterialTheme.typography.titleSmall)
                    Text("${v.requesterRole} • ${v.officialEmail} • ${v.websiteDomain}", style = MaterialTheme.typography.bodySmall)
                    Text("Doc Note: ${v.documentNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Button(onClick = { onResolveVerification(v, true) }) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Approve")
                      }
                      OutlinedButton(onClick = { onResolveVerification(v, false) }) {
                        Icon(Icons.Filled.Close, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Reject")
                      }
                    }
                  }
                }
              }
            }

            item { Text("Review Moderation Queue (${pendingOrFlaggedReviews.size})", style = MaterialTheme.typography.titleMedium) }
            if (pendingOrFlaggedReviews.isEmpty()) {
              item { Text("No flagged or PII-held reviews right now.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
              items(pendingOrFlaggedReviews, key = { it.id }) { rev ->
                Card(
                  shape = MaterialTheme.shapes.small,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${rev.schoolName} • ${rev.moderationStatus} • Reports: ${rev.reportCount}", style = MaterialTheme.typography.titleSmall)
                    Text("Pros: ${rev.pros}", style = MaterialTheme.typography.bodySmall)
                    Text("Cons: ${rev.cons}", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Button(onClick = { onModerateReview(rev.id, "APPROVED") }) { Text("Approve") }
                      OutlinedButton(onClick = { onModerateReview(rev.id, "REMOVED") }) { Text("Remove") }
                    }
                  }
                }
              }
            }

            if (adminUsers.isNotEmpty()) {
              item { Text("Registered Users (${adminUsers.size})", style = MaterialTheme.typography.titleMedium) }
              items(adminUsers.take(15), key = { it.id }) { u ->
                Text("• ${u.displayName} (${u.accountMode}${if (u.city.isNotBlank()) " • ${u.city}" else ""})", style = MaterialTheme.typography.bodySmall)
              }
            }

            if (adminReports.isNotEmpty()) {
              item { Text("Recent Abuse Reports (${adminReports.size})", style = MaterialTheme.typography.titleMedium) }
              items(adminReports.take(10), key = { it.id }) { rep ->
                Text("• ${rep.reason} (${rep.status})", style = MaterialTheme.typography.bodySmall)
              }
            }

            if (adminLogs.isNotEmpty()) {
              item { Text("Immutable Audit Logs (${adminLogs.size})", style = MaterialTheme.typography.titleMedium) }
              items(adminLogs.take(15), key = { it.id }) { log ->
                Text("• [${log.action}] ${log.summary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }
    }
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

  replyingReview?.let { rev ->
    var reply by remember { mutableStateOf(rev.managementReply) }
    AlertDialog(
      onDismissRequest = { replyingReview = null },
      title = { Text("Official Response — ${rev.schoolName}") },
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

  if (showPostJobSheet) {
    PostJobSheet(
      schools = schools,
      onDismiss = { showPostJobSheet = false },
      onSubmit = { job ->
        onPostJob(job) { showPostJobSheet = false }
      },
    )
  }
}

@Composable
private fun KpiBox(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier,
  ) {
    Column(Modifier.padding(8.dp)) {
      Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PostJobSheet(
  schools: List<School>,
  onDismiss: () -> Unit,
  onSubmit: (JobListing) -> Unit,
) {
  var selectedSchool by remember(schools) { mutableStateOf(schools.firstOrNull()) }
  var schoolExpanded by remember { mutableStateOf(false) }
  var title by remember { mutableStateOf("") }
  var designation by remember { mutableStateOf(IndiaDirectoryData.designations.first()) }
  var roleExpanded by remember { mutableStateOf(false) }
  var empType by remember { mutableStateOf("Full-time") }
  var typeExpanded by remember { mutableStateOf(false) }
  var minSalary by remember { mutableStateOf("35000") }
  var maxSalary by remember { mutableStateOf("55000") }
  var minExp by remember { mutableStateOf("2") }
  var description by remember { mutableStateOf("") }
  var requirements by remember { mutableStateOf("") }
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
      Text("Publish School Vacancy", style = MaterialTheme.typography.titleLarge)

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

      OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Job Title (e.g. PGT Physics Teacher) *") }, modifier = Modifier.fillMaxWidth())

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(expanded = roleExpanded, onExpandedChange = { roleExpanded = !roleExpanded }, modifier = Modifier.weight(1f)) {
          OutlinedTextField(
            value = designation,
            onValueChange = {},
            readOnly = true,
            label = { Text("Designation") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
          )
          ExposedDropdownMenu(expanded = roleExpanded, onDismissRequest = { roleExpanded = false }) {
            IndiaDirectoryData.designations.forEach { r ->
              DropdownMenuItem(text = { Text(r) }, onClick = { designation = r; roleExpanded = false })
            }
          }
        }
        ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }, modifier = Modifier.weight(1f)) {
          OutlinedTextField(
            value = empType,
            onValueChange = {},
            readOnly = true,
            label = { Text("Employment") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
          )
          ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
            IndiaDirectoryData.jobEmploymentTypes.forEach { t ->
              DropdownMenuItem(text = { Text(t) }, onClick = { empType = t; typeExpanded = false })
            }
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(value = minSalary, onValueChange = { if (it.all(Char::isDigit)) minSalary = it }, label = { Text("Min INR/mo") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = maxSalary, onValueChange = { if (it.all(Char::isDigit)) maxSalary = it }, label = { Text("Max INR/mo") }, modifier = Modifier.weight(1f))
        OutlinedTextField(value = minExp, onValueChange = { if (it.all(Char::isDigit)) minExp = it }, label = { Text("Min Yrs") }, modifier = Modifier.weight(0.7f))
      }

      OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Job Description *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = requirements, onValueChange = { requirements = it }, label = { Text("Qualifications (B.Ed, CTET, Subject)") }, modifier = Modifier.fillMaxWidth())
      if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

      Button(
        onClick = {
          val s = selectedSchool
          val minS = minSalary.toLongOrNull() ?: 0L
          val maxS = maxSalary.toLongOrNull() ?: minS
          when {
            s == null -> error = "Select a school."
            title.trim().length < 3 -> error = "Enter a valid job title."
            maxS < minS -> error = "Max salary must be >= Min salary."
            description.trim().length < 10 -> error = "Job description must be at least 10 characters."
            else -> onSubmit(
              JobListing(
                schoolId = s.id,
                schoolName = s.name,
                city = s.city,
                state = s.state,
                board = s.board,
                title = title.trim(),
                designation = designation,
                employmentType = empType,
                minSalaryInr = minS,
                maxSalaryInr = maxS,
                minExperienceYears = minExp.toLongOrNull() ?: 0L,
                description = description.trim(),
                requirements = requirements.trim(),
              ),
            )
          }
        },
        modifier = Modifier.fillMaxWidth(),
      ) { Text("Publish Vacancy") }
      Spacer(Modifier.height(16.dp))
    }
  }
}
