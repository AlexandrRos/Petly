package ru.alexandrros.petly.presentation.chat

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ru.alexandrros.petly.presentation.common.components.rememberContentInsets

/**
 * Placeholder message model for the chat.
 *
 * [ChatMessage.User]  – a regular message shown as a bubble.
 * [ChatMessage.Service] – a centered system/service notification (e.g. "Specialist accepted request").
 */
sealed interface ChatMessage {
    val id: String
    val timestamp: String

    data class User(
        override val id: String,
        val text: String,
        val isOwn: Boolean,
        override val timestamp: String
    ) : ChatMessage

    data class Service(
        override val id: String,
        val text: String,
        override val timestamp: String
    ) : ChatMessage
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    requestId: String,
    onBackClick: () -> Unit
) {
    val contentInsets = rememberContentInsets()

    // Placeholder data. In a real implementation messages would come from a ViewModel
    // and `isOwn` would be derived from comparing the sender id with the current user.
    val messages = remember(requestId) { placeholderMessages() }

    Scaffold(
        contentWindowInsets = contentInsets,
        topBar = {
            TopAppBar(
                title = { Text("Чат", style = MaterialTheme.typography.headlineSmall) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    when (message) {
                        is ChatMessage.Service -> ServiceMessageRow(message)
                        is ChatMessage.User -> UserMessageRow(message)
                    }
                }
            }

            ChatInputBar()
        }
    }
}

@Composable
private fun UserMessageRow(message: ChatMessage.User) {
    val bubbleColor = if (message.isOwn) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (message.isOwn) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val bubbleShape = if (message.isOwn) {
        // "Tail" at bottom-end
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        // "Tail" at bottom-start
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isOwn) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = bubbleShape,
            color = bubbleColor,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun ServiceMessageRow(message: ChatMessage.Service) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

/**
 * Placeholder input bar. Sending is disabled until a real chat backend exists.
 */
@Composable
private fun ChatInputBar() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                enabled = false,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                singleLine = true,
                placeholder = { Text("Отправка сообщений пока недоступна") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = {}, enabled = false) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Отправить"
                )
            }
        }
    }
}

private fun placeholderMessages(): List<ChatMessage> = listOf(
    ChatMessage.Service(
        id = "s1",
        text = "Заявка создана",
        timestamp = "10:00"
    ),
    ChatMessage.Service(
        id = "s2",
        text = "Специалист принял заявку",
        timestamp = "10:05"
    ),
    ChatMessage.User(
        id = "u1",
        text = "Здравствуйте! Смогу приехать завтра в первой половине дня.",
        isOwn = false,
        timestamp = "10:06"
    ),
    ChatMessage.User(
        id = "u2",
        text = "Добрый день! Отлично, нам удобно. Ждём вас.",
        isOwn = true,
        timestamp = "10:08"
    ),
    ChatMessage.User(
        id = "u3",
        text = "Хорошо. Уточните, пожалуйста, есть ли у питомца любимый корм?",
        isOwn = false,
        timestamp = "10:10"
    ),
    ChatMessage.User(
        id = "u4",
        text = "Да, он ест сухой корм, оставлю рядом с миской.",
        isOwn = true,
        timestamp = "10:12"
    ),
    ChatMessage.Service(
        id = "s3",
        text = "Заявка подтверждена",
        timestamp = "10:15"
    )
)