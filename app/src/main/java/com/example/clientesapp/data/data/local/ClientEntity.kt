package com.example.clientesapp.data.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val email: String
)