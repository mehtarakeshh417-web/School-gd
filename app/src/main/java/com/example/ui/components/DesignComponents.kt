package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AiTaskState
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.SchoolCultureIndex
import com.example.data.model.SchoolReview
import com.example.data.model.SchoolWithLiveMetrics
import java.util.Locale

@Composable
fun SchoolLogoEmblem(
  initials: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.primaryContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.size(46.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = initials.take(4).uppercase(Locale.ROOT),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
    }
  }
}

@Composable
fun RatingPill(
  rating: Double,
  reviewCount: Int,
) {
  val hasReviews = reviewCount > 0 && rating > 0.0
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = if (hasReviews) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(
      width = 1.dp,
      color = if (hasReviews) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline,
    ),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Star,
        contentDescription = null,
        tint = if (hasReviews) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = if (hasReviews) String.format(Locale.US, "%.1f (%d)", rating, reviewCount) else "New • 0 reviews",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (hasReviews) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun BoardChip(label: String) {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun VerifiedEmployerBadge() {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = MaterialTheme.colorScheme.secondaryContainer,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Verified school employer",
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = "Verified",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}

@Composable
fun SponsoredBadge() {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Text(
      text = "Sponsored",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
    )
  }
}

@Composable
fun SkeletonSchoolCard(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "skeleton")
  val alpha by transition.animateFloat(
    initialValue = 0.35f,
    targetValue = 0.75f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 850),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "skeleton_alpha",
  )
  val shimmer = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha)
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)).background(shimmer))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
          Box(Modifier.fillMaxWidth(0.65f).height(16.dp).clip(RoundedCornerShape(4.dp)).background(shimmer))
          Box(Modifier.fillMaxWidth(0.45f).height(12.dp).clip(RoundedCornerShape(4.dp)).background(shimmer))
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.width(74.dp).height(22.dp).clip(RoundedCornerShape(6.dp)).background(shimmer))
        Box(Modifier.width(64.dp).height(22.dp).clip(RoundedCornerShape(6.dp)).background(shimmer))
        Box(Modifier.width(84.dp).height(22.dp).clip(RoundedCornerShape(6.dp)).background(shimmer))
      }
    }
  }
}

@Composable
fun StarRatingSelector(
  label: String,
  value: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "$value / 5",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.tertiary,
        fontWeight = FontWeight.Bold,
      )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
      (1..5).forEach { star ->
        IconButton(
          onClick = { onSelect(star) },
          modifier = Modifier.testTag("star_${label}_$star"),
        ) {
          Icon(
            imageVector = if (star <= value) Icons.Filled.Star else Icons.Outlined.StarOutline,
            contentDescription = "Rate $label $star out of 5",
            tint = if (star <= value) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.size(26.dp),
          )
        }
      }
    }
  }
}

@Composable
fun RatingMetricBar(
  label: String,
  score: Double,
) {
  val normalized = (score / 5.0).toFloat().coerceIn(0f, 1f)
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = if (score > 0.0) String.format(Locale.US, "%.1f", score) else "—",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    LinearProgressIndicator(
      progress = { normalized },
      modifier = Modifier
        .fillMaxWidth()
        .height(6.dp)
        .clip(RoundedCornerShape(50)),
      color = when {
        score >= 4.0 -> MaterialTheme.colorScheme.secondary
        score >= 3.0 -> MaterialTheme.colorScheme.tertiary
        score > 0.0 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outlineVariant
      },
      trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
  }
}

