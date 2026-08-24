package com.example.ui.dashboard

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.BorderStroke
import com.example.domain.model.Product
import com.example.domain.model.PurchaseOrder
import com.example.domain.model.DeliveryChallan
import com.example.domain.model.SupplierProfile
import com.example.domain.model.TimelineItem
import com.example.data.repository.SupplierStore
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.compose.ui.tooling.preview.Preview
import com.example.ui.theme.MyApplicationTheme
import com.example.data.repository.ProductRepositoryImpl
import com.example.data.repository.PurchaseOrderRepositoryImpl
import com.example.domain.usecase.GetProductsUseCase
import com.example.domain.usecase.RefreshProductsUseCase
import com.example.domain.usecase.AddProductUseCase
import com.example.domain.usecase.GetPurchaseOrdersUseCase
import com.example.domain.usecase.GetSupplierProfileUseCase
import com.example.domain.usecase.UploadChallanUseCase
import com.example.domain.usecase.GenerateBillUseCase
import com.example.domain.usecase.UpdateSupplierProfileUseCase
import com.example.domain.usecase.GetSupplierTimelineUseCase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: DashboardViewModel,
    username: String,
    fullName: String,
    email: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Collecting states from the ViewModel
    val screenState by viewModel.screenState.collectAsState()
    val productsList = screenState.products
    val purchaseOrders = screenState.purchaseOrders
    val supplierProfile = screenState.supplierProfile

    // Screen-level state
    var selectedTab by remember { mutableStateOf(0) } // 0 = My Products, 1 = Purchase Orders
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var selectedPackageSizeFilter by remember { mutableStateOf("All") }
    var poSearchQuery by remember { mutableStateOf("") }
    var selectedPOStatusFilter by remember { mutableStateOf("All") }
    val acceptingOrderId by viewModel.acceptingOrderId.collectAsState()
    val dispatchingOrderId by viewModel.dispatchingOrderId.collectAsState()
    val generatingBillOrderId by viewModel.generatingBillOrderId.collectAsState()
    
    // Modals controllers
    var showProfileDialog by remember { mutableStateOf(false) }
    var selectedProductForTimeline by remember { mutableStateOf<Product?>(null) }
    var selectedPOForAction by remember { mutableStateOf<PurchaseOrder?>(null) }
    var activePOActionType by remember { mutableStateOf<String?>(null) } // "generate_bill"

    // Form states - Submit Bill
    var invoiceNumber by remember { mutableStateOf("") }

    // Handlers for notifications from ViewModel
    LaunchedEffect(viewModel) {
        viewModel.successFlow.collectLatest { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.errorFlow.collectLatest { err ->
            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshProducts()
        viewModel.refreshPurchaseOrders()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Dashboard",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = supplierProfile.companyName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    // Profile Icon Button - Extremely clean and native UI placement
                    IconButton(
                        onClick = { showProfileDialog = true },
                        modifier = Modifier.testTag("profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "View Profile",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Material 3 Primary TabRow containing only Products and Purchase Orders
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("My Products", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    modifier = Modifier.testTag("tab_products")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Purchase Orders", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    modifier = Modifier.testTag("tab_orders")
                )
            }

            // Tab Content Window
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (selectedTab == 0) {
                    // TAB 1: My Products Listing Screen with Filters
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_product_input"),
                            placeholder = {
                                Text(
                                    text = "Search product name, group, category...",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Filters Row (Status & Package Size)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val statusOptions = remember(productsList) {
                                val standardStatuses = listOf(
                                    "Pending at QC",
                                    "Rejected by QC",
                                    "Approved by QC",
                                    "Negotiation Pending",
                                    "Negotiation Approved",
                                    "Negotiation Rejected"
                                )
                                val fromProducts = productsList.mapNotNull { p ->
                                    p.lastStatus?.takeIf { it.isNotBlank() }
                                }.distinct()
                                val allOptions = (standardStatuses + fromProducts).distinct()
                                listOf("All") + allOptions
                            }
                            var showStatusMenu by remember { mutableStateOf(false) }

                            Box {
                                FilterChip(
                                    selected = selectedStatusFilter != "All",
                                    onClick = { showStatusMenu = true },
                                    label = {
                                        Text(
                                            text = "Status: $selectedStatusFilter",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    trailingIcon = {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    },
                                    modifier = Modifier.testTag("filter_status_chip")
                                )

                                DropdownMenu(
                                    expanded = showStatusMenu,
                                    onDismissRequest = { showStatusMenu = false }
                                ) {
                                    statusOptions.forEach { status ->
                                        DropdownMenuItem(
                                            text = { Text(status) },
                                            onClick = {
                                                selectedStatusFilter = status
                                                showStatusMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            val availableSizes = remember(productsList) {
                                listOf("All") + productsList.map { it.packageSize }.distinct().filter { it.isNotBlank() }
                            }
                            var showSizeMenu by remember { mutableStateOf(false) }

                            Box {
                                FilterChip(
                                    selected = selectedPackageSizeFilter != "All",
                                    onClick = { showSizeMenu = true },
                                    label = {
                                        Text(
                                            text = "Size: $selectedPackageSizeFilter",
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    trailingIcon = {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    },
                                    modifier = Modifier.testTag("filter_size_chip")
                                )

                                DropdownMenu(
                                    expanded = showSizeMenu,
                                    onDismissRequest = { showSizeMenu = false }
                                ) {
                                    availableSizes.forEach { size ->
                                        DropdownMenuItem(
                                            text = { Text(size) },
                                            onClick = {
                                                selectedPackageSizeFilter = size
                                                showSizeMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (selectedStatusFilter != "All" || selectedPackageSizeFilter != "All" || searchQuery.isNotEmpty()) {
                                FilterChip(
                                    selected = true,
                                    onClick = {
                                        searchQuery = ""
                                        selectedStatusFilter = "All"
                                        selectedPackageSizeFilter = "All"
                                    },
                                    label = {
                                        Text(
                                            text = "Reset",
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Reset Filters",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    modifier = Modifier.testTag("reset_filter_chip")
                                )
                            }
                        }

                        val filteredProducts = remember(productsList, searchQuery, selectedStatusFilter, selectedPackageSizeFilter) {
                            productsList.filter { product ->
                                val matchesSearch = searchQuery.isBlank() ||
                                    product.name.contains(searchQuery, ignoreCase = true) ||
                                    product.groupName.contains(searchQuery, ignoreCase = true) ||
                                    product.category.contains(searchQuery, ignoreCase = true) ||
                                    product.subCategory.contains(searchQuery, ignoreCase = true)

                                val status = product.lastStatus?.takeIf { it.isNotBlank() } ?: "Pending at QC"

                                val matchesStatus = selectedStatusFilter == "All" || status.equals(selectedStatusFilter, ignoreCase = true)
                                val matchesSize = selectedPackageSizeFilter == "All" || product.packageSize.equals(selectedPackageSizeFilter, ignoreCase = true)

                                matchesSearch && matchesStatus && matchesSize
                            }
                        }

                        if (filteredProducts.isEmpty()) {
                            EmptyStateView(
                                title = "No Products Found",
                                subtitle = "No products match your search or filter parameters."
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredProducts) { product ->
                                    ProductItemCard(
                                        product = product,
                                        viewModel = viewModel,
                                        onClick = { selectedProductForTimeline = product },
                                        onStockUpdated = { viewModel.refreshProducts() }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // TAB 2: Purchase Orders Screen with Search, Filter & Pending Status at Top
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Search Bar
                        OutlinedTextField(
                            value = poSearchQuery,
                            onValueChange = { poSearchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_po_input"),
                            placeholder = {
                                Text(
                                    text = "Search PO ID, items, status, challan...",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Search POs")
                            },
                            trailingIcon = {
                                if (poSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { poSearchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Status Filters (Scrollable Horizontal Tabs)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val poStatusOptions = listOf("All", "Pending", "Accepted", "Dispatched", "In Process", "Final Submitted", "Bill Generated")

                            val poStatusCounts = remember(purchaseOrders) {
                                poStatusOptions.associateWith { status ->
                                    if (status == "All") {
                                        purchaseOrders.size
                                    } else {
                                        purchaseOrders.count { po ->
                                            val rawStatus = po.status.trim()
                                            val normalizedStatus = when {
                                                rawStatus.equals("Accepted", ignoreCase = true) || rawStatus.equals("Accepeted", ignoreCase = true) || rawStatus.equals("Accept", ignoreCase = true) -> "Accepted"
                                                rawStatus.equals("Dispatched", ignoreCase = true) || rawStatus.equals("Dispatch", ignoreCase = true) -> "Dispatched"
                                                rawStatus.equals("In Process", ignoreCase = true) || rawStatus.equals("In Progress", ignoreCase = true) -> "In Process"
                                                rawStatus.equals("Final Submitted", ignoreCase = true) || rawStatus.equals("Final Submit", ignoreCase = true) -> "Final Submitted"
                                                rawStatus.equals("Bill Generated", ignoreCase = true) -> "Bill Generated"
                                                rawStatus.equals("Pending", ignoreCase = true) -> "Pending"
                                                else -> rawStatus
                                            }
                                            normalizedStatus.equals(status, ignoreCase = true)
                                        }
                                    }
                                }
                            }

                            poStatusOptions.forEach { status ->
                                val isSelected = selectedPOStatusFilter.equals(status, ignoreCase = true)
                                val count = poStatusCounts[status] ?: 0
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedPOStatusFilter = status },
                                    label = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = status,
                                                maxLines = 1,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                            Surface(
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                shape = CircleShape
                                            ) {
                                                Text(
                                                    text = "$count",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("filter_po_status_${status.replace(" ", "_").lowercase()}")
                                )
                            }

                            if (selectedPOStatusFilter != "All" || poSearchQuery.isNotEmpty()) {
                                FilterChip(
                                    selected = true,
                                    onClick = {
                                        poSearchQuery = ""
                                        selectedPOStatusFilter = "All"
                                    },
                                    label = {
                                        Text(
                                            text = "Reset",
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Reset PO Filters",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                        selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    modifier = Modifier.testTag("reset_po_filter_chip")
                                )
                            }
                        }

                        // Filtered and Pending-First Sorted Purchase Orders
                        val filteredAndSortedPOs = remember(purchaseOrders, poSearchQuery, selectedPOStatusFilter) {
                            purchaseOrders
                                .filter { po ->
                                    val matchesSearch = poSearchQuery.isBlank() ||
                                            po.id.contains(poSearchQuery, ignoreCase = true) ||
                                            po.items.contains(poSearchQuery, ignoreCase = true) ||
                                            po.orderItems.any { item ->
                                                item.name.contains(poSearchQuery, ignoreCase = true) ||
                                                item.unit.contains(poSearchQuery, ignoreCase = true)
                                            } ||
                                            po.status.contains(poSearchQuery, ignoreCase = true) ||
                                            po.paymentStatus.contains(poSearchQuery, ignoreCase = true) ||
                                            (po.invoiceNumber?.contains(poSearchQuery, ignoreCase = true) == true) ||
                                            po.challans.any { ch -> ch.fileName.contains(poSearchQuery, ignoreCase = true) }

                                    val rawStatus = po.status.trim()
                                    val normalizedStatus = when {
                                        rawStatus.equals("Accepted", ignoreCase = true) || rawStatus.equals("Accepeted", ignoreCase = true) || rawStatus.equals("Accept", ignoreCase = true) -> "Accepted"
                                        rawStatus.equals("Dispatched", ignoreCase = true) || rawStatus.equals("Dispatch", ignoreCase = true) -> "Dispatched"
                                        rawStatus.equals("In Process", ignoreCase = true) || rawStatus.equals("In Progress", ignoreCase = true) -> "In Process"
                                        rawStatus.equals("Final Submitted", ignoreCase = true) || rawStatus.equals("Final Submit", ignoreCase = true) -> "Final Submitted"
                                        rawStatus.equals("Bill Generated", ignoreCase = true) -> "Bill Generated"
                                        rawStatus.equals("Pending", ignoreCase = true) -> "Pending"
                                        else -> rawStatus
                                    }

                                    val matchesStatus = selectedPOStatusFilter == "All" ||
                                            normalizedStatus.equals(selectedPOStatusFilter, ignoreCase = true)

                                    matchesSearch && matchesStatus
                                }
                                .sortedBy { po ->
                                    val rawStatus = po.status.trim()
                                    when {
                                        rawStatus.equals("Pending", ignoreCase = true) -> 0
                                        rawStatus.equals("Accepted", ignoreCase = true) || rawStatus.equals("Accepeted", ignoreCase = true) || rawStatus.equals("Accept", ignoreCase = true) -> 1
                                        rawStatus.equals("Dispatched", ignoreCase = true) || rawStatus.equals("Dispatch", ignoreCase = true) -> 2
                                        rawStatus.equals("In Process", ignoreCase = true) || rawStatus.equals("In Progress", ignoreCase = true) -> 3
                                        rawStatus.equals("Final Submitted", ignoreCase = true) || rawStatus.equals("Final Submit", ignoreCase = true) -> 4
                                        rawStatus.equals("Bill Generated", ignoreCase = true) -> 5
                                        else -> 6
                                    }
                                }
                        }

                        if (filteredAndSortedPOs.isEmpty()) {
                            EmptyStateView(
                                title = "No Purchase Orders Found",
                                subtitle = if (purchaseOrders.isEmpty()) "You will see purchase orders assigned to you by procurement here." else "No purchase orders match your search or filter parameters."
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredAndSortedPOs) { order ->
                                    PurchaseOrderItemCard(
                                        order = order,
                                        isAcceptingOrder = acceptingOrderId == order.id,
                                        isDispatchingOrder = dispatchingOrderId == order.id,
                                        isGeneratingBill = generatingBillOrderId == order.id,
                                        onAcceptOrderClicked = {
                                            viewModel.acceptOrder(order.id)
                                        },
                                        onDispatchOrderClicked = {
                                            viewModel.dispatchOrder(order.id)
                                        },
                                        onGenerateBillClicked = {
                                            val uniqueInvoiceNo = "INV${System.currentTimeMillis()}_${order.id}"
                                            viewModel.generateBill(order.id, uniqueInvoiceNo)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialogs:
    // 1. View & Edit Profile Dialog
    if (showProfileDialog) {
        var editableEmail by remember(supplierProfile) { mutableStateOf(supplierProfile.email) }
        var editableAddress by remember(supplierProfile) { mutableStateOf(supplierProfile.address) }
        var editableBankName by remember(supplierProfile) { mutableStateOf(supplierProfile.bankName) }
        var editableBankAccount by remember(supplierProfile) { mutableStateOf(supplierProfile.bankAccount) }
        var editableBankIfsc by remember(supplierProfile) { mutableStateOf(supplierProfile.bankIfsc) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Business,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Supplier Business Profile",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.7f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Read-only info
                    ProfileInfoRow("Company Name", supplierProfile.companyName)
                    ProfileInfoRow("GSTIN", supplierProfile.gstNumber)
                    ProfileInfoRow("Contact Person", supplierProfile.contactPerson)
                    ProfileInfoRow("Mobile Number", supplierProfile.phone)

                    HorizontalDivider()

                    // Editable Contact Info
                    Text("Contact Details", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)

                    OutlinedTextField(
                        value = editableEmail,
                        onValueChange = { editableEmail = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_email_input"),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = editableAddress,
                        onValueChange = { editableAddress = it },
                        label = { Text("Postal Address") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_address_input"),
                        shape = RoundedCornerShape(8.dp)
                    )

                    HorizontalDivider()

                    // Editable Bank Credentials
                    Text("Bank Credentials", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)

                    OutlinedTextField(
                        value = editableBankName,
                        onValueChange = { editableBankName = it },
                        label = { Text("Bank Name") },
                        leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bank_name_input"),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = editableBankAccount,
                        onValueChange = { editableBankAccount = it },
                        label = { Text("Account Number") },
                        leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bank_account_input"),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = editableBankIfsc,
                        onValueChange = { editableBankIfsc = it },
                        label = { Text("IFSC Code") },
                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bank_ifsc_input"),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateProfile(
                            supplierProfile.copy(
                                phone = supplierProfile.phone,
                                email = editableEmail,
                                address = editableAddress,
                                bankName = editableBankName,
                                bankAccount = editableBankAccount,
                                bankIfsc = editableBankIfsc
                            )
                        )
                        showProfileDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showProfileDialog = false },
                    modifier = Modifier.testTag("cancel_profile_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // 2. Product Timeline Dialog
    selectedProductForTimeline?.let { product ->
        ProductTimelineDialog(
            product = product,
            viewModel = viewModel,
            onDismiss = { selectedProductForTimeline = null }
        )
    }

    // 3. Purchase Order Action Dialog (Generate Bill)
    selectedPOForAction?.let { po ->
        if (activePOActionType == "generate_bill") {
            AlertDialog(
                onDismissRequest = { selectedPOForAction = null },
                title = { Text("Generate Bill / Submit Invoice", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Billing Amount: ₹${po.amount}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = invoiceNumber,
                            onValueChange = { invoiceNumber = it },
                            label = { Text("Invoice Number") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (invoiceNumber.isBlank()) {
                                Toast.makeText(context, "Invoice number is required", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.generateBill(po.id, invoiceNumber)
                            selectedPOForAction = null
                            activePOActionType = null
                        }
                    ) {
                        Text("Generate & Submit Invoice")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedPOForAction = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ProductItemCard(
    product: Product,
    viewModel: DashboardViewModel? = null,
    onClick: () -> Unit = {},
    onStockUpdated: () -> Unit = {}
) {
    var showUpdateStockDialog by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Product Image
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (!product.imageUrl.isNullOrEmpty()) {
                        coil.compose.AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Name and Status
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Status Chip
                    val rawStatus = product.lastStatus?.takeIf { it.isNotBlank() } ?: "Pending at QC"
                    val statusText = rawStatus
                    val statusColor = when {
                        rawStatus.contains("Approved", ignoreCase = true) -> Color(0xFF2E7D32)
                        rawStatus.contains("Rejected", ignoreCase = true) -> MaterialTheme.colorScheme.error
                        rawStatus.contains("Pending", ignoreCase = true) || rawStatus.contains("Negotiation", ignoreCase = true) -> Color(0xFFEF6C00)
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Surface(
                        color = statusColor.copy(alpha = 0.12f),
                        contentColor = statusColor,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = statusText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Details grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "Group / Category",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${product.groupName} › ${product.category}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Subcategory",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = product.subCategory,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            val isNegotiationApproved = product.lastStatus?.trim()?.equals("Negotiation Approved", ignoreCase = true) == true ||
                product.negotiationStatus?.trim()?.equals("Negotiation Approved", ignoreCase = true) == true

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Text(
                        text = "Unit & Package Size",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (product.packageSize.isNotBlank()) product.packageSize else product.unit,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (isNegotiationApproved) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Stock Available",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = if (product.stock > 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            contentColor = if (product.stock > 0) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "${product.stock}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "MRP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val priceFormatted = if (product.price != null && product.price > 0.0) {
                            if (product.price % 1.0 == 0.0) "₹${product.price.toLong()}" else "₹${product.price}"
                        } else "N/A"
                        Text(
                            text = priceFormatted,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isNegotiationApproved) {
                    OutlinedButton(
                        onClick = { showUpdateStockDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Update Stock",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Update Stock",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onClick() }
                ) {
                    Text(
                        text = "Status timeline",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }

    if (showUpdateStockDialog) {
        UpdateStockDialog(
            product = product,
            viewModel = viewModel,
            onDismiss = { showUpdateStockDialog = false },
            onStockUpdated = onStockUpdated
        )
    }
}

@Composable
fun UpdateStockDialog(
    product: Product,
    viewModel: DashboardViewModel? = null,
    onDismiss: () -> Unit,
    onStockUpdated: () -> Unit = {}
) {
    var stockText by remember { mutableStateOf(if (product.stock > 0) product.stock.toString() else "") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = {
            Text(
                text = "Update Available Stock",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (product.packageSize.isNotBlank()) {
                    Text(
                        text = "Pack Size: ${product.packageSize}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = stockText,
                    onValueChange = {
                        stockText = it
                        errorMessage = null
                    },
                    label = { Text("Available Stock Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = errorMessage != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading && stockText.isNotBlank(),
                onClick = {
                    val stockVal = stockText.toIntOrNull()
                    if (stockVal == null || stockVal < 0) {
                        errorMessage = "Please enter a valid stock number"
                        return@Button
                    }
                    val supplierId = product.rawSupplierId ?: com.example.data.repository.SupplierStore.currentSupplierId.value
                    val productId = product.rawProductId ?: product.id.toIntOrNull() ?: 0
                    val packSize = product.rawPackageId ?: 1
                    val updateBy = com.example.data.repository.SupplierStore.profile.value.contactPerson.ifBlank { "Supplier" }

                    isLoading = true
                    errorMessage = null

                    if (viewModel != null) {
                        viewModel.updateStock(
                            supplierId = supplierId,
                            productId = productId,
                            packSize = packSize,
                            stockAvailable = stockVal,
                            stockUpdateBy = updateBy
                        ) { result ->
                            isLoading = false
                            result.onSuccess { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                onStockUpdated()
                                onDismiss()
                            }.onFailure { err ->
                                errorMessage = err.localizedMessage ?: "Failed to update stock"
                                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        scope.launch {
                            val repository = ProductRepositoryImpl()
                            val result = repository.updateStock(
                                supplierId = supplierId,
                                productId = productId,
                                packSize = packSize,
                                stockAvailable = stockVal,
                                stockUpdateBy = updateBy
                            )
                            isLoading = false
                            result.onSuccess { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                onStockUpdated()
                                onDismiss()
                            }.onFailure { err ->
                                errorMessage = err.localizedMessage ?: "Failed to update stock"
                                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text("Update Stock")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isLoading,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

enum class TimelineStatusType {
    COMPLETED,
    PENDING,
    REJECTED
}

data class TimelineEvent(
    val title: String,
    val date: String,
    val description: String,
    val statusType: TimelineStatusType
)

@Composable
fun ProductTimelineDialog(
    product: Product,
    viewModel: DashboardViewModel,
    onDismiss: () -> Unit
) {
    var isLoading by remember { mutableStateOf(true) }
    var timelineItems by remember { mutableStateOf<List<TimelineItem>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun fetchTimeline() {
        isLoading = true
        errorMessage = null
        val supplierId = product.rawSupplierId ?: SupplierStore.currentSupplierId.value
        val productId = product.rawProductId ?: product.id.toIntOrNull() ?: 1
        val packageId = product.rawPackageId ?: 1

        viewModel.getSupplierTimeline(supplierId, productId, packageId) { result ->
            isLoading = false
            result.onSuccess { items ->
                timelineItems = items
            }.onFailure { err ->
                errorMessage = err.message ?: "Failed to load product timeline"
            }
        }
    }

    LaunchedEffect(product) {
        fetchTimeline()
    }

    val timelineEvents = remember(timelineItems) {
        timelineItems.map { item ->
            val statusType = when {
                item.status.equals("COMPLETED", ignoreCase = true) ||
                        item.status.contains("Approved", ignoreCase = true) ||
                        item.status.contains("Approve", ignoreCase = true) -> TimelineStatusType.COMPLETED

                item.status.equals("REJECTED", ignoreCase = true) ||
                        item.status.contains("Rejected", ignoreCase = true) ||
                        item.status.contains("Reject", ignoreCase = true) -> TimelineStatusType.REJECTED

                else -> TimelineStatusType.PENDING
            }
            TimelineEvent(
                title = item.title,
                date = item.date,
                description = item.description,
                statusType = statusType
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Product Status Timeline",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header card with product summary
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!product.imageUrl.isNullOrEmpty()) {
                                coil.compose.AsyncImage(
                                    model = product.imageUrl,
                                    contentDescription = product.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${product.groupName} • ${product.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (product.price != null && product.price > 0.0) "₹${product.price} / ${product.packageSize}" else product.packageSize,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = "Status History & Audit Trail",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Render Timeline events
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    errorMessage != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = errorMessage ?: "Error loading timeline",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = { fetchTimeline() }) {
                                Text("Retry")
                            }
                        }
                    }
                    timelineEvents.isEmpty() -> {
                        Text(
                            text = "No status timeline events available for this product.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            timelineEvents.forEachIndexed { index, event ->
                                TimelineItemRow(
                                    event = event,
                                    isLast = index == timelineEvents.lastIndex
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun TimelineItemRow(
    event: TimelineEvent,
    isLast: Boolean
) {
    val (icon, color) = when (event.statusType) {
        TimelineStatusType.COMPLETED -> Icons.Default.CheckCircle to Color(0xFF2E7D32)
        TimelineStatusType.PENDING -> Icons.Default.Schedule to Color(0xFFEF6C00)
        TimelineStatusType.REJECTED -> Icons.Default.Cancel to MaterialTheme.colorScheme.error
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        // Left node and connecting line column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(color.copy(alpha = 0.3f))
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right details column
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 16.dp)
        ) {
            Text(
                text = event.title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = event.date,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = event.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PurchaseOrderItemCard(
    order: PurchaseOrder,
    isAcceptingOrder: Boolean = false,
    isDispatchingOrder: Boolean = false,
    isGeneratingBill: Boolean = false,
    onAcceptOrderClicked: () -> Unit = {},
    onDispatchOrderClicked: () -> Unit = {},
    onGenerateBillClicked: () -> Unit = {}
) {
    val context = LocalContext.current
    var showInvoiceDialog by remember { mutableStateOf(false) }
    var showSummaryDialog by remember { mutableStateOf(false) }

    val rawStatus = order.status.trim()
    val normalizedStatus = when {
        rawStatus.equals("Accepted", ignoreCase = true) || rawStatus.equals("Accepeted", ignoreCase = true) || rawStatus.equals("Accept", ignoreCase = true) -> "Accepted"
        rawStatus.equals("Dispatched", ignoreCase = true) || rawStatus.equals("Dispatch", ignoreCase = true) -> "Dispatched"
        rawStatus.equals("In Process", ignoreCase = true) || rawStatus.equals("In Progress", ignoreCase = true) -> "In Process"
        rawStatus.equals("Final Submitted", ignoreCase = true) || rawStatus.equals("Final Submit", ignoreCase = true) -> "Final Submitted"
        rawStatus.equals("Bill Generated", ignoreCase = true) -> "Bill Generated"
        rawStatus.equals("Pending", ignoreCase = true) -> "Pending"
        else -> rawStatus
    }

    LaunchedEffect(normalizedStatus) {
        if (normalizedStatus == "Bill Generated") {
            showSummaryDialog = false
        }
    }

    if (showSummaryDialog) {
        val computedTotalFromSubtotals = remember(order.orderItems) {
            if (order.orderItems.isNotEmpty()) {
                val sum = order.orderItems.sumOf { item ->
                    val effectiveQty = item.receivedQty ?: item.quantity
                    (item.pricePerUnit ?: 0.0) * effectiveQty
                }
                if (sum > 0.0) sum else null
            } else null
        }
        val totalBillingAmount = computedTotalFromSubtotals ?: order.amount

        AlertDialog(
            onDismissRequest = { if (!isGeneratingBill) showSummaryDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Order Summary & Billing",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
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
                    // Header Card with Order Meta Info
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Order No:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.id,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (order.date.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Date:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = order.date,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Status:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    color = Color(0xFF1565C0).copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "Final Submitted",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1565C0)
                                    )
                                }
                            }
                        }
                    }

                    // Product Details Section
                    Text(
                        text = "Products Detail (${order.orderItems.size} Items)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    if (order.orderItems.isNotEmpty()) {
                        order.orderItems.forEach { item ->
                            val effectiveQty = item.receivedQty ?: item.quantity
                            val itemTotal = item.pricePerUnit?.let { it * effectiveQty }
                            
                            val itemStatusText = item.orderItemStatus?.takeIf { it.isNotBlank() } ?: "Fulfilled"
                            val isPartial = itemStatusText.contains("Partial", ignoreCase = true)
                            val statusBadgeBg = if (isPartial) Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                            val statusBadgeFg = if (isPartial) Color(0xFFE65100) else Color(0xFF2E7D32)

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            color = statusBadgeBg,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = itemStatusText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = statusBadgeFg,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "Quantity Asked:",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${item.quantity} ${item.unit}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Quantity Fulfilled:",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${item.receivedQty ?: item.quantity} ${item.unit}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPartial) Color(0xFFE65100) else Color(0xFF2E7D32)
                                            )
                                        }
                                    }

                                    if (item.pricePerUnit != null) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 2.dp),
                                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Rate: ₹${item.pricePerUnit} / ${item.unit}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (itemTotal != null) {
                                                Text(
                                                    text = "₹${String.format(java.util.Locale.US, "%.2f", itemTotal)}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = order.items,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Delivery Challans info if present
                    if (order.challans.isNotEmpty()) {
                        Text(
                            text = "Delivery Challans (${order.challans.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        order.challans.forEach { challan ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (challan.id.isNotBlank()) "Challan: ${challan.id}" else challan.fileName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (challan.date.isNotBlank()) {
                                            Text(
                                                text = challan.date,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (challan.amount != null) {
                                        Text(
                                            text = "₹${if (challan.amount % 1.0 == 0.0) challan.amount.toLong().toString() else String.format(java.util.Locale.US, "%.2f", challan.amount)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    // Total Amount
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Billing Amount:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${String.format(java.util.Locale.US, "%.2f", totalBillingAmount)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onGenerateBillClicked()
                    },
                    enabled = !isGeneratingBill,
                    modifier = Modifier.testTag("summary_dialog_generate_bill_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    if (isGeneratingBill) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generating Bill...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Bill")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSummaryDialog = false },
                    enabled = !isGeneratingBill,
                    modifier = Modifier.testTag("close_summary_dialog_button")
                ) {
                    Text("Close")
                }
            }
        )
    }

    if (showInvoiceDialog) {
        AlertDialog(
            onDismissRequest = { showInvoiceDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Invoice Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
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
                    // Header Card with Meta Info
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Invoice No:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.invoiceNumber.takeIf { !it.isNullOrBlank() } ?: order.id,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Order No:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.id,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // Row(
                            //     modifier = Modifier.fillMaxWidth(),
                            //     horizontalArrangement = Arrangement.SpaceBetween
                            // ) {
                            //     Text(
                            //         text = "Order Date:",
                            //         style = MaterialTheme.typography.labelMedium,
                            //         color = MaterialTheme.colorScheme.onSurfaceVariant
                            //     )
                            //     Text(
                            //         text = order.date,
                            //         style = MaterialTheme.typography.labelMedium
                            //     )
                            // }
                            val paymentStatusVal = order.paymentStatus.takeIf { it.isNotBlank() && it != "N/A" } ?: "Pending"
                            val isPaid = paymentStatusVal.equals("Paid", ignoreCase = true) || paymentStatusVal.equals("Success", ignoreCase = true)
                            val isPending = paymentStatusVal.equals("Pending", ignoreCase = true)
                            val paymentColor = when {
                                isPaid -> Color(0xFF2E7D32)
                                isPending -> Color(0xFFEF6C00)
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Payment Status:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = paymentStatusVal,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = paymentColor
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Payment Date:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.paymentDate ?: "Processing",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Status:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = order.status,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Item Details",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    // Items list
                    if (order.orderItems.isNotEmpty()) {
                        order.orderItems.forEach { item ->
                            val itemTotal = item.pricePerUnit?.let { it * item.quantity }
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Qty: ${item.quantity} / ${item.unit}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (item.pricePerUnit != null) {
                                            Text(
                                                text = "Rate: ₹${item.pricePerUnit}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (itemTotal != null) {
                                        HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Subtotal:",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "₹${"%.2f".format(itemTotal)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = order.items,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    // Total Amount
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Amount:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${"%.2f".format(order.amount)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showInvoiceDialog = false },
                    modifier = Modifier.testTag("close_invoice_dialog_button")
                ) {
                    Text("Close")
                }
            }
        )
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("po_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.id,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                // Text(
                //     text = order.date,
                //     style = MaterialTheme.typography.bodySmall,
                //     color = MaterialTheme.colorScheme.onSurfaceVariant
                // )
            }

            // Itemized Breakdown supporting multiple items per purchase order
            if (order.orderItems.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Itemized Breakdown (${order.orderItems.size} Items)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        order.orderItems.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Quantity: ${item.quantity} / ${item.unit}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (item.pricePerUnit != null) {
                                    Text(
                                        text = "₹${item.pricePerUnit} / ${item.unit}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (order.orderItems.last() != item) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = order.items,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order Value",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "₹${order.amount}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                // Status mapping: Pending, Accepted, Dispatched, In Process, Final Submitted, Bill Generated
                val (statusColor, displayStatus) = when (normalizedStatus) {
                    "Bill Generated" -> Color(0xFF2E7D32) to "Bill Generated"
                    "Final Submitted" -> Color(0xFF1565C0) to "Final Submitted"
                    "In Process" -> Color(0xFFEF6C00) to "In Process"
                    "Dispatched" -> Color(0xFF673AB7) to "Dispatched"
                    "Accepted" -> Color(0xFF0288D1) to "Accepted"
                    "Pending" -> Color(0xFFD32F2F) to "Pending"
                    else -> Color(0xFF757575) to rawStatus
                }

                Surface(
                    color = statusColor.copy(alpha = 0.12f),
                    contentColor = statusColor,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = displayStatus,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Delivery Challans (${order.challans.size})",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (order.challans.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No delivery challans issued yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    order.challans.forEachIndexed { index, challan ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        Icon(
                                            imageVector = if (challan.fileName.lowercase().endsWith(".pdf")) Icons.Default.PictureAsPdf else Icons.Default.Image,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (challan.id.isNotBlank()) "Challan (${challan.id})" else "Challan #${index + 1}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (challan.amount != null) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "₹${if (challan.amount % 1.0 == 0.0) challan.amount.toLong().toString() else String.format(java.util.Locale.US, "%.2f", challan.amount)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 22.dp, top = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (challan.fileName.isNotBlank()) {
                                        Text(
                                            text = challan.fileName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (challan.date.isNotBlank()) {
                                        Text(
                                            text = challan.date,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (!challan.url.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 22.dp),
                                        horizontalArrangement = Arrangement.Start,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = {
                                                val rawUrl = challan.url
                                                try {
                                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl)).apply {
                                                        setPackage("com.android.chrome")
                                                    }
                                                    context.startActivity(intent)
                                                } catch (e: Exception) {
                                                    try {
                                                        val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl))
                                                        context.startActivity(fallbackIntent)
                                                    } catch (ex: Exception) {
                                                        Toast.makeText(context, "Cannot open link", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                            modifier = Modifier
                                                .height(32.dp)
                                                .testTag("view_challan_button_${index}"),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.OpenInNew,
                                                contentDescription = "View Challan",
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "View",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                if (challan.signedByPurchaseManager.isNotBlank() || challan.signedByStoreManager.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(start = 22.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (challan.signedByPurchaseManager.isNotBlank()) {
                                            Text(
                                                text = "PM Sign: ${challan.signedByPurchaseManager}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF1B5E20)
                                            )
                                        }
                                        if (challan.signedByPurchaseManager.isNotBlank() && challan.signedByStoreManager.isNotBlank()) {
                                            Text(
                                                text = "•",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (challan.signedByStoreManager.isNotBlank()) {
                                            Text(
                                                text = "SM Sign: ${challan.signedByStoreManager}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF1B5E20)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

            // Action section according to normalized status
            when (normalizedStatus) {
                // 1. Pending: show Accept Order button
                "Pending" -> {
                    Button(
                        onClick = onAcceptOrderClicked,
                        enabled = !isAcceptingOrder,
                        modifier = Modifier.fillMaxWidth().testTag("accept_order_action_${order.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        if (isAcceptingOrder) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Accepting Order...")
                        } else {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Accept Order")
                        }
                    }
                }
                // 2. Accepted: show Dispatch Order button ONLY for Accepted status
                "Accepted" -> {
                    Button(
                        onClick = onDispatchOrderClicked,
                        enabled = !isDispatchingOrder,
                        modifier = Modifier.fillMaxWidth().testTag("dispatch_order_action_${order.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                    ) {
                        if (isDispatchingOrder) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Dispatching Order...")
                        } else {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Dispatch Order")
                        }
                    }
                }
                // 3. Final Submitted: show View Summary & Generate Bill button
                "Final Submitted" -> {
                    Button(
                        onClick = { showSummaryDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("view_summary_and_generate_bill_${order.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View Summary & Generate Bill")
                    }
                }
                // 4. Bill Generated: show View Invoice / Invoice details
                "Bill Generated" -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.DoneAll,
                                contentDescription = "Done",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Invoice Generated: ${order.invoiceNumber ?: "N/A"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold
                                )
                                val paymentStatusVal = order.paymentStatus.takeIf { it.isNotBlank() && it != "N/A" } ?: "Pending"
                                val isPaid = paymentStatusVal.equals("Paid", ignoreCase = true) || paymentStatusVal.equals("Success", ignoreCase = true)
                                val isPending = paymentStatusVal.equals("Pending", ignoreCase = true)
                                val paymentColor = when {
                                    isPaid -> Color(0xFF2E7D32)
                                    isPending -> Color(0xFFEF6C00)
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Payment Status:",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = paymentStatusVal,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = paymentColor
                                    )
                                }
                                Text(
                                    text = "Payment Date: ${order.paymentDate ?: "Processing"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = { showInvoiceDialog = true },
                            modifier = Modifier.testTag("view_invoice_button_${order.id}"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Receipt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "View Invoice",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun EmptyStateView(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminDashboardScreenPreview() {
    val productRepository = ProductRepositoryImpl()
    val purchaseOrderRepository = PurchaseOrderRepositoryImpl()

    val getProductsUseCase = GetProductsUseCase(productRepository)
    val refreshProductsUseCase = RefreshProductsUseCase(productRepository)
    val addProductUseCase = AddProductUseCase(productRepository)
    val getPurchaseOrdersUseCase = GetPurchaseOrdersUseCase(purchaseOrderRepository)
    val refreshPurchaseOrdersUseCase = com.example.domain.usecase.RefreshPurchaseOrdersUseCase(purchaseOrderRepository)
    val getSupplierProfileUseCase = GetSupplierProfileUseCase(purchaseOrderRepository)
    val uploadChallanUseCase = UploadChallanUseCase(purchaseOrderRepository)
    val acceptOrderUseCase = com.example.domain.usecase.AcceptOrderUseCase(purchaseOrderRepository)
    val dispatchOrderUseCase = com.example.domain.usecase.DispatchOrderUseCase(purchaseOrderRepository)
    val generateBillUseCase = GenerateBillUseCase(purchaseOrderRepository)
    val updateSupplierProfileUseCase = UpdateSupplierProfileUseCase(purchaseOrderRepository)
    val getSupplierTimelineUseCase = GetSupplierTimelineUseCase(productRepository)
    val updateStockUseCase = com.example.domain.usecase.UpdateStockUseCase(productRepository)

    val mockViewModel = DashboardViewModel(
        getProductsUseCase = getProductsUseCase,
        refreshProductsUseCase = refreshProductsUseCase,
        addProductUseCase = addProductUseCase,
        getPurchaseOrdersUseCase = getPurchaseOrdersUseCase,
        refreshPurchaseOrdersUseCase = refreshPurchaseOrdersUseCase,
        getSupplierProfileUseCase = getSupplierProfileUseCase,
        uploadChallanUseCase = uploadChallanUseCase,
        acceptOrderUseCase = acceptOrderUseCase,
        dispatchOrderUseCase = dispatchOrderUseCase,
        generateBillUseCase = generateBillUseCase,
        updateSupplierProfileUseCase = updateSupplierProfileUseCase,
        getSupplierTimelineUseCase = getSupplierTimelineUseCase,
        updateStockUseCase = updateStockUseCase
    )

    MyApplicationTheme {
        AdminDashboardScreen(
            viewModel = mockViewModel,
            username = "palash_ent",
            fullName = "Palash Enterprise",
            email = "contact@palash.com",
            onLogout = {}
        )
    }
}
