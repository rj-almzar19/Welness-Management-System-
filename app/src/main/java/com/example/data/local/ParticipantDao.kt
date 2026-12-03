package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticipantDao {
  @Query("SELECT * FROM participants ORDER BY sequenceNumber ASC")
  fun observeAll(): Flow<List<ParticipantEntity>>

  @Query("SELECT COUNT(*) FROM participants")
  suspend fun getCount(): Int

  @Query("SELECT MAX(sequenceNumber) FROM participants")
  suspend fun getMaxSequenceNumber(): Int?

  @Query("SELECT * FROM participants WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): ParticipantEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(participant: ParticipantEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(participants: List<ParticipantEntity>)

  @Query("DELETE FROM participants WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM participants")
  suspend fun deleteAll()
}
