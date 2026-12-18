package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OmsDao {

    // Stores
    @Query("SELECT * FROM stores ORDER BY marketplace, storeName")
    fun observeStores(): Flow<List<StoreEntity>>

    @Query("SELECT COUNT(*) FROM stores")
    suspend fun getStoreCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStore(store: StoreEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStores(stores: List<StoreEntity>)

    @Query("UPDATE stores SET isSelected = :selected WHERE id = :storeId")
    suspend fun updateStoreSelection(storeId: String, selected: Boolean)

    // Inventory
    @Query("SELECT * FROM inventory_items ORDER BY productName, size")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventory(items: List<InventoryItemEntity>)

    @Query("UPDATE inventory_items SET godownStock = MAX(0, godownStock + :delta) WHERE sku = :sku")
    suspend fun adjustStockBySku(sku: String, delta: Int)

    // Orders
    @Query("SELECT * FROM orders ORDER BY orderDate DESC, orderId ASC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE orderId = :orderId OR subOrderId = :orderId OR awb = :orderId LIMIT 1")
    suspend fun findOrderByCode(orderId: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<OrderEntity>)

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :newStatus WHERE orderId IN (:orderIds)")
    suspend fun updateOrdersStatus(orderIds: List<String>, newStatus: String)

    @Query("UPDATE orders SET status = :newStatus, isTodayDispatched = :todayDispatched, packetId = :packetId WHERE orderId = :orderId")
    suspend fun markOrderDispatched(
        orderId: String,
        newStatus: String,
        todayDispatched: Boolean,
        packetId: String
    )

    @Query("UPDATE orders SET status = :newStatus, isTodayReceived = :todayReceived WHERE orderId = :orderId")
    suspend fun markOrderReturnScanned(
        orderId: String,
        newStatus: String,
        todayReceived: Boolean
    )

    @Query("UPDATE orders SET errorCategory = :noneCategory WHERE orderId = :orderId")
    suspend fun clearOrderError(orderId: String, noneCategory: String = ErrorCategory.NONE.name)

    // Claim Tickets
    @Query("SELECT * FROM claim_tickets ORDER BY ticketId DESC")
    fun observeTickets(): Flow<List<ClaimTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: ClaimTicketEntity)

    // Task Notifications
    @Query("SELECT * FROM task_notifications ORDER BY id DESC")
    fun observeNotifications(): Flow<List<TaskNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: TaskNotificationEntity): Long

    @Query("UPDATE task_notifications SET summary = :summary, details = :details, successCount = :successCount, failedCount = :failedCount, isProcessing = :isProcessing WHERE id = :id")
    suspend fun updateNotificationProgress(
        id: Long,
        summary: String,
        details: String,
        successCount: Int,
        failedCount: Int,
        isProcessing: Boolean
    )

    @Query("DELETE FROM task_notifications")
    suspend fun clearNotifications()

    // Support Chat
    @Query("SELECT * FROM support_messages ORDER BY id ASC")
    fun observeSupportMessages(): Flow<List<SupportMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportMessage(msg: SupportMessageEntity)
}
