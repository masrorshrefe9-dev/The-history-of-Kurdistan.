package com.example.history

import androidx.annotation.DrawableRes

enum class HistoryCategory(val labelKu: String) {
  ALL("هەمی"),
  ROOTS("ڕەگ و مێژوو"),
  ANFAL_TRAGEDY("ئەنفال و کارەسات"),
  WAR_RESISTANCE("شەڕ و بەرخودان"),
}

enum class HistoryTab(val labelKu: String) {
  CHAPTERS("مێژوو"),
  STORIES("چیرۆک"),
  GALLERY("گەلەری"),
  TIMELINE("ڕێزبەندی"),
  QUIZ("تاقیکرن"),
}

enum class QuizTopic(val titleKu: String, val subtitleKu: String) {
  ALL("هەمی تاقیکرن (ماراسۆن)", "٢٨ پرسیارێن تەمام لسەر هەمی مێژوویا کوردان"),
  ANFAL_HALABJA("ئەنفال، بارزان و هەڵەبجە", "قۆناغێن ئەنفالێ، کیمیاباران و گۆڕێن ب کۆم"),
  ANCIENT_ROOTS("مێژوویا کەڤن و میرگەهـ", "ماد، سەلاحەددین، شەرەفنامە و بەهدینان"),
  REVOLUTION_RESISTANCE("شۆڕەش، ١٩٩١ و پێشمەرگە", "کۆمارا مەهاباد، سەرهەڵدان، کۆچا ملیۆنی و شنگال"),
  CULTURE_GEOGRAPHY("جوگرافیا و کەلتوورێ کوردستانێ", "باژێڕ و شوونەوار و هێمایێن نەتەوەیی"),
}

data class StatBadge(
  val valueKu: String,
  val labelKu: String,
)

data class HistoryChapter(
  val id: String,
  val titleKu: String,
  val eraTagKu: String,
  val dateKu: String,
  val category: HistoryCategory,
  @param:DrawableRes val imageRes: Int,
  val summaryKu: String,
  val keyStats: List<StatBadge>,
  val paragraphsKu: List<String>,
  val memorialQuoteKu: String,
)

data class GalleryExhibit(
  val id: String,
  val titleKu: String,
  val regionKu: String,
  val yearKu: String,
  @param:DrawableRes val imageRes: Int,
  val captionKu: String,
  val historicalNoteKu: String,
)

data class TimelineEvent(
  val id: String,
  val yearKu: String,
  val titleKu: String,
  val descriptionKu: String,
  val category: HistoryCategory,
)

data class QuizQuestion(
  val id: String,
  val topic: QuizTopic,
  val questionKu: String,
  val optionsKu: List<String>,
  val correctIndex: Int,
  val explanationKu: String,
)

data class HistoryUiState(
  val selectedTab: HistoryTab = HistoryTab.CHAPTERS,
  val selectedCategory: HistoryCategory = HistoryCategory.ALL,
  val searchQuery: String = "",
  val showSavedOnly: Boolean = false,
  val selectedChapterId: String? = null,
  val selectedExhibitId: String? = null,
  val bookmarkedIds: Set<String> = emptySet(),
  val selectedStoryCategory: StoryCategory = StoryCategory.ALL,
  val storySearchQuery: String = "",
  val selectedStoryId: String? = null,
  val readStoryIds: Set<String> = emptySet(),
  val activeQuizTopic: QuizTopic? = null,
  val quizIndex: Int = 0,
  val selectedAnswerIdx: Int? = null,
  val quizScore: Int = 0,
  val quizFinished: Boolean = false,
  val bestScoresByTopic: Map<String, Int> = emptyMap(),
)
