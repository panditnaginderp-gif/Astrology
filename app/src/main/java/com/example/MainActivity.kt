package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppLanguage
import com.example.data.LocalAppLanguage
import com.example.data.LocalAppStrings
import com.example.data.TreatiseRepository
import com.example.data.localizedStringsFor
import com.example.ui.JyotishViewModel
import com.example.ui.components.DesktopNavItem
import com.example.ui.components.DesktopNavigationSidebar
import com.example.ui.components.LanguageSelectorSheet
import com.example.ui.screens.AstrologyAiChatScreen
import com.example.ui.screens.ChapterReaderScreen
import com.example.ui.screens.ConsultAstrologerScreen
import com.example.ui.screens.HomeStudyScreen
import com.example.ui.screens.KundaliExampleScreen
import com.example.ui.screens.KundliMilanScreen
import com.example.ui.screens.MuhuratFinderScreen
import com.example.ui.screens.NavagrahaScreen
import com.example.ui.screens.SpecialResearchScreen
import com.example.ui.screens.YogaCatalogScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.configureAppCheck

object JyotishRoutes {
    const val CHART = "chart"
    const val STUDY = "study"
    const val RESEARCH = "research"
    const val YOGAS = "yogas"
    const val GRAHAS = "grahas"
    const val MILAN = "milan"
    const val MUHURAT = "muhurat"
    const val AI_CHAT = "ai_chat"
    const val CONSULT = "consult"
    const val READER = "reader/{chapterId}"

    fun reader(chapterId: String) = "reader/$chapterId"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val TopLevelDestinations = listOf(
    TopLevelDestination(
        route = JyotishRoutes.CHART,
        labelRes = R.string.nav_chart,
        selectedIcon = Icons.Filled.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        testTag = "nav_chart",
    ),
    TopLevelDestination(
        route = JyotishRoutes.STUDY,
        labelRes = R.string.nav_study,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_study",
    ),
    TopLevelDestination(
        route = JyotishRoutes.RESEARCH,
        labelRes = R.string.nav_research,
        selectedIcon = Icons.Filled.LibraryBooks,
        unselectedIcon = Icons.Outlined.LibraryBooks,
        testTag = "nav_research",
    ),
    TopLevelDestination(
        route = JyotishRoutes.YOGAS,
        labelRes = R.string.nav_yogas,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_yogas",
    ),
    TopLevelDestination(
        route = JyotishRoutes.GRAHAS,
        labelRes = R.string.nav_grahas,
        selectedIcon = Icons.Filled.Public,
        unselectedIcon = Icons.Outlined.Public,
        testTag = "nav_grahas",
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                JyotishYogaApp()
            }
        }
    }
}

