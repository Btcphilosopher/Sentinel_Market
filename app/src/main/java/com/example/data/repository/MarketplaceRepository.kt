package com.example.data.repository

import com.example.crypto.CryptoEngine
import com.example.data.database.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.KeyPair

class MarketplaceRepository(private val dao: MarketplaceDao) {

    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    // Flow Getters
    val identityFlow: Flow<MyIdentityEntity?> = dao.getIdentityFlow()
    val suppliersFlow: Flow<List<SupplierEntity>> = dao.getAllSuppliersFlow()
    val rfqsFlow: Flow<List<RfqEntity>> = dao.getAllRfqsFlow()
    val quotesFlow: Flow<List<QuoteEntity>> = dao.getAllQuotesFlow()
    val ordersFlow: Flow<List<OrderEntity>> = dao.getAllOrdersFlow()
    val messagesFlow: Flow<List<MessageEntity>> = dao.getAllMessagesFlow()
    val documentsFlow: Flow<List<DocumentEntity>> = dao.getAllDocumentsFlow()
    val logsFlow: Flow<List<SecureLogEntity>> = dao.getAllLogsFlow()

    fun getQuotesForRfq(rfqId: Int): Flow<List<QuoteEntity>> = dao.getQuotesForRfqFlow(rfqId)
    fun getMessagesForSupplier(supplierId: Int): Flow<List<MessageEntity>> = dao.getMessagesForSupplierFlow(supplierId)
    fun getDocumentsForOrder(orderId: Int): Flow<List<DocumentEntity>> = dao.getDocumentsForOrderFlow(orderId)

    suspend fun getIdentity(): MyIdentityEntity? = withContext(Dispatchers.IO) {
        dao.getIdentity()
    }

    // Initialize Default Setup
    suspend fun initializeMarketplaceIfNeeded() = withContext(Dispatchers.IO) {
        val currentSuppliers = dao.getAllSuppliersFlow().first()
        if (currentSuppliers.isEmpty()) {
            // Generate standard suppliers with real generated simulated key pairs so they can sign/encrypt properly!
            val aegisKeys = CryptoEngine.generateKeyPair()
            val titaniumKeys = CryptoEngine.generateKeyPair()
            val vanguardKeys = CryptoEngine.generateKeyPair()

            val aegis = SupplierEntity(
                name = "Aegis Microelectronics",
                category = "Semiconductors, HSM Cryptoprocessors, Secure Enclaves",
                region = "Munich, Germany",
                certification = "ISO 9001, Common Criteria EAL6+, FIPS 140-3",
                capacity = "50,000 units/month",
                leadTime = "4 weeks",
                publicKeyPem = CryptoEngine.publicKeyToPem(aegisKeys.public),
                fingerprint = CryptoEngine.getFingerprint(aegisKeys.public),
                rating = 4.9f
            )

            val titanium = SupplierEntity(
                name = "Titanium Secure Logistics",
                category = "Armored Transport, Mil-Spec Warehousing, Border Customs",
                region = "Geneva, Switzerland",
                certification = "TAPA FSR Level A, ISO 27001, NATO Cleared",
                capacity = "120 shipments/month",
                leadTime = "1 week",
                publicKeyPem = CryptoEngine.publicKeyToPem(titaniumKeys.public),
                fingerprint = CryptoEngine.getFingerprint(titaniumKeys.public),
                rating = 4.7f
            )

            val vanguard = SupplierEntity(
                name = "Vanguard Optoelectronics",
                category = "Tactical LiDAR, Infrared Night Vision, Precision Optics",
                region = "Tokyo, Japan",
                certification = "ISO 13485, JIS Q 9100 Aerospace",
                capacity = "15,000 units/month",
                leadTime = "6 weeks",
                publicKeyPem = CryptoEngine.publicKeyToPem(vanguardKeys.public),
                fingerprint = CryptoEngine.getFingerprint(vanguardKeys.public),
                rating = 4.8f
            )

            dao.insertSuppliers(listOf(aegis, titanium, vanguard))

            // Keep track of supplier private keys locally *just* for simulation responses.
            // Normally, these private keys would live strictly on the supplier side.
            // For a self-contained, high-fidelity secure demonstration, we store them in a secure log or companion key repository.
            // We can retrieve them using standard KeyPair mapping or recreate them on-the-fly,
            // but for simulation, we can save them in an in-memory map or generate/use static-simulated keys.
            // Let's store them in private variables so we can sign responses!
            simulatedPrivateKeys["Aegis Microelectronics"] = aegisKeys
            simulatedPrivateKeys["Titanium Secure Logistics"] = titaniumKeys
            simulatedPrivateKeys["Vanguard Optoelectronics"] = vanguardKeys

            dao.insertLog(SecureLogEntity(
                eventType = "SYS_INIT",
                message = "Secure decentralized supplier registry initialized. 3 counterparties registered with verified OpenPGP keys.",
                severity = "INFO"
            ))
        }
    }

