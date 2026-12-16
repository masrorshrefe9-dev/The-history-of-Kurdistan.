package com.example.history

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@DrawableRes
private fun storyCoverDrawable(story: HistoryStory): Int =
  when {
    story.id.contains("halabja") || story.id == "story_omar_khawar" ->
      R.drawable.img_halabja_remembrance_1797354643638
    story.id.contains("exodus") || story.id.contains("shingal") ->
      R.drawable.img_exodus_resilience_1797354644219
    story.category == StoryCategory.TRAGEDY_SURVIVOR -> R.drawable.img_anfal_memorial_1797354644531
    else -> R.drawable.img_kurdish_heritage_1797354641352
  }

@Composable
fun HistoryStoriesTab(
  state: HistoryUiState,
  onSelectCategory: (StoryCategory) -> Unit,
  onSearchQueryChanged: (String) -> Unit,
  onOpenStory: (String) -> Unit,
) {
  val filteredStories =
    remember(state.selectedStoryCategory, state.storySearchQuery) {
      val base = HistoryStoryBank.storiesFor(state.selectedStoryCategory)
      val q = state.storySearchQuery.trim()
      if (q.isEmpty()) {
        base
      } else {
        base.filter { s ->
          s.titleKu.contains(q, ignoreCase = true) ||
            s.eraKu.contains(q, ignoreCase = true) ||
            s.openingHookKu.contains(q, ignoreCase = true) ||
            s.paragraphsKu.any { it.contains(q, ignoreCase = true) }
        }
      }
    }
  val totalCount = HistoryStoryBank.stories.size
  val readCount = state.readStoryIds.count { id -> HistoryStoryBank.stories.any { it.id == id } }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = Color(0xFF141824),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, Color(0x38E6B85C), RoundedCornerShape(22.dp)),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .background(
                  Brush.linearGradient(
                    colors = listOf(Color(0xFF1B2030), Color(0xFF141824), Color(0xFF23171A))
                  )
                )
                .padding(18.dp)
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = Color(0x2AE6B85C),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.AutoStories,
                      contentDescription = null,
                      tint = Color(0xFFE6B85C),
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = stringResource(R.string.stories_read_progress, readCount, totalCount),
                      color = Color(0xFFE6B85C),
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }

              Text(
                text = stringResource(R.string.stories_title),
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = stringResource(R.string.stories_subtitle),
                color = Color(0xFFB7C2D6),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
              )
            }
          }
        }
      }

      item {
        OutlinedTextField(
          value = state.storySearchQuery,
          onValueChange = onSearchQueryChanged,
          modifier = Modifier.fillMaxWidth().testTag("story_search_input"),
          singleLine = true,
          placeholder = {
            Text(
              text = stringResource(R.string.search_stories_hint),
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
          trailingIcon = {
            if (state.storySearchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchQueryChanged("") }) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.clear_search),
                )
              }
            }
          },
          shape = RoundedCornerShape(16.dp),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.secondary,
              unfocusedBorderColor = Color(0x38FFFFFF),
              focusedContainerColor = Color(0xFF141821),
              unfocusedContainerColor = Color(0xFF141821),
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
            ),
        )
      }

      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 2.dp),
        ) {
          items(StoryCategory.entries) { category ->
            val selected = state.selectedStoryCategory == category
            FilterChip(
              selected = selected,
              onClick = { onSelectCategory(category) },
              label = {
                Text(
                  text = category.labelKu,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 1,
                  softWrap = false,
                )
              },
              modifier = Modifier.heightIn(min = 48.dp).testTag("story_category_${category.name}"),
              colors =
                FilterChipDefaults.filterChipColors(
                  containerColor = Color(0xFF171C27),
                  labelColor = Color(0xFFB7C2D6),
                  selectedContainerColor = Color(0xFFE6B85C),
                  selectedLabelColor = Color(0xFF0D0F14),
                ),
              border =
                FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = Color(0x33FFFFFF),
                ),
            )
          }
        }
      }

      if (filteredStories.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF171C27),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.AutoStories,
                contentDescription = null,
                tint = Color(0xFFE6B85C),
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = stringResource(R.string.no_stories_found),
                color = Color(0xFFB7C2D6),
                style = MaterialTheme.typography.bodyLarge,
              )
            }
          }
        }
      } else {
        items(filteredStories, key = { it.id }) { story ->
          val isRead = story.id in state.readStoryIds
          StoryFeedCard(
            story = story,
            isRead = isRead,
            onClick = { onOpenStory(story.id) },
          )
        }
      }

      item {
        Text(
          text = stringResource(R.string.created_by_credit),
          color = Color(0xFFE6B85C),
          style = MaterialTheme.typography.labelMedium,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        )
      }
    }
  }
}

