package com.example.nammamistri.ui.site

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nammamistri.ui.calculator.CalculatorScreen
import com.example.nammamistri.ui.labor.LaborDiaryScreen
import com.example.nammamistri.ui.photos.SitePhotosScreen
import com.example.nammamistri.ui.rates.StandardRatesScreen

private enum class DashboardTab(val label: String, val icon: ImageVector) {
    CALCULATOR("Calculator", Icons.Default.Calculate),
    TEAM("Team", Icons.Default.People),
    PHOTOS("Photos", Icons.Default.PhotoCamera),
    RATES("Rates", Icons.Default.AttachMoney)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteDashboardScreen(
    siteId: Long,
    onBack: () -> Unit,
    viewModel: SiteDashboardViewModel = viewModel()
) {
    val site by viewModel.site.collectAsState()
    var selectedTab by remember { mutableStateOf(DashboardTab.CALCULATOR) }

    LaunchedEffect(siteId) {
        viewModel.loadSite(siteId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            site?.name ?: "Loading...",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        site?.address?.takeIf { it.isNotEmpty() }?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                DashboardTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                tab.label,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                DashboardTab.CALCULATOR -> CalculatorScreen(siteId = siteId)
                DashboardTab.TEAM -> LaborDiaryScreen(siteId = siteId)
                DashboardTab.PHOTOS -> SitePhotosScreen(siteId = siteId)
                DashboardTab.RATES -> StandardRatesScreen()
            }
        }
    }
}
