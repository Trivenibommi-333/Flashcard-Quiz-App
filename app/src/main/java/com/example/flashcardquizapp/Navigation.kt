package com.example.flashcardquizapp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.flashcardquizapp.data.DefaultDataRepository
import com.example.flashcardquizapp.data.FlashcardDatabase
import com.example.flashcardquizapp.ui.addedit.AddEditScreen
import com.example.flashcardquizapp.ui.intro.IntroScreen
import com.example.flashcardquizapp.ui.main.CategorySelectionScreen
import com.example.flashcardquizapp.ui.main.MainScreen
import com.example.flashcardquizapp.ui.progress.ProgressDashboardScreen
import com.example.flashcardquizapp.ui.study.StudyScreen

@Composable
fun MainNavigation() {
  val context = LocalContext.current.applicationContext
  val database = remember { FlashcardDatabase.getDatabase(context) }
  val repository = remember { DefaultDataRepository(database.flashcardDao()) }

  val backStack = rememberNavBackStack(Intro)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Intro> {
          IntroScreen(
            onFinished = {
              backStack.add(Main)
              backStack.remove(Intro)
            },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Main> {
          CategorySelectionScreen(
            repository = repository,
            onNavigateToCategory = { category ->
              println("Navigation: Navigating to CategoryDashboard($category)")
              backStack.add(CategoryDashboard(category))
            },
            onNavigateToProgress = {
              backStack.add(ProgressDashboard)
            },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<CategoryDashboard> { key ->
          MainScreen(
            repository = repository,
            category = key.category,
            onNavigateToStudy = { backStack.add(Study(key.category)) },
            onNavigateToAddEdit = { id -> backStack.add(AddEdit(id, key.category)) },
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Study> { key ->
          StudyScreen(
            repository = repository,
            category = key.category,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<AddEdit> { key ->
          AddEditScreen(
            repository = repository,
            category = key.category,
            flashcardId = key.flashcardId,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<ProgressDashboard> {
          ProgressDashboardScreen(
            repository = repository,
            onNavigateToStudy = { category -> backStack.add(Study(category)) },
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
      },
  )
}
