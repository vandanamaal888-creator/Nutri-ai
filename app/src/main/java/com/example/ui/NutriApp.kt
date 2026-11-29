package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DataStreamState
import com.example.ui.localization.LocalNutriStrings
import com.example.ui.localization.ProvideNutriStrings
import com.example.ui.screens.AllergyConfigScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatAssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FoodScannerScreen
import com.example.ui.screens.MealPlannerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecipeAndFoodScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WaterTrackerScreen
import com.example.ui.screens.WeeklyChartScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.NutriAITheme
import com.example.viewmodel.NutriViewModel
import com.example.viewmodel.NutriViewModelFactory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class UnauthDestination {
    SPLASH, WELCOME, AUTH
}

private enum class MainTab {
    DASHBOARD, MEAL_PLANNER, FOOD_SCANNER, RECIPES, AI_CHAT
}

private enum class SubScreen {
    NONE, WEEKLY_CHART, WATER_TRACKER, ALLERGY_CONFIG, PROFILE, SETTINGS
}

private data class NavItemSpec(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun NutriApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var unauthDestination by rememberSaveable { mutableStateOf(UnauthDestination.SPLASH) }
    var preAuthLanguage by rememberSaveable { mutableStateOf("en") }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            currentUser = user
            if (user == null && unauthDestination == UnauthDestination.SPLASH) {
                // Splash handles transition cleanly
            } else if (user == null) {
                unauthDestination = UnauthDestination.WELCOME
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null || unauthDestination == UnauthDestination.SPLASH) {
        NutriAITheme(isHindi = preAuthLanguage == "hi") {
            ProvideNutriStrings(languageCode = preAuthLanguage) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when (unauthDestination) {
                        UnauthDestination.SPLASH -> SplashScreen(
                            onAuthenticated = {
                                currentUser = Firebase.auth.currentUser
                                unauthDestination = UnauthDestination.WELCOME
                            },
                            onNeedsWelcome = {
                                unauthDestination = UnauthDestination.WELCOME
                            }
                        )
                        UnauthDestination.WELCOME -> WelcomeScreen(
                            currentLanguage = preAuthLanguage,
                            onSelectLanguage = { preAuthLanguage = it },
                            onContinueToAuth = { unauthDestination = UnauthDestination.AUTH }
                        )
                        UnauthDestination.AUTH -> AuthScreen(
                            currentLanguage = preAuthLanguage,
                            onSelectLanguage = { preAuthLanguage = it },
                            onBackToWelcome = { unauthDestination = UnauthDestination.WELCOME },
                            onAuthSuccess = {
                                currentUser = Firebase.auth.currentUser
                            }
                        )
                    }
                }
            }
        }
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            AuthenticatedNutriShell(
                uid = uid,
                fallbackLanguage = preAuthLanguage,
                onSignedOut = {
                    currentUser = null
                    unauthDestination = UnauthDestination.WELCOME
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedNutriShell(
    uid: String,
    fallbackLanguage: String,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember(context) { NutriViewModelFactory(context.applicationContext) }
    val vm: NutriViewModel = viewModel(key = uid, factory = factory)

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val mealPlansState by vm.mealPlansState.collectAsStateWithLifecycle()
    val weeklyChartsState by vm.weeklyChartsState.collectAsStateWithLifecycle()
    val waterLogsState by vm.waterLogsState.collectAsStateWithLifecycle()
    val foodScansState by vm.foodScansState.collectAsStateWithLifecycle()
    val savedRecipesState by vm.savedRecipesState.collectAsStateWithLifecycle()
    val chatMessagesState by vm.chatMessagesState.collectAsStateWithLifecycle()

    val mealPlanGenState by vm.mealPlanGenState.collectAsStateWithLifecycle()
    val weeklyChartGenState by vm.weeklyChartGenState.collectAsStateWithLifecycle()
    val foodScanGenState by vm.foodScanGenState.collectAsStateWithLifecycle()
    val recipeGenState by vm.recipeGenState.collectAsStateWithLifecycle()
    val chatStreamState by vm.chatStreamState.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()

    val loadedProfile = (profileState as? DataStreamState.Success)?.data
    val effectiveProfile = loadedProfile ?: vm.currentProfileOrDefault(fallbackLanguage)
    val activeLanguage = effectiveProfile.language

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.DASHBOARD) }
    var activeSubScreen by rememberSaveable { mutableStateOf(SubScreen.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusBanner()
        }
    }

    NutriAITheme(isHindi = activeLanguage == "hi") {
        ProvideNutriStrings(languageCode = activeLanguage) {
            val strings = LocalNutriStrings.current

            if (profileState is DataStreamState.Loading) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                return@ProvideNutriStrings
            }

            // First-time onboarding Profile setup when user has not completed profile yet
            val needsOnboarding = loadedProfile == null || !loadedProfile.onboardingCompleted
            if (needsOnboarding) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        ProfileScreen(
                            initialProfile = effectiveProfile,
                            isOnboarding = true,
                            onBack = null,
                            onSaveProfile = { updated ->
                                vm.saveProfile(updated)
                            },
                            onLanguageQuickSwitch = { lang ->
                                vm.switchLanguage(lang)
                            }
                        )
                    }
                }
                return@ProvideNutriStrings
            }

            val navItems = listOf(
                NavItemSpec(MainTab.DASHBOARD, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
                NavItemSpec(MainTab.MEAL_PLANNER, strings.navPlanner, Icons.Filled.RestaurantMenu, Icons.Outlined.RestaurantMenu, "nav_planner"),
                NavItemSpec(MainTab.FOOD_SCANNER, strings.navScanner, Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt, "nav_scanner"),
                NavItemSpec(MainTab.RECIPES, strings.navRecipes, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_recipes"),
                NavItemSpec(MainTab.AI_CHAT, strings.navChat, Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chat")
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                val mainBody: @Composable (Modifier) -> Unit = { contentMod ->
                    Box(modifier = contentMod) {
                        when (activeSubScreen) {
                            SubScreen.WEEKLY_CHART -> WeeklyChartScreen(
                                profile = effectiveProfile,
                                weeklyChartsState = weeklyChartsState,
                                generationState = weeklyChartGenState,
                                onGenerateWeeklyChart = { note -> vm.generateWeeklyChart(note, activeLanguage) },
                                onBack = { activeSubScreen = SubScreen.NONE },
                                onOpenAllergyManager = { activeSubScreen = SubScreen.ALLERGY_CONFIG }
                            )
                            SubScreen.WATER_TRACKER -> WaterTrackerScreen(
                                profile = effectiveProfile,
                                todayDateKey = vm.todayDateKey(),
                                waterLogsState = waterLogsState,
                                onAdjustWater = { delta -> vm.adjustTodayWater(delta) },
                                onBack = { activeSubScreen = SubScreen.NONE }
                            )
                            SubScreen.ALLERGY_CONFIG -> AllergyConfigScreen(
                                profile = effectiveProfile,
                                savedAiRecipes = (savedRecipesState as? DataStreamState.Success)?.data.orEmpty(),
                                onSaveAllergies = { updatedAllergies ->
                                    vm.updateAllergies(updatedAllergies)
                                },
                                onBack = { activeSubScreen = SubScreen.NONE }
                            )
                            SubScreen.PROFILE -> ProfileScreen(
                                initialProfile = effectiveProfile,
                                isOnboarding = false,
                                onBack = { activeSubScreen = SubScreen.NONE },
                                onSaveProfile = { updated -> vm.saveProfile(updated) },
                                onLanguageQuickSwitch = { lang -> vm.switchLanguage(lang) }
                            )
                            SubScreen.SETTINGS -> SettingsScreen(
                                profile = effectiveProfile,
                                onBack = { activeSubScreen = SubScreen.NONE },
                                onOpenProfile = { activeSubScreen = SubScreen.PROFILE },
                                onOpenAllergyConfig = { activeSubScreen = SubScreen.ALLERGY_CONFIG },
                                onSelectLanguage = { lang -> vm.switchLanguage(lang) },
                                onUpdateWaterGoal = { goal -> vm.updateWaterGoal(goal) },
                                onSignedOut = onSignedOut
                            )
                            SubScreen.NONE -> {
                                when (selectedTab) {
                                    MainTab.DASHBOARD -> {
                                        val todayKey = vm.todayDateKey()
                                        val todayWater = (waterLogsState as? DataStreamState.Success)?.data
                                            ?.firstOrNull { it.dateKey == todayKey }
                                        val latestPlan = (mealPlansState as? DataStreamState.Success)?.data
                                            ?.firstOrNull {
                                                com.example.data.IndianFoodCatalog.mealPlanAllergenMatches(it, effectiveProfile.foodAllergies).isEmpty()
                                            }
                                        DashboardScreen(
                                            profile = effectiveProfile,
                                            todayWater = todayWater,
                                            latestMealPlan = latestPlan,
                                            onSelectLanguage = { lang -> vm.switchLanguage(lang) },
                                            onAddWaterGlass = { vm.adjustTodayWater(250L) },
                                            onOpenMealPlanner = { selectedTab = MainTab.MEAL_PLANNER },
                                            onOpenWeeklyChart = { activeSubScreen = SubScreen.WEEKLY_CHART },
                                            onOpenFoodScanner = { selectedTab = MainTab.FOOD_SCANNER },
                                            onOpenRecipes = { selectedTab = MainTab.RECIPES },
                                            onOpenWaterTracker = { activeSubScreen = SubScreen.WATER_TRACKER },
                                            onOpenChat = { selectedTab = MainTab.AI_CHAT },
                                            onOpenAllergyConfig = { activeSubScreen = SubScreen.ALLERGY_CONFIG },
                                            onOpenProfile = { activeSubScreen = SubScreen.PROFILE },
                                            onOpenSettings = { activeSubScreen = SubScreen.SETTINGS }
                                        )
                                    }
                                    MainTab.MEAL_PLANNER -> MealPlannerScreen(
                                        profile = effectiveProfile,
                                        savedPlansState = mealPlansState,
                                        savedRecipesState = savedRecipesState,
                                        generationState = mealPlanGenState,
                                        onGeneratePlan = { focus, note -> vm.generateDailyMealPlan(focus, note, activeLanguage) },
                                        onDeletePlan = { id -> vm.deleteMealPlan(id) },
                                        onOpenWeeklyChart = { activeSubScreen = SubScreen.WEEKLY_CHART },
                                        onOpenAllergyManager = { activeSubScreen = SubScreen.ALLERGY_CONFIG }
                                    )
                                    MainTab.FOOD_SCANNER -> FoodScannerScreen(
                                        profile = effectiveProfile,
                                        scanGenState = foodScanGenState,
                                        scanHistoryState = foodScansState,
                                        onAnalyzeBitmap = { bmp, note -> vm.analyzeFoodBitmap(bmp, note, activeLanguage) },
                                        onOpenAllergyManager = { activeSubScreen = SubScreen.ALLERGY_CONFIG }
                                    )
                                    MainTab.RECIPES -> RecipeAndFoodScreen(
                                        profile = effectiveProfile,
                                        savedRecipesState = savedRecipesState,
                                        recipeGenState = recipeGenState,
                                        onGenerateRecipe = { prompt, mealType ->
                                            vm.generateNutritiousRecipe(prompt, mealType, activeLanguage)
                                        },
                                        onDeleteRecipe = { id -> vm.deleteSavedRecipe(id) },
                                        onOpenAllergyManager = { activeSubScreen = SubScreen.ALLERGY_CONFIG }
                                    )
                                    MainTab.AI_CHAT -> ChatAssistantScreen(
                                        messagesState = chatMessagesState,
                                        streamState = chatStreamState,
                                        onSendMessage = { q -> vm.sendChatMessage(q, activeLanguage) },
                                        onClearChat = { vm.clearChatHistory() }
                                    )
                                }
                            }
                        }
                    }
                }

                if (useNavRail) {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(modifier = Modifier.fillMaxHeight()) {
                                navItems.forEach { item ->
                                    val isSelected = activeSubScreen == SubScreen.NONE && selectedTab == item.tab
                                    NavigationRailItem(
                                        selected = isSelected,
                                        onClick = {
                                            activeSubScreen = SubScreen.NONE
                                            selectedTab = item.tab
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                            mainBody(Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                } else {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (activeSubScreen == SubScreen.NONE) {
                                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                    navItems.forEach { item ->
                                        val isSelected = selectedTab == item.tab
                                        NavigationBarItem(
                                            selected = isSelected,
                                            onClick = { selectedTab = item.tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = { Text(item.label) },
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        mainBody(Modifier.fillMaxSize().padding(innerPadding))
                    }
                }
            }
        }
    }
}
