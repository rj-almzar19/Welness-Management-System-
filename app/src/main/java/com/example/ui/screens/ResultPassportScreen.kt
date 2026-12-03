package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ParticipantEntity
import com.example.domain.BmiCategory
import com.example.domain.WellnessCalculator
import com.example.ui.components.BmiStatusBadge
import com.example.ui.components.SlsuTopAppBar
import com.example.ui.components.categoryColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OnSuccessGreenContainer
import com.example.ui.theme.SlsuBlue
import com.example.ui.theme.SlsuBlueContainer
import com.example.ui.theme.SlsuBlueDark
import com.example.ui.theme.SlsuCyan
import com.example.ui.theme.SlsuCyanContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.util.PassportPrinter

@Composable
fun ResultPassportScreen(
  participant: ParticipantEntity?,
  onBackToHome: () -> Unit,
  onNavigateBack: () -> Unit,
) {
  val context = LocalContext.current

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      SlsuTopAppBar(
        title = "Health Report & Passport",
        subtitle = participant?.passportId ?: "SLSU Wellness",
        onNavigateBack = onNavigateBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      if (participant == null) {
        Column(
          modifier = Modifier.fillMaxSize().padding(24.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text("No participant selected.", style = MaterialTheme.typography.titleMedium)
          Spacer(modifier = Modifier.height(12.dp))
          Button(onClick = onBackToHome) { Text("Back to Home") }
        }
        return@Scaffold
      }

      val category = BmiCategory.fromLabel(participant.bmiCategory)
      val (accentColor, _, _) = categoryColors(category)
      val starCount = WellnessCalculator.bmiIndicatorStarCount(participant.bmi)
      val indicatorBar = WellnessCalculator.bmiIndicatorBar(participant.bmi)

      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // 1. HEALTH REPORT CARD
        item {
          Card(
            modifier = Modifier.fillMaxWidth().testTag("health_report_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.MedicalInformation,
                    contentDescription = null,
                    tint = SlsuBlue,
                    modifier = Modifier.size(26.dp),
                  )
                  Text(
                    text = "HEALTH REPORT",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SlsuBlue,
                  )
                }
                Surface(
                  color = SlsuBlueContainer,
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Text(
                    text = "BMI ${WellnessCalculator.formatBmi(participant.bmi)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    color = SlsuBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }

              HorizontalDivider()

              ReportKeyValueGrid(participant = participant)

              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = "Status",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                BmiStatusBadge(category = category, statusText = participant.statusText)
              }

              Surface(
                shape = RoundedCornerShape(14.dp),
                color = SlsuCyanContainer.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.Top,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Health Advice",
                    tint = SlsuBlue,
                    modifier = Modifier.size(20.dp),
                  )
                  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = "Health Advice",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = SlsuBlue,
                    )
                    Text(
                      text = participant.healthAdvice,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }

        // 2. WELLNESS PASSPORT ID CARD
        item {
          Card(
            modifier =
              Modifier.fillMaxWidth()
                .border(2.dp, SlsuBlue, RoundedCornerShape(22.dp))
                .testTag("wellness_passport_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
          ) {
            Column {
              // ID Card Header Strip
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .background(
                      Brush.horizontalGradient(colors = listOf(SlsuBlueDark, SlsuBlue, SlsuCyan))
                    )
                    .padding(18.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Image(
                      painter = painterResource(id = R.drawable.slsu_wellness_icon),
                      contentDescription = "SLSU Passport Seal",
                      modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)),
                    )
                    Column {
                      Text(
                        text = "WELLNESS PASSPORT",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                      )
                      Text(
                        text = "Southern Luzon State University",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                      )
                    }
                  }
                  Icon(
                    imageVector = Icons.Filled.Badge,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(28.dp),
                  )
                }
              }

              // ID Card Body
              Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "PASSPORT ID",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = participant.passportId,
                      style = MaterialTheme.typography.titleMedium,
                      fontFamily = JetBrainsMonoFamily,
                      fontWeight = FontWeight.Bold,
                      color = SlsuBlue,
                      modifier = Modifier.testTag("passport_id_text"),
                    )
                  }
                  Column(horizontalAlignment = Alignment.End) {
                    Text(
                      text = "DATE ISSUED",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = participant.dateIssuedFormatted,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }

                HorizontalDivider()

                // Uppercase Name & Details
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(
                    text = "PARTICIPANT NAME",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = participant.fullName.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = SlsuBlueDark,
                    modifier = Modifier.testTag("passport_uppercase_name"),
                  )
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  PassportField(label = "AGE", value = "${participant.age} yrs")
                  PassportField(
                    label = "BMI",
                    value = WellnessCalculator.formatBmi(participant.bmi),
                    mono = true,
                  )
                  PassportField(label = "ASSESSMENT", value = participant.assessmentMethod)
                }

                // BMI Indicator Bar [****...]
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        text = "BMI Indicator Bar",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text = "$starCount / 40",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = SlsuBlue,
                      )
                    }
                    Text(
                      text = indicatorBar,
                      style = MaterialTheme.typography.bodySmall,
                      fontFamily = JetBrainsMonoFamily,
                      fontWeight = FontWeight.Bold,
                      color = SlsuBlue,
                      modifier = Modifier.testTag("bmi_indicator_bar"),
                    )
                    LinearProgressIndicator(
                      progress = { (starCount / 40f).coerceIn(0f, 1f) },
                      modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                      color = accentColor,
                      trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    )
                  }
                }

                // Green Success Stamp
                Surface(
                  modifier = Modifier.fillMaxWidth().testTag("passport_generated_banner"),
                  shape = RoundedCornerShape(12.dp),
                  color = SuccessGreenContainer,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.CheckCircle,
                      contentDescription = "Success",
                      tint = SuccessGreen,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "WELLNESS PASSPORT GENERATED!",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = OnSuccessGreenContainer,
                    )
                  }
                }
              }
            }
          }
        }

        // Action Buttons: Download/Print Passport & Back to Home
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = { PassportPrinter.printOrSavePassport(context, participant) },
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_print_passport"),
              shape = RoundedCornerShape(16.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = SlsuCyan,
                  contentColor = Color.White,
                ),
            ) {
              Icon(Icons.Filled.Print, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Download / Print Passport",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
            }

            OutlinedButton(
              onClick = onBackToHome,
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_back_to_home"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Filled.Home, contentDescription = null)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Back to Home",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ReportKeyValueGrid(participant: ParticipantEntity) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      ReportCell("Name", participant.fullName, Modifier.weight(1f))
      ReportCell("Age", "${participant.age} years", Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      ReportCell("Sex", participant.sex, Modifier.weight(1f))
      ReportCell("Age Group", participant.ageGroup, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      ReportCell(
        "Weight",
        "${WellnessCalculator.formatMeasure(participant.weightKg)} kg",
        Modifier.weight(1f),
      )
      ReportCell(
        "Height",
        "${WellnessCalculator.formatMeasure(participant.heightCm)} cm",
        Modifier.weight(1f),
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      ReportCell(
        "BMI",
        WellnessCalculator.formatBmi(participant.bmi),
        Modifier.weight(1f),
        mono = true,
      )
      ReportCell("Method", participant.assessmentMethod, Modifier.weight(1f))
    }
  }
}

@Composable
private fun ReportCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  mono: Boolean = false,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        fontFamily = if (mono) JetBrainsMonoFamily else MaterialTheme.typography.bodyMedium.fontFamily,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
private fun PassportField(label: String, value: String, mono: Boolean = false) {
  Column {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontFamily = if (mono) JetBrainsMonoFamily else MaterialTheme.typography.bodyMedium.fontFamily,
      fontWeight = FontWeight.Bold,
    )
  }
}
