package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketplaceDao {

    // Identity
    @Query("SELECT * FROM my_identity LIMIT 1")
    fun getIdentityFlow(): Flow<MyIdentityEntity?>

    @Query("SELECT * FROM my_identity LIMIT 1")
    suspend fun getIdentity(): MyIdentityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdentity(identity: MyIdentityEntity)

    @Query("DELETE FROM my_identity")
    suspend fun deleteIdentity()

    // Suppliers
    @Query("SELECT * FROM suppliers ORDER BY id ASC")
    fun getAllSuppliersFlow(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers WHERE id = :id")
    suspend fun getSupplierById(id: Int): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuppliers(suppliers: List<SupplierEntity>)

    // RFQs
    @Query("SELECT * FROM rfqs ORDER BY createdTime DESC")
    fun getAllRfqsFlow(): Flow<List<RfqEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRfq(rfq: RfqEntity): Long

    @Query("UPDATE rfqs SET status = :status WHERE id = :id")
    suspend fun updateRfqStatus(id: Int, status: String)

    // Quotes
    @Query("SELECT * FROM quotes ORDER BY createdTime DESC")
    fun getAllQuotesFlow(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE rfqId = :rfqId ORDER BY proposedPrice ASC")
    fun getQuotesForRfqFlow(rfqId: Int): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE id = :id")
    suspend fun getQuoteById(id: Int): QuoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: QuoteEntity): Long

    @Query("UPDATE quotes SET status = :status WHERE id = :id")
    suspend fun updateQuoteStatus(id: Int, status: String)

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdTime DESC")
    fun getAllOrdersFlow(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id")
    fun getOrderByIdFlow(id: Int): Flow<OrderEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Int, status: String)

    // Messages
    @Query("SELECT * FROM messages WHERE supplierId = :supplierId ORDER BY timestamp ASC")
    fun getMessagesForSupplierFlow(supplierId: Int): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllMessagesFlow(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    // Documents
    @Query("SELECT * FROM documents WHERE orderId = :orderId")
    fun getDocumentsForOrderFlow(orderId: Int): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents ORDER BY createdTime DESC")
    fun getAllDocumentsFlow(): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity): Long

    // Secure Logs
    @Query("SELECT * FROM secure_logs ORDER BY timestamp DESC")
    fun getAllLogsFlow(): Flow<List<SecureLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SecureLogEntity): Long
}
