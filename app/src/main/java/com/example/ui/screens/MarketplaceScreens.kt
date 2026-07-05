package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MarketplaceViewModel
import java.text.SimpleDateFormat
import java.util.*

// Helper function to format timestamp
fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun OnboardingScreen(
    viewModel: MarketplaceViewModel,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var organization by remember { mutableStateOf("") }
    var keySize by remember { mutableStateOf(2048) }
    var isGenerating by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SentinelDarkBg, SentinelSurface)
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .statusBarsPadding()
        ) {
            // Header Logo Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(SentinelPrimary, SentinelSecondary)))
                    .border(1.dp, SentinelPrimary.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = "Sentinel Shield Logo",
                    tint = SentinelDarkBg,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "SENTINEL MARKET",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = SentinelPrimary,
                letterSpacing = 2.sp
            )

            Text(
                text = "Encrypted Procurement Platform",
                fontSize = 14.sp,
                color = SentinelTextSecondary,
                fontWeight = FontWeight.Light,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = SentinelSurface),
                border = BorderStroke(1.dp, SentinelBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "REGISTER NEW CRYPTOGRAPHIC IDENTITY",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SentinelSecondary,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (!isGenerating) name = it },
                        label = { Text("Buyer Name / Contact Person") },
                        placeholder = { Text("e.g. Chief Procurement Officer") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SentinelPrimary,
                            unfocusedBorderColor = SentinelBorder,
                            focusedLabelColor = SentinelPrimary,
                            unfocusedLabelColor = SentinelTextSecondary
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = organization,
                        onValueChange = { if (!isGenerating) organization = it },
                        label = { Text("Organization Name") },
                        placeholder = { Text("e.g. Aerotech Defense Ltd.") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SentinelPrimary,
                            unfocusedBorderColor = SentinelBorder,
                            focusedLabelColor = SentinelPrimary,
                            unfocusedLabelColor = SentinelTextSecondary
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Select PGP RSA Key Strength",
                        fontSize = 12.sp,
                        color = SentinelTextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf(1024, 2048, 4096).forEach { size ->
                            val selected = keySize == size
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) SentinelPrimary.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) SentinelPrimary else SentinelBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { if (!isGenerating) keySize = size }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$size-bit",
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) SentinelPrimary else SentinelTextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    if (isGenerating) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(color = SentinelPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Generating RSA keypair & hashing fingerprint...",
                                fontSize = 12.sp,
                                color = SentinelTextSecondary
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                if (name.isNotBlank() && organization.isNotBlank()) {
                                    isGenerating = true
                                    viewModel.createIdentity(name, organization)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SentinelPrimary,
                                contentColor = SentinelDarkBg
                            ),
                            enabled = name.isNotBlank() && organization.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.VpnKey, contentDescription = "Generate")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GENERATE PRIVATE & PUBLIC PGP KEYS", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MainMarketplaceLayout(
    viewModel: MarketplaceViewModel,
    identity: MyIdentityEntity,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(0) }
    var activeRfqIdForQuotes by remember { mutableStateOf<Int?>(null) }
    var activeSupplierChatId by remember { mutableStateOf<Int?>(null) }
    var showCreateRfqForm by remember { mutableStateOf(false) }
    var selectedOrderForVault by remember { mutableStateOf<OrderEntity?>(null) }

    val suppliers by viewModel.suppliers.collectAsState()
    val rfqs by viewModel.rfqs.collectAsState()
    val quotes by viewModel.quotes.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val logs by viewModel.logs.collectAsState()
    val documents by viewModel.documents.collectAsState()

    // Screen routes & handling back navigation properly
    Scaffold(
        bottomBar = {
            if (activeSupplierChatId == null && !showCreateRfqForm && activeRfqIdForQuotes == null && selectedOrderForVault == null) {
                NavigationBar(
                    containerColor = SentinelSurface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    val tabs = listOf(
                        Triple("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
                        Triple("RFQs", Icons.Filled.Assignment, Icons.Outlined.Assignment),
                        Triple("Messages", Icons.Filled.Chat, Icons.Outlined.Chat),
                        Triple("Orders", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping),
                        Triple("Compliance", Icons.Filled.List, Icons.Outlined.List)
                    )

                    tabs.forEachIndexed { index, tab ->
                        val isSelected = currentTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = index },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.second else tab.third,
                                    contentDescription = tab.first
                                )
                            },
                            label = { Text(tab.first, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SentinelPrimary,
                                selectedTextColor = SentinelPrimary,
                                indicatorColor = SentinelPrimary.copy(alpha = 0.1f),
                                unselectedIconColor = SentinelTextSecondary,
                                unselectedTextColor = SentinelTextSecondary
                            )
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        modifier = modifier
            .fillMaxSize()
            .background(SentinelDarkBg)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Nested navigation screen handlers
            when {
                activeSupplierChatId != null -> {
                    val supplier = suppliers.find { it.id == activeSupplierChatId }
                    if (supplier != null) {
                        ChatDetailScreen(
                            viewModel = viewModel,
                            supplier = supplier,
                            identity = identity,
                            onBack = { activeSupplierChatId = null }
                        )
                    } else {
                        activeSupplierChatId = null
                    }
                }
                showCreateRfqForm -> {
                    CreateRfqScreen(
                        viewModel = viewModel,
                        onBack = { showCreateRfqForm = false }
                    )
                }
                activeRfqIdForQuotes != null -> {
                    val rfq = rfqs.find { it.id == activeRfqIdForQuotes }
                    if (rfq != null) {
                        RfqDetailQuotesScreen(
                            viewModel = viewModel,
                            rfq = rfq,
                            onBack = { activeRfqIdForQuotes = null }
                        )
                    } else {
                        activeRfqIdForQuotes = null
                    }
                }
                selectedOrderForVault != null -> {
                    OrderVaultScreen(
                        viewModel = viewModel,
                        order = selectedOrderForVault!!,
                        onBack = { selectedOrderForVault = null }
                    )
                }
                else -> {
                    // Standard bottom tabs
                    when (currentTab) {
                        0 -> DashboardTab(
                            viewModel = viewModel,
                            identity = identity,
                            suppliersCount = suppliers.size,
                            activeRfqsCount = rfqs.count { it.status == "ACTIVE" },
                            activeOrdersCount = orders.count { it.status != "DELIVERED" },
                            logs = logs.take(6),
                            onCreateRfq = { showCreateRfqForm = true }
                        )
                        1 -> RfqsTab(
                            rfqs = rfqs,
                            onRfqSelected = { activeRfqIdForQuotes = it.id },
                            onCreateRfq = { showCreateRfqForm = true }
                        )
                        2 -> MessagesTab(
                            suppliers = suppliers,
                            onChatSelected = { activeSupplierChatId = it.id }
                        )
                        3 -> OrdersTab(
                            orders = orders,
                            onOrderVaultSelected = { selectedOrderForVault = it }
                        )
                        4 -> ComplianceTab(
                            logs = logs
                        )
                    }
                }
            }
        }
    }
}

// 1. DASHBOARD TAB
@Composable
fun DashboardTab(
    viewModel: MarketplaceViewModel,
    identity: MyIdentityEntity,
    suppliersCount: Int,
    activeRfqsCount: Int,
    activeOrdersCount: Int,
    logs: List<SecureLogEntity>,
    onCreateRfq: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header Banner
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(SentinelSurface, SentinelCard)
                        )
                    )
                    .border(1.dp, SentinelBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Shield",
                        tint = SentinelPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SENTINEL PROTOCOL ONLINE",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SentinelPrimary,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Welcome back, Operator.",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SentinelTextPrimary
                )

                Text(
                    text = "Decrypting procurement pipelines in secure real-time.",
                    fontSize = 12.sp,
                    color = SentinelTextSecondary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Stats Cards Grid Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Counterparties",
                    value = "$suppliersCount Verified",
                    icon = Icons.Filled.Business,
                    color = SentinelSecondary,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Active RFQs",
                    value = "$activeRfqsCount Broadcasted",
                    icon = Icons.Filled.Campaign,
                    color = SentinelPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Cryptographic Key Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SentinelSurface),
                border = BorderStroke(1.dp, SentinelBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.VpnKey, contentDescription = "Key", tint = SentinelPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("BUYER IDENTITY PGP KEY", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = { viewModel.rotateKeys() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.RotateRight, contentDescription = "Rotate", tint = SentinelSecondary, modifier = Modifier.size(20.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Name: ${identity.name}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "Organization: ${identity.organization}", fontSize = 13.sp, color = SentinelTextSecondary)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Fingerprint Hash", fontSize = 11.sp, color = SentinelTextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(SentinelDarkBg)
                            .border(1.dp, SentinelBorder, RoundedCornerShape(6.dp))
                            .clickable {
                                clipboardManager.setText(AnnotatedString(identity.fingerprint))
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = identity.fingerprint,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = SentinelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = "Copy", tint = SentinelTextSecondary, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        // Quick Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCreateRfq,
                    colors = ButtonDefaults.buttonColors(containerColor = SentinelPrimary, contentColor = SentinelDarkBg),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CREATE NEW RFQ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Live Secure Logs Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DECENTRALIZED ENCRYPTED SECURITY LOGS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SentinelTextSecondary,
                    letterSpacing = 1.sp
                )
                Icon(imageVector = Icons.Filled.Lock, contentDescription = "Secure", tint = SentinelPrimary, modifier = Modifier.size(16.dp))
            }
        }

        // Logs List
        if (logs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No secure logs recorded yet.", color = SentinelTextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            items(logs) { log ->
                LogItemRow(log)
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SentinelSurface),
        border = BorderStroke(1.dp, SentinelBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontSize = 12.sp, color = SentinelTextSecondary)
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SentinelTextPrimary, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
fun LogItemRow(log: SecureLogEntity) {
    val severityColor = when (log.severity) {
        "CRITICAL" -> SentinelCritical
        "WARNING" -> SentinelWarning
        else -> SentinelPrimary
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SentinelSurface.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, SentinelBorder.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Severity Indicator dot
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(severityColor)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = log.eventType, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = severityColor)
                    Text(text = formatTimestamp(log.timestamp), fontSize = 10.sp, color = SentinelTextSecondary)
                }
                Text(text = log.message, fontSize = 12.sp, color = SentinelTextPrimary, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

// 2. RFQs TAB
@Composable
fun RfqsTab(
    rfqs: List<RfqEntity>,
    onRfqSelected: (RfqEntity) -> Unit,
    onCreateRfq: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SECURE REQUESTS FOR QUOTE",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = SentinelTextPrimary
                        )
                        Text(
                            text = "Manage your pipeline broadcast requests cryptographically.",
                            fontSize = 12.sp,
                            color = SentinelTextSecondary
                        )
                    }
                }
            }

            if (rfqs.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.AssignmentLate, contentDescription = "None", tint = SentinelTextSecondary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No RFQs broadcasted yet.", color = SentinelTextSecondary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onCreateRfq,
                            colors = ButtonDefaults.buttonColors(containerColor = SentinelPrimary, contentColor = SentinelDarkBg)
                        ) {
                            Text("Create First RFQ")
                        }
                    }
                }
            } else {
                items(rfqs) { rfq ->
                    RfqItemRow(rfq = rfq, onClick = { onRfqSelected(rfq) })
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = onCreateRfq,
            containerColor = SentinelPrimary,
            contentColor = SentinelDarkBg,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(imageVector = Icons.Filled.Add, contentDescription = "Create RFQ")
        }
    }
}

