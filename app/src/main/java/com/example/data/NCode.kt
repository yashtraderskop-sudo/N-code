package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "n_codes")
data class NCode(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val digits: String,
    val code: String,
    val title: String,
    val timestamp: Long = System.currentTimeMillis()
)
