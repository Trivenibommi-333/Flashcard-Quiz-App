package com.example.flashcardquizapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flashcardquizapp.data.DataRepository
import com.example.flashcardquizapp.data.Flashcard
import com.example.flashcardquizapp.data.QuizAttempt
import com.example.flashcardquizapp.data.UserAchievement
import com.example.flashcardquizapp.data.UserProgress
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FlashcardViewModel(private val repository: DataRepository) : ViewModel() {

    // Active Category Tracking
    private val _activeCategory = MutableStateFlow("")
    val activeCategory: StateFlow<String> = _activeCategory.asStateFlow()

    // Search Query State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Flashcard List State, Reactively Updates when active category or search query changes
    val flashcardsState: StateFlow<List<Flashcard>> = combine(_activeCategory, _searchQuery) { category, query ->
        category to query
    }.flatMapLatest { (category, query) ->
        if (category == "WEAK_TOPICS") {
            // Load weak topic cards dynamically!
            flow {
                val allAttempts = repository.getAllAttemptsDirect()
                val allCards = repository.getAllFlashcardsDirect()

                // Calculate accuracy for each category
                val categoryAccuracy = allAttempts.groupBy { it.category }
                    .mapValues { (_, catAttempts) ->
                        val correct = catAttempts.count { it.isCorrect }
                        correct.toFloat() / catAttempts.size
                    }

                // Sort categories weakest first
                val weakCategoriesSorted = categoryAccuracy.entries
                    .sortedBy { it.value }
                    .map { it.key.uppercase() }

                // Filter cards belonging to weak categories
                val weakCards = allCards.filter { card ->
                    val cardCat = card.category.uppercase()
                    val cardAge = card.ageGroup.uppercase()
                    weakCategoriesSorted.any { weakCat ->
                        cardCat == weakCat || cardAge == weakCat ||
                        (weakCat == "SCHOOL" && cardAge == "SCHOOL AGED")
                    }
                }

                if (weakCards.isEmpty()) {
                    // Fallback to random cards if no attempts or weak topics found
                    emit(allCards.shuffled().take(15))
                } else {
                    // Sort weak cards prioritizing the weakest categories first
                    val sortedWeakCards = weakCards.sortedBy { card ->
                        val index = weakCategoriesSorted.indexOfFirst { weakCat ->
                            card.category.uppercase() == weakCat ||
                            card.ageGroup.uppercase() == weakCat ||
                            (weakCat == "SCHOOL" && card.ageGroup.uppercase() == "SCHOOL AGED")
                        }
                        if (index == -1) Int.MAX_VALUE else index
                    }
                    emit(sortedWeakCards)
                }
            }
        } else if (query.isBlank()) {
            repository.getFlashcardsByCategory(category)
        } else {
            repository.searchFlashcardsByCategory(category, query)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Gamification state flows
    val userProgress: StateFlow<UserProgress?> = repository.getUserProgressFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val achievements: StateFlow<List<UserAchievement>> = repository.getAllAchievementsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val attempts: StateFlow<List<QuizAttempt>> = repository.getAllAttemptsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Form inputs for Add/Edit Screen
    var categoryInput by mutableStateOf("")
        private set
    var ageGroupInput by mutableStateOf("")
        private set
    var questionTypeInput by mutableStateOf("multiple_choice")
        private set
    var questionInput by mutableStateOf("")
        private set
    var answerInput by mutableStateOf("")
        private set
    var optionAInput by mutableStateOf("")
        private set
    var optionBInput by mutableStateOf("")
        private set
    var optionCInput by mutableStateOf("")
        private set
    var optionDInput by mutableStateOf("")
        private set
    var imageUrlInput by mutableStateOf("")
        private set
    var difficultyInput by mutableStateOf("easy")
        private set
    var explanationInput by mutableStateOf("")
        private set

    // Validation errors
    var categoryError by mutableStateOf<String?>(null)
        private set
    var ageGroupError by mutableStateOf<String?>(null)
        private set
    var questionError by mutableStateOf<String?>(null)
        private set
    var answerError by mutableStateOf<String?>(null)
        private set
    var optionsError by mutableStateOf<String?>(null)
        private set
    var imageError by mutableStateOf<String?>(null)
        private set
    var difficultyError by mutableStateOf<String?>(null)
        private set

    // Edit Mode Tracking
    var editingFlashcardId by mutableStateOf<Int?>(null)
        private set
    var formCategory by mutableStateOf("")
        private set

    // Study Deck & Index State
    private val _studyCards = MutableStateFlow<List<Flashcard>>(emptyList())
    val studyCards: StateFlow<List<Flashcard>> = _studyCards.asStateFlow()

    private val _currentStudyIndex = MutableStateFlow(0)
    val currentStudyIndex: StateFlow<Int> = _currentStudyIndex.asStateFlow()

    private val _isCardFlipped = MutableStateFlow(false)
    val isCardFlipped: StateFlow<Boolean> = _isCardFlipped.asStateFlow()

    // Quiz Experience States
    private val _selectedOption = MutableStateFlow<String?>(null)
    val selectedOption: StateFlow<String?> = _selectedOption.asStateFlow()

    private val _isCorrect = MutableStateFlow<Boolean?>(null)
    val isCorrect: StateFlow<Boolean?> = _isCorrect.asStateFlow()

    private val _userScore = MutableStateFlow(0)
    val userScore: StateFlow<Int> = _userScore.asStateFlow()

    private val _isSessionFinished = MutableStateFlow(false)
    val isSessionFinished: StateFlow<Boolean> = _isSessionFinished.asStateFlow()

    // Category selection change
    fun onCategorySelected(category: String) {
        _activeCategory.value = category
        _searchQuery.value = "" // Reset search when switching categories
    }

    // Search input change
    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
    }

    // Form Input Handlers
    fun onCategoryInputChanged(newValue: String) {
        categoryInput = newValue
        if (newValue.isNotBlank()) categoryError = null
    }

    fun onAgeGroupInputChanged(newValue: String) {
        ageGroupInput = newValue
        if (newValue.isNotBlank()) ageGroupError = null
    }

    fun onQuestionTypeInputChanged(newValue: String) {
        questionTypeInput = newValue
        // Clear type-specific states on change
        answerInput = ""
        answerError = null
        optionsError = null
        imageError = null
    }

    fun onQuestionInputChanged(newValue: String) {
        questionInput = newValue
        if (newValue.isNotBlank()) questionError = null
    }

    fun onAnswerInputChanged(newValue: String) {
        answerInput = newValue
        if (newValue.isNotBlank()) answerError = null
    }

    fun onOptionAInputChanged(newValue: String) {
        optionAInput = newValue
        if (newValue.isNotBlank()) optionsError = null
    }

    fun onOptionBInputChanged(newValue: String) {
        optionBInput = newValue
        if (newValue.isNotBlank()) optionsError = null
    }

    fun onOptionCInputChanged(newValue: String) {
        optionCInput = newValue
        if (newValue.isNotBlank()) optionsError = null
    }

    fun onOptionDInputChanged(newValue: String) {
        optionDInput = newValue
        if (newValue.isNotBlank()) optionsError = null
    }

    fun onImageUrlInputChanged(newValue: String) {
        imageUrlInput = newValue
        if (newValue.isNotBlank()) imageError = null
    }

    fun onDifficultyInputChanged(newValue: String) {
        difficultyInput = newValue
        if (newValue.isNotBlank()) difficultyError = null
    }

    fun onExplanationInputChanged(newValue: String) {
        explanationInput = newValue
    }

    // Form Initialization for Add/Edit
    fun initializeForm(flashcardId: Int?, category: String) {
        editingFlashcardId = flashcardId
        formCategory = category
        
        categoryError = null
        ageGroupError = null
        questionError = null
        answerError = null
        optionsError = null
        imageError = null
        difficultyError = null

        if (flashcardId != null) {
            viewModelScope.launch {
                val flashcard = repository.getFlashcardById(flashcardId)
                if (flashcard != null) {
                    categoryInput = flashcard.category
                    ageGroupInput = flashcard.ageGroup
                    questionTypeInput = flashcard.questionType
                    questionInput = flashcard.question
                    answerInput = flashcard.answer
                    
                    val opts = flashcard.getOptionsList()
                    optionAInput = opts.getOrNull(0) ?: ""
                    optionBInput = opts.getOrNull(1) ?: ""
                    optionCInput = opts.getOrNull(2) ?: ""
                    optionDInput = opts.getOrNull(3) ?: ""
                    
                    imageUrlInput = flashcard.imageUrl
                    difficultyInput = flashcard.difficulty
                    explanationInput = flashcard.explanation
                }
            }
        } else {
            categoryInput = category
            ageGroupInput = when (category.uppercase()) {
                "TODDLER" -> "Toddler"
                "SCHOOL", "SCHOOL AGED" -> "School Aged"
                "COLLEGE" -> "College"
                "PROFESSIONAL" -> "Professional"
                else -> "All"
            }
            questionTypeInput = "multiple_choice"
            questionInput = ""
            answerInput = ""
            optionAInput = ""
            optionBInput = ""
            optionCInput = ""
            optionDInput = ""
            imageUrlInput = ""
            difficultyInput = "easy"
            explanationInput = ""
        }
    }

    // Save Flashcard (handles both Add and Edit)
    fun saveFlashcard(onSuccess: () -> Unit) {
        var hasError = false
        
        if (categoryInput.isBlank()) {
            categoryError = "Category is required"
            hasError = true
        }
        
        if (ageGroupInput.isBlank()) {
            ageGroupError = "Age Group is required"
            hasError = true
        }
        
        if (questionInput.isBlank()) {
            questionError = "Question is required"
            hasError = true
        }
        
        if (answerInput.isBlank()) {
            answerError = "Answer is required"
            hasError = true
        }
        
        if (difficultyInput.isBlank()) {
            difficultyError = "Difficulty is required"
            hasError = true
        }

        var serializedOptions = ""
        if (questionTypeInput == "multiple_choice" || questionTypeInput == "image_guess") {
            if (optionAInput.isBlank() || optionBInput.isBlank() || optionCInput.isBlank() || optionDInput.isBlank()) {
                optionsError = "All 4 options (A, B, C, D) are required"
                hasError = true
            } else {
                serializedOptions = listOf(optionAInput, optionBInput, optionCInput, optionDInput).joinToString("|||")
                
                // Validate answer matches one of the options
                val cleanAnswer = answerInput.trim().lowercase()
                val hasMatch = listOf(optionAInput, optionBInput, optionCInput, optionDInput).any {
                    it.trim().lowercase() == cleanAnswer
                }
                if (!hasMatch && answerInput.isNotBlank()) {
                    answerError = "Answer must match one of the options exactly"
                    hasError = true
                }
            }
        } else if (questionTypeInput == "true_false") {
            val cleanAnswer = answerInput.trim().lowercase()
            if (cleanAnswer != "true" && cleanAnswer != "false") {
                answerError = "Answer must be 'True' or 'False'"
                hasError = true
            }
        }
        
        if (questionTypeInput == "image_guess" && imageUrlInput.isBlank()) {
            imageError = "Image is required for Image Guess"
            hasError = true
        }

        if (hasError) return

        viewModelScope.launch {
            val id = editingFlashcardId
            if (id != null) {
                // Edit existing
                val existing = repository.getFlashcardById(id)
                if (existing != null) {
                    repository.updateFlashcard(
                        existing.copy(
                            category = categoryInput,
                            ageGroup = ageGroupInput,
                            questionType = questionTypeInput,
                            question = questionInput,
                            answer = answerInput,
                            options = serializedOptions,
                            imageUrl = imageUrlInput,
                            difficulty = difficultyInput,
                            explanation = explanationInput
                        )
                    )
                }
            } else {
                // Create new
                repository.insertFlashcard(
                    Flashcard(
                        category = categoryInput,
                        ageGroup = ageGroupInput,
                        questionType = questionTypeInput,
                        question = questionInput,
                        answer = answerInput,
                        options = serializedOptions,
                        imageUrl = imageUrlInput,
                        difficulty = difficultyInput,
                        explanation = explanationInput,
                        source = "user"
                    )
                )
            }
            onSuccess()
        }
    }

    // Delete Flashcard
    fun deleteFlashcard(flashcard: Flashcard) {
        viewModelScope.launch {
            repository.deleteFlashcard(flashcard)
            
            // If the deleted card is in the active study list, adjust study index/list
            val currentList = _studyCards.value
            if (currentList.contains(flashcard)) {
                val newList = currentList.filter { it.id != flashcard.id }
                _studyCards.value = newList
                
                // Adjust index if necessary
                val currentIndex = _currentStudyIndex.value
                if (currentIndex >= newList.size && newList.isNotEmpty()) {
                    _currentStudyIndex.value = newList.size - 1
                }
                _isCardFlipped.value = false
            }
        }
    }

    // Study Deck Initialization (Randomized / Shuffled)
    fun startStudySession(cards: List<Flashcard>) {
        _studyCards.value = cards.shuffled() // Randomize study order
        _currentStudyIndex.value = 0
        _isCardFlipped.value = false
        _selectedOption.value = null
        _isCorrect.value = null
        _userScore.value = 0
        _isSessionFinished.value = false
    }

    // Flip Card
    fun flipCard() {
        _isCardFlipped.value = !_isCardFlipped.value
    }

    // Answer Option Selection
    fun selectAnswer(option: String) {
        if (_selectedOption.value != null) return // Answer already locked in
        
        val currentCard = _studyCards.value.getOrNull(_currentStudyIndex.value) ?: return
        _selectedOption.value = option
        
        val correct = option.trim().lowercase() == currentCard.answer.trim().lowercase()
        _isCorrect.value = correct
        if (correct) {
            _userScore.value += 1
        }
        
        // Flip card to back automatically to display result + explanation
        _isCardFlipped.value = true

        // Log attempt and update user progress + achievements in background
        viewModelScope.launch {
            logQuizAttempt(currentCard.id, currentCard.category, correct)
        }
    }

    // Restart Quiz session
    fun restartQuiz() {
        startStudySession(_studyCards.value)
    }

    // Quiz Session Controls
    fun navigateNextQuizCard() {
        _isCardFlipped.value = false
        _selectedOption.value = null
        _isCorrect.value = null
        
        if (_currentStudyIndex.value < _studyCards.value.size - 1) {
            _currentStudyIndex.value += 1
        } else {
            // End of quiz session
            _isSessionFinished.value = true

            // Check for Perfect Quiz achievement (100% accuracy)
            viewModelScope.launch {
                val totalInSession = _studyCards.value.size
                if (totalInSession > 0 && _userScore.value == totalInSession) {
                    val achievementsList = repository.getAllAchievementsDirect()
                    val perfectQuizAch = achievementsList.firstOrNull { it.achievementId == "perfect_quiz" }
                    if (perfectQuizAch != null && !perfectQuizAch.unlocked) {
                        repository.updateAchievement(
                            perfectQuizAch.copy(unlocked = true, unlockedDate = System.currentTimeMillis())
                        )
                    }
                }
            }
        }
    }

    fun navigatePrevious() {
        if (_currentStudyIndex.value > 0) {
            _currentStudyIndex.value -= 1
            _isCardFlipped.value = false
            _selectedOption.value = null
            _isCorrect.value = null
        }
    }

    // Dynamic Quiz Logger & Gamification Upgrader
    private suspend fun logQuizAttempt(flashcardId: Int, cardCategory: String, isCorrect: Boolean) {
        try {
            // 1. Insert attempt log
            val attempt = QuizAttempt(
                flashcardId = flashcardId,
                category = cardCategory,
                isCorrect = isCorrect
            )
            repository.insertAttempt(attempt)

            // 2. Fetch and update user progress
            var progress = repository.getUserProgressDirect()
            if (progress == null) {
                progress = UserProgress(id = 1)
            }

            val xpGain = if (isCorrect) 10 else 0
            val newXP = progress.totalXP + xpGain

            // thresholds: Lvl 1: 0–99 XP, Lvl 2: 100–249, Lvl 3: 250–499, Lvl 4: 500–999, Lvl 5: 1000+
            val newLevel = when {
                newXP >= 1000 -> 5
                newXP >= 500 -> 4
                newXP >= 250 -> 3
                newXP >= 100 -> 2
                else -> 1
            }

            // Streak calculations
            val today = getTodayDateString()
            val yesterday = getYesterdayDateString()
            val currentStreak = progress.currentStreak
            val lastPracticeDate = progress.lastPracticeDate

            val newStreak = when (lastPracticeDate) {
                "" -> 1
                yesterday -> currentStreak + 1
                today -> currentStreak // already practiced today
                else -> 1 // missed days
            }

            val newLongestStreak = maxOf(progress.longestStreak, newStreak)

            val updatedProgress = progress.copy(
                totalXP = newXP,
                currentLevel = newLevel,
                currentStreak = newStreak,
                longestStreak = newLongestStreak,
                lastPracticeDate = today
            )
            repository.saveUserProgress(updatedProgress)

            // 3. Check and unlock achievements
            val allAttempts = repository.getAllAttemptsDirect()
            val totalAnswered = allAttempts.size
            val totalCorrect = allAttempts.count { it.isCorrect }

            val activeAchievements = repository.getAllAchievementsDirect()

            activeAchievements.forEach { ach ->
                if (!ach.unlocked) {
                    var shouldUnlock = false
                    when (ach.achievementId) {
                        "first_quiz" -> {
                            if (totalAnswered >= 1) shouldUnlock = true
                        }
                        "first_10" -> {
                            if (totalCorrect >= 10) shouldUnlock = true
                        }
                        "quiz_expert" -> {
                            if (totalAnswered >= 100) shouldUnlock = true
                        }
                        "streak_master" -> {
                            if (newStreak >= 7) shouldUnlock = true
                        }
                        "category_master" -> {
                            // 90%+ accuracy in any category (min 5 questions to be statistically relevant)
                            val grouped = allAttempts.groupBy { it.category }
                            val hasMastered = grouped.any { (_, catAttempts) ->
                                catAttempts.size >= 5 && (catAttempts.count { it.isCorrect }.toFloat() / catAttempts.size) >= 0.90f
                            }
                            if (hasMastered) shouldUnlock = true
                        }
                    }

                    if (shouldUnlock) {
                        repository.updateAchievement(
                            ach.copy(unlocked = true, unlockedDate = System.currentTimeMillis())
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Helper date functions
    private fun getTodayDateString(): String {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        return sdf.format(java.util.Calendar.getInstance().time)
    }

    private fun getYesterdayDateString(): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DATE, -1)
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        return sdf.format(cal.time)
    }
}
