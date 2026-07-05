package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "my_identity")
data class MyIdentityEntity(
    @PrimaryKey val id: Int = 1, // Only 1 local identity
    val name: String,
    val organization: String,
    val publicKeyPem: String,
    val privateKeyPem: String, // Kept in local Room (simulated secure element)
    val fingerprint: String,
    val createdTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String, // comma-separated capabilities e.g. "Semiconductors, Optoelectronics"
    val region: String,
    val certification: String, // e.g. "ISO 9001, AS9100D"
    val capacity: String, // e.g. "100k units/month"
    val leadTime: String, // e.g. "3-4 weeks"
    val publicKeyPem: String,
    val fingerprint: String,
    val rating: Float = 4.8f
)

@Entity(tableName = "rfqs")
data class RfqEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val quantity: Int,
    val targetPrice: Double,
    val status: String, // "DRAFT", "ACTIVE", "COMPLETED"
    val createdTime: Long = System.currentTimeMillis(),
    val signature: String // Cryptographic signature of RFQ payload
)

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val rfqId: Int,
    val supplierId: Int,
    val supplierName: String,
    val proposedPrice: Double,
    val deliveryWeeks: Int,
    val commentsEncrypted: String, // Armored message containing detailed description
    val status: String, // "PENDING", "ACCEPTED", "REJECTED"
    val signature: String,
    val createdTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quoteId: Int,
    val rfqId: Int,
    val supplierId: Int,
    val supplierName: String,
    val itemTitle: String,
    val totalPrice: Double,
    val status: String, // "CONFIRMED", "SHIPPED", "DELIVERED"
    val trackingNo: String,
    val createdTime: Long = System.currentTimeMillis(),
    val verifiedSecure: Boolean = true
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val supplierId: Int,
    val sender: String, // "BUYER" or "SUPPLIER"
    val encryptedContent: String, // The armored PGP text
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val name: String,
    val docType: String, // "CONTRACT", "INVOICE", "SPEC", "MANIFEST"
    val sizeBytes: Long,
    val encryptedPayload: String, // Base64 ciphertext
    val createdTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "secure_logs")
data class SecureLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventType: String, // "KEY_GEN", "RFQ_SENT", "QUOTE_REC", "MSG_DEC", "ORDER_UPDATE"
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val severity: String = "INFO" // "INFO", "WARNING", "CRITICAL"
)
