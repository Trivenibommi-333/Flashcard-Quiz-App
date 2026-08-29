package com.example.flashcardquizapp.ui

import com.example.flashcardquizapp.data.DataRepository
import com.example.flashcardquizapp.data.Flashcard
import com.example.flashcardquizapp.data.UserProgress
import com.example.flashcardquizapp.data.QuizAttempt
import com.example.flashcardquizapp.data.UserAchievement
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class FlashcardViewModelTest {

    @Test
    fun searchQuery_updatesState() = runTest {
        val fakeRepo = FakeDataRepository()
        val viewModel = FlashcardViewModel(fakeRepo)

        viewModel.onSearchQueryChanged("search query")
        assertEquals("search query", viewModel.searchQuery.value)
    }

    @Test
    fun activeCategory_updatesState() = runTest {
        val fakeRepo = FakeDataRepository()
        val viewModel = FlashcardViewModel(fakeRepo)

        viewModel.onCategorySelected("TODDLER")
        assertEquals("TODDLER", viewModel.activeCategory.value)
    }
}

private class FakeDataRepository : DataRepository {
    private val cardsFlow = MutableStateFlow<List<Flashcard>>(emptyList())

    override fun getFlashcardsByCategory(category: String): Flow<List<Flashcard>> = cardsFlow

    override fun searchFlashcardsByCategory(category: String, query: String): Flow<List<Flashcard>> = cardsFlow

    override suspend fun getFlashcardById(id: Int): Flashcard? {
        return cardsFlow.value.find { it.id == id }
    }

    override suspend fun insertFlashcard(flashcard: Flashcard): Long {
        val currentList = cardsFlow.value.toMutableList()
        currentList.add(flashcard)
        cardsFlow.value = currentList
        return flashcard.id.toLong()
    }

    override suspend fun updateFlashcard(flashcard: Flashcard): Int {
        val currentList = cardsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == flashcard.id }
        if (index != -1) {
            currentList[index] = flashcard
            cardsFlow.value = currentList
            return 1
        }
        return 0
    }

    override suspend fun deleteFlashcard(flashcard: Flashcard): Int {
        val currentList = cardsFlow.value.toMutableList()
        val beforeSize = currentList.size
        currentList.removeIf { it.id == flashcard.id }
        cardsFlow.value = currentList
        return beforeSize - currentList.size
    }
    override suspend fun getAllFlashcardsDirect(): List<Flashcard> {
        return cardsFlow.value
    }

    override fun getUserProgressFlow(): Flow<UserProgress?> {
        return MutableStateFlow(null)
    }

    override suspend fun getUserProgressDirect(): UserProgress? {
        return null
    }

    override suspend fun saveUserProgress(progress: UserProgress) {
        // Fake implementation for testing
    }

    override suspend fun insertAttempt(attempt: QuizAttempt): Long {
        return 1L
    }

    override fun getAllAttemptsFlow(): Flow<List<QuizAttempt>> {
        return MutableStateFlow(emptyList())
    }

    override suspend fun getAllAttemptsDirect(): List<QuizAttempt> {
        return emptyList()
    }

    override suspend fun getAttemptsByCategory(
        category: String
    ): List<QuizAttempt> {
        return emptyList()
    }

    override fun getAllAchievementsFlow(): Flow<List<UserAchievement>> {
        return MutableStateFlow(emptyList())
    }

    override suspend fun getAllAchievementsDirect(): List<UserAchievement> {
        return emptyList()
    }

    override suspend fun updateAchievement(
        achievement: UserAchievement
    ): Int {
        return 0
    }
}
