package com.example.chatapp.fragments

import android.os.Bundle
import android.view.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.example.chatapp.models.UserInfo
import com.example.chatapp.viewModels.MainSharedViewModel

class NewChatFragment : Fragment() {

    private val sharedVM: MainSharedViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        ComposeView(requireContext()).apply {
            setContent {
                MaterialTheme(colorScheme = ChatColorScheme) {
                    NewChatScreen(
                        viewModel = sharedVM,
                        myUserId = sharedVM.myUserId,
                        onBack = { findNavController().popBackStack() }
                    )
                }
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewChatScreen(
    viewModel: MainSharedViewModel,
    myUserId: Int,
    onBack: () -> Unit
) {
    val users by viewModel.users.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    var tab by remember { mutableIntStateOf(0) } // 0 = DM, 1 = Group
    var groupName by remember { mutableStateOf("") }
    var selectedUsers by remember { mutableStateOf(setOf<Int>()) }
    var search by remember { mutableStateOf("") }

    val otherUsers = users.filter { it.userId != myUserId }
    val filteredUsers = otherUsers.filter {
        it.displayName.contains(search, ignoreCase = true) ||
                it.username.contains(search, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Chat", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF6C63FF),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF5F7FA)
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {

            // Tabs: DM vs Group
            PrimaryTabRow(
                selectedTabIndex = tab,
                containerColor = Color.White,
                contentColor = Color(0xFF6C63FF)
            ) {
                Tab(selected = tab == 0, onClick = { tab = 0; selectedUsers = emptySet() }) {
                    Text("Direct Message", Modifier.padding(vertical = 12.dp))
                }
                Tab(selected = tab == 1, onClick = { tab = 1; selectedUsers = emptySet() }) {
                    Text("Group Chat", Modifier.padding(vertical = 12.dp))
                }
            }

            // Group name field
            if (tab == 1) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Group Name") },
                    leadingIcon = { Icon(Icons.Default.Group, null) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
            }

            // Search
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Find user...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(8.dp))

            // Users list
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                if (filteredUsers.isEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Text("User not found", color = Color.Gray)
                        }
                    }
                }
                items(filteredUsers, key = { it.userId }) { user ->
                    UserItem(
                        user = user,
                        isSelected = user.userId in selectedUsers,
                        isMultiSelect = tab == 1,
                        onClick = {
                            if (tab == 0) {
                                // DM — go directly
                                viewModel.startDM(user.userId)
                                onBack()
                            } else {
                                selectedUsers = if (user.userId in selectedUsers)
                                    selectedUsers - user.userId
                                else
                                    selectedUsers + user.userId
                            }
                        }
                    )
                }
            }

            // Create group button
            if (tab == 1 && selectedUsers.isNotEmpty()) {
                Button(
                    onClick = {
                        viewModel.createRoom(
                            name = groupName.ifBlank { "Group (${selectedUsers.size + 1} person)" },
                            memberIds = selectedUsers.toList()
                        )
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(50.dp),
                    enabled = !loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF))
                ) {
                    Icon(Icons.Default.GroupAdd, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Make Group (${selectedUsers.size} selected)",
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun UserItem(
    user: UserInfo,
    isSelected: Boolean,
    isMultiSelect: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFEDE9FF) else Color.White
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6C63FF).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    user.displayName.first().uppercaseChar().toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6C63FF)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(user.displayName, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text("@${user.username}", fontSize = 12.sp, color = Color.Gray)
            }
            if (isMultiSelect) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onClick() },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF6C63FF))
                )
            } else {
                Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
            }
        }
    }
}