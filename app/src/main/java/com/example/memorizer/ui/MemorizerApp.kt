package com.example.memorizer.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import com.example.memorizer.ui.theme.NavBg
import com.example.memorizer.ui.theme.TextMain
import com.example.memorizer.ui.theme.TextMuted
import androidx.compose.ui.platform.LocalContext
import com.example.memorizer.reminder.ReminderScheduler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.memorizer.ui.screens.AdminAchievementsScreen
import com.example.memorizer.ui.screens.AdminCardTypesScreen
import com.example.memorizer.ui.screens.AdminHomeScreen
import com.example.memorizer.ui.screens.AdminRemindersScreen
import com.example.memorizer.ui.screens.AdminReportsScreen
import com.example.memorizer.ui.screens.AdminSystemDecksScreen
import com.example.memorizer.ui.screens.AdminUsersScreen
import com.example.memorizer.ui.viewmodel.AdminViewModel
import com.example.memorizer.ui.screens.DeckDetailsScreen
import com.example.memorizer.ui.screens.DecksScreen
import com.example.memorizer.ui.screens.FavoritesScreen
import com.example.memorizer.ui.screens.HomeScreen
import com.example.memorizer.ui.screens.LoginScreen
import com.example.memorizer.ui.screens.ProfileScreen
import com.example.memorizer.ui.screens.PublicDecksScreen
import com.example.memorizer.ui.screens.RegisterScreen
import com.example.memorizer.ui.screens.StatsScreen
import com.example.memorizer.ui.screens.StudyScreen
import com.example.memorizer.ui.viewmodel.AuthViewModel
import com.example.memorizer.ui.viewmodel.DeckViewModel
import com.example.memorizer.ui.viewmodel.CardViewModel
import com.example.memorizer.ui.viewmodel.ProfileViewModel
import com.example.memorizer.ui.viewmodel.StatsViewModel
import com.example.memorizer.ui.viewmodel.StudyViewModel

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val bottomDestinations = listOf(
    BottomDestination("home", "Главная", Icons.Default.Home),
    BottomDestination("decks", "Колоды", Icons.Default.CollectionsBookmark),
    BottomDestination("favorites", "Избранное", Icons.Default.Star),
    BottomDestination("stats", "Статистика", Icons.Default.BarChart),
    BottomDestination("profile", "Профиль", Icons.Default.Person)
)

