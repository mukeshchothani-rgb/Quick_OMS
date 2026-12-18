package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.InventoryItemEntity
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.StoreEntity
import com.example.ui.PicklistPreviewState
import com.example.ui.components.BarcodeStrip
import com.example.ui.components.MarketplaceBadge
import com.example.ui.components.OrderRowCard
import com.example.ui.components.ProductThumbnail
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
import com.example.util.PdfExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersPipelineScreen(
    filterKey: String,
    allOrders: List<OrderEntity>,
    stores: List<StoreEntity>,
    inventory: List<InventoryItemEntity>,
    picklistPreview: PicklistPreviewState?,
    labelsPreviewOrders: List<OrderEntity>?,
    onOpenPicklistPreview: (title: String, orders: List<OrderEntity>, byInventory: Boolean) -> Unit,
    onDismissPicklistPreview: () -> Unit,
    onAcceptOrders: (List<OrderEntity>) -> Unit,
    onDownloadLabels: (List<OrderEntity>) -> Unit,
    onDismissLabelsPreview: () -> Unit,
    onMarkRtd: (List<OrderEntity>) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val baseOrders = remember(allOrders, filterKey) {
        when (filterKey) {
            "SEARCH" -> allOrders
            "TODAY_DISPATCHED" -> allOrders.filter { it.isTodayDispatched }
            "TODAY_RECEIVED" -> allOrders.filter { it.isTodayReceived }
            else -> allOrders.filter { it.status == filterKey }
        }
    }

    val screenTitle = remember(filterKey) {
        when (filterKey) {
            "SEARCH" -> "Search Orders"
            "TODAY_DISPATCHED" -> "Today Dispatched"
            "TODAY_RECEIVED" -> "Today Received"
            else -> runCatching { OrderStatus.valueOf(filterKey).displayTitle }.getOrDefault(filterKey)
        }
    }

    val isLabelsScreen = filterKey == "LABELS"
    val isPendingScreen = filterKey == "PENDING"

    var searchQuery by remember { mutableStateOf("") }
    val filteredOrders = remember(baseOrders, searchQuery) {
        if (searchQuery.isBlank()) baseOrders
        else baseOrders.filter {
            it.orderId.contains(searchQuery, true) ||
                it.subOrderId.contains(searchQuery, true) ||
                it.awb.contains(searchQuery, true) ||
                it.sku.contains(searchQuery, true) ||
                it.productName.contains(searchQuery, true)
        }
    }

    var selectedIds by remember(filterKey, baseOrders) { mutableStateOf(setOf<String>()) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPicklistSheet by remember { mutableStateOf(false) }

    val skuGroups = remember(filteredOrders) { filteredOrders.groupBy { it.sku } }
    val companyGroups = remember(filteredOrders) { filteredOrders.groupBy { it.storeName } }
    val dateGroups = remember(filteredOrders) { filteredOrders.groupBy { it.orderDate } }
    val inventoryGroups = remember(filteredOrders) { filteredOrders.groupBy { "${it.productName} - ${it.size}" } }
    val courierGroups = remember(filteredOrders) { filteredOrders.groupBy { it.courier } }

    val tabs = remember(filterKey, filteredOrders.size, skuGroups.size, companyGroups.size, dateGroups.size, inventoryGroups.size, courierGroups.size) {
        if (isLabelsScreen) {
            listOf(
                "LABELS(${filteredOrders.size})",
                "COURIER(${courierGroups.size})",
                "SKU(${skuGroups.size})",
                "COMPANY(${companyGroups.size})",
                "DATE(${dateGroups.size})"
            )
        } else {
            listOf(
                "${screenTitle.uppercase()}(${filteredOrders.size})",
                "SKU(${skuGroups.size})",
                "COMPANY(${companyGroups.size})",
                "DATE(${dateGroups.size})",
                "INVENTORY(${inventoryGroups.size})"
            )
        }
    }

    val selectedOrders = remember(filteredOrders, selectedIds) {
        filteredOrders.filter { it.orderId in selectedIds }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        text = screenTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (isPendingScreen || isLabelsScreen) {
                        IconButton(onClick = { showPicklistSheet = true }) {
                            Icon(Icons.Default.Download, contentDescription = "Picklist")
                        }
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        bottomBar = {
            if (isPendingScreen || isLabelsScreen || filterKey == "PACKED") {
                Surface(
                    color = Color.White,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isPendingScreen) {
                            OutlinedButton(
                                onClick = { showPicklistSheet = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("picklist_button")
                            ) {
                                Icon(Icons.Default.ListAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Picklist", maxLines = 1, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    val targets = if (selectedOrders.isNotEmpty()) selectedOrders else filteredOrders
                                    onAcceptOrders(targets)
                                    selectedIds = emptySet()
                                },
                                enabled = filteredOrders.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("accept_orders_button")
                            ) {
                                Text(
                                    text = if (selectedOrders.isNotEmpty()) "Accept (${selectedOrders.size})" else "Accept Orders",
                                    maxLines = 1,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val targets = if (selectedOrders.isNotEmpty()) selectedOrders else filteredOrders
                                    onMarkRtd(targets)
                                    selectedIds = emptySet()
                                },
                                enabled = filteredOrders.isNotEmpty(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(48.dp)
                            ) {
                                Text("Mark RTD", maxLines = 1, fontSize = 12.sp)
                            }
                        } else if (isLabelsScreen) {
                            Button(
                                onClick = {
                                    val targets = if (selectedOrders.isNotEmpty()) selectedOrders else filteredOrders
                                    onDownloadLabels(targets)
                                    selectedIds = emptySet()
                                },
                                enabled = filteredOrders.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("download_labels_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (selectedOrders.isNotEmpty()) "Download Labels (${selectedOrders.size})" else "Download Labels",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    val targets = if (selectedOrders.isNotEmpty()) selectedOrders else filteredOrders
                                    onMarkRtd(targets)
                                    selectedIds = emptySet()
                                },
                                enabled = filteredOrders.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Mark Selected as RTD")
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = WisdomIndigo,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            // Search + Select all bar
            Surface(color = Color.White) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search order no, AWB or SKU") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (selectedTab == 0 && (isPendingScreen || isLabelsScreen || filterKey == "PACKED")) {
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedIds = if (selectedIds.size == filteredOrders.size && filteredOrders.isNotEmpty()) {
                                        emptySet()
                                    } else {
                                        filteredOrders.map { it.orderId }.toSet()
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = filteredOrders.isNotEmpty() && selectedIds.size == filteredOrders.size,
                                onCheckedChange = { checked ->
                                    selectedIds = if (checked) filteredOrders.map { it.orderId }.toSet() else emptySet()
                                },
                                modifier = Modifier.testTag("select_all_checkbox")
                            )
                            Text(
                                text = if (selectedIds.isEmpty()) "Select all" else "${selectedIds.size} selected",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    if (filteredOrders.isEmpty()) {
                        EmptyPipelineState(screenTitle)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredOrders, key = { it.orderId }) { order ->
                                OrderRowCard(
                                    order = order,
                                    showCheckbox = isPendingScreen || isLabelsScreen || filterKey == "PACKED",
                                    isChecked = order.orderId in selectedIds,
                                    onCheckedChange = { checked ->
                                        selectedIds = if (checked) selectedIds + order.orderId else selectedIds - order.orderId
                                    },
                                    showCourier = isLabelsScreen || filterKey == "RTD" || filterKey == "SHIPPED" || filterKey == "SEARCH",
                                    statusChipText = if (filterKey == "SEARCH") order.orderStatusEnum.displayTitle else null
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (isLabelsScreen) {
                        // COURIER tab
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(courierGroups.entries.toList(), key = { it.key }) { (courier, list) ->
                                GroupSummaryRow(
                                    title = courier,
                                    subtitle = "${list.map { it.storeName }.distinct().size} store(s)",
                                    count = list.size,
                                    leading = {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(WisdomLavenderSurface, RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = WisdomIndigo)
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        // SKU tab
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(skuGroups.entries.toList(), key = { it.key }) { (sku, list) ->
                                val sample = list.first()
                                val invItem = inventory.find { it.sku == sku }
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
                                        ProductThumbnail(imageKey = sample.imageKey, size = 56.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(sku, fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFamily)
                                            Text(
                                                "Inventory: ${invItem?.godownStock ?: 40}  •  Rate: ₹${invItem?.rate ?: 799}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            Text(
                                                "Supplier: ${invItem?.supplierName ?: "Surat Ethnic Mills"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                MarketplaceBadge(sample.marketplace, size = 16.dp)
                                                Spacer(Modifier.width(6.dp))
                                                Text(sample.storeName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            }
                                        }
                                        CountPillBadge(list.sumOf { it.qty })
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    val entries = if (isLabelsScreen) skuGroups.entries.toList() else companyGroups.entries.toList()
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isLabelsScreen) {
                            items(entries, key = { it.key }) { (sku, list) ->
                                val sample = list.first()
                                GroupSummaryRow(
                                    title = sku,
                                    subtitle = sample.productName,
                                    count = list.sumOf { it.qty },
                                    leading = { ProductThumbnail(sample.imageKey, size = 44.dp) }
                                )
                            }
                        } else {
                            items(companyGroups.entries.toList(), key = { it.key }) { (storeName, list) ->
                                val sample = list.first()
                                GroupSummaryRow(
                                    title = storeName,
                                    subtitle = sample.marketplace,
                                    count = list.size,
                                    leading = { MarketplaceBadge(sample.marketplace, size = 36.dp) }
                                )
                            }
                        }
                    }
                }
                3 -> {
                    if (isLabelsScreen) {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(companyGroups.entries.toList(), key = { it.key }) { (storeName, list) ->
                                val sample = list.first()
                                GroupSummaryRow(
                                    title = storeName,
                                    subtitle = sample.marketplace,
                                    count = list.size,
                                    leading = { MarketplaceBadge(sample.marketplace, size = 36.dp) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(dateGroups.entries.toList(), key = { it.key }) { (date, list) ->
                                GroupSummaryRow(
                                    title = date,
                                    subtitle = "${list.map { it.storeName }.distinct().size} marketplaces",
                                    count = list.size,
                                    leading = {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(WisdomLavenderSurface, RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = WisdomIndigo, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                4 -> {
                    if (isLabelsScreen) {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(dateGroups.entries.toList(), key = { it.key }) { (date, list) ->
                                GroupSummaryRow(
                                    title = date,
                                    subtitle = "Ready for dispatch",
                                    count = list.size,
                                    leading = {
                                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = WisdomIndigo)
                                    }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(inventoryGroups.entries.toList(), key = { it.key }) { (title, list) ->
                                val sample = list.first()
                                val stock = inventory.find { it.sku == sample.sku }?.godownStock ?: 42
                                GroupSummaryRow(
                                    title = title,
                                    subtitle = "Godown Stock: $stock",
                                    count = list.sumOf { it.qty },
                                    leading = { ProductThumbnail(sample.imageKey, size = 48.dp) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPicklistSheet) {
        ModalBottomSheet(onDismissRequest = { showPicklistSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Generate Picklist",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                PicklistOptionRow(
                    title = "Listing Picklist (${selectedOrders.size})",
                    subtitle = "Selected orders grouped by SKU & size",
                    icon = Icons.Default.ListAlt,
                    enabled = selectedOrders.isNotEmpty(),
                    onClick = {
                        showPicklistSheet = false
                        onOpenPicklistPreview("Listing Picklist", selectedOrders, false)
                    }
                )
                PicklistOptionRow(
                    title = "Inventory Picklist (${selectedOrders.size})",
                    subtitle = "Selected orders grouped by inventory item",
                    icon = Icons.Default.Inventory,
                    enabled = selectedOrders.isNotEmpty(),
                    onClick = {
                        showPicklistSheet = false
                        onOpenPicklistPreview("Inventory Picklist", selectedOrders, true)
                    }
                )
                PicklistOptionRow(
                    title = "Listing Picklist (All)",
                    subtitle = "All orders matching current filters (${filteredOrders.size})",
                    icon = Icons.Default.ListAlt,
                    enabled = filteredOrders.isNotEmpty(),
                    onClick = {
                        showPicklistSheet = false
                        onOpenPicklistPreview("Listing Picklist", filteredOrders, false)
                    }
                )
                PicklistOptionRow(
                    title = "Inventory Picklist (All)",
                    subtitle = "All orders matching current filters (${filteredOrders.size})",
                    icon = Icons.Default.Inventory,
                    enabled = filteredOrders.isNotEmpty(),
                    onClick = {
                        showPicklistSheet = false
                        onOpenPicklistPreview("Inventory Picklist", filteredOrders, true)
                    }
                )
                PicklistOptionRow(
                    title = "Copy Picklist as Text (${selectedOrders.size})",
                    subtitle = "Selected orders, as a list to paste in WhatsApp",
                    icon = Icons.Default.ContentCopy,
                    enabled = selectedOrders.isNotEmpty(),
                    onClick = {
                        copyPicklistText(context, selectedOrders)
                        showPicklistSheet = false
                    }
                )
                PicklistOptionRow(
                    title = "Copy Picklist as Text (All)",
                    subtitle = "All filtered orders, as a list to paste in WhatsApp",
                    icon = Icons.Default.ContentCopy,
                    enabled = filteredOrders.isNotEmpty(),
                    onClick = {
                        copyPicklistText(context, filteredOrders)
                        showPicklistSheet = false
                    }
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (picklistPreview != null) {
        Dialog(
            onDismissRequest = onDismissPicklistPreview,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                containerColor = Color.White,
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Inventory_Picklist_${picklistPreview.totalOrders}.pdf",
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onDismissPicklistPreview) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    val shareIntent = PdfExporter.exportAndSharePicklistPdf(
                                        context,
                                        picklistPreview.title,
                                        picklistPreview.totalOrders,
                                        picklistPreview.rows
                                    )
                                    if (shareIntent != null) {
                                        context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Picklist PDF"))
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share PDF")
                            }
                        }
                    )
                }
            ) { innerPad ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPad)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Quick_OMS",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = WisdomIndigo
                    )
                    Text(
                        text = picklistPreview.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Orders: ${picklistPreview.totalOrders}", fontWeight = FontWeight.Bold)
                        Text("Unique Items: ${picklistPreview.rows.size}", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceSubtle)
                            .padding(vertical = 8.dp, horizontal = 8.dp)
                    ) {
                        Text("S.No", fontWeight = FontWeight.Bold, modifier = Modifier.width(44.dp), fontSize = 12.sp)
                        Text("Item Name", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 12.sp)
                        Text("Qty", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(picklistPreview.rows, key = { it.sNo }) { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(row.sNo.toString(), modifier = Modifier.width(44.dp), fontFamily = JetBrainsMonoFamily)
                                Text(row.itemName, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                                Text(row.qty.toString(), fontWeight = FontWeight.Bold, fontFamily = JetBrainsMonoFamily)
                            }
                            HorizontalDivider(color = BorderLight)
                        }
                    }
                }
            }
        }
    }

    if (!labelsPreviewOrders.isNullOrEmpty()) {
        Dialog(
            onDismissRequest = onDismissLabelsPreview,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Scaffold(
                containerColor = SurfaceBackground,
                topBar = {
                    TopAppBar(
                        title = { Text("labels_${labelsPreviewOrders.size}.pdf") },
                        navigationIcon = {
                            IconButton(onClick = onDismissLabelsPreview) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    val shareIntent = PdfExporter.exportAndShareLabelsPdf(context, labelsPreviewOrders)
                                    if (shareIntent != null) {
                                        context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Labels PDF"))
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share Labels PDF")
                            }
                        }
                    )
                }
            ) { innerPad ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPad)
                        .padding(12.dp)
                ) {
                    Surface(
                        color = Color(0xFFDCFCE7),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = ProfitGreen)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${labelsPreviewOrders.size} labels downloaded & moved to Packed",
                                color = ProfitGreen,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 165.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(labelsPreviewOrders, key = { it.orderId }) { order ->
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.2.dp, TextPrimary)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = order.storeName,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MarketplaceBadge(order.marketplace, size = 18.dp)
                                    }
                                    Text(
                                        text = "Courier: ${order.courier}",
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    BarcodeStrip(code = order.awb, modifier = Modifier.fillMaxWidth(), height = 34.dp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = order.awb,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                    Text("SKU: ${order.sku}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("Size: ${order.size}  |  Qty: ${order.qty}", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun copyPicklistText(context: Context, orders: List<OrderEntity>) {
    val lines = orders.groupBy { "${it.productName} (${it.size})" }
        .entries
        .mapIndexed { idx, (name, list) -> "${idx + 1}. $name x ${list.sumOf { it.qty }}" }
        .joinToString("\n")
    val text = "Quick_OMS Picklist (${orders.size} orders):\n$lines"
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Picklist", text))
    Toast.makeText(context, "Picklist copied for WhatsApp!", Toast.LENGTH_SHORT).show()
}

@Composable
private fun PicklistOptionRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = { if (enabled) onClick() },
        color = if (enabled) Color.White else SurfaceSubtle,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) WisdomIndigo else TextMuted
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) TextPrimary else TextMuted
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun GroupSummaryRow(
    title: String,
    subtitle: String,
    count: Int,
    leading: @Composable () -> Unit
) {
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
            leading()
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            CountPillBadge(count)
        }
    }
}

@Composable
private fun CountPillBadge(count: Int) {
    Surface(
        color = WisdomLavenderSurface,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = "↓ $count",
            color = WisdomIndigo,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFamily,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun EmptyPipelineState(title: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Inventory,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "No orders in $title",
                style = MaterialTheme.typography.titleMedium,
                color = TextSecondary
            )
            Text(
                text = "Orders move automatically as you accept, download labels, and scan parcels.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}
