package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class OrderStatus(val displayTitle: String) {
    UPCOMING("Upcoming"),
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    LABELS("Labels"),
    PACKED("Packed"),
    RTD("RTD"),
    PICKUP_DONE("Pickup Done"),
    SHIPPED("Shipped"),
    CANCELLED("Cancelled"),
    RETURN_PENDING("Returns Pending"),
    RETURN_RECEIVED("Return Received"),
    WRONG_RETURN("Wrong Return")
}

enum class PaymentStatus {
    UNPAID,
    PAID,
    ISSUE,
    RECOVERED
}

enum class ErrorCategory {
    NONE,
    ERROR_DISPATCH,
    ERROR_RETURN,
    PAYMENT_ISSUE
}

enum class TicketType {
    WRONG_RETURN,
    PAYMENT_ISSUE,
    ERROR_DISPATCH,
    ERROR_RETURN
}

@Entity(tableName = "stores")
data class StoreEntity(
    @PrimaryKey val id: String,
    val storeName: String,
    val marketplace: String,
    val sellerId: String,
    val cid: String,
    val uid: String,
    val email: String,
    val isSelected: Boolean = true,
    val isConnected: Boolean = true,
    val role: String = "ADMIN"
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val sku: String,
    val styleId: String,
    val productName: String,
    val size: String,
    val godownStock: Int,
    val supplierName: String,
    val rate: Int,
    val imageKey: String,
    val marketplace: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val subOrderId: String,
    val sku: String,
    val styleId: String,
    val productName: String,
    val size: String,
    val qty: Int,
    val marginEstimate: Double,
    val sellingPrice: Double,
    val marketplace: String,
    val storeId: String,
    val storeName: String,
    val orderDate: String,
    val dispatchScanDate: String,
    val awb: String,
    val courier: String,
    val packetId: String = "",
    val status: String, // OrderStatus.name
    val paymentStatus: String, // PaymentStatus.name
    val expectedAmount: Double,
    val paidAmount: Double,
    val recoveredAmount: Double = 0.0,
    val errorCategory: String = ErrorCategory.NONE.name,
    val errorNote: String = "",
    val isTodayDispatched: Boolean = false,
    val isTodayReceived: Boolean = false,
    val imageKey: String
) {
    val orderStatusEnum: OrderStatus
        get() = runCatching { OrderStatus.valueOf(status) }.getOrDefault(OrderStatus.PENDING)

    val paymentStatusEnum: PaymentStatus
        get() = runCatching { PaymentStatus.valueOf(paymentStatus) }.getOrDefault(PaymentStatus.UNPAID)

    val errorCategoryEnum: ErrorCategory
        get() = runCatching { ErrorCategory.valueOf(errorCategory) }.getOrDefault(ErrorCategory.NONE)
}

@Entity(tableName = "claim_tickets")
data class ClaimTicketEntity(
    @PrimaryKey val ticketId: String,
    val orderId: String,
    val awb: String,
    val sku: String,
    val storeName: String,
    val marketplace: String,
    val ticketType: String, // TicketType.name
    val issueReason: String,
    val packetCondition: String,
    val description: String,
    val packetId: String,
    val productPhotoUri: String = "",
    val labelPhotoUri: String = "",
    val barcodePhotoUri: String = "",
    val videoUri: String = "",
    val status: String = "Open",
    val createdAt: String
)

@Entity(tableName = "task_notifications")
data class TaskNotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskCode: String,
    val title: String,
    val summary: String,
    val details: String,
    val totalCount: Int,
    val successCount: Int,
    val failedCount: Int,
    val isProcessing: Boolean = false,
    val createdAt: String
)

@Entity(tableName = "support_messages")
data class SupportMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "USER" or "SUPPORT"
    val message: String,
    val timestamp: String,
    val isCallbackConfirmation: Boolean = false
)

data class MarketplacePlatform(
    val id: String,
    val name: String,
    val subtitle: String,
    val badgeText: String,
    val accentHex: Long
)

data class DeliveryOtpEntry(
    val courier: String,
    val storeName: String,
    val maskedPhone: String,
    val storeCode: String,
    val otp: String,
    val expirySecondsRemaining: Int,
    val handoverCount: Int,
    val marketplace: String
)
