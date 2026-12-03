package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.SlsuTopAppBar
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InfoSky
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlsuBlue
import com.example.ui.theme.SlsuBlueContainer
import com.example.ui.theme.SlsuCyan
import com.example.ui.theme.SlsuCyanContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun ReferenceTableScreen(onNavigateBack: () -> Unit) {
  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      SlsuTopAppBar(
        title = "BMI Reference Table",
        subtitle = "SLSU Assessment Cutoffs",
        onNavigateBack = onNavigateBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Formula & Note Banner
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("formula_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SlsuBlueContainer),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.Calculate, contentDescription = null, tint = SlsuBlue)
                Text(
                  text = "BMI Formula",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = SlsuBlue,
                )
              }
              Text(
                text = "Weight (kg) * 10000 / Height (cm)^2",
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = SlsuBlue,
              )
              Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  Icons.Filled.Info,
                  contentDescription = null,
                  tint = SlsuCyan,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Children/Teens use BMI-for-age, Seniors use adjusted cutoffs.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }

        // Table 1: Adult (20-59)
        item {
          ReferenceSectionCard(
            title = "Adult (20-59)",
            subtitle = "ADULT BMI ASSESSMENT",
            accentColor = SlsuBlue,
            testTag = "table_adult",
          ) {
            CutoffRow("Underweight", "Below 18.5", InfoSky)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            CutoffRow("Normal", "18.5-24.9", SuccessGreen)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            CutoffRow("Overweight", "25.0-29.9", WarningAmber)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            CutoffRow("Obesity", "30.0 and above", ErrorRed)
          }
        }

        // Table 2: Child & Teen BMI-for-Age
        item {
          ReferenceSectionCard(
            title = "Child & Teen BMI-for-Age",
            subtitle = "BMI-FOR-AGE ASSESSMENT",
            accentColor = SlsuCyan,
            testTag = "table_child_teen",
          ) {
            AgeSexCutoffRow(
              groupLabel = "Child 2-12 Male",
              summary = "Under <14.0 | Over >=18.5",
              detail = "Normal: 14.0-18.4  |  Obesity: >=20.0",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            AgeSexCutoffRow(
              groupLabel = "Child 2-12 Female",
              summary = "Under <13.8 | Over >=18.2",
              detail = "Normal: 13.8-18.1  |  Obesity: >=19.8",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            AgeSexCutoffRow(
              groupLabel = "Teen 13-19 Male",
              summary = "Under <16.5 | Over >=23.5",
              detail = "Normal: 16.5-23.4  |  Obesity: >=27.0",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            AgeSexCutoffRow(
              groupLabel = "Teen 13-19 Female",
              summary = "Under <16.0 | Over >=23.0",
              detail = "Normal: 16.0-22.9  |  Obesity: >=26.5",
            )
          }
        }

        // Table 3: Senior (60+)
        item {
          ReferenceSectionCard(
            title = "Senior (60+)",
            subtitle = "SENIOR BMI ASSESSMENT",
            accentColor = SlsuBlue,
            testTag = "table_senior",
          ) {
            CutoffRow("Underweight", "Below 22.0", InfoSky)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            CutoffRow("Normal", "22.0-26.9", SuccessGreen)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            CutoffRow("Overweight", "27.0-29.9", WarningAmber)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            CutoffRow("Obesity", "30.0 and above", ErrorRed)
          }
        }
      }
    }
  }
}

@Composable
private fun ReferenceSectionCard(
  title: String,
  subtitle: String,
  accentColor: Color,
  testTag: String,
  content: @Composable () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
  ) {
    Column {
      Surface(color = accentColor, modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
      }
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        content()
      }
    }
  }
}

@Composable
private fun CutoffRow(label: String, range: String, dotColor: Color) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(dotColor))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
      )
    }
    Text(
      text = range,
      style = MaterialTheme.typography.bodyMedium,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = FontWeight.Bold,
      color = SlsuBlue,
    )
  }
}

@Composable
private fun AgeSexCutoffRow(groupLabel: String, summary: String, detail: String) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = groupLabel,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      Surface(color = SlsuCyanContainer, shape = RoundedCornerShape(8.dp)) {
        Text(
          text = summary,
          style = MaterialTheme.typography.labelMedium,
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          color = SlsuBlue,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(1.dp))
    Text(
      text = detail,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
