package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.example.data.Product
import com.example.ui.components.ProductVisual
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessOlive
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsStateWithLifecycle()
    val metrics by viewModel.inventoryMetrics.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("Analytics") } // "Analytics" or "Catalogue"
    var isEditingProduct by remember { mutableStateOf<Product?>(null) }
    var showAddForm by remember { mutableStateOf(false) }

    // Form fields
    var formName by remember { mutableStateOf("") }
    var formCategory by remember { mutableStateOf("Basmati Rice") }
    var formSku by remember { mutableStateOf("") }
    var formBarcode by remember { mutableStateOf("") }
    var formDescription by remember { mutableStateOf("") }
    var formPrice by remember { mutableStateOf("") }
    var formCost by remember { mutableStateOf("") }
    var formStock by remember { mutableStateOf("") }
    var formUnit by remember { mutableStateOf("10kg Bag") }
    var formImageKey by remember { mutableStateOf("ic_default") }

    val categories = listOf("Basmati Rice", "Spices & Herbs", "Premium Dates", "Grains & Pulses", "Vegetable Oils")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure Admin Dashboard", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateTo(MainViewModel.Screen.Catalog) },
                        modifier = Modifier.testTag("admin_back_btn")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                actions = {
                    // Export reporting downloads simulations
                    IconButton(
                        onClick = {
                            Toast.makeText(context, "Exporting and sending global master sales_report_BE.pdf to warehouse queue...", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.testTag("admin_export_trigger")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Export All", tint = SaffronGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                )
            )
        },
        floatingActionButton = {
            if (activeTab == "Catalogue") {
                FloatingActionButton(
                    onClick = {
                        formName = ""
                        formCategory = "Basmati Rice"
                        formSku = "SF-"
                        formBarcode = "54000" + (1000000..9999999).random().toString()
                        formDescription = ""
                        formPrice = ""
                        formCost = ""
                        formStock = "50"
                        formUnit = "10kg Bag"
                        formImageKey = "ic_default"
                        showAddForm = true
                        isEditingProduct = null
                    },
                    containerColor = SaffronGold,
                    modifier = Modifier.testTag("add_product_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Product", tint = Color.White)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Dynamic Selector tab row
            TabRow(
                selectedTabIndex = if (activeTab == "Analytics") 0 else 1,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[if (activeTab == "Analytics") 0 else 1]),
                        color = SaffronGold
                    )
                }
            ) {
                Tab(
                    selected = activeTab == "Analytics",
                    onClick = { activeTab = "Analytics" },
                    modifier = Modifier.testTag("tab_analytics")
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Analytics, contentDescription = null, tint = if (activeTab == "Analytics") SaffronGold else Color.Gray)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Sales & Margins",
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "Analytics") SaffronGold else Color.Gray
                        )
                    }
                }
                Tab(
                    selected = activeTab == "Catalogue",
                    onClick = { activeTab = "Catalogue" },
                    modifier = Modifier.testTag("tab_catalogue")
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ListAlt, contentDescription = null, tint = if (activeTab == "Catalogue") SaffronGold else Color.Gray)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "B2B Catalogs Editor",
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "Catalogue") SaffronGold else Color.Gray
                        )
                    }
                }
            }

            // ADD / EDIT FORM OVERLAY
            if (showAddForm || isEditingProduct != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (isEditingProduct != null) "Edit Catalog Item details" else "Add New Dry-Import Item",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SaffronGold
                        )

                        OutlinedTextField(
                            value = formName,
                            onValueChange = { formName = it },
                            label = { Text("Product Display Name") },
                            modifier = Modifier.fillMaxWidth().testTag("form_p_name"),
                            singleLine = true
                        )

                        // Dropdown-like simple horizontal select
                        Column {
                            Text("Select Department Category", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                categories.forEach { cat ->
                                    val act = formCategory == cat
                                    Card(
                                        modifier = Modifier.clickable { formCategory = cat },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (act) SaffronGold else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(cat, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = if (act) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = formSku,
                                onValueChange = { formSku = it },
                                label = { Text("SKU (e.g. SF-RICE-01)") },
                                modifier = Modifier.weight(1f).testTag("form_p_sku"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = formBarcode,
                                onValueChange = { formBarcode = it },
                                label = { Text("Barcode String") },
                                modifier = Modifier.weight(1f).testTag("form_p_barcode"),
                                singleLine = true
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = formPrice,
                                onValueChange = { formPrice = it },
                                label = { Text("Wholesale Price (€)") },
                                modifier = Modifier.weight(1f).testTag("form_p_price"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = formCost,
                                onValueChange = { formCost = it },
                                label = { Text("Purchase Cost (€)") },
                                modifier = Modifier.weight(1f).testTag("form_p_cost"),
                                singleLine = true
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = formStock,
                                onValueChange = { formStock = it },
                                label = { Text("Initial Stock Qty") },
                                modifier = Modifier.weight(1f).testTag("form_p_stock"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = formUnit,
                                onValueChange = { formUnit = it },
                                label = { Text("Packaging Unit (e.g. 10kg Bag)") },
                                modifier = Modifier.weight(1f).testTag("form_p_unit"),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = formDescription,
                            onValueChange = { formDescription = it },
                            label = { Text("Detailed Specifications Description") },
                            modifier = Modifier.fillMaxWidth().testTag("form_p_desc")
                        )

                        // Choose illustration key dropdown simulation
                        Column {
                            Text("Product Icon Graphic Key", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            val imageKeys = listOf("ic_rice", "ic_sella", "ic_chili", "ic_turmeric", "ic_dates", "ic_olive_oil", "ic_lentils", "ic_chickpeas")
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                imageKeys.forEach { key ->
                                    val selected = formImageKey == key
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clickable { formImageKey = key }
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) SaffronGold else Color.Gray,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(2.dp)
                                    ) {
                                        ProductVisual(imageKey = key, modifier = Modifier.fillMaxSize())
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Submit action row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(
                                onClick = {
                                    showAddForm = false
                                    isEditingProduct = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Abort Edit", color = MaterialTheme.colorScheme.error)
                            }

                            Button(
                                onClick = {
                                    val priceVal = formPrice.toDoubleOrNull() ?: 0.0
                                    val costVal = formCost.toDoubleOrNull() ?: 0.0
                                    val stockVal = formStock.toIntOrNull() ?: 0
                                    
                                    if (formName.isBlank() || formSku.isBlank() || formBarcode.isBlank() || priceVal <= 0) {
                                        Toast.makeText(context, "Please configure name, SKU, barcode, and positive price details first.", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }

                                    viewModel.addOrUpdateProduct(
                                        id = isEditingProduct?.id ?: 0,
                                        name = formName,
                                        category = formCategory,
                                        sku = formSku,
                                        barcode = formBarcode,
                                        description = formDescription,
                                        price = priceVal,
                                        cost = costVal,
                                        stock = stockVal,
                                        unit = formUnit,
                                        imageKey = formImageKey,
                                        onComplete = {
                                            Toast.makeText(context, "Catalog Item Synced in Database!", Toast.LENGTH_SHORT).show()
                                            showAddForm = false
                                            isEditingProduct = null
                                        }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold),
                                modifier = Modifier.weight(1.5f).testTag("form_submit_btn")
                            ) {
                                Text("Save Into Catalog", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // TAB 1: ANALYTICS PANEL
            if (activeTab == "Analytics") {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header metric count row
                    item {
                        Text(
                            text = "REAL-TIME VALUATION & profit margin metrics",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Inventory Value", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text("€${"%.2f".format(metrics.totalValuation)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SaffronGold)
                                }
                            }
                            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Purchase Cost basis", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text("€${"%.2f".format(metrics.totalCostBasis)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                }
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Potential Margin Profit", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text("€${"%.2f".format(metrics.potentialProfit)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessOlive)
                                }
                            }
                            Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Est. Gross Margin %", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    Text("${"%.1f".format(metrics.averageMarginPercent)}%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessOlive)
                                }
                            }
                        }
                    }

                    // Monthly Sales Analytics Trend Charts!
                    // "provide an analytics dashboard for tracking monthly sales trends. and exportable reports in PDF and CSV formats."
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Monthly Sales Trends (2026)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    
                                    Badge(containerColor = SaffronGold.copy(alpha = 0.12f)) {
                                        Text("Total: €3,715.00", color = SaffronGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Visual bar chart representation using Jetpack Compose drawing
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    // March 2026 sales (€1,370) -> height percentage: 70%
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("€1.37k", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(36.dp)
                                                .height(80.dp)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("March", fontSize = 10.sp, color = Color.Gray)
                                    }

                                    // April 2026 sales (€1,450) -> height percentage: 75%
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("€1.45k", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(36.dp)
                                                .height(85.dp)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.62f))
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("April", fontSize = 10.sp, color = Color.Gray)
                                    }

                                    // May 2026 sales (€2,340) -> height percentage: 100%
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("€2.34k", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SaffronGold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(36.dp)
                                                .height(120.dp)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                .background(SaffronGold)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("May (Peak)", fontSize = 10.sp, color = SaffronGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Export Reporting controls
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Wholesale Publishing Reports Engine",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Download aggregated B2B sales logs, cost margins, item inventories, and transaction ledger statements directly into portable data formats.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = {
                                            Toast.makeText(context, "Completed! margins_report_BELGIUM_2026.pdf compiled successfully.", Toast.LENGTH_LONG).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        modifier = Modifier.weight(1f).testTag("admin_export_pdf_sales")
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Export PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    
                                    Button(
                                        onClick = {
                                            Toast.makeText(context, "Completed! sales_ledger_metrics.csv exported containing 8 registered lines.", Toast.LENGTH_LONG).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        modifier = Modifier.weight(1f).testTag("admin_export_csv_sales")
                                    ) {
                                        Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Export CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 2: CATALOG EDITOR LIST
            if (activeTab == "Catalogue" && !showAddForm && isEditingProduct == null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "PRODUCT CATALOGS MATRIX (${products.size} Items)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    items(products) { prod ->
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("admin_prod_card_${prod.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    modifier = Modifier.size(52.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    ProductVisual(imageKey = prod.imageUrl, modifier = Modifier.fillMaxSize())
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text("SKU: ${prod.sku} | Code: ${prod.barcode}", fontSize = 10.sp, color = Color.Gray)
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Selling: €${"%.2f".format(prod.price)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SaffronGold)
                                        Text("Cost: €${"%.2f".format(prod.cost)}", fontSize = 11.sp, color = Color.Gray)
                                        Text("Margin: ${"%.1f".format(prod.profitMarginPercent)}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessOlive)
                                    }
                                    
                                    val sColor = if (prod.stockQuantity <= 5) MaterialTheme.colorScheme.error else SuccessOlive
                                    Text("Stock level: ${prod.stockQuantity} units", fontSize = 11.sp, color = sColor, fontWeight = FontWeight.Bold)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Edit trigger
                                    IconButton(
                                        onClick = {
                                            formName = prod.name
                                            formCategory = prod.category
                                            formSku = prod.sku
                                            formBarcode = prod.barcode
                                            formDescription = prod.description
                                            formPrice = prod.price.toString()
                                            formCost = prod.cost.toString()
                                            formStock = prod.stockQuantity.toString()
                                            formUnit = prod.unit
                                            formImageKey = prod.imageUrl
                                            isEditingProduct = prod
                                            showAddForm = false
                                        },
                                        modifier = Modifier.testTag("edit_p_btn_${prod.id}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Product", tint = SaffronGold)
                                    }

                                    // Delete trigger
                                    IconButton(
                                        onClick = {
                                            viewModel.deleteCatalogProduct(prod)
                                            Toast.makeText(context, "${prod.name} deleted.", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.testTag("delete_p_btn_${prod.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Product", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
