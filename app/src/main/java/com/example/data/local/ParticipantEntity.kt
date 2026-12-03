package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "participants")
data class ParticipantEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val sequenceNumber: Int,
  val passportId: String,
  val fullName: String,
  val age: Int,
  val sex: String,
  val weightKg: Double,
  val heightCm: Double,
  val bmi: Double,
  val ageGroup: String,
  val assessmentMethod: String,
  val bmiCategory: String,
  val statusText: String,
  val healthAdvice: String,
  val dateIssuedMillis: Long,
  val dateIssuedFormatted: String,
)
