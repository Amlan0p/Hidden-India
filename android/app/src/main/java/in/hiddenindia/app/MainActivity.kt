package `in`.hiddenindia.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import `in`.hiddenindia.app.ui.components.AppBottomNavigation
import `in`.hiddenindia.app.ui.components.InteractiveCoverPager
import `in`.hiddenindia.app.ui.components.Screen
import `in`.hiddenindia.app.ui.screens.AskPlaceScreen
import `in`.hiddenindia.app.ui.screens.DestinationDetailScreen
import `in`.hiddenindia.app.ui.screens.EmergencySOSScreen
import `in`.hiddenindia.app.ui.screens.FavoritesScreen
import `in`.hiddenindia.app.ui.screens.HomeScreen
import `in`.hiddenindia.app.ui.screens.InteractiveMapScreen
import `in`.hiddenindia.app.ui.screens.ItineraryResultScreen
import `in`.hiddenindia.app.ui.screens.LoginScreen
import `in`.hiddenindia.app.ui.screens.OfflineVaultScreen
import `in`.hiddenindia.app.ui.screens.ProfileScreen
import `in`.hiddenindia.app.ui.screens.ResponsibleTourismScreen
import `in`.hiddenindia.app.ui.screens.SignupScreen
import `in`.hiddenindia.app.ui.screens.TranslatorScreen
import `in`.hiddenindia.app.ui.screens.TripPlannerScreen
import `in`.hiddenindia.app.ui.screens.WelcomeScreen
import `in`.hiddenindia.app.ui.theme.GlassAmbientBackground
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassGradientButton
import `in`.hiddenindia.app.ui.theme.HiddenIndiaTheme
import `in`.hiddenindia.app.ui.theme.ThemeController
import `in`.hiddenindia.app.ui.theme.glassTransitionBackdrop
import `in`.hiddenindia.app.ui.theme.rememberThemeController
import `in`.hiddenindia.app.ui.viewmodel.AuthState
import `in`.hiddenindia.app.ui.viewmodel.AuthViewModel
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val authViewModelHolder = androidx.lifecycle.ViewModelProvider(this).get(AuthViewModel::class.java)
        splashScreen.setKeepOnScreenCondition {
            authViewModelHolder.authState.value is AuthState.Loading
        }

        enableEdgeToEdge()
        enableHighRefreshRate()
        setContent {
            val themeController = rememberThemeController()
            val isDark = themeController.isDark

            HiddenIndiaTheme(darkTheme = isDark) {
                GlassAmbientBackground(isDark = isDark) {
                    LocationPermissionRequester()
                    StatusBarSeparatedContent(isDark = isDark) {
                        HiddenIndiaRoot(authViewModel = authViewModelHolder, themeController = themeController)
                    }
                }
            }
        }
    }

    /**
     * Unlocks 90Hz / 120Hz display refresh rates on devices that default apps to 60Hz.
     * Only considers modes with the exact same physical resolution as the active mode.
     */
    @Suppress("DEPRECATION")
    private fun enableHighRefreshRate() {
        runCatching {
            val currentDisplay = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                display
            } else {
                windowManager.defaultDisplay
            } ?: return
            val currentMode = currentDisplay.mode ?: return
            val bestMode = currentDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: return
            if (bestMode.refreshRate > currentMode.refreshRate + 0.5f) {
                val params = window.attributes
                params.preferredDisplayModeId = bestMode.modeId
                window.attributes = params
            }
        }
    }
}

/**
 * Reserves a solid strip behind the phone's status bar, with a divider under it,
 * so that no screen draws beneath the clock, battery and notification icons.
 */
@Composable
private fun StatusBarSeparatedContent(isDark: Boolean, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(if (isDark) Color.Black else Color.White)
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFD6DEF5)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                // Stops screens that already pad for the status bar from padding twice
                .consumeWindowInsets(WindowInsets.statusBars)
        ) {
            content()
        }
    }
}

@Composable
private fun LocationPermissionRequester() {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
}

@Composable
fun HiddenIndiaRoot(authViewModel: AuthViewModel, themeController: ThemeController) {
    val authState by authViewModel.authState.collectAsState()

    when (val state = authState) {
        is AuthState.Loading -> FullScreenLoading()
        is AuthState.SessionCheckFailed -> {
            SessionCheckErrorScreen(
                message = state.error.message,
                onRetry = { authViewModel.restoreSession() }
            )
        }
        is AuthState.Unauthenticated -> {
            AuthNavHost(authViewModel = authViewModel, themeController = themeController)
        }
        is AuthState.Authenticated -> {
            val mainViewModel: MainViewModel = viewModel()
            val navController = rememberNavController()
            AppNavigationHost(
                viewModel = mainViewModel,
                authViewModel = authViewModel,
                navController = navController,
                themeController = themeController
            )
        }
    }
}

