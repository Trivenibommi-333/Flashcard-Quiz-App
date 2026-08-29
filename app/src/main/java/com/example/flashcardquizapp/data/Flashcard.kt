package com.example.flashcardquizapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flashcards")
data class Flashcard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val ageGroup: String = "",
    val questionType: String = "multiple_choice",
    val question: String,
    val answer: String,
    val options: String = "", // Options stored as a "|||" delimited string
    val imageUrl: String = "",
    val difficulty: String = "easy",
    val explanation: String = "",
    val source: String = "user", // "default" or "user"
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Splits the stored options string by the "|||" delimiter to return a list of options.
     */
    fun getOptionsList(): List<String> {
        if (options.isBlank()) return emptyList()
        return options.split("|||")
    }

    companion object {
        /**
         * Joins a list of options into a single "|||" delimited string for database storage.
         */
        fun serializeOptions(optionsList: List<String>): String {
            return optionsList.joinToString("|||")
        }
    }
}