@Composable
fun MemorizerApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val deckViewModel: DeckViewModel = viewModel()
    val cardViewModel: CardViewModel = viewModel()
    val studyViewModel: StudyViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val statsViewModel: StatsViewModel = viewModel()
    val adminViewModel: AdminViewModel = viewModel()
    val authState = authViewModel.state
    val context = LocalContext.current

    // Если сессия сохранилась с прошлого запуска, убеждаемся, что напоминание запланировано
    LaunchedEffect(authViewModel.startDestination) {
        if (authViewModel.startDestination == "home") {
            ReminderScheduler.ensureScheduled(context)
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomDestinations.map { it.route }

    LaunchedEffect(authState.loginSuccess) {
        if (authState.loginSuccess) {
            ReminderScheduler.ensureScheduled(context)
            navController.navigate("home") {
                popUpTo("login") { inclusive = true }
            }
            authViewModel.clearState()
        }
    }

    LaunchedEffect(authState.registrationSuccess) {
        if (authState.registrationSuccess) {
            navController.navigate("login") {
                popUpTo("register") { inclusive = true }
            }
            authViewModel.clearState()
        }
    }

    // Пока проверяем сохранённую сессию, показываем индикатор загрузки
    val startDestination = authViewModel.startDestination
    if (startDestination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = TextMain,
        topBar = { OfflineBanner() },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = NavBg,
                    contentColor = TextMuted,
                    tonalElevation = 0.dp
                ) {
                    bottomDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(
                                        navController.graph.findStartDestination().id
                                    ) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            // Подпись только у выбранной вкладки: пять пунктов иначе не помещаются
                            alwaysShowLabel = false,
                            label = {
                                Text(
                                    destination.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                indicatorColor = Color(0x477C3AED),
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("login") {
                LoginScreen(
                    isLoading = authState.isLoading,
                    message = authState.message,
                    onLogin = { username, password ->
                        authViewModel.login(username, password)
                    },
                    onOpenRegister = {
                        authViewModel.clearState()
                        navController.navigate("register")
                    }
                )
            }

            composable("register") {
                RegisterScreen(
                    isLoading = authState.isLoading,
                    message = authState.message,
                    onRegister = { username, email, password, confirmPassword ->
                        authViewModel.register(
                            username,
                            email,
                            password,
                            confirmPassword
                        )
                    },
                    onBackToLogin = {
                        authViewModel.clearState()
                        navController.popBackStack()
                    }
                )
            }

            composable("home") {
                HomeScreen(
                    profileViewModel = profileViewModel,
                    studyViewModel = studyViewModel,
                    deckViewModel = deckViewModel,
                    onStartStudy = { navController.navigate("study") },
                    onOpenDeck = { deckId -> navController.navigate("deck/$deckId") },
                    onOpenDecks = {
                        navController.navigate("decks") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            // Повторение карточек из всех колод
            composable("study") {
                StudyScreen(
                    deckName = "Повторение",
                    deckId = null,
                    viewModel = studyViewModel,
                    onFinish = { navController.popBackStack() }
                )
            }

            composable("decks") {
                DecksScreen(
                    viewModel = deckViewModel,
                    onOpenDeck = { deckId ->
                        navController.navigate("deck/$deckId")
                    },
                    onOpenPublic = { navController.navigate("public-decks") },
                    isAdmin = authViewModel.isAdmin
                )
            }

            composable("public-decks") {
                PublicDecksScreen(
                    viewModel = deckViewModel,
                    onOpenDeck = { deckId ->
                        navController.navigate("deck/$deckId")
                    }
                )
            }

            composable("deck/{deckId}") { entry ->
                val deckId = entry.arguments
                    ?.getString("deckId")
                    ?.toLongOrNull()

                if (deckId != null) {
                    DeckDetailsScreen(
                        deckId = deckId,
                        viewModel = cardViewModel,
                        deckViewModel = deckViewModel,
                        isAdmin = authViewModel.isAdmin,
                        studyViewModel = studyViewModel,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }

            composable("favorites") {
                FavoritesScreen(viewModel = cardViewModel)
            }

            // Панель администратора: сервер пропускает запросы только с ролью ADMIN
            composable("admin") {
                AdminHomeScreen(onOpen = { route -> navController.navigate(route) })
            }

            composable("admin/users") {
                AdminUsersScreen(
                    viewModel = adminViewModel,
                    currentUsername = authViewModel.currentUsername
                )
            }

            composable("admin/card-types") {
                AdminCardTypesScreen(viewModel = adminViewModel)
            }

            composable("admin/achievements") {
                AdminAchievementsScreen(viewModel = adminViewModel)
            }

            composable("admin/system-decks") {
                AdminSystemDecksScreen(
                    viewModel = deckViewModel,
                    onOpenDeck = { deckId -> navController.navigate("deck/$deckId") }
                )
            }

            composable("admin/reports") {
                AdminReportsScreen(viewModel = adminViewModel)
            }

            composable("admin/reminders") {
                AdminRemindersScreen(viewModel = adminViewModel)
            }

            composable("stats") {
                StatsScreen(viewModel = statsViewModel)
            }

            composable("profile") {
                ProfileScreen(
                    viewModel = profileViewModel,
                    isAdmin = authViewModel.isAdmin,
                    onOpenAdmin = { navController.navigate("admin") },
                    onLogout = {
                        authViewModel.logout {
                            profileViewModel.reset()
                            statsViewModel.reset()
                            adminViewModel.reset()
                            navController.navigate("login") {
                                popUpTo(navController.graph.id) {
                                    inclusive = true
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}
