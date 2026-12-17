package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AccountMode
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.JobListing
import com.example.data.model.SalaryReport
import com.example.data.model.SchoolReview
import com.example.data.model.SchoolWithLiveMetrics
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.BoardChip
import com.example.ui.components.EditorialFooter
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.RatingPill
import com.example.ui.components.SchoolCard
import com.example.ui.components.SchoolLogoEmblem
import com.example.ui.components.SkeletonSchoolCard
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
  schoolsState: UiState<List<SchoolWithLiveMetrics>>,
  reviewsState: UiState<List<SchoolReview>>,
  salariesState: UiState<List<SalaryReport>>,
  jobsState: UiState<List<JobListing>>,
  userProfile: UserProfile?,
  isAdmin: Boolean,
  savedIds: Set<String>,
  comparedIds: List<String>,
  onSearchSubmit: (String) -> Unit,
  onAiSearchSubmit: (String) -> Unit,
  onCitySelected: (String) -> Unit,
  onStateSelected: (String) -> Unit,
  onBoardSelected: (String) -> Unit,
  onDesignationSelected: (String) -> Unit,
  onWriteReview: () -> Unit,
  onFindJobs: () -> Unit,
  onOpenSalaries: () -> Unit,
  onOpenCompare: () -> Unit,
  onOpenMap: () -> Unit,
  onOpenAiAssistant: () -> Unit,
  onOpenSchool: (String) -> Unit,
  onToggleSaveSchool: (SchoolWithLiveMetrics) -> Unit,
  onToggleCompareSchool: (String) -> Unit,
  onImportStarterSchools: () -> Unit,
  onAddSchool: () -> Unit,
) {
  val context = LocalContext.current
  var searchQuery by remember { mutableStateOf("") }
  var activePolicyTopic by remember { mutableStateOf<String?>(null) }
  var discoveryTab by remember { mutableStateOf("Cities") }
  val activeMode = AccountMode.fromRaw(userProfile?.accountMode)

  val schools = (schoolsState as? UiState.Success)?.data.orEmpty()
  val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
  val salaries = (salariesState as? UiState.Success)?.data.orEmpty()
  val jobs = (jobsState as? UiState.Success)?.data.orEmpty()

  val autocompleteMatches = remember(schools, searchQuery) {
    val q = searchQuery.trim().lowercase(Locale.ROOT)
    if (q.length < 2) emptyList()
    else schools.filter { item ->
      val s = item.school
      s.name.lowercase(Locale.ROOT).contains(q) ||
        s.city.lowercase(Locale.ROOT).contains(q) ||
        s.board.lowercase(Locale.ROOT).contains(q) ||
        s.pinCode.startsWith(q)
    }.take(4)
  }

  val topRated = remember(schools) {
    schools.sortedWith(
      compareByDescending<SchoolWithLiveMetrics> { it.overallRating }
        .thenByDescending { it.employeeReviewCount },
    ).take(6)
  }

  val bestForTeachers = remember(schools) {
    schools.filter { it.employeeReviewCount > 0 }
      .sortedByDescending {
        if (it.cultureIndex.hasSufficientData) it.cultureIndex.score.toDouble()
        else (it.workLifeRating + it.managementRating) * 10.0
      }
      .take(5)
  }

  val trendingReviews = remember(reviews) {
    reviews.sortedByDescending {
      it.helpfulCount + (it.createdAt?.seconds ?: 0L) / 86400L
    }.take(3)
  }

  val recentlyReviewedSchools = remember(schools, reviews) {
    val latestSchoolIds = reviews.sortedByDescending { it.createdAt?.seconds ?: 0L }
      .map { it.schoolId }
      .distinct()
    val lookup = schools.associateBy { it.school.id }
    latestSchoolIds.mapNotNull { lookup[it] }.take(5)
  }

  val popularJobs = remember(jobs) {
    jobs.sortedByDescending { it.applicantsCount + (if (it.featured) 5L else 0L) }.take(4)
  }

  val highestPayingSchools = remember(schools, salaries) {
    val avgPayBySchool = salaries.groupBy { it.schoolId }
      .mapValues { (_, list) -> list.map { it.monthlySalaryInr }.average() }
    schools.filter { avgPayBySchool.containsKey(it.school.id) }
      .sortedByDescending { avgPayBySchool[it.school.id] ?: 0.0 }
      .map { it to (avgPayBySchool[it.school.id] ?: 0.0).toLong() }
      .take(5)
  }

  val greatWorkLifeSchools = remember(schools) {
    schools.filter { it.workLifeRating >= 3.8 && it.employeeReviewCount > 0 }
      .sortedByDescending { it.workLifeRating }
      .take(5)
  }

  val recentSchools = remember(schools) {
    schools.sortedByDescending { it.school.createdAt?.seconds ?: 0L }.take(4)
  }

  val verifiedCount = remember(schools) { schools.count { it.school.verified } }
  val employeeReviewsCount = remember(reviews) { reviews.count { it.employeeReview } }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 880.dp)
        .align(Alignment.TopCenter),
    ) {
      // Top Editorial Brand Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(40.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.AccountBalance,
                  contentDescription = "SchoolScope logo",
                  tint = Color.White,
                  modifier = Modifier.size(21.dp),
                )
              }
            }
            Column {
              Text(
                text = "SchoolScope",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Indian School Transparency & Careers",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(
              onClick = onOpenMap,
              modifier = Modifier.testTag("home_open_map_button"),
            ) {
              Icon(Icons.Filled.Map, contentDescription = "Open school map", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(
              onClick = onOpenAiAssistant,
              modifier = Modifier.testTag("home_open_ai_button"),
            ) {
              Icon(Icons.Filled.AutoAwesome, contentDescription = "Open SchoolScope AI", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (isAdmin) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = if (isAdmin) "Super Admin" else activeMode.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isAdmin) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
              )
            }
          }
        }
      }

      // Hero Banner & Prominent Search Experience
      item {
        Card(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_hero_campus),
                contentDescription = "Indian school campus courtyard",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(Color(0x440B1F3B), Color(0xE60B1F3B)),
                    ),
                  ),
              )
              Column(
                modifier = Modifier
                  .align(Alignment.BottomStart)
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "Know Your School Before You Join.",
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Text(
                  text = "Anonymous teacher reviews, verified school salaries, Culture Index scores, and teaching jobs across India.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFE2E8F0),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                  Text(
                    "Search school name, city, board, or designation...",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(searchQuery) }),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("home_search_input"),
              )

              // Autocomplete with School Logos & Locations
              if (autocompleteMatches.isNotEmpty()) {
                Card(
                  shape = MaterialTheme.shapes.small,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                  Column {
                    autocompleteMatches.forEachIndexed { idx, item ->
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                          .fillMaxWidth()
                          .clickable { onOpenSchool(item.school.id) }
                          .padding(horizontal = 12.dp, vertical = 10.dp),
                      ) {
                        SchoolLogoEmblem(initials = item.school.logoInitials, modifier = Modifier.size(36.dp))
                        Column(modifier = Modifier.weight(1f)) {
                          Text(item.school.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                          Text(
                            "${item.school.city}, ${item.school.state} • ${item.school.board}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                        RatingPill(rating = item.overallRating, reviewCount = item.employeeReviewCount)
                      }
                      if (idx < autocompleteMatches.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                      }
                    }
                  }
                }
              }

              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Button(
                  onClick = { onSearchSubmit(searchQuery) },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("home_search_button"),
                ) {
                  Text("Search Schools")
                }
                FilledTonalButton(
                  onClick = {
                    val q = searchQuery.ifBlank { "Find CBSE schools in Bengaluru with good work-life balance" }
                    onAiSearchSubmit(q)
                  },
                  modifier = Modifier.testTag("home_ai_search_button"),
                ) {
                  Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("AI Search")
                }
              }

              // Separate Find Jobs & Write Review CTAs
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                FilledTonalButton(
                  onClick = onWriteReview,
                  colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("cta_write_review"),
                ) {
                  Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Write a Review")
                }
                OutlinedButton(
                  onClick = onFindJobs,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("cta_find_jobs"),
                ) {
                  Icon(Icons.Filled.Work, contentDescription = null, modifier = Modifier.size(17.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Find Jobs")
                }
              }
            }
          }
        }
      }

      // Live Database Trust Indicators (Only real counts, zero fabricated stats)
      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          TrustStatCard("Schools", "${schools.size}", Modifier.weight(1f))
          TrustStatCard("Staff Reviews", "$employeeReviewsCount", Modifier.weight(1f))
          TrustStatCard("Verified", "$verifiedCount", Modifier.weight(1f))
          TrustStatCard("Open Jobs", "${jobs.size}", Modifier.weight(1f))
        }
      }

      // Quick Intelligence Strip: Salaries, Compare, Geo Map, SchoolScope AI
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          item {
            QuickToolCard(
              icon = Icons.Filled.CurrencyRupee,
              title = "Salary Calculator",
              subtitle = if (salaries.isNotEmpty()) "${salaries.size} real INR reports" else "Benchmark PRT/TGT/PGT",
              onClick = onOpenSalaries,
            )
          }
          item {
            QuickToolCard(
              icon = Icons.Filled.CompareArrows,
              title = "Compare Pro",
              subtitle = if (comparedIds.isEmpty()) "Up to 4 schools" else "${comparedIds.size} selected",
              onClick = onOpenCompare,
            )
          }
          item {
            QuickToolCard(
              icon = Icons.Filled.Map,
              title = "Geo Map",
              subtitle = "Explore Indian hubs",
              onClick = onOpenMap,
            )
          }
          item {
            QuickToolCard(
              icon = Icons.Filled.AutoAwesome,
              title = "SchoolScope AI",
              subtitle = "Ask data assistant",
              onClick = onOpenAiAssistant,
            )
          }
        }
      }

      // Loading Skeletons or Empty Starter Banner
      if (schoolsState is UiState.Loading) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonSchoolCard()
            SkeletonSchoolCard()
          }
        }
      } else if (schools.isEmpty()) {
        item {
          EmptyStateBanner(
            title = "Start Exploring Indian Schools",
            subtitle = "Onboard your school or import our starter directory of iconic Indian schools (KV, JNV, DPS, NPS, CISCE, IB). All reviews and salaries stay 100% real and user-submitted.",
            actionLabel = "Import 8 Starter Indian Schools",
            onAction = onImportStarterSchools,
          )
        }
      }

      // 1. Explore: Top-Rated Schools
      if (topRated.isNotEmpty()) {
        item {
          SectionHeader(
            title = "Top-Rated Schools in India",
            actionLabel = if (comparedIds.size >= 2) "Compare (${comparedIds.size})" else "See All",
            onAction = if (comparedIds.size >= 2) onOpenCompare else { { onSearchSubmit("") } },
          )
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(topRated, key = { "top_${it.school.id}" }) { item ->
              SchoolCard(
                item = item,
                isSaved = savedIds.contains(item.school.id),
                isCompared = comparedIds.contains(item.school.id),
                onClick = { onOpenSchool(item.school.id) },
                onToggleSave = { onToggleSaveSchool(item) },
                onToggleCompare = { onToggleCompareSchool(item.school.id) },
                modifier = Modifier.width(305.dp),
              )
            }
          }
        }
      }

      // 2. Explore: Best Schools for Teachers
      if (bestForTeachers.isNotEmpty()) {
        item {
          SectionHeader("Best Schools for Teachers", "View Directory") { onSearchSubmit("") }
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(bestForTeachers, key = { "teach_${it.school.id}" }) { item ->
              SchoolCard(
                item = item,
                isSaved = savedIds.contains(item.school.id),
                isCompared = comparedIds.contains(item.school.id),
                onClick = { onOpenSchool(item.school.id) },
                onToggleSave = { onToggleSaveSchool(item) },
                onToggleCompare = { onToggleCompareSchool(item.school.id) },
                modifier = Modifier.width(305.dp),
              )
            }
          }
        }
      }

      // 3. Explore: Trending Employee Reviews
      item {
        SectionHeader("Trending School Reviews", "Write Review", onWriteReview)
        Spacer(Modifier.height(10.dp))
        if (trendingReviews.isEmpty()) {
          Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Be the first to share an anonymous review", style = MaterialTheme.typography.titleSmall)
                Text(
                  "No fabricated reviews — every rating comes from teachers, staff, and parents.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(Modifier.width(12.dp))
              FilledTonalButton(onClick = onWriteReview) { Text("Review") }
            }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            trendingReviews.forEach { review ->
              TrendingReviewCard(review = review, onClick = { onOpenSchool(review.schoolId) })
            }
          }
        }
      }

      // 4. Explore: Recently Reviewed Schools
      if (recentlyReviewedSchools.isNotEmpty()) {
        item {
          SectionHeader("Recently Reviewed Schools", "All Schools") { onSearchSubmit("") }
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(recentlyReviewedSchools, key = { "rev_${it.school.id}" }) { item ->
              SchoolCard(
                item = item,
                isSaved = savedIds.contains(item.school.id),
                isCompared = comparedIds.contains(item.school.id),
                onClick = { onOpenSchool(item.school.id) },
                onToggleSave = { onToggleSaveSchool(item) },
                onToggleCompare = { onToggleCompareSchool(item.school.id) },
                modifier = Modifier.width(305.dp),
              )
            }
          }
        }
      }

      // 5. Explore: Popular Teaching Jobs
      if (popularJobs.isNotEmpty()) {
        item {
          SectionHeader("Popular Teaching Jobs", "All Jobs", onFindJobs)
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(popularJobs, key = { "job_${it.id}" }) { job ->
              Card(
                onClick = onFindJobs,
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.width(270.dp),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(job.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(
                    "${job.schoolName} • ${job.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BoardChip(job.board)
                    BoardChip(job.employmentType)
                  }
                  Text(
                    "${IndiaDirectoryData.formatInr(job.minSalaryInr)}–${IndiaDirectoryData.formatInr(job.maxSalaryInr)}/mo",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        }
      }

      // 6. Explore: Highest-Paying Schools (from real reported salaries)
      if (highestPayingSchools.isNotEmpty()) {
        item {
          SectionHeader("Highest-Paying Schools", "Salary Explorer", onOpenSalaries)
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(highestPayingSchools, key = { "pay_${it.first.school.id}" }) { (item, avgMonthly) ->
              Card(
                onClick = { onOpenSchool(item.school.id) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.width(265.dp),
              ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(item.school.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("${item.school.city} • ${item.school.board}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(
                    "${IndiaDirectoryData.formatInr(avgMonthly)} / month avg reported",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }
      }

      // 7. Explore: Excellent Work-Life Balance
      if (greatWorkLifeSchools.isNotEmpty()) {
        item {
          SectionHeader("Schools with Strong Work-Life Balance", "Browse") { onSearchSubmit("") }
          Spacer(Modifier.height(10.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(greatWorkLifeSchools, key = { "wlb_${it.school.id}" }) { item ->
              SchoolCard(
                item = item,
                isSaved = savedIds.contains(item.school.id),
                isCompared = comparedIds.contains(item.school.id),
                onClick = { onOpenSchool(item.school.id) },
                onToggleSave = { onToggleSaveSchool(item) },
                onToggleCompare = { onToggleCompareSchool(item.school.id) },
                modifier = Modifier.width(305.dp),
              )
            }
          }
        }
      }

      // Interactive Discovery: Cities, States, Boards, Designations
      item {
        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader("Interactive Discovery Across India", "Geo Map", onOpenMap)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("Cities", "States", "Boards", "Roles").forEach { tab ->
                FilterChip(
                  selected = discoveryTab == tab,
                  onClick = { discoveryTab = tab },
                  label = { Text(tab) },
                )
              }
            }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              when (discoveryTab) {
                "Cities" -> IndiaDirectoryData.popularCities.forEach { city ->
                  AssistChip(onClick = { onCitySelected(city) }, label = { Text(city) })
                }
                "States" -> IndiaDirectoryData.statesAndUTs.take(14).forEach { st ->
                  AssistChip(onClick = { onStateSelected(st) }, label = { Text(st) })
                }
                "Boards" -> IndiaDirectoryData.boards.forEach { board ->
                  AssistChip(onClick = { onBoardSelected(board) }, label = { Text(board) })
                }
                else -> IndiaDirectoryData.designations.take(10).forEach { role ->
                  AssistChip(onClick = { onDesignationSelected(role) }, label = { Text(role) })
                }
              }
            }
          }
        }
      }

      // 8. Explore: Recently Added Institutions
      if (recentSchools.isNotEmpty()) {
        item {
          SectionHeader("Recently Added Institutions", "+ Add School", onAddSchool)
          Spacer(Modifier.height(10.dp))
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            recentSchools.forEach { item ->
              SchoolCard(
                item = item,
                isSaved = savedIds.contains(item.school.id),
                isCompared = comparedIds.contains(item.school.id),
                onClick = { onOpenSchool(item.school.id) },
                onToggleSave = { onToggleSaveSchool(item) },
                onToggleCompare = { onToggleCompareSchool(item.school.id) },
              )
            }
          }
        }
      }

      // Editorial SaaS Footer
      item {
        EditorialFooter(
          onOpenPolicyDialog = { topic -> activePolicyTopic = topic },
          onSharePlatform = {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(
                Intent.EXTRA_TEXT,
                "Explore verified Indian school reviews, teacher salaries & careers on SchoolScope: https://schoolscope.in",
              )
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share SchoolScope"))
          },
        )
      }
    }
  }

  activePolicyTopic?.let { topic ->
    val body = when (topic) {
      "About" -> "SchoolScope is India’s independent employer-transparency platform built for teachers, principals, non-teaching staff, job seekers, and parents across CBSE, ICSE, CISCE, IB, Cambridge, and State Board institutions."
      "Privacy" -> "In alignment with India’s DPDP principles, reviewer names, emails, and phone numbers are never displayed publicly. Automated PII checks block personal contact leakage, and reviews cannot be bought or deleted by employers."
      "Guidelines" -> "Reviews must reflect authentic workplace or parent experiences. Hate speech, defamation, and personal contact disclosures are routed to moderator review. Objective criticism remains protected."
      else -> "Reach our educator trust & verification desk at support@schoolscope.in for institutional claims, bug reports, or DPDP privacy inquiries."
    }
    AlertDialog(
      onDismissRequest = { activePolicyTopic = null },
      title = { Text(topic) },
      text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
      confirmButton = { TextButton(onClick = { activePolicyTopic = null }) { Text("Close") } },
    )
  }
}

@Composable
private fun TrustStatCard(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
      Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}

@Composable
private fun QuickToolCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.width(156.dp),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
      Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}

@Composable
private fun SectionHeader(
  title: String,
  actionLabel: String,
  onAction: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = actionLabel,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .clickable(onClick = onAction)
        .padding(vertical = 8.dp, horizontal = 6.dp),
    )
  }
}

@Composable
private fun TrendingReviewCard(
  review: SchoolReview,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = review.title.ifBlank { review.schoolName },
          style = MaterialTheme.typography.titleSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
          Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = "${review.overallRating}.0",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
      Text(
        text = "${review.schoolName} • ${review.designation} • ${review.employeeStatus} • Anonymous",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "Pros: ${review.pros}",
        style = MaterialTheme.typography.bodySmall,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "Cons: ${review.cons}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
