package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.ClaimTicketEntity
import com.example.data.ErrorCategory
import com.example.data.InventoryItemEntity
import com.example.data.OmsDatabase
import com.example.data.OmsRepository
import com.example.data.OrderEntity
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import com.example.data.StoreEntity
import com.example.data.SupportMessageEntity
import com.example.data.TaskNotificationEntity
import com.example.data.TicketType
import com.example.util.PicklistRow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardMetrics(
    val upcomingCount: Int = 0,
    val pendingCount: Int = 0,
    val acceptedCount: Int = 0,
    val labelsCount: Int = 0,
    val packedCount: Int = 0,
    val rtdCount: Int = 0,
    val pickupDoneCount: Int = 0,
    val shippedCount: Int = 0,
    val cancelledCount: Int = 0,
    val todayDispatchedCount: Int = 0,
    val todayReceivedCount: Int = 0,
    val returnsPendingCount: Int = 0,
    val unpaidCount: Int = 0,
    val recoveredAmount: Int = 0,
    val recoveredClaimsCount: Int = 0,
    val alertsCount: Int = 0,
    val totalDataCount: Int = 0,
    val returnPercent: Double = 8.82,
    val rtoPercent: Double = 9.39
)

data class PicklistPreviewState(
    val title: String,
    val totalOrders: Int,
    val rows: List<PicklistRow>
)

sealed interface ScanOutcome {
    data object Idle : ScanOutcome
    data class DispatchScanned(val order: OrderEntity, val awaitingPacket: Boolean, val packetLinked: Boolean) : ScanOutcome
    data class CancelledAlert(val order: OrderEntity) : ScanOutcome
    data class ReturnScanned(val order: OrderEntity) : ScanOutcome
    data class WrongReturnReady(val order: OrderEntity) : ScanOutcome
    data class NotFound(val code: String) : ScanOutcome
}

class OmsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = OmsDatabase.getInstance(application)
    private val repository = OmsRepository(db.omsDao())
    private val prefs = AppPreferences(application)

    val isLoggedIn: StateFlow<Boolean> = prefs.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val selectedLanguage: StateFlow<String> = prefs.selectedLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "English")

    val phoneNumber: StateFlow<String> = prefs.phoneNumber
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "9876543210")

    val stores: StateFlow<List<StoreEntity>> = repository.stores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventory: StateFlow<List<InventoryItemEntity>> = repository.inventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredOrders: StateFlow<List<OrderEntity>> = combine(allOrders, stores) { orders, storeList ->
        val activeIds = storeList.filter { it.isSelected }.map { it.id }.toSet()
        if (activeIds.isEmpty()) orders else orders.filter { it.storeId in activeIds }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tickets: StateFlow<List<ClaimTicketEntity>> = repository.tickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<TaskNotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val supportMessages: StateFlow<List<SupportMessageEntity>> = repository.supportMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardMetrics: StateFlow<DashboardMetrics> = filteredOrders.combine(tickets) { orders, _ ->
        val recOrders = orders.filter { it.paymentStatusEnum == PaymentStatus.RECOVERED }
        DashboardMetrics(
            upcomingCount = orders.count { it.orderStatusEnum == OrderStatus.UPCOMING },
            pendingCount = orders.count { it.orderStatusEnum == OrderStatus.PENDING },
            acceptedCount = orders.count { it.orderStatusEnum == OrderStatus.ACCEPTED },
            labelsCount = orders.count { it.orderStatusEnum == OrderStatus.LABELS },
            packedCount = orders.count { it.orderStatusEnum == OrderStatus.PACKED },
            rtdCount = orders.count { it.orderStatusEnum == OrderStatus.RTD },
            pickupDoneCount = orders.count { it.orderStatusEnum == OrderStatus.PICKUP_DONE },
            shippedCount = orders.count { it.orderStatusEnum == OrderStatus.SHIPPED },
            cancelledCount = orders.count { it.orderStatusEnum == OrderStatus.CANCELLED },
            todayDispatchedCount = orders.count { it.isTodayDispatched },
            todayReceivedCount = orders.count { it.isTodayReceived },
            returnsPendingCount = orders.count { it.orderStatusEnum == OrderStatus.RETURN_PENDING },
            unpaidCount = orders.count {
                it.paymentStatusEnum == PaymentStatus.UNPAID || it.paymentStatusEnum == PaymentStatus.ISSUE
            },
            recoveredAmount = recOrders.sumOf { it.recoveredAmount }.toInt(),
            recoveredClaimsCount = recOrders.size,
            alertsCount = orders.count { it.errorCategoryEnum != ErrorCategory.NONE },
            totalDataCount = orders.size * 84 + 132
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    private val _scanOutcome = MutableStateFlow<ScanOutcome>(ScanOutcome.Idle)
    val scanOutcome: StateFlow<ScanOutcome> = _scanOutcome

    private val _scannedHistory = MutableStateFlow<List<OrderEntity>>(emptyList())
    val scannedHistory: StateFlow<List<OrderEntity>> = _scannedHistory

    private val _picklistPreview = MutableStateFlow<PicklistPreviewState?>(null)
    val picklistPreview: StateFlow<PicklistPreviewState?> = _picklistPreview

    private val _labelsPreviewOrders = MutableStateFlow<List<OrderEntity>?>(null)
    val labelsPreviewOrders: StateFlow<List<OrderEntity>?> = _labelsPreviewOrders

    private val _latestRaisedTicket = MutableStateFlow<ClaimTicketEntity?>(null)
    val latestRaisedTicket: StateFlow<ClaimTicketEntity?> = _latestRaisedTicket

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage

    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { prefs.setLanguage(language) }
    }

    fun completeLogin(phone: String) {
        viewModelScope.launch { prefs.login(phone) }
    }

    fun logout() {
        viewModelScope.launch { prefs.logout() }
    }

    fun toggleStore(storeId: String, selected: Boolean) {
        viewModelScope.launch { repository.toggleStoreSelected(storeId, selected) }
    }

    fun connectStore(marketplace: String, storeName: String, sellerId: String, email: String) {
        viewModelScope.launch {
            repository.connectNewStore(marketplace, storeName, sellerId, email)
            _bannerMessage.value = "$storeName ($marketplace) connected!"
        }
    }

    fun adjustStock(sku: String, delta: Int) {
        viewModelScope.launch { repository.adjustStock(sku, delta) }
    }

    fun acceptOrders(orders: List<OrderEntity>, onTaskCreated: () -> Unit) {
        viewModelScope.launch {
            repository.acceptOrdersBatch(orders)
            onTaskCreated()
        }
    }

    fun downloadLabels(orders: List<OrderEntity>) {
        viewModelScope.launch {
            _labelsPreviewOrders.value = orders
            repository.downloadLabelsBatch(orders)
        }
    }

    fun dismissLabelsPreview() {
        _labelsPreviewOrders.value = null
    }

    fun markRtd(orders: List<OrderEntity>) {
        viewModelScope.launch {
            repository.markOrdersRtd(orders.map { it.orderId })
            _bannerMessage.value = "${orders.size} orders marked RTD"
        }
    }

    fun openPicklistPreview(title: String, orders: List<OrderEntity>, byInventory: Boolean) {
        val grouped = if (byInventory) {
            orders.groupBy { "${it.productName} - ${it.size}" }
        } else {
            orders.groupBy { "${it.sku} (${it.marketplace})" }
        }
        val rows = grouped.entries
            .sortedByDescending { it.value.sumOf { o -> o.qty } }
            .mapIndexed { idx, (name, list) ->
                PicklistRow(idx + 1, name, list.sumOf { it.qty })
            }
        _picklistPreview.value = PicklistPreviewState(
            title = title,
            totalOrders = orders.size,
            rows = rows
        )
    }

    fun dismissPicklistPreview() {
        _picklistPreview.value = null
    }

    fun clearScanSession() {
        _scanOutcome.value = ScanOutcome.Idle
        _scannedHistory.value = emptyList()
    }

    fun dismissScanOutcome() {
        _scanOutcome.value = ScanOutcome.Idle
    }

    fun processScanCode(code: String, mode: String) {
        val cleaned = code.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val order = repository.findOrderByCode(cleaned)
            if (order == null) {
                _scanOutcome.value = ScanOutcome.NotFound(cleaned)
                return@launch
            }
            when (mode) {
                "DISPATCH" -> {
                    if (order.orderStatusEnum == OrderStatus.CANCELLED) {
                        _scanOutcome.value = ScanOutcome.CancelledAlert(order)
                    } else {
                        val updated = repository.scanDispatchOrder(order, order.packetId)
                        _scannedHistory.value = listOf(updated) + _scannedHistory.value.filterNot { it.orderId == updated.orderId }
                        _scanOutcome.value = ScanOutcome.DispatchScanned(
                            order = updated,
                            awaitingPacket = updated.marketplace == "Meesho" && updated.packetId.isBlank(),
                            packetLinked = updated.packetId.isNotBlank()
                        )
                    }
                }
                "CANCELLED" -> {
                    val updated = if (order.orderStatusEnum != OrderStatus.CANCELLED) {
                        repository.markOrdersRtd(emptyList())
                        order.copy(status = OrderStatus.CANCELLED.name)
                    } else order
                    _scannedHistory.value = listOf(updated) + _scannedHistory.value.filterNot { it.orderId == updated.orderId }
                    _scanOutcome.value = ScanOutcome.ReturnScanned(updated)
                }
                "RETURNS" -> {
                    val updated = repository.scanReturnOrder(order)
                    _scannedHistory.value = listOf(updated) + _scannedHistory.value.filterNot { it.orderId == updated.orderId }
                    _scanOutcome.value = ScanOutcome.ReturnScanned(updated)
                }
                "WRONG_RETURNS" -> {
                    _scanOutcome.value = ScanOutcome.WrongReturnReady(order)
                }
            }
        }
    }

    fun linkPacketToScannedOrder(order: OrderEntity, packetId: String) {
        if (packetId.isBlank()) return
        viewModelScope.launch {
            val updated = repository.scanDispatchOrder(order, packetId.trim())
            _scannedHistory.value = _scannedHistory.value.map {
                if (it.orderId == updated.orderId) updated else it
            }
            _scanOutcome.value = ScanOutcome.DispatchScanned(
                order = updated,
                awaitingPacket = false,
                packetLinked = true
            )
        }
    }

    fun raiseWrongReturnTicket(
        order: OrderEntity,
        issueReason: String,
        packetCondition: String,
        description: String,
        packetId: String,
        productPhotoUri: String,
        labelPhotoUri: String,
        barcodePhotoUri: String,
        videoUri: String
    ) {
        viewModelScope.launch {
            val ticket = repository.raiseClaimTicket(
                order = order,
                ticketType = TicketType.WRONG_RETURN,
                issueReason = issueReason,
                packetCondition = packetCondition,
                description = description,
                packetId = packetId,
                productPhotoUri = productPhotoUri,
                labelPhotoUri = labelPhotoUri,
                barcodePhotoUri = barcodePhotoUri,
                videoUri = videoUri
            )
            _latestRaisedTicket.value = ticket
        }
    }

    fun raiseQuickOrderTicket(order: OrderEntity, ticketType: TicketType, reason: String) {
        viewModelScope.launch {
            val ticket = repository.raiseClaimTicket(
                order = order,
                ticketType = ticketType,
                issueReason = reason,
                packetCondition = "Intact",
                description = order.errorNote.ifBlank { reason },
                packetId = order.packetId
            )
            _latestRaisedTicket.value = ticket
        }
    }

    fun dismissTicketDialog() {
        _latestRaisedTicket.value = null
    }

    fun syncStores() {
        viewModelScope.launch {
            val code = repository.syncAllStores()
            _bannerMessage.value = "Sync $code completed across all connected marketplaces"
        }
    }

    fun clearNotifications() {
        viewModelScope.launch { repository.clearNotifications() }
    }

    fun sendSupportMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.sendSupportMessage(text.trim()) }
    }

    fun requestCallback(topic: String, phone: String, timing: String) {
        viewModelScope.launch {
            val targetPhone = phone.ifBlank { phoneNumber.value }
            repository.requestCallback(topic.ifBlank { "General OMS support" }, "+91 $targetPhone", timing)
            _bannerMessage.value = "Call back requested - We'll call you on +91 ${targetPhone.take(2)}XXXXXX${targetPhone.takeLast(2)} - $timing"
        }
    }

    fun dismissBanner() {
        _bannerMessage.value = null
    }
}