@Composable
private fun FullScreenLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = GlassBlue)
    }
}

@Composable
private fun SessionCheckErrorScreen(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Couldn't reach Hidden India",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.padding(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.padding(14.dp))
            GlassGradientButton(text = "Retry", onClick = onRetry)
        }
    }
}

@Composable
fun AuthNavHost(authViewModel: AuthViewModel, themeController: ThemeController) {
    val navController = rememberNavController()
    val mainViewModel: MainViewModel = viewModel()
    NavHost(
        navController = navController,
        startDestination = "welcome",
        enterTransition = { fadeIn(tween(250)) },
        exitTransition = { fadeOut(tween(180)) }
    ) {
        composable("welcome") {
            WelcomeScreen(
                viewModel = mainViewModel,
                themeController = themeController,
                onLogin = { navController.navigate("login") },
                onSignup = { navController.navigate("signup") }
            )
        }
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                themeController = themeController,
                onBackToWelcome = { navController.popBackStack("welcome", inclusive = false) },
                onNavigateToSignup = { navController.navigate("signup") }
            )
        }
        composable("signup") {
            SignupScreen(
                authViewModel = authViewModel,
                themeController = themeController,
                onBackToWelcome = { navController.popBackStack("welcome", inclusive = false) },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun AppNavigationHost(
    viewModel: MainViewModel,
    authViewModel: AuthViewModel,
    navController: NavHostController,
    themeController: ThemeController
) {
    val mainTabRoutes = remember {
        listOf(
            Screen.Discover.route,
            Screen.TripPlanner.route,
            Screen.MapExplorer.route,
            Screen.Vault.route,
            Screen.Profile.route
        )
    }
    var activeTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var mapOfflineArg by rememberSaveable { mutableStateOf(false) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "main_tabs"
    val currentBase = currentRoute.substringBefore("?").substringBefore("/")
    val isOnMainTabs = currentBase == "main_tabs"
    val effectiveCurrentRoute = if (isOnMainTabs) mainTabRoutes[activeTabIndex] else currentRoute
    val selectedDestination by viewModel.selectedDestination.collectAsState()

    val isOfflineModeState by viewModel.isOfflineMode.collectAsState()
    val density = LocalDensity.current
    val isImeOpen = WindowInsets.ime.getBottom(density) > 0

    // Hide floating bottom dock inside full-focus Emergency SOS & AI Chat flows
    val hideBottomBar = isImeOpen || currentBase in setOf("emergency", "chat")

    fun navigateToTab(route: String, offline: Boolean = false) {
        val targetBase = route.substringBefore("?").substringBefore("/")
        val targetIdx = mainTabRoutes.indexOf(targetBase)
        if (targetIdx < 0) return
        if (targetBase == Screen.MapExplorer.route) {
            mapOfflineArg = offline
        }
        activeTabIndex = targetIdx
        if (!isOnMainTabs) {
            val popped = navController.popBackStack("main_tabs", inclusive = false)
            if (!popped) {
                val startId = navController.graph.findStartDestination().id
                navController.navigate("main_tabs") {
                    popUpTo(startId) { inclusive = true; saveState = false }
                    launchSingleTop = true
                }
            }
        }
    }

    fun navigateToUtility(route: String) {
        if (currentBase == route) return
        if (!navController.popBackStack(route, inclusive = false)) {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            AnimatedVisibility(
                visible = !hideBottomBar,
                enter = fadeIn(tween(200)) + slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 2 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { it / 2 }
            ) {
                AppBottomNavigation(
                    currentRoute = effectiveCurrentRoute,
                    onNavigate = { route -> navigateToTab(route) }
                )
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val padBottomForDock = false
        Box(modifier = Modifier.fillMaxSize()) {
            val tabSlideEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
            NavHost(
                navController = navController,
                startDestination = "main_tabs",
                modifier = Modifier.padding(bottom = if (hideBottomBar || !padBottomForDock) 0.dp else innerPadding.calculateBottomPadding()),
                enterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(durationMillis = 260, easing = tabSlideEase),
                        initialOffsetX = { fullWidth -> fullWidth }
                    )
                },
                exitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(durationMillis = 260, easing = tabSlideEase),
                        targetOffsetX = { fullWidth -> -(fullWidth * 0.26f).toInt().coerceAtLeast(1) }
                    ) + scaleOut(
                        targetScale = 0.94f,
                        animationSpec = tween(durationMillis = 260, easing = tabSlideEase)
                    ) + fadeOut(
                        targetAlpha = 0.42f,
                        animationSpec = tween(durationMillis = 240, easing = tabSlideEase)
                    )
                },
                popEnterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(durationMillis = 260, easing = tabSlideEase),
                        initialOffsetX = { fullWidth -> -(fullWidth * 0.26f).toInt().coerceAtLeast(1) }
                    ) + scaleIn(
                        initialScale = 0.94f,
                        animationSpec = tween(durationMillis = 260, easing = tabSlideEase)
                    ) + fadeIn(
                        initialAlpha = 0.42f,
                        animationSpec = tween(durationMillis = 240, easing = tabSlideEase)
                    )
                },
                popExitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(durationMillis = 260, easing = tabSlideEase),
                        targetOffsetX = { fullWidth -> fullWidth }
                    )
                }
            ) {
                composable("main_tabs") {
                    BackHandler(enabled = activeTabIndex != 0) {
                        activeTabIndex = 0
                    }
                    InteractiveCoverPager(
                        pageCount = mainTabRoutes.size,
                        selectedIndex = activeTabIndex,
                        onSelectIndex = { newIdx ->
                            if (newIdx == 2 && activeTabIndex != 2) {
                                mapOfflineArg = false
                            }
                            activeTabIndex = newIdx
                        },
                        enabled = true,
                        drawOpaqueBackdrop = true,
                        modifier = Modifier.fillMaxSize()
                    ) { pageIdx ->
                        when (pageIdx) {
                            0 -> HomeScreen(
                                viewModel = viewModel,
                                authViewModel = authViewModel,
                                themeController = themeController,
                                onDestinationClick = { destId ->
                                    viewModel.selectDestinationById(destId)
                                    navController.navigate("detail/$destId")
                                },
                                onOpenAiPlanner = {
                                    navigateToTab(Screen.TripPlanner.route)
                                },
                                onOpenAiChat = { navigateToUtility("chat") },
                                onOpenSos = { navigateToUtility("emergency") },
                                onOpenTranslator = { navigateToUtility("translator") }
                            )
                            1 -> TripPlannerScreen(
                                viewModel = viewModel,
                                preselectedDestination = selectedDestination,
                                onItineraryGenerated = {
                                    navController.navigate("itinerary_result")
                                },
                                onOpenDestination = { destId ->
                                    navController.navigate("detail/$destId")
                                }
                            )
                            2 -> InteractiveMapScreen(
                                viewModel = viewModel,
                                onDestinationSelected = { destId ->
                                    viewModel.selectDestinationById(destId)
                                    navController.navigate("detail/$destId?offline=$mapOfflineArg")
                                },
                                offlineOnly = mapOfflineArg
                            )
                            3 -> OfflineVaultScreen(
                                viewModel = viewModel,
                                onOpenDestination = { destId ->
                                    viewModel.selectDestinationById(destId)
                                    navController.navigate("detail/$destId?offline=$isOfflineModeState")
                                },
                                onOpenMap = {
                                    navigateToTab(Screen.MapExplorer.route, offline = isOfflineModeState)
                                },
                                onOpenTranslator = { navigateToUtility("translator") },
                                onOpenEmergency = { navigateToUtility("emergency") }
                            )
                            4 -> ProfileScreen(
                                viewModel = viewModel,
                                authViewModel = authViewModel,
                                themeController = themeController,
                                onOpenDestination = { destId ->
                                    viewModel.selectDestinationById(destId)
                                    navController.navigate("detail/$destId")
                                },
                                onOpenItinerary = {
                                    navController.navigate("itinerary_result")
                                },
                                onOpenVault = { navigateToTab(Screen.Vault.route) },
                                onOpenFavorites = { navigateToUtility(Screen.Favorites.route) },
                                onOpenTranslator = { navigateToUtility("translator") },
                                onOpenEmergency = { navigateToUtility("emergency") },
                                onOpenResponsibleTourism = { navigateToUtility("responsible_tourism") },
                                onLogout = { authViewModel.logout() },
                                onBack = { navigateToTab(Screen.Discover.route) }
                            )
                        }
                    }
                }

                composable(
                    route = "detail/{destinationId}?offline={offline}",
                    arguments = listOf(
                        navArgument("destinationId") { type = NavType.StringType },
                        navArgument("offline") { type = NavType.BoolType; defaultValue = false }
                    )
                ) { backStackEntry ->
                    val destId = backStackEntry.arguments?.getString("destinationId") ?: ""
                    val isOfflineOnly = backStackEntry.arguments?.getBoolean("offline") ?: false
                    val dest = viewModel.allDestinations.collectAsState().value.find { it.id == destId }
                        ?: selectedDestination

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassTransitionBackdrop(
                                isDark = themeController.isDark,
                                isActive = { transition.isRunning }
                            )
                    ) {
                        if (dest != null) {
                            DestinationDetailScreen(
                                destination = dest,
                                viewModel = viewModel,
                                authViewModel = authViewModel,
                                onBack = { navController.popBackStack() },
                                onPlanTrip = { destination ->
                                    viewModel.selectedDestination.value = destination
                                    navigateToTab(Screen.TripPlanner.route)
                                },
                                onAskAi = { destination ->
                                    viewModel.selectedDestination.value = destination
                                    navController.navigate("chat")
                                },
                                isOfflineOnly = isOfflineOnly
                            )
                        }
                    }
                }

                composable("itinerary_result") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassTransitionBackdrop(
                                isDark = themeController.isDark,
                                isActive = { transition.isRunning }
                            )
                    ) {
                        ItineraryResultScreen(
                            viewModel = viewModel,
                            authViewModel = authViewModel,
                            onBack = { navController.popBackStack() },
                            onViewDestination = { destId ->
                                viewModel.selectDestinationById(destId)
                                navController.navigate("detail/$destId")
                            },
                            onViewOnMap = { destinationId, markerId, lat, lng ->
                                viewModel.pendingMapFocus.value = MainViewModel.MapFocusRequest(
                                    destinationId = destinationId,
                                    markerId = markerId,
                                    lat = lat,
                                    lng = lng,
                                    section = "ALL"
                                )
                                navigateToTab(Screen.MapExplorer.route, offline = false)
                            }
                        )
                    }
                }

                composable(Screen.Favorites.route) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassTransitionBackdrop(
                                isDark = themeController.isDark,
                                isActive = { transition.isRunning }
                            )
                    ) {
                        FavoritesScreen(
                            viewModel = viewModel,
                            authViewModel = authViewModel,
                            onOpenDestination = { destId ->
                                viewModel.selectDestinationById(destId)
                                navController.navigate("detail/$destId")
                            },
                            onOpenDiscover = { navigateToTab(Screen.Discover.route) },
                            onOpenPlanner = { navigateToTab(Screen.TripPlanner.route) },
                            onOpenItinerary = { itineraryId ->
                                val saved = authViewModel.savedItineraries.value.find { it.id == itineraryId }
                                if (saved != null) {
                                    viewModel.currentItinerary.value = saved
                                    navController.navigate("itinerary_result")
                                }
                            }
                        )
                    }
                }

                composable("emergency") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassTransitionBackdrop(
                                isDark = themeController.isDark,
                                isActive = { transition.isRunning }
                            )
                    ) {
                        EmergencySOSScreen(
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navigateToTab(Screen.Discover.route)
                                }
                            },
                            viewModel = viewModel
                        )
                    }
                }

                composable("responsible_tourism") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassTransitionBackdrop(
                                isDark = themeController.isDark,
                                isActive = { transition.isRunning }
                            )
                    ) {
                        ResponsibleTourismScreen(
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navigateToTab(Screen.Discover.route)
                                }
                            }
                        )
                    }
                }

                composable("chat") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassTransitionBackdrop(
                                isDark = themeController.isDark,
                                isActive = { transition.isRunning }
                            )
                    ) {
                        AskPlaceScreen(
                            viewModel = viewModel,
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navigateToTab(Screen.Discover.route)
                                }
                            }
                        )
                    }
                }

                composable("translator") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .glassTransitionBackdrop(
                                isDark = themeController.isDark,
                                isActive = { transition.isRunning }
                            )
                    ) {
                        TranslatorScreen(
                            viewModel = viewModel,
                            onBack = {
                                if (!navController.popBackStack()) {
                                    navigateToTab(Screen.Discover.route)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
