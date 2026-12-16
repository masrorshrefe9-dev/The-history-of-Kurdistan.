package com.example.history

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@Composable
fun HistoryQuizTab(
  state: HistoryUiState,
  onStartQuiz: (QuizTopic) -> Unit,
  onExitQuiz: () -> Unit,
  onAnswer: (Int) -> Unit,
  onNext: () -> Unit,
  onRestart: () -> Unit,
) {
  val activeTopic = state.activeQuizTopic
  if (activeTopic == null) {
    QuizLobbyScreen(state = state, onStartQuiz = onStartQuiz)
  } else {
    ActiveQuizScreen(
      topic = activeTopic,
      state = state,
      onExit = onExitQuiz,
      onAnswer = onAnswer,
      onNext = onNext,
      onRestart = onRestart,
    )
  }
}

@Composable
private fun QuizLobbyScreen(
  state: HistoryUiState,
  onStartQuiz: (QuizTopic) -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.quiz_title),
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
          )
          Text(
            text = stringResource(R.string.quiz_lobby_subtitle),
            color = Color(0xFFA7B3C9),
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }

      items(QuizTopic.entries, key = { it.name }) { topic ->
        val count = HistoryQuizBank.questionsFor(topic).size
        val best = state.bestScoresByTopic[topic.name]
        val accent =
          when (topic) {
            QuizTopic.ANFAL_HALABJA -> Color(0xFFD95B5B)
            QuizTopic.REVOLUTION_RESISTANCE -> Color(0xFF4CA8F5)
            QuizTopic.CULTURE_GEOGRAPHY -> Color(0xFF34D399)
            else -> Color(0xFFE6B85C)
          }

        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
              .clickable { onStartQuiz(topic) }
              .testTag("quiz_topic_${topic.name}"),
          color = Color(0xFF151923),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(48.dp)
                  .clip(CircleShape)
                  .background(accent.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(imageVector = Icons.Filled.Quiz, contentDescription = null, tint = accent)
            }

            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = topic.titleKu,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = topic.subtitleKu,
                color = Color(0xFFA7B3C9),
                style = MaterialTheme.typography.bodyMedium,
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(R.string.quiz_count_format, count),
                  color = accent,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
                if (best != null) {
                  Text(
                    text = stringResource(R.string.quiz_best_format, best, count),
                    color = Color(0xFFFCE7B2),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }

            Box(
              modifier =
                Modifier.size(44.dp)
                  .clip(CircleShape)
                  .background(accent),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = topic.titleKu,
                tint = Color(0xFF0D0F14),
              )
            }
          }
        }
      }

      item {
        Text(
          text = stringResource(R.string.created_by_credit),
          color = Color(0xFFE6B85C),
          style = MaterialTheme.typography.labelMedium,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun ActiveQuizScreen(
  topic: QuizTopic,
  state: HistoryUiState,
  onExit: () -> Unit,
  onAnswer: (Int) -> Unit,
  onNext: () -> Unit,
  onRestart: () -> Unit,
) {
  BackHandler(onBack = onExit)
  val questions = HistoryQuizBank.questionsFor(topic)

  Box(
    modifier = Modifier.fillMaxSize().padding(16.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 620.dp).fillMaxSize().verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        IconButton(
          onClick = onExit,
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .background(Color(0xFF151923))
              .testTag("quiz_back_lobby"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back_label),
            tint = Color.White,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = topic.titleKu,
            color = Color(0xFFE6B85C),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
          )
          Text(
            text = stringResource(R.string.quiz_live_score_format, state.quizScore),
            color = Color(0xFFA7B3C9),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }

      if (state.quizFinished) {
        val pct = if (questions.isNotEmpty()) (state.quizScore * 100) / questions.size else 0
        val rating =
          when {
            pct >= 85 -> stringResource(R.string.quiz_rating_excellent)
            pct >= 60 -> stringResource(R.string.quiz_rating_good)
            else -> stringResource(R.string.quiz_rating_keep_going)
          }

        Surface(
          modifier =
            Modifier.fillMaxWidth().border(1.dp, Color(0x66E6B85C), RoundedCornerShape(22.dp)),
          shape = RoundedCornerShape(22.dp),
          color = Color(0xFF151923),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.EmojiEvents,
              contentDescription = null,
              tint = Color(0xFFE6B85C),
              modifier = Modifier.size(58.dp),
            )
            Text(
              text = rating,
              color = Color(0xFFFCE7B2),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = stringResource(R.string.quiz_score_format, state.quizScore, questions.size),
              color = Color.White,
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Black,
            )
            Button(
              onClick = onRestart,
              modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_restart_button"),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6B85C)),
            ) {
              Text(
                text = stringResource(R.string.quiz_try_again),
                color = Color(0xFF0D0F14),
                fontWeight = FontWeight.Bold,
              )
            }
            OutlinedButton(
              onClick = onExit,
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("quiz_other_packs_button"),
            ) {
              Text(text = stringResource(R.string.quiz_other_topics), color = Color.White)
            }
          }
        }
      } else {
        val q = questions[state.quizIndex]
        LinearProgressIndicator(
          progress = { (state.quizIndex + 1).toFloat() / questions.size },
          modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
          color = Color(0xFFE6B85C),
          trackColor = Color(0x28FFFFFF),
        )
        Text(
          text = stringResource(R.string.quiz_progress_format, state.quizIndex + 1, questions.size),
          color = Color(0xFFA7B3C9),
          style = MaterialTheme.typography.labelMedium,
        )

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color(0xFF151923),
          modifier = Modifier.fillMaxWidth().border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(20.dp)),
        ) {
          Text(
            text = q.questionKu,
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            lineHeight = 28.sp,
            modifier = Modifier.padding(18.dp),
          )
        }

        q.optionsKu.forEachIndexed { idx, option ->
          val answered = state.selectedAnswerIdx != null
          val isSelected = state.selectedAnswerIdx == idx
          val isCorrect = q.correctIndex == idx
          val bgColor =
            when {
              !answered -> Color(0xFF151923)
              isCorrect -> Color(0x3334D399)
              isSelected -> Color(0x38D95B5B)
              else -> Color(0xFF12151E)
            }
          val borderColor =
            when {
              !answered -> Color(0x2EFFFFFF)
              isCorrect -> Color(0xFF34D399)
              isSelected -> Color(0xFFD95B5B)
              else -> Color(0x1FFFFFFF)
            }

          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                .clickable(enabled = !answered) { onAnswer(idx) }
                .testTag("quiz_option_$idx"),
            color = bgColor,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = option,
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
              )
              if (answered && isCorrect) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = Color(0xFF34D399),
                )
              }
            }
          }
        }

        if (state.selectedAnswerIdx != null) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0x22E6B85C),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = q.explanationKu,
              color = Color(0xFFFCE7B2),
              style = MaterialTheme.typography.bodyMedium,
              lineHeight = 23.sp,
              modifier = Modifier.padding(14.dp),
            )
          }

          Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_next_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE6B85C)),
          ) {
            Text(
              text =
                if (state.quizIndex == questions.lastIndex) stringResource(R.string.quiz_finish)
                else stringResource(R.string.quiz_next),
              color = Color(0xFF0D0F14),
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.created_by_credit),
          color = Color(0xFFE6B85C),
          style = MaterialTheme.typography.labelMedium,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}
