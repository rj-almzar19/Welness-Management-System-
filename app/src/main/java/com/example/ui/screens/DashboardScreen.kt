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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ParticipantEntity
import com.example.domain.WellnessCalculator
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.StorageFullBanner
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlsuBlue
import com.example.ui.theme.SlsuBlueContainer
import com.example.ui.theme.SlsuBlueDark
import com.example.ui.theme.SlsuBlueLight
import com.example.ui.theme.SlsuCyan
import com.example.ui.theme.SlsuCyanContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun DashboardScreen(
  participants: List<ParticipantEntity>,
  maxParticipants: Int,
  bannerMessage: Pair<String, Boolean>?,
  onDismissBanner: () -> Unit,
  onNavigateToRegister: () -> Unit,
  onNavigateToReference: () -> Unit,
  onNavigateToHistory: () -> Unit,
  onNavigateToStatistics: () -> Unit,
  onLoadDemoData: () -> Unit,
  onUpdateParticipantLimit: (String) -> String?,
  onClearAll: () -> Unit,
) {
  var showClearDialog by remember { mutableStateOf(false) }
  var showLimitDialog by remember { mutableStateOf(false) }
  var limitInputText by remember(maxParticipants) { mutableStateOf(maxParticipants.toString()) }
  var limitInputError by remember { mutableStateOf<String?>(null) }
  val totalCount = participants.size
  val isFull = totalCount >= maxParticipants

  Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Hero SLSU Header Card
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 6.dp,
          ) {
            Box(
              modifier =
                Modifier.background(
                    Brush.linearGradient(
                      colors = listOf(SlsuBlueDark, SlsuBlue, SlsuBlueLight, SlsuCyan)
                    )
                  )
                  .padding(20.dp)
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  Image(
                    painter = painterResource(id = R.drawable.slsu_wellness_icon),
                    contentDescription = "SLSU Wellness Crest",
                    modifier =
                      Modifier.size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "SLSU Student Wellness Management System",
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "BMI Assessment | Wellness Passport",
                      style = MaterialTheme.typography.bodyMedium,
                      color = Color.White.copy(alpha = 0.88f),
                    )
                  }
                }

                // Total Participants Status Pill + Capacity Bar
                Surface(
                  color = Color.White.copy(alpha = 0.14f),
                  shape = RoundedCornerShape(16.dp),
                ) {
                  Column(
                    modifier =
                      Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Group,
                          contentDescription = "Total Participants",
                          tint = Color.White,
                          modifier = Modifier.size(18.dp),
                        )
                        Text(
                          text = "Total Participants",
                          style = MaterialTheme.typography.labelLarge,
                          color = Color.White,
                        )
                      }
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Text(
                          text = "$totalCount / $maxParticipants",
                          style = MaterialTheme.typography.titleMedium,
                          fontFamily = JetBrainsMonoFamily,
                          fontWeight = FontWeight.Bold,
                          color = if (isFull) Color(0xFFFCA5A5) else Color(0xFFA5F3FC),
                          modifier = Modifier.testTag("total_participants_count"),
                        )
                        Surface(
                          onClick = {
                            limitInputText = maxParticipants.toString()
                            limitInputError = null
                            showLimitDialog = true
                          },
                          shape = RoundedCornerShape(10.dp),
                          color = Color.White.copy(alpha = 0.2f),
                          modifier = Modifier.testTag("btn_header_set_limit"),
                        ) {
                          Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                          ) {
                            Icon(
                              imageVector = Icons.Filled.Edit,
                              contentDescription = "Change participant limit",
                              tint = Color.White,
                              modifier = Modifier.size(14.dp),
                            )
                            Text(
                              text = "Limit",
                              style = MaterialTheme.typography.labelSmall,
                              fontWeight = FontWeight.Bold,
                              color = Color.White,
                            )
                          }
                        }
                      }
                    }
                    LinearProgressIndicator(
                      progress = {
                        (totalCount.toFloat() / maxParticipants.toFloat().coerceAtLeast(1f))
                          .coerceIn(0f, 1f)
                      },
                      modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                      color = if (isFull) Color(0xFFF87171) else Color(0xFF22D3EE),
                      trackColor = Color.White.copy(alpha = 0.22f),
                    )
                  }
                }
              }
            }
          }
        }

        // Storage Full Warning Banner
        if (isFull) {
          item { StorageFullBanner(maxParticipants = maxParticipants) }
        }

        // Action Feedback Banner
        if (bannerMessage != null) {
          item {
            FeedbackBanner(
              message = bannerMessage.first,
              isError = bannerMessage.second,
              onDismiss = onDismissBanner,
            )
          }
        }

        // Section Label
        item {
          Text(
            text = "Wellness Modules",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }

        // 4 Big Menu Cards (2x2 Grid)
        item {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              DashboardActionCard(
                title = "Register Participant",
                subtitle = "New BMI assessment & passport",
                icon = Icons.Filled.PersonAdd,
                accentColor = SlsuBlue,
                containerColor = SlsuBlueContainer,
                onClick = onNavigateToRegister,
                modifier = Modifier.weight(1f).testTag("btn_register_participant"),
              )
              DashboardActionCard(
                title = "BMI Reference Table",
                subtitle = "Adult, Child/Teen & Senior cutoffs",
                icon = Icons.Filled.TableChart,
                accentColor = SlsuCyan,
                containerColor = SlsuCyanContainer,
                onClick = onNavigateToReference,
                modifier = Modifier.weight(1f).testTag("btn_bmi_reference"),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              DashboardActionCard(
                title = "Participant History",
                subtitle = "$totalCount saved record${if (totalCount == 1) "" else "s"}",
                icon = Icons.Filled.History,
                accentColor = SlsuBlueLight,
                containerColor = SlsuBlueContainer,
                onClick = onNavigateToHistory,
                modifier = Modifier.weight(1f).testTag("btn_participant_history"),
              )
              DashboardActionCard(
                title = "System Statistics",
                subtitle = "BMI summary & charts",
                icon = Icons.Filled.BarChart,
                accentColor = SuccessGreen,
                containerColor = Color(0xFFDCFCE7),
                onClick = onNavigateToStatistics,
                modifier = Modifier.weight(1f).testTag("btn_system_statistics"),
              )
            }
          }
        }

        // Demo Data & Quick Management Card
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Assignment,
                  contentDescription = null,
                  tint = SlsuCyan,
                )
                Column {
                  Text(
                    text = "Quick Test & Storage Tools",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text =
                      "Populate 16 SLSU sample records across Child, Teen, Adult & Senior cohorts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Button(
                  onClick = onLoadDemoData,
                  modifier = Modifier.weight(1f).height(50.dp).testTag("btn_load_demo_data"),
                  shape = RoundedCornerShape(14.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = SlsuCyan,
                      contentColor = Color.White,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Load Demo Data",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                  )
                }

                if (totalCount > 0) {
                  OutlinedButton(
                    onClick = { showClearDialog = true },
                    modifier = Modifier.height(50.dp).testTag("btn_clear_all_data"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.DeleteSweep,
                      contentDescription = "Clear all participants",
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear")
                  }
                }
              }

              OutlinedButton(
                onClick = {
                  limitInputText = maxParticipants.toString()
                  limitInputError = null
                  showLimitDialog = true
                },
                modifier =
                  Modifier.fillMaxWidth().height(50.dp).testTag("btn_set_participant_limit"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Tune,
                  contentDescription = null,
                  tint = SlsuBlue,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Set Participant Limit (Current: $maxParticipants)",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = SlsuBlue,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = { Text("Clear All Records?") },
      text = {
        Text(
          "This will remove all $totalCount saved participants from local storage and reset the passport counter."
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showClearDialog = false
            onClearAll()
          }
        ) {
          Text("Clear All", color = ErrorRed, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showLimitDialog) {
    val parsedPreview = limitInputText.trim().toIntOrNull()
    AlertDialog(
      onDismissRequest = { showLimitDialog = false },
      title = {
        Text(
          text = "Set Participant Limit",
          fontWeight = FontWeight.Bold,
          color = SlsuBlue,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text =
              "Choose the maximum number of participants (${WellnessCalculator.MIN_PARTICIPANT_LIMIT}–${WellnessCalculator.MAX_PARTICIPANT_LIMIT}). Currently saved: $totalCount.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = limitInputText,
            onValueChange = {
              limitInputText = it
              limitInputError = null
            },
            label = { Text("Maximum Participants") },
            placeholder = { Text("e.g. 20") },
            isError = limitInputError != null,
            supportingText = {
              if (limitInputError != null) {
                Text(limitInputError!!, color = ErrorRed)
              } else if (parsedPreview != null && parsedPreview < totalCount) {
                Text(
                  "Note: $totalCount records are already saved; new entries will be paused until count drops below $parsedPreview.",
                  color = ErrorRed,
                )
              }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().testTag("input_participant_limit"),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(10, 20, 30, 50, 100).forEach { preset ->
              FilterChip(
                selected = limitInputText.trim() == preset.toString(),
                onClick = {
                  limitInputText = preset.toString()
                  limitInputError = null
                },
                label = { Text("$preset") },
                modifier = Modifier.testTag("chip_limit_$preset"),
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val error = onUpdateParticipantLimit(limitInputText)
            if (error == null) {
              showLimitDialog = false
            } else {
              limitInputError = error
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = SlsuBlue, contentColor = Color.White),
          modifier = Modifier.testTag("btn_save_participant_limit"),
        ) {
          Text("Save Limit", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showLimitDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun DashboardActionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  containerColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    modifier = modifier.height(152.dp),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
          .padding(16.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Box(
        modifier = Modifier.size(46.dp).clip(CircleShape).background(containerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = accentColor,
          modifier = Modifier.size(24.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
        )
      }
    }
  }
}
