package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.ErrorCategory
import com.example.data.TicketType
import com.example.ui.OmsViewModel
import com.example.ui.screens.AlertsErrorTicketsScreen
import com.example.ui.screens.CompanyListScreen
import com.example.ui.screens.DashboardHomeScreen
import com.example.ui.screens.DeliveryOtpScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.ListingsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingLoginScreen
import com.example.ui.screens.OrdersPipelineScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.PlatformsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ReturnsOverviewScreen
import com.example.ui.screens.ScannerAndWrongReturnsScreen
import com.example.ui.screens.SupportChatScreen
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.WisdomOmsTheme
import kotlinx.serialization.Serializable

@Serializable object RouteDashboard
@Serializable object RouteCompanyList
@Serializable object RoutePlatforms
@Serializable data class RouteOrdersPipeline(val filterKey: String)
@Serializable data class RouteScanner(val mode: String)
@Serializable data class RouteDeliveryOtp(val isFlipkart: Boolean)
@Serializable object RoutePayments
@Serializable object RouteAlerts
@Serializable object RouteReports
@Serializable object RouteInventory
@Serializable object RouteListings
@Serializable object RouteReturns
@Serializable object RouteNotifications
@Serializable object RouteSupport

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WisdomOmsTheme {
                WisdomOmsApp()
            }
        }
    }
}