@Composable
fun RfqItemRow(
    rfq: RfqEntity,
    onClick: () -> Unit
) {
    val activeColor = if (rfq.status == "ACTIVE") SentinelPrimary else SentinelTextSecondary

    Card(
        colors = CardDefaults.cardColors(containerColor = SentinelSurface),
        border = BorderStroke(1.dp, SentinelBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rfq.category.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SentinelSecondary
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(activeColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = rfq.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = activeColor)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = rfq.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SentinelTextPrimary)
            Text(text = rfq.description, fontSize = 13.sp, color = SentinelTextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = SentinelBorder, thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.ShoppingBag, contentDescription = "Quantity", tint = SentinelTextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Qty: ${rfq.quantity}", fontSize = 12.sp, color = SentinelTextSecondary)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.AttachMoney, contentDescription = "Target", tint = SentinelTextSecondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Target: \$${"%,.2f".format(rfq.targetPrice)}", fontSize = 12.sp, color = SentinelTextPrimary, fontWeight = FontWeight.SemiBold)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.VerifiedUser, contentDescription = "Signed", tint = SentinelPrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "SIGNED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SentinelPrimary)
                }
            }
        }
    }
}

// RFQ DETAIL WITH BIDS/QUOTES LIST
@Composable
fun RfqDetailQuotesScreen(
    viewModel: MarketplaceViewModel,
    rfq: RfqEntity,
    onBack: () -> Unit
) {
    val quotes by viewModel.getQuotesForRfq(rfq.id).collectAsState(initial = emptyList<QuoteEntity>())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SentinelPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "RFQ Pipeline Proposals", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Rfq Summary Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SentinelCard),
            border = BorderStroke(1.dp, SentinelBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = rfq.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = rfq.description, fontSize = 13.sp, color = SentinelTextSecondary, modifier = Modifier.padding(top = 4.dp))

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "RFQ Cryptographic SHA-256 Digital Signature:",
                    fontSize = 10.sp,
                    color = SentinelTextSecondary
                )
                Text(
                    text = rfq.signature,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = SentinelPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "INCOMING SUPPLIER COUNTER-BIDS (${quotes.size})",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = SentinelTextSecondary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (quotes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = SentinelPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Awaiting encrypted proposals from verified suppliers...", color = SentinelTextSecondary, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(quotes) { quote ->
                    QuoteBidItemRow(
                        viewModel = viewModel,
                        quote = quote,
                        onAccept = {
                            viewModel.acceptQuote(quote.id)
                            onBack()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QuoteBidItemRow(
    viewModel: MarketplaceViewModel,
    quote: QuoteEntity,
    onAccept: () -> Unit
) {
    val decryptState = viewModel.decryptedCache[quote.commentsEncrypted]
    var showRawAscii by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = SentinelSurface),
        border = BorderStroke(1.dp, SentinelBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = quote.supplierName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SentinelTextPrimary)

                if (quote.status == "ACCEPTED") {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SentinelPrimary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = "ACCEPTED & ORDERED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SentinelPrimary)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SentinelWarning.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = "PENDING REVIEW", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SentinelWarning)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "PROPOSED UNIT PRICE", fontSize = 11.sp, color = SentinelTextSecondary)
                    Text(text = "\$${"%,.2f".format(quote.proposedPrice)}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SentinelPrimary)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "LEAD TIME", fontSize = 11.sp, color = SentinelTextSecondary)
                    Text(text = "${quote.deliveryWeeks} Weeks", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SentinelTextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Encrypted Comments box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SentinelDarkBg)
                    .border(1.dp, SentinelBorder, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (decryptState is MarketplaceViewModel.DecryptState.Success) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = "Encrypted",
                            tint = if (decryptState is MarketplaceViewModel.DecryptState.Success) SentinelPrimary else SentinelWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (decryptState is MarketplaceViewModel.DecryptState.Success) "DECRYPTED PROPOSAL COMMENTS" else "SECURE PGP ENCRYPTED BODY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (decryptState is MarketplaceViewModel.DecryptState.Success) SentinelPrimary else SentinelWarning
                        )
                    }

                    if (decryptState !is MarketplaceViewModel.DecryptState.Success) {
                        Text(
                            text = if (showRawAscii) "Hide Code" else "Show Cipher",
                            fontSize = 10.sp,
                            color = SentinelSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { showRawAscii = !showRawAscii }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                when (decryptState) {
                    is MarketplaceViewModel.DecryptState.Success -> {
                        Text(text = decryptState.plainText, fontSize = 13.sp, color = SentinelTextPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = SentinelBorder, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.Verified, contentDescription = "Verified", tint = SentinelPrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Signature: VERIFIED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SentinelPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "FP: ...${decryptState.senderFingerprint.takeLast(14)}",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = SentinelTextSecondary
                            )
                        }
                    }
                    is MarketplaceViewModel.DecryptState.Decrypting -> {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = SentinelPrimary)
                    }
                    is MarketplaceViewModel.DecryptState.Error -> {
                        Text(text = "Error: ${decryptState.error}", fontSize = 12.sp, color = SentinelCritical)
                    }
                    else -> {
                        if (showRawAscii) {
                            Text(
                                text = quote.commentsEncrypted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = SentinelTextSecondary,
                                maxLines = 6,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(text = "This bid contains highly sensitive enterprise terms. Click below to decrypt with your private key.", fontSize = 12.sp, color = SentinelTextSecondary)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.decryptPayload(quote.commentsEncrypted, quote.supplierName) },
                            colors = ButtonDefaults.buttonColors(containerColor = SentinelBorder, contentColor = SentinelTextPrimary),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Filled.LockOpen, contentDescription = "Decrypt", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("DECRYPT WITH PRIVATE KEY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (quote.status == "PENDING" && decryptState is MarketplaceViewModel.DecryptState.Success) {
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = SentinelPrimary, contentColor = SentinelDarkBg),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Filled.Check, contentDescription = "Accept")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ACCEPT BID & PLACE SECURE ORDER", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

// CREATE NEW RFQ SCREEN
@Composable
fun CreateRfqScreen(
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Semiconductors") }
    var quantityString by remember { mutableStateOf("") }
    var priceString by remember { mutableStateOf("") }

    val categories = listOf("Semiconductors", "Secure Logistics", "Optoelectronics", "Raw Materials", "Support Contracts")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SentinelPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Secure RFQ Provisioning", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SentinelSurface),
            border = BorderStroke(1.dp, SentinelBorder),
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "SUBMIT NEW PROCUREMENT REQUEST",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SentinelSecondary,
                        letterSpacing = 1.sp
                    )
                }

                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Item Name / Brief Title") },
                        placeholder = { Text("e.g. Cryptoprocessor EAL6 HSM Core") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SentinelPrimary,
                            unfocusedBorderColor = SentinelBorder
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Detailed Specifications (Technical Requirements)") },
                        placeholder = { Text("Provide dimensions, standard ratings, certification needs, etc.") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SentinelPrimary,
                            unfocusedBorderColor = SentinelBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )
                }

                item {
                    Text(
                        text = "Procurement Capability Category",
                        fontSize = 12.sp,
                        color = SentinelTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            this@LazyRow.items(categories) { cat ->
                                val selected = category == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selected) SentinelPrimary.copy(alpha = 0.15f) else Color.Transparent)
                                        .border(1.dp, if (selected) SentinelPrimary else SentinelBorder, RoundedCornerShape(6.dp))
                                        .clickable { category = cat }
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) SentinelPrimary else SentinelTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = quantityString,
                            onValueChange = { quantityString = it },
                            label = { Text("Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SentinelPrimary,
                                unfocusedBorderColor = SentinelBorder
                            ),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = priceString,
                            onValueChange = { priceString = it },
                            label = { Text("Target Price ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SentinelPrimary,
                                unfocusedBorderColor = SentinelBorder
                            ),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val qty = quantityString.toIntOrNull() ?: 1
                            val price = priceString.toDoubleOrNull() ?: 0.0
                            if (title.isNotBlank() && description.isNotBlank()) {
                                viewModel.submitRfq(title, description, category, qty, price)
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SentinelPrimary, contentColor = SentinelDarkBg),
                        enabled = title.isNotBlank() && description.isNotBlank() && quantityString.isNotBlank() && priceString.isNotBlank(),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.VerifiedUser, contentDescription = "Sign")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SIGN WITH PGP & BROADCAST RFQ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// 3. MESSAGES (CHATS) TAB
@Composable
fun MessagesTab(
    suppliers: List<SupplierEntity>,
    onChatSelected: (SupplierEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "PGP SECURE COMMUNICATIONS",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SentinelTextPrimary
                )
                Text(
                    text = "End-to-End Encrypted channels with verified supplier counterparts.",
                    fontSize = 12.sp,
                    color = SentinelTextSecondary
                )
            }
        }

        if (suppliers.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No counterparties registered.", color = SentinelTextSecondary)
                }
            }
        } else {
            items(suppliers) { supplier ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SentinelSurface),
                    border = BorderStroke(1.dp, SentinelBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onChatSelected(supplier) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Supplier Avatar Icon
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SentinelSecondary.copy(alpha = 0.15f))
                                .border(1.dp, SentinelSecondary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Filled.Business, contentDescription = "Avatar", tint = SentinelSecondary)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = supplier.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SentinelTextPrimary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Filled.Lock, contentDescription = "Lock", tint = SentinelPrimary, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("E2EE Active", fontSize = 10.sp, color = SentinelPrimary, fontWeight = FontWeight.Bold)
                                }
                            }

                            Text(text = supplier.category, fontSize = 12.sp, color = SentinelTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "FP: ${supplier.fingerprint.take(20)}...",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = SentinelTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

// MESSAGES CHAT SCREEN DETAIL
@Composable
fun ChatDetailScreen(
    viewModel: MarketplaceViewModel,
    supplier: SupplierEntity,
    identity: MyIdentityEntity,
    onBack: () -> Unit
) {
    val messages by viewModel.getMessagesForSupplier(supplier.id).collectAsState(initial = emptyList<MessageEntity>())
    var textMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SentinelDarkBg)
    ) {
        // Chat Header
        Card(
            colors = CardDefaults.cardColors(containerColor = SentinelSurface),
            shape = RoundedCornerShape(0.dp),
            border = BorderStroke(0.dp, Color.Transparent)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SentinelPrimary)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(text = supplier.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.Lock, contentDescription = "Secure", tint = SentinelPrimary, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("OpenPGP AES-256 E2EE Link", fontSize = 11.sp, color = SentinelPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(SentinelDarkBg)
                        .border(1.dp, SentinelBorder, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(text = "Supplier Fingerprint:", fontSize = 9.sp, color = SentinelTextSecondary)
                    Text(text = supplier.fingerprint, fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = SentinelSecondary)
                }
            }
        }

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "E2EE PGP messaging established.\nType a message below to negotiate securely.",
                            color = SentinelTextSecondary,
                            fontSize = 12.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                items(messages) { msg ->
                    ChatMessageBubble(viewModel = viewModel, message = msg, supplier = supplier)
                }
            }
        }

        // Chat Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SentinelSurface)
                .padding(12.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textMessage,
                onValueChange = { textMessage = it },
                placeholder = { Text("Secure message text...", fontSize = 14.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SentinelPrimary,
                    unfocusedBorderColor = SentinelBorder
                ),
                maxLines = 3,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(
                onClick = {
                    if (textMessage.isNotBlank()) {
                        viewModel.sendSecureMessage(supplier.id, textMessage)
                        textMessage = ""
                    }
                },
                enabled = textMessage.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (textMessage.isNotBlank()) SentinelPrimary else SentinelBorder)
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = "Send Encrypted",
                    tint = if (textMessage.isNotBlank()) SentinelDarkBg else SentinelTextSecondary
                )
            }
        }
    }
}

