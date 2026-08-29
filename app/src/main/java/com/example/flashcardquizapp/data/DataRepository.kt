package com.example.flashcardquizapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

interface DataRepository {
    // Flashcard operations
    fun getFlashcardsByCategory(category: String): Flow<List<Flashcard>>
    fun searchFlashcardsByCategory(category: String, query: String): Flow<List<Flashcard>>
    suspend fun getFlashcardById(id: Int): Flashcard?
    suspend fun insertFlashcard(flashcard: Flashcard): Long
    suspend fun updateFlashcard(flashcard: Flashcard): Int
    suspend fun deleteFlashcard(flashcard: Flashcard): Int
    suspend fun getAllFlashcardsDirect(): List<Flashcard>

    // User Progress operations
    fun getUserProgressFlow(): Flow<UserProgress?>
    suspend fun getUserProgressDirect(): UserProgress?
    suspend fun saveUserProgress(progress: UserProgress)

    // Quiz Attempt operations
    suspend fun insertAttempt(attempt: QuizAttempt): Long
    fun getAllAttemptsFlow(): Flow<List<QuizAttempt>>
    suspend fun getAllAttemptsDirect(): List<QuizAttempt>
    suspend fun getAttemptsByCategory(category: String): List<QuizAttempt>

    // Achievements operations
    fun getAllAchievementsFlow(): Flow<List<UserAchievement>>
    suspend fun getAllAchievementsDirect(): List<UserAchievement>
    suspend fun updateAchievement(achievement: UserAchievement): Int
}

class DefaultDataRepository(private val flashcardDao: FlashcardDao) : DataRepository {
    override fun getFlashcardsByCategory(category: String): Flow<List<Flashcard>> =
        flashcardDao.getFlashcardsByCategory(category)

    override fun searchFlashcardsByCategory(category: String, query: String): Flow<List<Flashcard>> =
        flashcardDao.searchFlashcardsByCategory(category, query)

    override suspend fun getFlashcardById(id: Int): Flashcard? = withContext(Dispatchers.IO) {
        flashcardDao.getFlashcardById(id)
    }

    override suspend fun insertFlashcard(flashcard: Flashcard): Long = withContext(Dispatchers.IO) {
        flashcardDao.insertFlashcard(flashcard)
    }

    override suspend fun updateFlashcard(flashcard: Flashcard): Int = withContext(Dispatchers.IO) {
        flashcardDao.updateFlashcard(flashcard)
    }

    override suspend fun deleteFlashcard(flashcard: Flashcard): Int = withContext(Dispatchers.IO) {
        flashcardDao.deleteFlashcard(flashcard)
    }

    override suspend fun getAllFlashcardsDirect(): List<Flashcard> = withContext(Dispatchers.IO) {
        flashcardDao.getAllFlashcardsDirect()
    }

    // User Progress implementations
    override fun getUserProgressFlow(): Flow<UserProgress?> =
        flashcardDao.getUserProgressFlow()

    override suspend fun getUserProgressDirect(): UserProgress? = withContext(Dispatchers.IO) {
        flashcardDao.getUserProgressDirect()
    }

    override suspend fun saveUserProgress(progress: UserProgress) = withContext(Dispatchers.IO) {
        flashcardDao.saveUserProgress(progress)
    }

    // Quiz Attempt implementations
    override suspend fun insertAttempt(attempt: QuizAttempt): Long = withContext(Dispatchers.IO) {
        flashcardDao.insertAttempt(attempt)
    }

    override fun getAllAttemptsFlow(): Flow<List<QuizAttempt>> =
        flashcardDao.getAllAttemptsFlow()

    override suspend fun getAllAttemptsDirect(): List<QuizAttempt> = withContext(Dispatchers.IO) {
        flashcardDao.getAllAttemptsDirect()
    }

    override suspend fun getAttemptsByCategory(category: String): List<QuizAttempt> = withContext(Dispatchers.IO) {
        flashcardDao.getAttemptsByCategory(category)
    }

    // Achievements implementations
    override fun getAllAchievementsFlow(): Flow<List<UserAchievement>> =
        flashcardDao.getAllAchievementsFlow()

    override suspend fun getAllAchievementsDirect(): List<UserAchievement> = withContext(Dispatchers.IO) {
        flashcardDao.getAllAchievementsDirect()
    }

    override suspend fun updateAchievement(achievement: UserAchievement): Int = withContext(Dispatchers.IO) {
        flashcardDao.updateAchievement(achievement)
    }
}
