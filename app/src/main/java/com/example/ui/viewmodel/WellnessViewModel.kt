package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ParticipantEntity
import com.example.data.local.WellnessDatabase
import com.example.data.repository.DemoLoadOutcome
import com.example.data.repository.ParticipantRepository
import com.example.data.repository.RegisterOutcome
import com.example.domain.AgeGroup
import com.example.domain.Sex
import com.example.domain.ValidationErrors
import com.example.domain.ValidationResult
import com.example.domain.WellnessCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterFormState(
  val fullName: String = "",
  val ageText: String = "",
  val sex: Sex? = Sex.MALE,
  val weightText: String = "",
  val heightText: String = "",
  val errors: ValidationErrors = ValidationErrors(),
  val generalError: String? = null,
)

data class HistoryFilterState(
  val searchQuery: String = "",
  val ageGroupFilter: AgeGroup? = null,
  val sexFilter: Sex? = null,
)

data class StatisticsState(
  val totalParticipants: Int = 0,
  val averageBmi: Double = 0.0,
  val lowestBmi: Double = 0.0,
  val highestBmi: Double = 0.0,
  val maleCount: Int = 0,
  val femaleCount: Int = 0,
  val childCount: Int = 0,
  val teenCount: Int = 0,
  val adultCount: Int = 0,
  val seniorCount: Int = 0,
)

class WellnessViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: ParticipantRepository

  init {
    val db = WellnessDatabase.getInstance(application)
    repository = ParticipantRepository(db.participantDao(), application)
  }

  val participants: StateFlow<List<ParticipantEntity>> =
    repository.participantsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val maxParticipants: StateFlow<Int> = repository.maxParticipantsFlow

  private val _formState = MutableStateFlow(RegisterFormState())
  val formState: StateFlow<RegisterFormState> = _formState.asStateFlow()

  private val _selectedParticipant = MutableStateFlow<ParticipantEntity?>(null)
  val selectedParticipant: StateFlow<ParticipantEntity?> = _selectedParticipant.asStateFlow()

  private val _filterState = MutableStateFlow(HistoryFilterState())
  val filterState: StateFlow<HistoryFilterState> = _filterState.asStateFlow()

  private val _bannerMessage = MutableStateFlow<Pair<String, Boolean>?>(null)
  val bannerMessage: StateFlow<Pair<String, Boolean>?> = _bannerMessage.asStateFlow()

  val filteredParticipants: StateFlow<List<ParticipantEntity>> =
    combine(participants, _filterState) { list, filters ->
        list.filter { p ->
          val matchesQuery =
            filters.searchQuery.isBlank() ||
              p.fullName.contains(filters.searchQuery.trim(), ignoreCase = true) ||
              p.passportId.contains(filters.searchQuery.trim(), ignoreCase = true)
          val matchesAge =
            filters.ageGroupFilter == null ||
              p.ageGroup.equals(filters.ageGroupFilter.label, ignoreCase = true)
          val matchesSex =
            filters.sexFilter == null || p.sex.equals(filters.sexFilter.label, ignoreCase = true)
          matchesQuery && matchesAge && matchesSex
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
      )

  val statistics: StateFlow<StatisticsState> =
    participants
      .map { list ->
        if (list.isEmpty()) {
          StatisticsState()
        } else {
          val bmis = list.map { it.bmi }
          StatisticsState(
            totalParticipants = list.size,
            averageBmi = kotlin.math.round((bmis.average()) * 100.0) / 100.0,
            lowestBmi = bmis.minOrNull() ?: 0.0,
            highestBmi = bmis.maxOrNull() ?: 0.0,
            maleCount = list.count { it.sex.equals(Sex.MALE.label, ignoreCase = true) },
            femaleCount = list.count { it.sex.equals(Sex.FEMALE.label, ignoreCase = true) },
            childCount = list.count { it.ageGroup.equals(AgeGroup.CHILD.label, ignoreCase = true) },
            teenCount = list.count { it.ageGroup.equals(AgeGroup.TEEN.label, ignoreCase = true) },
            adultCount = list.count { it.ageGroup.equals(AgeGroup.ADULT.label, ignoreCase = true) },
            seniorCount = list.count { it.ageGroup.equals(AgeGroup.SENIOR.label, ignoreCase = true) },
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsState(),
      )

  fun updateFullName(value: String) {
    _formState.update {
      it.copy(fullName = value, errors = it.errors.copy(nameError = null), generalError = null)
    }
  }

  fun updateAge(value: String) {
    _formState.update {
      it.copy(ageText = value, errors = it.errors.copy(ageError = null), generalError = null)
    }
  }

  fun updateSex(sex: Sex) {
    _formState.update {
      it.copy(sex = sex, errors = it.errors.copy(sexError = null), generalError = null)
    }
  }

  fun updateWeight(value: String) {
    _formState.update {
      it.copy(weightText = value, errors = it.errors.copy(weightError = null), generalError = null)
    }
  }

  fun updateHeight(value: String) {
    _formState.update {
      it.copy(heightText = value, errors = it.errors.copy(heightError = null), generalError = null)
    }
  }

  fun clearForm() {
    _formState.value = RegisterFormState()
  }

  fun submitRegistration(onSuccess: () -> Unit) {
    val current = _formState.value
    when (
      val validation =
        WellnessCalculator.validateInputs(
          name = current.fullName,
          ageText = current.ageText,
          sex = current.sex,
          weightText = current.weightText,
          heightText = current.heightText,
        )
    ) {
      is ValidationResult.Invalid -> {
        _formState.update {
          it.copy(
            errors = validation.errors,
            generalError = "Please fix the highlighted fields below.",
          )
        }
      }
      is ValidationResult.Valid -> {
        viewModelScope.launch {
          val input = validation.input
          when (
            val outcome =
              repository.registerParticipant(
                fullName = input.fullName,
                age = input.age,
                sex = input.sex,
                weightKg = input.weightKg,
                heightCm = input.heightCm,
              )
          ) {
            is RegisterOutcome.StorageFull -> {
              _formState.update {
                it.copy(generalError = WellnessCalculator.STORAGE_FULL_MESSAGE)
              }
              _bannerMessage.value = WellnessCalculator.STORAGE_FULL_MESSAGE to true
            }
            is RegisterOutcome.Success -> {
              _selectedParticipant.value = outcome.participant
              _formState.value = RegisterFormState()
              onSuccess()
            }
          }
        }
      }
    }
  }

  fun selectParticipantForReport(participant: ParticipantEntity) {
    _selectedParticipant.value = participant
  }

  fun loadDemoData() {
    viewModelScope.launch {
      when (val outcome = repository.loadDemoData()) {
        is DemoLoadOutcome.StorageFull -> {
          _bannerMessage.value = WellnessCalculator.STORAGE_FULL_MESSAGE to true
        }
        is DemoLoadOutcome.Loaded -> {
          val msg =
            if (outcome.reachedLimit) {
              "Loaded ${outcome.addedCount} demo records. ${WellnessCalculator.STORAGE_FULL_MESSAGE}"
            } else {
              "Loaded ${outcome.addedCount} SLSU demo participants!"
            }
          _bannerMessage.value = msg to outcome.reachedLimit
        }
      }
    }
  }

  fun deleteParticipant(id: Long) {
    viewModelScope.launch {
      repository.deleteById(id)
      if (_selectedParticipant.value?.id == id) {
        _selectedParticipant.value = null
      }
      _bannerMessage.value = "Participant record removed." to false
    }
  }

  fun clearAllParticipants() {
    viewModelScope.launch {
      repository.clearAll()
      _selectedParticipant.value = null
      _bannerMessage.value = "All participant records cleared." to false
    }
  }

  fun updateSearchQuery(query: String) {
    _filterState.update { it.copy(searchQuery = query) }
  }

  fun updateAgeGroupFilter(ageGroup: AgeGroup?) {
    _filterState.update { it.copy(ageGroupFilter = ageGroup) }
  }

  fun updateSexFilter(sex: Sex?) {
    _filterState.update { it.copy(sexFilter = sex) }
  }

  fun updateParticipantLimit(limitText: String): String? {
    val (limit, error) = WellnessCalculator.validateParticipantLimit(limitText)
    if (error != null || limit == null) {
      return error ?: "Invalid participant limit."
    }
    repository.setMaxParticipants(limit)
    val currentCount = participants.value.size
    if (currentCount >= limit) {
      _bannerMessage.value =
        "Participant limit set to $limit. ${WellnessCalculator.STORAGE_FULL_MESSAGE}" to true
    } else {
      _bannerMessage.value = "Participant limit updated to $limit." to false
    }
    return null
  }

  fun dismissBannerMessage() {
    _bannerMessage.value = null
  }
}
