package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.WellnessCalculator
import com.example.ui.components.SlsuTopAppBar
import com.example.ui.theme.InfoSky
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlsuBlue
import com.example.ui.theme.SlsuBlueLight
import com.example.ui.theme.SlsuCyan
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.StatisticsState
import kotlin.math.max

@Composable
fun StatisticsScreen(
  stats: StatisticsState,
  onLoadDemoData: () -> Unit,
  onNavigateBack: () -> Unit,
) {
  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      SlsuTopAppBar(
        title = "System Statistics",
        subtitle = "SLSU Cohort Analytics",
        onNavigateBack = onNavigateBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      if (stats.totalParticipants == 0) {
        Column(
          modifier = Modifier.fillMaxSize().padding(28.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Filled.BarChart,
            contentDescription = null,
            tint = SlsuCyan,
            modifier = Modifier.size(64.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "No participant data available.",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("stats_empty_text"),
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Register participants or load demo data to view BMI metrics and charts.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = onLoadDemoData,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(containerColor = SlsuCyan, contentColor = Color.White),
          ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Load Demo Data", fontWeight = FontWeight.Bold)
          }
        }
        return@Scaffold
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // 4 Summary Metric Cards
        item {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              StatMetricCard(
                title = "Total Participants",
                value = "${stats.totalParticipants}",
                accent = SlsuBlue,
                modifier = Modifier.weight(1f).testTag("stat_total"),
              )
              StatMetricCard(
                title = "Average BMI",
                value = WellnessCalculator.formatBmi(stats.averageBmi),
                accent = SlsuCyan,
                modifier = Modifier.weight(1f).testTag("stat_average_bmi"),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              StatMetricCard(
                title = "Lowest BMI",
                value = WellnessCalculator.formatBmi(stats.lowestBmi),
                accent = InfoSky,
                modifier = Modifier.weight(1f).testTag("stat_lowest_bmi"),
              )
              StatMetricCard(
                title = "Highest BMI",
                value = WellnessCalculator.formatBmi(stats.highestBmi),
                accent = WarningAmber,
                modifier = Modifier.weight(1f).testTag("stat_highest_bmi"),
              )
            }
          }
        }

        // Gender Donut Chart Card
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("stats_gender_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Text(
                text = "By Gender",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SlsuBlue,
              )
              Text(
                text = "Male = ${stats.maleCount} | Female = ${stats.femaleCount}",
                style = MaterialTheme.typography.bodyLarge,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
              ) {
                GenderDonutChart(
                  maleCount = stats.maleCount,
                  femaleCount = stats.femaleCount,
                  modifier = Modifier.size(150.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  LegendRow(color = SlsuBlue, label = "Male", count = stats.maleCount)
                  LegendRow(color = SlsuCyan, label = "Female", count = stats.femaleCount)
                }
              }
            }
          }
        }

        // Age Group Bar Chart Card
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("stats_age_group_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Text(
                text = "By Age Group",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SlsuBlue,
              )
              Text(
                text =
                  "Child = ${stats.childCount} | Teen = ${stats.teenCount} | Adult = ${stats.adultCount} | Senior = ${stats.seniorCount}",
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
              )

              AgeGroupBarChart(
                bars =
                  listOf(
                    Triple("Child", stats.childCount, InfoSky),
                    Triple("Teen", stats.teenCount, SlsuCyan),
                    Triple("Adult", stats.adultCount, SlsuBlueLight),
                    Triple("Senior", stats.seniorCount, SuccessGreen),
                  )
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatMetricCard(
  title: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.size(width = 28.dp, height = 5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(accent)
      )
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
        color = SlsuBlue,
      )
    }
  }
}

@Composable
private fun GenderDonutChart(
  maleCount: Int,
  femaleCount: Int,
  modifier: Modifier = Modifier,
) {
  val total = (maleCount + femaleCount).coerceAtLeast(1)
  val maleSweep = (maleCount.toFloat() / total.toFloat()) * 360f
  val femaleSweep = 360f - maleSweep
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
      val strokeWidth = 28.dp.toPx()
      val diameter = size.minDimension
      val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
      val arcSize = Size(diameter, diameter)

      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth),
      )

      if (maleCount > 0) {
        drawArc(
          color = SlsuBlue,
          startAngle = -90f,
          sweepAngle = maleSweep,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
      }
      if (femaleCount > 0) {
        drawArc(
          color = SlsuCyan,
          startAngle = -90f + maleSweep,
          sweepAngle = femaleSweep,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "${maleCount + femaleCount}",
        style = MaterialTheme.typography.titleLarge,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = "Total",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun LegendRow(color: Color, label: String, count: Int) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
    Text(
      text = "$label: $count",
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun AgeGroupBarChart(bars: List<Triple<String, Int, Color>>) {
  val maxCount = max(bars.maxOfOrNull { it.second } ?: 1, 1)
  val baselineColor = MaterialTheme.colorScheme.outline

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      bars.forEach { (_, count, _) ->
        Text(
          text = "$count",
          style = MaterialTheme.typography.labelLarge,
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          color = SlsuBlue,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f),
        )
      }
    }

    Canvas(modifier = Modifier.fillMaxWidth().height(150.dp).padding(horizontal = 8.dp)) {
      val slotWidth = size.width / bars.size
      val barWidth = (slotWidth * 0.48f).coerceAtMost(56.dp.toPx())
      val maxBarHeight = size.height - 8.dp.toPx()

      drawLine(
        color = baselineColor,
        start = Offset(0f, size.height),
        end = Offset(size.width, size.height),
        strokeWidth = 2.dp.toPx(),
      )

      bars.forEachIndexed { index, (_, count, color) ->
        val ratio = count.toFloat() / maxCount.toFloat()
        val barHeight = (maxBarHeight * ratio).coerceAtLeast(if (count > 0) 10.dp.toPx() else 0f)
        val left = index * slotWidth + (slotWidth - barWidth) / 2f
        val top = size.height - barHeight

        if (barHeight > 0f) {
          drawRoundRect(
            color = color,
            topLeft = Offset(left, top),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
      bars.forEach { (label, _, _) ->
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}
