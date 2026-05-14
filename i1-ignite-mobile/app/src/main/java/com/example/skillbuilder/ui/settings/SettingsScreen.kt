package com.example.skillbuilder.ui.settings

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.skillbuilder.data.local.preferences.UserPreferences
import com.example.skillbuilder.ui.UserSharedViewModel
import com.example.skillbuilder.ui.components.CustomTopAppBar
import com.example.skillbuilder.ui.components.PermissionStatus
import com.example.skillbuilder.ui.components.rememberNotificationPermissionState
import com.example.skillbuilder.ui.theme.AppTheme
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onHomeClick: () -> Unit = {},
    onLibraryClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    // onNotificationsClick: () -> Unit = {},
    onDeleteAccountClick: () -> Unit = {},
    onReportBugClick: () -> Unit = {},
    onSendFeedbackClick: () -> Unit = {},
    onRestartApp: () -> Unit = {},
    userSharedViewModel: UserSharedViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val userName by userSharedViewModel.userName.collectAsState()

    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }

    var showNotificationSettingsDialog by remember { mutableStateOf(false) }
    var showPermissionRationaleDialog by remember { mutableStateOf(false) }

    // Lấy trạng thái quyền và hàm yêu cầu quyền
    val (permissionStatus, requestPermission) = rememberNotificationPermissionState(context)

    // Lấy trạng thái của công tắc tổng từ UserPreferences
    var masterSwitchEnabled by remember { mutableStateOf(userPreferences.areNotificationsEnabled()) }

    // Thêm state cho dark mode dialog và theme
    var showDarkModeDialog by remember { mutableStateOf(false) }
    val isDarkTheme = isSystemInDarkTheme()
    val darkModePref = remember {
        mutableIntStateOf(userPreferences.getDarkModePreference())
    }
    val currentTheme by remember {
        derivedStateOf {
            if (darkModePref.intValue == -1) {
                if (isDarkTheme) 1 else 0
            } else {
                darkModePref.intValue
            }
        }
    }

    LaunchedEffect(Unit) {
        AppTheme.themeChanged.collect {
            darkModePref.intValue = userPreferences.getDarkModePreference()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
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
                    selected = false,
                    onClick = { onHomeClick(); scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("Library") },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    selected = false,
                    onClick = { onLibraryClick(); scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                NavigationDrawerItem(
                    label = { Text("Profile") },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    selected = false,
                    onClick = { onProfileClick(); scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                )

                NavigationDrawerItem(
                    label = { Text("Settings") },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    selected = true,
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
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
        Scaffold(
            topBar = {
                CustomTopAppBar(
                    title = "Settings",
                    onMenuClick = { scope.launch { drawerState.open() } }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // GENERAL section
                    SectionHeader(title = "GENERAL")

                    SettingsItem(
                        icon = Icons.Default.AccountCircle,
                        title = "Profile",
                        onClick = onProfileClick
                    )

                    ListItem(
                        headlineContent = { Text("Notifications") },
                        leadingContent = { Icon(Icons.Default.Notifications, contentDescription = null) },
                        // Trailing content bây giờ là công tắc tổng
                        trailingContent = {
                            Switch(
                                checked = masterSwitchEnabled && permissionStatus == PermissionStatus.Granted,
                                onCheckedChange = { isChecked ->
                                    // Chỉ cho phép thay đổi nếu đã có quyền
                                    if (permissionStatus == PermissionStatus.Granted) {
                                        masterSwitchEnabled = isChecked
                                        userPreferences.setNotificationsEnabled(isChecked)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            if (isChecked) {
                                                // Bật công tắc -> Lên lịch lại
                                                settingsViewModel.enableNotifications()
                                            } else {
                                                // Tắt công tắc -> Hủy tất cả
                                                settingsViewModel.disableNotifications()
                                            }
                                        }
                                    } else {
                                        // Nếu chưa có quyền, yêu cầu quyền trước
                                        requestPermission()
                                    }
                                },
                                // Vô hiệu hóa công tắc nếu chưa có quyền
                                enabled = permissionStatus == PermissionStatus.Granted || permissionStatus == PermissionStatus.NotApplicable
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            // Click vào cả dòng để mở cài đặt chi tiết, nhưng chỉ khi công tắc đã bật
                            .clickable(
                                enabled = masterSwitchEnabled && permissionStatus == PermissionStatus.Granted,
                                onClick = {
                                    showNotificationSettingsDialog = true
                                }
                            )
                            .padding(vertical = 8.dp)
                    )
                    if (showNotificationSettingsDialog) {
                        NotificationSettingsDialog(
                            initialSettings = userPreferences.getNotificationPreferences(),
                            onDismiss = { showNotificationSettingsDialog = false },
                            onSave = { atTime, before10, before30 ->
                                userPreferences.saveNotificationPreferences(atTime, before10, before30)
                                // Sau khi lưu cài đặt chi tiết, cũng phải lên lịch lại
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    settingsViewModel.enableNotifications()
                                }
                            }
                        )
                    }

                    /*
                    Chỉ hiển thị mục này khi ứng dụng đang ở chế độ debug
                    */
//                    if (BuildConfig.DEBUG) {
//                        Spacer(modifier = Modifier.height(24.dp))
//                        SectionHeader(title = "DEBUG")
//                        SettingsItem(
//                            icon = Icons.Default.Report, // Dùng tạm icon
//                            title = "Gửi thông báo thử sau 5 giây",
//                            onClick = {
//                                // 1. Kiểm tra quyền của hệ thống
//                                if (permissionStatus == PermissionStatus.Granted) {
//                                    // 2. Kiểm tra công tắc tổng trong ứng dụng
//                                    if (masterSwitchEnabled) {
//                                        NotificationScheduler(context).scheduleTestNotification(5)
//                                        Toast.makeText(context, "Đã lên lịch thông báo thử sau 5 giây.", Toast.LENGTH_SHORT).show()
//                                    } else {
//                                        // Phản hồi tại sao không gửi được
//                                        Toast.makeText(context, "Debug: Không thể gửi vì công tắc tổng đang TẮT.", Toast.LENGTH_LONG).show()
//                                    }
//                                } else {
//                                    // Phản hồi tại sao không gửi được
//                                    Toast.makeText(context, "Debug: Không thể gửi vì chưa được cấp quyền thông báo.", Toast.LENGTH_LONG).show()
//                                }
//                            }
//                        )
//                    }

                    SettingsItem(
                        icon = Icons.Default.DarkMode,
                        title = "Dark mode",
                        onClick = { showDarkModeDialog = true }
                    )

                    SettingsItem(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        title = "Logout",
                        onClick = { showLogoutDialog = true }
                    )

                    SettingsItem(
                        icon = Icons.Default.Delete,
                        title = "Delete account",
                        textColor = MaterialTheme.colorScheme.error,
                        onClick = { showDeleteDialog = true }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // FEEDBACK section
                    SectionHeader(title = "FEEDBACK")

                    SettingsItem(
                        icon = Icons.Default.Report,
                        title = "Report a bug",
                        onClick = onReportBugClick
                    )

                    SettingsItem(
                        icon = Icons.AutoMirrored.Filled.Send,
                        title = "Send feedback",
                        onClick = onSendFeedbackClick
                    )
                }
            }
        }
    }

    // Logout confirmation dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Đăng xuất") },
            text = { Text("Bạn có chắc chắn muốn đăng xuất?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    }
                ) {
                    Text("Đăng xuất")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    // Delete account confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Xóa tài khoản") },
            text = {
                Text("Bạn có chắc chắn muốn xóa tài khoản? Hành động này không thể khôi phục.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccountClick()
                    }
                ) {
                    Text("Xóa tài khoản")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Hủy")
                }
            }
        )
    }

    // Thêm dialog chọn chế độ sáng/tối
    if (showDarkModeDialog) {
        DarkModeDialog(
            currentTheme = currentTheme,
            onThemeSelected = { theme ->
                /// Cập nhật theme trong preferences
                userPreferences.saveDarkModePreference(theme)
                AppTheme.setDarkModePreference(context, theme == 1)
            },
            onDismiss = { showDarkModeDialog = false },
            onRestartApp = onRestartApp
        )
    }
    // Hiển thị dialog cài đặt thông báo
    if (showNotificationSettingsDialog) {
        NotificationSettingsDialog(
            initialSettings = userPreferences.getNotificationPreferences(),
            onDismiss = { showNotificationSettingsDialog = false },
            onSave = { atTime, before10, before30 ->
                userPreferences.saveNotificationPreferences(atTime, before10, before30)
                // TODO: Sau khi lưu, cần lên lịch lại các thông báo. Sẽ làm ở bước sau.
            }
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(vertical = 8.dp)
    )
    HorizontalDivider(
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = {
            Text(
                text = title,
                color = textColor
            )
        },
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = textColor
            )
        },
        trailingContent = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    )
}