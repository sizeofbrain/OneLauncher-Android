package com.polyfrost.onelauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.AccountSwitcherSheet
import com.polyfrost.onelauncher.ui.components.ControlCenterSheet
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.components.OneToastOverlay
import com.polyfrost.onelauncher.ui.navigation.OneRoutes
import com.polyfrost.onelauncher.ui.screens.BrowserScreen
import com.polyfrost.onelauncher.ui.screens.ClusterDetailScreen
import com.polyfrost.onelauncher.ui.screens.ClustersScreen
import com.polyfrost.onelauncher.ui.screens.HomeScreen
import com.polyfrost.onelauncher.ui.screens.OnboardingScreen
import com.polyfrost.onelauncher.ui.screens.SettingsScreen
import com.polyfrost.onelauncher.ui.screens.StatsScreen
import com.polyfrost.onelauncher.ui.screens.WardrobeScreen
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.LocalOneMonoFont
import com.polyfrost.onelauncher.ui.theme.OneClientTheme
import com.polyfrost.onelauncher.ui.theme.OneMotion
import com.polyfrost.onelauncher.ui.theme.OneThemes
import com.polyfrost.onelauncher.ui.theme.oneShape

class MainActivity : ComponentActivity() {
    private val vm: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by vm.state.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val activeTheme = remember(state.settings.themeId, state.customThemes, systemDark) {
                OneThemes.resolve(state.settings.themeId, systemDark, vm.allThemes())
            }

            LaunchedEffect(activeTheme.colors.light) {
                val style = if (activeTheme.colors.light) {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            OneClientTheme(
                theme = activeTheme,
                accentOverrideHex = state.settings.accentHex,
                animationsEnabled = state.settings.animationsEnabled
            ) {
                OneLauncherRoot(vm)
            }
        }
    }
}

