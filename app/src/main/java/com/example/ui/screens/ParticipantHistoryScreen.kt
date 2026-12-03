package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ParticipantEntity
import com.example.domain.AgeGroup
import com.example.domain.BmiCategory
import com.example.domain.Sex
import com.example.domain.WellnessCalculator
import com.example.ui.components.BmiStatusBadge
import com.example.ui.components.SlsuTopAppBar
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlsuBlue
import com.example.ui.theme.SlsuBlueContainer
import com.example.ui.theme.SlsuCyan
import com.example.ui.viewmodel.HistoryFilterState

@Composable
fun ParticipantHistoryScreen(
  totalCount: Int,
  maxParticipants: Int,
  filteredParticipants: List<ParticipantEntity>,
  filterState: HistoryFilterState,
  onSearchChange: (String) -> Unit,
  onAgeGroupFilterChange: (AgeGroup?) -> Unit,
  onSexFilterChange: (Sex?) -> Unit,
  onDeleteParticipant: (Long) -> Unit,
  onOpenParticipantReport: (ParticipantEntity) -> Unit,
  onLoadDemoData: () -> Unit,
  onNavigateBack: () -> Unit,
) {
  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      SlsuTopAppBar(
        title = "Participant History",
        subtitle = "$totalCount / $maxParticipants saved records",
        onNavigateBack = onNavigateBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp)) {
        // Search & Filters Header
        Surface(
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          shadowElevation = 2.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedTextField(
              value = filterState.searchQuery,
              onValueChange = onSearchChange,
              placeholder = { Text("Search by Name or Passport ID...") },
              leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
              trailingIcon = {
                if (filterState.searchQuery.isNotEmpty()) {
                  IconButton(onClick = { onSearchChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("history_search_input"),
            )

            // Age Group Chips
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = filterState.ageGroupFilter == null,
                onClick = { onAgeGroupFilterChange(null) },
                label = { Text("All Ages") },
                modifier = Modifier.testTag("filter_age_all"),
              )
              AgeGroup.entries.forEach { group ->
                FilterChip(
                  selected = filterState.ageGroupFilter == group,
                  onClick = {
                    onAgeGroupFilterChange(
                      if (filterState.ageGroupFilter == group) null else group
                    )
                  },
                  label = { Text(group.label) },
                  modifier = Modifier.testTag("filter_age_${group.label.lowercase()}"),
                )
              }
            }

            // Sex Chips
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = filterState.sexFilter == null,
                onClick = { onSexFilterChange(null) },
                label = { Text("All Sexes") },
                modifier = Modifier.testTag("filter_sex_all"),
              )
              Sex.entries.forEach { sex ->
                FilterChip(
                  selected = filterState.sexFilter == sex,
                  onClick = {
                    onSexFilterChange(if (filterState.sexFilter == sex) null else sex)
                  },
                  label = { Text(sex.label) },
                  modifier = Modifier.testTag("filter_sex_${sex.label.lowercase()}"),
                )
              }
            }
          }
        }

        // Empty or List
        if (totalCount == 0) {
          Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Filled.FolderOpen,
              contentDescription = null,
              tint = SlsuCyan,
              modifier = Modifier.size(64.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No records available.",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.testTag("history_empty_text"),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Register a participant or load the 16 sample SLSU records to inspect history.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
              onClick = onLoadDemoData,
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = SlsuCyan,
                  contentColor = Color.White,
                ),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Load Demo Data", fontWeight = FontWeight.Bold)
            }
          }
        } else if (filteredParticipants.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "No matching records found.",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
              onClick = {
                onSearchChange("")
                onAgeGroupFilterChange(null)
                onSexFilterChange(null)
              }
            ) {
              Text("Clear Filters")
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            itemsIndexed(filteredParticipants, key = { _, item -> item.id }) { index, participant ->
              ParticipantHistoryCard(
                recordNumber = index + 1,
                participant = participant,
                onClick = { onOpenParticipantReport(participant) },
                onDelete = { onDeleteParticipant(participant.id) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ParticipantHistoryCard(
  recordNumber: Int,
  participant: ParticipantEntity,
  onClick: () -> Unit,
  onDelete: () -> Unit,
) {
  val category = BmiCategory.fromLabel(participant.bmiCategory)
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth().testTag("history_card_${participant.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(color = SlsuBlueContainer, shape = RoundedCornerShape(8.dp)) {
            Text(
              text = "Record #$recordNumber",
              style = MaterialTheme.typography.labelMedium,
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              color = SlsuBlue,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
          Text(
            text = participant.passportId,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = JetBrainsMonoFamily,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.size(48.dp).testTag("btn_delete_${participant.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.Delete,
            contentDescription = "Delete ${participant.fullName}",
            tint = ErrorRed,
          )
        }
      }

      Text(
        text = participant.fullName,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        HistoryMetric(
          label = "Age (Group)",
          value = "${participant.age} (${participant.ageGroup})",
          modifier = Modifier.weight(1f),
        )
        HistoryMetric(label = "Sex", value = participant.sex, modifier = Modifier.weight(0.7f))
        HistoryMetric(
          label = "BMI",
          value = WellnessCalculator.formatBmi(participant.bmi),
          mono = true,
          modifier = Modifier.weight(0.8f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        HistoryMetric(
          label = "Weight",
          value = "${WellnessCalculator.formatMeasure(participant.weightKg)} kg",
          modifier = Modifier.weight(1f),
        )
        HistoryMetric(
          label = "Height",
          value = "${WellnessCalculator.formatMeasure(participant.heightCm)} cm",
          modifier = Modifier.weight(1f),
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Assessment",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = participant.assessmentMethod,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = SlsuBlue,
          )
        }
        BmiStatusBadge(category = category, statusText = participant.statusText)
      }
    }
  }
}

@Composable
private fun HistoryMetric(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  mono: Boolean = false,
) {
  Column(modifier = modifier) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontFamily = if (mono) JetBrainsMonoFamily else MaterialTheme.typography.bodyMedium.fontFamily,
      fontWeight = FontWeight.SemiBold,
    )
  }
}
