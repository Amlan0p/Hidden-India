package `in`.hiddenindia.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.runtime.remember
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
import `in`.hiddenindia.app.ui.components.FloatingAiButtons
import `in`.hiddenindia.app.ui.components.HiddenIndiaTopBar
import `in`.hiddenindia.app.ui.components.Screen
import `in`.hiddenindia.app.ui.components.horizontalTabSwipe
import `in`.hiddenindia.app.ui.screens.AskPlaceScreen
import `in`.hiddenindia.app.ui.screens.DestinationDetailScreen
import `in`.hiddenindia.app.ui.screens.DiscoverScreen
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
        setContent {
            val themeController = rememberThemeController()
            val isDark = themeController.isDark

            HiddenIndiaTheme(darkTheme = isDark) {
                GlassAmbientBackground(isDark = isDark) {
                    LocationPermissionRequester()
                    HiddenIndiaRoot(authViewModel = authViewModelHolder, themeController = themeController)
                }
            }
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
    NavHost(navController = navController, startDestination = "welcome") {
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
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Discover.route
    val currentBase = currentRoute.substringBefore("?").substringBefore("/")
    val selectedDestination by viewModel.selectedDestination.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val allDestinations by viewModel.allDestinations.collectAsState()
    val darkTheme = themeController.isDark
    val isOfflineModeState by viewModel.isOfflineMode.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val density = LocalDensity.current
    val isImeOpen = WindowInsets.ime.getBottom(density) > 0

    // Full-bleed Midnight Glass screens render their own custom reference-style headers
    val hideGlobalTopBar = currentBase in setOf(
        Screen.Discover.route,
        Screen.TripPlanner.route,
        Screen.MapExplorer.route,
        Screen.AskAi.route,
        Screen.Vault.route,
        Screen.Favorites.route,
        "detail",
        "emergency",
        "profile"
    )
    // Hide floating bottom dock inside full-focus Emergency SOS & Destination Detail flows
    val hideBottomBar = isImeOpen || currentBase in setOf("emergency")

    fun navigateToTab(route: String) {
        val targetRoute = if (route == Screen.MapExplorer.route) {
            "${Screen.MapExplorer.route}?offline=false"
        } else {
            route
        }
        val targetBase = targetRoute.substringBefore("?").substringBefore("/")
        val currentOfflineArg = navBackStackEntry?.arguments?.getBoolean("offline") ?: false
        if (currentBase == targetBase && !(targetBase == Screen.MapExplorer.route && currentOfflineArg)) {
            return
        }
        val startId = navController.graph.findStartDestination().id
        if (targetRoute == Screen.Discover.route) {
            navController.popBackStack(startId, inclusive = false)
        } else {
            navController.navigate(targetRoute) {
                popUpTo(startId) {
                    inclusive = false
                    saveState = false
                }
                launchSingleTop = true
                restoreState = false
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
        topBar = {
            if (!hideGlobalTopBar) {
                HiddenIndiaTopBar(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { query ->
                        viewModel.searchQuery.value = query
                    },
                    onSearchSubmit = {
                        if (currentRoute != Screen.Discover.route && currentRoute != "discover") {
                            navigateToTab(Screen.Discover.route)
                        }
                    },
                    isDarkTheme = darkTheme,
                    onToggleTheme = { themeController.toggle() },
                    onAvatarClick = { navigateToUtility("profile") },
                    onSosClick = { navigateToUtility("emergency") },
                    onOfflineStripClick = { navigateToTab(Screen.Vault.route) },
                    avatarSrc = currentUser?.avatar,
                    avatarName = currentUser?.name,
                    isOfflineMode = isOfflineModeState && (currentRoute == Screen.Vault.route),
                    onLogoClick = { navigateToTab(Screen.Discover.route) },
                    destinations = allDestinations,
                    onDestinationClick = { destId ->
                        viewModel.selectDestinationById(destId)
                        navController.navigate("detail/$destId")
                    }
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = !hideBottomBar,
                enter = fadeIn(tween(200)) + slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 2 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { it / 2 }
            ) {
                AppBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navigateToTab(route) }
                )
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val mainTabRoutes = remember {
            listOf(
                Screen.Discover.route,
                Screen.TripPlanner.route,
                Screen.AskAi.route,
                Screen.MapExplorer.route,
                Screen.Vault.route,
                Screen.Favorites.route
            )
        }
        val currentTabIndex = mainTabRoutes.indexOf(currentBase)
        val mainSwipeEnabled = currentTabIndex >= 0

        fun routeBase(route: String?): String = route?.substringBefore("?")?.substringBefore("/") ?: ""

        fun isForwardNavigation(fromRoute: String?, toRoute: String?): Boolean {
            val fromIdx = mainTabRoutes.indexOf(routeBase(fromRoute))
            val toIdx = mainTabRoutes.indexOf(routeBase(toRoute))
            return if (fromIdx >= 0 && toIdx >= 0) toIdx >= fromIdx else true
        }

        val padBottomForDock = false
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .horizontalTabSwipe(
                    enabled = mainSwipeEnabled,
                    canSwipeLeft = mainSwipeEnabled && currentTabIndex < mainTabRoutes.lastIndex,
                    canSwipeRight = mainSwipeEnabled && currentTabIndex > 0,
                    onSwipeLeft = {
                        mainTabRoutes.getOrNull(currentTabIndex + 1)?.let { navigateToTab(it) }
                    },
                    onSwipeRight = {
                        mainTabRoutes.getOrNull(currentTabIndex - 1)?.let { navigateToTab(it) }
                    }
                )
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Discover.route,
                modifier = Modifier.padding(bottom = if (hideBottomBar || !padBottomForDock) 0.dp else innerPadding.calculateBottomPadding()),
                enterTransition = {
                    val forward = isForwardNavigation(initialState.destination.route, targetState.destination.route)
                    val ease = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    slideInHorizontally(
                        animationSpec = tween(durationMillis = 220, easing = ease),
                        initialOffsetX = { fullWidth ->
                            val offset = (fullWidth * 0.28f).toInt().coerceAtLeast(1)
                            if (forward) offset else -offset
                        }
                    ) + fadeIn(animationSpec = tween(durationMillis = 170, easing = ease))
                },
                exitTransition = {
                    val forward = isForwardNavigation(initialState.destination.route, targetState.destination.route)
                    val ease = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    slideOutHorizontally(
                        animationSpec = tween(durationMillis = 200, easing = ease),
                        targetOffsetX = { fullWidth ->
                            val offset = (fullWidth * 0.18f).toInt().coerceAtLeast(1)
                            if (forward) -offset else offset
                        }
                    ) + fadeOut(animationSpec = tween(durationMillis = 140, easing = ease))
                },
                popEnterTransition = {
                    val fromIdx = mainTabRoutes.indexOf(routeBase(initialState.destination.route))
                    val toIdx = mainTabRoutes.indexOf(routeBase(targetState.destination.route))
                    val forward = if (fromIdx >= 0 && toIdx >= 0) toIdx > fromIdx else false
                    val ease = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    slideInHorizontally(
                        animationSpec = tween(durationMillis = 220, easing = ease),
                        initialOffsetX = { fullWidth ->
                            val offset = (fullWidth * 0.28f).toInt().coerceAtLeast(1)
                            if (forward) offset else -offset
                        }
                    ) + fadeIn(animationSpec = tween(durationMillis = 170, easing = ease))
                },
                popExitTransition = {
                    val fromIdx = mainTabRoutes.indexOf(routeBase(initialState.destination.route))
                    val toIdx = mainTabRoutes.indexOf(routeBase(targetState.destination.route))
                    val forward = if (fromIdx >= 0 && toIdx >= 0) toIdx > fromIdx else false
                    val ease = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    slideOutHorizontally(
                        animationSpec = tween(durationMillis = 200, easing = ease),
                        targetOffsetX = { fullWidth ->
                            val offset = (fullWidth * 0.18f).toInt().coerceAtLeast(1)
                            if (forward) -offset else offset
                        }
                    ) + fadeOut(animationSpec = tween(durationMillis = 140, easing = ease))
                }
            ) {
                composable(Screen.Discover.route) {
                    HomeScreen(
                        viewModel = viewModel,
                        authViewModel = authViewModel,
                        themeController = themeController,
                        onDestinationClick = { destId ->
                            viewModel.selectDestinationById(destId)
                            navController.navigate("detail/$destId")
                        },
                        onOpenAiPlanner = {
                            navController.navigate(Screen.TripPlanner.route)
                        },
                        onOpenSearch = {
                            navController.navigate("discover")
                        },
                        onOpenProfile = { navigateToUtility("profile") },
                        onOpenSos = { navigateToUtility("emergency") },
                        onOpenTranslator = { navigateToUtility("translator") }
                    )
                }

                composable("discover") {
                    DiscoverScreen(
                        viewModel = viewModel,
                        authViewModel = authViewModel,
                        onDestinationClick = { destId ->
                            viewModel.selectDestinationById(destId)
                            navController.navigate("detail/$destId")
                        },
                        onOpenAiPlanner = {
                            navController.navigate(Screen.TripPlanner.route)
                        },
                        onOpenAskAi = {
                            navController.navigate("chat")
                        },
                        onOpenTranslator = {
                            navController.navigate("translator")
                        },
                        onOpenMap = {
                            navController.navigate(Screen.MapExplorer.route)
                        }
                    )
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

                    if (dest != null) {
                        DestinationDetailScreen(
                            destination = dest,
                            viewModel = viewModel,
                            authViewModel = authViewModel,
                            onBack = { navController.popBackStack() },
                            onPlanTrip = { destination ->
                                viewModel.selectedDestination.value = destination
                                navController.navigate(Screen.TripPlanner.route)
                            },
                            onAskAi = { destination ->
                                viewModel.selectedDestination.value = destination
                                navController.navigate("chat")
                            },
                            onViewPlaceOnMap = { destinationId, placeId, lat, lng ->
                                viewModel.pendingMapFocus.value = MainViewModel.MapFocusRequest(
                                    destinationId = destinationId,
                                    markerId = placeId,
                                    lat = lat,
                                    lng = lng,
                                    section = "ALL"
                                )
                                val startId = navController.graph.findStartDestination().id
                                navController.navigate("${Screen.MapExplorer.route}?offline=$isOfflineOnly") {
                                    popUpTo(startId) {
                                        inclusive = false
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                    restoreState = false
                                }
                            },
                            isOfflineOnly = isOfflineOnly
                        )
                    }
                }

                composable(Screen.TripPlanner.route) {
                    TripPlannerScreen(
                        viewModel = viewModel,
                        preselectedDestination = selectedDestination,
                        onItineraryGenerated = {
                            navController.navigate("itinerary_result")
                        },
                        onOpenDestination = { destId ->
                            navController.navigate("detail/$destId")
                        }
                    )
                }

                composable("itinerary_result") {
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
                            val startId = navController.graph.findStartDestination().id
                            navController.navigate("${Screen.MapExplorer.route}?offline=false") {
                                popUpTo(startId) {
                                    inclusive = false
                                    saveState = false
                                }
                                launchSingleTop = true
                                restoreState = false
                            }
                        }
                    )
                }

                composable(
                    route = "${Screen.MapExplorer.route}?offline={offline}",
                    arguments = listOf(
                        navArgument("offline") { type = NavType.BoolType; defaultValue = false }
                    )
                ) { backStackEntry ->
                    val isOfflineOnly = backStackEntry.arguments?.getBoolean("offline") ?: false
                    InteractiveMapScreen(
                        viewModel = viewModel,
                        onDestinationSelected = { destId ->
                            viewModel.selectDestinationById(destId)
                            navController.navigate("detail/$destId?offline=$isOfflineOnly")
                        },
                        offlineOnly = isOfflineOnly
                    )
                }

                composable(Screen.Vault.route) {
                    OfflineVaultScreen(
                        viewModel = viewModel,
                        onOpenDestination = { destId ->
                            viewModel.selectDestinationById(destId)
                            navController.navigate("detail/$destId?offline=$isOfflineModeState")
                        },
                        onOpenMap = {
                            navController.navigate("${Screen.MapExplorer.route}?offline=$isOfflineModeState") {
                                launchSingleTop = true
                            }
                        },
                        onOpenTranslator = { navigateToUtility("translator") },
                        onOpenEmergency = { navigateToUtility("emergency") }
                    )
                }

                composable(Screen.Favorites.route) {
                    FavoritesScreen(
                        viewModel = viewModel,
                        authViewModel = authViewModel,
                        onOpenDestination = { destId ->
                            viewModel.selectDestinationById(destId)
                            navController.navigate("detail/$destId")
                        },
                        onOpenDiscover = { navController.navigate("discover") },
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

                composable("emergency") {
                    EmergencySOSScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navigateToTab(Screen.Discover.route)
                            }
                        },
                        viewModel = viewModel
                    )
                }

                composable("profile") {
                    ProfileScreen(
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
                        onOpenFavorites = { navigateToTab(Screen.Favorites.route) },
                        onOpenTranslator = { navigateToUtility("translator") },
                        onOpenEmergency = { navigateToUtility("emergency") },
                        onOpenResponsibleTourism = { navigateToUtility("responsible_tourism") },
                        onLogout = { authViewModel.logout() },
                        onBack = {
                            if (!navController.popBackStack()) {
                                navigateToTab(Screen.Discover.route)
                            }
                        }
                    )
                }

                composable("responsible_tourism") {
                    ResponsibleTourismScreen(
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Screen.Discover.route)
                            }
                        }
                    )
                }

                composable("chat") {
                    AskPlaceScreen(
                        viewModel = viewModel,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Screen.Discover.route)
                            }
                        }
                    )
                }

                composable("translator") {
                    TranslatorScreen(
                        viewModel = viewModel,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Screen.Discover.route)
                            }
                        }
                    )
                }
            }

            if (currentRoute == "discover") {
                FloatingAiButtons(
                    onOpenTranslator = { navController.navigate("translator") },
                    onOpenAskAi = { navController.navigate("chat") },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = innerPadding.calculateBottomPadding())
                )
            }
        }
    }
}
