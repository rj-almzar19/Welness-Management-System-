package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.BmiCategory
import com.example.domain.WellnessCalculator
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.InfoSky
import com.example.ui.theme.InfoSkyContainer
import com.example.ui.theme.OnErrorRedContainer
import com.example.ui.theme.OnInfoSkyContainer
import com.example.ui.theme.OnSuccessGreenContainer
import com.example.ui.theme.OnWarningAmberContainer
import com.example.ui.theme.SlsuBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlsuTopAppBar(
  title: String,
  subtitle: String? = null,
  onNavigateBack: (() -> Unit)? = null,
) {
  TopAppBar(
    title = {
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    },
    navigationIcon = {
      if (onNavigateBack != null) {
        IconButton(
          onClick = onNavigateBack,
          modifier = Modifier.testTag("btn_nav_back"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = Color.White,
          )
        }
      }
    },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = SlsuBlue,
        titleContentColor = Color.White,
        navigationIconContentColor = Color.White,
      ),
  )
}

@Composable
fun StorageFullBanner(
  maxParticipants: Int = WellnessCalculator.DEFAULT_MAX_PARTICIPANTS,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("storage_full_warning"),
    shape = RoundedCornerShape(14.dp),
    color = ErrorRedContainer,
    tonalElevation = 2.dp,
  ) {
    Row(
      modifier =
        Modifier.border(1.dp, ErrorRed.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.Warning,
        contentDescription = "Warning",
        tint = ErrorRed,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = WellnessCalculator.STORAGE_FULL_MESSAGE,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = OnErrorRedContainer,
        )
        Text(
          text =
            "Maximum of $maxParticipants records reached. Delete a record or raise the limit to add more.",
          style = MaterialTheme.typography.bodySmall,
          color = OnErrorRedContainer.copy(alpha = 0.85f),
        )
      }
    }
  }
}

@Composable
fun FeedbackBanner(
  message: String,
  isError: Boolean,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg = if (isError) ErrorRedContainer else SuccessGreenContainer
  val fg = if (isError) OnErrorRedContainer else OnSuccessGreenContainer
  val accent = if (isError) ErrorRed else SuccessGreen
  val icon = if (isError) Icons.Filled.Warning else Icons.Filled.CheckCircle

  Surface(
    onClick = onDismiss,
    modifier = modifier.fillMaxWidth().testTag("feedback_banner"),
    shape = RoundedCornerShape(14.dp),
    color = bg,
    tonalElevation = 2.dp,
  ) {
    Row(
      modifier =
        Modifier.border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
          .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = if (isError) "Error" else "Success",
        tint = accent,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = fg,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

fun categoryColors(category: BmiCategory): Triple<Color, Color, Color> =
  when (category) {
    BmiCategory.UNDERWEIGHT -> Triple(InfoSky, InfoSkyContainer, OnInfoSkyContainer)
    BmiCategory.NORMAL -> Triple(SuccessGreen, SuccessGreenContainer, OnSuccessGreenContainer)
    BmiCategory.OVERWEIGHT -> Triple(WarningAmber, WarningAmberContainer, OnWarningAmberContainer)
    BmiCategory.OBESITY -> Triple(ErrorRed, ErrorRedContainer, OnErrorRedContainer)
  }

@Composable
fun BmiStatusBadge(
  category: BmiCategory,
  statusText: String,
  modifier: Modifier = Modifier,
) {
  val (dotColor, bgColor, textColor) = categoryColors(category)
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(999.dp))
        .background(bgColor)
        .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
    Text(
      text = statusText,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = textColor,
    )
  }
}
