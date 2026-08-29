package com.example.flashcardquizapp.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flashcardquizapp.data.DataRepository
import com.example.flashcardquizapp.ui.FlashcardViewModel
import com.example.flashcardquizapp.ui.main.FloatingBackground
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressDashboardScreen(
    repository: DataRepository,
    onNavigateToStudy: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FlashcardViewModel = viewModel { FlashcardViewModel(repository) }
) {
    val progress by viewModel.userProgress.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val attempts by viewModel.attempts.collectAsState()

    val totalXP = progress?.totalXP ?: 0
    val currentLevel = progress?.currentLevel ?: 1
    val currentStreak = progress?.currentStreak ?: 0
    val longestStreak = progress?.longestStreak ?: 0

    // Compute basic statistics
    val totalAnswered = attempts.size
    val totalCorrect = attempts.count { it.isCorrect }
    val totalWrong = totalAnswered - totalCorrect
    val accuracy = if (totalAnswered > 0) (totalCorrect.toFloat() / totalAnswered * 100).toInt() else 0

    // XP Thresholds for levels:
    // Level 1: 0-99 XP (Max 100)
    // Level 2: 100-249 XP (Max 150)
    // Level 3: 250-499 XP (Max 250)
    // Level 4: 500-999 XP (Max 500)
    // Level 5: 1000+ XP (Max 1000)
    val (levelMin, levelMax) = when (currentLevel) {
        1 -> 0 to 100
        2 -> 100 to 250
        3 -> 250 to 500
        4 -> 500 to 1000
        else -> 1000 to 2000
    }
    val levelProgress = if (levelMax - levelMin > 0) {
        val earned = totalXP - levelMin
        val totalNeeded = levelMax - levelMin
        (earned.toFloat() / totalNeeded).coerceIn(0f, 1f)
    } else 1f

    // Calculate category performance dynamically
    val categories = listOf(
        "Animals", "Colors", "Shapes", "Fruits", "Numbers", "Alphabet",
        "Science", "Mathematics", "English", "Geography", "History", "General Knowledge",
        "Computer Science", "Programming", "Business", "Communication", "Technical"
    )
    val categoryStats = categories.map { categoryName ->
        val catAttempts = attempts.filter { it.category.uppercase() == categoryName.uppercase() }
        val catTotal = catAttempts.size
        val catCorrect = catAttempts.count { it.isCorrect }
        val catAcc = if (catTotal > 0) (catCorrect.toFloat() / catTotal * 100).toInt() else -1
        Triple(categoryName, catTotal, catAcc)
    }

    // Determine weak categories (accuracy < 80% and at least 1 attempt)
    val weakCategories = categoryStats.filter { it.second > 0 && it.third < 80 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "My Progress",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color.Transparent,
        modifier = modifier.safeDrawingPadding()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF3B0764), // 75% Violet/Purple
                            Color(0xFF1E1B4B)  // Dark Indigo
                        )
                    )
                )
        ) {
            FloatingBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Level & XP Progress Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Academy Rank",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFDDD6FE)
                                )
                                Text(
                                    text = "Level $currentLevel",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                            // Level Circle
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF6D28D9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "⭐",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // XP Progress Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$totalXP XP",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            val nextXPLabel = if (currentLevel >= 5) "Max Level" else "$levelMax XP"
                            Text(
                                text = nextXPLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFDDD6FE)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { levelProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = Color(0xFF8B5CF6),
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }

                // 2. Streaks and Stats Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Daily Streak Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🔥 Streak",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDBA74)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$currentStreak Days",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Record: $longestStreak",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDDD6FE)
                            )
                        }
                    }

                    // Accuracy Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🎯 Accuracy",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF93C5FD)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$accuracy%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$totalCorrect / $totalAnswered Right",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDDD6FE)
                            )
                        }
                    }
                }

                // 3. Smart Weak-Topic Practice Launcher
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B).copy(alpha = 0.6f)),
                    border = borderStroke(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🧠 Smart Weak-Topic Study",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC084FC)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        val promptText = if (weakCategories.isNotEmpty()) {
                            "You have ${weakCategories.size} topics below 80% accuracy! Prioritize studying them now."
                        } else {
                            "Keep your scores high! Select to study randomized cards across your topics."
                        }
                        
                        Text(
                            text = promptText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFDDD6FE),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { onNavigateToStudy("WEAK_TOPICS") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Practice Weak Topics", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 4. Category Performance Breakdown
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Category Performance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Filter categories practiced, or fallback to default ones
                            categoryStats.forEach { (catName, catTotal, catAcc) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = catName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (catTotal > 0) {
                                            LinearProgressIndicator(
                                                progress = { catAcc.toFloat() / 100 },
                                                modifier = Modifier
                                                    .fillMaxWidth(0.9f)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = if (catAcc >= 80) Color(0xFF10B981) else if (catAcc >= 50) Color(0xFFF59E0B) else Color(0xFFEF4444),
                                                trackColor = Color.White.copy(alpha = 0.05f)
                                            )
                                        } else {
                                            Text(
                                                text = "No attempts yet",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFDDD6FE).copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (catTotal > 0) "$catAcc%" else "—",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (catTotal > 0) Color.White else Color.White.copy(alpha = 0.3f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Achievements Section
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "🏆 Achievements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        achievements.forEach { ach ->
                            val unlocked = ach.unlocked
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (unlocked) Color(0xFF1E3A8A).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.04f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(if (unlocked) Color(0xFF1D4ED8) else Color.White.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (unlocked) "🎉" else "🔒",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ach.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (unlocked) Color.White else Color.White.copy(alpha = 0.5f)
                                        )
                                        Text(
                                            text = ach.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (unlocked) Color(0xFFDDD6FE) else Color.White.copy(alpha = 0.3f)
                                        )
                                        if (unlocked && ach.unlockedDate > 0L) {
                                            Text(
                                                text = formatUnlockDate(ach.unlockedDate),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF10B981),
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

// Helpers
private fun formatUnlockDate(timestamp: Long): String {
    if (timestamp == 0L) return ""
    return try {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        "Unlocked on " + sdf.format(Date(timestamp))
    } catch (e: Exception) {
        ""
    }
}

@Composable
private fun borderStroke() = androidx.compose.foundation.BorderStroke(
    width = 1.dp,
    color = Color(0xFFC084FC).copy(alpha = 0.4f)
)