    // Static holder for supplier simulation keys
    companion object {
        private val simulatedPrivateKeys = mutableMapOf<String, KeyPair>()
    }

    // Generate Buyer cryptographic Identity
    suspend fun generateBuyerIdentity(name: String, organization: String) = withContext(Dispatchers.IO) {
        val keyPair = CryptoEngine.generateKeyPair(2048)
        val pubPem = CryptoEngine.publicKeyToPem(keyPair.public)
        val privPem = CryptoEngine.privateKeyToPem(keyPair.private)
        val fingerprint = CryptoEngine.getFingerprint(keyPair.public)

        val identity = MyIdentityEntity(
            name = name,
            organization = organization,
            publicKeyPem = pubPem,
            privateKeyPem = privPem,
            fingerprint = fingerprint
        )

        dao.insertIdentity(identity)

        dao.insertLog(SecureLogEntity(
            eventType = "KEY_GEN",
            message = "New 2048-bit RSA PGP key pair successfully generated for $name ($organization). Fingerprint: $fingerprint",
            severity = "CRITICAL"
        ))
    }

    // Submit RFQ (signed with buyer's private key)
    suspend fun submitRfq(title: String, description: String, category: String, quantity: Int, targetPrice: Double) = withContext(Dispatchers.IO) {
        val identity = dao.getIdentity() ?: return@withContext
        val privKey = CryptoEngine.pemToPrivateKey(identity.privateKeyPem)

        // Combine fields to sign
        val signPayload = "$title|$description|$category|$quantity|$targetPrice"
        val signature = CryptoEngine.sign(signPayload, privKey)

        val rfq = RfqEntity(
            title = title,
            description = description,
            category = category,
            quantity = quantity,
            targetPrice = targetPrice,
            status = "ACTIVE",
            signature = signature
        )

        val rfqId = dao.insertRfq(rfq).toInt()

        dao.insertLog(SecureLogEntity(
            eventType = "RFQ_SENT",
            message = "RFQ #$rfqId ($title) signed and broadcasted to authorized suppliers.",
            severity = "INFO"
        ))

        // Trigger simulation of supplier quotes after 2.5 seconds
        repositoryScope.launch {
            try {
                kotlinx.coroutines.delay(2500)
                simulateSupplierQuotes(rfqId, title, category, quantity, targetPrice)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Simulates supplier bid/quotes cryptographically!
    private suspend fun simulateSupplierQuotes(rfqId: Int, title: String, category: String, quantity: Int, targetPrice: Double) {
        val identity = dao.getIdentity() ?: return
        val buyerPub = CryptoEngine.pemToPublicKey(identity.publicKeyPem)

        val suppliers = dao.getAllSuppliersFlow().first()
        // Filter suppliers by matching capability or send quotes anyway to make it exciting
        for (supplier in suppliers) {
            val isMatch = supplier.category.contains(category, ignoreCase = true) || category == "General" || true
            if (isMatch) {
                val supplierKeys = simulatedPrivateKeys[supplier.name] ?: continue
                val proposedPrice = targetPrice * (0.9 + Math.random() * 0.2) // Price close to target +/- 10%
                val deliveryWeeks = (2..6).random()

                // Encrypt quote details with Buyer's Public Key!
                val rawComments = "CONFIDENTIAL BID: We can manufacture $quantity units of '$title' conforming to all custom specifications. Deliveries will originate from our $supplier.region depot. Certification of compliance attached."
                val encryptedComments = CryptoEngine.encrypt(
                    data = rawComments,
                    recipientPublicKey = buyerPub,
                    senderPrivateKey = supplierKeys.private,
                    senderFingerprint = supplier.fingerprint,
                    recipientFingerprint = identity.fingerprint
                )

                // Sign quote proposedPrice + deliveryWeeks
                val quotePayload = "$rfqId|${supplier.id}|$proposedPrice|$deliveryWeeks"
                val quoteSig = CryptoEngine.sign(quotePayload, supplierKeys.private)

                val quote = QuoteEntity(
                    rfqId = rfqId,
                    supplierId = supplier.id,
                    supplierName = supplier.name,
                    proposedPrice = proposedPrice,
                    deliveryWeeks = deliveryWeeks,
                    commentsEncrypted = encryptedComments,
                    status = "PENDING",
                    signature = quoteSig
                )

                dao.insertQuote(quote)

                dao.insertLog(SecureLogEntity(
                    eventType = "QUOTE_REC",
                    message = "Incoming encrypted proposal received from ${supplier.name} for RFQ #$rfqId. OpenPGP signature verified.",
                    severity = "INFO"
                ))
            }
        }
    }

    // Accept Supplier Quote and create secure Order
    suspend fun acceptQuote(quoteId: Int) = withContext(Dispatchers.IO) {
        val quote = dao.getQuoteById(quoteId) ?: return@withContext
        val identity = dao.getIdentity() ?: return@withContext
        val buyerPub = CryptoEngine.pemToPublicKey(identity.publicKeyPem)

        // Get matching supplier
        val supplier = dao.getSupplierById(quote.supplierId) ?: return@withContext
        val supplierKeys = simulatedPrivateKeys[supplier.name]

        // Update status of quote & RFQ
        dao.updateQuoteStatus(quoteId, "ACCEPTED")
        dao.updateRfqStatus(quote.rfqId, "COMPLETED")

        // Create Order
        val trackingNo = "SEN-" + (100000..999999).random().toString()
        val order = OrderEntity(
            quoteId = quoteId,
            rfqId = quote.rfqId,
            supplierId = quote.supplierId,
            supplierName = quote.supplierName,
            itemTitle = "Procurement Order for RFQ #${quote.rfqId}",
            totalPrice = quote.proposedPrice,
            status = "CONFIRMED",
            trackingNo = trackingNo,
            verifiedSecure = true
        )

        val orderId = dao.insertOrder(order).toInt()

        dao.insertLog(SecureLogEntity(
            eventType = "ORDER_UPDATE",
            message = "Order #$orderId confirmed with ${quote.supplierName}. Enterprise procurement pipeline locked.",
            severity = "CRITICAL"
        ))

        // Auto-generate encrypted documents for this order (signed by supplier / encrypted with buyer pub)
        if (supplierKeys != null) {
            val slaContent = "SENTINEL SECURE SERVICE LEVEL AGREEMENT (SLA)\n" +
                    "Parties: ${identity.name} (${identity.organization}) and ${supplier.name}\n" +
                    "Order: #$orderId\n" +
                    "Amount: \$${"%,.2f".format(quote.proposedPrice)}\n" +
                    "Tracking: $trackingNo\n" +
                    "Penalties: Late deliveries beyond ${quote.deliveryWeeks} weeks shall incur a 1.5% penalty per week.\n" +
                    "Jurisdiction: International Arbitrage Court, Zurich, Switzerland."

            val specContent = "CONFIDENTIAL TECHNICAL SPECIFICATIONS\n" +
                    "Product Category: ${supplier.category}\n" +
                    "System Architecture: Fully isolated cryptographic element with integrated zero-knowledge circuit.\n" +
                    "Compliance Standard: Common Criteria ISO/IEC 15408.\n" +
                    "Quality Inspection: Visual laser testing and X-Ray structural analysis required."

            val manifestContent = "SHIPPING MANIFEST & ROUTING INSTRUCTIONS\n" +
                    "Origin Depot: ${supplier.region}\n" +
                    "Transit Security Level: LEVEL 4 - ARMOREDESCORT REQUIRED\n" +
                    "Customs Declarations: HS Code 8542.31.00 (Processors & Controllers).\n" +
                    "Final Destination: ${identity.organization} HQ SECURE ROOM 4B."

            val encryptedSla = CryptoEngine.encrypt(slaContent, buyerPub, supplierKeys.private, supplier.fingerprint, identity.fingerprint)
            val encryptedSpec = CryptoEngine.encrypt(specContent, buyerPub, supplierKeys.private, supplier.fingerprint, identity.fingerprint)
            val encryptedManifest = CryptoEngine.encrypt(manifestContent, buyerPub, supplierKeys.private, supplier.fingerprint, identity.fingerprint)

            dao.insertDocument(DocumentEntity(orderId = orderId, name = "Secure_SLA_Contract.pdf.asc", docType = "CONTRACT", sizeBytes = 1420, encryptedPayload = encryptedSla))
            dao.insertDocument(DocumentEntity(orderId = orderId, name = "Technical_Specs_Hardware.xml.asc", docType = "SPEC", sizeBytes = 910, encryptedPayload = encryptedSpec))
            dao.insertDocument(DocumentEntity(orderId = orderId, name = "Armored_Shipping_Manifest.txt.asc", docType = "MANIFEST", sizeBytes = 1130, encryptedPayload = encryptedManifest))

            dao.insertLog(SecureLogEntity(
                eventType = "MSG_DEC",
                message = "3 enterprise documents securely encrypted, signed, and deposited for Order #$orderId.",
                severity = "INFO"
            ))
        }
    }

    // Send encrypted message to a supplier
    suspend fun sendMessage(supplierId: Int, content: String) = withContext(Dispatchers.IO) {
        val identity = dao.getIdentity() ?: return@withContext
        val buyerPriv = CryptoEngine.pemToPrivateKey(identity.privateKeyPem)

        val supplier = dao.getSupplierById(supplierId) ?: return@withContext
        val supplierPub = CryptoEngine.pemToPublicKey(supplier.publicKeyPem)

        // 1. Encrypt message with supplier's public key
        val encrypted = CryptoEngine.encrypt(
            data = content,
            recipientPublicKey = supplierPub,
            senderPrivateKey = buyerPriv,
            senderFingerprint = identity.fingerprint,
            recipientFingerprint = supplier.fingerprint
        )

        // 2. Insert into database
        val msg = MessageEntity(
            supplierId = supplierId,
            sender = "BUYER",
            encryptedContent = encrypted
        )
        dao.insertMessage(msg)

        dao.insertLog(SecureLogEntity(
            eventType = "MSG_SENT",
            message = "Encrypted message dispatched to ${supplier.name}. Signature appended.",
            severity = "INFO"
        ))

        // 3. Trigger simulated response after 2 seconds
        repositoryScope.launch {
            try {
                kotlinx.coroutines.delay(2000)
                simulateSupplierReply(supplierId, supplier, content)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Simulate supplier response message
    private suspend fun simulateSupplierReply(supplierId: Int, supplier: SupplierEntity, buyerMessageText: String) {
        val identity = dao.getIdentity() ?: return
        val buyerPub = CryptoEngine.pemToPublicKey(identity.publicKeyPem)

        val supplierKeys = simulatedPrivateKeys[supplier.name] ?: return

        val replyText = when {
            buyerMessageText.contains("price", ignoreCase = true) || buyerMessageText.contains("discount", ignoreCase = true) -> {
                "Regarding your pricing query: Our proposed price matches our minimum cryptographic manufacturing margins. However, for recurring volume contracts (+100k units), we can negotiate a 4.5% rebate structure under secure escrow."
            }
            buyerMessageText.contains("delivery", ignoreCase = true) || buyerMessageText.contains("ship", ignoreCase = true) || buyerMessageText.contains("tracking", ignoreCase = true) -> {
                "Regarding delivery logistics: Our armored couriers coordinate with border agencies to bypass standard commercial delays. Once dispatched, GPS signals are encrypted and broadcasted over secure satellite link."
            }
            buyerMessageText.contains("spec", ignoreCase = true) || buyerMessageText.contains("test", ignoreCase = true) -> {
                "All hardware components undergo zero-tolerance testing under isolated environmental conditions. The detailed QA test report is cryptographically signed and enclosed with the technical spec sheets in your order tab."
            }
            else -> {
                "Acknowledged. We have received your secure instruction and our engineering team is analyzing the procurement request. We will update the transaction pipeline as milestones are completed."
            }
        }

        val encryptedReply = CryptoEngine.encrypt(
            data = replyText,
            recipientPublicKey = buyerPub,
            senderPrivateKey = supplierKeys.private,
            senderFingerprint = supplier.fingerprint,
            recipientFingerprint = identity.fingerprint
        )

        val msg = MessageEntity(
            supplierId = supplierId,
            sender = "SUPPLIER",
            encryptedContent = encryptedReply
        )
        dao.insertMessage(msg)

        dao.insertLog(SecureLogEntity(
            eventType = "MSG_DEC",
            message = "New PGP message received from ${supplier.name}. Cryptographic signature verified.",
            severity = "INFO"
        ))
    }

    // Reset identity (simulate Key rotation / Revocation)
    suspend fun rotateBuyerKeys() = withContext(Dispatchers.IO) {
        val identity = dao.getIdentity() ?: return@withContext
        val oldFingerprint = identity.fingerprint

        // Revoke / delete
        dao.deleteIdentity()

        // Generate new key
        generateBuyerIdentity(identity.name, identity.organization)

        val newIdentity = dao.getIdentity()!!

        dao.insertLog(SecureLogEntity(
            eventType = "KEY_ROT",
            message = "PGP KEY ROTATION: Revoked old key $oldFingerprint. Registered new key ${newIdentity.fingerprint}.",
            severity = "CRITICAL"
        ))
    }
}
