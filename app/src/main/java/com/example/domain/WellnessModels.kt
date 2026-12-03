package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.round

enum class Sex(val label: String) {
  MALE("Male"),
  FEMALE("Female");

  companion object {
    fun fromLabel(label: String): Sex =
      entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: MALE
  }
}

enum class AgeGroup(val label: String, val ageRangeLabel: String) {
  CHILD("Child", "2-12"),
  TEEN("Teen", "13-19"),
  ADULT("Adult", "20-59"),
  SENIOR("Senior", "60+");

  companion object {
    fun fromLabel(label: String): AgeGroup =
      entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: ADULT
  }
}

enum class BmiCategory(val label: String) {
  UNDERWEIGHT("Underweight"),
  NORMAL("Normal range"),
  OVERWEIGHT("Overweight"),
  OBESITY("Obesity range");

  companion object {
    fun fromLabel(label: String): BmiCategory =
      entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: NORMAL
  }
}

data class ValidationErrors(
  val nameError: String? = null,
  val ageError: String? = null,
  val sexError: String? = null,
  val weightError: String? = null,
  val heightError: String? = null,
) {
  val hasErrors: Boolean
    get() =
      nameError != null ||
        ageError != null ||
        sexError != null ||
        weightError != null ||
        heightError != null
}

data class ValidatedInput(
  val fullName: String,
  val age: Int,
  val sex: Sex,
  val weightKg: Double,
  val heightCm: Double,
)

sealed interface ValidationResult {
  data class Valid(val input: ValidatedInput) : ValidationResult

  data class Invalid(val errors: ValidationErrors) : ValidationResult
}

data class BmiAssessment(
  val bmi: Double,
  val ageGroup: AgeGroup,
  val assessmentMethod: String,
  val category: BmiCategory,
  val statusText: String,
  val healthAdvice: String,
)

data class DemoSeed(
  val fullName: String,
  val age: Int,
  val sex: Sex,
  val weightKg: Double,
  val heightCm: Double,
)

object WellnessCalculator {
  const val DEFAULT_MAX_PARTICIPANTS = 20
  const val MAX_PARTICIPANTS = DEFAULT_MAX_PARTICIPANTS
  const val MIN_PARTICIPANT_LIMIT = 1
  const val MAX_PARTICIPANT_LIMIT = 500
  const val STORAGE_FULL_MESSAGE = "Participant storage is full!"

  fun validateParticipantLimit(limitText: String): Pair<Int?, String?> {
    val trimmed = limitText.trim()
    if (trimmed.isEmpty()) return null to "Please enter a participant limit."
    val parsed = trimmed.toIntOrNull() ?: return null to "Enter a valid whole number."
    if (parsed < MIN_PARTICIPANT_LIMIT || parsed > MAX_PARTICIPANT_LIMIT) {
      return null to "Limit must be between $MIN_PARTICIPANT_LIMIT and $MAX_PARTICIPANT_LIMIT."
    }
    return parsed to null
  }

  val demoSeeds: List<DemoSeed> =
    listOf(
      DemoSeed("Juan Cruz", 10, Sex.MALE, 20.0, 130.0),
      DemoSeed("Maria Cruz", 9, Sex.FEMALE, 27.0, 130.0),
      DemoSeed("Jose Cruz", 11, Sex.MALE, 32.0, 130.0),
      DemoSeed("Ana Cruz", 12, Sex.FEMALE, 35.0, 130.0),
      DemoSeed("Mark Reyes", 15, Sex.MALE, 38.0, 160.0),
      DemoSeed("Grace Reyes", 16, Sex.FEMALE, 51.0, 160.0),
      DemoSeed("Kevin Reyes", 17, Sex.MALE, 64.0, 160.0),
      DemoSeed("Sofia Reyes", 18, Sex.FEMALE, 72.0, 160.0),
      DemoSeed("Pedro Lim", 25, Sex.MALE, 49.0, 170.0),
      DemoSeed("Rosa Lim", 28, Sex.FEMALE, 64.0, 170.0),
      DemoSeed("Carlo Lim", 32, Sex.MALE, 78.0, 170.0),
      DemoSeed("Elena Lim", 35, Sex.FEMALE, 92.0, 170.0),
      DemoSeed("Lolo Ramos", 65, Sex.MALE, 51.0, 160.0),
      DemoSeed("Lola Ramos", 68, Sex.FEMALE, 61.0, 160.0),
      DemoSeed("Lolo Santos", 70, Sex.MALE, 72.0, 160.0),
      DemoSeed("Lola Santos", 72, Sex.FEMALE, 82.0, 160.0),
    )

