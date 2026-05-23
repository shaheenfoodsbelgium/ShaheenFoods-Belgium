package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Order
import com.example.data.User
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessOlive
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastOrdersScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val currUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    // Filter orders for logged-in user unless admin (which sees all orders)
    val userOrders = if (currUser?.isAdmin == true) {
        orders
    } else {
        orders.filter { it.userId == currUser?.id }
    }

    // Editable profile parameters
    var profName by remember { mutableStateOf(currUser?.name ?: "") }
    var profPhone by remember { mutableStateOf(currUser?.phone ?: "") }
    var profBusiness by remember { mutableStateOf(currUser?.businessName ?: "") }
    var profVat by remember { mutableStateOf(currUser?.vatNumber ?: "") }
    var profAddress by remember { mutableStateOf(currUser?.address ?: "") }
    var isEditingProfile by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Business Center", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateTo(MainViewModel.Screen.Catalog) },
                        modifier = Modifier.testTag("orders_back_btn")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back to catalog")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECTION 1: Customer Profile Management Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "B2B Partner Profile",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SaffronGold
                            )
                            
                            IconButton(onClick = { isEditingProfile = !isEditingProfile }) {
                                Icon(
                                    imageVector = if (isEditingProfile) Icons.Default.Close else Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = SaffronGold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (isEditingProfile) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = profName,
                                    onValueChange = { profName = it },
                                    label = { Text("Business Representative Name") },
                                    modifier = Modifier.fillMaxWidth().testTag("profile_name_edit"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = profPhone,
                                    onValueChange = { profPhone = it },
                                    label = { Text("Contact Number") },
                                    modifier = Modifier.fillMaxWidth().testTag("profile_phone_edit"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = profBusiness,
                                    onValueChange = { profBusiness = it },
                                    label = { Text("Company Name") },
                                    modifier = Modifier.fillMaxWidth().testTag("profile_business_edit"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = profVat,
                                    onValueChange = { profVat = it },
                                    label = { Text("VAT Belgian ID") },
                                    modifier = Modifier.fillMaxWidth().testTag("profile_vat_edit"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = profAddress,
                                    onValueChange = { profAddress = it },
                                    label = { Text("Delivery Warehouse Address") },
                                    modifier = Modifier.fillMaxWidth().testTag("profile_address_edit")
                                )

                                Button(
                                    onClick = {
                                        val u = currUser
                                        if (u != null) {
                                            coroutineScope.launch {
                                                val updated = u.copy(
                                                    name = profName,
                                                    phone = profPhone,
                                                    businessName = profBusiness,
                                                    vatNumber = profVat,
                                                    address = profAddress
                                                )
                                                viewModel.repository.updateUser(updated)
                                                viewModel.currentUserState.value = updated
                                                isEditingProfile = false
                                                Toast.makeText(context, "Business Profile Saved!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SaffronGold),
                                    modifier = Modifier.fillMaxWidth().testTag("profile_save_btn")
                                ) {
                                    Text("Save Changes", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            // Read-only Profile Details
                            val u = currUser
                            if (u != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProfileInfoRow(label = "Rep Name", value = u.name, icon = Icons.Default.Person)
                                    ProfileInfoRow(label = "Mobile", value = u.phone, icon = Icons.Default.Phone)
                                    ProfileInfoRow(label = "Company", value = u.businessName, icon = Icons.Default.Business)
                                    ProfileInfoRow(label = "VAT Code", value = u.vatNumber, icon = Icons.Default.Label)
                                    ProfileInfoRow(label = "Warehouse", value = u.address, icon = Icons.Default.LocationOn)
                                    
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Badge(
                                        containerColor = SuccessOlive.copy(alpha = 0.1f),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp), tint = SuccessOlive)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Saffron B2B Pricing Active", color = SuccessOlive, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 2: Billing / Past Orders Header
            item {
                Text(
                    text = if (currUser?.isAdmin == true) "GLOBAL WHOLESALE DISPATCH BILLS" else "YOUR PAST ORDER HISTORIES",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // SECTION 3: Orders List Grid
            if (userOrders.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Inbox, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("No past orders logged in this account yet.", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                }
            } else {
                items(userOrders) { order ->
                    PastOrderCard(
                        order = order,
                        isAdmin = currUser?.isAdmin == true,
                        onViewInvoice = { viewModel.viewOrderInvoiceNote(order) },
                        onUpdateStatus = { newStatus ->
                            coroutineScope.launch {
                                viewModel.repository.updateOrderStatus(order.id, newStatus)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "N/A" },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PastOrderCard(
    order: Order,
    isAdmin: Boolean,
    onViewInvoice: () -> Unit,
    onUpdateStatus: (String) -> Unit
) {
    val fmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val dateString = fmt.format(Date(order.orderDate))

    Card(
        modifier = Modifier.fillMaxWidth().testTag("order_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Invoice No. and Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Wholesale Order #${order.id}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
                
                Text(
                    text = "€${"%.2f".format(order.totalAmount)}",
                    fontWeight = FontWeight.ExtraBold,
                    color = SaffronGold,
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            if (isAdmin) {
                Text(
                    text = "Client: ${order.customerBusinessName}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            
            // SHIPPING TIMELINE STATUS TRACKING SCREEN
            // "track their shipping status"
            Text(
                text = "REAL-TIME CARRIER DELIVERY TRACKING:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            ShippingTrackerTimeline(status = order.status)

            Spacer(modifier = Modifier.height(16.dp))

            // Sub-info: payments, etc.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Pay Method: ${order.paymentMethod}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Invoice Status: ${order.paymentStatus}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    }
                }

                // Call billing notes
                Button(
                    onClick = onViewInvoice,
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronGold),
                    modifier = Modifier.testTag("view_invoice_btn_${order.id}")
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Invoices / Notes", style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp))
                }
            }

            // Quick status updates for merchant admin
            if (isAdmin) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Admin Action: Update Shipping Stage", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val stages = listOf("Pending", "Processing", "Shipped", "Delivered")
                    stages.forEach { stage ->
                        val active = order.status == stage
                        OutlinedButton(
                            onClick = { onUpdateStatus(stage) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (active) SaffronGold else Color.Transparent,
                                contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stage, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShippingTrackerTimeline(status: String) {
    val steps = listOf("Pending", "Processing", "Shipped", "Delivered")
    val currentStepIndex = steps.indexOf(status)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, stepName ->
            val isActive = idx <= currentStepIndex
            val stepColor = if (isActive) SaffronGold else Color.LightGray

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(stepColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (idx == currentStepIndex) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stepName,
                    fontSize = 9.sp,
                    fontWeight = if (idx == currentStepIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx == currentStepIndex) SaffronGold else Color.Gray,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
            if (idx < steps.size - 1) {
                val lineColor = if (idx < currentStepIndex) SaffronGold else Color.LightGray
                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .weight(0.5f)
                        .background(lineColor)
                )
            }
        }
    }
}