@Composable
fun WisdomOmsApp(viewModel: OmsViewModel = viewModel()) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val phoneNumber by viewModel.phoneNumber.collectAsStateWithLifecycle()
    val stores by viewModel.stores.collectAsStateWithLifecycle()
    val inventory by viewModel.inventory.collectAsStateWithLifecycle()
    val filteredOrders by viewModel.filteredOrders.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val supportMessages by viewModel.supportMessages.collectAsStateWithLifecycle()
    val scanOutcome by viewModel.scanOutcome.collectAsStateWithLifecycle()
    val scannedHistory by viewModel.scannedHistory.collectAsStateWithLifecycle()
    val picklistPreview by viewModel.picklistPreview.collectAsStateWithLifecycle()
    val labelsPreviewOrders by viewModel.labelsPreviewOrders.collectAsStateWithLifecycle()
    val latestTicket by viewModel.latestRaisedTicket.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!isLoggedIn) {
            OnboardingLoginScreen(
                selectedLanguage = selectedLanguage,
                onSelectLanguage = viewModel::setLanguage,
                onLoginSuccess = viewModel::completeLogin
            )
        } else {
            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = RouteDashboard
            ) {
                composable<RouteDashboard> {
                    DashboardHomeScreen(
                        metrics = metrics,
                        selectedLanguage = selectedLanguage,
                        activeStoresCount = stores.count { it.isSelected },
                        unreadNotificationCount = notifications.size,
                        phoneNumber = phoneNumber,
                        onSelectLanguage = viewModel::setLanguage,
                        onSyncClick = { viewModel.syncStores() },
                        onOpenNotifications = { navController.navigate(RouteNotifications) },
                        onOpenStores = { navController.navigate(RouteCompanyList) },
                        onOpenDeliveryOtp = { isFk -> navController.navigate(RouteDeliveryOtp(isFk)) },
                        onOpenOrdersPipeline = { key -> navController.navigate(RouteOrdersPipeline(key)) },
                        onOpenSearch = { navController.navigate(RouteOrdersPipeline("SEARCH")) },
                        onOpenPayments = { navController.navigate(RoutePayments) },
                        onOpenAlerts = { navController.navigate(RouteAlerts) },
                        onOpenScan = { mode ->
                            viewModel.clearScanSession()
                            navController.navigate(RouteScanner(mode))
                        },
                        onOpenListings = { navController.navigate(RouteListings) },
                        onOpenReturns = { navController.navigate(RouteReturns) },
                        onOpenInventory = { navController.navigate(RouteInventory) },
                        onOpenReports = { navController.navigate(RouteReports) },
                        onOpenSupport = { navController.navigate(RouteSupport) },
                        onLogout = viewModel::logout
                    )
                }

                composable<RouteCompanyList> {
                    CompanyListScreen(
                        stores = stores,
                        onToggleStore = viewModel::toggleStore,
                        onAddStoreClick = { navController.navigate(RoutePlatforms) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RoutePlatforms> {
                    PlatformsScreen(
                        onConnectStore = viewModel::connectStore,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteOrdersPipeline> { backStackEntry ->
                    val route = backStackEntry.toRoute<RouteOrdersPipeline>()
                    OrdersPipelineScreen(
                        filterKey = route.filterKey,
                        allOrders = filteredOrders,
                        stores = stores,
                        inventory = inventory,
                        picklistPreview = picklistPreview,
                        labelsPreviewOrders = labelsPreviewOrders,
                        onOpenPicklistPreview = viewModel::openPicklistPreview,
                        onDismissPicklistPreview = viewModel::dismissPicklistPreview,
                        onAcceptOrders = { orders ->
                            viewModel.acceptOrders(orders) {
                                navController.navigate(RouteNotifications)
                            }
                        },
                        onDownloadLabels = viewModel::downloadLabels,
                        onDismissLabelsPreview = viewModel::dismissLabelsPreview,
                        onMarkRtd = viewModel::markRtd,
                        onRefresh = viewModel::syncStores,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteScanner> { backStackEntry ->
                    val route = backStackEntry.toRoute<RouteScanner>()
                    ScannerAndWrongReturnsScreen(
                        mode = route.mode,
                        allOrders = allOrders,
                        scanOutcome = scanOutcome,
                        scannedHistory = scannedHistory,
                        latestTicket = latestTicket,
                        onScanCode = viewModel::processScanCode,
                        onLinkPacket = viewModel::linkPacketToScannedOrder,
                        onDismissScanOutcome = viewModel::dismissScanOutcome,
                        onRaiseWrongReturnTicket = viewModel::raiseWrongReturnTicket,
                        onDismissTicketDialog = viewModel::dismissTicketDialog,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteDeliveryOtp> { backStackEntry ->
                    val route = backStackEntry.toRoute<RouteDeliveryOtp>()
                    DeliveryOtpScreen(
                        isFlipkart = route.isFlipkart,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RoutePayments> {
                    PaymentsScreen(
                        orders = filteredOrders,
                        tickets = tickets,
                        latestTicket = latestTicket,
                        onRaisePaymentTicket = { order ->
                            viewModel.raiseQuickOrderTicket(
                                order = order,
                                ticketType = TicketType.PAYMENT_ISSUE,
                                reason = "Unpaid / Short Payment Claim"
                            )
                        },
                        onDismissTicketDialog = viewModel::dismissTicketDialog,
                        onRefresh = viewModel::syncStores,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteAlerts> {
                    AlertsErrorTicketsScreen(
                        orders = filteredOrders,
                        tickets = tickets,
                        latestTicket = latestTicket,
                        onRaiseOrderErrorTicket = { order ->
                            val type = when (order.errorCategoryEnum) {
                                ErrorCategory.ERROR_DISPATCH -> TicketType.ERROR_DISPATCH
                                ErrorCategory.PAYMENT_ISSUE -> TicketType.PAYMENT_ISSUE
                                else -> TicketType.ERROR_RETURN
                            }
                            viewModel.raiseQuickOrderTicket(
                                order = order,
                                ticketType = type,
                                reason = order.errorNote.ifBlank { "Marketplace SLA Alert" }
                            )
                        },
                        onDismissTicketDialog = viewModel::dismissTicketDialog,
                        onRefresh = viewModel::syncStores,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteReports> {
                    ReportsScreen(
                        orders = filteredOrders,
                        onRefresh = viewModel::syncStores,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteInventory> {
                    InventoryScreen(
                        inventory = inventory,
                        onAdjustStock = viewModel::adjustStock,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteListings> {
                    ListingsScreen(
                        inventory = inventory,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteReturns> {
                    ReturnsOverviewScreen(
                        orders = filteredOrders,
                        onScanReturnsClick = {
                            viewModel.clearScanSession()
                            navController.navigate(RouteScanner("RETURNS"))
                        },
                        onWrongReturnsClick = {
                            viewModel.clearScanSession()
                            navController.navigate(RouteScanner("WRONG_RETURNS"))
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteNotifications> {
                    NotificationsScreen(
                        notifications = notifications,
                        onRefresh = viewModel::syncStores,
                        onClearAll = viewModel::clearNotifications,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<RouteSupport> {
                    SupportChatScreen(
                        messages = supportMessages,
                        phoneNumber = phoneNumber,
                        onSendMessage = viewModel::sendSupportMessage,
                        onRequestCallback = viewModel::requestCallback,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(12.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = ProfitGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}
