package com.example.ui.dashboard

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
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
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.tooling.preview.Preview
import com.example.ui.theme.MyApplicationTheme
import com.example.data.repository.ProductRepositoryImpl
import com.example.data.repository.PurchaseOrderRepositoryImpl
import com.example.domain.usecase.GetProductsUseCase
import com.example.domain.usecase.AddProductUseCase
import com.example.domain.usecase.GetPurchaseOrdersUseCase
import com.example.domain.usecase.GetSupplierProfileUseCase
import com.example.domain.usecase.UploadChallanUseCase
import com.example.domain.usecase.GenerateBillUseCase
import com.example.domain.usecase.UpdateSupplierProfileUseCase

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
    var selectedTab by remember { mutableStateOf(0) } // 0 = Products, 1 = Purchase Orders
    var selectedProductFilter by remember { mutableStateOf(0) } // 0 = Pending, 1 = Approved, 2 = Rejected
    var selectedApprovedSubFilter by remember { mutableStateOf(0) } // 0 = All, 1 = Pending Negotiation, 2 = Approved Negotiation, 3 = Rejected Negotiation
    
    // Modals controllers
    var showProfileDialog by remember { mutableStateOf(false) }
    var selectedPOForAction by remember { mutableStateOf<PurchaseOrder?>(null) }
    var activePOActionType by remember { mutableStateOf<String?>(null) } // "upload_challan", "generate_bill"

    // Form states - Upload Challan
    var challanFileName by remember { mutableStateOf("") }
    var pmSignature by remember { mutableStateOf("") }
    var smSignature by remember { mutableStateOf("") }
    
    // Form states - Camera & Gallery selections
    var challanUploadSource by remember { mutableStateOf<String?>(null) } // null, "camera", "gallery"
    var isCameraCaptured by remember { mutableStateOf(false) }

    // Form states - Submit Bill
    var invoiceNumber by remember { mutableStateOf("") }

    // ActivityResult launchers for real Camera and Gallery actions
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val fileName = uri.lastPathSegment ?: "gallery_file"
            val extension = if (fileName.contains(".")) "" else ".pdf"
            challanFileName = "$fileName$extension"
            challanUploadSource = "gallery"
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val poId = selectedPOForAction?.id ?: "PO"
            challanFileName = "camera_capture_${poId}.jpg"
            isCameraCaptured = true
            challanUploadSource = "camera"
        }
    }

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
                    text = { Text("Products", fontWeight = FontWeight.SemiBold) },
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
                    // TAB 1: Products Listing Screen with Filters
                    Column(modifier = Modifier.fillMaxSize()) {
                        TabRow(
                            selectedTabIndex = selectedProductFilter,
                            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                            contentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Tab(
                                selected = selectedProductFilter == 0,
                                onClick = { selectedProductFilter = 0 },
                                text = { Text("Pending", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("filter_pending")
                            )
                            Tab(
                                selected = selectedProductFilter == 1,
                                onClick = { selectedProductFilter = 1 },
                                text = { Text("Approved", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("filter_approved")
                            )
                            Tab(
                                selected = selectedProductFilter == 2,
                                onClick = { selectedProductFilter = 2 },
                                text = { Text("Rejected", fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("filter_rejected")
                            )
                        }

                        if (selectedProductFilter == 1) {
                            ScrollableTabRow(
                                selectedTabIndex = selectedApprovedSubFilter,
                                edgePadding = 16.dp,
                                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(0.5.dp),
                                contentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Tab(
                                    selected = selectedApprovedSubFilter == 0,
                                    onClick = { selectedApprovedSubFilter = 0 },
                                    text = { Text("All Approved", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                                    modifier = Modifier.testTag("subfilter_all_approved")
                                )
                                Tab(
                                    selected = selectedApprovedSubFilter == 1,
                                    onClick = { selectedApprovedSubFilter = 1 },
                                    text = { Text("Pending Negotiation", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                                    modifier = Modifier.testTag("subfilter_pending_negotiation")
                                )
                                Tab(
                                    selected = selectedApprovedSubFilter == 2,
                                    onClick = { selectedApprovedSubFilter = 2 },
                                    text = { Text("Approved Negotiation", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                                    modifier = Modifier.testTag("subfilter_approved_negotiation")
                                )
                                Tab(
                                    selected = selectedApprovedSubFilter == 3,
                                    onClick = { selectedApprovedSubFilter = 3 },
                                    text = { Text("Rejected Negotiation", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                                    modifier = Modifier.testTag("subfilter_rejected_negotiation")
                                )
                            }
                        }

                        val filteredProducts = remember(productsList, selectedProductFilter, selectedApprovedSubFilter) {
                            productsList.filter { product ->
                                when (selectedProductFilter) {
                                    0 -> !product.isApproved && !product.isRejected
                                    1 -> {
                                        if (product.isApproved) {
                                            when (selectedApprovedSubFilter) {
                                                0 -> true
                                                1 -> product.negotiationStatus == "Pending"
                                                2 -> product.negotiationStatus == "Approved"
                                                3 -> product.negotiationStatus == "Rejected"
                                                else -> true
                                            }
                                        } else {
                                            false
                                        }
                                    }
                                    2 -> product.isRejected
                                    else -> true
                                }
                            }
                        }

                        if (filteredProducts.isEmpty()) {
                            val emptySubtitle = when (selectedProductFilter) {
                                0 -> "No pending products registered."
                                1 -> {
                                    when (selectedApprovedSubFilter) {
                                        0 -> "No approved products found."
                                        1 -> "No products in pending negotiation."
                                        2 -> "No products with approved negotiation."
                                        3 -> "No products with rejected negotiation."
                                        else -> "No approved products."
                                    }
                                }
                                2 -> "No rejected products."
                                else -> "No products available."
                            }
                            EmptyStateView(
                                title = "No Products",
                                subtitle = emptySubtitle
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredProducts) { product ->
                                    ProductItemCard(product = product)
                                }
                            }
                        }
                    }
                } else {
                    // TAB 2: Purchase Orders Screen
                    if (purchaseOrders.isEmpty()) {
                        EmptyStateView(
                            title = "No Purchase Orders",
                            subtitle = "You will see purchase orders assigned to you by procurement here."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(purchaseOrders) { order ->
                                PurchaseOrderItemCard(
                                    order = order,
                                    onUploadChallanClicked = {
                                        selectedPOForAction = order
                                        challanFileName = ""
                                        pmSignature = ""
                                        smSignature = ""
                                        activePOActionType = "upload_challan"
                                        challanUploadSource = null
                                        isCameraCaptured = false
                                    },
                                    onGenerateBillClicked = {
                                        selectedPOForAction = order
                                        invoiceNumber = "INV-2026-${(100..999).random()}"
                                        activePOActionType = "generate_bill"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialogs:
    // 1. View Profile Dialog (Read-only)
    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = {
                Text(
                    text = "Supplier Business Profile",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.7f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileInfoRow("Company Name", supplierProfile.companyName)
                    ProfileInfoRow("GSTIN", supplierProfile.gstNumber)
                    ProfileInfoRow("Contact Person", supplierProfile.contactPerson)
                    ProfileInfoRow("Phone", supplierProfile.phone)
                    ProfileInfoRow("Email Address", supplierProfile.email)
                    ProfileInfoRow("Postal Address", supplierProfile.address)
                    HorizontalDivider()
                    Text("Bank Credentials", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    ProfileInfoRow("Bank Name", supplierProfile.bankName)
                    ProfileInfoRow("Account Number", supplierProfile.bankAccount)
                    ProfileInfoRow("IFSC Code", supplierProfile.bankIfsc)
                }
            },
            confirmButton = {
                Button(onClick = { showProfileDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // 3. Purchase Order Action Dialogs (Challan / Bill)
    selectedPOForAction?.let { po ->
        if (activePOActionType == "upload_challan") {
            AlertDialog(
                onDismissRequest = { selectedPOForAction = null },
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Description, 
                            contentDescription = null, 
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign & Upload Challan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Order details summary
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Order: ${po.id}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Items: ${po.items}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Choose Challan Document Source:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        // If no source is selected yet, show options
                        if (challanUploadSource == null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Camera Option Card
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { 
                                            challanUploadSource = "camera"
                                            cameraLauncher.launch()
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = "Camera Scan",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Text(
                                            text = "Take Photo",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "Camera Scanner",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                // Gallery Option Card
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { 
                                            challanUploadSource = "gallery"
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FolderOpen,
                                            contentDescription = "Gallery Upload",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Text(
                                            text = "From Gallery",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "Image or PDF",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            // Header showing selected source and option to reset
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (challanUploadSource == "camera") Icons.Default.PhotoCamera else Icons.Default.FolderOpen,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (challanUploadSource == "camera") "Camera Mode" else "Gallery/Files Mode",
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        challanUploadSource = null
                                        isCameraCaptured = false
                                        challanFileName = ""
                                    }
                                ) {
                                    Text("Change Source", style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            // Source details panel
                            if (challanUploadSource == "camera") {
                                if (!isCameraCaptured) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = "Ready to capture Delivery Challan",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Use your device camera to take a clear, legible picture of the document.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = { cameraLauncher.launch() },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Launch Camera")
                                        }
                                    }
                                } else {
                                    // Captured Success Panel
                                    Surface(
                                        color = Color(0xFFE8F5E9),
                                        contentColor = Color(0xFF2E7D32),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Success",
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Challan Captured (IMAGE)",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                Text(
                                                    text = challanFileName,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    cameraLauncher.launch()
                                                }
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = "Retake", tint = Color(0xFF2E7D32))
                                            }
                                        }
                                    }
                                }
                            } else if (challanUploadSource == "gallery") {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Select an Image or PDF document from your gallery/files:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { galleryLauncher.launch("image/*") },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                        ) {
                                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Pick Image", fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = { galleryLauncher.launch("application/pdf") },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                        ) {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Pick PDF", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        // Text Field for Simulated File Name (for customization / confirmation)
                        OutlinedTextField(
                            value = challanFileName,
                            onValueChange = { challanFileName = it },
                            label = { Text("Final Upload File Name") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(
                                    imageVector = if (challanFileName.lowercase().endsWith(".pdf")) Icons.Default.PictureAsPdf else Icons.Default.Image,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                        Text(
                            text = "Required Verifications & Signatures:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        OutlinedTextField(
                            value = pmSignature,
                            onValueChange = { pmSignature = it },
                            label = { Text("Purchase Manager Verification Name") },
                            placeholder = { Text("e.g. Vikrant Sharma") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        OutlinedTextField(
                            value = smSignature,
                            onValueChange = { smSignature = it },
                            label = { Text("Store Manager Verification Name") },
                            placeholder = { Text("e.g. Sanjay Gupta") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (challanFileName.isBlank() || pmSignature.isBlank() || smSignature.isBlank()) {
                                Toast.makeText(context, "Please complete file selection and signatures", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.uploadChallan(po.id, challanFileName, pmSignature, smSignature)
                            selectedPOForAction = null
                            activePOActionType = null
                        }
                    ) {
                        Text("Sign & Upload Document")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedPOForAction = null }) {
                        Text("Cancel")
                    }
                }
            )
        } else if (activePOActionType == "generate_bill") {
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
fun ProductItemCard(product: Product) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Category: ${product.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Beautiful status chip
                val (statusColor, statusText) = when {
                    product.isApproved -> {
                        when (product.negotiationStatus) {
                            "Pending" -> Color(0xFFEF6C00) to "Pending Negotiation"
                            "Approved" -> Color(0xFF2E7D32) to "Approved Negotiation"
                            "Rejected" -> MaterialTheme.colorScheme.error to "Rejected Negotiation"
                            else -> Color(0xFF2E7D32) to "Approved"
                        }
                    }
                    product.isRejected -> MaterialTheme.colorScheme.error to "Rejected"
                    else -> Color(0xFFEF6C00) to "Pending Approval"
                }
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    contentColor = statusColor,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Unit Price",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "₹${product.price}",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Available Stock",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${product.stock} packets",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun PurchaseOrderItemCard(
    order: PurchaseOrder,
    onUploadChallanClicked: () -> Unit,
    onGenerateBillClicked: () -> Unit
) {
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
                Text(
                    text = order.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                                        text = "Quantity: ${item.quantity} ${item.unit}",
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
                
                // Status mapping with color and indicators
                val (statusColor, displayStatus) = when (order.status) {
                    "Closed - Bill Generated" -> Color(0xFF2E7D32) to "Bill Generated"
                    "Challan Uploaded - Awaiting Bill" -> Color(0xFF0288D1) to "Awaiting Bill"
                    "Delivered - Awaiting Challan" -> Color(0xFFEF6C00) to "Delivered (Unsigned)"
                    else -> Color(0xFF757575) to "Pending Delivery"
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

            if (order.challans.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Uploaded Delivery Challans (${order.challans.size})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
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
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (challan.fileName.lowercase().endsWith(".pdf")) Icons.Default.PictureAsPdf else Icons.Default.Image,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Challan #${index + 1} (${challan.id})",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = challan.date,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = challan.fileName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    modifier = Modifier.padding(start = 22.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 22.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "PM Sign: ${challan.signedByPurchaseManager}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF1B5E20)
                                    )
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

            // Action Buttons based on context
            when (order.status) {
                "Delivered - Awaiting Challan" -> {
                    Button(
                        onClick = onUploadChallanClicked,
                        modifier = Modifier.fillMaxWidth().testTag("upload_challan_action"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign & Upload Delivery Challan")
                    }
                }
                "Challan Uploaded - Awaiting Bill" -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = onGenerateBillClicked,
                            modifier = Modifier.fillMaxWidth().testTag("generate_bill_action"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submit Invoice / Generate Bill")
                        }
                        
                        OutlinedButton(
                            onClick = onUploadChallanClicked,
                            modifier = Modifier.fillMaxWidth().testTag("upload_another_challan_action"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Upload Another Delivery Challan")
                        }
                    }
                }
                "Closed - Bill Generated" -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.DoneAll,
                            contentDescription = "Done",
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Invoice Filed: ${order.invoiceNumber ?: "N/A"}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Payment: ${order.paymentStatus} (${order.paymentDate ?: "Processing"})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                else -> {
                    // Pending Delivery status info
                    Text(
                        text = "⌛ Logistics are preparing dispatch to central warehouses.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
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
    val addProductUseCase = AddProductUseCase(productRepository)
    val getPurchaseOrdersUseCase = GetPurchaseOrdersUseCase(purchaseOrderRepository)
    val getSupplierProfileUseCase = GetSupplierProfileUseCase(purchaseOrderRepository)
    val uploadChallanUseCase = UploadChallanUseCase(purchaseOrderRepository)
    val generateBillUseCase = GenerateBillUseCase(purchaseOrderRepository)
    val updateSupplierProfileUseCase = UpdateSupplierProfileUseCase(purchaseOrderRepository)

    val mockViewModel = DashboardViewModel(
        getProductsUseCase = getProductsUseCase,
        addProductUseCase = addProductUseCase,
        getPurchaseOrdersUseCase = getPurchaseOrdersUseCase,
        getSupplierProfileUseCase = getSupplierProfileUseCase,
        uploadChallanUseCase = uploadChallanUseCase,
        generateBillUseCase = generateBillUseCase,
        updateSupplierProfileUseCase = updateSupplierProfileUseCase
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
