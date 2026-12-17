package com.example.composejob.ui.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composejob.data.AccountRepository
import com.example.composejob.data.Chat
import com.example.composejob.data.ChatRepository
import com.example.composejob.data.DeletedAccount
import com.example.composejob.data.Message
import com.example.composejob.data.myId
import com.example.composejob.ui.Action
import com.example.composejob.ui.Live
import com.example.composejob.ui.Load
import com.example.composejob.ui.components.Avatar
import com.example.composejob.ui.components.ErrorText
import com.example.composejob.ui.components.Loaded
import com.example.composejob.ui.components.Message as EmptyMessage
import com.example.composejob.ui.components.ScreenBar
import com.example.composejob.ui.components.ScreenMargin
import com.example.composejob.ui.formatAgo
import com.example.composejob.ui.formatDay
import com.example.composejob.ui.formatTime
import com.example.composejob.ui.localDate
import com.example.composejob.ui.valueOrNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ChatsViewModel : ViewModel() {
    val me = myId
    val chats = Live(this) { ChatRepository.watchMine() }
}

@Composable
fun ChatsScreen(onOpen: (String) -> Unit, viewModel: ChatsViewModel = viewModel()) {
    val load by viewModel.chats.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { ScreenBar("Chats") }) { padding ->
        Loaded(load, viewModel.chats::retry, Modifier.padding(padding)) { chats ->
            if (chats.isEmpty()) {
                EmptyMessage(
                    "No chats yet", "Open a listing and tap Message to ask a question.",
                    icon = Icons.AutoMirrored.Outlined.Chat
                )
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                    items(chats, key = { it.otherId }) { chat ->
                        ChatRow(chat, viewModel.me) { onOpen(chat.otherId) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatRow(chat: Chat, me: String, onClick: () -> Unit) {
    val isUnread = chat.unread > 0
    val weight = if (isUnread) FontWeight.Bold else FontWeight.Normal
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = ScreenMargin, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(chat.otherName, chat.otherPhoto, 56.dp)
        Column(Modifier.weight(1f)) {
            Text(
                chat.otherName ?: DeletedAccount,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                (if (chat.senderId == me) "You: " else "") + chat.text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = weight,
                color = if (isUnread) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                formatAgo(chat.createdAt.toEpochMilliseconds()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isUnread) {
                Badge(Modifier.semantics { contentDescription = "${chat.unread} unread" }) {
                    Text("${chat.unread}")
                }
            }
        }
    }
}

class ChatViewModel(private val otherId: String) : ViewModel() {
    val me = myId
    val messages = Live(this) { ChatRepository.watchMessages(otherId) }
    val person = Live(this) { AccountRepository.watchProfile(otherId) }
    val sending = Action(viewModelScope)

    fun send(text: String, onSent: () -> Unit) =
        sending.run(onSent) { ChatRepository.send(otherId, text) }

    fun markRead() {
        viewModelScope.launch {
            try {
                ChatRepository.markRead(otherId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // It stays unread, and is tried again next time
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    otherId: String,
    onBack: () -> Unit,
    onOpenPerson: (String) -> Unit,
    viewModel: ChatViewModel = viewModel { ChatViewModel(otherId) }
) {
    val load by viewModel.messages.state.collectAsStateWithLifecycle()
    val person by viewModel.person.state.collectAsStateWithLifecycle()
    val profile = person.valueOrNull()
    val isDeleted = person is Load.Ready && profile == null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(enabled = profile != null) { onOpenPerson(otherId) },
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(profile?.name, profile?.photo, 40.dp)
                        Text(
                            profile?.name ?: if (isDeleted) DeletedAccount else "",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
            Box(Modifier.weight(1f)) {
                Loaded(load, viewModel.messages::retry) { Messages(it, viewModel) }
            }
            ErrorText(viewModel.sending.error, Modifier.padding(horizontal = ScreenMargin))
            if (!isDeleted) MessageInput(viewModel)
        }
    }
}

private val Message.date get() = localDate(createdAt.toEpochMilliseconds())

@Composable
private fun Messages(messages: List<Message>, viewModel: ChatViewModel) {
    val list = rememberLazyListState()
    val latest = messages.firstOrNull()
    LaunchedEffect(latest?.id) {
        if (latest == null) return@LaunchedEffect
        if (latest.senderId != viewModel.me) viewModel.markRead()
        list.animateScrollToItem(0)
    }
    if (latest == null) {
        EmptyMessage("Say hello", "Agree what's needed, when, and the price.")
        return
    }
    // Upside down, so it opens at the newest message and stays there above the keyboard
    LazyColumn(
        Modifier.fillMaxSize(),
        state = list,
        reverseLayout = true,
        contentPadding = PaddingValues(ScreenMargin, 12.dp)
    ) {
        itemsIndexed(messages, key = { _, message -> message.id }) { index, message ->
            val date = message.date
            val older = messages.getOrNull(index + 1)
            Column(Modifier.fillMaxWidth()) {
                if (older == null || older.date != date) {
                    Text(
                        formatDay(date),
                        Modifier.align(Alignment.CenterHorizontally).padding(vertical = 12.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Bubble(
                    message, isMine = message.senderId == viewModel.me,
                    modifier = Modifier.align(
                        if (message.senderId == viewModel.me) Alignment.End else Alignment.Start
                    )
                )
            }
        }
    }
}

@Composable
private fun Bubble(message: Message, isMine: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier.padding(vertical = 3.dp).widthIn(max = 300.dp),
        shape = RoundedCornerShape(
            topStart = 20.dp, topEnd = 20.dp,
            bottomStart = if (isMine) 20.dp else 6.dp, bottomEnd = if (isMine) 6.dp else 20.dp
        ),
        color = if (isMine) colors.primary else colors.surfaceVariant,
        contentColor = if (isMine) colors.onPrimary else colors.onSurface
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
            Text(message.text, style = MaterialTheme.typography.bodyLarge)
            Text(
                formatTime(message.createdAt.toEpochMilliseconds()),
                Modifier.align(Alignment.End),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun MessageInput(viewModel: ChatViewModel) {
    var text by rememberSaveable { mutableStateOf("") }
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        TextField(
            text,
            { text = it.take(2000) },
            Modifier.weight(1f),
            placeholder = { Text("Message") },
            maxLines = 5,
            shape = MaterialTheme.shapes.large,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        FilledIconButton(
            { viewModel.send(text) { text = "" } },
            Modifier.padding(bottom = 2.dp).size(52.dp),
            enabled = text.isNotBlank() && !viewModel.sending.isRunning
        ) { Icon(Icons.AutoMirrored.Filled.Send, "Send") }
    }
}
