package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String, // Matches with LINE A T POINT login
    val points: Int = 0,
    val tier: String = "Bronze", // Bronze, Silver, Gold, Platinum
    val isLineConnected: Boolean = true
)
