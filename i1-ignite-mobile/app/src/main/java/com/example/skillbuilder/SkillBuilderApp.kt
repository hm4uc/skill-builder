@file:Suppress("DEPRECATION")

package com.example.skillbuilder

import android.annotation.SuppressLint
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.skillbuilder.data.local.preferences.UserPreferences
import com.example.skillbuilder.data.remote.dto.Goal
import com.example.skillbuilder.ui.calendar.CalendarScreen
import com.example.skillbuilder.ui.courselibrary.CourseLibraryViewModel
import com.example.skillbuilder.ui.courselibrary.GoalDetailState
import com.example.skillbuilder.ui.courselibrary.LibraryScreen
import com.example.skillbuilder.ui.courselibrary.RegenerationState
import com.example.skillbuilder.ui.feedback.FeedbackScreen
import com.example.skillbuilder.ui.flashcard.FlashcardScreen
import com.example.skillbuilder.ui.forgotpassword.ForgotPasswordScreen
import com.example.skillbuilder.ui.forgotpassword.ResetPasswordScreen
import com.example.skillbuilder.ui.getstarted.GetStartedScreen
import com.example.skillbuilder.ui.home.HomeScreen
import com.example.skillbuilder.ui.home.HomeViewModel
import com.example.skillbuilder.ui.learning_plan.LearningPlanScreen
import com.example.skillbuilder.ui.learning_plan.SkeletonOutlineScreen
import com.example.skillbuilder.ui.login.GoogleAuthViewModel
import com.example.skillbuilder.ui.login.LoginScreen
import com.example.skillbuilder.ui.login.LoginViewModel
import com.example.skillbuilder.ui.login.WebViewScreen
import com.example.skillbuilder.ui.onboarding.GoalInitiationScreen
import com.example.skillbuilder.ui.onboarding.OnboardingProfileScreen
import com.example.skillbuilder.ui.outline.OutlineScreen
import com.example.skillbuilder.ui.profile.ProfileScreen
import com.example.skillbuilder.ui.qna.QnAScreen
import com.example.skillbuilder.ui.register.RegisterScreen
import com.example.skillbuilder.ui.settings.SettingsScreen
import com.example.skillbuilder.ui.unit.UnitScreen
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import java.net.URLDecoder
import java.net.URLEncoder
import com.example.skillbuilder.di.AuthEventBus
import com.example.skillbuilder.di.AuthEvent


enum class SkillBuilderScreen(val route: String) {
    GetStarted("get_started"),
    OnboardingProfile("onboarding_profile"),
    Login("login"),
    Register("register"),
    ForgotPassword("forgot_password"),
    ResetPassword("reset_password/{email}"),
    WebView("webview"),
    SkillInitialization("skill_initialization"),
    Home("home"),
    CourseLibrary("course_library"),
    Calendar("calendar"),
    Profile("profile"),
    Settings("settings"),
    Roadmap("roadmap"),
    LearningPlan("learning_plan/{goalId}?isNewlyCreated={isNewlyCreated}&showConfirmButton={showConfirmButton}"),
    Feedback("feedback"),
}

private const val isDebugMode = false

// Helper to get enum from route string
fun skillBuilderScreenFromRoute(route: String?): SkillBuilderScreen =
    SkillBuilderScreen.entries.find { it.route.startsWith(route?.substringBefore("/") ?: "") }
        ?: SkillBuilderScreen.Home