@Composable
fun JyotishYogaApp(
    viewModel: JyotishViewModel = viewModel(),
    navController: NavHostController = rememberNavController(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevel = TopLevelDestinations.any { it.route == currentRoute }

    val readingPrefs by viewModel.readingPrefs.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val showOnlyBookmarked by viewModel.showOnlyBookmarked.collectAsStateWithLifecycle()
    val selectedYogaCategory by viewModel.selectedYogaCategory.collectAsStateWithLifecycle()
    val selectedHouse by viewModel.selectedHouse.collectAsStateWithLifecycle()
    val showKaalsarpAxis by viewModel.showKaalsarpAxis.collectAsStateWithLifecycle()
    val explorerMoonHouse by viewModel.explorerMoonHouse.collectAsStateWithLifecycle()
    val explorerGuruHouse by viewModel.explorerGuruHouse.collectAsStateWithLifecycle()
    val selectedMandalaGrahaId by viewModel.selectedMandalaGrahaId.collectAsStateWithLifecycle()
    val selectedPresetId by viewModel.selectedPresetId.collectAsStateWithLifecycle()
    val simRashiKey by viewModel.simRashiKey.collectAsStateWithLifecycle()
    val simAspectKey by viewModel.simAspectKey.collectAsStateWithLifecycle()
    val simBalaKey by viewModel.simBalaKey.collectAsStateWithLifecycle()
    val simDashaKey by viewModel.simDashaKey.collectAsStateWithLifecycle()
    val activeCustomChart by viewModel.activeCustomChart.collectAsStateWithLifecycle()
    val savedKundlis by viewModel.savedKundlis.collectAsStateWithLifecycle()

    val explorerResult = remember(explorerMoonHouse, explorerGuruHouse) {
        viewModel.evaluateGuruMoonYoga(explorerMoonHouse, explorerGuruHouse)
    }

    val openChapter: (String) -> Unit = { chapterId ->
        viewModel.markChapterOpened(chapterId)
        navController.navigate(JyotishRoutes.reader(chapterId)) {
            launchSingleTop = true
        }
    }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val currentLanguage = remember(readingPrefs.languageCode) {
        AppLanguage.fromCode(readingPrefs.languageCode)
    }
    val appStrings = remember(currentLanguage) {
        localizedStringsFor(currentLanguage)
    }
    var showLanguageSheet by remember { mutableStateOf(false) }

    val quickToggleHindiEnglish: () -> Unit = {
        val next = if (currentLanguage == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
        viewModel.setLanguage(next)
    }

    val navLabelFor: (String) -> String = { route ->
        when (route) {
            JyotishRoutes.STUDY -> appStrings.navStudy
            JyotishRoutes.RESEARCH -> appStrings.navResearch
            JyotishRoutes.YOGAS -> appStrings.navYogas
            JyotishRoutes.GRAHAS -> appStrings.navGrahas
            JyotishRoutes.CHART -> appStrings.navChart
            else -> appStrings.navStudy
        }
    }

    CompositionLocalProvider(
        LocalAppLanguage provides currentLanguage,
        LocalAppStrings provides appStrings,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useDesktopSidebar = maxWidth >= 1024.dp
        val useRail = maxWidth >= 600.dp && !useDesktopSidebar

        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize(),
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (useDesktopSidebar) {
                    DesktopNavigationSidebar(
                        items = TopLevelDestinations.map { dest ->
                            DesktopNavItem(
                                route = dest.route,
                                label = navLabelFor(dest.route),
                                selectedIcon = dest.selectedIcon,
                                unselectedIcon = dest.unselectedIcon,
                                testTag = "sidebar_${dest.testTag}",
                            )
                        },
                        currentRoute = currentRoute,
                        onNavigate = navigateTopLevel,
                        onOpenAiChat = {
                            navController.navigate(JyotishRoutes.AI_CHAT) {
                                launchSingleTop = true
                            }
                        },
                        onOpenMilan = {
                            navController.navigate(JyotishRoutes.MILAN) {
                                launchSingleTop = true
                            }
                        },
                        onOpenMuhurat = {
                            navController.navigate(JyotishRoutes.MUHURAT) {
                                launchSingleTop = true
                            }
                        },
                        onOpenConsult = {
                            navController.navigate(JyotishRoutes.CONSULT) {
                                launchSingleTop = true
                            }
                        },
                    )
                } else if (useRail && isTopLevel) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Crossfade(targetState = selected, label = "rail_icon") { isSelected ->
                                        Icon(
                                            imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = navLabelFor(dest.route),
                                        )
                                    }
                                },
                                label = { Text(navLabelFor(dest.route)) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.statusBars,
                    bottomBar = {
                        if (!useRail && !useDesktopSidebar && isTopLevel) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                windowInsets = WindowInsets.navigationBars,
                            ) {
                                TopLevelDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        icon = {
                                            Crossfade(targetState = selected, label = "bar_icon") { isSelected ->
                                                Icon(
                                                    imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = navLabelFor(dest.route),
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = navLabelFor(dest.route),
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        },
                                        modifier = Modifier.testTag(dest.testTag),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = JyotishRoutes.CHART,
                        enterTransition = {
                            fadeIn(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing))
                        },
                        exitTransition = {
                            fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
                        },
                        popEnterTransition = {
                            fadeIn(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing))
                        },
                        popExitTransition = {
                            fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        composable(JyotishRoutes.STUDY) {
                            HomeStudyScreen(
                                chapters = viewModel.chapters,
                                readingPrefs = readingPrefs,
                                searchQuery = searchQuery,
                                showOnlyBookmarked = showOnlyBookmarked,
                                onSearchChange = viewModel::updateSearchQuery,
                                onToggleBookmarkedFilter = viewModel::toggleBookmarkedFilter,
                                onOpenChapter = openChapter,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenLanguagePicker = { showLanguageSheet = true },
                                onQuickToggleLanguage = quickToggleHindiEnglish,
                                onOpenConsult = {
                                    navController.navigate(JyotishRoutes.CONSULT) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenMilan = {
                                    navController.navigate(JyotishRoutes.MILAN) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenMuhurat = {
                                    navController.navigate(JyotishRoutes.MUHURAT) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenAiChat = {
                                    navController.navigate(JyotishRoutes.AI_CHAT) {
                                        launchSingleTop = true
                                    }
                                },
                                defaultRashiIndex = activeCustomChart.placements
                                    .find { it.id == "moon" }?.rashiIndex ?: 0,
                            )
                        }
                        composable(JyotishRoutes.RESEARCH) {
                            SpecialResearchScreen(
                                articles = TreatiseRepository.specialChapters,
                                readingPrefs = readingPrefs,
                                onOpenChapter = openChapter,
                                onToggleBookmark = viewModel::toggleBookmark,
                            )
                        }
                        composable(JyotishRoutes.YOGAS) {
                            YogaCatalogScreen(
                                yogas = viewModel.yogas,
                                selectedCategory = selectedYogaCategory,
                                onSelectCategory = viewModel::selectYogaCategory,
                                onOpenChapter = openChapter,
                            )
                        }
                        composable(JyotishRoutes.GRAHAS) {
                            NavagrahaScreen(
                                grahas = viewModel.grahas,
                                selectedMandalaGrahaId = selectedMandalaGrahaId,
                                simRashiKey = simRashiKey,
                                simAspectKey = simAspectKey,
                                simBalaKey = simBalaKey,
                                simDashaKey = simDashaKey,
                                onSelectMandalaGraha = viewModel::selectMandalaGraha,
                                onSelectSimRashi = viewModel::setSimRashi,
                                onSelectSimAspect = viewModel::setSimAspect,
                                onSelectSimBala = viewModel::setSimBala,
                                onSelectSimDasha = viewModel::setSimDasha,
                                onOpenChapter = openChapter,
                                activeChart = activeCustomChart,
                            )
                        }
                        composable(JyotishRoutes.CHART) {
                            KundaliExampleScreen(
                                selectedPresetId = selectedPresetId,
                                selectedHouse = selectedHouse,
                                showKaalsarpAxis = showKaalsarpAxis,
                                explorerMoonHouse = explorerMoonHouse,
                                explorerGuruHouse = explorerGuruHouse,
                                explorerResult = explorerResult,
                                onSelectPreset = viewModel::selectKundaliPreset,
                                onSelectHouse = viewModel::selectHouse,
                                onToggleKaalsarpAxis = viewModel::setShowKaalsarpAxis,
                                onSelectExplorerMoon = viewModel::setExplorerMoonHouse,
                                onSelectExplorerGuru = viewModel::setExplorerGuruHouse,
                                onOpenChapter = openChapter,
                                onOpenConsult = {
                                    navController.navigate(JyotishRoutes.CONSULT) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenAiChat = {
                                    navController.navigate(JyotishRoutes.AI_CHAT) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenMilan = {
                                    navController.navigate(JyotishRoutes.MILAN) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenMuhurat = {
                                    navController.navigate(JyotishRoutes.MUHURAT) {
                                        launchSingleTop = true
                                    }
                                },
                                onChartUpdated = viewModel::updateActiveCustomChart,
                                savedKundlis = savedKundlis,
                                onSaveKundli = viewModel::saveKundli,
                                onDeleteSavedKundli = viewModel::deleteSavedKundli,
                            )
                        }
                        composable(
                            route = JyotishRoutes.CONSULT,
                            enterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) +
                                    slideInVertically(
                                        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
                                        initialOffsetY = { it / 28 },
                                    )
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing))
                            },
                            popExitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) +
                                    slideOutVertically(
                                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                        targetOffsetY = { it / 32 },
                                    )
                            },
                        ) {
                            ConsultAstrologerScreen(
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable(
                            route = JyotishRoutes.MILAN,
                            enterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) +
                                    slideInVertically(
                                        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
                                        initialOffsetY = { it / 28 },
                                    )
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing))
                            },
                            popExitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) +
                                    slideOutVertically(
                                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                        targetOffsetY = { it / 32 },
                                    )
                            },
                        ) {
                            KundliMilanScreen(
                                onBack = { navController.popBackStack() },
                                onOpenFullArticle = { openChapter("sp_kundali_milan") },
                                onOpenConsult = {
                                    navController.navigate(JyotishRoutes.CONSULT) {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        }
                        composable(
                            route = JyotishRoutes.MUHURAT,
                            enterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) +
                                    slideInVertically(
                                        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
                                        initialOffsetY = { it / 28 },
                                    )
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing))
                            },
                            popExitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) +
                                    slideOutVertically(
                                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                        targetOffsetY = { it / 32 },
                                    )
                            },
                        ) {
                            MuhuratFinderScreen(
                                onBack = { navController.popBackStack() },
                                onOpenConsult = {
                                    navController.navigate(JyotishRoutes.CONSULT) {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        }
                        composable(
                            route = JyotishRoutes.AI_CHAT,
                            enterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) +
                                    slideInVertically(
                                        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
                                        initialOffsetY = { it / 28 },
                                    )
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing))
                            },
                            popExitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)) +
                                    slideOutVertically(
                                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                        targetOffsetY = { it / 32 },
                                    )
                            },
                        ) {
                            AstrologyAiChatScreen(
                                activeChart = activeCustomChart,
                                onBack = { navController.popBackStack() },
                                onOpenConsult = {
                                    navController.navigate(JyotishRoutes.CONSULT) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenKundliMaker = {
                                    navigateTopLevel(JyotishRoutes.CHART)
                                },
                            )
                        }
                        composable(
                            route = JyotishRoutes.READER,
                            arguments = listOf(navArgument("chapterId") { type = NavType.StringType }),
                            enterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)) +
                                    slideInVertically(
                                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                                        initialOffsetY = { it / 28 },
                                    )
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing))
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing))
                            },
                            popExitTransition = {
                                fadeOut(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)) +
                                    slideOutVertically(
                                        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                                        targetOffsetY = { it / 32 },
                                    )
                            },
                        ) { entry ->
                            val chapterId = entry.arguments?.getString("chapterId") ?: "intro"
                            val chapter = remember(chapterId) {
                                TreatiseRepository.getChapterById(chapterId)
                            }
                            ChapterReaderScreen(
                                chapter = chapter,
                                readingPrefs = readingPrefs,
                                onBack = { navController.popBackStack() },
                                onOpenChapter = { nextId ->
                                    viewModel.markChapterOpened(nextId)
                                    navController.navigate(JyotishRoutes.reader(nextId)) {
                                        popUpTo(JyotishRoutes.READER) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(chapter.id) },
                                onToggleCompleted = { viewModel.toggleCompleted(chapter.id) },
                                onFontSizeChange = viewModel::setFontSize,
                                onThemeModeChange = viewModel::setReaderTheme,
                                onOpenLanguagePicker = { showLanguageSheet = true },
                                onQuickToggleLanguage = quickToggleHindiEnglish,
                            )
                        }
                    }
                }
            }
        }

        if (showLanguageSheet) {
            LanguageSelectorSheet(
                currentLanguage = currentLanguage,
                onSelectLanguage = viewModel::setLanguage,
                onDismiss = { showLanguageSheet = false },
            )
        }
        }
    }
}
