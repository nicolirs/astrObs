package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AstroObjectDao {
    @Query("SELECT * FROM objetos ORDER BY nome ASC")
    fun getAllObjects(): Flow<List<AstroObject>>

    @Query("SELECT COUNT(*) FROM objetos")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(obj: AstroObject): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(objects: List<AstroObject>)

    @Delete
    suspend fun delete(obj: AstroObject)
}

@Dao
interface ObservatoryDao {
    @Query("SELECT * FROM observatorios ORDER BY nome ASC")
    fun getAllObservatories(): Flow<List<Observatory>>

    @Query("SELECT COUNT(*) FROM observatorios")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(observatory: Observatory): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(observatories: List<Observatory>)

    @Delete
    suspend fun delete(observatory: Observatory)
}

@Dao
interface ObservationDao {
    @Query("SELECT * FROM observacoes ORDER BY COALESCE(ano, 0) DESC, COALESCE(mes, 0) DESC, COALESCE(dia, 0) DESC, idObs DESC")
    fun getAllObservations(): Flow<List<Observation>>

    @Query("SELECT COUNT(*) FROM observacoes")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(observation: Observation): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(observations: List<Observation>)

    @Delete
    suspend fun delete(observation: Observation)
}
