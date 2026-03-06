package com.example.chatapp.fragments

import android.os.Bundle
import android.view.*
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.chatapp.models.Message
import com.example.chatapp.models.Room
import com.example.chatapp.ui.theme.ChatAppTheme
import com.example.chatapp.viewModels.ChatViewModel
import com.example.chatapp.viewModels.MainSharedViewModel
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {

    private val args: ChatFragmentArgs by navArgs()
    private val chatVM: ChatViewModel by viewModels()
    private val sharedVM: MainSharedViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        ComposeView(requireContext()).apply {
            setContent {
                ChatAppTheme {
                    ChatScreen(
                        chatVM     = chatVM,
                        room       = args.room,
                        myUserId   = sharedVM.myUserId,
                        onBack     = { findNavController().popBackStack() }
                    )
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        chatVM.init(args.room.id, sharedVM.token)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatVM: ChatViewModel,
    room: Room,
    myUserId: Int,
    onBack: () -> Unit
) {
    val messages     by chatVM.messages.collectAsStateWithLifecycle()
    val systemEvent  by chatVM.systemEvent.collectAsStateWithLifecycle()
    val wsEvents     = chatVM.wsState

    var inputText    by remember { mutableStateOf("") }
    var isConnected  by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Scroll to bottom on new messages
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            scope.launch { listState.animateScrollToItem(messages.lastIndex) }
        }
    }

    // WS connection state
    LaunchedEffect(Unit) {
        wsEvents.collect { event ->
            if (event is com.example.chatapp.connection.ChatWebSocketManager.WsEvent.StateChange) {
                isConnected = event.state == com.example.chatapp.connection.ChatWebSocketManager.State.OPEN
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (room.isDirect) "👤" else "#", fontSize = 16.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(room.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(
                                if (isConnected) "Connected" else "Connecting...",
                                fontSize = 11.sp,
                                color = if (isConnected) Color(0xFF69F0AE) else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF6C63FF),
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF5F7FA)
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {

            // System event toast
            AnimatedVisibility(
                visible = systemEvent != null,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF6C63FF).copy(alpha = 0.15f))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(systemEvent ?: "", fontSize = 12.sp, color = Color(0xFF4B44CC))
                }
                LaunchedEffect(systemEvent) {
                    kotlinx.coroutines.delay(3000)
                    chatVM.clearSystemEvent()
                }
            }

            // Messages
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(messages, key = { it.id ?: it.hashCode() }) { msg ->
                    MessageBubble(msg = msg, isMine = msg.senderId == myUserId)
                }
            }

            // Input bar
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Send message...") },
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6C63FF),
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    FloatingActionButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                chatVM.send(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier.size(48.dp),
                        containerColor = if (inputText.isNotBlank()) Color(0xFF6C63FF) else Color(0xFFE0E0E0)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(msg: Message, isMine: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        if (!isMine) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6C63FF).copy(alpha = 0.15f))
                    .align(Alignment.Bottom),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    msg.sender.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6C63FF)
                )
            }
            Spacer(Modifier.width(6.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
        ) {
            if (!isMine) {
                Text(msg.sender, fontSize = 11.sp, color = Color(0xFF6C63FF), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
            }
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp, topEnd = 18.dp,
                            bottomStart = if (isMine) 18.dp else 4.dp,
                            bottomEnd   = if (isMine) 4.dp else 18.dp
                        )
                    )
                    .background(if (isMine) Color(0xFF6C63FF) else Color.White)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    msg.content,
                    color = if (isMine) Color.White else Color(0xFF1A1A2E),
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                msg.timestamp.take(16).replace("T", " "),
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}
