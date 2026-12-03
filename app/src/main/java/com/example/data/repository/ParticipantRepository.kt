package com.example.data.repository

import android.content.Context
import com.example.data.local.ParticipantDao
import com.example.data.local.ParticipantEntity
import com.example.domain.Sex
import com.example.domain.WellnessCalculator
import kotlin.math.max
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface RegisterOutcome {
  data class Success(val participant: ParticipantEntity) : RegisterOutcome

  data object StorageFull : RegisterOutcome
}

sealed interface DemoLoadOutcome {
  data class Loaded(val addedCount: Int, val reachedLimit: Boolean) : DemoLoadOutcome

  data object StorageFull : DemoLoadOutcome
}

class ParticipantRepository(
  private val participantDao: ParticipantDao,
  context: Context,
) {
  private val prefs =
    context.applicationContext.getSharedPreferences("slsu_wellness_prefs", Context.MODE_PRIVATE)

  private val _maxParticipantsFlow =
    MutableStateFlow(
      prefs
        .getInt(KEY_MAX_PARTICIPANTS, WellnessCalculator.DEFAULT_MAX_PARTICIPANTS)
        .coerceIn(WellnessCalculator.MIN_PARTICIPANT_LIMIT, WellnessCalculator.MAX_PARTICIPANT_LIMIT)
    )
  val maxParticipantsFlow: StateFlow<Int> = _maxParticipantsFlow.asStateFlow()

  val participantsFlow: Flow<List<ParticipantEntity>> = participantDao.observeAll()

  fun setMaxParticipants(limit: Int) {
    val clamped =
      limit.coerceIn(WellnessCalculator.MIN_PARTICIPANT_LIMIT, WellnessCalculator.MAX_PARTICIPANT_LIMIT)
    prefs.edit().putInt(KEY_MAX_PARTICIPANTS, clamped).apply()
    _maxParticipantsFlow.value = clamped
  }

  private suspend fun allocateNextSequenceNumbers(count: Int): List<Int> {
    val maxInDb = participantDao.getMaxSequenceNumber() ?: 0
    val storedNext = prefs.getInt(KEY_NEXT_SEQUENCE, 1)
    val startSeq = max(storedNext, maxInDb + 1)
    val nextAfter = startSeq + count
    prefs.edit().putInt(KEY_NEXT_SEQUENCE, nextAfter).apply()
    return (startSeq until nextAfter).toList()
  }

  suspend fun registerParticipant(
    fullName: String,
    age: Int,
    sex: Sex,
    weightKg: Double,
    heightCm: Double,
  ): RegisterOutcome {
    val currentCount = participantDao.getCount()
    if (currentCount >= _maxParticipantsFlow.value) {
      return RegisterOutcome.StorageFull
    }

    val seq = allocateNextSequenceNumbers(1).first()
    val now = System.currentTimeMillis()
    val assessment = WellnessCalculator.assess(age, sex, weightKg, heightCm)
    val entity =
      ParticipantEntity(
        sequenceNumber = seq,
        passportId = WellnessCalculator.formatPassportId(seq),
        fullName = fullName.trim(),
        age = age,
        sex = sex.label,
        weightKg = weightKg,
        heightCm = heightCm,
        bmi = assessment.bmi,
        ageGroup = assessment.ageGroup.label,
        assessmentMethod = assessment.assessmentMethod,
        bmiCategory = assessment.category.label,
        statusText = assessment.statusText,
        healthAdvice = assessment.healthAdvice,
        dateIssuedMillis = now,
        dateIssuedFormatted = WellnessCalculator.formatDateIssued(now),
      )
    val insertedId = participantDao.insert(entity)
    return RegisterOutcome.Success(entity.copy(id = insertedId))
  }

  suspend fun loadDemoData(): DemoLoadOutcome {
    val currentCount = participantDao.getCount()
    val maxLimit = _maxParticipantsFlow.value
    val remaining = maxLimit - currentCount
    if (remaining <= 0) {
      return DemoLoadOutcome.StorageFull
    }

    val seedsToInsert = WellnessCalculator.demoSeeds.take(remaining)
    val seqs = allocateNextSequenceNumbers(seedsToInsert.size)
    val now = System.currentTimeMillis()
    val formattedDate = WellnessCalculator.formatDateIssued(now)

    val entities =
      seedsToInsert.mapIndexed { index, seed ->
        val seq = seqs[index]
        val assessment =
          WellnessCalculator.assess(seed.age, seed.sex, seed.weightKg, seed.heightCm)
        ParticipantEntity(
          sequenceNumber = seq,
          passportId = WellnessCalculator.formatPassportId(seq),
          fullName = seed.fullName,
          age = seed.age,
          sex = seed.sex.label,
          weightKg = seed.weightKg,
          heightCm = seed.heightCm,
          bmi = assessment.bmi,
          ageGroup = assessment.ageGroup.label,
          assessmentMethod = assessment.assessmentMethod,
          bmiCategory = assessment.category.label,
          statusText = assessment.statusText,
          healthAdvice = assessment.healthAdvice,
          dateIssuedMillis = now,
          dateIssuedFormatted = formattedDate,
        )
      }

    participantDao.insertAll(entities)
    val reachedLimit =
      currentCount + entities.size >= maxLimit ||
        entities.size < WellnessCalculator.demoSeeds.size
    return DemoLoadOutcome.Loaded(addedCount = entities.size, reachedLimit = reachedLimit)
  }

  suspend fun getById(id: Long): ParticipantEntity? = participantDao.getById(id)

  suspend fun deleteById(id: Long) {
    participantDao.deleteById(id)
  }

  suspend fun clearAll() {
    participantDao.deleteAll()
    prefs.edit().putInt(KEY_NEXT_SEQUENCE, 1).apply()
  }

  companion object {
    private const val KEY_NEXT_SEQUENCE = "next_passport_sequence"
    private const val KEY_MAX_PARTICIPANTS = "max_participants_limit"
  }
}
