package com.example.ui.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Simple internal representation for mock items/sales
data class Product(val id: String, val name: String, var stock: Int, val price: Double)
data class Delivery(val orderId: String, val destination: String, var status: String, val manager: String)
data class SalesRecord(val invoiceNo: String, val item: String, val amount: Double, val cashier: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    username: String,
    fullName: String,
    email: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Interactive Local States representing live modifications in preview
    var mockProducts by remember {
        mutableStateOf(
            listOf(
                Product("P001", "Premium Basmati Rice (50kg)", 5, 45.0),
                Product("P002", "Refined Sunflower Oil (5L)", 12, 18.5),
                Product("P003", "Organic Wheat Flour (10kg)", 2, 12.0), // Low stock
                Product("P004", "Palash Premium Sugar (25kg)", 40, 22.0),
                Product("P005", "Refined Iodized Salt (1kg)", 3, 1.2)   // Low stock
            )
        )
    }

    var mockDeliveries by remember {
        mutableStateOf(
            listOf(
                Delivery("D7021", "Mumbai Core Hub", "In Transit", "Arun Patel"),
                Delivery("D7022", "Pune Regional Storage", "Pending", "Arun Patel"),
                Delivery("D7023", "Gujarat Export Depot", "Delivered", "Prashant Shah")
            )
        )
    }

    var mockSales by remember {
        mutableStateOf(
            listOf(
                SalesRecord("INV-9821", "Premium Basmati Rice", 45.0, "Priya Nair"),
                SalesRecord("INV-9822", "Palash Premium Sugar", 44.0, "Priya Nair"),
                SalesRecord("INV-9823", "Sunflower Oil x2", 37.0, "Karan Singh")
            )
        )
    }

    // Modal view states
    var activeModalType by remember { mutableStateOf<String?>(null) } // "inventory", "supplies", "sales", "cashier"

    // Custom helper states for adding new entities in real-time
    var newProdName by remember { mutableStateOf("") }
    var newProdStock by remember { mutableStateOf("") }
    var newProdPrice by remember { mutableStateOf("") }

    val currentDateStr = remember {
        SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date())
    }

    // Modern material color scheme (Geometric Balance: cobalt blue primary, soft slate grey)
    val accentTeal = MaterialTheme.colorScheme.primary
    val accentAmber = Color(0xFFFFB300)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // 1. Profile Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .testTag("admin_profile_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Profile Avatar with circular initials
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(MaterialTheme.colorScheme.primary, Color(0xFF0288D1))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = fullName.split(" ").mapNotNull { it.firstOrNull() }.joinToString("").take(2).uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = fullName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00B09B))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Admin Portal  •  $currentDateStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                // Log out action item
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .testTag("logout_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Log out",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Divider line
            HorizontalDivider(color = Color(0xFFC4C6D0).copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(14.dp))

            // Body Scroll Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 2. Banner welcoming Admin
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Welcome back, General Manager!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF005FB0)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Logged in as @$username. Direct monitoring panel is active for all operational metrics and sub-branch databases.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                lineHeight = 16.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = Color(0xFF0D47A1),
                            modifier = Modifier
                                .size(48.dp)
                                .padding(start = 8.dp)
                        )
                    }
                }

                // Title: Consolidated branch statistics
                Text(
                    text = "Key Business Metrics",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                // 3. Grid of Metric cards
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Metric 1: Monthly sales
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Revenue", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, tint = Color(0xFF00B09B), modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "₹4.82 Lakh", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "+12% vs last wk", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00B09B))
                        }
                    }

                    // Metric 2: Low Stock Alerts
                    val lowStockCount = mockProducts.count { it.stock <= 5 }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Stock Alerts", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = if (lowStockCount > 0) MaterialTheme.colorScheme.error else Color(0xFF00B09B), modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "$lowStockCount Items", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = if (lowStockCount > 1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Requires top-up", style = MaterialTheme.typography.labelSmall, color = accentAmber)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Metric 3: Active deliveries
                    val pendingDelivCount = mockDeliveries.count { it.status != "Delivered" }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Logistics", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = accentAmber, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "$pendingDelivCount Outbound", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Managers active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }

                    // Metric 4: Cash drawer status
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "POS Terminals", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Icon(imageVector = Icons.Default.Computer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Counter #1", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Priya Nair active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }

                // Section: Interactive management actions
                Text(
                    text = "Operational Sub-Systems Mode",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 8.dp)
                )

                // 4. Quick Action Grid Launcher
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionLauncherCard(
                        title = "Inventory Control",
                        description = "Monitor stock counts, prices, replenishment alerts.",
                        icon = Icons.Default.Warehouse,
                        badgeText = "${mockProducts.size} Items",
                        color = Color(0xFFA1887F),
                        onClick = { activeModalType = "inventory" }
                    )

                    ActionLauncherCard(
                        title = "Logistics Deliveries",
                        description = "Dispatch orders, monitor destination delivery tracking.",
                        icon = Icons.Default.LocalShipping,
                        badgeText = "3 Routes",
                        color = Color(0xFF64B5F6),
                        onClick = { activeModalType = "supplies" }
                    )

                    ActionLauncherCard(
                        title = "Sales Audit & Logs",
                        description = "Examine general store bills and billing histories.",
                        icon = Icons.Default.ReceiptLong,
                        badgeText = "₹${mockSales.sumOf { it.amount }} Total",
                        color = Color(0xFF81C784),
                        onClick = { activeModalType = "sales" }
                    )

                    ActionLauncherCard(
                        title = "Counter Cash Handover",
                        description = "Reconcile register logs with active cashier sessions.",
                        icon = Icons.Default.PointOfSale,
                        badgeText = "Online",
                        color = Color(0xFFFFD54F),
                        onClick = { activeModalType = "cashier" }
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // Sub-systems Dialog overlays
        activeModalType?.let { type ->
            AlertDialog(
                onDismissRequest = { activeModalType = null },
                containerColor = MaterialTheme.colorScheme.surface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val headerIcon = when (type) {
                            "inventory" -> Icons.Default.Warehouse
                            "supplies" -> Icons.Default.LocalShipping
                            "sales" -> Icons.Default.ReceiptLong
                            else -> Icons.Default.PointOfSale
                        }
                        Icon(
                            imageVector = headerIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = when (type) {
                                "inventory" -> "Inventory Control"
                                "supplies" -> "Logistics Deliveries"
                                "sales" -> "Sales Reports"
                                else -> "Cash Registers Overview"
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                text = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                    ) {
                        when (type) {
                            "inventory" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Add New Inventory Stock",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    // Add Product inputs
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TextField(
                                            value = newProdName,
                                            onValueChange = { newProdName = it },
                                            placeholder = { Text("Item Name", fontSize = 12.sp) },
                                            modifier = Modifier.weight(2f),
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                                unfocusedIndicatorColor = Color(0xFFC4C6D0)
                                            )
                                        )
                                        TextField(
                                            value = newProdStock,
                                            onValueChange = { newProdStock = it },
                                            placeholder = { Text("Qty", fontSize = 12.sp) },
                                            modifier = Modifier.weight(1f),
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                                unfocusedIndicatorColor = Color(0xFFC4C6D0)
                                            )
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            val stockInt = newProdStock.toIntOrNull() ?: 0
                                            if (newProdName.isNotBlank() && stockInt > 0) {
                                                mockProducts = mockProducts + Product(
                                                    "P00${mockProducts.size + 1}",
                                                    newProdName,
                                                    stockInt,
                                                    20.0
                                                )
                                                newProdName = ""
                                                newProdStock = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Register", color = Color.White)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = "Current Warehouse Items",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    )

                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(mockProducts) { item ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.background)
                                                    .padding(8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = item.name, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                                    Text(text = "ID: ${item.id}", color = MaterialTheme.colorScheme.secondary, fontSize = 10.sp)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    // Interactive increment / decrement helper buttons
                                                    Text(
                                                        text = "-",
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier
                                                            .padding(horizontal = 8.dp)
                                                            .clickable {
                                                                mockProducts = mockProducts.map { p ->
                                                                    if (p.id == item.id && p.stock > 0) p.copy(stock = p.stock - 1) else p
                                                                }
                                                            },
                                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                    Text(
                                                        text = "${item.stock} bags",
                                                        color = if (item.stock <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                    Text(
                                                        text = "+",
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier
                                                            .padding(horizontal = 8.dp)
                                                            .clickable {
                                                                mockProducts = mockProducts.map { p ->
                                                                    if (p.id == item.id) p.copy(stock = p.stock + 1) else p
                                                                }
                                                            },
                                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            "supplies" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Admin Truck Routing Checks",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )

                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(mockDeliveries) { delivery ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.background)
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(text = "Receipt: ${delivery.orderId}", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                                    Text(text = "To: ${delivery.destination}", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                                                    Text(text = "Supervisor: ${delivery.manager}", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp)
                                                }

                                                // Delivery status change cycling
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            when (delivery.status) {
                                                                "In Transit" -> Color(0xFF1976D2)
                                                                "Delivered" -> Color(0xFF388E3C)
                                                                else -> Color(0xFFF57C00)
                                                            }
                                                        )
                                                        .clickable {
                                                            val nextStatus = when (delivery.status) {
                                                                "Pending" -> "In Transit"
                                                                "In Transit" -> "Delivered"
                                                                else -> "Pending"
                                                            }
                                                            mockDeliveries = mockDeliveries.map { d ->
                                                                if (d.orderId == delivery.orderId) d.copy(status = nextStatus) else d
                                                            }
                                                        }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(text = delivery.status, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            "sales" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Static Gross Audit Transactions",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )

                                    LazyColumn(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(mockSales) { record ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.background)
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text(text = record.invoiceNo, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                                    Text(text = record.item, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                                                    Text(text = "Cashier: ${record.cashier}", color = MaterialTheme.colorScheme.primary, fontSize = 10.sp)
                                                }
                                                Text(
                                                    text = "₹${record.amount}",
                                                    color = Color(0xFF00B09B),
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            else -> { // cashier
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "Active Cashier counter sessions mapped to remote cash drawers. Safe limits are active.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )

                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Terminal #01 (Main)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                                Text("OPEN", color = Color(0xFF00B09B), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                            Text("Active cashier: Priya Nair", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 12.sp)
                                            Text("Session Opening: ₹5,000.00", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                                            Text("Live Gross Audited Cash: ₹12,450.00", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }

                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Terminal #02 (Express)", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                                Text("OFFLINE", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                            Text("No active session assigned.", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { activeModalType = null },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("CLOSE PANEL", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

// Sub-component card launcher for systems configured under Geometric Balance design specs
@Composable
fun ActionLauncherCard(
    title: String,
    description: String,
    icon: ImageVector,
    badgeText: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(color.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = color,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
