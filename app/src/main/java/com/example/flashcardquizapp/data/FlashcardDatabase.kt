package com.example.flashcardquizapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import org.json.JSONArray

@Database(
    entities = [
        Flashcard::class,
        UserProgress::class,
        QuizAttempt::class,
        UserAchievement::class
    ],
    version = 4,
    exportSchema = false
)
abstract class FlashcardDatabase : RoomDatabase() {
    abstract fun flashcardDao(): FlashcardDao

    companion object {
        @Volatile
        private var INSTANCE: FlashcardDatabase? = null

        fun getDatabase(context: Context): FlashcardDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FlashcardDatabase::class.java,
                    "flashcard_database"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        seedDatabase(context, db)
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance

                // Robust check: Asynchronously seed default cards if the database table is empty (e.g., after migration)
                java.util.concurrent.Executors.newSingleThreadExecutor().execute {
                    try {
                        val count = instance.openHelper.writableDatabase.compileStatement("SELECT COUNT(*) FROM flashcards").simpleQueryForLong()
                        val achCount = instance.openHelper.writableDatabase.compileStatement("SELECT COUNT(*) FROM user_achievements").simpleQueryForLong()
                        if (count == 0L || achCount == 0L) {
                            seedDatabase(context, instance.openHelper.writableDatabase)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                instance
            }
        }

        /**
         * Helper method to atomically insert default flashcard assets into Room.
         */
        private fun seedDatabase(context: Context, db: SupportSQLiteDatabase) {
            try {
                val jsonString = context.assets.open("flashcards.json").bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(jsonString)
                db.beginTransaction()
                try {
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val id = obj.optInt("id", i + 1)
                        val category = obj.optString("category", "")
                        val ageGroup = obj.optString("ageGroup", "")
                        val questionType = obj.optString("questionType", "multiple_choice")
                        val question = obj.optString("question", "")
                        val answer = obj.optString("answer", "")
                        
                        val optionsArray = obj.optJSONArray("options")
                        val optionsList = mutableListOf<String>()
                        if (optionsArray != null) {
                            for (j in 0 until optionsArray.length()) {
                                optionsList.add(optionsArray.getString(j))
                            }
                        }
                        val options = optionsList.joinToString("|||")
                        val imageUrl = obj.optString("imageUrl", "")
                        val difficulty = obj.optString("difficulty", "easy")
                        val explanation = obj.optString("explanation", "")
                        val source = obj.optString("source", "default")
                        val createdAt = System.currentTimeMillis() + i
                        
                        db.execSQL(
                            "INSERT OR REPLACE INTO flashcards (id, category, ageGroup, questionType, question, answer, options, imageUrl, difficulty, explanation, source, createdAt) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                            arrayOf(id, category, ageGroup, questionType, question, answer, options, imageUrl, difficulty, explanation, source, createdAt)
                        )
                    }

                    // Seed default achievements persistently
                    db.execSQL("INSERT OR REPLACE INTO user_achievements (achievementId, title, description, unlocked, unlockedDate) VALUES ('first_quiz', 'First Quiz', 'Complete your first quiz question', 0, 0)")
                    db.execSQL("INSERT OR REPLACE INTO user_achievements (achievementId, title, description, unlocked, unlockedDate) VALUES ('first_10', 'First 10', 'Answer 10 questions correctly', 0, 0)")
                    db.execSQL("INSERT OR REPLACE INTO user_achievements (achievementId, title, description, unlocked, unlockedDate) VALUES ('quiz_expert', 'Quiz Expert', 'Answer 100 questions', 0, 0)")
                    db.execSQL("INSERT OR REPLACE INTO user_achievements (achievementId, title, description, unlocked, unlockedDate) VALUES ('streak_master', 'Streak Master', 'Maintain a 7-day streak', 0, 0)")
                    db.execSQL("INSERT OR REPLACE INTO user_achievements (achievementId, title, description, unlocked, unlockedDate) VALUES ('perfect_quiz', 'Perfect Quiz', 'Complete a quiz with 100% accuracy', 0, 0)")
                    db.execSQL("INSERT OR REPLACE INTO user_achievements (achievementId, title, description, unlocked, unlockedDate) VALUES ('category_master', 'Category Master', 'Reach 90%+ accuracy in a category', 0, 0)")

                    // Seed default user progress state row
                    db.execSQL("INSERT OR IGNORE INTO user_progress (id, totalXP, currentLevel, currentStreak, longestStreak, lastPracticeDate) VALUES (1, 0, 1, 0, 0, '')")

                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
