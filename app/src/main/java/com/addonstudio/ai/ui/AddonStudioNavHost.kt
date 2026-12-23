package com.addonstudio.ai.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.graphics.Color
import com.addonstudio.ai.ui.export.ExportScreen
import com.addonstudio.ai.ui.fullmod.FullModScreen
import com.addonstudio.ai.ui.fullmod.UniversalGeneratorScreen
import com.addonstudio.ai.ui.home.AddonsScreen
import com.addonstudio.ai.ui.home.HomeScreen
import com.addonstudio.ai.ui.home.TemplatesScreen
import com.addonstudio.ai.ui.mob.MobWizardScreen
import com.addonstudio.ai.ui.settings.SettingsScreen
import com.addonstudio.ai.ui.theme.AccentGreen
import com.addonstudio.ai.ui.theme.CardBackground
import com.addonstudio.ai.ui.theme.PrimaryText
import com.addonstudio.ai.ui.theme.ScreenBackground
import com.addonstudio.ai.ui.theme.SecondaryText
import com.addonstudio.ai.ui.theme.TopBarGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddonStudioNavHost(
    viewModel: AddonStudioViewModel,
    state: AddonStudioUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: "home"
    val topLevelRoutes = setOf("home", "addons", "templates", "settings")
    val topBarRoutes = setOf("addons", "fullmod", "mob", "universal", "export")
    val topBarTitle = when (route) {
        "addons" -> "Мои аддоны"
        "mob" -> if (state.blueprint?.mobs?.isNotEmpty() == true) "План моба" else "Моб с ИИ"
        "fullmod" -> "Полный мод с ИИ"
        "universal" -> "Создать с ИИ"
        "export" -> "Экспорт и запуск"
        else -> route
    }
    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = ScreenBackground,
        selectedTextColor = AccentGreen,
        indicatorColor = PrimaryText,
        unselectedIconColor = SecondaryText,
        unselectedTextColor = SecondaryText
    )
    Scaffold(
        topBar = {
            if (route in topBarRoutes) {
                TopAppBar(
                    title = { Text(topBarTitle) },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (route == "addons") navController.navigateTopLevel("home")
                            else navController.popBackStack()
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Назад",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        if (route == "addons") {
                            IconButton(onClick = { }) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "Ещё", tint = Color.White)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = TopBarGreen,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            }
        },
        bottomBar = {
            if (route in topLevelRoutes) {
                NavigationBar(containerColor = CardBackground) {
                    NavigationBarItem(
                        selected = route == "home",
                        colors = navItemColors,
                        onClick = { navController.navigateTopLevel("home") },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("Главная") }
                    )
                    NavigationBarItem(
                        selected = route == "addons",
                        colors = navItemColors,
                        onClick = { navController.navigateTopLevel("addons") },
                        icon = { Icon(Icons.Filled.Folder, contentDescription = null) },
                        label = { Text("Мои аддоны") }
                    )
                    NavigationBarItem(
                        selected = route == "templates",
                        colors = navItemColors,
                        onClick = { navController.navigateTopLevel("templates") },
                        icon = { Icon(Icons.Filled.GridView, contentDescription = null) },
                        label = { Text("Шаблоны") }
                    )
                    NavigationBarItem(
                        selected = route == "settings",
                        colors = navItemColors,
                        onClick = { navController.navigateTopLevel("settings") },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                        label = { Text("Настройки") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = androidx.compose.ui.Modifier.padding(padding)
        ) {
            composable("home") {
                HomeScreen(
                    state = state,
                    onFullMod = { navController.navigate("fullmod") },
                    onUniversal = { navController.navigate("universal") },
                    onMob = { navController.navigate("mob") },
                    onExport = { navController.navigate("export") },
                    onImport = viewModel::importAddon
                )
            }
            composable("addons") {
                AddonsScreen(
                    state = state,
                    onOpenProject = {
                        viewModel.openProject(it)
                        navController.navigate("fullmod")
                    },
                    onCreate = { navController.navigate("fullmod") }
                )
            }
            composable("templates") {
                TemplatesScreen(onTemplate = { title ->
                    navController.navigate(if (title == "Моб") "mob" else "fullmod")
                })
            }
            composable("settings") {
                SettingsScreen(
                    state = state,
                    onConfigChange = viewModel::updateAiConfig,
                    onThemeChange = viewModel::setThemeMode,
                    onValidate = viewModel::validateAddon
                )
            }
            composable("fullmod") {
                FullModScreen(
                    state = state,
                    onCreatePlan = viewModel::createPlan,
                    onStartGeneration = viewModel::startGeneration,
                    onEdit = viewModel::editPlan,
                    onRemoveEntry = viewModel::removeBlueprintEntry,
                    onExport = { navController.navigate("export") }
                )
            }
            composable("universal") {
                UniversalGeneratorScreen(
                    state = state,
                    onGenerate = viewModel::createUniversal
                )
            }
            composable("mob") {
                MobWizardScreen(
                    state = state,
                    onCreatePlan = viewModel::createMobPlan,
                    onApply = {
                        viewModel.startGeneration()
                        navController.navigate("export")
                    },
                    onEdit = viewModel::editPlan
                )
            }
            composable("export") {
                ExportScreen(
                    state = state,
                    onExport = viewModel::exportAddon,
                    onDownload = viewModel::downloadAddon,
                    onPreview = { navController.navigate("fullmod") },
                    onRefreshWorlds = viewModel::refreshWorlds,
                    onRequestShizuku = viewModel::requestShizukuPermission,
                    onSelectWorld = viewModel::selectWorld,
                    onManualWorld = viewModel::selectManualWorld
                )
            }
        }
    }
}

private fun androidx.navigation.NavController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo("home") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