  fun validateInputs(
    name: String,
    ageText: String,
    sex: Sex?,
    weightText: String,
    heightText: String,
  ): ValidationResult {
    val trimmedName = name.trim()
    val nameError = if (trimmedName.isEmpty()) "Full Name cannot be empty." else null

    val parsedAge = ageText.trim().toIntOrNull()
    val ageError =
      when {
        ageText.trim().isEmpty() -> "Age is required."
        parsedAge == null -> "Enter a valid whole number for age."
        parsedAge !in 2..120 -> "Age must be between 2 and 120."
        else -> null
      }

    val sexError = if (sex == null) "Please select Male or Female." else null

    val parsedWeight = weightText.trim().toDoubleOrNull()
    val weightError =
      when {
        weightText.trim().isEmpty() -> "Weight is required."
        parsedWeight == null || parsedWeight.isNaN() || parsedWeight.isInfinite() ->
          "Enter a valid weight in kg."
        parsedWeight <= 0.0 -> "Weight must be greater than 0."
        parsedWeight < 2.0 || parsedWeight > 500.0 -> "Weight must be between 2 and 500 kg."
        else -> null
      }

    val parsedHeight = heightText.trim().toDoubleOrNull()
    val heightError =
      when {
        heightText.trim().isEmpty() -> "Height is required."
        parsedHeight == null || parsedHeight.isNaN() || parsedHeight.isInfinite() ->
          "Enter a valid height in cm."
        parsedHeight <= 0.0 -> "Height must be greater than 0."
        parsedHeight < 50.0 || parsedHeight > 280.0 -> "Height must be between 50 and 280 cm."
        else -> null
      }

    val errors =
      ValidationErrors(
        nameError = nameError,
        ageError = ageError,
        sexError = sexError,
        weightError = weightError,
        heightError = heightError,
      )

    return if (errors.hasErrors) {
      ValidationResult.Invalid(errors)
    } else {
      ValidationResult.Valid(
        ValidatedInput(
          fullName = trimmedName,
          age = parsedAge!!,
          sex = sex!!,
          weightKg = parsedWeight!!,
          heightCm = parsedHeight!!,
        )
      )
    }
  }

  fun calculateBmi(weightKg: Double, heightCm: Double): Double {
    val raw = weightKg * 10000.0 / (heightCm * heightCm)
    return round(raw * 100.0) / 100.0
  }

  fun getAgeGroup(age: Int): AgeGroup =
    when {
      age in 2..12 -> AgeGroup.CHILD
      age in 13..19 -> AgeGroup.TEEN
      age in 20..59 -> AgeGroup.ADULT
      else -> AgeGroup.SENIOR
    }

  fun getAssessmentMethod(age: Int): String =
    when {
      age < 20 -> "BMI-FOR-AGE ASSESSMENT"
      age >= 60 -> "SENIOR BMI ASSESSMENT"
      else -> "ADULT BMI ASSESSMENT"
    }