@Composable
private fun OneLauncherRoot(vm: LauncherViewModel) {
    val c = LocalOneColors.current
    val state by vm.state.collectAsState()
    val runningIds by vm.runningClusterIds.collectAsState()
    val downloads by vm.downloads.collectAsState()
    val toasts by vm.toasts.collectAsState()
    val deviceCode by vm.deviceCode.collectAsState()
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: OneRoutes.HOME

    var showControlCenter by remember { mutableStateOf(false) }
    var showAccountSwitcher by remember { mutableStateOf(false) }

    val startDest = if (state.settings.onboardingCompleted) OneRoutes.HOME else OneRoutes.ONBOARDING
    val showChrome = currentRoute != OneRoutes.ONBOARDING

    Box(modifier = Modifier.fillMaxSize().background(c.page)) {
        Scaffold(
            containerColor = c.page,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (showChrome) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(c.pageElevated)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                painter = painterResource(R.drawable.ic_oneclient_logo),
                                contentDescription = "OneClient",
                                modifier = Modifier.size(28.dp)
                            )
                            Text("OneClient", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val acc = vm.activeAccount()
                            Row(
                                modifier = Modifier
                                    .clip(oneShape(20.dp))
                                    .background(c.component)
                                    .border(1.dp, c.border, oneShape(20.dp))
                                    .clickable { showAccountSwitcher = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(if (acc?.skinModel == "slim") R.drawable.ic_alex else R.drawable.ic_steve),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp).clip(oneShape(4.dp))
                                )
                                Text(acc?.username ?: "Account", fontSize = 12.sp, color = c.fgPrimary, fontWeight = FontWeight.Medium)
                            }
                            IconButton(onClick = { showControlCenter = true }) {
                                val badgeTint = if (downloads.any { it.active } || runningIds.isNotEmpty()) c.brand else c.fgSecondary
                                Icon(Icons.Rounded.Tune, contentDescription = "Control Center", tint = badgeTint)
                            }
                            IconButton(onClick = {
                                navController.navigate(OneRoutes.SETTINGS) { launchSingleTop = true }
                            }) {
                                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = if (currentRoute == OneRoutes.SETTINGS) c.brand else c.fgSecondary)
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (showChrome) {
                    val items = listOf(
                        Triple(OneRoutes.HOME, "Home", Icons.Rounded.Home),
                        Triple(OneRoutes.CLUSTERS, "Instances", Icons.Rounded.Layers),
                        Triple(OneRoutes.BROWSER, "Browser", Icons.Rounded.Explore),
                        Triple(OneRoutes.WARDROBE, "Wardrobe", Icons.Rounded.Checkroom),
                        Triple(OneRoutes.STATS, "Stats", Icons.Rounded.BarChart)
                    )
                    NavigationBar(
                        containerColor = c.pageElevated,
                        tonalElevation = 0.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        items.forEach { (route, label, icon) ->
                            val selected = currentRoute == route || (route == OneRoutes.CLUSTERS && currentRoute.startsWith("app/clusters"))
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(route) {
                                        popUpTo(OneRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = c.brand,
                                    selectedTextColor = c.brand,
                                    unselectedIconColor = c.fgSecondary,
                                    unselectedTextColor = c.fgSecondary,
                                    indicatorColor = c.selectionBg
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDest,
                enterTransition = {
                    if (state.settings.animationsEnabled) {
                        slideInHorizontally(OneMotion.homeSpring()) { it / 6 } + fadeIn(OneMotion.homeSpring())
                    } else fadeIn()
                },
                exitTransition = {
                    if (state.settings.animationsEnabled) {
                        slideOutHorizontally(OneMotion.homeSpring()) { -it / 8 } + fadeOut(OneMotion.homeSpring())
                    } else fadeOut()
                },
                popEnterTransition = {
                    if (state.settings.animationsEnabled) {
                        slideInHorizontally(OneMotion.homeSpring()) { -it / 6 } + fadeIn(OneMotion.homeSpring())
                    } else fadeIn()
                },
                popExitTransition = {
                    if (state.settings.animationsEnabled) {
                        slideOutHorizontally(OneMotion.homeSpring()) { it / 6 } + fadeOut(OneMotion.homeSpring())
                    } else fadeOut()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(OneRoutes.ONBOARDING) {
                    OnboardingScreen(
                        vm = vm,
                        onComplete = {
                            vm.completeOnboarding()
                            navController.navigate(OneRoutes.HOME) {
                                popUpTo(OneRoutes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }
                composable(OneRoutes.HOME) {
                    HomeScreen(
                        vm = vm,
                        onOpenCluster = { id -> navController.navigate(OneRoutes.clusterDetail(id)) },
                        onOpenClusters = { navController.navigate(OneRoutes.CLUSTERS) },
                        onOpenBrowser = { navController.navigate(OneRoutes.BROWSER) }
                    )
                }
                composable(OneRoutes.CLUSTERS) {
                    ClustersScreen(
                        vm = vm,
                        onOpenCluster = { id -> navController.navigate(OneRoutes.clusterDetail(id)) }
                    )
                }
                composable(
                    route = OneRoutes.CLUSTER_DETAIL,
                    arguments = listOf(navArgument("clusterId") { type = NavType.LongType })
                ) { entry ->
                    val cid = entry.arguments?.getLong("clusterId") ?: state.activeClusterId
                    ClusterDetailScreen(
                        vm = vm,
                        clusterId = cid,
                        onBack = { navController.popBackStack() },
                        onOpenBrowser = { navController.navigate(OneRoutes.BROWSER) }
                    )
                }
                composable(OneRoutes.BROWSER) {
                    BrowserScreen(vm = vm)
                }
                composable(OneRoutes.WARDROBE) {
                    WardrobeScreen(vm = vm)
                }
                composable(OneRoutes.STATS) {
                    StatsScreen(vm = vm)
                }
                composable(OneRoutes.SETTINGS) {
                    SettingsScreen(
                        vm = vm,
                        onReplayOnboarding = {
                            vm.updateSettings { it.copy(onboardingCompleted = false) }
                            navController.navigate(OneRoutes.ONBOARDING) {
                                popUpTo(OneRoutes.HOME) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        OneToastOverlay(
            toasts = toasts,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 86.dp)
        )
    }

    if (showControlCenter) {
        ControlCenterSheet(
            downloads = downloads,
            runningClusters = state.clusters.filter { it.id in runningIds },
            onStopCluster = { vm.launchCluster(it) },
            onDismiss = { showControlCenter = false }
        )
    }

    if (showAccountSwitcher) {
        AccountSwitcherSheet(
            accounts = state.accounts,
            onSelect = { vm.switchAccount(it); showAccountSwitcher = false },
            onRemove = { vm.removeAccount(it) },
            onAddOffline = { u, check -> vm.addOfflineAccount(u, check) },
            onStartMicrosoft = { showAccountSwitcher = false; vm.startMicrosoftLogin() },
            onDismiss = { showAccountSwitcher = false }
        )
    }

    deviceCode?.let { prompt ->
        val uriHandler = LocalUriHandler.current
        AlertDialog(
            onDismissRequest = { vm.dismissDeviceCode() },
            containerColor = c.pageElevated,
            titleContentColor = c.fgPrimary,
            textContentColor = c.fgPrimary,
            title = { Text("Microsoft Device Sign-In", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Open ${prompt.verificationUri} and enter this code:", color = c.fgSecondary, fontSize = 13.sp)
                    Text(
                        text = prompt.userCode,
                        fontFamily = LocalOneMonoFont.current,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = c.brand
                    )
                }
            },
            confirmButton = {
                OnePrimaryButton(text = "Open Link", onClick = { uriHandler.openUri(prompt.verificationUri) })
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissDeviceCode() }) { Text("Close", color = c.fgSecondary) }
            }
        )
    }
}
