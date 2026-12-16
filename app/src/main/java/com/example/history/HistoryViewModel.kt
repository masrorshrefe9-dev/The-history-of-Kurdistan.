package com.example.history

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = application.getSharedPreferences("kurdish_history_prefs", Context.MODE_PRIVATE)
  private val bookmarksKey = "bookmarked_chapter_ids"
  private val readStoriesKey = "read_story_ids"
  private val bestScorePrefix = "quiz_best_"

  private val _uiState =
    MutableStateFlow(
      HistoryUiState(
        bookmarkedIds = prefs.getStringSet(bookmarksKey, emptySet())?.toSet() ?: emptySet(),
        readStoryIds = prefs.getStringSet(readStoriesKey, emptySet())?.toSet() ?: emptySet(),
        bestScoresByTopic = loadBestScores(),
      )
    )
  val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

  private fun loadBestScores(): Map<String, Int> {
    val map = mutableMapOf<String, Int>()
    QuizTopic.entries.forEach { topic ->
      val saved = prefs.getInt(bestScorePrefix + topic.name, -1)
      if (saved >= 0) map[topic.name] = saved
    }
    return map
  }

  fun selectTab(tab: HistoryTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun selectCategory(category: HistoryCategory) {
    _uiState.update { it.copy(selectedCategory = category) }
  }

  fun onSearchQueryChanged(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun toggleSavedOnly() {
    _uiState.update { it.copy(showSavedOnly = !it.showSavedOnly) }
  }

  fun openChapter(chapterId: String) {
    _uiState.update { it.copy(selectedChapterId = chapterId) }
  }

  fun closeChapter() {
    _uiState.update { it.copy(selectedChapterId = null) }
  }

  fun openExhibit(exhibitId: String) {
    _uiState.update { it.copy(selectedExhibitId = exhibitId) }
  }

  fun closeExhibit() {
    _uiState.update { it.copy(selectedExhibitId = null) }
  }

  fun toggleBookmark(chapterId: String) {
    _uiState.update { current ->
      val updated = current.bookmarkedIds.toMutableSet()
      if (!updated.add(chapterId)) {
        updated.remove(chapterId)
      }
      prefs.edit().putStringSet(bookmarksKey, updated).apply()
      current.copy(bookmarkedIds = updated)
    }
  }

  fun selectStoryCategory(category: StoryCategory) {
    _uiState.update { it.copy(selectedStoryCategory = category) }
  }

  fun onStorySearchQueryChanged(query: String) {
    _uiState.update { it.copy(storySearchQuery = query) }
  }

  fun openStory(storyId: String) {
    _uiState.update { it.copy(selectedStoryId = storyId) }
  }

  fun closeStory() {
    _uiState.update { it.copy(selectedStoryId = null) }
  }

  fun toggleStoryRead(storyId: String) {
    _uiState.update { current ->
      val updated = current.readStoryIds.toMutableSet()
      if (!updated.add(storyId)) {
        updated.remove(storyId)
      }
      prefs.edit().putStringSet(readStoriesKey, updated).apply()
      current.copy(readStoryIds = updated)
    }
  }

  fun startQuiz(topic: QuizTopic) {
    _uiState.update {
      it.copy(
        activeQuizTopic = topic,
        quizIndex = 0,
        selectedAnswerIdx = null,
        quizScore = 0,
        quizFinished = false,
      )
    }
  }

  fun exitQuizLobby() {
    _uiState.update {
      it.copy(
        activeQuizTopic = null,
        quizIndex = 0,
        selectedAnswerIdx = null,
        quizScore = 0,
        quizFinished = false,
      )
    }
  }

  fun answerQuiz(optionIndex: Int) {
    _uiState.update { current ->
      val topic = current.activeQuizTopic ?: return@update current
      if (current.selectedAnswerIdx != null || current.quizFinished) return@update current
      val questions = HistoryQuizBank.questionsFor(topic)
      val question = questions.getOrNull(current.quizIndex) ?: return@update current
      val gained = if (optionIndex == question.correctIndex) 1 else 0
      current.copy(
        selectedAnswerIdx = optionIndex,
        quizScore = current.quizScore + gained,
      )
    }
  }

  fun nextQuizQuestion() {
    _uiState.update { current ->
      val topic = current.activeQuizTopic ?: return@update current
      val questions = HistoryQuizBank.questionsFor(topic)
      val nextIdx = current.quizIndex + 1
      if (nextIdx >= questions.size) {
        val prevBest = current.bestScoresByTopic[topic.name] ?: 0
        val newBest = maxOf(prevBest, current.quizScore)
        prefs.edit().putInt(bestScorePrefix + topic.name, newBest).apply()
        val updatedScores = current.bestScoresByTopic.toMutableMap()
        updatedScores[topic.name] = newBest
        current.copy(quizFinished = true, bestScoresByTopic = updatedScores)
      } else {
        current.copy(quizIndex = nextIdx, selectedAnswerIdx = null)
      }
    }
  }

  fun restartQuiz() {
    _uiState.update { current ->
      current.copy(
        quizIndex = 0,
        selectedAnswerIdx = null,
        quizScore = 0,
        quizFinished = false,
      )
    }
  }
}
