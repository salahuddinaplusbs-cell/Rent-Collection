package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.RentCollectRepository
import com.example.ui.*
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database, Repository, and ViewModel
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = RentCollectRepository(database.appDao())
        val viewModelFactory = RentCollectViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[RentCollectViewModel::class.java]

        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf("dashboard") }
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                // List of navigation options for the drawer
                val navItems = listOf(
                    NavigationItem("dashboard", "Dashboard", Icons.Default.Dashboard, "nav_dashboard"),
                    NavigationItem("properties", "Properties", Icons.Default.HomeWork, "nav_properties"),
                    NavigationItem("tenants", "Tenants", Icons.Default.People, "nav_tenants"),
                    NavigationItem("rent_collection", "Record Rent", Icons.AutoMirrored.Filled.ReceiptLong, "nav_rent_collection"),
                    NavigationItem("reports", "Reports", Icons.Default.Assessment, "nav_reports"),
                    NavigationItem("settings", "Settings & Tools", Icons.Default.Settings, "nav_settings")
                )

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            // Drawer Header
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(vertical = 24.dp, horizontal = 20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "RentCollect",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.5.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "Property & Rent Manager",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Drawer Items List
                            navItems.forEach { item ->
                                NavigationDrawerItem(
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, fontWeight = FontWeight.SemiBold) },
                                    selected = (currentScreen == item.route),
                                    onClick = {
                                        currentScreen = item.route
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier
                                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                                        .testTag(item.testTag)
                                )
                            }
                        }
                    }
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = when (currentScreen) {
                                            "dashboard" -> "Dashboard"
                                            "properties" -> "Manage Properties"
                                            "tenants" -> "Tenants Directory"
                                            "rent_collection" -> "Collect Rent"
                                            "reports" -> "Financial Reports"
                                            "settings" -> "Settings & Tools"
                                            else -> "RentCollect"
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("drawer_menu_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Open Drawer Menu"
                                        )
                                    }
                                },
                                actions = {
                                    if (currentScreen != "rent_collection") {
                                        IconButton(
                                            onClick = { currentScreen = "rent_collection" },
                                            modifier = Modifier.testTag("quick_pay_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Payments,
                                                contentDescription = "Collect Rent Shortcut",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                                )
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentScreen) {
                                "dashboard" -> DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToSection = { section -> currentScreen = section }
                                )
                                "properties" -> PropertiesScreen(viewModel = viewModel)
                                "tenants" -> TenantsScreen(viewModel = viewModel)
                                "rent_collection" -> RentCollectionScreen(viewModel = viewModel)
                                "reports" -> ReportsScreen(viewModel = viewModel)
                                "settings" -> SettingsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