@OptIn(ExperimentalAnimationApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun SkillBuilderApp(
    loginViewModel: LoginViewModel = hiltViewModel(),
    userPreferences: UserPreferences = hiltViewModel<LoginViewModel>().userPreferences,
    authEventBus: AuthEventBus = hiltViewModel<LoginViewModel>().authEventBus,
    onRestartApp: () -> Unit = {},
) {
    val navController = rememberAnimatedNavController()
    // Lắng nghe các sự kiện từ AuthEventBus
    LaunchedEffect(Unit) {
        authEventBus.events.collect { event ->
            when (event) {
                is AuthEvent.SessionExpired -> {
                    // Khi nhận được sự kiện SessionExpired, điều hướng về màn hình Login
                    // và xóa toàn bộ backstack để người dùng không thể quay lại màn hình cũ.
                    navController.navigate(SkillBuilderScreen.Login.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }

    // tính toán startDestination chỉ một lần và remember
    val startDestination = remember {
        val isLoggedIn = loginViewModel.isUserLoggedIn()
        // Nếu đã đăng nhập, kiểm tra thêm cờ onboarding
        if (isLoggedIn) {
            if (userPreferences.hasCompletedOnboarding()) {
                SkillBuilderScreen.Home.route
            } else {
                // Đã đăng nhập nhưng chưa xong onboarding -> ép vào màn onboarding
                SkillBuilderScreen.OnboardingProfile.route
            }
        } else {
            // Chưa đăng nhập -> màn bắt đầu
            SkillBuilderScreen.GetStarted.route
        }
    }

    // State để lưu goal vừa tạo
    val createdGoalState = remember { mutableStateOf<Goal?>(null) }


    // Helper để kiểm tra route có phải là điểm đến của animation slide phân cấp (drill-down)
    fun isDrillDownSlideDestination(route: String?) =
        route?.startsWith(SkillBuilderScreen.LearningPlan.route.substringBefore("/{goalId}")) == true ||
                route?.startsWith("unit_screen") == true

    // Helper cho slide của tác vụ phụ (modal task)
    fun isModalTaskSlideDestination(route: String?) =
        route == SkillBuilderScreen.SkillInitialization.route

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 16.dp),
        content = {
            AnimatedNavHost(
                navController = navController,
                startDestination = startDestination,
                Modifier.fillMaxSize()
            ) {
                composable(
                    route = SkillBuilderScreen.GetStarted.route,
                    exitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { -it },
                            animationSpec = tween(300)
                        )
                    }
                ) {
                    GetStartedScreen(
                        onGetStartedClick = { navController.navigate(SkillBuilderScreen.Login.route) }
                    )
                }
                composable(
                    route = SkillBuilderScreen.Login.route,
                    enterTransition = {
                        if (initialState.destination.route == SkillBuilderScreen.GetStarted.route) {
                            slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300))
                        } else {
                            fadeIn(animationSpec = tween(300))
                        }
                    },
                    exitTransition = { fadeOut(animationSpec = tween(300)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(300)) },
                    popExitTransition = {
                        if (targetState.destination.route == SkillBuilderScreen.GetStarted.route) {
                            slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300))
                        } else {
                            fadeOut(animationSpec = tween(300))
                        }
                    }
                ) {
                    LoginScreen(
                        onLoginClick = {
                            navController.navigate(SkillBuilderScreen.Home.route) {
                                popUpTo(SkillBuilderScreen.Login.route) { inclusive = true }
                            }
                        },
                        onNewUserLogin = {
                            navController.navigate(SkillBuilderScreen.OnboardingProfile.route) {
                                popUpTo(SkillBuilderScreen.Login.route) { inclusive = true }
                            }
                        },
                        onSignUpClick = { navController.navigate(SkillBuilderScreen.Register.route) },
                        onForgotPassword = {
                            navController.navigate(SkillBuilderScreen.ForgotPassword.route)
                        },
                        navController = navController,
                    )
                }

                composable(
                    route = SkillBuilderScreen.OnboardingProfile.route,
                    enterTransition = { fadeIn(animationSpec = tween(300)) },
                    exitTransition = { fadeOut(animationSpec = tween(300)) },
                ) {
                    OnboardingProfileScreen(
                        onOnboardingComplete = {
                            navController.navigate(SkillBuilderScreen.Home.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    SkillBuilderScreen.Register.route,
                    enterTransition = { fadeIn(animationSpec = tween(300)) },
                    exitTransition = { fadeOut(animationSpec = tween(300)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(300)) },
                    popExitTransition = { fadeOut(animationSpec = tween(300)) }
                ) {
                    RegisterScreen(
                        onSignUpClick = { navController.navigate(SkillBuilderScreen.Login.route) },
                        onLoginClick = { navController.navigate(SkillBuilderScreen.Login.route) },
                        navController = navController,
                    )
                }
                composable(
                    SkillBuilderScreen.ForgotPassword.route,
                    enterTransition = { fadeIn(animationSpec = tween(300)) },
                    exitTransition = { fadeOut(animationSpec = tween(300)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(300)) },
                    popExitTransition = { fadeOut(animationSpec = tween(300)) }
                ) {
                    ForgotPasswordScreen(
                        onBackClick = { navController.popBackStack() },
                        onSubmitSuccess = { email ->
                            navController.navigate("reset_password/$email")
                        }
                    )
                }

                composable(
                    route = SkillBuilderScreen.ResetPassword.route,
                    arguments = listOf(
                        navArgument("email") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""

                    ResetPasswordScreen(
                        email = email,
                        onBackClick = { navController.popBackStack() },
                        onResetSuccess = {
                            navController.navigate(SkillBuilderScreen.Login.route) {
                                popUpTo(SkillBuilderScreen.Login.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    "${SkillBuilderScreen.WebView.route}?url={url}&verifier={verifier}",
                    arguments = listOf(
                        navArgument("url") { type = NavType.StringType },
                        navArgument("verifier") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val url = backStackEntry.arguments?.getString("url") ?: return@composable
                    val verifier =
                        backStackEntry.arguments?.getString("verifier") ?: return@composable
                    WebViewScreen(
                        navController = navController,
                        viewModel = hiltViewModel<GoogleAuthViewModel>(),
                        url = url,
                        codeVerifier = verifier
                    )
                }

                composable(
                    route = SkillBuilderScreen.Home.route,
                    enterTransition = { fadeIn(animationSpec = tween(300)) },
                    exitTransition = {
                        if (targetState.destination.route == SkillBuilderScreen.Calendar.route ||
                            isDrillDownSlideDestination(targetState.destination.route) ||
                            isModalTaskSlideDestination(targetState.destination.route)
                        ) {
                            slideOutHorizontally(
                                targetOffsetX = { -it / 3 },
                                animationSpec = tween(300)
                            )
                        } else {
                            fadeOut(animationSpec = tween(150))
                        }
                    },
                    popEnterTransition = {
                        if (initialState.destination.route == SkillBuilderScreen.Calendar.route ||
                            isDrillDownSlideDestination(initialState.destination.route) ||
                            isModalTaskSlideDestination(initialState.destination.route)
                        ) {
                            slideInHorizontally(
                                initialOffsetX = { -it / 3 },
                                animationSpec = tween(300)
                            )
                        } else {
                            fadeIn(animationSpec = tween(150))
                        }
                    }
                ) {
                    // Lấy HomeViewModel để xử lý logic xóa
                    val homeViewModel: HomeViewModel = hiltViewModel()
                    HomeScreen(
                        onCalendarClick = { navController.navigate(SkillBuilderScreen.Calendar.route) },
                        onLibraryClick = { navController.navigate(SkillBuilderScreen.CourseLibrary.route) },
                        onProfileClick = { navController.navigate(SkillBuilderScreen.Profile.route) },
                        onSettingsClick = { navController.navigate(SkillBuilderScreen.Settings.route) },
                        onSeeAllClick = { navController.navigate(SkillBuilderScreen.CourseLibrary.route) },
                        onCreateGoalClick = { navController.navigate(SkillBuilderScreen.SkillInitialization.route) },
                        onCourseClick = { goal ->
                            navController.navigate("learning_plan/${goal.id}?isNewlyCreated=false&showConfirmButton=false")
                        },
                        onLogoutClick = {
                            loginViewModel.logout()
                            // Chuyển về GetStarted sau khi logout và xóa hết backstack
                            navController.navigate(SkillBuilderScreen.GetStarted.route) {
                                popUpTo(0) {
                                    inclusive = true
                                }
                            }
                        },
                        // Truyền hàm xóa từ ViewModel vào HomeScreen
                        // HomeScreen sẽ truyền tiếp vào SkillSummaryCard
                        onDeleteCourse = { goalSummary -> homeViewModel.deleteGoal(goalSummary.id) },
                        viewModel = homeViewModel
                    )
                }

                composable(
                    route = SkillBuilderScreen.SkillInitialization.route,
                    enterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = tween(300)
                        )
                    },
                    popExitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = tween(300)
                        )
                    }) {
                    GoalInitiationScreen(
                        onBackClick = { navController.popBackStack() },
                        onGoalCreated = { goal, isNewlyCreated ->
                            createdGoalState.value = goal
                            navController.navigate("learning_plan/${goal.id}?isNewlyCreated=$isNewlyCreated&showConfirmButton=true") {
                                popUpTo(SkillBuilderScreen.SkillInitialization.route) {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }
                composable(SkillBuilderScreen.Roadmap.route) {
                    val goal = createdGoalState.value ?: return@composable
                    LearningPlanScreen(
                        goal = goal,
                        goalId = goal.id,
                        onBackClick = {
                            // Go back to home or library after seeing the new plan
                            navController.navigate(SkillBuilderScreen.Home.route) {
                                popUpTo(SkillBuilderScreen.Home.route) { inclusive = true }
                            }
                        },
                        onUnitClick = { unitId, unitName ->
                            val encodedUnitId = URLEncoder.encode(unitId, "UTF-8")
                            val encodedUnitName = URLEncoder.encode(unitName, "UTF-8")
                            navController.navigate("unit_screen/$encodedUnitId/$encodedUnitName?allUnitIds=&goalId=")
                        },
                        // Thêm hành động cho nút xác nhận
                        onConfirmClick = {
                            navController.navigate(SkillBuilderScreen.Home.route) {
                                popUpTo(SkillBuilderScreen.Home.route) { inclusive = true }
                            }
                        },
                        onRegenerateClick = { /* Do nothing here, handled in LearningPlan composable */ }
                    )
                }
                composable(
                    route = SkillBuilderScreen.CourseLibrary.route,
                    enterTransition = { fadeIn(animationSpec = tween(300)) },
                    exitTransition = {
                        if (isDrillDownSlideDestination(targetState.destination.route) ||
                            isModalTaskSlideDestination(targetState.destination.route)
                        ) {
                            slideOutHorizontally(
                                targetOffsetX = { -it / 3 },
                                animationSpec = tween(300)
                            )
                        } else {
                            fadeOut(animationSpec = tween(300))
                        }
                    },
                    popEnterTransition = {
                        if (isDrillDownSlideDestination(initialState.destination.route) ||
                            isModalTaskSlideDestination(initialState.destination.route)
                        ) {
                            slideInHorizontally(
                                initialOffsetX = { -it / 3 },
                                animationSpec = tween(300)
                            )
                        } else {
                            fadeIn(animationSpec = tween(300))
                        }
                    },
                    popExitTransition = { fadeOut(animationSpec = tween(300)) },
                ) {
                    // Lấy CourseLibraryViewModel để xử lý logic xóa
                    val courseLibraryViewModel: CourseLibraryViewModel = hiltViewModel()
                    LibraryScreen(
                        onHomeClick = { navController.navigate(SkillBuilderScreen.Home.route) },
                        onProfileClick = { navController.navigate(SkillBuilderScreen.Profile.route) },
                        onLogoutClick = {
                            loginViewModel.logout()
                            navController.navigate(SkillBuilderScreen.GetStarted.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onCourseClick = { goal ->
                            navController.navigate("learning_plan/${goal.id}?isNewlyCreated=false&showConfirmButton=false")
                        },
                        onCreateGoalClick = { navController.navigate(SkillBuilderScreen.SkillInitialization.route) },
                        onSettingsClick = { navController.navigate(SkillBuilderScreen.Settings.route) },
                        onStartCourse = { goal -> navController.navigate("learning_plan/${goal.id}") },
                        onDeleteCourse = { goalSummary ->
                            courseLibraryViewModel.deleteGoal(
                                goalSummary.id
                            )
                        },
                        viewModel = courseLibraryViewModel
                    )
                }
                composable(
                    route = SkillBuilderScreen.Profile.route,
                    enterTransition = { fadeIn(animationSpec = tween(300)) },
                    exitTransition = { fadeOut(animationSpec = tween(300)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(300)) },
                    popExitTransition = { fadeOut(animationSpec = tween(300)) }
                ) {
                    ProfileScreen(
                        onHomeClick = { navController.navigate(SkillBuilderScreen.Home.route) },
                        onLibraryClick = { navController.navigate(SkillBuilderScreen.CourseLibrary.route) },
                        onSettingsClick = { navController.navigate(SkillBuilderScreen.Settings.route) },
                        onLogoutClick = {
                            loginViewModel.logout()
                            navController.navigate(SkillBuilderScreen.GetStarted.route) {
                                popUpTo(0) {
                                    inclusive = true
                                }
                            }
                        }
                    )
                }
                composable(
                    route = SkillBuilderScreen.Settings.route,
                    exitTransition = {
                        if (targetState.destination.route == SkillBuilderScreen.Profile.route) {
                            fadeOut(animationSpec = tween(300))
                        } else {
                            // Mặc định không có animation khi đi đến các màn hình khác
                            null
                        }
                    },
                    popEnterTransition = {
                        if (initialState.destination.route == SkillBuilderScreen.Profile.route) {
                            fadeIn(animationSpec = tween(300))
                        } else {
                            null
                        }
                    }
                ) {
                    SettingsScreen(
                        onHomeClick = { navController.navigate(SkillBuilderScreen.Home.route) },
                        onLibraryClick = { navController.navigate(SkillBuilderScreen.CourseLibrary.route) },
                        onProfileClick = { navController.navigate(SkillBuilderScreen.Profile.route) },
                        onLogoutClick = {
                            loginViewModel.logout()
                            navController.navigate(SkillBuilderScreen.Login.route) {
                                popUpTo(SkillBuilderScreen.Login.route) { inclusive = true }
                            }
                        },
                        onDeleteAccountClick = {
                            // TODO: Xử lý xóa tài khoản
                            navController.navigate(SkillBuilderScreen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onReportBugClick = { /* TODO: Xử lý báo cáo lỗi */ },
                        onSendFeedbackClick = { navController.navigate("feedback") },
                        onRestartApp = onRestartApp
                    )
                }
                composable(
                    route = SkillBuilderScreen.Calendar.route,
                    enterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { it }, // Trượt vào từ bên phải màn hình
                            animationSpec = tween(300)
                        )
                    },
                    exitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { -it / 3 }, // Trượt ra 1/3 màn hình sang trái
                            animationSpec = tween(300)
                        )
                    },
                    popEnterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { -it / 3 }, // Trượt vào lại từ bên trái
                            animationSpec = tween(300)
                        )
                    },
                    popExitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { it }, // Trượt ra khỏi màn hình về bên phải
                            animationSpec = tween(300)
                        )
                    }
                ) {
                    CalendarScreen(
                        onBackClick = { navController.popBackStack() },
                        onUnitClick = { unitId, unitName, allUnitIds, allUnitNames ->
                            val encodedUnitId = URLEncoder.encode(unitId, "UTF-8")
                            val encodedUnitName = URLEncoder.encode(unitName, "UTF-8")
                            val encodedAllUnitIds = URLEncoder.encode(allUnitIds.joinToString(","), "UTF-8")
                            val encodedAllUnitNames = URLEncoder.encode(allUnitNames.joinToString(","), "UTF-8")
                            navController.navigate("unit_screen/$encodedUnitId/$encodedUnitName?allUnitIds=$encodedAllUnitIds&allUnitNames=$encodedAllUnitNames&goalId=")
                        },
                    )
                }
                composable(
                    "goal_detail/{goalId}",
                    arguments = listOf(navArgument("goalId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val goalId = backStackEntry.arguments?.getString("goalId") ?: return@composable
                    val selectedGoal =
                        navController.previousBackStackEntry?.savedStateHandle?.get<Goal>("selectedGoal")
                            ?: return@composable

                    OutlineScreen(
                        skills = selectedGoal.skills,
                        onUnitClick = { unitId, unitName ->
                            val encodedUnitId = URLEncoder.encode(unitId, "UTF-8")
                            val encodedUnitName = URLEncoder.encode(unitName, "UTF-8")
                            navController.navigate("unit_screen/$encodedUnitId/$encodedUnitName")
                        }
                    )
                }
                composable(
                    "unit_screen/{unitId}/{unitName}?allUnitIds={allUnitIds}&allUnitNames={allUnitNames}&goalId={goalId}",
                    arguments = listOf(
                        navArgument("unitId") { type = NavType.StringType },
                        navArgument("unitName") { type = NavType.StringType },
                        navArgument("allUnitIds") { type = NavType.StringType; defaultValue = "" },
                        navArgument("allUnitNames") {
                            type = NavType.StringType; defaultValue = ""
                        },
                        navArgument("goalId") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    ),
                    enterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = tween(300)
                        )
                    },
                    popExitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = tween(300)
                        )
                    },
                ) { backStackEntry ->
                    val unitId = backStackEntry.arguments?.getString("unitId")?.let {
                        URLDecoder.decode(it, "UTF-8")
                    } ?: ""
                    val unitName = backStackEntry.arguments?.getString("unitName")?.let {
                        URLDecoder.decode(it, "UTF-8")
                    } ?: ""
                    val allUnitIds = backStackEntry.arguments?.getString("allUnitIds")?.let {
                        if (it.isNotEmpty()) {
                            URLDecoder.decode(it, "UTF-8").split(",")
                        } else {
                            emptyList()
                        }
                    } ?: emptyList()
                    val allUnitNames = backStackEntry.arguments?.getString("allUnitNames")?.let {
                        if (it.isNotEmpty()) {
                            URLDecoder.decode(it, "UTF-8").split(",")
                        } else {
                            emptyList()
                        }
                    } ?: emptyList()
                    val goalId = backStackEntry.arguments?.getString("goalId") ?: ""
                    // Get all unit IDs from the goal

                    UnitScreen(
                        unitId = unitId,
                        unitName = unitName,
                        unitIndex = allUnitIds.indexOf(unitId),
                        allUnitIds = allUnitIds,
                        allUnitNames = allUnitNames,
                        goalId = goalId,
                        onBack = {
                            // Navigate back to LearningPlan and clear the back stack
                            if (goalId.isNotEmpty()) {
                                // Navigate back to LearningPlan if we came from a goal context
                                navController.navigate("learning_plan/$goalId?isNewlyCreated=false&showConfirmButton=false") {
                                    popUpTo("learning_plan/$goalId") {
                                        inclusive = true
                                    }
                                }
                            } else {
                                // Navigate back to CalendarScreen if we came from calendar
                                navController.popBackStack(SkillBuilderScreen.Calendar.route, false)
                            }
                        },
                        onFlashcardClick = {
                            val encodedUnitId = URLEncoder.encode(unitId, "UTF-8")
                            val encodedUnitName = URLEncoder.encode(unitName, "UTF-8")
                            navController.navigate("flashcard_screen/$encodedUnitId/$encodedUnitName")
                        },
                        onQAClick = {
                            val encodedUnitId = URLEncoder.encode(unitId, "UTF-8")
                            val encodedUnitName = URLEncoder.encode(unitName, "UTF-8")
                            val encodedUnitIndex =
                                URLEncoder.encode(allUnitIds.indexOf(unitId).toString(), "UTF-8")
                            val encodedAllUnitIds =
                                URLEncoder.encode(allUnitIds.joinToString(","), "UTF-8")
                            val encodedAllUnitNames =
                                URLEncoder.encode(allUnitNames.joinToString(","), "UTF-8")
                            val encodedGoalId = URLEncoder.encode(goalId, "UTF-8")
                            navController.navigate(
                                "qna_screen/${encodedUnitId}/${encodedUnitName}?unitIndex=$encodedUnitIndex&allUnitIds=${encodedAllUnitIds}&allUnitNames=${encodedAllUnitNames}&goalId=${encodedGoalId}"
                            )
                        },
                    )
                }

                composable(
                    "flashcard_screen/{unitId}/{unitName}",
                    arguments = listOf(
                        navArgument("unitId") {
                            type = NavType.StringType
                            nullable = true
                        },
                        navArgument("unitName") {
                            type = NavType.StringType
                            nullable = true
                        }
                    )
                ) { backStackEntry ->
                    val unitId = backStackEntry.arguments?.getString("unitId")?.let {
                        URLDecoder.decode(it, "UTF-8")
                    } ?: ""
                    val unitName = backStackEntry.arguments?.getString("unitName")?.let {
                        URLDecoder.decode(it, "UTF-8")
                    } ?: ""
                    FlashcardScreen(
                        unitId = unitId,
                        unitName = unitName,
                        onBackClick = { navController.popBackStack() },
                    )
                }
                composable(
                    "qna_screen/{unitId}/{unitName}?unitIndex={unitIndex}&allUnitIds={allUnitIds}&allUnitNames={allUnitNames}&goalId={goalId}",
                    arguments = listOf(
                        navArgument("unitId") { type = NavType.StringType },
                        navArgument("unitName") { type = NavType.StringType },
                        navArgument("unitIndex") { type = NavType.IntType },
                        navArgument("allUnitIds") { type = NavType.StringType },
                        navArgument("allUnitNames") { type = NavType.StringType },
                        navArgument("goalId") { type = NavType.StringType }
                    ),
                ) { backStackEntry ->
                    val unitId = backStackEntry.arguments?.getString("unitId")?.let {
                        URLDecoder.decode(it, "UTF-8")
                    } ?: ""
                    val unitName = backStackEntry.arguments?.getString("unitName")?.let {
                        URLDecoder.decode(it, "UTF-8")
                    } ?: ""
                    val unitIndex = backStackEntry.arguments?.getInt("unitIndex") ?: 0
                    val allUnitIds = backStackEntry.arguments?.getString("allUnitIds")?.let {
                        URLDecoder.decode(it, "UTF-8").split(",")
                    } ?: emptyList()
                    val allUnitNames = backStackEntry.arguments?.getString("allUnitNames")?.let {
                        URLDecoder.decode(it, "UTF-8").split(",")
                    } ?: emptyList()
                    val goalId = backStackEntry.arguments?.getString("goalId")?.let {
                        URLDecoder.decode(it, "UTF-8")
                    } ?: ""
                    QnAScreen(
                        unitId = unitId,
                        unitName = unitName,
                        unitIndex = unitIndex,
                        allUnitIds = allUnitIds,
                        allUnitNames = allUnitNames,
                        goalId = goalId,
                        onBackClick = { navController.popBackStack() },
                        onNextUnit = { nextUnitId, nextUnitName ->
                            // Navigate to next unit's UnitScreen instead of Q&A screen
                            val encodedNextUnitId = URLEncoder.encode(nextUnitId, "UTF-8")
                            val encodedNextUnitName = URLEncoder.encode(nextUnitName, "UTF-8")
                            val encodedGoalId = URLEncoder.encode(goalId, "UTF-8")
                            val encodedAllUnitIds =
                                URLEncoder.encode(allUnitIds.joinToString(","), "UTF-8")
                            val encodedAllUnitNames =
                                URLEncoder.encode(allUnitNames.joinToString(","), "UTF-8")

                            val route = "unit_screen/$encodedNextUnitId/$encodedNextUnitName" +
                                    "?allUnitIds=$encodedAllUnitIds" +
                                    "&allUnitNames=$encodedAllUnitNames" +
                                    "&goalId=$encodedGoalId"

                            navController.navigate(route) {
                                // 4. Tối ưu Back Stack: Xóa màn hình UnitScreen và QnAScreen cũ khỏi stack
                                // Điều này giúp khi bấm back từ Unit 2 sẽ quay về màn Learning Plan
                                // thay vì quay lại màn Q&A của Unit 1.
                                popUpTo(
                                    "unit_screen/${backStackEntry.arguments?.getString("unitId")}/${
                                        backStackEntry.arguments?.getString(
                                            "unitName"
                                        )
                                    }"
                                ) {
                                    inclusive = true
                                }
                            }
                        },
                        viewModel = hiltViewModel()
                    )
                }

                composable(
                    route = SkillBuilderScreen.LearningPlan.route,
                    arguments = listOf(
                        navArgument("goalId") { type = NavType.StringType },
                        navArgument("isNewlyCreated") {
                            type = NavType.BoolType; defaultValue = false
                        },
                        navArgument("showConfirmButton") {
                            type = NavType.BoolType; defaultValue = false
                        }
                    ),
                    enterTransition = {
                        // Kiểm tra xem ta đến từ đâu
                        if (initialState.destination.route == SkillBuilderScreen.Home.route ||
                            initialState.destination.route == SkillBuilderScreen.CourseLibrary.route
                        ) {
                            // Nếu đến từ Home hoặc Library, trượt vào từ phải
                            slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300))
                        } else {
                            // Nếu đến từ nơi khác (như GoalInitiation), chỉ cần mờ vào
                            fadeIn(animationSpec = tween(300))
                        }
                    },
                    exitTransition = {
                        if (isDrillDownSlideDestination(targetState.destination.route) ||
                            isModalTaskSlideDestination(targetState.destination.route)
                        ) {
                            slideOutHorizontally(
                                targetOffsetX = { -it / 3 },
                                animationSpec = tween(300)
                            )
                        } else {
                            fadeOut(animationSpec = tween(150))
                        }
                    },
                    popEnterTransition = {
                        if (isDrillDownSlideDestination(initialState.destination.route) ||
                            isModalTaskSlideDestination(initialState.destination.route)
                        ) {
                            slideInHorizontally(
                                initialOffsetX = { -it / 3 },
                                animationSpec = tween(300)
                            )
                        } else {
                            fadeIn(animationSpec = tween(150))
                        }
                    },
                    popExitTransition = {
                        // Kiểm tra xem ta sẽ quay về đâu
                        if (targetState.destination.route == SkillBuilderScreen.Home.route ||
                            targetState.destination.route == SkillBuilderScreen.CourseLibrary.route
                        ) {
                            // Nếu quay về Home hoặc Library, trượt ra về bên phải
                            slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300))
                        } else {
                            // Nếu quay về nơi khác, chỉ cần mờ đi
                            fadeOut(animationSpec = tween(300))
                        }
                    }
                ) { backStackEntry ->
                    val goalId = backStackEntry.arguments?.getString("goalId") ?: return@composable
                    val isNewlyCreated =
                        backStackEntry.arguments?.getBoolean("isNewlyCreated") == true
                    val showConfirmButton =
                        backStackEntry.arguments?.getBoolean("showConfirmButton") == true
                    val courseLibraryViewModel: CourseLibraryViewModel = hiltViewModel()

                    val goalDetailState by courseLibraryViewModel.goalDetailState.collectAsState()
                    val regenerationState by courseLibraryViewModel.regenerationState.collectAsState()


                    // Lắng nghe trạng thái regeneration
                    LaunchedEffect(regenerationState) {
                        if (regenerationState is RegenerationState.Success) {
                            navController.navigate(SkillBuilderScreen.SkillInitialization.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                            courseLibraryViewModel.resetRegenerationState() // Reset lại state
                        }
                    }

                    // Kích hoạt tải goal detail khi màn hình được mở lần đầu
                    LaunchedEffect(goalId) {
                        courseLibraryViewModel.loadGoalDetail(goalId)
                    }

                    // Xử lý các trạng thái
                    when {
                        // Ưu tiên hiển thị loading cho việc tạo lại
                        regenerationState is RegenerationState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(modifier = Modifier.size(64.dp))
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        "Đang xóa kế hoạch...",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                        // Hiển thị màn hình chính
                        else -> {
                            when (val state = goalDetailState) {
                                is GoalDetailState.Loading -> {
                                    Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                                        SkeletonOutlineScreen()
                                    }
                                }

                                is GoalDetailState.Error -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "Lỗi: ${state.message}",
                                                color = MaterialTheme.colorScheme.error
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Button(onClick = {
                                                courseLibraryViewModel.loadGoalDetail(
                                                    goalId
                                                )
                                            }) {
                                                Text("Thử lại")
                                            }
                                        }
                                    }
                                }

                                is GoalDetailState.Success -> {
                                    LearningPlanScreen(
                                        goal = state.goal,
                                        goalId = goalId,
                                        onBackClick = { navController.popBackStack() },
                                        onUnitClick = { unitId, unitName ->
                                            val allUnitIds =
                                                state.goal.skills.flatMap { it.units }.map { it.id }
                                            val allUnitNames =
                                                state.goal.skills.flatMap { it.units }
                                                    .map { it.name }
                                            val encodedUnitId = URLEncoder.encode(unitId, "UTF-8")
                                            val encodedUnitName =
                                                URLEncoder.encode(unitName, "UTF-8")
                                            val encodedAllUnitIds = URLEncoder.encode(
                                                allUnitIds.joinToString(","),
                                                "UTF-8"
                                            )
                                            val encodedAllUnitNames = URLEncoder.encode(
                                                allUnitNames.joinToString(","),
                                                "UTF-8"
                                            )
                                            val encodedGoalId = URLEncoder.encode(goalId, "UTF-8")
                                            navController.navigate("unit_screen/$encodedUnitId/$encodedUnitName?allUnitIds=$encodedAllUnitIds&allUnitNames=$encodedAllUnitNames&goalId=$encodedGoalId")
                                        },
                                        onConfirmClick = {
                                            navController.navigate(SkillBuilderScreen.Home.route) {
                                                popUpTo(SkillBuilderScreen.Home.route) {
                                                    inclusive = true
                                                }
                                            }
                                        },
                                        onRegenerateClick = {
                                            courseLibraryViewModel.deleteAndRegenerateGoal(goalId)
                                        },
                                        isNewlyCreated = isNewlyCreated,
                                        showConfirmButton = showConfirmButton
                                    )
                                }
                            }
                        }
                    }
                }

                composable(SkillBuilderScreen.Feedback.route) {
                    FeedbackScreen(navController = navController)
                }
            }
        }
    )
}