package com.example.flashcardquizapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {
    @Query("""
        SELECT * FROM flashcards 
        WHERE (
            (LOWER(:category) = 'toddler' AND LOWER(ageGroup) = 'toddler') OR
            (LOWER(:category) = 'school' AND (LOWER(ageGroup) = 'school aged' OR LOWER(ageGroup) = 'schoolaged')) OR
            (LOWER(:category) = 'school aged' AND (LOWER(ageGroup) = 'school aged' OR LOWER(ageGroup) = 'schoolaged')) OR
            (LOWER(:category) = 'college' AND LOWER(ageGroup) = 'college') OR
            (LOWER(:category) = 'professional' AND LOWER(ageGroup) = 'professional') OR
            (LOWER(category) = LOWER(:category))
        )
        ORDER BY createdAt DESC
    """)
    fun getFlashcardsByCategory(category: String): Flow<List<Flashcard>>

    @Query("""
        SELECT * FROM flashcards 
        WHERE (
            (LOWER(:category) = 'toddler' AND LOWER(ageGroup) = 'toddler') OR
            (LOWER(:category) = 'school' AND (LOWER(ageGroup) = 'school aged' OR LOWER(ageGroup) = 'schoolaged')) OR
            (LOWER(:category) = 'school aged' AND (LOWER(ageGroup) = 'school aged' OR LOWER(ageGroup) = 'schoolaged')) OR
            (LOWER(:category) = 'college' AND LOWER(ageGroup) = 'college') OR
            (LOWER(:category) = 'professional' AND LOWER(ageGroup) = 'professional') OR
            (LOWER(category) = LOWER(:category))
        ) AND (question LIKE '%' || :query || '%' OR answer LIKE '%' || :query || '%')
        ORDER BY createdAt DESC
    """)
    fun searchFlashcardsByCategory(category: String, query: String): Flow<List<Flashcard>>

    @Query("SELECT * FROM flashcards WHERE id = :id")
    fun getFlashcardById(id: Int): Flashcard?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertFlashcard(flashcard: Flashcard): Long

    @Update
    fun updateFlashcard(flashcard: Flashcard): Int

    @Delete
    fun deleteFlashcard(flashcard: Flashcard): Int

    // User Progress Queries
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getUserProgressFlow(): Flow<UserProgress?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getUserProgressDirect(): UserProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveUserProgress(progress: UserProgress)

    // Quiz Attempt Queries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAttempt(attempt: QuizAttempt): Long

    @Query("SELECT * FROM quiz_attempts")
    fun getAllAttemptsFlow(): Flow<List<QuizAttempt>>

    @Query("SELECT * FROM quiz_attempts")
    fun getAllAttemptsDirect(): List<QuizAttempt>

    @Query("SELECT * FROM quiz_attempts WHERE category = :category")
    fun getAttemptsByCategory(category: String): List<QuizAttempt>

    // Achievements Queries
    @Query("SELECT * FROM user_achievements")
    fun getAllAchievementsFlow(): Flow<List<UserAchievement>>

    @Query("SELECT * FROM user_achievements")
    fun getAllAchievementsDirect(): List<UserAchievement>

    @Update
    fun updateAchievement(achievement: UserAchievement): Int

    @Query("SELECT * FROM flashcards")
    fun getAllFlashcardsDirect(): List<Flashcard>
}
