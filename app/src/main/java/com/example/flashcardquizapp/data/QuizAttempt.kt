package com.example.flashcardquizapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_attempts")
data class QuizAttempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val flashcardId: Int,
    val category: String,
    val isCorrect: Boolean,
    val answeredAt: Long = System.currentTimeMillis()
)
