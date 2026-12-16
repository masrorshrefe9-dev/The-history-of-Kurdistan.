package com.example.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R

@Composable
fun HistoryGalleryTab(
  selectedExhibitId: String?,
  onOpenExhibit: (String) -> Unit,
  onCloseExhibit: () -> Unit,
) {
  val selectedExhibit =
    HistoryArchive.galleryExhibits.firstOrNull { it.id == selectedExhibitId }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.PhotoLibrary,
            contentDescription = null,
            tint = Color(0xFFE6B85C),
          )
          Column {
            Text(
              text = stringResource(R.string.gallery_title),
              color = Color.White,
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = stringResource(R.string.gallery_subtitle),
              color = Color(0xFFA7B3C9),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }

      items(HistoryArchive.galleryExhibits, key = { it.id }) { exhibit ->
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(20.dp))
              .clickable { onOpenExhibit(exhibit.id) }
              .testTag("gallery_card_${exhibit.id}"),
          color = Color(0xFF151923),
        ) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
              Image(
                painter = painterResource(id = exhibit.imageRes),
                contentDescription = exhibit.titleKu,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .background(
                      Brush.verticalGradient(0f to Color.Transparent, 1f to Color(0xD9151923))
                    )
              )
              Text(
                text = "${exhibit.regionKu} • ${exhibit.yearKu}",
                color = Color(0xFFE6B85C),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
              )
            }
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = exhibit.titleKu,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = exhibit.captionKu,
                color = Color(0xFFD2D8E6),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
              )
            }
          }
        }
      }
    }
  }

  if (selectedExhibit != null) {
    Dialog(
      onDismissRequest = onCloseExhibit,
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        modifier =
          Modifier.widthIn(max = 580.dp)
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color(0x66E6B85C), RoundedCornerShape(24.dp)),
        color = Color(0xFF121620),
      ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
            Image(
              painter = painterResource(id = selectedExhibit.imageRes),
              contentDescription = selectedExhibit.titleKu,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            IconButton(
              onClick = onCloseExhibit,
              modifier =
                Modifier.align(Alignment.TopEnd)
                  .padding(10.dp)
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(Color(0xB30D0F14))
                  .testTag("close_exhibit_dialog"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.close_label),
                tint = Color.White,
              )
            }
          }
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "${selectedExhibit.regionKu} • ${selectedExhibit.yearKu}",
              color = Color(0xFFE6B85C),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = selectedExhibit.titleKu,
              color = Color.White,
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = selectedExhibit.captionKu,
              color = Color(0xFFFCE7B2),
              style = MaterialTheme.typography.bodyLarge,
              lineHeight = 25.sp,
            )
            Text(
              text = selectedExhibit.historicalNoteKu,
              color = Color(0xFFD2D8E6),
              style = MaterialTheme.typography.bodyLarge,
              lineHeight = 25.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
fun HistoryTimelineTab() {
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.timeline_title),
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
          )
          Text(
            text = stringResource(R.string.timeline_subtitle),
            color = Color(0xFFA7B3C9),
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      items(HistoryArchive.timelineEvents, key = { it.id }) { event ->
        val markerColor =
          when (event.category) {
            HistoryCategory.ANFAL_TRAGEDY -> Color(0xFFD95B5B)
            HistoryCategory.WAR_RESISTANCE -> Color(0xFF4CA8F5)
            else -> Color(0xFFE6B85C)
          }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 14.dp),
          ) {
            Box(
              modifier =
                Modifier.size(14.dp)
                  .clip(CircleShape)
                  .background(markerColor)
                  .border(2.dp, Color.White, CircleShape)
            )
            Box(
              modifier = Modifier.width(2.dp).height(64.dp).background(Color(0x33FFFFFF))
            )
          }

          Surface(
            modifier =
              Modifier.weight(1f)
                .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF151923),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = event.yearKu,
                color = markerColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = event.titleKu,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = event.descriptionKu,
                color = Color(0xFFBDC6D8),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
              )
            }
          }
        }
      }
    }
  }
}
