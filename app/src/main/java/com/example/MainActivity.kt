package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.WeatherDatabase
import com.example.data.WeatherRepository
import com.example.ui.WeatherViewModel
import com.example.ui.WeatherViewModelFactory
import com.example.ui.Localization
import com.example.ui.AppLanguage
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: WeatherViewModel

    private val requestLocationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            findAndSelectUserLocation()
        } else {
            Log.d("MainActivity", "Permissions declined. Falling back to default.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize local-first offline Room database
        val database = WeatherDatabase.getDatabase(applicationContext)
        val repository = WeatherRepository(database.weatherDao())

        // Create ViewModel through standard constructor Factory
        viewModel = ViewModelProvider(
            this,
            WeatherViewModelFactory(application, repository)
        )[WeatherViewModel::class.java]

        // Start location lookup on app launch if permissions are already granted
        if (hasLocationPermission()) {
            findAndSelectUserLocation()
        } else {
            requestLocationPermission()
        }

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                val language by viewModel.currentLanguage.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            val items = listOf(
                                NavigationItem("dashboard", Localization.get("tab_dashboard", language), Icons.Default.Cloud),
                                NavigationItem("townships", Localization.get("tab_search", language), Icons.Default.Search),
                                NavigationItem("traffic", Localization.get("tab_traffic", language), Icons.Default.Navigation),
                                NavigationItem("analytics", Localization.get("tab_charts", language), Icons.Default.BarChart),
                                NavigationItem("alerts", Localization.get("tab_alerts", language), Icons.Default.Warning)
                            )

                            items.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("dashboard") {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToMap = { navController.navigate("traffic") },
                                onNavigateToAnalytics = { navController.navigate("analytics") }
                            )
                        }
                        composable("townships") {
                            TownshipsScreen(
                                viewModel = viewModel,
                                onNavigateToDashboard = { navController.navigate("dashboard") }
                            )
                        }
                        composable("traffic") {
                            TrafficMapScreen(viewModel = viewModel)
                        }
                        composable("analytics") {
                            AnalyticsScreen(viewModel = viewModel)
                        }
                        composable("alerts") {
                            AlertsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun requestLocationPermission() {
        requestLocationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    fun requestLocationAndSelect() {
        if (hasLocationPermission()) {
            findAndSelectUserLocation()
        } else {
            requestLocationPermission()
        }
    }

    fun findAndSelectUserLocation() {
        viewModel.setDetectingLocation(true)
        try {
            val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val hasGps = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val hasNetwork = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

            var bestLocation: Location? = null
            
            // Check last known locations
            if (hasGps) {
                bestLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }
            if (bestLocation == null && hasNetwork) {
                bestLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            }

            if (bestLocation != null) {
                viewModel.selectNearestTownship(bestLocation.latitude, bestLocation.longitude)
                viewModel.setDetectingLocation(false)
            } else if (hasGps || hasNetwork) {
                // If last known is null, request a fresh single update
                val provider = if (hasNetwork) LocationManager.NETWORK_PROVIDER else LocationManager.GPS_PROVIDER
                
                locationManager.requestLocationUpdates(
                    provider,
                    0L,
                    0f,
                    object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            viewModel.selectNearestTownship(location.latitude, location.longitude)
                            locationManager.removeUpdates(this)
                            viewModel.setDetectingLocation(false)
                        }
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    },
                    mainLooper
                )
            } else {
                viewModel.setDetectingLocation(false)
                Log.d("MainActivity", "No GPS or network location providers enabled.")
            }
        } catch (e: SecurityException) {
            viewModel.setDetectingLocation(false)
            Log.e("MainActivity", "Location permission denied: ${e.message}")
        } catch (e: Exception) {
            viewModel.setDetectingLocation(false)
            Log.e("MainActivity", "Error retrieving location: ${e.message}")
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
