package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.SalaryReport
import com.example.data.model.SchoolBenefit
import com.example.data.model.SchoolWithLiveMetrics
import com.example.ui.components.ComparisonBarChart
import com.example.ui.components.EmptyStateBanner
import java.util.Locale

private data class CompareMetricRow(
  val label: String,
  val numericValue: (SchoolWithLiveMetrics) -> Double?,
  val displayValue: (SchoolWithLiveMetrics) -> String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareSchoolsScreen(
  comparedSchools: List<SchoolWithLiveMetrics>,
  allSalaries: List<SalaryReport>,
  allBenefits: List<SchoolBenefit>,
  onRemoveSchool: (String) -> Unit,
  onSaveComparison: (List<SchoolWithLiveMetrics>) -> Unit,
  onOpenSchool: (String) -> Unit,
  onBrowseSchools: () -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val salaryRangesBySchool = remember(allSalaries) {
    allSalaries.groupBy { it.schoolId }.mapValues { (_, list) ->
      val sorted = list.map { it.monthlySalaryInr }.sorted()
      "${IndiaDirectoryData.formatInr(sorted.first())}–${IndiaDirectoryData.formatInr(sorted.last())}"
    }
  }
  val benefitsCountBySchool = remember(allBenefits) {
    allBenefits.groupBy { it.schoolId }.mapValues { it.value.size }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Compare Pro (${comparedSchools.size}/4)") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          if (comparedSchools.size >= 2) {
            IconButton(onClick = { onSaveComparison(comparedSchools) }) {
              Icon(Icons.Filled.Bookmark, contentDescription = "Save comparison")
            }
            IconButton(onClick = {
              val summary = comparedSchools.joinToString("\n") { s ->
                "• ${s.school.name} (${s.school.city}, ${s.school.board}): ${fmtScore(s.overallRating)} | Culture ${if (s.cultureIndex.hasSufficientData) "${s.cultureIndex.score}/100" else "Insufficient"} | Jobs: ${s.openVacanciesCount}"
              }
              val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "SchoolScope Comparison:\n$summary")
              }
              context.startActivity(Intent.createChooser(intent, "Share Comparison"))
            }) {
              Icon(Icons.Filled.Share, contentDescription = "Share comparison")
            }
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 920.dp)
          .align(Alignment.TopCenter),
      ) {
        if (comparedSchools.isEmpty()) {
          item {
            EmptyStateBanner(
              title = "No schools selected to compare",
              subtitle = "Tap \"Compare\" on up to 4 schools in the directory to evaluate Culture Index, salaries, benefits, management ratings, and open jobs side-by-side.",
              actionLabel = "Browse Schools",
              onAction = onBrowseSchools,
            )
          }
        } else {
          item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              FilledTonalButton(
                onClick = { onSaveComparison(comparedSchools) },
                enabled = comparedSchools.size >= 2,
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Comparison")
              }
              OutlinedButton(
                onClick = onBrowseSchools,
                modifier = Modifier.weight(1f),
              ) {
                Text("Add More (${4 - comparedSchools.size} left)")
              }
            }
          }

          item { ComparisonBarChart(schools = comparedSchools) }

          item {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier
                  .horizontalScroll(rememberScrollState())
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text("Side-by-Side Comparison Matrix", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Highest values per metric are highlighted in emerald.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text("Metric", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(150.dp))
                  comparedSchools.forEach { s ->
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier
                        .width(160.dp)
                        .heightIn(min = 48.dp)
                        .clickable { onOpenSchool(s.school.id) },
                    ) {
                      Text(
                        text = s.school.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                      )
                      IconButton(onClick = { onRemoveSchool(s.school.id) }) {
                        Icon(Icons.Filled.Close, contentDescription = "Remove from compare")
                      }
                    }
                  }
                }
                HorizontalDivider()

                val rows = listOf(
                  CompareMetricRow("City / Board", { null }, { "${it.school.city} • ${it.school.board}" }),
                  CompareMetricRow("School Type", { null }, { it.school.schoolType }),
                  CompareMetricRow(
                    "Culture Index",
                    { if (it.cultureIndex.hasSufficientData) it.cultureIndex.score.toDouble() else null },
                    { if (it.cultureIndex.hasSufficientData) "${it.cultureIndex.score}/100" else "Need 2+ reviews" },
                  ),
                  CompareMetricRow("Overall Rating", { it.overallRating.takeIf { v -> v > 0 } }, { fmtScore(it.overallRating) }),
                  CompareMetricRow("Management", { it.managementRating.takeIf { v -> v > 0 } }, { fmtScore(it.managementRating) }),
                  CompareMetricRow("Salary & Benefits", { it.salaryRating.takeIf { v -> v > 0 } }, { fmtScore(it.salaryRating) }),
                  CompareMetricRow("Work-Life Balance", { it.workLifeRating.takeIf { v -> v > 0 } }, { fmtScore(it.workLifeRating) }),
                  CompareMetricRow("Career Growth", { it.careerGrowthRating.takeIf { v -> v > 0 } }, { fmtScore(it.careerGrowthRating) }),
                  CompareMetricRow("Job Security", { it.jobSecurityRating.takeIf { v -> v > 0 } }, { fmtScore(it.jobSecurityRating) }),
                  CompareMetricRow(
                    "Salary Range (/mo)",
                    { null },
                    { salaryRangesBySchool[it.school.id] ?: "No reports yet" },
                  ),
                  CompareMetricRow(
                    "Reported Benefits",
                    { (benefitsCountBySchool[it.school.id] ?: 0).toDouble().takeIf { c -> c > 0 } },
                    { "${benefitsCountBySchool[it.school.id] ?: 0} perks" },
                  ),
                  CompareMetricRow(
                    "Recommend %",
                    { if (it.employeeReviewCount > 0) it.recommendPercent.toDouble() else null },
                    { if (it.employeeReviewCount > 0) "${it.recommendPercent}%" else "—" },
                  ),
                  CompareMetricRow("Employee Reviews", { it.employeeReviewCount.toDouble() }, { "${it.employeeReviewCount}" }),
                  CompareMetricRow("Parent Rating", { it.parentRating.takeIf { v -> v > 0 } }, { fmtScore(it.parentRating) }),
                  CompareMetricRow("Open Vacancies", { it.openVacanciesCount.toDouble() }, { "${it.openVacanciesCount}" }),
                )

                rows.forEach { row ->
                  val maxNumeric = comparedSchools.mapNotNull(row.numericValue).maxOrNull()
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp),
                  ) {
                    Text(
                      text = row.label,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.width(150.dp),
                    )
                    comparedSchools.forEach { item ->
                      val num = row.numericValue(item)
                      val isBest = maxNumeric != null && num != null && num == maxNumeric && comparedSchools.size >= 2 && maxNumeric > 0.0
                      Text(
                        text = row.displayValue(item),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isBest) FontWeight.Bold else FontWeight.Medium,
                        color = if (isBest) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(160.dp),
                      )
                    }
                  }
                  HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun fmtScore(v: Double): String =
  if (v > 0.0) String.format(Locale.US, "%.1f / 5.0", v) else "—"
