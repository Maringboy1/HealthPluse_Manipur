package com.example.hackathon.ui.patient

import com.example.hackathon.ui.shared.ScreenBackButton

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.model.ChatSession
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

@Composable
fun MedibotChatHistoryScreen(
  onSessionSelected: () -> Unit,
  onBackClick: () -> Unit = {}
) {
  val context = LocalContext.current
  var sessions by remember { mutableStateOf(MedibotChatHistoryStore.load(context)) }

  fun resumeSession(session: ChatSession) {
    MedibotActiveChatState.pendingSession = session
    MedibotActiveChatState.appBackgrounded = false
    onSessionSelected()
  }

  fun removeSession(sessionId: String) {
    sessions = MedibotChatHistoryStore.delete(context, sessionId)
    if (MedibotActiveChatState.sessionId == sessionId) {
      MedibotActiveChatState.resetForNewAppSession()
      MedibotActiveChatState.pendingSession = null
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .navigationBarsPadding()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .heightIn(min = 72.dp)
        .padding(horizontal = 12.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ScreenBackButton(onBack = onBackClick)
      Text(
        text = "Chat history",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 8.dp)
      )
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

    if (sessions.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "No saved chats yet",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 19.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 24.dp)
      ) {
        items(sessions, key = { it.id }) { session ->
          val messageCount = session.messages.size
          val messageLabel = if (messageCount == 1) "1 message" else "$messageCount messages"
          Column {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { resumeSession(session) }
                .padding(vertical = 14.dp),
              verticalAlignment = Alignment.Top
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = session.title,
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = chatSessionPreview(session),
                  fontSize = 12.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(top = 3.dp)
                )
                Text(
                  text = "${formatChatSessionTime(session.updatedAt)}  •  $messageLabel",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(top = 7.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              IconButton(
                onClick = { removeSession(session.id) },
                modifier = Modifier
                  .size(AppTouchTarget.dp)
                  .clip(CircleShape)
              ) {
                Icon(
                  imageVector = Icons.Default.Delete,
                  contentDescription = "Delete chat",
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
            HorizontalDivider(
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
              thickness = 1.dp
            )
          }
        }
      }
    }
  }
}
