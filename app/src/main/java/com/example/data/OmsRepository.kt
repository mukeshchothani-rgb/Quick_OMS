package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class OmsRepository(private val dao: OmsDao) {

    val stores: Flow<List<StoreEntity>> = dao.observeStores()
    val inventory: Flow<List<InventoryItemEntity>> = dao.observeInventory()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val tickets: Flow<List<ClaimTicketEntity>> = dao.observeTickets()
    val notifications: Flow<List<TaskNotificationEntity>> = dao.observeNotifications()
    val supportMessages: Flow<List<SupportMessageEntity>> = dao.observeSupportMessages()

    suspend fun seedIfNeeded() {
        if (dao.getStoreCount() == 0) {
            dao.insertStores(SampleDataSeeder.initialStores)
            dao.insertInventory(SampleDataSeeder.initialInventory)
            dao.insertOrders(SampleDataSeeder.buildInitialOrders())
            SampleDataSeeder.initialTickets.forEach { dao.insertTicket(it) }
            SampleDataSeeder.initialNotifications.forEach { dao.insertNotification(it) }
            SampleDataSeeder.initialSupportMessages.forEach { dao.insertSupportMessage(it) }
        }
    }

    suspend fun toggleStoreSelected(storeId: String, selected: Boolean) {
        dao.updateStoreSelection(storeId, selected)
    }

    suspend fun connectNewStore(
        marketplace: String,
        storeName: String,
        sellerId: String,
        email: String
    ) {
        val id = "store_${marketplace.lowercase()}_${System.currentTimeMillis()}"
        val num = Random.nextInt(1000, 9999)
        dao.insertStore(
            StoreEntity(
                id = id,
                storeName = storeName.ifBlank { "My $marketplace Store" },
                marketplace = marketplace,
                sellerId = sellerId.ifBlank { "929$num" },
                cid = "69$num",
                uid = "$num",
                email = email.ifBlank { storeName.lowercase().replace(" ", "") },
                isSelected = true,
                isConnected = true
            )
        )
    }

    suspend fun adjustStock(sku: String, delta: Int) {
        dao.adjustStockBySku(sku, delta)
    }

    suspend fun acceptOrdersBatch(selectedOrders: List<OrderEntity>): String {
        if (selectedOrders.isEmpty()) return ""
        val taskCode = "#${Random.nextInt(4127, 4999)}"
        val now = currentTimeString()
        val notifId = dao.insertNotification(
            TaskNotificationEntity(
                taskCode = taskCode,
                title = "Task $taskCode [Processing 0/${selectedOrders.size}]",
                summary = "Orders: ${selectedOrders.size} | Accepted: 0 | Downloaded: 0 | Failed: 0",
                details = "Accepting orders across connected marketplaces...",
                totalCount = selectedOrders.size,
                successCount = 0,
                failedCount = 0,
                isProcessing = true,
                createdAt = now
            )
        )

        delay(450)
        val byStore = selectedOrders.groupBy { "${it.marketplace.uppercase()} ${it.storeName}" }
        val acceptedIds = mutableListOf<String>()
        val labelReadyIds = mutableListOf<String>()
        val failedIds = mutableListOf<String>()

        selectedOrders.forEachIndexed { idx, order ->
            // Simulate realistic occasional marketplace label delay if > 5 orders
            if (selectedOrders.size > 6 && idx == selectedOrders.lastIndex) {
                acceptedIds += order.orderId
            } else {
                labelReadyIds += order.orderId
            }
        }

        if (acceptedIds.isNotEmpty()) {
            dao.updateOrdersStatus(acceptedIds, OrderStatus.ACCEPTED.name)
        }
        if (labelReadyIds.isNotEmpty()) {
            dao.updateOrdersStatus(labelReadyIds, OrderStatus.LABELS.name)
        }

        val breakdown = byStore.entries.joinToString(" • ") { (storeLabel, items) ->
            val labelsDone = items.count { it.orderId in labelReadyIds }
            "$storeLabel: $labelsDone labels for ${items.size} orders"
        }

        dao.updateNotificationProgress(
            id = notifId,
            summary = "Orders: ${selectedOrders.size} | Accepted: ${selectedOrders.size} | Downloaded: ${labelReadyIds.size} | Failed: ${failedIds.size}",
            details = breakdown,
            successCount = labelReadyIds.size,
            failedCount = failedIds.size,
            isProcessing = false
        )
        return taskCode
    }

    suspend fun downloadLabelsBatch(selectedOrders: List<OrderEntity>) {
        if (selectedOrders.isEmpty()) return
        dao.updateOrdersStatus(selectedOrders.map { it.orderId }, OrderStatus.PACKED.name)
        dao.insertNotification(
            TaskNotificationEntity(
                taskCode = "#${Random.nextInt(5100, 5999)}",
                title = "Labels PDF Downloaded",
                summary = "${selectedOrders.size} shipping labels moved to Packed",
                details = "Generated thermal shipping labels PDF and moved ${selectedOrders.size} orders to Packed stage.",
                totalCount = selectedOrders.size,
                successCount = selectedOrders.size,
                failedCount = 0,
                isProcessing = false,
                createdAt = currentTimeString()
            )
        )
    }

    suspend fun markOrdersRtd(orderIds: List<String>) {
        if (orderIds.isEmpty()) return
        dao.updateOrdersStatus(orderIds, OrderStatus.RTD.name)
    }

    suspend fun findOrderByCode(code: String): OrderEntity? {
        return dao.findOrderByCode(code.trim())
    }

    suspend fun scanDispatchOrder(order: OrderEntity, packetId: String): OrderEntity {
        val nextStatus = if (order.orderStatusEnum == OrderStatus.PACKED || order.orderStatusEnum == OrderStatus.LABELS) {
            OrderStatus.RTD.name
        } else {
            OrderStatus.PICKUP_DONE.name
        }
        dao.markOrderDispatched(
            orderId = order.orderId,
            newStatus = nextStatus,
            todayDispatched = true,
            packetId = packetId
        )
        return order.copy(status = nextStatus, isTodayDispatched = true, packetId = packetId)
    }

    suspend fun scanReturnOrder(order: OrderEntity): OrderEntity {
        dao.markOrderReturnScanned(
            orderId = order.orderId,
            newStatus = OrderStatus.RETURN_RECEIVED.name,
            todayReceived = true
        )
        dao.adjustStockBySku(order.sku, order.qty)
        return order.copy(status = OrderStatus.RETURN_RECEIVED.name, isTodayReceived = true)
    }

    suspend fun raiseClaimTicket(
        order: OrderEntity,
        ticketType: TicketType,
        issueReason: String,
        packetCondition: String,
        description: String,
        packetId: String,
        productPhotoUri: String = "",
        labelPhotoUri: String = "",
        barcodePhotoUri: String = "",
        videoUri: String = ""
    ): ClaimTicketEntity {
        val ticketId = "TKT${Random.nextInt(880310, 999999)}"
        val ticket = ClaimTicketEntity(
            ticketId = ticketId,
            orderId = order.orderId,
            awb = order.awb,
            sku = order.sku,
            storeName = order.storeName,
            marketplace = order.marketplace,
            ticketType = ticketType.name,
            issueReason = issueReason,
            packetCondition = packetCondition,
            description = description,
            packetId = packetId,
            productPhotoUri = productPhotoUri,
            labelPhotoUri = labelPhotoUri,
            barcodePhotoUri = barcodePhotoUri,
            videoUri = videoUri,
            status = "Open",
            createdAt = currentTimeString()
        )
        dao.insertTicket(ticket)
        if (ticketType == TicketType.WRONG_RETURN) {
            dao.updateOrdersStatus(listOf(order.orderId), OrderStatus.WRONG_RETURN.name)
        }
        dao.clearOrderError(order.orderId)
        return ticket
    }

    suspend fun sendSupportMessage(text: String) {
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        dao.insertSupportMessage(
            SupportMessageEntity(sender = "USER", message = text, timestamp = time)
        )
        delay(500)
        val reply = when {
            text.contains("flipkart", ignoreCase = true) ->
                "Namaste! We are checking your Flipkart Seller Hub connection. You can also request a priority callback from the + Open button above."
            text.contains("meesho", ignoreCase = true) ->
                "Namaste! Meesho order sync runs every 5 minutes. Tap Sync in the OMS top bar or share your Store ID if orders are delayed."
            text.contains("label", ignoreCase = true) ->
                "To download labels, accept Pending orders first, then open the Labels tile, Select All, and tap Download Labels."
            text.contains("payment", ignoreCase = true) || text.contains("claim", ignoreCase = true) ->
                "You can raise a ticket directly from Payments > Unpaid or Wrong Returns with your unboxing video and label photo."
            else ->
                "Namaste! Hum abhi dekh lete hain. Aap chahein to + Open dabakar callback bhi maang sakte hain."
        }
        dao.insertSupportMessage(
            SupportMessageEntity(sender = "SUPPORT", message = reply, timestamp = time)
        )
    }

    suspend fun requestCallback(topic: String, phone: String, timing: String) {
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        dao.insertSupportMessage(
            SupportMessageEntity(
                sender = "SUPPORT",
                message = "Call back requested for \"$topic\" — We'll call you on $phone ($timing).",
                timestamp = time,
                isCallbackConfirmation = true
            )
        )
    }

    suspend fun clearNotifications() {
        dao.clearNotifications()
    }

    suspend fun syncAllStores(): String {
        val code = "#${Random.nextInt(6000, 6999)}"
        dao.insertNotification(
            TaskNotificationEntity(
                taskCode = code,
                title = "Marketplace Sync Completed",
                summary = "All connected stores refreshed",
                details = "Fetched latest orders, AWB statuses, and payment settlements across connected channels.",
                totalCount = 5,
                successCount = 5,
                failedCount = 0,
                isProcessing = false,
                createdAt = currentTimeString()
            )
        )
        return code
    }

    private fun currentTimeString(): String =
        SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
}