@Composable
fun CultureIndexGauge(
  cultureIndex: SchoolCultureIndex,
  modifier: Modifier = Modifier,
) {
  val scoreColor = when {
    !cultureIndex.hasSufficientData -> MaterialTheme.colorScheme.outlineVariant
    cultureIndex.score >= 75 -> MaterialTheme.colorScheme.secondary
    cultureIndex.score >= 55 -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.error
  }
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("School Culture Index", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "Transparent 0–100 workplace health score across 7 educator pillars",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
          Canvas(modifier = Modifier.size(60.dp)) {
            val stroke = 7.dp.toPx()
            drawArc(
              color = trackColor,
              startAngle = -90f,
              sweepAngle = 360f,
              useCenter = false,
              style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (cultureIndex.hasSufficientData) {
              drawArc(
                color = scoreColor,
                startAngle = -90f,
                sweepAngle = 360f * (cultureIndex.score / 100f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
              )
            }
          }
          Text(
            text = if (cultureIndex.hasSufficientData) "${cultureIndex.score}" else "—",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (cultureIndex.hasSufficientData) scoreColor else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (!cultureIndex.hasSufficientData) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Insufficient data for a reliable Culture Index (${cultureIndex.sampleCount} employee review(s)). At least 2 verified employee reviews are required before ranking.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp),
          )
        }
      } else {
        RatingMetricBar("Management Transparency", cultureIndex.managementTransparency)
        RatingMetricBar("Teacher Respect & Autonomy", cultureIndex.teacherRespect)
        RatingMetricBar("Workload Fairness", cultureIndex.workloadFairness)
        RatingMetricBar("Staff Collaboration", cultureIndex.staffCollaboration)
        RatingMetricBar("Professional Development", cultureIndex.professionalDevelopment)
        RatingMetricBar("Workplace Safety & Campus", cultureIndex.workplaceSafety)
        RatingMetricBar("Work-Life Balance", cultureIndex.workLifeBalance)
        Text(
          text = "Calculated as an unweighted mean of all 7 employee pillars converted to a 0–100 scale across ${cultureIndex.sampleCount} employee reviews.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
fun RatingDistributionChart(
  reviews: List<SchoolReview>,
  modifier: Modifier = Modifier,
) {
  val total = reviews.size
  val counts = (5 downTo 1).map { star ->
    star to reviews.count { it.overallRating.toInt() == star }
  }
  val trendPoints = reviews.takeLast(8).map { it.overallRating.toFloat().coerceIn(1f, 5f) }

  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text("Rating Distribution & Trend", style = MaterialTheme.typography.titleMedium)
      if (total == 0) {
        Text(
          text = "Submit the first employee review to unlock rating distribution and historical trend charts.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        counts.forEach { (star, count) ->
          val frac = count.toFloat() / total.coerceAtLeast(1)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text("$star★", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(26.dp))
            LinearProgressIndicator(
              progress = { frac },
              modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
              color = MaterialTheme.colorScheme.tertiary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Text(
              text = "$count",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.width(24.dp),
            )
          }
        }

        if (trendPoints.size >= 2) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline)
          Text(
            text = "Recent Rating Trajectory (${trendPoints.size} latest reviews)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          val lineColor = MaterialTheme.colorScheme.onPrimaryContainer
          val dotColor = MaterialTheme.colorScheme.secondary
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .padding(vertical = 4.dp),
          ) {
            val stepX = size.width / (trendPoints.size - 1).coerceAtLeast(1)
            val path = Path()
            trendPoints.forEachIndexed { idx, value ->
              val x = idx * stepX
              val y = size.height - ((value - 1f) / 4f) * (size.height - 12f) - 6f
              if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = lineColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
            trendPoints.forEachIndexed { idx, value ->
              val x = idx * stepX
              val y = size.height - ((value - 1f) / 4f) * (size.height - 12f) - 6f
              drawCircle(color = dotColor, radius = 6f, center = Offset(x, y))
            }
          }
        }
      }
    }
  }
}

