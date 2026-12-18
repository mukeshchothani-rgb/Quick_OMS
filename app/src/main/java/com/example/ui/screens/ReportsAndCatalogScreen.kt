package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InventoryItemEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import com.example.ui.components.MarketplaceBadge
import com.example.ui.components.OrderRowCard
import com.example.ui.components.ProductThumbnail
import com.example.ui.theme.AlertRed
import com.example.ui.theme.BorderLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WisdomIndigo
import com.example.ui.theme.WisdomLavenderSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    orders: List<OrderEntity>,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var filterBy by remember { mutableStateOf("Dispatch Scanning Date") }
    var filterExpanded by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf("ALL") }

    val rows = remember(orders, filterBy, selectedPeriod) {
        when (selectedPeriod) {
            "ALL" -> listOf("TOTAL" to orders)
            "YEARLY" -> listOf("2026" to orders)
            "MONTHLY" -> {
                orders.groupBy {
                    val date = if (filterBy == "Order Date") it.orderDate else it.dispatchScanDate
                    when {
                        date.startsWith("2026-11") -> "November-2026"
                        date.startsWith("2026-10") -> "October-2026"
                        else -> "September-2026"
                    }
                }.entries.map { it.key to it.value }
            }
            else -> {
                orders.groupBy {
                    if (filterBy == "Order Date") it.orderDate else it.dispatchScanDate
                }.entries.sortedByDescending { it.key }.map { it.key to it.value }
            }
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("Reports", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val summary = "Quick_OMS Report ($selectedPeriod)\nTotal Orders: ${orders.size}\nDispatched: ${orders.count { it.orderStatusEnum == OrderStatus.SHIPPED || it.orderStatusEnum == OrderStatus.RTD }}\nCancelled: ${orders.count { it.orderStatusEnum == OrderStatus.CANCELLED }}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Report"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share Report")
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Filter By: ", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Surface(
                    onClick = { filterExpanded = true },
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(filterBy, fontWeight = FontWeight.SemiBold, color = WisdomIndigo)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = WisdomIndigo)
                    }
                }
                DropdownMenu(expanded = filterExpanded, onDismissRequest = { filterExpanded = false }) {
                    listOf("Dispatch Scanning Date", "Order Date").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                filterBy = option
                                filterExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL", "YEARLY", "MONTHLY", "DAILY").forEach { period ->
                    val active = period == selectedPeriod
                    Surface(
                        onClick = { selectedPeriod = period },
                        color = if (active) WisdomLavenderSurface else Color.White,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (active) WisdomIndigo else BorderLight),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = period,
                            color = if (active) WisdomIndigo else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(rows, key = { it.first }) { (label, groupOrders) ->
                    val dispatch = groupOrders.count {
                        it.orderStatusEnum in setOf(OrderStatus.RTD, OrderStatus.PICKUP_DONE, OrderStatus.SHIPPED, OrderStatus.RETURN_PENDING, OrderStatus.RETURN_RECEIVED, OrderStatus.WRONG_RETURN)
                    }
                    val cancel = groupOrders.count { it.orderStatusEnum == OrderStatus.CANCELLED }
                    val paid = groupOrders.count { it.paymentStatusEnum == PaymentStatus.PAID || it.paymentStatusEnum == PaymentStatus.RECOVERED }
                    val returned = groupOrders.count { it.orderStatusEnum == OrderStatus.RETURN_RECEIVED || it.orderStatusEnum == OrderStatus.WRONG_RETURN }
                    val retPending = groupOrders.count { it.orderStatusEnum == OrderStatus.RETURN_PENDING }
                    val unpaid = groupOrders.count { it.paymentStatusEnum == PaymentStatus.UNPAID || it.paymentStatusEnum == PaymentStatus.ISSUE }

                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                ReportMetricCell("Dispatch", dispatch)
                                ReportMetricCell("Cancel", cancel)
                                ReportMetricCell("Paid", paid, ProfitGreen)
                                ReportMetricCell("Returned", returned)
                                ReportMetricCell("Ret.Pending", retPending)
                                ReportMetricCell("Unpaid", unpaid, AlertRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMetricCell(
    label: String,
    value: Int,
    valueColor: Color = TextPrimary
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    inventory: List<InventoryItemEntity>,
    onAdjustStock: (sku: String, delta: Int) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(inventory, query) {
        if (query.isBlank()) inventory
        else inventory.filter {
            it.sku.contains(query, true) || it.productName.contains(query, true)
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("Inventory (${filtered.size})", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search SKU or product name...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.sku }) { item ->
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductThumbnail(item.imageKey, size = 58.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.productName, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("SKU: ${item.sku} • Size: ${item.size}", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = TextSecondary)
                                Text("Supplier: ${item.supplierName} • Rate: ₹${item.rate}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onAdjustStock(item.sku, -1) }) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease stock")
                                }
                                Text(
                                    text = item.godownStock.toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = if (item.godownStock < 35) AlertRed else ProfitGreen
                                )
                                IconButton(onClick = { onAdjustStock(item.sku, 1) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase stock")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingsScreen(
    inventory: List<InventoryItemEntity>,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(inventory, query) {
        if (query.isBlank()) inventory
        else inventory.filter {
            it.sku.contains(query, true) || it.productName.contains(query, true) || it.marketplace.contains(query, true)
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("Listings (${filtered.size})", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search listings, SKU, marketplace...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.sku }) { item ->
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductThumbnail(item.imageKey, size = 58.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.productName, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("SKU: ${item.sku} • Style: ${item.styleId}", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = TextSecondary)
                                Text("Selling Rate: ₹${item.rate} • Stock: ${item.godownStock}", style = MaterialTheme.typography.bodySmall, color = ProfitGreen, fontWeight = FontWeight.SemiBold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                MarketplaceBadge(item.marketplace, size = 26.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(item.marketplace, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnsOverviewScreen(
    orders: List<OrderEntity>,
    onScanReturnsClick: () -> Unit,
    onWrongReturnsClick: () -> Unit,
    onBack: () -> Unit
) {
    val returnOrders = remember(orders) {
        orders.filter {
            it.orderStatusEnum in setOf(
                OrderStatus.RETURN_PENDING,
                OrderStatus.RETURN_RECEIVED,
                OrderStatus.WRONG_RETURN
            )
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("Returns (${returnOrders.size})", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onScanReturnsClick,
                    color = ProfitGreen,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Scan Returns", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = onWrongReturnsClick,
                    color = Color(0xFFFACC15),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Wrong Returns", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(returnOrders, key = { it.orderId }) { order ->
                    OrderRowCard(
                        order = order,
                        showCourier = true,
                        statusChipText = order.orderStatusEnum.displayTitle
                    )
                }
            }
        }
    }
}
