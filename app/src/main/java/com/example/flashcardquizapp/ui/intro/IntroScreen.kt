package com.example.flashcardquizapp.ui.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutQuad
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.flashcardquizapp.ui.main.FloatingBackground
import kotlinx.coroutines.delay

@Composable
fun IntroScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var startSlideIn by remember { mutableStateOf(false) }
    var startFlip by remember { mutableStateOf(false) }
    var startSlideOut by remember { mutableStateOf(false) }
    var startFadeOut by remember { mutableStateOf(false) }

    // Trigger sequential animations
    LaunchedEffect(Unit) {
        // Slide in immediately
        startSlideIn = true
        
        // Flip after 1.0 second (1000ms)
        delay(1000)
        startFlip = true
        
        // Slide out after 2.0 seconds cumulative (1000ms after flip)
        delay(1000)
        startSlideOut = true
        
        // Fade out slightly before finish (600ms after slide out)
        delay(600)
        startFadeOut = true
        
        // Finish at 3.0 seconds cumulative (400ms after fade out)
        delay(400)
        onFinished()
    }

    // Animation values
    val slideInX by animateFloatAsState(
        targetValue = if (startSlideIn) 0f else -1000f,
        animationSpec = tween(durationMillis = 800, easing = EaseInOutQuad),
        label = "SlideIn"
    )

    val slideOutX by animateFloatAsState(
        targetValue = if (startSlideOut) 1000f else 0f,
        animationSpec = tween(durationMillis = 800, easing = EaseInOutQuad),
        label = "SlideOut"
    )

    val rotation by animateFloatAsState(
        targetValue = if (startFlip) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "CardIntroFlip"
    )

    val screenAlpha by animateFloatAsState(
        targetValue = if (startFadeOut) 0f else 1f,
        animationSpec = tween(durationMillis = 350),
        label = "ScreenFade"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(screenAlpha)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF3B0764), // 75% Deep Violet
                        Color(0xFF1E1B4B)  // Dark Indigo
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Drifting background symbols for consistency with home page
        FloatingBackground()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Flashcard Academy",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Learn fast. Remember forever.",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFDDD6FE),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // 3D Animated Flashcard
            Card(
                modifier = Modifier
                    .size(width = 280.dp, height = 340.dp)
                    .graphicsLayer {
                        translationX = slideInX + slideOutX
                        rotationY = rotation
                        cameraDistance = 12f * density
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFDDD6FE) // 50% Violet Light Card
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                val isBackVisible = rotation > 90f

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isBackVisible) {
                        // Back (Mirrored)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "💡 ANSWER",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6D28D9)
                            )

                            Text(
                                text = "56!",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF2E1065),
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Photosynthesis starts...",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF5B21B6)
                            )
                        }
                    } else {
                        // Front
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🤔 QUESTION",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6D28D9)
                            )

                            Text(
                                text = "What is\n8 × 7?",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF2E1065),
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Tap to flip",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF5B21B6)
                            )
                        }
                    }
                }
            }
        }
    }
}
