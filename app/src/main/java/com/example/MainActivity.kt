package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.WellManagementTheme
import com.example.ui.viewmodel.WellViewModel

sealed class NavigationItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : NavigationItem("home", "الرئيسية", Icons.Default.Home)
    object Clients : NavigationItem("clients", "العملاء", Icons.Default.People)
    object Tankers : NavigationItem("tankers", "الوايتات", Icons.Default.LocalShipping)
    object Reports : NavigationItem("reports", "تقارير", Icons.Default.Assessment)
    object Vault : NavigationItem("vault", "الصندوق", Icons.Default.AccountBalanceWallet)
    object Vouchers : NavigationItem("vouchers", "سند", Icons.Default.ReceiptLong)
}

class MainActivity : ComponentActivity() {

    private val viewModel: WellViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var darkTheme by remember { mutableStateOf(false) }
            WellManagementTheme(darkTheme = darkTheme) {
                MainAppContent(
                    viewModel = viewModel,
                    darkTheme = darkTheme,
                    onToggleTheme = { darkTheme = !darkTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(
    viewModel: WellViewModel,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var currentRoute by remember { mutableStateOf("home") }

    var showAddClientDialog by remember { mutableStateOf(false) }
    var showAddTankerDialog by remember { mutableStateOf(false) }
    var showAddDeliveryDialog by remember { mutableStateOf(false) }
    var showAddVoucherDialog by remember { mutableStateOf(false) }

    val clients by viewModel.clients.collectAsState()
    val tankers by viewModel.tankers.collectAsState()

    val navItems = listOf(
        NavigationItem.Home,
        NavigationItem.Clients,
        NavigationItem.Tankers,
        NavigationItem.Vault,
        NavigationItem.Vouchers,
        NavigationItem.Reports
    )

    val currentTitle = when (currentRoute) {
        "home" -> "إدارة الآبار"
        "clients" -> "إدارة العملاء"
        "tankers" -> "صهاريج الوايتات"
        "reports" -> "التقارير والمؤشرات"
        "vault" -> "الصندوق المالي"
        "vouchers" -> "السندات الرسمية"
        else -> "إدارة الآبار"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column {
                        Text(
                            text = currentTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "تغيير المظهر"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                navItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentRoute = item.route },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag("nav_${item.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentRoute, label = "screen_transition") { route ->
                when (route) {
                    "home" -> HomeScreen(
                        viewModel = viewModel,
                        onNavigateToSection = { currentRoute = it },
                        onOpenNewDelivery = { showAddDeliveryDialog = true },
                        onOpenNewVoucher = { showAddVoucherDialog = true },
                        onOpenNewClient = { showAddClientDialog = true }
                    )
                    "clients" -> ClientsScreen(
                        viewModel = viewModel,
                        onOpenAddClient = { showAddClientDialog = true }
                    )
                    "tankers" -> TankersScreen(
                        viewModel = viewModel,
                        onOpenAddDelivery = { showAddDeliveryDialog = true },
                        onOpenAddTanker = { showAddTankerDialog = true }
                    )
                    "reports" -> ReportsScreen(viewModel = viewModel)
                    "vault" -> VaultScreen(viewModel = viewModel)
                    "vouchers" -> VouchersScreen(
                        viewModel = viewModel,
                        onOpenAddVoucher = { showAddVoucherDialog = true }
                    )
                }
            }
        }
    }

    // Modal Creation Dialogs
    if (showAddClientDialog) {
        AddClientDialog(
            onDismiss = { showAddClientDialog = false },
            onConfirm = { name, phone, address, notes, bal ->
                viewModel.addClient(name, phone, address, notes, bal)
                showAddClientDialog = false
            }
        )
    }

    if (showAddTankerDialog) {
        AddTankerDialog(
            onDismiss = { showAddTankerDialog = false },
            onConfirm = { driver, plate, phone, cap ->
                viewModel.addTanker(driver, plate, phone, cap)
                showAddTankerDialog = false
            }
        )
    }

    if (showAddDeliveryDialog) {
        AddDeliveryDialog(
            clients = clients,
            tankers = tankers,
            onDismiss = { showAddDeliveryDialog = false },
            onConfirm = { cId, cName, tId, tDriver, vol, prc, paid, notes ->
                viewModel.addWaterDelivery(cId, cName, tId, tDriver, vol, prc, paid, notes)
                showAddDeliveryDialog = false
            }
        )
    }

    if (showAddVoucherDialog) {
        AddVoucherDialog(
            clients = clients,
            onDismiss = { showAddVoucherDialog = false },
            onConfirm = { type, cId, cName, amt, cat, method, notes ->
                viewModel.addVoucher(type, cId, cName, amt, cat, method, notes)
                showAddVoucherDialog = false
            }
        )
    }
}
