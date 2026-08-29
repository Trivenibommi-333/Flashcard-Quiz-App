package com.example.flashcardquizapp

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Intro : NavKey

@Serializable data object Main : NavKey

@Serializable data class CategoryDashboard(val category: String) : NavKey

@Serializable data class Study(val category: String) : NavKey

@Serializable data class AddEdit(val flashcardId: Int? = null, val category: String) : NavKey

@Serializable data object ProgressDashboard : NavKey
