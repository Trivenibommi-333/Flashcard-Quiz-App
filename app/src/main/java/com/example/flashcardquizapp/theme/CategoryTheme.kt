package com.example.flashcardquizapp.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Toddlers 1-5 Theme Colors (Soft, Warm, Cartoonish Bubble Vibe)
private val ToddlerColorScheme = lightColorScheme(
    primary = Color(0xFFFF7A5A),         // Soft Coral Orange
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFECE7),
    onPrimaryContainer = Color(0xFFC03415),
    secondary = Color(0xFFFF5286),       // Playful Bubblegum Pink
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFECEF),
    onSecondaryContainer = Color(0xFFC0154B),
    tertiary = Color(0xFFFFC000),        // Sunny Yellow
    onTertiary = Color.Black,
    background = Color(0xFFFFFDF5),      // Soft Cream
    surface = Color.White,
    onBackground = Color(0xFF50352A),    // Warm Brown instead of harsh black
    onSurface = Color(0xFF50352A),
    surfaceVariant = Color(0xFFFFF8EC),
    onSurfaceVariant = Color(0xFF7E6053),
    error = Color(0xFFEF4444)
)

// School Students Theme Colors (Energetic, Bright, Academic Vibe)
private val SchoolColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),         // Bright Sky Blue
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0369A1),
    secondary = Color(0xFF16A34A),       // Leaf Green
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCFCE7),
    onSecondaryContainer = Color(0xFF15803D),
    tertiary = Color(0xFFEA580C),        // Scholar Orange
    onTertiary = Color.White,
    background = Color(0xFFF9FAFB),      // Clean white/grey
    surface = Color.White,
    onBackground = Color(0xFF1F2937),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF4B5563),
    error = Color(0xFFDC2626)
)

// College Students Theme Colors (Premium, Minimalistic Slate Vibe)
private val CollegeColorScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),         // Royal Indigo
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = Color(0xFF3730A3),
    secondary = Color(0xFF0F766E),       // Teal Accent
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0FDFA),
    onSecondaryContainer = Color(0xFF115E59),
    tertiary = Color(0xFF8B5CF6),        // Modern Lavender
    onTertiary = Color.White,
    background = Color(0xFFFAF9F6),      // Premium Off-white/Alabaster
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),
    error = Color(0xFFEF4444)
)

@Composable
fun CategoryTheme(
    category: String?,
    content: @Composable () -> Unit
) {
    val colorScheme = when (category?.uppercase()) {
        "TODDLER" -> ToddlerColorScheme
        "SCHOOL" -> SchoolColorScheme
        "COLLEGE" -> CollegeColorScheme
        else -> MaterialTheme.colorScheme // Fallback to app default theme
    }

    // Apply custom styling dynamically while keeping core typography settings
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
