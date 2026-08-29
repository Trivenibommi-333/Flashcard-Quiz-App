package com.example.flashcardquizapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_achievements")
data class UserAchievement(
    @PrimaryKey val achievementId: String,
    val title: String,
    val description: String,
    val unlocked: Boolean = false,
    val unlockedDate: Long = 0L
)
