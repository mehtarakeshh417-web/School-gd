package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.IndianCityHub
import com.example.data.model.SchoolWithLiveMetrics
import com.example.ui.components.BoardChip
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.RatingPill
import com.example.ui.components.SchoolLogoEmblem
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SchoolMapScreen(
  schoolsWithMetrics: List<SchoolWithLiveMetrics>,
  onOpenSchool: (String) -> Unit,
  onShowMessage: (String) -> Unit,
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  var selectedCityHub by remember { mutableStateOf<IndianCityHub?>(null) }
  var selectedBoard by remember { mutableStateOf("All") }
  var pinQuery by remember { mutableStateOf("") }
  var minRating by remember { mutableDoubleStateOf(0.0) }

  val filteredSchools = remember(schoolsWithMetrics, selectedCityHub, selectedBoard, pinQuery, minRating) {
    val pin = pinQuery.trim()
    schoolsWithMetrics.filter { item ->
      val s = item.school
      val matchCity = selectedCityHub == null ||
        s.city.equals(selectedCityHub!!.city, ignoreCase = true) ||
        s.state.equals(selectedCityHub!!.state, ignoreCase = true)
      val matchBoard = selectedBoard == "All" || s.board.equals(selectedBoard, ignoreCase = true)
      val matchPin = pin.isBlank() || s.pinCode.startsWith(pin)
      val matchRating = minRating <= 0.0 || item.overallRating >= minRating
      matchCity && matchBoard && matchPin && matchRating
    }
  }

  val hubCounts = remember(schoolsWithMetrics) {
    IndiaDirectoryData.cityHubs.associateWith { hub ->
      schoolsWithMetrics.count {
        it.school.city.equals(hub.city, ignoreCase = true) || it.school.state.equals(hub.state, ignoreCase = true)
      }
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("India School Discovery Map") },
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
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 880.dp)
          .align(Alignment.TopCenter),
      ) {
        item {
          Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Regional Educational Hubs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(
                "Tap a city cluster below to filter schools in that region, or launch native device Maps on any school address.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              IndiaRegionalCanvas(
                hubCounts = hubCounts,
                selectedHub = selectedCityHub,
              )

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                FilterChip(
                  selected = selectedCityHub == null,
                  onClick = { selectedCityHub = null },
                  label = { Text("All India (${schoolsWithMetrics.size})") },
                )
                IndiaDirectoryData.cityHubs.forEach { hub ->
                  val count = hubCounts[hub] ?: 0
                  FilterChip(
                    selected = selectedCityHub?.city == hub.city,
                    onClick = {
                      selectedCityHub = if (selectedCityHub?.city == hub.city) null else hub
                    },
                    label = { Text("${hub.city} ($count)") },
                  )
                }
              }
            }
          }
        }

        // Map Filters: PIN, Board, Rating
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = pinQuery,
              onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pinQuery = it },
              label = { Text("Filter by 6-digit Indian PIN code prefix") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("map_pin_input"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              item {
                FilterChip(
                  selected = minRating >= 4.0,
                  onClick = { minRating = if (minRating >= 4.0) 0.0 else 4.0 },
                  label = { Text("4.0+ ★ Only") },
                )
              }
              items(listOf("All") + IndiaDirectoryData.boards) { b ->
                FilterChip(
                  selected = selectedBoard == b,
                  onClick = { selectedBoard = b },
                  label = { Text(b) },
                )
              }
            }
          }
        }

        if (filteredSchools.isEmpty()) {
          item {
            EmptyStateBanner(
              title = "No schools in this map filter",
              subtitle = "Select \"All India\" or clear the PIN code filter to view all onboarded institutions.",
              actionLabel = "Show All Regions",
              onAction = {
                selectedCityHub = null
                selectedBoard = "All"
                pinQuery = ""
                minRating = 0.0
              },
            )
          }
        } else {
          items(filteredSchools, key = { it.school.id }) { item ->
            val s = item.school
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenSchool(s.id) },
            ) {
              Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  SchoolLogoEmblem(initials = s.logoInitials)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(s.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                      Text(
                        "${s.address}, ${s.city} ${s.pinCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  RatingPill(rating = item.overallRating, reviewCount = item.employeeReviewCount)
                  BoardChip(s.board)
                  BoardChip(s.schoolType)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                  Button(
                    onClick = { onOpenSchool(s.id) },
                    modifier = Modifier.weight(1f),
                  ) {
                    Text("Open Profile")
                  }
                  OutlinedButton(
                    onClick = {
                      val query = Uri.encode("${s.name}, ${s.address}, ${s.city} ${s.pinCode}, India")
                      val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query"))
                      try {
                        context.startActivity(intent)
                      } catch (_: ActivityNotFoundException) {
                        onShowMessage("No maps application installed on this device.")
                      }
                    },
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Open in Maps")
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun IndiaRegionalCanvas(
  hubCounts: Map<IndianCityHub, Int>,
  selectedHub: IndianCityHub?,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val accent = MaterialTheme.colorScheme.tertiary
  val outlineColor = MaterialTheme.colorScheme.outline

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, outlineColor),
    modifier = Modifier
      .fillMaxWidth()
      .height(210.dp),
  ) {
    Box(Modifier.fillMaxSize()) {
      Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        // Subtle stylized India mainland polygon silhouette anchored by verified lat/lng bounds
        val outline = Path().apply {
          moveTo(size.width * 0.34f, size.height * 0.05f) // Kashmir
          lineTo(size.width * 0.48f, size.height * 0.14f) // Himachal/Uttarakhand
          lineTo(size.width * 0.72f, size.height * 0.32f) // East/WB
          lineTo(size.width * 0.88f, size.height * 0.25f) // Northeast
          lineTo(size.width * 0.74f, size.height * 0.44f) // Odisha coast
          lineTo(size.width * 0.42f, size.height * 0.94f) // Kanyakumari
          lineTo(size.width * 0.24f, size.height * 0.62f) // Konkan/Goa
          lineTo(size.width * 0.14f, size.height * 0.44f) // Gujarat
          lineTo(size.width * 0.24f, size.height * 0.24f) // Rajasthan
          close()
        }
        drawPath(outline, color = Color.White.copy(alpha = 0.75f))
        drawPath(outline, color = outlineColor, style = Stroke(width = 3f))

        // Plot verified city hubs using geographic normalization: lat [8..32], lng [68..90]
        hubCounts.forEach { (hub, count) ->
          val xNorm = ((hub.lng - 68.0) / 22.0).toFloat().coerceIn(0.08f, 0.92f)
          val yNorm = (1.0 - (hub.lat - 8.0) / 24.0).toFloat().coerceIn(0.08f, 0.92f)
          val center = Offset(size.width * xNorm, size.height * yNorm)
          val isSelected = selectedHub?.city == hub.city
          val radius = when {
            isSelected -> 18f
            count > 0 -> 13f
            else -> 8f
          }
          drawCircle(
            color = when {
              isSelected -> accent
              count > 0 -> primary
              else -> secondary.copy(alpha = 0.55f)
            },
            radius = radius,
            center = center,
          )
          if (isSelected) {
            drawCircle(
              color = accent.copy(alpha = 0.28f),
              radius = 28f,
              center = center,
            )
          }
        }
      }

      Text(
        text = selectedHub?.let { "${it.city}, ${it.state} (${String.format(Locale.US, "%.2f°N, %.2f°E", it.lat, it.lng)})" }
          ?: "India Educational Hubs • Verified Coordinates",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(10.dp),
      )
    }
  }
}
