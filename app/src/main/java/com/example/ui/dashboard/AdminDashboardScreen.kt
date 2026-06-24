package com.example.ui.dashboard

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ProductRegistration
import com.example.data.repository.RegistrationStore
import com.example.data.repository.SupplierRegistration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    username: String,
    fullName: String,
    email: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isSuperAdmin = username.equals("superadmin", ignoreCase = true)

    // Collect reactive state flows from the central registration data store
    val suppliersList by RegistrationStore.suppliers.collectAsState()
    val productsList by RegistrationStore.products.collectAsState()

    // Dialog state management
    var activeModalType by remember { mutableStateOf<String?>(null) } // "supplier_registration", "product_registration"

    // Form inputs: Supplier Registration
    var supName by remember { mutableStateOf("") }
    var supContact by remember { mutableStateOf("") }
    var supPhone by remember { mutableStateOf("") }
    var supEmail by remember { mutableStateOf("") }
    var supAddress by remember { mutableStateOf("") }
    var supError by remember { mutableStateOf("") }

    // Form inputs: Product Registration
    var prodNameReg by remember { mutableStateOf("") }
    var prodCategoryReg by remember { mutableStateOf("") }
    var prodPriceReg by remember { mutableStateOf("") }
    var prodStockReg by remember { mutableStateOf("") }
    var prodSupplierReg by remember { mutableStateOf("") }
    var prodError by remember { mutableStateOf("") }
    var showSupplierDropdown by remember { mutableStateOf(false) }

    val currentDateStr = remember {
        SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()).format(Date())
    }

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
            // 1. Profile / Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .testTag("admin_profile_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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

                    Column(modifier = Modifier.weight(1f)) {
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
                                text = if (isSuperAdmin) "Super Admin Portal  •  $currentDateStr" else "Admin Portal  •  $currentDateStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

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

            HorizontalDivider(color = Color(0xFFC4C6D0).copy(alpha = 0.5f))

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 2. Welcome Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSuperAdmin) Color(0xFFEDE7F6) else Color(0xFFE3F2FD)
                    )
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
                                text = if (isSuperAdmin) "Welcome back, Director!" else "Welcome back, General Manager!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSuperAdmin) Color(0xFF5E35B1) else Color(0xFF005FB0)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isSuperAdmin) {
                                    "Logged in as @$username. You have pending registration approval authorities for corporate supply lines and active products."
                                } else {
                                    "Logged in as @$username. Register new wholesalers and inventory catalogs directly. Submitted profiles require Director approval."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                lineHeight = 16.sp
                            )
                        }
                        Icon(
                            imageVector = if (isSuperAdmin) Icons.Default.SupervisorAccount else Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = if (isSuperAdmin) Color(0xFF5E35B1) else Color(0xFF0D47A1),
                            modifier = Modifier
                                .size(48.dp)
                                .padding(start = 8.dp)
                        )
                    }
                }

                // ------------------------------------
                // CASE A: ADMIN DASHBOARD (REGISTRATION LAUNCHERS)
                // ------------------------------------
                if (!isSuperAdmin) {
                    Text(
                        text = "Registration & Data Ingestion",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )

                    // Two explicit, beautiful registration launchers
                    ActionLauncherCard(
                        title = "Supplier Registration Form",
                        description = "Register new wholesale farmers and chemical-free grain suppliers.",
                        icon = Icons.Default.Business,
                        badgeText = "${suppliersList.size} Total",
                        color = Color(0xFF512DA8),
                        onClick = {
                            supName = ""
                            supContact = ""
                            supPhone = ""
                            supEmail = ""
                            supAddress = ""
                            supError = ""
                            activeModalType = "supplier_registration"
                        }
                    )

                    ActionLauncherCard(
                        title = "Product Registration Form",
                        description = "Add catalog lines, prices, categories, and map to approved suppliers.",
                        icon = Icons.Default.ShoppingBag,
                        badgeText = "${productsList.size} Catalog",
                        color = Color(0xFF00796B),
                        onClick = {
                            prodNameReg = ""
                            prodCategoryReg = ""
                            prodPriceReg = ""
                            prodStockReg = ""
                            prodSupplierReg = suppliersList.firstOrNull { it.isApproved }?.name ?: ""
                            prodError = ""
                            activeModalType = "product_registration"
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Admin view of local registration directories
                    Text(
                        text = "Your Submitted Records Directory",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Suppliers Submissions (${suppliersList.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (suppliersList.isEmpty()) {
                                Text(
                                    text = "No suppliers registered yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            } else {
                                suppliersList.forEach { supplier ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = supplier.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Contact: ${supplier.contactPerson} | ID: ${supplier.id}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Badge(
                                            containerColor = if (supplier.isApproved) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                            contentColor = if (supplier.isApproved) Color(0xFF2E7D32) else Color(0xFFE65100)
                                        ) {
                                            Text(
                                                text = if (supplier.isApproved) "Approved" else "Pending Director",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Color(0xFFC4C6D0).copy(alpha = 0.2f))
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Products Submissions (${productsList.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (productsList.isEmpty()) {
                                Text(
                                    text = "No products registered yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            } else {
                                productsList.forEach { product ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = product.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Category: ${product.category} | ₹${product.price} | Stock: ${product.stock}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Badge(
                                            containerColor = if (product.isApproved) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                            contentColor = if (product.isApproved) Color(0xFF2E7D32) else Color(0xFFE65100)
                                        ) {
                                            Text(
                                                text = if (product.isApproved) "Approved" else "Pending Director",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Color(0xFFC4C6D0).copy(alpha = 0.2f))
                                }
                            }
                        }
                    }
                }

                // ------------------------------------
                // CASE B: SUPER ADMIN PORTAL (APPROVAL PANEL)
                // ------------------------------------
                if (isSuperAdmin) {
                    val pendingSuppliers = suppliersList.filter { !it.isApproved }
                    val pendingProducts = productsList.filter { !it.isApproved }

                    // Overview / Action Cards for Super Admin
                    Text(
                        text = "Super Admin Actions",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )

                    // Two columns of elegant action cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SuperAdminMetricCard(
                            title = "Supplier Approvals",
                            subtitle = "${pendingSuppliers.size} Pending Review",
                            icon = Icons.Default.Business,
                            color = Color(0xFF5E35B1),
                            modifier = Modifier.weight(1f)
                        )
                        SuperAdminMetricCard(
                            title = "Product Approvals",
                            subtitle = "${pendingProducts.size} Pending Audit",
                            icon = Icons.Default.ShoppingBag,
                            color = Color(0xFF00796B),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SuperAdminMetricCard(
                            title = "View Reports",
                            subtitle = "Logs & Audits (Later)",
                            icon = Icons.Default.Assessment,
                            color = Color(0xFF607D8B),
                            isLocked = true,
                            modifier = Modifier.weight(1f)
                        )
                        SuperAdminMetricCard(
                            title = "System Settings",
                            subtitle = "Access & Config (Later)",
                            icon = Icons.Default.Settings,
                            color = Color(0xFF78909C),
                            isLocked = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Awaiting Verification & Approvals",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )

                    // 1. Pending Suppliers
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFF5E35B1).copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Pending Suppliers (${pendingSuppliers.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF5E35B1)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFFEDE7F6))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Verifying",
                                        color = Color(0xFF5E35B1),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (pendingSuppliers.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "No pending suppliers to approve.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            } else {
                                pendingSuppliers.forEach { supplier ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                            .background(
                                                MaterialTheme.colorScheme.background,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = supplier.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "ID: ${supplier.id} | Representative: ${supplier.contactPerson}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = "Phone: ${supplier.phone} | Email: ${supplier.email}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = "Address: ${supplier.address}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    RegistrationStore.approveSupplier(supplier.id)
                                                    Toast.makeText(context, "Approved Supplier: ${supplier.name}", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("APPROVE", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                            }

                                            Button(
                                                onClick = {
                                                    RegistrationStore.rejectSupplier(supplier.id)
                                                    Toast.makeText(context, "Rejected Supplier: ${supplier.name}", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("REJECT", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Pending Products
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFF5E35B1).copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Pending Products (${pendingProducts.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF5E35B1)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFFEDE7F6))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Auditing",
                                        color = Color(0xFF5E35B1),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (pendingProducts.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "No pending products to approve.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            } else {
                                pendingProducts.forEach { product ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                            .background(
                                                MaterialTheme.colorScheme.background,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "ID: ${product.id} | Category: ${product.category}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = "Supplier: ${product.supplierName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF0D47A1),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Text(
                                                text = "Price: ₹${product.price}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFF2E7D32)
                                            )
                                            Text(
                                                text = "Stock: ${product.stock} bags",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    RegistrationStore.approveProduct(product.id)
                                                    Toast.makeText(context, "Approved Catalog Item: ${product.name}", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("APPROVE", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                            }

                                            Button(
                                                onClick = {
                                                    RegistrationStore.rejectProduct(product.id)
                                                    Toast.makeText(context, "Rejected Product: ${product.name}", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("REJECT", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Approved Directories for Super Admin Reference
                    Text(
                        text = "Approved Enterprise Directory",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Approved Distributors",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val approvedSups = suppliersList.filter { it.isApproved }
                            if (approvedSups.isEmpty()) {
                                Text("No approved distributors.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            } else {
                                approvedSups.forEach { sup ->
                                    Text("• ${sup.name} (${sup.contactPerson}) - ${sup.id}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Approved Catalog Products",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val approvedProds = productsList.filter { it.isApproved }
                            if (approvedProds.isEmpty()) {
                                Text("No approved retail items.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            } else {
                                approvedProds.forEach { prod ->
                                    Text("• ${prod.name} (₹${prod.price}) [Qty: ${prod.stock}]", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // ------------------------------------
        // OVERLAYS / DIALOGS FOR REGISTRATION FORMS
        // ------------------------------------
        activeModalType?.let { type ->
            AlertDialog(
                onDismissRequest = { activeModalType = null },
                containerColor = MaterialTheme.colorScheme.surface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (type == "supplier_registration") Icons.Default.Business else Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (type == "supplier_registration") "Supplier Registration" else "Product Registration",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (type == "supplier_registration") {
                            // Supplier Form Fields
                            Text(
                                text = "Submit details to register a raw material supplier in our database. Requires subsequent Super Admin approval.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )

                            val nextSupId = "SUP-${100 + suppliersList.size + 1}"
                            OutlinedTextField(
                                value = nextSupId,
                                onValueChange = {},
                                label = { Text("Assigned Supplier ID") },
                                enabled = false,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = supName,
                                onValueChange = { supName = it },
                                label = { Text("Company Name *") },
                                placeholder = { Text("e.g. Anand Rice Mills") },
                                modifier = Modifier.fillMaxWidth().testTag("supplier_name_input")
                            )

                            OutlinedTextField(
                                value = supContact,
                                onValueChange = { supContact = it },
                                label = { Text("Representative Name *") },
                                placeholder = { Text("e.g. Ramesh Anand") },
                                modifier = Modifier.fillMaxWidth().testTag("supplier_contact_input")
                            )

                            OutlinedTextField(
                                value = supPhone,
                                onValueChange = { supPhone = it },
                                label = { Text("Mobile Contact *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                placeholder = { Text("e.g. 9988776655") },
                                modifier = Modifier.fillMaxWidth().testTag("supplier_phone_input")
                            )

                            OutlinedTextField(
                                value = supEmail,
                                onValueChange = { supEmail = it },
                                label = { Text("Email ID *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                placeholder = { Text("e.g. contact@anand.in") },
                                modifier = Modifier.fillMaxWidth().testTag("supplier_email_input")
                            )

                            OutlinedTextField(
                                value = supAddress,
                                onValueChange = { supAddress = it },
                                label = { Text("Office Address *") },
                                placeholder = { Text("e.g. Mandi Lane, Ludhiana") },
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("supplier_address_input")
                            )

                            if (supError.isNotEmpty()) {
                                Text(
                                    text = supError,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            // Product Form Fields
                            Text(
                                text = "Register a wholesale catalog product mapping it to one of our registered supply partners.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )

                            val nextProdId = "PROD-${200 + productsList.size + 1}"
                            OutlinedTextField(
                                value = nextProdId,
                                onValueChange = {},
                                label = { Text("Assigned Product ID") },
                                enabled = false,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = prodNameReg,
                                onValueChange = { prodNameReg = it },
                                label = { Text("Product Name *") },
                                placeholder = { Text("e.g. Super fine wheat (Suji)") },
                                modifier = Modifier.fillMaxWidth().testTag("product_name_input")
                            )

                            OutlinedTextField(
                                value = prodCategoryReg,
                                onValueChange = { prodCategoryReg = it },
                                label = { Text("Product Category *") },
                                placeholder = { Text("e.g. Grains, Flours, Spices") },
                                modifier = Modifier.fillMaxWidth().testTag("product_category_input")
                            )

                            OutlinedTextField(
                                value = prodPriceReg,
                                onValueChange = { prodPriceReg = it },
                                label = { Text("Retail Price (₹) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                placeholder = { Text("e.g. 195.0") },
                                modifier = Modifier.fillMaxWidth().testTag("product_price_input")
                            )

                            OutlinedTextField(
                                value = prodStockReg,
                                onValueChange = { prodStockReg = it },
                                label = { Text("Initial Stock (Bags) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                placeholder = { Text("e.g. 100") },
                                modifier = Modifier.fillMaxWidth().testTag("product_stock_input")
                            )

                            // Dynamic dropdown selection of APPROVED suppliers currently in store
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Map Approved Supplier *",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showSupplierDropdown = true }
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(14.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = prodSupplierReg.ifEmpty { "Select approved supplier..." },
                                            color = if (prodSupplierReg.isEmpty()) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null
                                        )
                                    }
                                }

                                if (showSupplierDropdown) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Column {
                                            val approvedSuppliers = suppliersList.filter { it.isApproved }
                                            if (approvedSuppliers.isEmpty()) {
                                                Text(
                                                    text = "No approved suppliers found. A supplier must be approved by the Super Admin before mapping.",
                                                    modifier = Modifier.padding(12.dp),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else {
                                                approvedSuppliers.forEach { supplier ->
                                                    Text(
                                                        text = supplier.name,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clickable {
                                                                prodSupplierReg = supplier.name
                                                                showSupplierDropdown = false
                                                            }
                                                            .padding(12.dp),
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                    HorizontalDivider(color = Color(0xFFC4C6D0).copy(alpha = 0.3f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (prodError.isNotEmpty()) {
                                Text(
                                    text = prodError,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (type == "supplier_registration") {
                                if (supName.trim().isEmpty() || supContact.trim().isEmpty() ||
                                    supPhone.trim().isEmpty() || supEmail.trim().isEmpty() ||
                                    supAddress.trim().isEmpty()
                                ) {
                                    supError = "Please fill in all mandatory (*) fields."
                                    return@Button
                                }
                                val newSupId = "SUP-${100 + suppliersList.size + 1}"
                                val newSupplier = SupplierRegistration(
                                    id = newSupId,
                                    name = supName.trim(),
                                    contactPerson = supContact.trim(),
                                    phone = supPhone.trim(),
                                    email = supEmail.trim(),
                                    address = supAddress.trim(),
                                    isApproved = false // requires Super Admin approval
                                )
                                RegistrationStore.addSupplier(newSupplier)
                                Toast.makeText(context, "Supplier registered & saved to API. Awaiting Super Admin approval.", Toast.LENGTH_LONG).show()
                                activeModalType = null
                            } else {
                                if (prodNameReg.trim().isEmpty() || prodCategoryReg.trim().isEmpty() ||
                                    prodPriceReg.trim().isEmpty() || prodStockReg.trim().isEmpty() ||
                                    prodSupplierReg.trim().isEmpty()
                                ) {
                                    prodError = "Please fill in all mandatory (*) fields."
                                    return@Button
                                }
                                val priceVal = prodPriceReg.toDoubleOrNull()
                                val stockVal = prodStockReg.toIntOrNull()
                                if (priceVal == null || priceVal <= 0) {
                                    prodError = "Please enter a valid numeric unit price."
                                    return@Button
                                }
                                if (stockVal == null || stockVal < 0) {
                                    prodError = "Please enter a valid non-negative stock count."
                                    return@Button
                                }
                                val newProdId = "PROD-${200 + productsList.size + 1}"
                                val newProduct = ProductRegistration(
                                    id = newProdId,
                                    name = prodNameReg.trim(),
                                    category = prodCategoryReg.trim(),
                                    price = priceVal,
                                    stock = stockVal,
                                    supplierName = prodSupplierReg.trim(),
                                    isApproved = false // requires Super Admin approval
                                )
                                RegistrationStore.addProduct(newProduct)
                                Toast.makeText(context, "Product registered & saved to API. Awaiting Super Admin approval.", Toast.LENGTH_LONG).show()
                                activeModalType = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("SUBMIT TO API", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeModalType = null }) {
                        Text("CANCEL")
                    }
                }
            )
        }
    }
}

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
        border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.5f))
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
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(color.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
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

@Composable
fun SuperAdminMetricCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    isLocked: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFC4C6D0).copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (isLocked) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFECEFF1))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "LATER",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF78909C)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1
            )
        }
    }
}
