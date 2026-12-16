package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.model.AppLocale
import com.example.data.model.BrandConfig
import com.example.ui.components.UnRealTopBar
import com.example.ui.screens.*
import com.example.ui.theme.ObsidianHero
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.VioletPrimary

private data class TopTab(
    val route: String,
    val labelEn: String,
    val labelBn: String,
    val icon: ImageVector
)

private val topTabs = listOf(
    TopTab("dashboard", "Dashboard", "ড্যাশবোর্ড", Icons.Default.Dashboard),
    TopTab("wallet", "Wallet", "ওয়ালেট", Icons.Default.AccountBalanceWallet),
    TopTab("ai", "AI", "AI হাব", Icons.Default.AutoAwesome),
    TopTab("crm", "CRM", "CRM", Icons.Default.Contacts),
    TopTab("more", "More", "আরও", Icons.Default.Apps)
)

@Composable
fun AppShell(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val user by viewModel.activeUser.collectAsState()
    val locale by viewModel.locale.collectAsState()
    val isBn = locale == AppLocale.BN

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"
    val isTopTab = topTabs.any { it.route == currentRoute }

    var aiDefaultTab by remember { mutableStateOf("subscriptions") }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun selectTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val screenTitle = when {
        currentRoute == "dashboard" -> if (isBn) "এজেন্সি কন্ট্রোল রুম" else "Control Room"
        currentRoute == "wallet" -> if (isBn) "ওয়ালেট ও প্যাক" else "Wallet & AI Packs"
        currentRoute == "ai" -> if (isBn) "AI সাবস্ক্রিপশন ও UnReal AI" else "AI Hub"
        currentRoute == "crm" -> if (isBn) "CRM ও ইনবক্স" else "CRM & Inbox"
        currentRoute == "more" -> if (isBn) "ইকোসিস্টেম" else "All Tools"
        currentRoute == "ads" -> if (isBn) "ফেসবুক ও ইনস্টা বিজ্ঞাপন" else "Facebook & IG Ads"
        currentRoute == "virtual_cards" -> if (isBn) "ভার্চুয়াল কার্ড" else "Virtual Cards"
        currentRoute == "services" -> BrandConfig.SERVICE_CATALOG_NAME
        currentRoute == "sites" -> if (isBn) "সাইট ও ফানেল" else "Sites & Funnels"
        currentRoute == "ai_agents" -> if (isBn) "ভয়েস AI এজেন্ট" else "Voice AI Agents"
        currentRoute == "agent_studio" -> "Agent Studio"
        currentRoute == "social_market" -> if (isBn) "সোশ্যাল মার্কেট" else "Social Market"
        currentRoute == "integrations" -> if (isBn) "ইন্টিগ্রেশন" else "Integrations"
        currentRoute == "app_developer" -> "App Developer"
        currentRoute.startsWith("coming_soon") -> "Preview Module"
        currentRoute == "settings" -> if (isBn) "সেটিংস" else "Settings"
        currentRoute == "admin" -> "Operator Admin"
        currentRoute.startsWith("apply") -> "Agency Pilot Application"
        else -> BrandConfig.NAME
    }

    if (!isTopTab) {
        BackHandler { navController.popBackStack() }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = SurfaceWhite,
                    header = {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                ) {
                    topTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { selectTopTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = if (isBn) tab.labelBn else tab.labelEn
                                )
                            },
                            label = { Text(if (isBn) tab.labelBn else tab.labelEn) },
                            modifier = Modifier.testTag("rail_tab_${tab.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    if (!currentRoute.startsWith("apply")) {
                        UnRealTopBar(
                            title = screenTitle,
                            locale = locale,
                            onToggleLocale = { viewModel.toggleLocale() },
                            onBack = if (!isTopTab) {
                                { navController.popBackStack() }
                            } else null
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && isTopTab) {
                        NavigationBar(
                            containerColor = SurfaceWhite,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { selectTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = if (isBn) tab.labelBn else tab.labelEn
                                        )
                                    },
                                    label = { Text(if (isBn) tab.labelBn else tab.labelEn) },
                                    modifier = Modifier.testTag("bottom_tab_${tab.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (isTopTab && currentRoute != "ai") {
                        FloatingActionButton(
                            onClick = {
                                aiDefaultTab = "ask_ai"
                                selectTopTab("ai")
                            },
                            containerColor = ObsidianHero,
                            contentColor = SurfaceWhite,
                            modifier = Modifier.testTag("fab_unreal_ai")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = BrandConfig.SUPPORT_AGENT_NAME,
                                tint = VioletPrimary
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = "dashboard",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable("dashboard") {
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToWallet = { selectTopTab("wallet") },
                            onNavigateToInbox = { selectTopTab("crm") },
                            onNavigateToServices = { navigateTo("services") },
                            onNavigateToAds = { navigateTo("ads") }
                        )
                    }
                    composable("wallet") {
                        WalletScreen(viewModel = viewModel)
                    }
                    composable("ai") {
                        AiHubScreen(
                            viewModel = viewModel,
                            initialTab = aiDefaultTab,
                            onNavigateToWallet = { selectTopTab("wallet") }
                        )
                    }
                    composable("crm") {
                        CrmHubScreen(
                            viewModel = viewModel,
                            onNavigateToSettings = { navigateTo("settings") },
                            onNavigateToAdminUsers = if (user?.isAdmin == true) {
                                { navigateTo("admin") }
                            } else null
                        )
                    }
                    composable("more") {
                        MoreHubScreen(
                            user = user,
                            locale = locale,
                            onNavigate = { route -> navigateTo(route) }
                        )
                    }
                    composable("ads") {
                        AdsScreen(viewModel = viewModel)
                    }
                    composable("virtual_cards") {
                        VirtualCardsScreen(viewModel = viewModel)
                    }
                    composable("services") {
                        ServicesScreen(
                            locale = locale,
                            onApplyService = { slug -> navigateTo("apply/$slug") }
                        )
                    }
                    composable("sites") {
                        SitesScreen(
                            user = user,
                            locale = locale,
                            onOpenSettings = { navigateTo("settings") },
                            onOpenAdmin = if (user?.isAdmin == true) {
                                { navigateTo("admin") }
                            } else null
                        )
                    }
                    composable("ai_agents") {
                        AiAgentsScreen(
                            user = user,
                            locale = locale,
                            onOpenSettings = { navigateTo("settings") },
                            onOpenAdmin = if (user?.isAdmin == true) {
                                { navigateTo("admin") }
                            } else null
                        )
                    }
                    composable("agent_studio") {
                        AgentStudioScreen(
                            user = user,
                            locale = locale,
                            onOpenSettings = { navigateTo("settings") },
                            onOpenAdmin = if (user?.isAdmin == true) {
                                { navigateTo("admin") }
                            } else null
                        )
                    }
                    composable("social_market") {
                        SocialMarketScreen(
                            viewModel = viewModel,
                            locale = locale,
                            onOpenIntegrations = { navigateTo("integrations") }
                        )
                    }
                    composable("integrations") {
                        IntegrationsScreen(locale = locale)
                    }
                    composable("app_developer") {
                        AppDeveloperScreen(viewModel = viewModel, locale = locale)
                    }
                    composable(
                        route = "coming_soon/{feature}",
                        arguments = listOf(navArgument("feature") { type = NavType.StringType })
                    ) { entry ->
                        val feature = entry.arguments?.getString("feature") ?: "agentic_hq"
                        ComingSoonScreen(
                            featureKey = feature,
                            locale = locale,
                            onApplyCredit = { navigateTo("apply/credit") },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            viewModel = viewModel,
                            user = user,
                            locale = locale,
                            onOpenAdmin = { navigateTo("admin") }
                        )
                    }
                    composable("admin") {
                        AdminHubScreen(
                            viewModel = viewModel,
                            user = user,
                            locale = locale
                        )
                    }
                    composable(
                        route = "apply/{serviceSlug}",
                        arguments = listOf(navArgument("serviceSlug") { type = NavType.StringType })
                    ) { entry ->
                        val arg = entry.arguments?.getString("serviceSlug")
                        EligibilityApplyScreen(
                            viewModel = viewModel,
                            intent = if (arg == "credit") "credit" else null,
                            serviceSlug = if (arg == "general" || arg == "credit") null else arg,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