@Composable
fun FlagsInsightPanel(
  greenFlags: List<String>,
  redFlags: List<String>,
  sampleCount: Int,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text("Workplace Green Flags & Potential Red Flags", style = MaterialTheme.typography.titleMedium)
      if (sampleCount < 2) {
        Text(
          text = "Pattern signals appear once at least 2 employee reviews have been submitted. Reported concerns remain separated from verified facts.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        if (greenFlags.isNotEmpty()) {
          Text("Reported Green Flags", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
          greenFlags.forEach { flag ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
              Text(flag, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
        if (redFlags.isNotEmpty()) {
          Text("Reported Potential Red Flags", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
          redFlags.forEach { flag ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
              Text(flag, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
        if (greenFlags.isEmpty() && redFlags.isEmpty()) {
          Text(
            text = "Feedback across $sampleCount reviews is mixed without extreme consensus signals.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = "Signals summarize recurring employee-reported ratings ($sampleCount reviews) and are not verified institutional findings.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SchoolCard(
  item: SchoolWithLiveMetrics,
  isSaved: Boolean,
  isCompared: Boolean,
  onClick: () -> Unit,
  onToggleSave: () -> Unit,
  onToggleCompare: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val school = item.school
  Card(
    onClick = onClick,
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("school_card_${school.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SchoolLogoEmblem(initials = school.logoInitials)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = school.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = "${school.city}, ${school.state} • ${school.pinCode}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        IconButton(
          onClick = onToggleSave,
          modifier = Modifier.testTag("save_school_${school.id}"),
        ) {
          Icon(
            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (isSaved) "Remove saved school" else "Save school",
            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        RatingPill(rating = item.overallRating, reviewCount = item.employeeReviewCount)
        BoardChip(school.board)
        BoardChip(school.schoolType)
        if (item.cultureIndex.hasSufficientData) {
          Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
            Text(
              text = "Culture ${item.cultureIndex.score}/100",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
        if (school.verified) VerifiedEmployerBadge()
        if (school.sponsored) SponsoredBadge()
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.WorkOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = if (item.openVacanciesCount > 0) "${item.openVacanciesCount} open jobs" else "View profile & reviews",
            style = MaterialTheme.typography.labelMedium,
            color = if (item.openVacanciesCount > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (isCompared) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
          border = if (isCompared) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onToggleCompare)
            .testTag("compare_toggle_${school.id}"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.CompareArrows,
              contentDescription = null,
              tint = if (isCompared) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = if (isCompared) "Compared" else "Compare",
              style = MaterialTheme.typography.labelMedium,
              color = if (isCompared) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
fun AiInsightCard(
  title: String,
  state: AiTaskState,
  actionLabel: String,
  onGenerate: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "SchoolScope AI • Grounded strictly in verified platform records",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      when (state) {
        AiTaskState.Idle -> {
          OutlinedButton(
            onClick = onGenerate,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(actionLabel)
          }
        }
        AiTaskState.Loading -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Text("Analyzing submitted school records...", style = MaterialTheme.typography.bodySmall)
          }
        }
        is AiTaskState.Streaming -> {
          Text(
            text = state.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        is AiTaskState.Success -> {
          Text(
            text = state.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          OutlinedButton(onClick = onGenerate) {
            Text("Refresh AI Insight")
          }
        }
        is AiTaskState.Error -> {
          Text(
            text = state.message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
          OutlinedButton(onClick = onGenerate) {
            Text("Retry")
          }
        }
      }
    }
  }
}

@Composable
fun ComparisonBarChart(
  schools: List<SchoolWithLiveMetrics>,
  modifier: Modifier = Modifier,
) {
  val palette = listOf(
    MaterialTheme.colorScheme.primary,
    MaterialTheme.colorScheme.secondary,
    MaterialTheme.colorScheme.tertiary,
    Color(0xFF1D4ED8),
  )
  val metrics = listOf(
    "Overall" to { s: SchoolWithLiveMetrics -> s.overallRating },
    "Work-Life" to { s: SchoolWithLiveMetrics -> s.workLifeRating },
    "Salary" to { s: SchoolWithLiveMetrics -> s.salaryRating },
    "Management" to { s: SchoolWithLiveMetrics -> s.managementRating },
    "Growth" to { s: SchoolWithLiveMetrics -> s.careerGrowthRating },
    "Security" to { s: SchoolWithLiveMetrics -> s.jobSecurityRating },
  )

  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Visual Rating Comparison (out of 5.0)",
        style = MaterialTheme.typography.titleMedium,
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        schools.forEachIndexed { idx, s ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.weight(1f),
          ) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(palette[idx % palette.size]),
            )
            Text(
              text = s.school.logoInitials,
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      metrics.forEach { (label, getter) ->
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          val trackColor = MaterialTheme.colorScheme.surfaceVariant
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height((schools.size * 11).dp),
          ) {
            val rowHeight = size.height / schools.size.coerceAtLeast(1)
            val barH = (rowHeight * 0.62f).coerceAtLeast(6f)
            schools.forEachIndexed { idx, item ->
              val score = getter(item).toFloat().coerceIn(0f, 5f)
              val top = idx * rowHeight + (rowHeight - barH) / 2f
              drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, top),
                size = Size(size.width, barH),
                cornerRadius = CornerRadius(6f, 6f),
              )
              if (score > 0f) {
                drawRoundRect(
                  color = palette[idx % palette.size],
                  topLeft = Offset(0f, top),
                  size = Size(size.width * (score / 5f), barH),
                  cornerRadius = CornerRadius(6f, 6f),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SalaryRangeVisual(
  minInr: Long,
  medianInr: Long,
  maxInr: Long,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val track = MaterialTheme.colorScheme.surfaceVariant
  val range = (maxInr - minInr).coerceAtLeast(1L).toFloat()
  val medianFraction = ((medianInr - minInr).toFloat() / range).coerceIn(0.08f, 0.92f)

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(18.dp),
    ) {
      val barTop = size.height / 2f - 4f
      drawRoundRect(
        color = track,
        topLeft = Offset(0f, barTop),
        size = Size(size.width, 8f),
        cornerRadius = CornerRadius(8f, 8f),
      )
      drawRoundRect(
        color = primary.copy(alpha = 0.35f),
        topLeft = Offset(0f, barTop),
        size = Size(size.width, 8f),
        cornerRadius = CornerRadius(8f, 8f),
      )
      val dotX = size.width * medianFraction
      drawCircle(
        color = secondary,
        radius = 8f,
        center = Offset(dotX, size.height / 2f),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "Min ${IndiaDirectoryData.formatInr(minInr)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "Median ${IndiaDirectoryData.formatInr(medianInr)}",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
      )
      Text(
        text = "Max ${IndiaDirectoryData.formatInr(maxInr)}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun EmptyStateBanner(
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_reviews),
        contentDescription = title,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxWidth()
          .height(136.dp)
          .clip(RoundedCornerShape(10.dp)),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (actionLabel != null && onAction != null) {
        Button(
          onClick = onAction,
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditorialFooter(
  onOpenPolicyDialog: (String) -> Unit,
  onSharePlatform: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("SchoolScope India", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(
            "India’s independent school transparency, salary intelligence & educator career ecosystem.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline)

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        TextButton(onClick = { onOpenPolicyDialog("About") }) { Text("About SchoolScope") }
        TextButton(onClick = { onOpenPolicyDialog("Privacy") }) { Text("DPDP Privacy & Anonymity") }
        TextButton(onClick = { onOpenPolicyDialog("Guidelines") }) { Text("Review & Moderation Rules") }
        TextButton(onClick = { onOpenPolicyDialog("Contact") }) { Text("Contact: support@schoolscope.in") }
        TextButton(onClick = onSharePlatform) {
          Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Share SchoolScope")
        }
      }

      Text(
        text = "© 2026 SchoolScope Education Intelligence • New Delhi & Bengaluru • Built for Indian Teachers & Schools",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
