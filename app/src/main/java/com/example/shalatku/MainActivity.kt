package com.example.shalatku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home as HomeIcon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.shalatku.data.DatabaseProvider
import com.example.shalatku.data.LocationProvider
import com.example.shalatku.data.SalatKuSettingsRepository
import com.example.shalatku.ui.theme.ShalatkuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShalatkuTheme {
                ShalatkuApp()
            }
        }
    }
}

fun getPrayerByName(prayers: List<Prayer>, name: String): Prayer? {
    return prayers.find { it.name == name }
}

fun NavController.navigateToTopLevel(destination: Any) {
    navigate(destination) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun ShalatkuApp(
    viewModel: SalatKuViewModel = run {
        val context = LocalContext.current
        viewModel(factory = viewModelFactory {
            initializer {
                SalatKuViewModel(
                    dao = DatabaseProvider.getDatabase(context).prayerLogDao(),
                    settingsRepository = SalatKuSettingsRepository(context.applicationContext),
                    locationProvider = LocationProvider(context.applicationContext)
                )
            }
        })
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentDestination?.hasRoute<Home>() == true,
                    onClick = { navController.navigateToTopLevel(Home) },
                    icon = { Icon(Icons.Default.HomeIcon, contentDescription = null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = currentDestination?.hasRoute<Tracker>() == true,
                    onClick = { navController.navigateToTopLevel(Tracker) },
                    icon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                    label = { Text("Tracker") }
                )
                NavigationBarItem(
                    selected = currentDestination?.hasRoute<Tasbih>() == true,
                    onClick = { navController.navigateToTopLevel(Tasbih) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("Tasbih") }
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        NavHost(
            navController = navController,
            startDestination = Home,
            modifier = contentModifier
        ) {
            composable<Home> {
                HomeScreen(
                    prayers = uiState.prayers,
                    prayerTimes = uiState.prayerTimes,
                    onRefreshPrayerTimes = viewModel::loadPrayerTimes,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    reminder = uiState.reminder,
                    qiblaDirection = uiState.qiblaDirection,
                    onLoad = { viewModel.loadPrayers() },
                    onLoadWithError = { viewModel.loadPrayers(shouldFail = true) },
                    onCancel = viewModel::cancelLoading
                )
            }
            composable<Tracker> {
                TrackerScreen(
                    prayers = uiState.prayers,
                    donePrayers = uiState.donePrayers,
                    doneCount = uiState.doneCount,
                    onToggle = viewModel::togglePrayer,
                    onClear = viewModel::clearPrayers,
                    onPrayerClick = { name -> navController.navigate(PrayerDetail(name)) }
                )
            }
            composable<Tasbih> {
                TasbihScreen(
                    count = uiState.tasbihCount,
                    rounds = uiState.completedRounds,
                    roundSize = uiState.roundSize,
                    onIncrement = viewModel::incrementTasbih,
                    onReset = viewModel::resetTasbih,
                    onSelectRoundSize = viewModel::setRoundSize
                )
            }
            composable<PrayerDetail> { backStackEntry ->
                val route = backStackEntry.toRoute<PrayerDetail>()
                PrayerDetailScreen(
                    prayer = getPrayerByName(uiState.prayers, route.name),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