@Composable
fun ChatMessageBubble(
    viewModel: MarketplaceViewModel,
    message: MessageEntity,
    supplier: SupplierEntity
) {
    val isBuyer = message.sender == "BUYER"
    val alignment = if (isBuyer) Alignment.End else Alignment.Start
    val containerColor = if (isBuyer) SentinelCard else SentinelSurface
    val borderStrokeColor = if (isBuyer) SentinelPrimary.copy(alpha = 0.5f) else SentinelBorder

    val decryptState = viewModel.decryptedCache[message.encryptedContent]
    var showCiphertext by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(1.dp, borderStrokeColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (isBuyer) {
                    // Outgoing Buyer messages are displayed decrypted since we drafted them,
                    // but we can show that they are cryptographically signed & encrypted to the supplier.
                    Text(
                        text = "OUTGOING PGP SIGNED MESSAGE",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = SentinelPrimary,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    // For simplicity, we just simulate displaying the plaintext for the sender
                    // but we could parse and show ciphertext as well.
                    // We store and can extract decryptedText from memory, or for outgoing we assume plaintext is known.
                    // To show high fidelity, let's decrypt it or show it. Let's provide a quick decrypt indicator
                    Text(text = "Encrypted & locked under supplier's key.", fontSize = 11.sp, color = SentinelTextSecondary)

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Body: \"Message Dispatched Secured\"",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    // Incoming Supplier messages are stored encrypted. Show Ciphertext first or decrypted plainText.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (decryptState is MarketplaceViewModel.DecryptState.Success) "DECRYPTED PLAIN" else "SECURE CIPHER BLOB",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (decryptState is MarketplaceViewModel.DecryptState.Success) SentinelPrimary else SentinelWarning
                        )

                        if (decryptState !is MarketplaceViewModel.DecryptState.Success) {
                            Text(
                                text = if (showCiphertext) "Hide Code" else "Show Code",
                                fontSize = 8.sp,
                                color = SentinelSecondary,
                                modifier = Modifier.clickable { showCiphertext = !showCiphertext }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    when (decryptState) {
                        is MarketplaceViewModel.DecryptState.Success -> {
                            Text(text = decryptState.plainText, fontSize = 13.sp, color = SentinelTextPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = SentinelBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.Verified, contentDescription = "Verified", tint = SentinelPrimary, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "PGP Signature: OK", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SentinelPrimary)
                            }
                        }
                        is MarketplaceViewModel.DecryptState.Decrypting -> {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = SentinelPrimary)
                        }
                        is MarketplaceViewModel.DecryptState.Error -> {
                            Text(text = "Decryption error: ${decryptState.error}", fontSize = 11.sp, color = SentinelCritical)
                        }
                        else -> {
                            if (showCiphertext) {
                                Text(
                                    text = message.encryptedContent,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    color = SentinelTextSecondary,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(text = "Message secured under your public key fingerprint.", fontSize = 11.sp, color = SentinelTextSecondary)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Button(
                                onClick = { viewModel.decryptPayload(message.encryptedContent, supplier.name) },
                                colors = ButtonDefaults.buttonColors(containerColor = SentinelBorder, contentColor = SentinelTextPrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.LockOpen, contentDescription = "Decrypt", modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("DECRYPT & VERIFY", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        Text(
            text = formatTimestamp(message.timestamp),
            fontSize = 9.sp,
            color = SentinelTextSecondary,
            modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
        )
    }
}

// 4. ORDERS TAB
@Composable
fun OrdersTab(
    orders: List<OrderEntity>,
    onOrderVaultSelected: (OrderEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "PROCUREMENT PIPELINES & ORDERS",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SentinelTextPrimary
                )
                Text(
                    text = "Monitor active corporate procurement pipelines and decypt delivery documents.",
                    fontSize = 12.sp,
                    color = SentinelTextSecondary
                )
            }
        }

        if (orders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No confirmed procurement orders.", color = SentinelTextSecondary)
                }
            }
        } else {
            items(orders) { order ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SentinelSurface),
                    border = BorderStroke(1.dp, SentinelBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOrderVaultSelected(order) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "ORDER ID: #${order.id}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = SentinelSecondary)

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SentinelPrimary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = order.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SentinelPrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = order.itemTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SentinelTextPrimary)
                        Text(text = "Supplier: ${order.supplierName}", fontSize = 13.sp, color = SentinelTextSecondary, modifier = Modifier.padding(top = 2.dp))

                        Spacer(modifier = Modifier.height(12.dp))

                        // Visual progress steps
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProgressStep(label = "Confirmed", active = true)
                            Spacer(modifier = Modifier.weight(1f).height(2.dp).background(SentinelPrimary))
                            ProgressStep(label = "Shipped", active = order.status == "SHIPPED" || order.status == "DELIVERED")
                            Spacer(modifier = Modifier.weight(1f).height(2.dp).background(if (order.status == "DELIVERED") SentinelPrimary else SentinelBorder))
                            ProgressStep(label = "Delivered", active = order.status == "DELIVERED")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Divider(color = SentinelBorder, thickness = 1.dp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Value: \$${"%,.2f".format(order.totalPrice)}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SentinelTextPrimary)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.DocumentScanner, contentDescription = "Vault", tint = SentinelPrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("DECRYPT COUPLY DOCUMENTS", fontSize = 11.sp, color = SentinelPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressStep(label: String, active: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(if (active) SentinelPrimary else SentinelBorder)
        )
        Text(text = label, fontSize = 9.sp, color = if (active) SentinelTextPrimary else SentinelTextSecondary, modifier = Modifier.padding(top = 4.dp))
    }
}

// ORDER DECRYPTED DOCUMENT VAULT SCREEN
@Composable
fun OrderVaultScreen(
    viewModel: MarketplaceViewModel,
    order: OrderEntity,
    onBack: () -> Unit
) {
    val documents by viewModel.getDocumentsForOrder(order.id).collectAsState(initial = emptyList<DocumentEntity>())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SentinelPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Secure Document Vault", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SentinelCard),
            border = BorderStroke(1.dp, SentinelBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "ORDER: #${order.id}", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = SentinelSecondary)
                Text(text = order.itemTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text(text = "Counterparty: ${order.supplierName}", fontSize = 13.sp, color = SentinelTextSecondary, modifier = Modifier.padding(top = 2.dp))
                Text(text = "Secure Escrow Tracking: ${order.trackingNo}", fontSize = 13.sp, fontFamily = FontFamily.Monospace, color = SentinelPrimary, modifier = Modifier.padding(top = 2.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "CRYPTOGRAPHICALLY SEALED TRANSACTION DOCUMENTS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SentinelTextSecondary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (documents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No secure documents deposited for this pipeline.", color = SentinelTextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(documents) { doc ->
                    DocumentVaultItemRow(viewModel = viewModel, doc = doc, supplierName = order.supplierName)
                }
            }
        }
    }
}

@Composable
fun DocumentVaultItemRow(
    viewModel: MarketplaceViewModel,
    doc: DocumentEntity,
    supplierName: String
) {
    val decryptState = viewModel.decryptedCache[doc.encryptedPayload]
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = SentinelSurface),
        border = BorderStroke(1.dp, SentinelBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (doc.docType) {
                            "CONTRACT" -> Icons.Filled.Handshake
                            "SPEC" -> Icons.Filled.Settings
                            "MANIFEST" -> Icons.Filled.LocalShipping
                            else -> Icons.Filled.Description
                        },
                        contentDescription = doc.docType,
                        tint = SentinelSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = doc.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${doc.docType} • ${doc.sizeBytes} Bytes", fontSize = 11.sp, color = SentinelTextSecondary)
                    }
                }

                IconButton(onClick = { isExpanded = !isExpanded }) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = "Toggle Details"
                    )
                }
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SentinelDarkBg)
                        .border(1.dp, SentinelBorder, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (decryptState is MarketplaceViewModel.DecryptState.Success) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                contentDescription = "Lock",
                                tint = if (decryptState is MarketplaceViewModel.DecryptState.Success) SentinelPrimary else SentinelWarning,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (decryptState is MarketplaceViewModel.DecryptState.Success) "DECRYPTED DOCUMENT CLEAR-TEXT" else "ENCRYPTED TRANSIT BINARY BLOB",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (decryptState is MarketplaceViewModel.DecryptState.Success) SentinelPrimary else SentinelWarning
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    when (decryptState) {
                        is MarketplaceViewModel.DecryptState.Success -> {
                            Text(
                                text = decryptState.plainText,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = SentinelTextPrimary,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = SentinelBorder)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Filled.VerifiedUser, contentDescription = "Verified", tint = SentinelPrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "OpenPGP Signature: VALID", fontSize = 10.sp, color = SentinelPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        is MarketplaceViewModel.DecryptState.Decrypting -> {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = SentinelPrimary)
                        }
                        is MarketplaceViewModel.DecryptState.Error -> {
                            Text(text = "Decryption Failed: ${decryptState.error}", fontSize = 12.sp, color = SentinelCritical)
                        }
                        else -> {
                            Text(
                                text = doc.encryptedPayload,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = SentinelTextSecondary,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { viewModel.decryptPayload(doc.encryptedPayload, supplierName) },
                                colors = ButtonDefaults.buttonColors(containerColor = SentinelBorder, contentColor = SentinelTextPrimary),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Filled.LockOpen, contentDescription = "Decrypt", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("DECRYPT & VERIFY DOCUMENT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. COMPLIANCE AUDIT TRAIL TAB
@Composable
fun ComplianceTab(
    logs: List<SecureLogEntity>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "SYSTEM COMPLIANCE AUDIT TRAIL",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SentinelTextPrimary
            )
            Text(
                text = "Immutable blockchain-ready local ledger of cryptographic operations and trade events.",
                fontSize = 12.sp,
                color = SentinelTextSecondary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SentinelSurface),
            border = BorderStroke(1.dp, SentinelBorder),
            modifier = Modifier.weight(1f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "AUDIT EVENTS (${logs.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SentinelSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Verified, contentDescription = "Verified", tint = SentinelPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ledger Intact", fontSize = 10.sp, color = SentinelPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Divider(color = SentinelBorder)

                Spacer(modifier = Modifier.height(8.dp))

                if (logs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No recorded audit logs.", color = SentinelTextSecondary)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(logs) { log ->
                            LogItemRow(log = log)
                        }
                    }
                }
            }
        }
    }
}
