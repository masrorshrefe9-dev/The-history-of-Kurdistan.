package com.example.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.R

@Composable
fun HistoryChaptersTab(
  state: HistoryUiState,
  onSelectCategory: (HistoryCategory) -> Unit,
  onSearchQueryChanged: (String) -> Unit,
  onToggleSavedOnly: () -> Unit,
  onOpenChapter: (String) -> Unit,
  onToggleBookmark: (String) -> Unit,
) {
  val filteredChapters =
    remember(state.selectedCategory, state.searchQuery, state.showSavedOnly, state.bookmarkedIds) {
      HistoryArchive.chapters.filter { ch ->
        val matchCategory =
          state.selectedCategory == HistoryCategory.ALL || ch.category == state.selectedCategory
        val matchSaved = !state.showSavedOnly || ch.id in state.bookmarkedIds
        val q = state.searchQuery.trim()
        val matchQuery =
          q.isEmpty() ||
            ch.titleKu.contains(q, ignoreCase = true) ||
            ch.summaryKu.contains(q, ignoreCase = true) ||
            ch.paragraphsKu.any { it.contains(q, ignoreCase = true) }
        matchCategory && matchSaved && matchQuery
      }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        HeroArchiveHeader()
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChanged,
            modifier = Modifier.weight(1f).testTag("history_search_input"),
            singleLine = true,
            placeholder = {
              Text(
                text = stringResource(R.string.search_history_hint),
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            leadingIcon = {
              Icon(imageVector = Icons.Filled.Search, contentDescription = null)
            },
            trailingIcon = {
              if (state.searchQuery.isNotEmpty()) {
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

          IconButton(
            onClick = onToggleSavedOnly,
            modifier =
              Modifier.size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (state.showSavedOnly) Color(0x38E6B85C) else Color(0xFF141821))
                .border(
                  1.dp,
                  if (state.showSavedOnly) Color(0xFFE6B85C) else Color(0x38FFFFFF),
                  RoundedCornerShape(16.dp),
                )
                .testTag("saved_filter_button"),
          ) {
            Icon(
              imageVector =
                if (state.showSavedOnly) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
              contentDescription = stringResource(R.string.saved_chapters_filter),
              tint = if (state.showSavedOnly) Color(0xFFE6B85C) else Color.White,
            )
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HistoryCategory.entries.forEach { category ->
            val selected = state.selectedCategory == category
            FilterChip(
              selected = selected,
              onClick = { onSelectCategory(category) },
              label = { Text(category.labelKu, fontWeight = FontWeight.SemiBold) },
              modifier = Modifier.testTag("category_chip_${category.name}"),
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0x38E6B85C),
                  selectedLabelColor = Color(0xFFE6B85C),
                  containerColor = Color(0xFF141821),
                  labelColor = Color(0xFFD2D8E6),
                ),
            )
          }
        }
      }

      if (filteredChapters.isEmpty()) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF141821),
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.HistoryEdu,
                contentDescription = null,
                tint = Color(0xFFE6B85C),
                modifier = Modifier.size(40.dp),
              )
              Text(
                text = stringResource(R.string.no_chapters_found),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(filteredChapters, key = { it.id }) { chapter ->
          ChapterCard(
            chapter = chapter,
            isBookmarked = chapter.id in state.bookmarkedIds,
            onOpen = { onOpenChapter(chapter.id) },
            onToggleBookmark = { onToggleBookmark(chapter.id) },
          )
        }
      }

      item {
        Text(
          text = stringResource(R.string.created_by_credit),
          color = Color(0xFFE6B85C),
          style = MaterialTheme.typography.labelMedium,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 12.dp),
        )
      }
    }
  }
}

@Composable
private fun HeroArchiveHeader() {
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(210.dp)
        .clip(RoundedCornerShape(24.dp))
        .border(1.dp, Color(0x45E6B85C), RoundedCornerShape(24.dp))
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_kurdish_heritage_1797354641352),
      contentDescription = stringResource(R.string.hero_banner_desc),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              0f to Color(0x330D0F14),
              0.45f to Color(0x880D0F14),
              1f to Color(0xF00D0F14),
            )
          )
    )
    Column(
      modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(20.dp))
            .background(Color(0xD9C84B4B))
            .padding(horizontal = 10.dp, vertical = 4.dp)
      ) {
        Text(
          text = stringResource(R.string.hero_badge),
          color = Color.White,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = stringResource(R.string.archive_headline),
        color = Color(0xFFFCE7B2),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold,
      )
      Text(
        text = stringResource(R.string.archive_subheadline),
        color = Color(0xFFE2E8F0),
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ChapterCard(
  chapter: HistoryChapter,
  isBookmarked: Boolean,
  onOpen: () -> Unit,
  onToggleBookmark: () -> Unit,
) {
  val accentColor =
    when (chapter.category) {
      HistoryCategory.ANFAL_TRAGEDY -> Color(0xFFD95B5B)
      HistoryCategory.WAR_RESISTANCE -> Color(0xFF4CA8F5)
      else -> Color(0xFFE6B85C)
    }

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(22.dp))
        .clickable(onClick = onOpen)
        .testTag("chapter_card_${chapter.id}"),
    color = Color(0xFF151923),
  ) {
    Column {
      Box(modifier = Modifier.fillMaxWidth().height(164.dp)) {
        Image(
          painter = painterResource(id = chapter.imageRes),
          contentDescription = chapter.titleKu,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(0f to Color(0x22000000), 1f to Color(0xCC151923))
              )
        )
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(14.dp))
                .background(Color(0xCC0D0F14))
                .border(1.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = chapter.eraTagKu,
              color = accentColor,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
            )
          }

          IconButton(
            onClick = onToggleBookmark,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(Color(0x990D0F14))
                .testTag("bookmark_${chapter.id}"),
          ) {
            Icon(
              imageVector =
                if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
              contentDescription = stringResource(R.string.bookmark_chapter),
              tint = if (isBookmarked) Color(0xFFE6B85C) else Color.White,
            )
          }
        }

        Text(
          text = chapter.dateKu,
          color = Color(0xFFFCE7B2),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
        )
      }

      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = chapter.titleKu,
          color = Color.White,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = chapter.summaryKu,
          color = Color(0xFFBDC6D8),
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          chapter.keyStats.forEach { stat ->
            Column(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color(0xFF1D2331))
                  .padding(horizontal = 8.dp, vertical = 7.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stat.valueKu,
                color = accentColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
              )
              Text(
                text = stat.labelKu,
                color = Color(0xFF9BA7BE),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = stringResource(R.string.read_full_story),
          color = Color(0xFFE6B85C),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