@Composable
private fun StoryFeedCard(
  story: HistoryStory,
  isRead: Boolean,
  onClick: () -> Unit,
) {
  val accentColor =
    if (story.category == StoryCategory.TRAGEDY_SURVIVOR) Color(0xFFC84B4B) else Color(0xFFE6B85C)

  Card(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF151924)),
    modifier =
      Modifier.fillMaxWidth()
        .border(
          width = 1.dp,
          color = if (isRead) Color(0x5534D399) else Color(0x26FFFFFF),
          shape = RoundedCornerShape(20.dp),
        )
        .testTag("story_card_${story.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = accentColor.copy(alpha = 0.16f),
        ) {
          Text(
            text = story.eraKu,
            color = if (story.category == StoryCategory.TRAGEDY_SURVIVOR) Color(0xFFFCA5A5) else Color(0xFFE6B85C),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = Color(0xFF9BA7BE),
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = story.readMinutesKu,
            color = Color(0xFF9BA7BE),
            style = MaterialTheme.typography.labelSmall,
          )
          if (isRead) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = stringResource(R.string.story_read_done),
              tint = Color(0xFF34D399),
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Text(
        text = story.titleKu,
        color = Color.White,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = 25.sp,
      )

      Text(
        text = story.openingHookKu,
        color = Color(0xFFC8D2E3),
        style = MaterialTheme.typography.bodyMedium,
        lineHeight = 22.sp,
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = story.category.labelKu,
          color = Color(0xFF8B97AE),
          style = MaterialTheme.typography.labelSmall,
        )
        Text(
          text = stringResource(R.string.story_read_action),
          color = Color(0xFFE6B85C),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
fun StoryDetailScreen(
  story: HistoryStory,
  isRead: Boolean,
  onBack: () -> Unit,
  onToggleRead: () -> Unit,
  onNavigateStory: (String) -> Unit,
) {
  BackHandler(onBack = onBack)

  val stories = HistoryStoryBank.stories
  val currentIdx = stories.indexOfFirst { it.id == story.id }
  val prevStory = if (currentIdx > 0) stories[currentIdx - 1] else null
  val nextStory = if (currentIdx in 0 until stories.lastIndex) stories[currentIdx + 1] else null
  val coverRes = storyCoverDrawable(story)

  Box(
    modifier = Modifier.fillMaxSize().background(Color(0xFF0D0F14)),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 720.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
    ) {
      Box(modifier = Modifier.fillMaxWidth().height(240.dp)) {
        Image(
          painter = painterResource(id = coverRes),
          contentDescription = story.titleKu,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  0f to Color(0x880D0F14),
                  0.55f to Color(0x660D0F14),
                  1f to Color(0xFF0D0F14),
                )
              )
        )

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(Color(0xB30D0F14))
                .testTag("story_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.back_label),
              tint = Color.White,
            )
          }

          Button(
            onClick = onToggleRead,
            modifier = Modifier.heightIn(min = 48.dp).testTag("story_toggle_read_button"),
            shape = RoundedCornerShape(999.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = if (isRead) Color(0xFF1F3B34) else Color(0xB3131722),
                contentColor = if (isRead) Color(0xFF6EE7B7) else Color.White,
              ),
          ) {
            Icon(
              imageVector =
                if (isRead) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
              text =
                stringResource(
                  if (isRead) R.string.story_marked_read else R.string.story_mark_read
                ),
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false,
            )
          }
        }

        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "${story.eraKu} • ${story.readMinutesKu}",
            color = Color(0xFFE6B85C),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = story.titleKu,
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 31.sp,
          )
        }
      }

      Column(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = story.openingHookKu,
          color = Color(0xFFFCE7B2),
          style = MaterialTheme.typography.titleMedium,
          lineHeight = 26.sp,
        )

        story.paragraphsKu.forEach { paragraph ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF141821),
          ) {
            Text(
              text = paragraph,
              color = Color(0xFFE5EAF3),
              style = MaterialTheme.typography.bodyLarge,
              lineHeight = 28.sp,
              modifier = Modifier.padding(16.dp),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color(0x24C84B4B),
          modifier =
            Modifier.fillMaxWidth()
              .border(1.dp, Color(0x66C84B4B), RoundedCornerShape(18.dp)),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.FormatQuote,
                contentDescription = null,
                tint = Color(0xFFE6B85C),
              )
              Text(
                text = stringResource(R.string.story_moral_title),
                color = Color(0xFFE6B85C),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
            }
            Text(
              text = story.moralKu,
              color = Color(0xFFFDE68A),
              style = MaterialTheme.typography.titleMedium,
              lineHeight = 26.sp,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (prevStory != null) {
            OutlinedButton(
              onClick = { onNavigateStory(prevStory.id) },
              modifier = Modifier.weight(1f).height(48.dp).testTag("prev_story_button"),
            ) {
              Text(
                text = stringResource(R.string.prev_story),
                color = Color.White,
                maxLines = 1,
                softWrap = false,
              )
            }
          }
          if (nextStory != null) {
            Button(
              onClick = { onNavigateStory(nextStory.id) },
              modifier = Modifier.weight(1f).height(48.dp).testTag("next_story_button"),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6B85C)),
            ) {
              Text(
                text = stringResource(R.string.next_story),
                color = Color(0xFF0D0F14),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.created_by_credit),
          color = Color(0xFFE6B85C),
          style = MaterialTheme.typography.labelMedium,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
        )
      }
    }
  }
}
