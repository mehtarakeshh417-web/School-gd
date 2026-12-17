package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.model.AiTaskState
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.SavedItem
import com.example.data.model.School
import com.example.data.model.SchoolBenefit
import com.example.data.model.SchoolWithLiveMetrics
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SchoolCard
import com.example.ui.components.SchoolLogoEmblem
import com.example.ui.components.SkeletonSchoolCard
import com.example.ui.viewmodel.SchoolFilterState
import com.example.ui.viewmodel.SchoolSortOption
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SchoolsScreen(
  schoolsState: UiState<List<SchoolWithLiveMetrics>>,
  benefits: List<SchoolBenefit>,
  filterState: SchoolFilterState,
  recentSearches: List<String>,
  savedSearchItems: List<SavedItem>,
  aiSearchState: AiTaskState,
  savedIds: Set<String>,
  comparedIds: List<String>,
  onUpdateFilter: ((SchoolFilterState) -> SchoolFilterState) -> Unit,
  onRecordSearch: (String) -> Unit,
  onSaveSearch: (String) -> Unit,
  onResetFilters: () -> Unit,
  onAiSearch: (String) -> Unit,
  onOpenSchool: (String) -> Unit,
  onOpenCompare: () -> Unit,
  onOpenMap: () -> Unit,
  onToggleSave: (SchoolWithLiveMetrics) -> Unit,
  onToggleCompare: (String) -> Unit,
  onAddSchool: (School) -> Unit,
  onImportStarterSchools: () -> Unit,
) {
  var showAddSheet by remember { mutableStateOf(false) }
  var stateMenuExpanded by remember { mutableStateOf(false) }
  var typeMenuExpanded by remember { mutableStateOf(false) }
  var benefitMenuExpanded by remember { mutableStateOf(false) }
  var sortMenuExpanded by remember { mutableStateOf(false) }
  var pageLimit by remember { mutableIntStateOf(10) }

  val allSchools = (schoolsState as? UiState.Success)?.data.orEmpty()
  val schoolIdsWithBenefit = remember(benefits, filterState.benefitCategory) {
    if (filterState.benefitCategory == "All") emptySet()
    else benefits.filter { it.category.equals(filterState.benefitCategory, ignoreCase = true) }
      .map { it.schoolId }
      .toSet()
  }

  val filtered = remember(allSchools, filterState, schoolIdsWithBenefit) {
    val q = filterState.query.trim().lowercase(Locale.ROOT)
    val matching = allSchools.filter { item ->
      val s = item.school
      val matchesQuery = q.isBlank() ||
        s.name.lowercase(Locale.ROOT).contains(q) ||
        s.city.lowercase(Locale.ROOT).contains(q) ||
        s.district.lowercase(Locale.ROOT).contains(q) ||
        s.state.lowercase(Locale.ROOT).contains(q) ||
        s.board.lowercase(Locale.ROOT).contains(q) ||
        s.pinCode.contains(q)
      val matchesBoard = filterState.board == "All" || s.board.equals(filterState.board, ignoreCase = true)
      val matchesType = filterState.schoolType == "All" || s.schoolType.equals(filterState.schoolType, ignoreCase = true)
      val matchesState = filterState.state == "All India" || s.state.equals(filterState.state, ignoreCase = true)
      val matchesRating = filterState.minRating <= 0.0 || item.overallRating >= filterState.minRating
      val matchesJobs = !filterState.onlyWithJobs || item.openVacanciesCount > 0
      val matchesBenefit = filterState.benefitCategory == "All" || schoolIdsWithBenefit.contains(s.id)
      matchesQuery && matchesBoard && matchesType && matchesState && matchesRating && matchesJobs && matchesBenefit
    }
    when (filterState.sortBy) {
      SchoolSortOption.TOP_RATED -> matching.sortedWith(
        compareByDescending<SchoolWithLiveMetrics> { it.overallRating }.thenByDescending { it.employeeReviewCount },
      )
      SchoolSortOption.MOST_REVIEWED -> matching.sortedByDescending { it.employeeReviewCount }
      SchoolSortOption.CULTURE_SCORE -> matching.sortedByDescending { it.cultureIndex.score }
      SchoolSortOption.OPEN_JOBS -> matching.sortedByDescending { it.openVacanciesCount }
      SchoolSortOption.NEWEST -> matching.sortedByDescending { it.school.createdAt?.seconds ?: 0L }
    }
  }

  val visibleSchools = remember(filtered, pageLimit) { filtered.take(pageLimit) }

  val autocompleteSuggestions = remember(allSchools, filterState.query) {
    val q = filterState.query.trim().lowercase(Locale.ROOT)
    if (q.length < 2) emptyList()
    else allSchools.filter {
      it.school.name.lowercase(Locale.ROOT).contains(q) ||
        it.school.city.lowercase(Locale.ROOT).contains(q) ||
        it.school.pinCode.startsWith(q)
    }.take(4)
  }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddSheet = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_school"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Add Indian school")
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 880.dp)
          .align(Alignment.TopCenter),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("School Directory", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
              Text(
                text = "28 States • 8 UTs • PIN code, Culture Index & Benefits filters",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              OutlinedButton(onClick = onOpenMap) {
                Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Map")
              }
              if (comparedIds.isNotEmpty()) {
                FilledTonalButton(
                  onClick = onOpenCompare,
                  modifier = Modifier.testTag("open_compare_button"),
                ) {
                  Icon(Icons.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("(${comparedIds.size})")
                }
              }
            }
          }
        }

        // Search + Recent + Saved Searches + AI Natural Search
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = filterState.query,
              onValueChange = { q -> onUpdateFilter { it.copy(query = q) } },
              placeholder = { Text("Name, city, district, state, or 6-digit PIN...") },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
              trailingIcon = {
                if (filterState.query.isNotBlank()) {
                  Row {
                    IconButton(onClick = { onSaveSearch(filterState.query) }) {
                      Icon(Icons.Filled.Bookmark, contentDescription = "Save search query")
                    }
                    IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                      Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                    }
                  }
                }
              },
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(onSearch = { onRecordSearch(filterState.query) }),
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("schools_search_input"),
            )

            if (autocompleteSuggestions.isNotEmpty()) {
              Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Column {
                  autocompleteSuggestions.forEach { s ->
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                          onRecordSearch(s.school.name)
                          onOpenSchool(s.school.id)
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      SchoolLogoEmblem(initials = s.school.logoInitials, modifier = Modifier.size(32.dp))
                      Text(s.school.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                      Text(
                        "${s.school.city} • ${s.school.board}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }

            if (recentSearches.isNotEmpty() || savedSearchItems.isNotEmpty()) {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(savedSearchItems, key = { "saved_${it.id}" }) { saved ->
                  AssistChip(
                    onClick = { onUpdateFilter { it.copy(query = saved.title) } },
                    leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    label = { Text(saved.title) },
                  )
                }
                items(recentSearches, key = { "rec_$it" }) { q ->
                  AssistChip(
                    onClick = { onUpdateFilter { it.copy(query = q) } },
                    label = { Text(q) },
                  )
                }
              }
            }

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              FilledTonalButton(
                onClick = {
                  val q = filterState.query.ifBlank { "Find CBSE schools in Bengaluru with good teacher reviews" }
                  onAiSearch(q)
                },
                modifier = Modifier.weight(1f),
              ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("AI Natural Search")
              }
              OutlinedButton(onClick = {
                pageLimit = 10
                onResetFilters()
              }) {
                Text("Clear All")
              }
            }

            when (aiSearchState) {
              AiTaskState.Loading -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                  Text("Interpreting natural-language search...", style = MaterialTheme.typography.bodySmall)
                }
              }
              is AiTaskState.Success -> {
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                  shape = MaterialTheme.shapes.small,
                ) {
                  Text(
                    text = "AI Filter: ${aiSearchState.text}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
              is AiTaskState.Error -> {
                Text(aiSearchState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
              }
              else -> Unit
            }
          }
        }

        // Board & Quick Toggle Filter Chips
        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
              FilterChip(
                selected = filterState.onlyWithJobs,
                onClick = { onUpdateFilter { it.copy(onlyWithJobs = !it.onlyWithJobs) } },
                label = { Text("Hiring Now") },
              )
            }
            item {
              FilterChip(
                selected = filterState.minRating >= 4.0,
                onClick = { onUpdateFilter { it.copy(minRating = if (it.minRating >= 4.0) 0.0 else 4.0) } },
                label = { Text("4.0+ ★") },
              )
            }
            val boards = listOf("All") + IndiaDirectoryData.boards
            items(boards) { board ->
              FilterChip(
                selected = filterState.board == board,
                onClick = { onUpdateFilter { it.copy(board = board) } },
                label = { Text(board) },
              )
            }
          }
        }

        // Dropdown Filters: State/UT, School Type, Benefit, Sort By
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              ExposedDropdownMenuBox(
                expanded = stateMenuExpanded,
                onExpandedChange = { stateMenuExpanded = !stateMenuExpanded },
                modifier = Modifier.weight(1f),
              ) {
                OutlinedTextField(
                  value = filterState.state,
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("State / UT") },
                  trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateMenuExpanded) },
                  modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = stateMenuExpanded, onDismissRequest = { stateMenuExpanded = false }) {
                  (listOf("All India") + IndiaDirectoryData.statesAndUTs).forEach { st ->
                    DropdownMenuItem(text = { Text(st) }, onClick = {
                      onUpdateFilter { it.copy(state = st) }
                      stateMenuExpanded = false
                    })
                  }
                }
              }

              ExposedDropdownMenuBox(
                expanded = typeMenuExpanded,
                onExpandedChange = { typeMenuExpanded = !typeMenuExpanded },
                modifier = Modifier.weight(1f),
              ) {
                OutlinedTextField(
                  value = filterState.schoolType,
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("Type") },
                  trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded) },
                  modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = typeMenuExpanded, onDismissRequest = { typeMenuExpanded = false }) {
                  (listOf("All") + IndiaDirectoryData.schoolTypes).forEach { tp ->
                    DropdownMenuItem(text = { Text(tp) }, onClick = {
                      onUpdateFilter { it.copy(schoolType = tp) }
                      typeMenuExpanded = false
                    })
                  }
                }
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              ExposedDropdownMenuBox(
                expanded = benefitMenuExpanded,
                onExpandedChange = { benefitMenuExpanded = !benefitMenuExpanded },
                modifier = Modifier.weight(1f),
              ) {
                OutlinedTextField(
                  value = filterState.benefitCategory,
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("Benefit Filter") },
                  trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = benefitMenuExpanded) },
                  modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = benefitMenuExpanded, onDismissRequest = { benefitMenuExpanded = false }) {
                  (listOf("All") + IndiaDirectoryData.benefitCategories).forEach { b ->
                    DropdownMenuItem(text = { Text(b) }, onClick = {
                      onUpdateFilter { it.copy(benefitCategory = b) }
                      benefitMenuExpanded = false
                    })
                  }
                }
              }

              ExposedDropdownMenuBox(
                expanded = sortMenuExpanded,
                onExpandedChange = { sortMenuExpanded = !sortMenuExpanded },
                modifier = Modifier.weight(1f),
              ) {
                OutlinedTextField(
                  value = filterState.sortBy.label,
                  onValueChange = {},
                  readOnly = true,
                  label = { Text("Sort By") },
                  trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sortMenuExpanded) },
                  modifier = Modifier.menuAnchor().fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                  SchoolSortOption.entries.forEach { opt ->
                    DropdownMenuItem(text = { Text(opt.label) }, onClick = {
                      onUpdateFilter { it.copy(sortBy = opt) }
                      sortMenuExpanded = false
                    })
                  }
                }
              }
            }
          }
        }

        // Results
        when (schoolsState) {
          UiState.Loading -> {
            items(3) { SkeletonSchoolCard() }
          }
          is UiState.Error -> {
            item {
              Text(schoolsState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
          }
          is UiState.Success -> {
            if (filtered.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = if (allSchools.isEmpty()) "No schools onboarded yet" else "No schools match these filters",
                  subtitle = if (allSchools.isEmpty()) {
                    "Add a school or import the starter Indian school directory to get started."
                  } else {
                    "Try clearing filters, browsing nearby Indian cities on the map, or adding this school to SchoolScope."
                  },
                  actionLabel = if (allSchools.isEmpty()) "Import Starter Directory" else "Add This School",
                  onAction = {
                    if (allSchools.isEmpty()) onImportStarterSchools() else showAddSheet = true
                  },
                )
              }
              if (allSchools.isNotEmpty()) {
                item {
                  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onResetFilters) { Text("Reset all filters") }
                    TextButton(onClick = onOpenMap) { Text("Explore regional map") }
                  }
                }
              }
            } else {
              item {
                Text(
                  text = "Showing ${visibleSchools.size} of ${filtered.size} schools",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              items(visibleSchools, key = { it.school.id }) { item ->
                SchoolCard(
                  item = item,
                  isSaved = savedIds.contains(item.school.id),
                  isCompared = comparedIds.contains(item.school.id),
                  onClick = { onOpenSchool(item.school.id) },
                  onToggleSave = { onToggleSave(item) },
                  onToggleCompare = { onToggleCompare(item.school.id) },
                )
              }
              if (visibleSchools.size < filtered.size) {
                item {
                  OutlinedButton(
                    onClick = { pageLimit += 10 },
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text("Load More (${filtered.size - visibleSchools.size} remaining)")
                  }
                }
              }
            }
          }
        }

        item { Spacer(Modifier.height(72.dp)) }
      }
    }
  }

  if (showAddSheet) {
    AddSchoolSheet(
      onDismiss = { showAddSheet = false },
      onSubmit = { school ->
        onAddSchool(school)
        showAddSheet = false
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSchoolSheet(
  onDismiss: () -> Unit,
  onSubmit: (School) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var city by remember { mutableStateOf("") }
  var district by remember { mutableStateOf("") }
  var state by remember { mutableStateOf("Karnataka") }
  var pinCode by remember { mutableStateOf("") }
  var address by remember { mutableStateOf("") }
  var board by remember { mutableStateOf("CBSE") }
  var schoolType by remember { mutableStateOf("Private") }
  var classesOffered by remember { mutableStateOf("Nursery - Class XII") }
  var estYear by remember { mutableStateOf("1995") }
  var website by remember { mutableStateOf("") }
  var contactEmail by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  var stateExpanded by remember { mutableStateOf(false) }
  var boardExpanded by remember { mutableStateOf(false) }
  var typeExpanded by remember { mutableStateOf(false) }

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
      Text("Add Indian School to Directory", style = MaterialTheme.typography.titleLarge)
      Text(
        "Schools appear immediately and can be claimed later via official verification.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("School Name *") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = city,
          onValueChange = { city = it },
          label = { Text("City *") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = district,
          onValueChange = { district = it },
          label = { Text("District *") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
          expanded = stateExpanded,
          onExpandedChange = { stateExpanded = !stateExpanded },
          modifier = Modifier.weight(1f),
        ) {
          OutlinedTextField(
            value = state,
            onValueChange = {},
            readOnly = true,
            label = { Text("State / UT *") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
            modifier = Modifier
              .menuAnchor()
              .fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = stateExpanded,
            onDismissRequest = { stateExpanded = false },
          ) {
            IndiaDirectoryData.statesAndUTs.forEach { st ->
              DropdownMenuItem(
                text = { Text(st) },
                onClick = { state = st; stateExpanded = false },
              )
            }
          }
        }
        OutlinedTextField(
          value = pinCode,
          onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinCode = it },
          label = { Text("PIN Code (6 digits) *") },
          singleLine = true,
          modifier = Modifier.weight(0.8f),
        )
      }
      OutlinedTextField(
        value = address,
        onValueChange = { address = it },
        label = { Text("Full Campus Address *") },
        modifier = Modifier.fillMaxWidth(),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
          expanded = boardExpanded,
          onExpandedChange = { boardExpanded = !boardExpanded },
          modifier = Modifier.weight(1f),
        ) {
          OutlinedTextField(
            value = board,
            onValueChange = {},
            readOnly = true,
            label = { Text("Board") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = boardExpanded) },
            modifier = Modifier
              .menuAnchor()
              .fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = boardExpanded,
            onDismissRequest = { boardExpanded = false },
          ) {
            IndiaDirectoryData.boards.forEach { b ->
              DropdownMenuItem(text = { Text(b) }, onClick = { board = b; boardExpanded = false })
            }
          }
        }
        ExposedDropdownMenuBox(
          expanded = typeExpanded,
          onExpandedChange = { typeExpanded = !typeExpanded },
          modifier = Modifier.weight(1f),
        ) {
          OutlinedTextField(
            value = schoolType,
            onValueChange = {},
            readOnly = true,
            label = { Text("Type") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
            modifier = Modifier
              .menuAnchor()
              .fillMaxWidth(),
          )
          ExposedDropdownMenu(
            expanded = typeExpanded,
            onDismissRequest = { typeExpanded = false },
          ) {
            IndiaDirectoryData.schoolTypes.forEach { t ->
              DropdownMenuItem(text = { Text(t) }, onClick = { schoolType = t; typeExpanded = false })
            }
          }
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = classesOffered,
          onValueChange = { classesOffered = it },
          label = { Text("Classes Offered") },
          singleLine = true,
          modifier = Modifier.weight(1.2f),
        )
        OutlinedTextField(
          value = estYear,
          onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) estYear = it },
          label = { Text("Est. Year") },
          singleLine = true,
          modifier = Modifier.weight(0.8f),
        )
      }
      OutlinedTextField(
        value = website,
        onValueChange = { website = it },
        label = { Text("Official Website (optional)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = contactEmail,
        onValueChange = { contactEmail = it },
        label = { Text("Official Email (optional)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      if (error != null) {
        Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }

      Button(
        onClick = {
          val yr = estYear.toLongOrNull() ?: 2000L
          when {
            name.trim().length < 2 -> error = "Enter a valid school name."
            city.trim().length < 2 || district.trim().length < 2 -> error = "Enter city and district."
            !pinCode.matches(Regex("^[0-9]{6}$")) -> error = "PIN code must be exactly 6 digits."
            address.trim().length < 4 -> error = "Enter full address."
            yr !in 1800L..2030L -> error = "Establishment year must be between 1800 and 2030."
            else -> {
              onSubmit(
                School(
                  name = name.trim(),
                  city = city.trim(),
                  district = district.trim(),
                  state = state,
                  pinCode = pinCode,
                  address = address.trim(),
                  board = board,
                  schoolType = schoolType,
                  classesOffered = classesOffered.trim().ifBlank { "Nursery - Class XII" },
                  establishedYear = yr,
                  website = website.trim(),
                  contactEmail = contactEmail.trim(),
                ),
              )
            }
          }
        },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Add School")
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}
