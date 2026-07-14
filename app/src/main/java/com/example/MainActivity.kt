package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.Screen
import com.example.ui.ToplandViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MemberScreen
import com.example.ui.screens.PosScreen
import com.example.ui.screens.WarehouseScreen
import com.example.ui.screens.CartScreen
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import com.example.ui.theme.*

import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent() {
    val viewModel: ToplandViewModel = viewModel()
    val activeScreen by viewModel.activeScreen.collectAsState()
    val cartSummary by viewModel.cartSummary.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Collect Toast notifications from ViewModel
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_topland_logo),
                                contentDescription = "Topland Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ท็อปแลนด์อาเขต",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = ToplandPurple
                                )
                                Text(
                                    text = "TOPLAND ARCADE • ค้าปลีกและส่งครบวงจร",
                                    fontSize = 9.sp,
                                    color = ToplandTextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Branch status
                        Box(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .background(ToplandRedContainer, RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "สาขาสำนักงานใหญ่ 🟢",
                                color = ToplandRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = ToplandPurple
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = activeScreen == Screen.POS,
                    onClick = { viewModel.setScreen(Screen.POS) },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == Screen.POS) Icons.Default.PointOfSale else Icons.Outlined.PointOfSale,
                            contentDescription = "POS หน้าร้าน"
                        )
                    },
                    label = { Text("POS หน้าร้าน", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ToplandPurple,
                        selectedTextColor = ToplandPurple,
                        indicatorColor = ToplandPurpleContainer,
                        unselectedIconColor = ToplandTextSecondary,
                        unselectedTextColor = ToplandTextSecondary
                    )
                )

                NavigationBarItem(
                    selected = activeScreen == Screen.CART,
                    onClick = { viewModel.setScreen(Screen.CART) },
                    icon = {
                        val cartItemCount = cartSummary.totalQuantity
                        BadgedBox(
                            badge = {
                                if (cartItemCount > 0) {
                                    Badge(
                                        containerColor = ToplandRed,
                                        contentColor = Color.White
                                    ) {
                                        Text("$cartItemCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (activeScreen == Screen.CART) Icons.Default.ShoppingCart else Icons.Outlined.ShoppingCart,
                                contentDescription = "ตะกร้าสินค้า"
                            )
                        }
                    },
                    label = { Text("ตะกร้าสินค้า", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ToplandPurple,
                        selectedTextColor = ToplandPurple,
                        indicatorColor = ToplandPurpleContainer,
                        unselectedIconColor = ToplandTextSecondary,
                        unselectedTextColor = ToplandTextSecondary
                    )
                )

                NavigationBarItem(
                    selected = activeScreen == Screen.WAREHOUSE,
                    onClick = { viewModel.setScreen(Screen.WAREHOUSE) },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == Screen.WAREHOUSE) Icons.Default.Inventory else Icons.Outlined.Inventory,
                            contentDescription = "คลังออนไลน์"
                        )
                    },
                    label = { Text("คลังออนไลน์", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ToplandPurple,
                        selectedTextColor = ToplandPurple,
                        indicatorColor = ToplandPurpleContainer,
                        unselectedIconColor = ToplandTextSecondary,
                        unselectedTextColor = ToplandTextSecondary
                    )
                )

                NavigationBarItem(
                    selected = activeScreen == Screen.DASHBOARD,
                    onClick = { viewModel.setScreen(Screen.DASHBOARD) },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == Screen.DASHBOARD) Icons.Default.Analytics else Icons.Outlined.Analytics,
                            contentDescription = "แดชบอร์ด"
                        )
                    },
                    label = { Text("แดชบอร์ด", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ToplandPurple,
                        selectedTextColor = ToplandPurple,
                        indicatorColor = ToplandPurpleContainer,
                        unselectedIconColor = ToplandTextSecondary,
                        unselectedTextColor = ToplandTextSecondary
                    )
                )

                NavigationBarItem(
                    selected = activeScreen == Screen.MEMBER,
                    onClick = { viewModel.setScreen(Screen.MEMBER) },
                    icon = {
                        Icon(
                            imageVector = if (activeScreen == Screen.MEMBER) Icons.Default.People else Icons.Outlined.People,
                            contentDescription = "สมาชิกลิงก์ไลน์"
                        )
                    },
                    label = { Text("เอ ที พอยต์", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ToplandPurple,
                        selectedTextColor = ToplandPurple,
                        indicatorColor = ToplandPurpleContainer,
                        unselectedIconColor = ToplandTextSecondary,
                        unselectedTextColor = ToplandTextSecondary
                    )
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ToplandBackground)
        ) {
            when (activeScreen) {
                Screen.POS -> PosScreen(viewModel = viewModel)
                Screen.CART -> CartScreen(viewModel = viewModel)
                Screen.WAREHOUSE -> WarehouseScreen(viewModel = viewModel)
                Screen.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                Screen.MEMBER -> MemberScreen(viewModel = viewModel)
            }
        }
    }
}
