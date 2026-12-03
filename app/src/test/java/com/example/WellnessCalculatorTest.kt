package com.example

import com.example.domain.AgeGroup
import com.example.domain.BmiCategory
import com.example.domain.Sex
import com.example.domain.ValidationResult
import com.example.domain.WellnessCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WellnessCalculatorTest {

  @Test
  fun testExact16DemoSeedsCategoriesAndStatuses() {
    val expectedStatuses =
      listOf(
        "Underweight (Child Male)",
        "Normal range (Child Female)",
        "Overweight (Child Male)",
        "Obesity range (Child Female)",
        "Underweight (Teen Male)",
        "Normal range (Teen Female)",
        "Overweight (Teen Male)",
        "Obesity range (Teen Female)",
        "Underweight (Adult Male)",
        "Normal range (Adult Female)",
        "Overweight (Adult Male)",
        "Obesity range (Adult Female)",
        "Underweight (Senior)",
        "Normal range (Senior)",
        "Overweight (Senior)",
        "Obesity range (Senior)",
      )

    assertEquals(16, WellnessCalculator.demoSeeds.size)
    WellnessCalculator.demoSeeds.forEachIndexed { index, seed ->
      val result =
        WellnessCalculator.assess(seed.age, seed.sex, seed.weightKg, seed.heightCm)
      assertEquals("Seed #$index (${seed.fullName})", expectedStatuses[index], result.statusText)
    }
  }

  @Test
  fun testExactCutoffsChildTeenAdultSenior() {
    // Child Male: < 14.0, < 18.5, < 20.0, else Obesity
    assertEquals(BmiCategory.UNDERWEIGHT, WellnessCalculator.getBmiCategory(13.99, AgeGroup.CHILD, Sex.MALE))
    assertEquals(BmiCategory.NORMAL, WellnessCalculator.getBmiCategory(14.0, AgeGroup.CHILD, Sex.MALE))
    assertEquals(BmiCategory.OVERWEIGHT, WellnessCalculator.getBmiCategory(18.5, AgeGroup.CHILD, Sex.MALE))
    assertEquals(BmiCategory.OBESITY, WellnessCalculator.getBmiCategory(20.0, AgeGroup.CHILD, Sex.MALE))

    // Child Female: < 13.8, < 18.2, < 19.8, else Obesity
    assertEquals(BmiCategory.UNDERWEIGHT, WellnessCalculator.getBmiCategory(13.79, AgeGroup.CHILD, Sex.FEMALE))
    assertEquals(BmiCategory.NORMAL, WellnessCalculator.getBmiCategory(13.8, AgeGroup.CHILD, Sex.FEMALE))
    assertEquals(BmiCategory.OVERWEIGHT, WellnessCalculator.getBmiCategory(18.2, AgeGroup.CHILD, Sex.FEMALE))
    assertEquals(BmiCategory.OBESITY, WellnessCalculator.getBmiCategory(19.8, AgeGroup.CHILD, Sex.FEMALE))

    // Teen Male: < 16.5, < 23.5, < 27.0, else Obesity
    assertEquals(BmiCategory.UNDERWEIGHT, WellnessCalculator.getBmiCategory(16.49, AgeGroup.TEEN, Sex.MALE))
    assertEquals(BmiCategory.NORMAL, WellnessCalculator.getBmiCategory(16.5, AgeGroup.TEEN, Sex.MALE))
    assertEquals(BmiCategory.OVERWEIGHT, WellnessCalculator.getBmiCategory(23.5, AgeGroup.TEEN, Sex.MALE))
    assertEquals(BmiCategory.OBESITY, WellnessCalculator.getBmiCategory(27.0, AgeGroup.TEEN, Sex.MALE))

    // Teen Female: < 16.0, < 23.0, < 26.5, else Obesity
    assertEquals(BmiCategory.UNDERWEIGHT, WellnessCalculator.getBmiCategory(15.99, AgeGroup.TEEN, Sex.FEMALE))
    assertEquals(BmiCategory.NORMAL, WellnessCalculator.getBmiCategory(16.0, AgeGroup.TEEN, Sex.FEMALE))
    assertEquals(BmiCategory.OVERWEIGHT, WellnessCalculator.getBmiCategory(23.0, AgeGroup.TEEN, Sex.FEMALE))
    assertEquals(BmiCategory.OBESITY, WellnessCalculator.getBmiCategory(26.5, AgeGroup.TEEN, Sex.FEMALE))

    // Adult: < 18.5, < 25.0, < 30.0, else Obesity
    assertEquals(BmiCategory.UNDERWEIGHT, WellnessCalculator.getBmiCategory(18.49, AgeGroup.ADULT, Sex.MALE))
    assertEquals(BmiCategory.NORMAL, WellnessCalculator.getBmiCategory(18.5, AgeGroup.ADULT, Sex.FEMALE))
    assertEquals(BmiCategory.OVERWEIGHT, WellnessCalculator.getBmiCategory(25.0, AgeGroup.ADULT, Sex.MALE))
    assertEquals(BmiCategory.OBESITY, WellnessCalculator.getBmiCategory(30.0, AgeGroup.ADULT, Sex.FEMALE))

    // Senior: < 22.0, < 27.0, < 30.0, else Obesity
    assertEquals(BmiCategory.UNDERWEIGHT, WellnessCalculator.getBmiCategory(21.99, AgeGroup.SENIOR, Sex.MALE))
    assertEquals(BmiCategory.NORMAL, WellnessCalculator.getBmiCategory(22.0, AgeGroup.SENIOR, Sex.FEMALE))
    assertEquals(BmiCategory.OVERWEIGHT, WellnessCalculator.getBmiCategory(27.0, AgeGroup.SENIOR, Sex.MALE))
    assertEquals(BmiCategory.OBESITY, WellnessCalculator.getBmiCategory(30.0, AgeGroup.SENIOR, Sex.FEMALE))
  }

  @Test
  fun testAssessmentMethodsAndHealthAdvice() {
    assertEquals("BMI-FOR-AGE ASSESSMENT", WellnessCalculator.getAssessmentMethod(19))
    assertEquals("ADULT BMI ASSESSMENT", WellnessCalculator.getAssessmentMethod(20))
    assertEquals("ADULT BMI ASSESSMENT", WellnessCalculator.getAssessmentMethod(59))
    assertEquals("SENIOR BMI ASSESSMENT", WellnessCalculator.getAssessmentMethod(60))

    assertEquals(
      "Maintain balanced nutrition and consult the school clinic if needed.",
      WellnessCalculator.getHealthAdvice(BmiCategory.UNDERWEIGHT, AgeGroup.ADULT, Sex.MALE),
    )
    assertEquals(
      "Focus on balanced meals and regular physical activity.",
      WellnessCalculator.getHealthAdvice(BmiCategory.OVERWEIGHT, AgeGroup.ADULT, Sex.FEMALE),
    )
    assertEquals(
      "Choose nutritious foods and stay physically active.",
      WellnessCalculator.getHealthAdvice(BmiCategory.OBESITY, AgeGroup.ADULT, Sex.MALE),
    )
    assertEquals(
      "Maintain muscle health, do suitable exercise and have regular check-ups.",
      WellnessCalculator.getHealthAdvice(BmiCategory.NORMAL, AgeGroup.SENIOR, Sex.FEMALE),
    )
    assertEquals(
      "Support healthy growth and avoid dieting without medical advice.",
      WellnessCalculator.getHealthAdvice(BmiCategory.NORMAL, AgeGroup.TEEN, Sex.MALE),
    )
    assertEquals(
      "Maintain a balanced lifestyle and regular physical activity.",
      WellnessCalculator.getHealthAdvice(BmiCategory.NORMAL, AgeGroup.ADULT, Sex.FEMALE),
    )
  }

  @Test
  fun testValidationAndPassportFormatting() {
    val invalid = WellnessCalculator.validateInputs("", "1", null, "0", "40")
    assertTrue(invalid is ValidationResult.Invalid)
    val errors = (invalid as ValidationResult.Invalid).errors
    assertTrue(errors.nameError != null)
    assertTrue(errors.ageError != null)
    assertTrue(errors.sexError != null)
    assertTrue(errors.weightError != null)
    assertTrue(errors.heightError != null)

    assertEquals("SLSU-2026-001", WellnessCalculator.formatPassportId(1, 2026))
    assertEquals("SLSU-2026-016", WellnessCalculator.formatPassportId(16, 2026))
    assertEquals(22, WellnessCalculator.bmiIndicatorStarCount(22.15))
    assertEquals(40, WellnessCalculator.bmiIndicatorStarCount(45.8))
    val bar = WellnessCalculator.bmiIndicatorBar(22.15)
    assertEquals(22, bar.count { it == '*' })
    assertEquals(42, bar.length)
  }

  @Test
  fun testParticipantLimitValidation() {
    assertEquals(50 to null, WellnessCalculator.validateParticipantLimit("50"))
    assertEquals(1 to null, WellnessCalculator.validateParticipantLimit("1"))
    assertEquals(500 to null, WellnessCalculator.validateParticipantLimit("500"))
    assertTrue(WellnessCalculator.validateParticipantLimit("").second != null)
    assertTrue(WellnessCalculator.validateParticipantLimit("0").second != null)
    assertTrue(WellnessCalculator.validateParticipantLimit("-5").second != null)
    assertTrue(WellnessCalculator.validateParticipantLimit("501").second != null)
    assertTrue(WellnessCalculator.validateParticipantLimit("abc").second != null)
  }
}
