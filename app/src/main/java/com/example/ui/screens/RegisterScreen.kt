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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.Sex
import com.example.domain.WellnessCalculator
import com.example.ui.components.SlsuTopAppBar
import com.example.ui.components.StorageFullBanner
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OnErrorRedContainer
import com.example.ui.theme.SlsuBlue
import com.example.ui.theme.SlsuBlueContainer
import com.example.ui.theme.SlsuCyan
import com.example.ui.theme.SlsuCyanContainer
import com.example.ui.viewmodel.RegisterFormState

@Composable
fun RegisterScreen(
  formState: RegisterFormState,
  currentCount: Int,
  maxParticipants: Int,
  onUpdateName: (String) -> Unit,
  onUpdateAge: (String) -> Unit,
  onUpdateSex: (Sex) -> Unit,
  onUpdateWeight: (String) -> Unit,
  onUpdateHeight: (String) -> Unit,
  onSubmit: () -> Unit,
  onNavigateBack: () -> Unit,
) {
  val isFull = currentCount >= maxParticipants
  val errors = formState.errors

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      SlsuTopAppBar(
        title = "Register Participant",
        subtitle = "Slot ${minOf(currentCount + 1, maxParticipants)} of $maxParticipants",
        onNavigateBack = onNavigateBack,
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 700.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        if (isFull) {
          item { StorageFullBanner(maxParticipants = maxParticipants) }
        }

        if (!formState.generalError.isNullOrBlank()) {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth().testTag("register_error_banner"),
              shape = RoundedCornerShape(14.dp),
              color = ErrorRedContainer,
            ) {
              Text(
                text = formState.generalError,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = OnErrorRedContainer,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }

        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Text(
                text = "Participant Information",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = SlsuBlue,
              )

              // Full Name
              OutlinedTextField(
                value = formState.fullName,
                onValueChange = onUpdateName,
                label = { Text("Full Name") },
                placeholder = { Text("e.g. Juan Cruz") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                isError = errors.nameError != null,
                supportingText = {
                  if (errors.nameError != null) {
                    Text(errors.nameError, color = ErrorRed)
                  }
                },
                singleLine = true,
                keyboardOptions =
                  KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth().testTag("input_full_name"),
              )

              // Age
              OutlinedTextField(
                value = formState.ageText,
                onValueChange = onUpdateAge,
                label = { Text("Age (2 - 120)") },
                placeholder = { Text("e.g. 20") },
                leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null) },
                isError = errors.ageError != null,
                supportingText = {
                  if (errors.ageError != null) {
                    Text(errors.ageError, color = ErrorRed)
                  } else {
                    Text("Child (2-12) | Teen (13-19) | Adult (20-59) | Senior (60+)")
                  }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("input_age"),
              )

              // Sex Toggle Buttons
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "Sex",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  SexChoiceButton(
                    label = "Male",
                    icon = Icons.Filled.Male,
                    selected = formState.sex == Sex.MALE,
                    onClick = { onUpdateSex(Sex.MALE) },
                    modifier = Modifier.weight(1f).testTag("btn_sex_male"),
                  )
                  SexChoiceButton(
                    label = "Female",
                    icon = Icons.Filled.Female,
                    selected = formState.sex == Sex.FEMALE,
                    onClick = { onUpdateSex(Sex.FEMALE) },
                    modifier = Modifier.weight(1f).testTag("btn_sex_female"),
                  )
                }
                if (errors.sexError != null) {
                  Text(
                    text = errors.sexError,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRed,
                  )
                }
              }

              // Weight & Height
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                OutlinedTextField(
                  value = formState.weightText,
                  onValueChange = onUpdateWeight,
                  label = { Text("Weight (kg)") },
                  placeholder = { Text("2 - 500") },
                  leadingIcon = { Icon(Icons.Filled.MonitorWeight, contentDescription = null) },
                  isError = errors.weightError != null,
                  supportingText = {
                    if (errors.weightError != null) {
                      Text(errors.weightError, color = ErrorRed)
                    }
                  },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  modifier = Modifier.weight(1f).testTag("input_weight"),
                )
                OutlinedTextField(
                  value = formState.heightText,
                  onValueChange = onUpdateHeight,
                  label = { Text("Height (cm)") },
                  placeholder = { Text("50 - 280") },
                  leadingIcon = { Icon(Icons.Filled.Height, contentDescription = null) },
                  isError = errors.heightError != null,
                  supportingText = {
                    if (errors.heightError != null) {
                      Text(errors.heightError, color = ErrorRed)
                    }
                  },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  modifier = Modifier.weight(1f).testTag("input_height"),
                )
              }

              // Formula Hint
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = SlsuCyanContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Calculate,
                    contentDescription = null,
                    tint = SlsuBlue,
                  )
                  Text(
                    text = "BMI = Weight (kg) * 10000 / (Height (cm) * Height (cm))",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = JetBrainsMonoFamily,
                    color = SlsuBlue,
                  )
                }
              }

              // Submit CTA
              Button(
                onClick = onSubmit,
                modifier =
                  Modifier.fillMaxWidth().height(54.dp).testTag("btn_submit_registration"),
                shape = RoundedCornerShape(16.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = SlsuBlue,
                    contentColor = Color.White,
                  ),
              ) {
                Text(
                  text = "Calculate BMI & Generate Passport",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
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
private fun SexChoiceButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (selected) {
    Button(
      onClick = onClick,
      modifier = modifier.height(52.dp),
      shape = RoundedCornerShape(14.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = SlsuCyan,
          contentColor = Color.White,
        ),
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(label, fontWeight = FontWeight.Bold)
    }
  } else {
    OutlinedButton(
      onClick = onClick,
      modifier = modifier.height(52.dp),
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text(label, fontWeight = FontWeight.Medium)
    }
  }
}
