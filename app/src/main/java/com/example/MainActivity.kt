package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.UserRole
import com.example.ui.BiteWiseViewModel
import com.example.ui.ScreenTab
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.FoodCourtMapScreen
import com.example.ui.screens.GroupCartScreen
import com.example.ui.screens.MallsScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.SignUpScreen
import com.example.ui.screens.dashboard.MallAdminDashboardScreen
import com.example.ui.screens.dashboard.VendorDashboardScreen
import com.example.ui.theme.BiteWiseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BiteWiseTheme {
                BiteWiseRoot()
            }
        }
    }
}

@Composable
fun BiteWiseRoot(
    viewModel: BiteWiseViewModel = viewModel()
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    // Strict Auth Gate: zero guest access
    if (currentUser == null) {
        if (uiState.isSignUpMode) {
            BackHandler { viewModel.setSignUpMode(false) }
            SignUpScreen(viewModel = viewModel)
        } else {
            LoginScreen(viewModel = viewModel)
        }
    } else {
        // Authenticated Session: Route by Role
        when (currentUser!!.role) {
            UserRole.MALL_ADMIN -> {
                BackHandler { viewModel.logout() }
                MallAdminDashboardScreen(viewModel = viewModel)
            }
            UserRole.FOOD_VENDOR -> {
                BackHandler { viewModel.logout() }
                VendorDashboardScreen(viewModel = viewModel)
            }
            UserRole.CUSTOMER -> {
                CustomerAppScaffold(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerAppScaffold(
    viewModel: BiteWiseViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val cartItems by viewModel.groupCart.collectAsState()
    val totalCartCount = cartItems.sumOf { it.quantity }

    var showMallMenu by remember { mutableStateOf(false) }

    BackHandler(enabled = uiState.currentTab != ScreenTab.EXPLORE) {
        viewModel.selectTab(ScreenTab.EXPLORE)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { showMallMenu = true }
                            .testTag("mall_selector_dropdown_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.LocationCity,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = uiState.selectedMall?.name ?: "BiteWise",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Select Mall",
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showMallMenu,
                                onDismissRequest = { showMallMenu = false }
                            ) {
                                uiState.malls.forEach { mall ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "${mall.name} (${mall.city})",
                                                fontWeight = if (mall.id == uiState.selectedMall?.id) FontWeight.Bold else FontWeight.Normal,
                                                color = if (mall.id == uiState.selectedMall?.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            viewModel.selectMall(mall)
                                            showMallMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                actions = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentUser?.name?.split(" ")?.firstOrNull() ?: "Diner",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.testTag("customer_logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "Log Out",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("bottom_navigation_bar"),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = uiState.currentTab == ScreenTab.EXPLORE,
                    onClick = { viewModel.selectTab(ScreenTab.EXPLORE) },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = "Food Courts") },
                    label = { Text("Food Courts", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_explore")
                )

                NavigationBarItem(
                    selected = uiState.currentTab == ScreenTab.COMPARE,
                    onClick = { viewModel.selectTab(ScreenTab.COMPARE) },
                    icon = { Icon(Icons.Default.CompareArrows, contentDescription = "Compare") },
                    label = { Text("Compare", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_compare")
                )

                NavigationBarItem(
                    selected = uiState.currentTab == ScreenTab.MAP,
                    onClick = { viewModel.selectTab(ScreenTab.MAP) },
                    icon = { Icon(Icons.Default.Map, contentDescription = "Floor Map") },
                    label = { Text("Floor Map", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_map")
                )

                NavigationBarItem(
                    selected = uiState.currentTab == ScreenTab.TRAY,
                    onClick = { viewModel.selectTab(ScreenTab.TRAY) },
                    icon = {
                        if (totalCartCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                        Text("$totalCartCount")
                                    }
                                }
                            ) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = "Split Tray")
                            }
                        } else {
                            Icon(Icons.Default.ShoppingBag, contentDescription = "Split Tray")
                        }
                    },
                    label = { Text("Split Tray", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tray")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentTab) {
                ScreenTab.EXPLORE -> MallsScreen(viewModel = viewModel)
                ScreenTab.COMPARE -> CompareScreen(viewModel = viewModel)
                ScreenTab.MAP -> FoodCourtMapScreen(viewModel = viewModel)
                ScreenTab.TRAY -> GroupCartScreen(viewModel = viewModel)
            }
        }
    }
}
