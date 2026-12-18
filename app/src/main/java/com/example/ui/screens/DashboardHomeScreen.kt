package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppStrings
import com.example.ui.DashboardMetrics
import com.example.ui.components.WisdomBrandMark
import com.example.ui.theme.AlertRed
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DarkTileBg
import com.example.ui.theme.FlipkartBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ScanAmber
import com.example.ui.theme.ScanBlue
import com.example.ui.theme.ScanGreen
import com.example.ui.theme.ScanPink
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WisdomIndigo
import com.example.ui.theme.WisdomLavenderBorder
import com.example.ui.theme.WisdomLavenderSurface
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardHomeScreen(
    metrics: DashboardMetrics,
    selectedLanguage: String,
    activeStoresCount: Int,
    unreadNotificationCount: Int,
    phoneNumber: String,
    onSelectLanguage: (String) -> Unit,
    onSyncClick: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenStores: () -> Unit,
    onOpenDeliveryOtp: (isFlipkart: Boolean) -> Unit,
    onOpenOrdersPipeline: (filterKey: String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenScan: (mode: String) -> Unit,
    onOpenListings: () -> Unit,
    onOpenReturns: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSupport: () -> Unit,
    onLogout: () -> Unit
) {
    val copy = remember(selectedLanguage) { AppStrings.forLanguage(selectedLanguage) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showTileGuide by remember { mutableStateOf(false) }
    var showDemoLauncher by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WisdomBrandMark(size = 34.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Quick_OMS",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "+91 $phoneNumber",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = TextMuted
                            )
                        }
                    }
                }
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                NavigationDrawerItem(
                    label = { Text("My Stores ($activeStoresCount connected)") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenStores()
                    },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Listings") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenListings()
                    },
                    icon = { Icon(Icons.Default.ListAlt, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Inventory (Godown)") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenInventory()
                    },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Payments & Recon") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenPayments()
                    },
                    icon = { Icon(Icons.Default.CurrencyRupee, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Reports") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenReports()
                    },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = null) }
                )
                NavigationDrawerItem(
                    label = { Text("Quick_OMS Support") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenSupport()
                    },
                    icon = { Icon(Icons.Default.HeadsetMic, contentDescription = null) }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = "App Language",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("English", "हिंदी", "ગુજરાતી", "Hinglish").forEach { lang ->
                        val active = lang == selectedLanguage
                        Surface(
                            onClick = { onSelectLanguage(lang) },
                            color = if (active) WisdomIndigo else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (active) WisdomIndigo else BorderLight)
                        ) {
                            Text(
                                text = lang,
                                color = if (active) Color.White else TextPrimary,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                NavigationDrawerItem(
                    label = { Text("Logout", color = AlertRed) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onLogout()
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = AlertRed) }
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            containerColor = SurfaceBackground,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "OMS",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                onClick = { showDemoLauncher = true },
                                color = WisdomLavenderSurface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, WisdomLavenderBorder),
                                modifier = Modifier.testTag("demo_launcher_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Demo Launcher",
                                        tint = WisdomIndigo,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = "Demo",
                                        color = WisdomIndigo,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onOpenSupport, modifier = Modifier.testTag("support_chat_button")) {
                            Icon(Icons.Default.HeadsetMic, contentDescription = "Support")
                        }
                        IconButton(onClick = onSyncClick, modifier = Modifier.testTag("sync_button")) {
                            Icon(Icons.Default.Sync, contentDescription = "Sync Orders")
                        }
                        IconButton(onClick = onOpenNotifications, modifier = Modifier.testTag("notifications_button")) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationCount > 0) {
                                        Badge(containerColor = WisdomIndigo) {
                                            Text(unreadNotificationCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                            }
                        }
                        IconButton(onClick = onOpenSearch) {
                            Icon(Icons.Default.Search, contentDescription = "Search Orders")
                        }
                        IconButton(onClick = onOpenStores, modifier = Modifier.testTag("stores_button")) {
                            BadgedBox(
                                badge = {
                                    Badge(containerColor = AlertRed) {
                                        Text(activeStoresCount.toString())
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = "My Stores")
                            }
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    // Stats line: Data | RET | RTO
                    Text(
                        text = "Data: ${metrics.totalDataCount}   RET: ${metrics.returnPercent}%   RTO: ${metrics.rtoPercent}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    // Delivery OTP + Flipkart Handover OTP pill buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = { onOpenDeliveryOtp(false) },
                            color = Color(0xFF7C3AED),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(0.95f)
                                .height(48.dp)
                                .testTag("delivery_otp_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Delivery OTP",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = { onOpenDeliveryOtp(true) },
                            color = FlipkartBlue,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("flipkart_otp_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFACC15)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("f", color = FlipkartBlue, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Flipkart Handover OTP",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 4x4 Dashboard Metric Tiles Grid
                    // Row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardTile(
                            countText = metrics.upcomingCount.toString(),
                            label = copy.upcoming,
                            isLavenderHighlight = true,
                            onClick = { onOpenOrdersPipeline("UPCOMING") },
                            modifier = Modifier.weight(1f).testTag("tile_upcoming")
                        )
                        DashboardTile(
                            countText = metrics.pendingCount.toString(),
                            label = copy.pending,
                            onClick = { onOpenOrdersPipeline("PENDING") },
                            modifier = Modifier.weight(1f).testTag("tile_pending")
                        )
                        DashboardTile(
                            countText = metrics.acceptedCount.toString(),
                            label = copy.accepted,
                            onClick = { onOpenOrdersPipeline("ACCEPTED") },
                            modifier = Modifier.weight(1f).testTag("tile_accepted")
                        )
                        DashboardTile(
                            countText = metrics.labelsCount.toString(),
                            label = copy.labels,
                            onClick = { onOpenOrdersPipeline("LABELS") },
                            modifier = Modifier.weight(1f).testTag("tile_labels")
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Row 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardTile(
                            countText = metrics.packedCount.toString(),
                            label = copy.packed,
                            onClick = { onOpenOrdersPipeline("PACKED") },
                            modifier = Modifier.weight(1f).testTag("tile_packed")
                        )
                        DashboardTile(
                            countText = metrics.rtdCount.toString(),
                            label = copy.rtd,
                            onClick = { onOpenOrdersPipeline("RTD") },
                            modifier = Modifier.weight(1f).testTag("tile_rtd")
                        )
                        DashboardTile(
                            countText = metrics.pickupDoneCount.toString(),
                            label = copy.pickupDone,
                            isLavenderHighlight = true,
                            onClick = { onOpenOrdersPipeline("PICKUP_DONE") },
                            modifier = Modifier.weight(1f).testTag("tile_pickup_done")
                        )
                        DashboardTile(
                            countText = metrics.shippedCount.toString(),
                            label = copy.shipped,
                            onClick = { onOpenOrdersPipeline("SHIPPED") },
                            modifier = Modifier.weight(1f).testTag("tile_shipped")
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Row 3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardTile(
                            countText = metrics.cancelledCount.toString(),
                            label = copy.cancelled,
                            onClick = { onOpenOrdersPipeline("CANCELLED") },
                            modifier = Modifier.weight(1f).testTag("tile_cancelled")
                        )
                        DashboardTile(
                            countText = metrics.todayDispatchedCount.toString(),
                            label = copy.todayDispatched,
                            onClick = { onOpenOrdersPipeline("TODAY_DISPATCHED") },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardTile(
                            countText = metrics.todayReceivedCount.toString(),
                            label = copy.todayReceived,
                            onClick = { onOpenOrdersPipeline("TODAY_RECEIVED") },
                            modifier = Modifier.weight(1f)
                        )
                        DashboardTile(
                            countText = metrics.returnsPendingCount.toString(),
                            label = copy.returnsPending,
                            onClick = { onOpenOrdersPipeline("RETURN_PENDING") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Row 4
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardTile(
                            countText = metrics.unpaidCount.toString(),
                            label = copy.unpaid,
                            onClick = onOpenPayments,
                            modifier = Modifier.weight(1f).testTag("tile_unpaid")
                        )
                        // Dark Search Tile
                        Surface(
                            onClick = onOpenSearch,
                            color = DarkTileBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(82.dp)
                                .testTag("tile_search")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = copy.search,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        DashboardTile(
                            countText = "${metrics.recoveredAmount}\n(${metrics.recoveredClaimsCount})",
                            label = copy.recoveredAmt,
                            onClick = onOpenPayments,
                            modifier = Modifier.weight(1f)
                        )
                        DashboardTile(
                            countText = metrics.alertsCount.toString(),
                            label = copy.alerts,
                            countColor = if (metrics.alertsCount > 0) AlertRed else TextPrimary,
                            onClick = onOpenAlerts,
                            modifier = Modifier.weight(1f).testTag("tile_alerts")
                        )
                    }

                    // What do these tiles mean?
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTileGuide = true }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = null,
                            tint = WisdomIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "What do these tiles mean?",
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // 4 Colorful Scan Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScanActionButton(
                            label = copy.scanDispatched,
                            bgColor = ScanBlue,
                            textColor = Color.White,
                            onClick = { onOpenScan("DISPATCH") },
                            modifier = Modifier.weight(1f).testTag("btn_scan_dispatched")
                        )
                        ScanActionButton(
                            label = copy.scanCancelled,
                            bgColor = ScanPink,
                            textColor = Color.White,
                            onClick = { onOpenScan("CANCELLED") },
                            modifier = Modifier.weight(1f).testTag("btn_scan_cancelled")
                        )
                        ScanActionButton(
                            label = copy.scanReturns,
                            bgColor = ScanGreen,
                            textColor = Color.White,
                            onClick = { onOpenScan("RETURNS") },
                            modifier = Modifier.weight(1f).testTag("btn_scan_returns")
                        )
                        ScanActionButton(
                            label = copy.wrongReturns,
                            bgColor = ScanAmber,
                            textColor = TextPrimary,
                            onClick = { onOpenScan("WRONG_RETURNS") },
                            modifier = Modifier.weight(1f).testTag("btn_wrong_returns")
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Bottom Shortcut Module Cards: Listings, Returns, Inventory, Payments, Reports
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ModuleShortcutCard(
                            title = copy.listings,
                            icon = Icons.Default.ListAlt,
                            onClick = onOpenListings,
                            modifier = Modifier.weight(1f).testTag("card_listings")
                        )
                        ModuleShortcutCard(
                            title = copy.returns,
                            icon = Icons.Default.Undo,
                            onClick = onOpenReturns,
                            modifier = Modifier.weight(1f).testTag("card_returns")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ModuleShortcutCard(
                            title = copy.inventory,
                            icon = Icons.Default.Inventory2,
                            onClick = onOpenInventory,
                            modifier = Modifier.weight(1f).testTag("card_inventory")
                        )
                        ModuleShortcutCard(
                            title = copy.payments,
                            icon = Icons.Default.CurrencyRupee,
                            onClick = onOpenPayments,
                            modifier = Modifier.weight(1f).testTag("card_payments")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ModuleShortcutCard(
                            title = copy.reports,
                            icon = Icons.Default.Assessment,
                            onClick = onOpenReports,
                            modifier = Modifier.weight(1f).testTag("card_reports")
                        )
                        ModuleShortcutCard(
                            title = "Demo Launcher",
                            icon = Icons.Default.PlayCircleFilled,
                            onClick = { showDemoLauncher = true },
                            modifier = Modifier.weight(1f).testTag("card_demo_launcher")
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showTileGuide) {
        AlertDialog(
            onDismissRequest = { showTileGuide = false },
            title = { Text("Order Pipeline Flow", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GuideRow("1. Upcoming (Auto)", "Orders on hold until marketplace dispatch time.")
                    GuideRow("2. Pending (Auto)", "Ready to accept. Select all & tap Accept Orders.")
                    GuideRow("3. Accepted (Manual)", "Accepted orders waiting for shipping label.")
                    GuideRow("4. Labels (Auto)", "Labels ready. Tap Download Labels to move to Packed.")
                    GuideRow("5. Packed (Manual)", "Ready to scan with Scan Dispatched.")
                    GuideRow("6. RTD (Auto/Scan)", "Ready for courier handover.")
                    GuideRow("7. Pickup Done -> Shipped", "Handed over to courier & in transit.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showTileGuide = false }) {
                    Text("Got it")
                }
            }
        )
    }

    if (showDemoLauncher) {
        ModalBottomSheet(onDismissRequest = { showDemoLauncher = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Quick_OMS App Demo Launcher",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Jump straight into any workflow from the demo",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                DemoJumpRow("1. Connected Stores & Marketplaces", "Meesho, Flipkart, Amazon, Myntra & + Add") {
                    showDemoLauncher = false; onOpenStores()
                }
                DemoJumpRow("2. Pending Orders & Picklist PDF", "Accept batch orders or generate Picklist") {
                    showDemoLauncher = false; onOpenOrdersPipeline("PENDING")
                }
                DemoJumpRow("3. Download Labels PDF", "Generate thermal shipping labels -> Packed") {
                    showDemoLauncher = false; onOpenOrdersPipeline("LABELS")
                }
                DemoJumpRow("4. Scan Dispatched & Cancelled Alert", "Scan AWBs, link Meesho packets, catch cancelled") {
                    showDemoLauncher = false; onOpenScan("DISPATCH")
                }
                DemoJumpRow("5. Delivery & Flipkart Handover OTP", "Valmo, Delhivery, Shadowfax, Ekart OTPs") {
                    showDemoLauncher = false; onOpenDeliveryOtp(false)
                }
                DemoJumpRow("6. Scan Returns & Stock Restore", "Scan return parcels back into godown stock") {
                    showDemoLauncher = false; onOpenScan("RETURNS")
                }
                DemoJumpRow("7. Wrong Returns Claim Ticket", "Upload photo/video proof & generate Ticket ID") {
                    showDemoLauncher = false; onOpenScan("WRONG_RETURNS")
                }
                DemoJumpRow("8. Payments & Error Alerts", "Track Unpaid settlements & raise SLA tickets") {
                    showDemoLauncher = false; onOpenAlerts()
                }
                DemoJumpRow("9. Reports (All / Monthly / Daily)", "Dispatch, Cancel, Paid, Returned totals") {
                    showDemoLauncher = false; onOpenReports()
                }
                DemoJumpRow("10. Quick_OMS Support & Call Back", "Live seller support chat & callback request") {
                    showDemoLauncher = false; onOpenSupport()
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DemoJumpRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = WisdomIndigo,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun GuideRow(title: String, desc: String) {
    Column {
        Text(title, style = MaterialTheme.typography.labelLarge, color = WisdomIndigo)
        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun DashboardTile(
    countText: String,
    label: String,
    isLavenderHighlight: Boolean = false,
    countColor: Color = TextPrimary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = if (isLavenderHighlight) WisdomLavenderSurface else Color.White,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (isLavenderHighlight) WisdomLavenderBorder else BorderLight
        ),
        shadowElevation = 0.5.dp,
        modifier = modifier.height(82.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = countText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (countText.contains("\n")) 14.sp else 18.sp,
                lineHeight = 17.sp,
                color = countColor,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun ScanActionButton(
    label: String,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.height(62.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = textColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun ModuleShortcutCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 0.5.dp,
        modifier = modifier.height(60.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = WisdomIndigo,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}