  fun getBmiCategory(bmi: Double, ageGroup: AgeGroup, sex: Sex): BmiCategory =
    when (ageGroup) {
      AgeGroup.CHILD -> {
        if (sex == Sex.MALE) {
          when {
            bmi < 14.0 -> BmiCategory.UNDERWEIGHT
            bmi < 18.5 -> BmiCategory.NORMAL
            bmi < 20.0 -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESITY
          }
        } else {
          when {
            bmi < 13.8 -> BmiCategory.UNDERWEIGHT
            bmi < 18.2 -> BmiCategory.NORMAL
            bmi < 19.8 -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESITY
          }
        }
      }
      AgeGroup.TEEN -> {
        if (sex == Sex.MALE) {
          when {
            bmi < 16.5 -> BmiCategory.UNDERWEIGHT
            bmi < 23.5 -> BmiCategory.NORMAL
            bmi < 27.0 -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESITY
          }
        } else {
          when {
            bmi < 16.0 -> BmiCategory.UNDERWEIGHT
            bmi < 23.0 -> BmiCategory.NORMAL
            bmi < 26.5 -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESITY
          }
        }
      }
      AgeGroup.ADULT -> {
        when {
          bmi < 18.5 -> BmiCategory.UNDERWEIGHT
          bmi < 25.0 -> BmiCategory.NORMAL
          bmi < 30.0 -> BmiCategory.OVERWEIGHT
          else -> BmiCategory.OBESITY
        }
      }
      AgeGroup.SENIOR -> {
        when {
          bmi < 22.0 -> BmiCategory.UNDERWEIGHT
          bmi < 27.0 -> BmiCategory.NORMAL
          bmi < 30.0 -> BmiCategory.OVERWEIGHT
          else -> BmiCategory.OBESITY
        }
      }
    }

  fun formatStatus(category: BmiCategory, ageGroup: AgeGroup, sex: Sex): String =
    if (ageGroup == AgeGroup.SENIOR) {
      "${category.label} (Senior)"
    } else {
      "${category.label} (${ageGroup.label} ${sex.label})"
    }

  fun getHealthAdvice(category: BmiCategory, ageGroup: AgeGroup, sex: Sex): String =
    when {
      category == BmiCategory.UNDERWEIGHT ->
        "Maintain balanced nutrition and consult the school clinic if needed."
      (category == BmiCategory.OVERWEIGHT || category == BmiCategory.OBESITY) &&
        sex == Sex.FEMALE -> "Focus on balanced meals and regular physical activity."
      (category == BmiCategory.OVERWEIGHT || category == BmiCategory.OBESITY) &&
        sex == Sex.MALE -> "Choose nutritious foods and stay physically active."
      ageGroup == AgeGroup.SENIOR ->
        "Maintain muscle health, do suitable exercise and have regular check-ups."
      ageGroup == AgeGroup.CHILD || ageGroup == AgeGroup.TEEN ->
        "Support healthy growth and avoid dieting without medical advice."
      else -> "Maintain a balanced lifestyle and regular physical activity."
    }

  fun assess(age: Int, sex: Sex, weightKg: Double, heightCm: Double): BmiAssessment {
    val bmi = calculateBmi(weightKg, heightCm)
    val ageGroup = getAgeGroup(age)
    val method = getAssessmentMethod(age)
    val category = getBmiCategory(bmi, ageGroup, sex)
    val statusText = formatStatus(category, ageGroup, sex)
    val advice = getHealthAdvice(category, ageGroup, sex)
    return BmiAssessment(
      bmi = bmi,
      ageGroup = ageGroup,
      assessmentMethod = method,
      category = category,
      statusText = statusText,
      healthAdvice = advice,
    )
  }

  fun bmiIndicatorStarCount(bmi: Double): Int = min(bmi.toInt(), 40).coerceAtLeast(0)

  fun bmiIndicatorBar(bmi: Double): String {
    val stars = bmiIndicatorStarCount(bmi)
    val dots = (40 - stars).coerceAtLeast(0)
    return "[" + "*".repeat(stars) + ".".repeat(dots) + "]"
  }

  fun formatPassportId(sequenceNumber: Int, year: Int = currentYear()): String {
    val padded = sequenceNumber.toString().padStart(3, '0')
    return "SLSU-$year-$padded"
  }

  fun formatDateIssued(epochMillis: Long): String {
    val formatter = SimpleDateFormat("MMMM dd, yyyy", Locale.ENGLISH)
    return formatter.format(Date(epochMillis))
  }

  fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

  fun formatBmi(bmi: Double): String = String.format(Locale.US, "%.2f", bmi)

  fun formatMeasure(value: Double): String =
    if (value % 1.0 == 0.0) {
      value.toInt().toString()
    } else {
      String.format(Locale.US, "%.1f", value)
    }
}
