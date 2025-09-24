package com.example.clientesapp.data.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow


@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY nome ASC")
    fun observeAll(): Flow<List<ClientEntity>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(client: ClientEntity): Long


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(clients: List<ClientEntity>)


    @Delete
    suspend fun delete(client: ClientEntity)


    @Query("DELETE FROM clients")
    suspend fun deleteAll()
}