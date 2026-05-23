package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ProductVisual
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessOlive
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.LanguageSwitcherRow
import com.example.ui.string

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsStateWithLifecycle()
    val currUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var customCodeInput by remember { mutableStateOf("") }
    var scanBarcodeDrawerOpen by remember { mutableStateOf(false) }
    var barcodeSearchText by remember { mutableStateOf("") }

    // Filtered Products List
    val filteredProducts = products.filter {
        (viewModel.selectedCategory == "All" || it.category == viewModel.selectedCategory) &&
        (it.name.contains(viewModel.searchQuery, ignoreCase = true) ||
         it.sku.contains(viewModel.searchQuery, ignoreCase = true) ||
         it.barcode.contains(viewModel.searchQuery, ignoreCase = true))
    }

    val categories = listOf("All", "Basmati Rice", "Spices & Herbs", "Premium Dates", "Grains & Pulses", "Vegetable Oils")

    Scaffold(
        topBar = {
            MediumTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.shaheen_foods_logo_1779400407618),
                            contentDescription = "Shaheen Foods Logo",
                            modifier = Modifier
                                .size(42.dp)
                                .padding(end = 6.dp)
                        )
                        Column {
                            Text(
                                text = "Shaheen Foods Belgium",
                                fontWeight = FontWeight.Bold,
                                color = SaffronGold,
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (currUser != null) {
                                Text(
                                    text = "B2B Area: ${currUser?.businessName ?: "Guest"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Quick barcode scan button
                    IconButton(
                        onClick = { scanBarcodeDrawerOpen = !scanBarcodeDrawerOpen },
                        modifier = Modifier.testTag("scan_trigger_button")
                    ) {
                        BadgedBox(badge = {}) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Simulate Barcode Scan",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Cart Icon
                    IconButton(
                        onClick = { viewModel.navigateTo(MainViewModel.Screen.Cart) },
                        modifier = Modifier.testTag("catalog_cart_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (viewModel.cartItems.isNotEmpty()) {
                                    Badge(containerColor = MaterialTheme.colorScheme.tertiary) {
                                        Text(viewModel.cartItems.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "View Basket")
                        }
                    }

                    // Settings / Profile / Navigation toggle
                    IconButton(
                        onClick = { viewModel.navigateTo(MainViewModel.Screen.PastOrders) },
                        modifier = Modifier.testTag("orders_nav_button")
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = "Past Orders")
                    }

                    if (currUser?.isAdmin == true) {
                        IconButton(
                            onClick = { viewModel.navigateTo(MainViewModel.Screen.AdminDashboard) },
                            modifier = Modifier.testTag("admin_panel_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Dashboard", tint = MaterialTheme.colorScheme.tertiary)
                        }
                    }

                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sign Out", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Simulated Barcode Scanner Bar
            AnimatedVisibility(visible = scanBarcodeDrawerOpen) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "📷 SIMULATED ACTIVE BARCODE SCANNER",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "To simulate pointing the phone's laser camera at an item, enter any product SKU, name or barcode below. (Example Gold Basmati Sella Barcode is '5400012345672')",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = barcodeSearchText,
                                onValueChange = { barcodeSearchText = it },
                                label = { Text("Code Bar / SKU String") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("barcode_scanner_field")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    viewModel.handleBarcodeScannerSubmit(
                                        code = barcodeSearchText,
                                        onFound = { prod ->
                                            Toast.makeText(context, "${prod.name} Scanned Successfully!", Toast.LENGTH_SHORT).show()
                                            viewModel.navigateTo(MainViewModel.Screen.ProductDetail)
                                            scanBarcodeDrawerOpen = false
                                        },
                                        onNotFound = {
                                            Toast.makeText(context, "Barcode '$barcodeSearchText' not found in system catalog.", Toast.LENGTH_LONG).show()
                                        }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold),
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .testTag("barcode_scanning_submit_btn")
                            ) {
                                Text("Scan")
                            }
                        }
                    }
                }
            }

            // Low Stock Notification Alerts for B2B Client / Owner
            if (viewModel.lowStockAlerts.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Low Stock Alert",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LOW-STOCK ALERT: ${viewModel.lowStockAlerts.joinToString { it.productName }}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Critical stock triggers! Click admin dashboard below or contact support to replenish wholesale quantities.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Central search query and category filtering
            LanguageSwitcherRow(
                currentLanguage = viewModel.currentLanguage,
                onLanguageSelected = { viewModel.currentLanguage = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = viewModel.searchQuery,
                    onValueChange = { viewModel.searchQuery = it },
                    placeholder = { Text(viewModel.string("search_products")) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("catalog_search_box")
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                if (viewModel.searchQuery.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = { viewModel.searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            }

            // Horizontal categories navigation tabs
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val selected = viewModel.selectedCategory == cat
                    Card(
                        modifier = Modifier
                            .clickable { viewModel.selectedCategory = cat }
                            .testTag("cat_tab_$cat"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) SaffronGold else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = cat,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // MAIN AREA: Catalog listings
            if (currUser?.hasPriceAccess == false) {
                // LOCK MODAL SCREEN FOR PRICES
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.3f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockOpen,
                                contentDescription = "Locked Price Access",
                                tint = SaffronGold,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = viewModel.string("price_unlocked"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = SaffronGold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = viewModel.string("enter_code"),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            OutlinedTextField(
                                value = customCodeInput,
                                onValueChange = { customCodeInput = it },
                                label = { Text(viewModel.string("b2b_code")) },
                                placeholder = { Text("e.g. SHAHEEN-B2B") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("verification_lock_input")
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    viewModel.unlockPriceAccess(
                                        code = customCodeInput,
                                        onSuccess = {
                                            Toast.makeText(context, viewModel.string("price_unlocked"), Toast.LENGTH_SHORT).show()
                                        },
                                        onFailure = {
                                            Toast.makeText(context, "Invalid Access Code", Toast.LENGTH_LONG).show()
                                        }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SaffronGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_catalog_code_btn")
                            ) {
                                Text(viewModel.string("unlock_prices"))
                            }
                        }
                    }
                }
            } else {
                // FULL UNLOCKED CATALOG LIST
                if (filteredProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No B2B items found matching constraints.", color = Color.Gray)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredProducts) { product ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectedProduct = product
                                        viewModel.navigateTo(MainViewModel.Screen.ProductDetail)
                                    }
                                    .testTag("product_card_${product.id}"),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column {
                                    // Custom product rendering Canvas
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                    ) {
                                        ProductVisual(
                                            imageKey = product.imageUrl,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        
                                        // Low stock pill
                                        if (product.stockQuantity <= 5) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(6.dp)
                                                    .background(MaterialTheme.colorScheme.error, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    .align(Alignment.TopStart)
                                            ) {
                                                Text(
                                                    text = "STOCKS CORNER: ${product.stockQuantity}",
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        
                                        // Category label
                                        Box(
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.82f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                                .align(Alignment.BottomEnd)
                                        ) {
                                            Text(
                                                text = product.unit,
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(
                                            text = product.name,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "SKU: ${product.sku}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "€${"%.2f".format(product.price)}",
                                                fontWeight = FontWeight.Bold,
                                                color = SaffronGold,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            
                                            Icon(
                                                imageVector = Icons.Default.AddShoppingCart,
                                                contentDescription = "Buy",
                                                tint = SaffronGold,
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clickable {
                                                        viewModel.addToCart(product, 1)
                                                        Toast.makeText(context, "${product.name} added to cart!", Toast.LENGTH_SHORT).show()
                                                    }
                                                    .testTag("add_fast_cart_${product.id}")
                                            )
                                        }
                                        
                                        // Stock Quantity display
                                        Spacer(modifier = Modifier.height(4.dp))
                                        val stockColor = if (product.stockQuantity <= 5) MaterialTheme.colorScheme.error else SuccessOlive
                                        Text(
                                            text = "Stock: ${product.stockQuantity} available",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = stockColor,
                                            fontWeight = FontWeight.Bold
                                        )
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
