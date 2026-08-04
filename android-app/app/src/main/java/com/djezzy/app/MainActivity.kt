package com.djezzy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.djezzy.app.data.models.UserSession
import com.djezzy.app.ui.account.AccountScreen
import com.djezzy.app.ui.auth.LoginScreen
import com.djezzy.app.ui.auth.OtpScreen
import com.djezzy.app.ui.home.DashboardScreen
import com.djezzy.app.ui.migration.MigrationScreen
import com.djezzy.app.ui.mgm.MgmScreen
import com.djezzy.app.ui.offers.OffersScreen
import com.djezzy.app.ui.theme.DjezzyTheme
import com.djezzy.app.ui.theme.*
import com.djezzy.app.viewmodel.AuthViewModel
import com.djezzy.app.viewmodel.HomeViewModel
import kotlinx.coroutines.flow.map

// ─── Routes ──────────────────────────────────────────────────────────────────

object Routes {
    const val LOGIN     = "login"
    const val OTP       = "otp"
    const val DASHBOARD = "dashboard"
    const val OFFERS    = "offers"
    const val MGM       = "mgm"
    const val MIGRATION = "migration"
    const val ACCOUNT   = "account"
}

// ─── Bottom Nav Items ─────────────────────────────────────────────────────────

data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Routes.DASHBOARD, "الرئيسية", Icons.Filled.Home,       Icons.Outlined.Home),
    BottomNavItem(Routes.OFFERS,    "العروض",   Icons.Filled.LocalOffer,  Icons.Outlined.LocalOffer),
    BottomNavItem(Routes.MGM,       "دعوة",     Icons.Filled.GroupAdd,    Icons.Outlined.GroupAdd),
    BottomNavItem(Routes.MIGRATION, "تحويل",    Icons.Filled.SwapHoriz,   Icons.Outlined.SwapHoriz),
    BottomNavItem(Routes.ACCOUNT,   "حسابي",    Icons.Filled.Person,      Icons.Outlined.Person),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DjezzyTheme {
                DjezzyApp()
            }
        }
    }
}

@Composable
fun DjezzyApp() {
    val authViewModel: AuthViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
    val navController = rememberNavController()
    val session by authViewModel.session.collectAsState()

    // Redirect to main or login based on session
    LaunchedEffect(session) {
        val current = navController.currentBackStackEntry?.destination?.route
        if (session != null) {
            if (current == Routes.LOGIN || current == Routes.OTP || current == null) {
                navController.navigate(Routes.DASHBOARD) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            if (current != Routes.LOGIN && current != Routes.OTP) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val homeRoutes = listOf(Routes.DASHBOARD, Routes.OFFERS, Routes.MGM, Routes.MIGRATION, Routes.ACCOUNT)
    val currentRoute by navController.currentBackStackEntryAsState()
    val showBottomBar = currentRoute?.destination?.route in homeRoutes

    Scaffold(
        containerColor = DarkBg,
        bottomBar = {
            if (showBottomBar) {
                DjezzyBottomBar(navController = navController)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = if (session != null) Routes.DASHBOARD else Routes.LOGIN,
            modifier = Modifier.padding(paddingValues),
            enterTransition = {
                slideInHorizontally(initialOffsetX = { it / 3 }, animationSpec = tween(220)) +
                    fadeIn(animationSpec = tween(220))
            },
            exitTransition = {
                slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(220)) +
                    fadeOut(animationSpec = tween(220))
            },
            popEnterTransition = {
                slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(220)) +
                    fadeIn(animationSpec = tween(220))
            },
            popExitTransition = {
                slideOutHorizontally(targetOffsetX = { it / 3 }, animationSpec = tween(220)) +
                    fadeOut(animationSpec = tween(220))
            }
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onOtpSent = { navController.navigate(Routes.OTP) }
                )
            }
            composable(Routes.OTP) {
                OtpScreen(
                    viewModel = authViewModel,
                    onVerified = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.DASHBOARD) {
                DashboardScreen(viewModel = homeViewModel)
            }
            composable(Routes.OFFERS) {
                OffersScreen(viewModel = homeViewModel)
            }
            composable(Routes.MGM) {
                MgmScreen(viewModel = homeViewModel)
            }
            composable(Routes.MIGRATION) {
                MigrationScreen(viewModel = homeViewModel)
            }
            composable(Routes.ACCOUNT) {
                AccountScreen(authViewModel = authViewModel, homeViewModel = homeViewModel)
            }
        }
    }
}

@Composable
fun DjezzyBottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = DarkSurface,
        tonalElevation = 0.dp
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick  = {
                    if (!selected) {
                        navController.navigate(item.route) {
                            popUpTo(Routes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text     = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = Purple400,
                    selectedTextColor   = Purple400,
                    unselectedIconColor = OnDarkMuted,
                    unselectedTextColor = OnDarkMuted,
                    indicatorColor      = Purple800.copy(alpha = 0.6f)
                )
            )
        }
    }
}
