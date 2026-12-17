package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AiTaskState
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.SalaryReport
import com.example.data.model.School
import com.example.data.model.SchoolBenefit
import com.example.data.model.UiState
import com.example.ui.components.AiInsightCard
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SalaryRangeVisual

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalariesScreen(
  salariesState: UiState<List<SalaryReport>>,
  schools: List<School>,
  benefits: List<SchoolBenefit>,
  aiSalaryState: AiTaskState,
  onGenerateAiSalaryInsights: (List<SalaryReport>, String) -> Unit,
  onSubmitSalary: (SalaryReport, () -> Unit) -> Unit,
  onGoToSchools: () -> Unit,
) {
  var activeTab by remember { mutableIntStateOf(0) }
  var selectedRole by remember { mutableStateOf("All") }
  var selectedState by remember { mutableStateOf("All India") }
  var stateExpanded by remember { mutableStateOf(false) }
  var showSubmitSheet by remember { mutableStateOf(false) }

  // Interactive Salary Calculator state
  var calcRole by remember { mutableStateOf(IndiaDirectoryData.designations.first()) }
  var calcRoleOpen by remember { mutableStateOf(false) }
  var calcCity by remember { mutableStateOf("All Cities") }
  var calcCityOpen by remember { mutableStateOf(false) }
  var calcBoard by remember { mutableStateOf("All Boards") }
  var calcBoardOpen by remember { mutableStateOf(false) }
  var calcMinExp by remember { mutableStateOf("0") }

  val schoolById = remember(schools) { schools.associateBy { it.id } }
  val allSalaries = (salariesState as? UiState.Success)?.data.orEmpty()
  val filtered = remember(allSalaries, selectedRole, selectedState) {
    allSalaries.filter { s ->
      (selectedRole == "All" || s.designation.equals(selectedRole, ignoreCase = true)) &&
        (selectedState == "All India" || s.state.equals(selectedState, ignoreCase = true))
    }
  }

  val sortedAmounts = remember(filtered) { filtered.map { it.monthlySalaryInr }.sorted() }
  val medianInr = remember(sortedAmounts) { if (sortedAmounts.isEmpty()) 0L else sortedAmounts[sortedAmounts.size / 2] }
  val minInr = sortedAmounts.firstOrNull() ?: 0L
  val maxInr = sortedAmounts.lastOrNull() ?: 0L

  val calcMatches = remember(allSalaries, schoolById, calcRole, calcCity, calcBoard, calcMinExp) {
    val exp = calcMinExp.toLongOrNull() ?: 0L
    allSalaries.filter { sal ->
      val board = schoolById[sal.schoolId]?.board ?: ""
      sal.designation.equals(calcRole, ignoreCase = true) &&
        sal.experienceYears >= exp &&
        (calcCity == "All Cities" || sal.city.equals(calcCity, ignoreCase = true)) &&
        (calcBoard == "All Boards" || board.equals(calcBoard, ignoreCase = true))
    }
  }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showSubmitSheet = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_salary"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Share salary anonymously")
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
        TabRow(selectedTabIndex = activeTab) {
          Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Explorer (${filtered.size})") })
          Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Calculator") })
          Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Benefits (${benefits.size})") })
        }

        when (activeTab) {
          0 -> LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              Column {
                Text("Indian School Salary Intelligence", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                  "Compare monthly INR & annual CTC across PRT, TGT, PGT, Principal & staff roles.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val roles = listOf("All") + IndiaDirectoryData.designations
                items(roles) { role ->
                  FilterChip(
                    selected = selectedRole == role,
                    onClick = { selectedRole = role },
                    label = { Text(role) },
                  )
                }
              }
            }

            item {
              ExposedDropdownMenuBox(expanded = stateExpanded, onExpandedChange = { stateExpanded = !stateExpanded }) {
                OutlinedTextField(
                  value = selectedState,
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("Filter by State / UT") },
                  trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                  modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = stateExpanded, onDismissRequest = { stateExpanded = false }) {
                  (listOf("All India") + IndiaDirectoryData.statesAndUTs).forEach { st ->
                    DropdownMenuItem(text = { Text(st) }, onClick = { selectedState = st; stateExpanded = false })
                  }
                }
              }
            }

            if (filtered.isNotEmpty()) {
              item {
                Card(
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val verifiedCnt = filtered.count { it.verified }
                    val selfReportedCnt = filtered.size - verifiedCnt
                    Text("Monthly Pay Benchmark (${filtered.size} reports)", style = MaterialTheme.typography.titleMedium)
                    Text(
                      "Verified Employer: $verifiedCnt • Self-Reported Staff: $selfReportedCnt",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SalaryRangeVisual(minInr = minInr, medianInr = medianInr, maxInr = maxInr)

                    val junior = filtered.filter { it.experienceYears <= 2 }.map { it.monthlySalaryInr }
                    val mid = filtered.filter { it.experienceYears in 3..7 }.map { it.monthlySalaryInr }
                    val senior = filtered.filter { it.experienceYears >= 8 }.map { it.monthlySalaryInr }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                      ExpBucketChip("0–2 yrs", junior, Modifier.weight(1f))
                      ExpBucketChip("3–7 yrs", mid, Modifier.weight(1f))
                      ExpBucketChip("8+ yrs", senior, Modifier.weight(1f))
                    }
                  }
                }
              }

              item {
                AiInsightCard(
                  title = "AI Salary Trend Insights",
                  state = aiSalaryState,
                  actionLabel = "Analyze ${filtered.size} Salary Reports",
                  onGenerate = { onGenerateAiSalaryInsights(filtered, "$selectedRole • $selectedState") },
                )
              }
            }

            when (salariesState) {
              UiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                  CircularProgressIndicator()
                }
              }
              is UiState.Error -> item {
                Text(salariesState.message, color = MaterialTheme.colorScheme.error)
              }
              is UiState.Success -> {
                if (filtered.isEmpty()) {
                  item {
                    EmptyStateBanner(
                      title = "No salary reports yet",
                      subtitle = "Share your school compensation anonymously in INR to help fellow teachers benchmark fair pay.",
                      actionLabel = if (schools.isEmpty()) "Onboard a School First" else "Share Salary",
                      onAction = { if (schools.isEmpty()) onGoToSchools() else showSubmitSheet = true },
                    )
                  }
                } else {
                  items(filtered, key = { it.id }) { sal ->
                    SalaryRecordCard(sal)
                  }
                }
              }
            }

            item { Spacer(Modifier.height(72.dp)) }
          }

          // Interactive Salary Calculator
          1 -> LazyColumn(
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
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Text("Interactive Teacher Salary Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  Text(
                    "Computes real ranges strictly from submitted database salary entries — never simulated averages.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )

                  ExposedDropdownMenuBox(expanded = calcRoleOpen, onExpandedChange = { calcRoleOpen = !calcRoleOpen }) {
                    OutlinedTextField(
                      value = calcRole,
                      onValueChange = {},
                      readOnly = true,
                      label = { Text("Designation") },
                      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = calcRoleOpen) },
                      modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = calcRoleOpen, onDismissRequest = { calcRoleOpen = false }) {
                      IndiaDirectoryData.designations.forEach { role ->
                        DropdownMenuItem(text = { Text(role) }, onClick = { calcRole = role; calcRoleOpen = false })
                      }
                    }
                  }

                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ExposedDropdownMenuBox(expanded = calcCityOpen, onExpandedChange = { calcCityOpen = !calcCityOpen }, modifier = Modifier.weight(1f)) {
                      OutlinedTextField(
                        value = calcCity,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("City") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = calcCityOpen) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                      )
                      ExposedDropdownMenu(expanded = calcCityOpen, onDismissRequest = { calcCityOpen = false }) {
                        (listOf("All Cities") + IndiaDirectoryData.popularCities).forEach { c ->
                          DropdownMenuItem(text = { Text(c) }, onClick = { calcCity = c; calcCityOpen = false })
                        }
                      }
                    }

                    ExposedDropdownMenuBox(expanded = calcBoardOpen, onExpandedChange = { calcBoardOpen = !calcBoardOpen }, modifier = Modifier.weight(1f)) {
                      OutlinedTextField(
                        value = calcBoard,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Board") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = calcBoardOpen) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                      )
                      ExposedDropdownMenu(expanded = calcBoardOpen, onDismissRequest = { calcBoardOpen = false }) {
                        (listOf("All Boards") + IndiaDirectoryData.boards).forEach { b ->
                          DropdownMenuItem(text = { Text(b) }, onClick = { calcBoard = b; calcBoardOpen = false })
                        }
                      }
                    }
                  }

                  OutlinedTextField(
                    value = calcMinExp,
                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) calcMinExp = it },
                    label = { Text("Minimum Years of Experience") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }

            item {
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("Calculated Compensation Estimate", style = MaterialTheme.typography.titleMedium)
                  if (calcMatches.isEmpty()) {
                    Text(
                      "No matching salary reports found for $calcRole ($calcCity, $calcBoard, ${calcMinExp.ifBlank { "0" }}+ yrs). Submit an entry or widen your criteria.",
                      style = MaterialTheme.typography.bodySmall,
                    )
                  } else {
                    val vals = calcMatches.map { it.monthlySalaryInr }.sorted()
                    val med = vals[vals.size / 2]
                    val verCount = calcMatches.count { it.verified }
                    Text(
                      text = "${IndiaDirectoryData.formatInr(med)} / month median (${IndiaDirectoryData.formatInr(med * 12L)} est. CTC)",
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    SalaryRangeVisual(minInr = vals.first(), medianInr = med, maxInr = vals.last())
                    Text(
                      "Sample size: ${calcMatches.size} reports ($verCount verified, ${calcMatches.size - verCount} self-reported) • Reporting window: All active submissions",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }

          // Benefits Comparison across Schools
          else -> LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            item {
              Text("School Benefits Comparison", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(
                "Compare verified employer perks vs anonymous employee-reported benefits across Indian schools.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (benefits.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = "No benefits reported yet",
                  subtitle = "Open any school profile → Benefits tab to confirm or report PF, Gratuity, Leaves, Medical Insurance, or Ward Fee Concessions.",
                  actionLabel = "Browse Schools",
                  onAction = onGoToSchools,
                )
              }
            } else {
              items(benefits, key = { it.id }) { b ->
                Card(
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("${b.schoolName} • ${b.category}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                      Surface(
                        color = if (b.employerConfirmed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.small,
                      ) {
                        Text(
                          if (b.employerConfirmed) "Verified" else "Reported",
                          style = MaterialTheme.typography.labelSmall,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                      }
                    }
                    Text(b.details, style = MaterialTheme.typography.bodySmall)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showSubmitSheet) {
    SubmitSalarySheet(
      schools = schools,
      onDismiss = { showSubmitSheet = false },
      onSubmit = { sal ->
        onSubmitSalary(sal) { showSubmitSheet = false }
      },
    )
  }
}

@Composable
private fun ExpBucketChip(
  label: String,
  amounts: List<Long>,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(
        text = if (amounts.isNotEmpty()) IndiaDirectoryData.formatInr(amounts.average().toLong()) else "—",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitSalarySheet(
  schools: List<School>,
  onDismiss: () -> Unit,
  onSubmit: (SalaryReport) -> Unit,
) {
  var selectedSchool by remember(schools) { mutableStateOf(schools.firstOrNull()) }
  var schoolExpanded by remember { mutableStateOf(false) }
  var designation by remember { mutableStateOf(IndiaDirectoryData.designations.first()) }
  var roleExpanded by remember { mutableStateOf(false) }
  var expYears by remember { mutableStateOf("3") }
  var monthlyInr by remember { mutableStateOf("") }
  var annualCtc by remember { mutableStateOf("") }
  var empType by remember { mutableStateOf("Permanent") }
  var empTypeExpanded by remember { mutableStateOf(false) }
  var benefits by remember { mutableStateOf("") }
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
      Text("Share School Salary Anonymously", style = MaterialTheme.typography.titleLarge)

      if (schools.isEmpty()) {
        Text("Please add or import a school first before reporting a salary.", color = MaterialTheme.colorScheme.error)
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

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = expYears,
            onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) expYears = it },
            label = { Text("Exp (Years) *") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          ExposedDropdownMenuBox(expanded = empTypeExpanded, onExpandedChange = { empTypeExpanded = !empTypeExpanded }, modifier = Modifier.weight(1.3f)) {
            OutlinedTextField(
              value = empType,
              onValueChange = {},
              readOnly = true,
              label = { Text("Type") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empTypeExpanded) },
              modifier = Modifier.menuAnchor().fillMaxWidth(),
            )
            ExposedDropdownMenu(expanded = empTypeExpanded, onDismissRequest = { empTypeExpanded = false }) {
              IndiaDirectoryData.employmentTypes.forEach { t ->
                DropdownMenuItem(text = { Text(t) }, onClick = { empType = t; empTypeExpanded = false })
              }
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = monthlyInr,
            onValueChange = { if (it.all(Char::isDigit)) monthlyInr = it },
            label = { Text("Monthly INR *") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = annualCtc,
            onValueChange = { if (it.all(Char::isDigit)) annualCtc = it },
            label = { Text("Annual CTC (opt)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        OutlinedTextField(
          value = benefits,
          onValueChange = { benefits = it },
          label = { Text("Benefits (PF, Gratuity, Fee Concession, Housing)") },
          modifier = Modifier.fillMaxWidth(),
        )

        if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

        Button(
          onClick = {
            val s = selectedSchool
            val m = monthlyInr.toLongOrNull() ?: 0L
            val exp = expYears.toLongOrNull() ?: 0L
            val ctc = annualCtc.toLongOrNull() ?: (m * 12L)
            when {
              s == null -> error = "Select a school."
              m !in 1000L..2000000L -> error = "Enter valid monthly INR (₹1,000 – ₹20,00,000)."
              else -> onSubmit(
                SalaryReport(
                  schoolId = s.id,
                  schoolName = s.name,
                  city = s.city,
                  state = s.state,
                  designation = designation,
                  experienceYears = exp,
                  monthlySalaryInr = m,
                  annualCtcInr = ctc.coerceAtLeast(12000L),
                  employmentType = empType,
                  benefits = benefits.trim(),
                ),
              )
            }
          },
          modifier = Modifier.fillMaxWidth(),
        ) { Text("Submit Salary Report") }
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}
