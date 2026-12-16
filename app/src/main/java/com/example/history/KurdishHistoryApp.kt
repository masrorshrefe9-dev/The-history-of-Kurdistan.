package com.example.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun KurdishHistoryApp(viewModel: HistoryViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val activeChapter =
    state.selectedChapterId?.let { id ->
      HistoryArchive.chapters.firstOrNull { it.id == id }
    }
  val activeStory =
    state.selectedStoryId?.let { id ->
      HistoryStoryBank.stories.firstOrNull { it.id == id }
    }

  if (activeChapter != null) {
    ChapterDetailScreen(
      chapter = activeChapter,
      isBookmarked = activeChapter.id in state.bookmarkedIds,
      onBack = viewModel::closeChapter,
      onToggleBookmark = { viewModel.toggleBookmark(activeChapter.id) },
      onNavigateChapter = viewModel::openChapter,
    )
    return
  }

  if (activeStory != null) {
    StoryDetailScreen(
      story = activeStory,
      isRead = activeStory.id in state.readStoryIds,
      onBack = viewModel::closeStory,
      onToggleRead = { viewModel.toggleStoryRead(activeStory.id) },
      onNavigateStory = viewModel::openStory,
    )
    return
  }

  Scaffold(
    modifier = Modifier.fillMaxSize().background(Color(0xFF0D0F14)),
    containerColor = Color(0xFF0D0F14),
    contentWindowInsets = WindowInsets.navigationBars,
    bottomBar = {
      NavigationBar(
        containerColor = Color(0xFF131722),
        contentColor = Color.White,
      ) {
        HistoryTab.entries.forEach { tab ->
          val selected = state.selectedTab == tab
          val icon =
            when (tab) {
              HistoryTab.CHAPTERS -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
              HistoryTab.STORIES ->
                if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
              HistoryTab.GALLERY ->
                if (selected) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary
              HistoryTab.TIMELINE ->
                if (selected) Icons.Filled.Timeline else Icons.Outlined.Timeline
              HistoryTab.QUIZ -> if (selected) Icons.Filled.Quiz else Icons.Outlined.Quiz
            }
          NavigationBarItem(
            selected = selected,
            onClick = { viewModel.selectTab(tab) },
            icon = { Icon(imageVector = icon, contentDescription = tab.labelKu) },
            label = {
              Text(
                text = tab.labelKu,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
              )
            },
            modifier = Modifier.testTag("nav_tab_${tab.name}"),
            colors =
              NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF0D0F14),
                selectedTextColor = Color(0xFFE6B85C),
                indicatorColor = Color(0xFFE6B85C),
                unselectedIconColor = Color(0xFF9BA7BE),
                unselectedTextColor = Color(0xFF9BA7BE),
              ),
          )
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color(0xFF0D0F14))
          .statusBarsPadding()
          .padding(innerPadding)
    ) {
      when (state.selectedTab) {
        HistoryTab.CHAPTERS ->
          HistoryChaptersTab(
            state = state,
            onSelectCategory = viewModel::selectCategory,
            onSearchQueryChanged = viewModel::onSearchQueryChanged,
            onToggleSavedOnly = viewModel::toggleSavedOnly,
            onOpenChapter = viewModel::openChapter,
            onToggleBookmark = viewModel::toggleBookmark,
          )
        HistoryTab.STORIES ->
          HistoryStoriesTab(
            state = state,
            onSelectCategory = viewModel::selectStoryCategory,
            onSearchQueryChanged = viewModel::onStorySearchQueryChanged,
            onOpenStory = viewModel::openStory,
          )
        HistoryTab.GALLERY ->
          HistoryGalleryTab(
            selectedExhibitId = state.selectedExhibitId,
            onOpenExhibit = viewModel::openExhibit,
            onCloseExhibit = viewModel::closeExhibit,
          )
        HistoryTab.TIMELINE -> HistoryTimelineTab()
        HistoryTab.QUIZ ->
          HistoryQuizTab(
            state = state,
            onStartQuiz = viewModel::startQuiz,
            onExitQuiz = viewModel::exitQuizLobby,
            onAnswer = viewModel::answerQuiz,
            onNext = viewModel::nextQuizQuestion,
            onRestart = viewModel::restartQuiz,
          )
      }
    }
  }
}
