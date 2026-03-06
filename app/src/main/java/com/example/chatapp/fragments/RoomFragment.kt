package com.example.chatapp.fragments

import com.example.chatapp.models.Room
import com.example.chatapp.viewModels.MainSharedViewModel
import android.os.Bundle
import android.view.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController

class RoomsFragment : Fragment() {

    private val sharedVM: MainSharedViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        ComposeView(requireContext()).apply {
            setContent {
                MaterialTheme(colorScheme = ChatColorScheme) {
                    RoomsScreen(
                        viewModel = sharedVM,
                        myDisplayName = sharedVM.myDisplayName,
                        onRoomClick = { room ->
                            findNavController().navigate(
                                RoomsFragmentDirections.actionRoomsToChat(room)
                            )
                        },
                        onNewChatClick = {
                            findNavController().navigate(
                                RoomsFragmentDirections.actionRoomsToNewChat()
                            )
                        },
                        onLogout = {
                            (requireActivity() as com.example.chatapp.MainActivity).logout()
                        }
                    )
                }
            }
        }

    override fun onResume() {
        super.onResume()
        sharedVM.loadRooms()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomsScreen(
    viewModel: MainSharedViewModel,
    myDisplayName: String,
    onRoomClick: (Room) -> Unit,
    onNewChatClick: () -> Unit,
    onLogout: () -> Unit
) {
    val rooms       by viewModel.rooms.collectAsStateWithLifecycle()
    val loading     by viewModel.loading.collectAsStateWithLifecycle()
    val error       by viewModel.error.collectAsStateWithLifecycle()
    val navigateTo  by viewModel.navigateToRoom.collectAsStateWithLifecycle()

    LaunchedEffect(navigateTo) {
        navigateTo?.let {
            viewModel.clearNavigateToRoom()
            onRoomClick(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("💬 ChatApp", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Hello, $myDisplayName", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF6C63FF),
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, "Logout", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewChatClick,
                containerColor = Color(0xFF6C63FF)
            ) {
                Icon(Icons.Default.Add, "New Chat", tint = Color.White)
            }
        },
        containerColor = Color(0xFFF5F7FA)
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                loading && rooms.isEmpty() -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color(0xFF6C63FF))
                }
                rooms.isEmpty() -> {
                    Column(
                        Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("💬", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No messages yet", fontSize = 16.sp, color = Color.Gray)
                        Text("Start a new chat with +", fontSize = 13.sp, color = Color.LightGray)
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(rooms, key = { it.id }) { room ->
                            RoomItem(room = room, onClick = { onRoomClick(room) })
                        }
                    }
                }
            }

            // Error snack bar
            error?.let {
                LaunchedEffect(it) { viewModel.clearError() }
            }
        }
    }
}

@Composable
fun RoomItem(room: Room, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEDE9FF)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (room.isDirect) "👤" else "#",
                    fontSize = 20.sp
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        room.name,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color(0xFF1A1A2E),
                        modifier = Modifier.weight(1f)
                    )
                    room.lastMessageTime?.take(10)?.let {
                        Text(it, fontSize = 11.sp, color = Color.Gray)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    room.lastMessage ?: "No messages yet",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}