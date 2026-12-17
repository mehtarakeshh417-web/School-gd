package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.School
import com.example.data.model.SchoolReview
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.StarRatingSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteReviewScreen(
  schools: List<School>,
  preselectedSchoolId: String?,
  onSubmitReview: (SchoolReview) -> Unit,
  onAddSchoolFirst: () -> Unit,
  onBack: () -> Unit,
) {
  val initialSchool = remember(schools, preselectedSchoolId) {
    schools.firstOrNull { it.id == preselectedSchoolId } ?: schools.firstOrNull()
  }
  var currentStep by remember { mutableIntStateOf(1) }

  // Step 1: Context
  var selectedSchool by remember(initialSchool) { mutableStateOf(initialSchool) }
  var schoolMenuOpen by remember { mutableStateOf(false) }
  var reviewerStatus by remember { mutableStateOf("Current Employee") }
  var designation by remember { mutableStateOf(IndiaDirectoryData.designations.first()) }
  var designationOpen by remember { mutableStateOf(false) }
  var duration by remember { mutableStateOf(IndiaDirectoryData.durations[1]) }
  var durationOpen by remember { mutableStateOf(false) }
  var employmentType by remember { mutableStateOf("Permanent") }
  var empTypeOpen by remember { mutableStateOf(false) }
  var reviewTitle by remember { mutableStateOf("") }

  // Step 2: Core 7 + Optional 10 Educator Dimensions
  var overallRating by remember { mutableIntStateOf(4) }
  var workLifeRating by remember { mutableIntStateOf(4) }
  var salaryRating by remember { mutableIntStateOf(3) }
  var managementRating by remember { mutableIntStateOf(4) }
  var careerGrowthRating by remember { mutableIntStateOf(4) }
  var workEnvRating by remember { mutableIntStateOf(4) }
  var jobSecurityRating by remember { mutableIntStateOf(4) }

  var includeExtended by remember { mutableStateOf(false) }
  var workloadRating by remember { mutableIntStateOf(4) }
  var autonomyRating by remember { mutableIntStateOf(4) }
  var studentBehaviourRating by remember { mutableIntStateOf(4) }
  var parentInteractionRating by remember { mutableIntStateOf(4) }
  var staffCoopRating by remember { mutableIntStateOf(4) }
  var leavePolicyRating by remember { mutableIntStateOf(4) }
  var salaryRegularityRating by remember { mutableIntStateOf(4) }
  var profDevRating by remember { mutableIntStateOf(4) }
  var politicsRating by remember { mutableIntStateOf(3) }
  var staffFacilitiesRating by remember { mutableIntStateOf(4) }

  // Step 3: Pros, Cons, Advice
  var pros by remember { mutableStateOf("") }
  var cons by remember { mutableStateOf("") }
  var advice by remember { mutableStateOf("") }
  var recommends by remember { mutableStateOf(true) }

  // Step 4: Optional Compensation + Preview
  var optionalSalaryInr by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  val piiWarnings = remember(reviewTitle, pros, cons, advice) {
    IndiaDirectoryData.detectPiiWarnings(reviewTitle, pros, cons, advice)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Write Anonymous Review (Step $currentStep/4)") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(16.dp)
          .widthIn(max = 780.dp)
          .align(Alignment.TopCenter),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (schools.isEmpty()) {
          EmptyStateBanner(
            title = "Add or import a school first",
            subtitle = "Choose an Indian school from the directory before submitting your anonymous review.",
            actionLabel = "Go to Schools",
            onAction = onAddSchoolFirst,
          )
        } else {
          // Wizard Progress Header
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(
              progress = { currentStep / 4f },
              modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
              listOf(1 to "School & Role", 2 to "Ratings", 3 to "Feedback", 4 to "Salary & Post").forEach { (step, label) ->
                FilterChip(
                  selected = currentStep == step,
                  onClick = { currentStep = step },
                  label = { Text(label, maxLines = 1) },
                )
              }
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
              Text(
                "Your name, email, and phone number are NEVER displayed publicly. Reviews undergo automated PII checks.",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }

          when (currentStep) {
            1 -> {
              ExposedDropdownMenuBox(expanded = schoolMenuOpen, onExpandedChange = { schoolMenuOpen = !schoolMenuOpen }) {
                OutlinedTextField(
                  value = selectedSchool?.let { "${it.name} (${it.city})" } ?: "",
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("Select School *") },
                  trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = schoolMenuOpen) },
                  modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = schoolMenuOpen, onDismissRequest = { schoolMenuOpen = false }) {
                  schools.forEach { school ->
                    DropdownMenuItem(
                      text = { Text("${school.name} • ${school.city}") },
                      onClick = { selectedSchool = school; schoolMenuOpen = false },
                    )
                  }
                }
              }

              OutlinedTextField(
                value = reviewTitle,
                onValueChange = { reviewTitle = it },
                label = { Text("Review Headline (optional, e.g., Supportive CBSE Academics)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
              )

              Text("Your Relationship to School", style = MaterialTheme.typography.titleSmall)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Current Employee", "Former Employee", "Parent").forEach { status ->
                  FilterChip(
                    selected = reviewerStatus == status,
                    onClick = {
                      reviewerStatus = status
                      if (status == "Parent") designation = "Parent"
                      else if (designation == "Parent") designation = IndiaDirectoryData.designations.first()
                    },
                    label = { Text(status) },
                  )
                }
              }

              if (reviewerStatus != "Parent") {
                ExposedDropdownMenuBox(expanded = designationOpen, onExpandedChange = { designationOpen = !designationOpen }) {
                  OutlinedTextField(
                    value = designation,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Job Designation *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = designationOpen) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                  )
                  ExposedDropdownMenu(expanded = designationOpen, onDismissRequest = { designationOpen = false }) {
                    IndiaDirectoryData.designations.forEach { role ->
                      DropdownMenuItem(text = { Text(role) }, onClick = { designation = role; designationOpen = false })
                    }
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                  ExposedDropdownMenuBox(
                    expanded = durationOpen,
                    onExpandedChange = { durationOpen = !durationOpen },
                    modifier = Modifier.weight(1f),
                  ) {
                    OutlinedTextField(
                      value = duration,
                      onValueChange = {},
                      readOnly = true,
                      label = { Text("Duration") },
                      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = durationOpen) },
                      modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = durationOpen, onDismissRequest = { durationOpen = false }) {
                      IndiaDirectoryData.durations.forEach { d ->
                        DropdownMenuItem(text = { Text(d) }, onClick = { duration = d; durationOpen = false })
                      }
                    }
                  }

                  ExposedDropdownMenuBox(
                    expanded = empTypeOpen,
                    onExpandedChange = { empTypeOpen = !empTypeOpen },
                    modifier = Modifier.weight(1f),
                  ) {
                    OutlinedTextField(
                      value = employmentType,
                      onValueChange = {},
                      readOnly = true,
                      label = { Text("Type") },
                      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empTypeOpen) },
                      modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = empTypeOpen, onDismissRequest = { empTypeOpen = false }) {
                      IndiaDirectoryData.employmentTypes.forEach { t ->
                        DropdownMenuItem(text = { Text(t) }, onClick = { employmentType = t; empTypeOpen = false })
                      }
                    }
                  }
                }
              }
            }

            2 -> {
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("Core Workplace Ratings", style = MaterialTheme.typography.titleMedium)
                  StarRatingSelector("Overall Rating", overallRating, { overallRating = it })
                  StarRatingSelector("Work-Life Balance", workLifeRating, { workLifeRating = it })
                  StarRatingSelector("Salary & Benefits", salaryRating, { salaryRating = it })
                  StarRatingSelector("Management Behaviour", managementRating, { managementRating = it })
                  StarRatingSelector("Career Growth", careerGrowthRating, { careerGrowthRating = it })
                  StarRatingSelector("Work Environment", workEnvRating, { workEnvRating = it })
                  StarRatingSelector("Job Security", jobSecurityRating, { jobSecurityRating = it })
                }
              }

              if (reviewerStatus != "Parent") {
                OutlinedButton(
                  onClick = { includeExtended = !includeExtended },
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Icon(
                    imageVector = if (includeExtended) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                  )
                  Text(if (includeExtended) "Hide 10 Extended Educator Dimensions" else "Add 10 Detailed Educator Dimensions (Feeds Culture Index)")
                }

                AnimatedVisibility(visible = includeExtended) {
                  Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      Text("Detailed School Culture Dimensions", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                      StarRatingSelector("Teaching Workload", workloadRating, { workloadRating = it })
                      StarRatingSelector("Teaching Autonomy", autonomyRating, { autonomyRating = it })
                      StarRatingSelector("Student Behaviour", studentBehaviourRating, { studentBehaviourRating = it })
                      StarRatingSelector("Parent Interaction", parentInteractionRating, { parentInteractionRating = it })
                      StarRatingSelector("Staff Cooperation", staffCoopRating, { staffCoopRating = it })
                      StarRatingSelector("Leave Policies", leavePolicyRating, { leavePolicyRating = it })
                      StarRatingSelector("Salary Regularity", salaryRegularityRating, { salaryRegularityRating = it })
                      StarRatingSelector("Professional Development", profDevRating, { profDevRating = it })
                      StarRatingSelector("Fairness & Low Politics", politicsRating, { politicsRating = it })
                      StarRatingSelector("Staff Room & Campus Facilities", staffFacilitiesRating, { staffFacilitiesRating = it })
                    }
                  }
                }
              }
            }

            3 -> {
              OutlinedTextField(
                value = pros,
                onValueChange = { pros = it },
                label = { Text("Pros — What works well at this school? *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("review_pros_input"),
              )
              OutlinedTextField(
                value = cons,
                onValueChange = { cons = it },
                label = { Text("Cons — What challenges or pain points exist? *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("review_cons_input"),
              )
              OutlinedTextField(
                value = advice,
                onValueChange = { advice = it },
                label = { Text("Advice to School Management (optional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("Would you recommend this school to a friend?", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(checked = recommends, onCheckedChange = { recommends = it })
              }

              if (piiWarnings.isNotEmpty()) {
                Surface(
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                  shape = MaterialTheme.shapes.small,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                    Text(
                      piiWarnings.joinToString("\n") + "\nSubmitting with PII will hold the review in moderation.",
                      style = MaterialTheme.typography.bodySmall,
                    )
                  }
                }
              }
            }

            4 -> {
              if (reviewerStatus != "Parent") {
                OutlinedTextField(
                  value = optionalSalaryInr,
                  onValueChange = { if (it.all(Char::isDigit)) optionalSalaryInr = it },
                  label = { Text("Optional Monthly Take-Home Salary in INR") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
              Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text("Review Preview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  Text("School: ${selectedSchool?.name ?: "—"}", style = MaterialTheme.typography.bodyMedium)
                  Text("Role: ${if (reviewerStatus == "Parent") "Parent" else designation} ($reviewerStatus) • Anonymous", style = MaterialTheme.typography.bodySmall)
                  Text("Overall: $overallRating/5 ★ • Recommends: ${if (recommends) "Yes" else "No"}", style = MaterialTheme.typography.bodySmall)
                  if (pros.isNotBlank()) Text("Pros: ${pros.take(120)}", style = MaterialTheme.typography.bodySmall)
                  if (cons.isNotBlank()) Text("Cons: ${cons.take(120)}", style = MaterialTheme.typography.bodySmall)
                }
              }
            }
          }

          if (validationError != null) {
            Text(validationError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
          }

          // Wizard Step Navigation
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            if (currentStep > 1) {
              OutlinedButton(
                onClick = { validationError = null; currentStep -= 1 },
                modifier = Modifier.weight(1f),
              ) {
                Text("Previous")
              }
            }
            if (currentStep < 4) {
              Button(
                onClick = {
                  validationError = null
                  if (currentStep == 1 && selectedSchool == null) {
                    validationError = "Please select a school."
                  } else if (currentStep == 3 && (pros.trim().length < 5 || cons.trim().length < 5)) {
                    validationError = "Please enter at least 5 characters for both Pros and Cons."
                  } else {
                    currentStep += 1
                  }
                },
                modifier = Modifier.weight(1f),
              ) {
                Text("Next Step")
              }
            } else {
              Button(
                onClick = {
                  val school = selectedSchool
                  when {
                    school == null -> validationError = "Please select a school."
                    pros.trim().length < 5 -> {
                      validationError = "Please enter Pros (at least 5 characters)."
                      currentStep = 3
                    }
                    cons.trim().length < 5 -> {
                      validationError = "Please enter Cons (at least 5 characters)."
                      currentStep = 3
                    }
                    else -> {
                      validationError = null
                      val isEmp = reviewerStatus != "Parent"
                      onSubmitReview(
                        SchoolReview(
                          schoolId = school.id,
                          schoolName = school.name,
                          employeeReview = isEmp,
                          employeeStatus = reviewerStatus,
                          designation = if (!isEmp) "Parent" else designation,
                          employmentDuration = if (!isEmp) "Parent" else duration,
                          employmentType = if (!isEmp) "Parent" else employmentType,
                          title = reviewTitle.trim(),
                          overallRating = overallRating.toLong(),
                          workLifeRating = workLifeRating.toLong(),
                          salaryRating = salaryRating.toLong(),
                          managementRating = managementRating.toLong(),
                          careerGrowthRating = careerGrowthRating.toLong(),
                          workEnvironmentRating = workEnvRating.toLong(),
                          jobSecurityRating = jobSecurityRating.toLong(),
                          workloadRating = if (isEmp && includeExtended) workloadRating.toLong() else null,
                          autonomyRating = if (isEmp && includeExtended) autonomyRating.toLong() else null,
                          studentBehaviourRating = if (isEmp && includeExtended) studentBehaviourRating.toLong() else null,
                          parentInteractionRating = if (isEmp && includeExtended) parentInteractionRating.toLong() else null,
                          staffCooperationRating = if (isEmp && includeExtended) staffCoopRating.toLong() else null,
                          leavePolicyRating = if (isEmp && includeExtended) leavePolicyRating.toLong() else null,
                          salaryRegularityRating = if (isEmp && includeExtended) salaryRegularityRating.toLong() else null,
                          profDevRating = if (isEmp && includeExtended) profDevRating.toLong() else null,
                          politicsRating = if (isEmp && includeExtended) politicsRating.toLong() else null,
                          staffFacilitiesRating = if (isEmp && includeExtended) staffFacilitiesRating.toLong() else null,
                          pros = pros.trim(),
                          cons = cons.trim(),
                          adviceToManagement = advice.trim(),
                          recommendsSchool = recommends,
                          optionalMonthlyInr = optionalSalaryInr.toLongOrNull(),
                          piiFlagged = piiWarnings.isNotEmpty(),
                        ),
                      )
                    }
                  }
                },
                modifier = Modifier
                  .weight(1f)
                  .height(50.dp)
                  .testTag("submit_review_button"),
              ) {
                Text("Submit Anonymous Review")
              }
            }
          }

          if (currentStep < 4) {
            TextButton(
              onClick = { currentStep = 4 },
              modifier = Modifier.align(Alignment.End),
            ) {
              Text("Jump to Review & Submit")
            }
          }
          Spacer(Modifier.height(24.dp))
        }
      }
    }
  }
}
