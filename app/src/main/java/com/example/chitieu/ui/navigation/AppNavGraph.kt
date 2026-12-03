package com.example.chitieu.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chitieu.data.local.entity.TransactionType
import com.example.chitieu.data.repository.GoogleSignInHelper
import com.example.chitieu.di.AppModule
import kotlinx.coroutines.launch
import com.example.chitieu.ui.budget.BudgetScreen
import com.example.chitieu.ui.budget.BudgetViewModel
import com.example.chitieu.ui.category.CategoryScreen
import com.example.chitieu.ui.category.CategoryViewModel
import com.example.chitieu.ui.home.HomeScreen
import com.example.chitieu.ui.home.HomeViewModel
import com.example.chitieu.ui.quickentry.QuickEntryPreview
import com.example.chitieu.ui.quickentry.QuickEntryViewModel
import com.example.chitieu.ui.report.ReportScreen
import com.example.chitieu.ui.report.ReportViewModel
import com.example.chitieu.ui.auth.LoginScreen
import com.example.chitieu.ui.auth.AuthViewModel
import com.example.chitieu.ui.auth.RegisterScreen
import com.example.chitieu.ui.settings.SettingsScreen
import com.example.chitieu.ui.settings.SettingsViewModel
import com.example.chitieu.ui.theme.ChitieuTheme
import com.example.chitieu.ui.theme.PrimaryColor
import com.example.chitieu.ui.transaction.AddEditTransactionDialog
import com.example.chitieu.ui.transaction.TransactionListScreen
import com.example.chitieu.ui.transaction.TransactionViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Trang chủ", Icons.Default.Home)
    object Transactions : Screen("transactions", "Giao dịch", Icons.AutoMirrored.Filled.ReceiptLong)
    object Budget : Screen("budget", "Ngân sách", Icons.Default.PieChart)
    object Report : Screen("report", "Báo cáo", Icons.Default.BarChart)
    object Settings : Screen("settings", "Cài đặt", Icons.Default.Settings)
}

@Composable
fun AppNavGraph() {
    val authViewModel: AuthViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val isDarkMode by settingsViewModel.darkModeEnabled.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val authError by authViewModel.errorMessage.collectAsState()
    var showRegister by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val user = currentUser

    LaunchedEffect(user?.id) {
        user?.id?.let { AppModule.dataRepository.ensureUserData(it) }
    }

    ChitieuTheme(darkTheme = isDarkMode) {
        if (user == null) {
            if (showRegister) {
                RegisterScreen(
                    errorMessage = authError,
                    onRegister = { name, email, password -> authViewModel.register(name, email, password) },
                    onNavigateToLogin = {
                        authViewModel.clearError()
                        showRegister = false
                    }
                )
            } else {
                LoginScreen(
                    errorMessage = authError,
                    onLogin = { email, password -> authViewModel.login(email, password) },
                    onGoogleLogin = {
                        scope.launch {
                            authViewModel.loginWithGoogle(GoogleSignInHelper.getIdToken(context))
                        }
                    },
                    onNavigateToRegister = {
                        authViewModel.clearError()
                        showRegister = true
                    }
                )
            }
        } else {
            MainAppShell(
                userId = user.id,
                userName = user.fullName,
                userEmail = user.email,
                settingsViewModel = settingsViewModel,
                onLogout = {
                    authViewModel.logout()
                    showRegister = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(
    userId: String,
    userName: String,
    userEmail: String,
    settingsViewModel: SettingsViewModel,
    onLogout: () -> Unit
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var showCategories by remember { mutableStateOf(false) }

    val homeViewModel: HomeViewModel = viewModel(key = "home_$userId")
    val transactionViewModel: TransactionViewModel = viewModel(key = "transaction_$userId")
    val categoryViewModel: CategoryViewModel = viewModel(key = "category_$userId")
    val budgetViewModel: BudgetViewModel = viewModel(key = "budget_$userId")
    val reportViewModel: ReportViewModel = viewModel(key = "report_$userId")
    val quickEntryViewModel: QuickEntryViewModel = viewModel(key = "quickEntry_$userId")
    var quickDraft by remember { mutableStateOf<QuickEntryPreview?>(null) }

    val categories by transactionViewModel.categories.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var addDialogType by remember { mutableStateOf(TransactionType.EXPENSE) }

    BackHandler(enabled = showCategories || currentScreen != Screen.Home) {
        if (showCategories) showCategories = false else currentScreen = Screen.Home
    }

    if (showAddDialog) {
        AddEditTransactionDialog(
            initialType = addDialogType,
            prefill = quickDraft?.let { quickEntryViewModel.toDraft(it) },
            categories = categories,
            onDismiss = {
                showAddDialog = false
                quickDraft = null
            },
            onSave = { title, amount, type, categoryId, categoryName, dateMillis, note ->
                transactionViewModel.addTransaction(
                    title, amount, type, categoryId, categoryName, dateMillis, note
                )
                quickDraft?.let { quickEntryViewModel.onFormSaved(it, categoryId) }
            }
        )
    }

    val screens = listOf(
        Screen.Home,
        Screen.Transactions,
        Screen.Budget,
        Screen.Report,
        Screen.Settings
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (showCategories) "Quản lý danh mục" else currentScreen.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    if (showCategories) {
                        IconButton(onClick = { showCategories = false }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Quay lại"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                screens.forEach { screen ->
                    val selected = currentScreen.route == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            showCategories = false
                            currentScreen = screen
                        },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryColor,
                            selectedTextColor = PrimaryColor,
                            indicatorColor = PrimaryColor.copy(alpha = 0.12f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (!showCategories && (currentScreen == Screen.Home || currentScreen == Screen.Transactions)) {
                ExtendedFloatingActionButton(
                    onClick = {
                        addDialogType = TransactionType.EXPENSE
                        showAddDialog = true
                    },
                    containerColor = PrimaryColor,
                    contentColor = Color.White,
                    icon = { Icon(imageVector = Icons.Default.Add, contentDescription = null) },
                    text = { Text("Thêm giao dịch", fontWeight = FontWeight.SemiBold) }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (showCategories) {
                CategoryScreen(viewModel = categoryViewModel)
            } else {
                when (currentScreen) {
                    Screen.Home -> HomeScreen(
                        onNavigateToTransactions = { currentScreen = Screen.Transactions },
                        onNavigateToBudget = { currentScreen = Screen.Budget },
                        onNavigateToReport = { currentScreen = Screen.Report },
                        onOpenAddTransaction = { type ->
                            addDialogType = type
                            showAddDialog = true
                        },
                        quickEntryViewModel = quickEntryViewModel,
                        onEditQuickEntry = { preview ->
                            quickDraft = preview
                            addDialogType = preview.type
                            showAddDialog = true
                        },
                        viewModel = homeViewModel
                    )
                    Screen.Transactions -> TransactionListScreen(
                        viewModel = transactionViewModel,
                        onOpenAddTransaction = { type ->
                            addDialogType = type
                            showAddDialog = true
                        }
                    )
                    Screen.Budget -> BudgetScreen(viewModel = budgetViewModel)
                    Screen.Report -> ReportScreen(viewModel = reportViewModel)
                    Screen.Settings -> SettingsScreen(
                        viewModel = settingsViewModel,
                        userName = userName,
                        userEmail = userEmail,
                        onOpenCategories = { showCategories = true },
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
