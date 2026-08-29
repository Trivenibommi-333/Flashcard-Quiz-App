package com.example.flashcardquizapp.ui.main

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.flashcardquizapp.data.DataRepository

@Composable
fun CategorySelectionScreen(
    repository: DataRepository,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Collect card counts reactively from seeded flow
    val toddlerCardsFlow = remember(repository) { repository.getFlashcardsByCategory("TODDLER") }
    val schoolCardsFlow = remember(repository) { repository.getFlashcardsByCategory("SCHOOL") }
    val collegeCardsFlow = remember(repository) { repository.getFlashcardsByCategory("COLLEGE") }
    val progressFlow = remember(repository) { repository.getUserProgressFlow() }

    val toddlerCards by toddlerCardsFlow.collectAsState(emptyList())
    val schoolCards by schoolCardsFlow.collectAsState(emptyList())
    val collegeCards by collegeCardsFlow.collectAsState(emptyList())
    val userProgress by progressFlow.collectAsState(null)
    
    val currentStreak = userProgress?.currentStreak ?: 0

    Scaffold(
        modifier = modifier.safeDrawingPadding(),
        containerColor = Color.Transparent // Allow background gradient to show through
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF3B0764), // 75% Deep Violet/Purple
                            Color(0xFF1E1B4B)  // Dark Indigo
                        )
                    )
                )
        ) {
            // Animated Floating Background Items
            FloatingBackground()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                // Top Right header badge ("Flashcard quiz" 100% Violet background)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Streak badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF7C2D12)) // Dark orange
                            .clickable { onNavigateToProgress() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔥 $currentStreak Day${if (currentStreak == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDBA74)
                        )
                    }

                    // Progress entry badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E3A8A)) // Deep blue
                            .clickable { onNavigateToProgress() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📊 Stats",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF93C5FD)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF6D28D9)) // 100% Rich Violet
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Flashcard quiz",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = "Academy Deck Selection",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Select an age group category to study starter decks and add your own cards.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFDDD6FE), // Soft purple tint
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Category 1: Toddlers (1-5 Years) - 50% Violet Light Card Background
                CategoryCard(
                    title = "Toddler Hub",
                    emoji = "🧸",
                    subtitle = "Playful cartoon learning for ages 1-5.",
                    cardCount = toddlerCards.size,
                    onClick = { onNavigateToCategory("TODDLER") }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Category 2: School Students - 50% Violet Light Card Background
                CategoryCard(
                    title = "School Desk",
                    emoji = "🎒",
                    subtitle = "General education for primary & high school.",
                    cardCount = schoolCards.size,
                    onClick = { onNavigateToCategory("SCHOOL") }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Category 3: College Students - 50% Violet Light Card Background
                CategoryCard(
                    title = "College Lounge",
                    emoji = "🎓",
                    subtitle = "Advanced subjects & exam preparation.",
                    cardCount = collegeCards.size,
                    onClick = { onNavigateToCategory("COLLEGE") }
                )
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun FloatingBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "floating")
    
    val floatAnim1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift1"
    )
    
    val floatAnim2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -30f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift2"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "🧸",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .padding(start = 30.dp, top = 140.dp)
                .graphicsLayer {
                    translationY = floatAnim1
                    translationX = floatAnim2 * 0.3f
                }
                .alpha(0.12f)
        )
        Text(
            text = "🎓",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 40.dp, bottom = 120.dp)
                .graphicsLayer {
                    translationY = floatAnim2
                    translationX = floatAnim1 * 0.4f
                }
                .alpha(0.12f)
        )
        Text(
            text = "📚",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 24.dp, top = 280.dp)
                .graphicsLayer {
                    translationY = floatAnim2
                    rotationZ = floatAnim1
                }
                .alpha(0.12f)
        )
        Text(
            text = "📝",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 40.dp, bottom = 100.dp)
                .graphicsLayer {
                    translationY = floatAnim1
                    rotationZ = floatAnim2
                }
                .alpha(0.12f)
        )
    }
}

@Composable
fun CategoryCard(
    title: String,
    emoji: String,
    subtitle: String,
    cardCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFDDD6FE) // 50% Violet Light Card Background
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Circle Emoji Badge (slightly darker violet tint background)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFC084FC).copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, style = MaterialTheme.typography.headlineLarge)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E1065) // Dark Violet Title for clarity
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF5B21B6) // Clear violet body text
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Card Count Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF6D28D9).copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$cardCount ${if (cardCount == 1) "Card" else "Cards"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6D28D9) // 100% Violet accent count text
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6D28D9).copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF2E1065)
                )
            }
        }
    }
}
