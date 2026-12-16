package com.example

import com.example.history.HistoryArchive
import com.example.history.HistoryCategory
import com.example.history.HistoryQuizBank
import com.example.history.HistoryStoryBank
import com.example.history.QuizTopic
import com.example.history.StoryCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun historyArchive_containsSixteenChaptersIncludingAnfalHalabjaAndFlag() {
    assertEquals(16, HistoryArchive.chapters.size)
    assertEquals(16, HistoryArchive.chapters.map { it.id }.toSet().size)
    val ids = HistoryArchive.chapters.map { it.id }
    assertTrue(ids.contains("kurdistan_flag_dec17"))
    assertTrue(ids.contains("anfal_1988"))
    assertTrue(ids.contains("halabja_1988"))
    assertTrue(ids.contains("barzan_1983"))
    assertTrue(ids.contains("raperin_exodus_1991"))
    assertTrue(HistoryArchive.chapters.any { it.category == HistoryCategory.ANFAL_TRAGEDY })
    assertTrue(HistoryArchive.chapters.all { it.paragraphsKu.size >= 3 })
  }

  @Test
  fun quizBank_has28ValidQuestionsAcrossAllTopics() {
    assertEquals(28, HistoryQuizBank.allQuestions.size)
    QuizTopic.entries.forEach { topic ->
      val subset = HistoryQuizBank.questionsFor(topic)
      assertTrue("Expected questions for $topic", subset.isNotEmpty())
      subset.forEach { q ->
        assertEquals(4, q.optionsKu.size)
        assertTrue(q.correctIndex in q.optionsKu.indices)
      }
    }
  }

  @Test
  fun storyBank_containsFiftyUniqueStoriesAcrossAllCategories() {
    assertEquals(50, HistoryStoryBank.stories.size)
    assertEquals(50, HistoryStoryBank.stories.map { it.id }.toSet().size)
    assertEquals(50, HistoryStoryBank.storiesFor(StoryCategory.ALL).size)
    assertTrue(HistoryStoryBank.stories.any { it.id == "story_dec17_flag_journey" })
    StoryCategory.entries.filter { it != StoryCategory.ALL }.forEach { category ->
      val subset = HistoryStoryBank.storiesFor(category)
      assertTrue("Expected stories for $category", subset.isNotEmpty())
    }
    HistoryStoryBank.stories.forEach { story ->
      assertTrue(story.titleKu.isNotBlank())
      assertTrue(story.openingHookKu.isNotBlank())
      assertTrue(story.paragraphsKu.size >= 3)
      assertTrue(story.moralKu.isNotBlank())
    }
  }
}
