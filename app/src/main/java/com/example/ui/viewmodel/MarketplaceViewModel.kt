package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.crypto.CryptoEngine
import com.example.data.database.AppDatabase
import com.example.data.database.MyIdentityEntity
import com.example.data.database.SupplierEntity
import com.example.data.database.RfqEntity
import com.example.data.database.QuoteEntity
import com.example.data.database.OrderEntity
import com.example.data.database.MessageEntity
import com.example.data.database.DocumentEntity
import com.example.data.database.SecureLogEntity
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MarketplaceRepository

    val identity: StateFlow<MyIdentityEntity?>
    val suppliers: StateFlow<List<SupplierEntity>>
    val rfqs: StateFlow<List<RfqEntity>>
    val quotes: StateFlow<List<QuoteEntity>>
    val orders: StateFlow<List<OrderEntity>>
    val logs: StateFlow<List<SecureLogEntity>>
    val documents: StateFlow<List<DocumentEntity>>

    // In-memory cache for decrypted items (keyed by payload base64 / content hash)
    val decryptedCache = mutableStateMapOf<String, DecryptState>()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = MarketplaceRepository(db.marketplaceDao())

        identity = repository.identityFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        suppliers = repository.suppliersFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        rfqs = repository.rfqsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        quotes = repository.quotesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        orders = repository.ordersFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        logs = repository.logsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        documents = repository.documentsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Initialize default mock suppliers and key pairs
        viewModelScope.launch {
            repository.initializeMarketplaceIfNeeded()
        }
    }

    // Actions
    fun createIdentity(name: String, organization: String) {
        viewModelScope.launch {
            repository.generateBuyerIdentity(name, organization)
        }
    }

    fun submitRfq(title: String, description: String, category: String, quantity: Int, targetPrice: Double) {
        viewModelScope.launch {
            repository.submitRfq(title, description, category, quantity, targetPrice)
        }
    }

    fun acceptQuote(quoteId: Int) {
        viewModelScope.launch {
            repository.acceptQuote(quoteId)
        }
    }

    fun sendSecureMessage(supplierId: Int, content: String) {
        viewModelScope.launch {
            repository.sendMessage(supplierId, content)
        }
    }

    fun rotateKeys() {
        viewModelScope.launch {
            // Clear decrypted cache since old private key is revoked!
            decryptedCache.clear()
            repository.rotateBuyerKeys()
        }
    }

    // Get messages for a supplier
    fun getMessagesForSupplier(supplierId: Int): Flow<List<MessageEntity>> {
        return repository.getMessagesForSupplier(supplierId)
    }

    // Get quotes for an RFQ
    fun getQuotesForRfq(rfqId: Int): Flow<List<QuoteEntity>> {
        return repository.getQuotesForRfq(rfqId)
    }

    // Get documents for an order
    fun getDocumentsForOrder(orderId: Int): Flow<List<DocumentEntity>> {
        return repository.getDocumentsForOrder(orderId)
    }

    // Cryptographically decrypt an armored message/payload in-app
    fun decryptPayload(payload: String, senderSupplierName: String) {
        viewModelScope.launch {
            decryptedCache[payload] = DecryptState.Decrypting

            val id = repository.getIdentity()
            if (id == null) {
                decryptedCache[payload] = DecryptState.Error("No cryptographic identity registered.")
                return@launch
            }

            try {
                // Find matching supplier
                val supplierList = suppliers.value
                val supplier = supplierList.find { it.name == senderSupplierName }
                if (supplier == null) {
                    decryptedCache[payload] = DecryptState.Error("Supplier identity not found.")
                    return@launch
                }

                val recipientPrivKey = CryptoEngine.pemToPrivateKey(id.privateKeyPem)
                val senderPubKey = CryptoEngine.pemToPublicKey(supplier.publicKeyPem)

                when (val result = CryptoEngine.decrypt(payload, recipientPrivKey, senderPubKey)) {
                    is CryptoEngine.DecryptionResult.Success -> {
                        decryptedCache[payload] = DecryptState.Success(
                            plainText = result.text,
                            signatureVerified = result.signatureVerified,
                            senderFingerprint = result.senderFingerprint
                        )
                    }
                    is CryptoEngine.DecryptionResult.Error -> {
                        decryptedCache[payload] = DecryptState.Error(result.error)
                    }
                }
            } catch (e: Exception) {
                decryptedCache[payload] = DecryptState.Error("Decryption failed: ${e.localizedMessage}")
            }
        }
    }

    sealed class DecryptState {
        object Decrypting : DecryptState()
        data class Success(val plainText: String, val signatureVerified: Boolean, val senderFingerprint: String) : DecryptState()
        data class Error(val error: String) : DecryptState()
    }
}
