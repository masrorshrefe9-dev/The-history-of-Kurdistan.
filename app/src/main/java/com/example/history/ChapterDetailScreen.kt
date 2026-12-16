package com.example.history

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@Composable
fun ChapterDetailScreen(
  chapter: HistoryChapter,
  isBookmarked: Boolean,
  onBack: () -> Unit,
  onToggleBookmark: () -> Unit,
  onNavigateChapter: (String) -> Unit,
) {
  BackHandler(onBack = onBack)

  val chapters = HistoryArchive.chapters
  val currentIdx = chapters.indexOfFirst { it.id == chapter.id }
  val prevChapter = if (currentIdx > 0) chapters[currentIdx - 1] else null
  val nextChapter = if (currentIdx in 0 until chapters.lastIndex) chapters[currentIdx + 1] else null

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
      Box(modifier = Modifier.fillMaxWidth().height(270.dp)) {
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
                Brush.verticalGradient(
                  0f to Color(0x660D0F14),
                  0.6f to Color(0x550D0F14),
                  1f to Color(0xFF0D0F14),
                )
              )
        )

        Row(
          modifier =
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(Color(0xA60D0F14))
                .testTag("detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.back_label),
              tint = Color.White,
            )
          }
          IconButton(
            onClick = onToggleBookmark,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(Color(0xA60D0F14))
                .testTag("detail_bookmark_button"),
          ) {
            Icon(
              imageVector =
                if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
              contentDescription = stringResource(R.string.bookmark_chapter),
              tint = if (isBookmarked) Color(0xFFE6B85C) else Color.White,
            )
          }
        }

        Column(
          modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "${chapter.eraTagKu} • ${chapter.dateKu}",
            color = Color(0xFFE6B85C),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = chapter.titleKu,
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }

      Column(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          chapter.keyStats.forEach { stat ->
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(14.dp),
              color = Color(0xFF171C27),
            ) {
              Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = stat.valueKu,
                  color = Color(0xFFE6B85C),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = stat.labelKu,
                  color = Color(0xFFA7B3C9),
                  style = MaterialTheme.typography.labelSmall,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }

        Text(
          text = chapter.summaryKu,
          color = Color(0xFFFCE7B2),
          style = MaterialTheme.typography.titleMedium,
          lineHeight = 26.sp,
        )

        chapter.paragraphsKu.forEach { paragraph ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF141821),
          ) {
            Text(
              text = paragraph,
              color = Color(0xFFE5EAF3),
              style = MaterialTheme.typography.bodyLarge,
              lineHeight = 27.sp,
              modifier = Modifier.padding(16.dp),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color(0x24C84B4B),
          modifier = Modifier.fillMaxWidth().border(1.dp, Color(0x66C84B4B), RoundedCornerShape(18.dp)),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Filled.FormatQuote,
              contentDescription = null,
              tint = Color(0xFFE6B85C),
            )
            Text(
              text = chapter.memorialQuoteKu,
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
          if (prevChapter != null) {
            OutlinedButton(
              onClick = { onNavigateChapter(prevChapter.id) },
              modifier = Modifier.weight(1f).height(48.dp),
            ) {
              Text(text = stringResource(R.string.prev_chapter), color = Color.White)
            }
          }
          if (nextChapter != null) {
            Button(
              onClick = { onNavigateChapter(nextChapter.id) },
              modifier = Modifier.weight(1f).height(48.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6B85C)),
            ) {
              Text(
                text = stringResource(R.string.next_chapter),
                color = Color(0xFF0D0F14),
                fontWeight = FontWeight.Bold,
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
