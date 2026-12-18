package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClaimTicketEntity
import com.example.data.ErrorCategory
import com.example.data.OrderEntity
import com.example.data.PaymentStatus
import com.example.data.TicketType
import com.example.ui.components.MarketplaceBadge
import com.example.ui.components.OrderRowCard
import com.example.ui.theme.AlertRed
import com.example.ui.theme.BorderLight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.ProfitGreenContainer
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WisdomIndigo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    orders: List<OrderEntity>,
    tickets: List<ClaimTicketEntity>,
    latestTicket: ClaimTicketEntity?,
    onRaisePaymentTicket: (OrderEntity) -> Unit,
    onDismissTicketDialog: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }

    val unpaidOrders = remember(orders, search) {
        orders.filter {
            (it.paymentStatusEnum == PaymentStatus.UNPAID || it.paymentStatusEnum == PaymentStatus.ISSUE) &&
                (search.isBlank() || it.orderId.contains(search, true) || it.sku.contains(search, true) || it.awb.contains(search, true))
        }
    }
    val paidOrders = remember(orders, search) {
        orders.filter {
            (it.paymentStatusEnum == PaymentStatus.PAID || it.paymentStatusEnum == PaymentStatus.RECOVERED) &&
                (search.isBlank() || it.orderId.contains(search, true) || it.sku.contains(search, true) || it.awb.contains(search, true))
        }
    }
    val paymentTickets = remember(tickets) {
        tickets.filter { it.ticketType == TicketType.PAYMENT_ISSUE.name }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("Payments", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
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
        ) {
            TabRow(selectedTabIndex = selectedTab, containerColor = Color.White, contentColor = WisdomIndigo) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("UNPAID(${unpaidOrders.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("TICKETS(${paymentTickets.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("PAID(${paidOrders.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }

            Surface(color = Color.White) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search order no, AWB or SKU") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(unpaidOrders, key = { it.orderId }) { order ->
                            OrderRowCard(
                                order = order,
                                showCourier = true,
                                actionButtonLabel = "Raise",
                                actionButtonColor = Color(0xFFE11D48),
                                onActionClick = { onRaisePaymentTicket(order) },
                                statusChipText = "Expected: ₹${order.expectedAmount.toInt()} • Paid: ₹${order.paidAmount.toInt()}"
                            )
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(paymentTickets, key = { it.ticketId }) { ticket ->
                            TicketCard(ticket)
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(paidOrders, key = { it.orderId }) { order ->
                            OrderRowCard(
                                order = order,
                                showCourier = true,
                                statusChipText = if (order.recoveredAmount > 0) {
                                    "Recovered: ₹${order.recoveredAmount.toInt()}"
                                } else {
                                    "Settled: ₹${order.paidAmount.toInt()}"
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    TicketCreatedDialog(latestTicket = latestTicket, onDismiss = onDismissTicketDialog)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsErrorTicketsScreen(
    orders: List<OrderEntity>,
    tickets: List<ClaimTicketEntity>,
    latestTicket: ClaimTicketEntity?,
    onRaiseOrderErrorTicket: (OrderEntity) -> Unit,
    onDismissTicketDialog: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }

    val dispatchErrors = remember(orders, search) {
        orders.filter {
            it.errorCategoryEnum == ErrorCategory.ERROR_DISPATCH &&
                (search.isBlank() || it.orderId.contains(search, true) || it.awb.contains(search, true))
        }
    }
    val returnErrors = remember(orders, search) {
        orders.filter {
            it.errorCategoryEnum == ErrorCategory.ERROR_RETURN &&
                (search.isBlank() || it.orderId.contains(search, true) || it.awb.contains(search, true))
        }
    }
    val paymentIssues = remember(orders, search) {
        orders.filter {
            it.errorCategoryEnum == ErrorCategory.PAYMENT_ISSUE &&
                (search.isBlank() || it.orderId.contains(search, true) || it.awb.contains(search, true))
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("Error Tickets", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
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
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = WisdomIndigo,
                edgePadding = 12.dp
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("ERROR DISPATCH(${dispatchErrors.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("ERROR RETURNS(${returnErrors.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("PAYMENT ISSUES(${paymentIssues.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("ERROR TICKETS(${tickets.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                )
            }

            Surface(color = Color.White) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search order no, AWB or SKU") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            when (selectedTab) {
                0 -> ErrorOrderList(dispatchErrors, showRaise = false, onRaise = onRaiseOrderErrorTicket)
                1 -> ErrorOrderList(returnErrors, showRaise = true, onRaise = onRaiseOrderErrorTicket)
                2 -> ErrorOrderList(paymentIssues, showRaise = true, onRaise = onRaiseOrderErrorTicket)
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(tickets, key = { it.ticketId }) { ticket ->
                            TicketCard(ticket)
                        }
                    }
                }
            }
        }
    }

    TicketCreatedDialog(latestTicket = latestTicket, onDismiss = onDismissTicketDialog)
}

@Composable
private fun ErrorOrderList(
    items: List<OrderEntity>,
    showRaise: Boolean,
    onRaise: (OrderEntity) -> Unit
) {
    if (items.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ProfitGreen)
                Spacer(Modifier.height(8.dp))
                Text("All clear! No pending alerts here.", color = TextSecondary)
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items, key = { it.orderId }) { order ->
                OrderRowCard(
                    order = order,
                    showCourier = true,
                    actionButtonLabel = if (showRaise) "Raise" else null,
                    actionButtonColor = AlertRed,
                    onActionClick = { onRaise(order) },
                    statusChipText = order.errorNote.ifBlank { order.orderStatusEnum.displayTitle }
                )
            }
            item {
                Text(
                    text = "All data has been loaded!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun TicketCard(ticket: ClaimTicketEntity) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ticket.ticketId,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = WisdomIndigo
                )
                Surface(
                    color = if (ticket.status == "Recovered") ProfitGreenContainer else Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = ticket.status,
                        color = if (ticket.status == "Recovered") ProfitGreen else Color(0xFFB45309),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text("Order: ${ticket.orderId} • SKU: ${ticket.sku}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("${ticket.issueReason} (${ticket.packetCondition})", color = AlertRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            if (ticket.description.isNotBlank()) {
                Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                MarketplaceBadge(ticket.marketplace, size = 18.dp)
                Spacer(Modifier.width(6.dp))
                Text("${ticket.storeName} • ${ticket.createdAt}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        }
    }
}

@Composable
private fun TicketCreatedDialog(
    latestTicket: ClaimTicketEntity?,
    onDismiss: () -> Unit
) {
    if (latestTicket != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Ticket Details", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Your Ticket ID is: ${latestTicket.ticketId}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        color = WisdomIndigo
                    )
                    Text("Message: Ticket raised with the marketplace (${latestTicket.marketplace}).")
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = WisdomIndigo)
                ) {
                    Text("OK")
                }
            }
        )
    }
}
