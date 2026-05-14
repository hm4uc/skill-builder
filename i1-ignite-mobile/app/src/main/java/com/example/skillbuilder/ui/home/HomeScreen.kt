package com.example.skillbuilder.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.skillbuilder.data.remote.dto.GoalSummary
import com.example.skillbuilder.ui.UserSharedViewModel
import com.example.skillbuilder.ui.components.CalendarCard
import com.example.skillbuilder.ui.components.CustomTopAppBar
import com.example.skillbuilder.ui.components.GoalSummaryCard
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.google.accompanist.swiperefresh.SwipeRefresh

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    userName: String = "User",
    onLibraryClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onCourseClick: (GoalSummary) -> Unit = {},
    onDeleteCourse: (GoalSummary) -> Unit,
    onSeeAllClick: () -> Unit = {},
    onCreateGoalClick: () -> Unit = {},
    onCalendarClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
    userSharedViewModel: UserSharedViewModel = hiltViewModel()

) {
    val uiState by viewModel.homeUiState.collectAsState()
    val userName by userSharedViewModel.userName.collectAsState()
    val recentGoals by viewModel.recentGoals.collectAsState()
    val upcomingPlans by viewModel.upcomingPlans.collectAsState()
    val overallProgress by viewModel.overallProgress.collectAsState()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // State cho confirmation dialog
    var showDeleteDialog by remember { mutableStateOf(false) }
    var goalToDelete by remember { mutableStateOf<GoalSummary?>(null) }
    var deletingGoalIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    var deletingGoalId by remember { mutableStateOf<String?>(null) }
    val isRefreshing = remember { mutableStateOf(false) }

    LaunchedEffect(isRefreshing.value) {
        if (isRefreshing.value) {
            viewModel.refreshData(showLoading = true)
            isRefreshing.value = false
        }
    }

    if (showDeleteDialog && goalToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Xác nhận xóa") },
            text = { Text("Bạn có chắc chắn muốn xóa mục tiêu \"${goalToDelete?.title}\"? \n Hành động này không thể hoàn tác.") },
            confirmButton = {
                Button(
                    onClick = {
                        goalToDelete?.let { goal ->
                            // Thêm ID vào danh sách đang xóa để cập nhật UI trên Card
                            deletingGoalIds = deletingGoalIds + goal.id
                            // Gọi ViewModel để thực hiện xóa nền
                            viewModel.deleteGoal(goal.id)
                        }
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteDialog = false },
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary
                    ),
                ) {
                    Text("Hủy", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    // xu ly navigation
    fun handleNavigation(navigate: () -> Unit) {
        if (drawerState.currentValue == DrawerValue.Open && !drawerState.isAnimationRunning) {
            scope.launch {
                // Close drawer first
                drawerState.close()

                // Wait for the drawer to close completely
                // Use a simple delay instead of snapshotFlow to avoid Live Edit issues
                kotlinx.coroutines.delay(300) // Wait for animation to complete

                // Then perform navigation
                navigate()
            }
        }
    }

    // Lắng nghe thông báo xóa
    val deleteMessage by viewModel.deleteMessage.collectAsState()
    LaunchedEffect(deleteMessage) {
        deleteMessage?.let { message ->
            scope.launch {
                snackbarHostState.showSnackbar(message)
                // Xóa thông báo sau khi hiển thị
                viewModel.clearDeleteMessage()
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(280.dp)
                    .fillMaxHeight()
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Hello, $userName",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))

                // Menu items
                NavigationDrawerItem(
                    label = { Text("Home") },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )

                NavigationDrawerItem(
                    label = { Text("Library") },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    selected = false,
                    onClick = { handleNavigation { onLibraryClick() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("Profile") },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    selected = false,
                    onClick = { handleNavigation { onProfileClick() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                )

                NavigationDrawerItem(
                    label = { Text("Settings") },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    selected = false,
                    onClick = { handleNavigation { onSettingsClick() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(Modifier.weight(1f))
                HorizontalDivider()

                NavigationDrawerItem(
                    label = { Text("Log Out") },
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                    selected = false,
                    onClick = { onLogoutClick(); scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    ) {
        SwipeRefresh(
            state = rememberSwipeRefreshState(isRefreshing = isRefreshing.value),
            onRefresh = { isRefreshing.value = true }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    topBar = {
                        CustomTopAppBar(
                            title = "AI Tutor",
                            onMenuClick = {
                                // Chỉ mở drawer nếu nó đang đóng và không đang animate
                                // Nếu đang mở thì không làm gì
                                if (drawerState.currentValue == DrawerValue.Closed &&
                                    !drawerState.isAnimationRunning
                                ) {
                                    scope.launch { drawerState.open() }
                                }
                            }
                        )
                    },
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        Spacer(Modifier.height(8.dp))

                        when (uiState) {
                            is HomeUiState.Loading -> {
                                HomeSkeletonLoader()
                            }

                            is HomeUiState.Success -> {
                                LazyColumn(
                                    modifier = Modifier.weight(1f)
                                    //                    modifier = Modifier
                                    //                            .fillMaxSize()
                                    //                        .padding(innerPadding),
                                    //                        contentPadding = PaddingValues(bottom = 16.dp)
                                ) {
//                                    item {
//                                        Text(
//                                            "Overall Progress",
//                                            fontWeight = FontWeight.Bold,
//                                            fontSize = 18.sp,
//                                            modifier = Modifier.padding(start = 16.dp, top = 16.dp)
//                                        )
//                                    }
                                    // Overall Progress Card
//                                    item {
//                                        Card(
//                                            shape = RoundedCornerShape(16.dp),
//                                            elevation = CardDefaults.cardElevation(6.dp),
//                                            modifier = Modifier
//                                                .fillMaxWidth()
//                                                .padding(horizontal = 16.dp, vertical = 8.dp)
//                                        ) {
//                                            Column(
//                                                modifier = Modifier.padding(16.dp)
//                                            ) {
//                                                Box(
//                                                    modifier = Modifier
//                                                        .fillMaxWidth()
//                                                        .height(12.dp)
//                                                        .clip(RoundedCornerShape(10.dp))
//                                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
//                                                ) {
//                                                    val animatedProgress by animateFloatAsState(
//                                                        targetValue = overallProgress,
//                                                        animationSpec = tween(
//                                                            durationMillis = 1200,
//                                                            easing = FastOutSlowInEasing
//                                                        ),
//                                                        label = "progressAnimation"
//                                                    )
//
//                                                    Box(
//                                                        modifier = Modifier
//                                                            .fillMaxWidth(animatedProgress)
//                                                            .fillMaxHeight()
//                                                            .background(
//                                                                Brush.horizontalGradient(
//                                                                    colors = listOf(
//                                                                        MaterialTheme.colorScheme.primary,
//                                                                        MaterialTheme.colorScheme.primaryContainer
//                                                                    ),
//                                                                    startX = 0f,
//                                                                    endX = 500f
//                                                                )
//                                                            )
//                                                            .clip(RoundedCornerShape(10.dp))
//                                                    )
//
//                                                    // Optional: Add percentage text overlay
//                                                    if (overallProgress > 0.3f) {
//                                                        Text(
//                                                            "${(overallProgress * 100).toInt()}%",
//                                                            color = MaterialTheme.colorScheme.onPrimary,
//                                                            fontSize = 10.sp,
//                                                            fontWeight = FontWeight.Bold,
//                                                            modifier = Modifier
//                                                                .align(Alignment.CenterEnd)
//                                                                .padding(end = 8.dp)
//                                                        )
//                                                    }
//                                                }
//                                            }
//                                        }
//                                    }

                                    // Learning Plans title
                                    item {
                                        Text(
                                            "Upcoming Plans",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            modifier = Modifier.padding(start = 16.dp, top = 16.dp)
                                        )
                                    }
                                    // Calendar Card content
                                    item {
                                        CalendarCard(
                                            learningPlans = upcomingPlans,
                                            onClick = onCalendarClick,
                                            modifier = Modifier.padding(
                                                horizontal = 16.dp,
                                                vertical = 8.dp
                                            ),
                                            isLoading = (uiState is HomeUiState.Loading)
                                        )
                                    }
                                    // Recent Courses
                                    item {
                                        // Recent Courses title
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "Recent Courses",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp
                                            )
                                            TextButton(onClick = onSeeAllClick) { Text("See All") }
                                        }
                                    }
                                    // Recent Courses list items
                                    items(recentGoals.size) { idx ->
                                        val goal = recentGoals[idx]
                                        // Sử dụng Card cho Recent Courses
                                        GoalSummaryCard(
                                            goalSummary = goal,
                                            onStartCourse = { onCourseClick(goal) },
                                            onDeleteCourse = {
                                                goalToDelete = goal
                                                showDeleteDialog = true
                                            },
                                            onCardClick = { onCourseClick(recentGoals[idx]) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            // Truyền vào trạng thái đang xóa của chính card này
                                            isDeleting = goal.id in deletingGoalIds
                                        )
                                    }
                                }
                            }

                            is HomeUiState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(80.dp),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = "Đã xảy ra lỗi",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = (uiState as HomeUiState.Error).message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                        Spacer(modifier = Modifier.height(24.dp))
                                        Button(
                                            onClick = { viewModel.refreshData(showLoading = true) }
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Thử lại")
                                        }
                                    }
                                }
                            }
                        }

                        // Create Goal Button
                        Button(
                            onClick = onCreateGoalClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .height(56.dp),
                            shape = MaterialTheme.shapes.large,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary                            )
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Create Goal", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
            }
//            if (deletingGoalId != null) {
//                Box(
//                    modifier = Modifier
//                        .fillMaxSize()
//                        .clickable(enabled = false) {}, // Chặn tất cả tương tác
//                )
//            }
        }
    }
}

@Composable
fun HomeSkeletonLoader() {
    // Animation for shimmer effect
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.3f),
        Color.LightGray.copy(alpha = 0.6f)
    )

    val transition = rememberInfiniteTransition(label = "shimmer_transition")

    val translateAnimation = transition.animateFloat(
        initialValue = -1000f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = LinearEasing,
                delayMillis = 0,
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_animation"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnimation.value - 500, 0f),
        end = Offset(translateAnimation.value + 500f, 0f),
        // Sử dụng TileMode.Clamp để tránh lặp lại gradient
        tileMode = TileMode.Clamp,
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        // Overall Progress Card Skeleton
//        item {
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 16.dp, vertical = 8.dp)
//                    .height(100.dp)
//                    .clip(RoundedCornerShape(16.dp))
//                    .background(brush)
//            )
//        }

//        // Upcoming Activities title Skeleton
//        item {
//            Spacer(modifier = Modifier.height(16.dp))
//            Box(
//                modifier = Modifier
//                    .padding(horizontal = 16.dp)
//                    .width(200.dp)
//                    .height(24.dp)
//                    .clip(RoundedCornerShape(4.dp))
//                    .background(brush)
//            )
//        }
//
//        // Upcoming Activities Skeleton
//        item {
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 16.dp, vertical = 8.dp)
//            ) {
//                Box(
//                    modifier = Modifier
//                        .width(220.dp)
//                        .height(120.dp)
//                        .clip(RoundedCornerShape(12.dp))
//                        .background(brush)
//                )
//                Spacer(modifier = Modifier.width(12.dp))
//                Box(
//                    modifier = Modifier
//                        .width(220.dp)
//                        .height(120.dp)
//                        .clip(RoundedCornerShape(12.dp))
//                        .background(brush)
//                )
//            }
//        }

        // Learning Plans title Skeleton
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .width(200.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush)
            )
        }

        // Calendar Card Skeleton
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush)
            )
        }

        // Recent Courses title Skeleton
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )

                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
            }
        }

        // Recent Courses Skeleton
        items(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(brush)
            )
        }
    }
}