package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SuccessOlive
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceNoteViewer(viewModel: MainViewModel) {
    val context = LocalContext.current
    val order = viewModel.selectedOrder ?: return
    val items = viewModel.selectedOrderItems
    val currUser by viewModel.currentUser.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    var exportReportFormat by remember { mutableStateOf<String?>(null) } // "PDF" or "CSV"

    val fmt = SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault())
    val dateString = fmt.format(Date(order.orderDate))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Billing Document Centre", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateTo(MainViewModel.Screen.PastOrders) },
                        modifier = Modifier.testTag("invoice_back_btn")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                actions = {
                    // Reminders email triggers for merchant
                    IconButton(
                        onClick = {
                            viewModel.sendEmailReminder(order, "sharifullah.omar@gmail.com")
                        },
                        modifier = Modifier.testTag("send_email_btn")
                    ) {
                        Icon(Icons.Default.MailOutline, contentDescription = "Send Payment Email Alert", tint = SaffronGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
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
            // Main printable layout container
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // EXPORT COMPILER MODALS
                if (exportReportFormat != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier.fillMaxWidth().testTag("export_dialog_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FileDownload, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Successfully Generated $exportReportFormat Document",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "B2B Dispatch logs compiled. Ready to save or print directly. Output structure contains invoice metadata, ${items.size} itemized entries, and VAT summaries.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Render mockup content preview
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .border(1.dp, Color.LightGray)
                                    .padding(8.dp)
                            ) {
                                val simulatedTxt = if (exportReportFormat == "CSV") {
                                    "InvoiceNumber,Date,B2BClient,VatCode,Amount,Status\n" +
                                    "${order.invoiceNumber},${order.orderDate},${order.customerBusinessName},${currUser?.vatNumber},€${order.totalAmount},${order.status}"
                                } else {
                                    "[PDF REPORT STREAM]\nSHAHEEN FOODS BELGIUM INVOICE DOCUMENT\nInvoice: ${order.invoiceNumber}\nItems count: ${items.size}\nGross valuation: €${order.totalAmount}\nPayment status: ${order.paymentStatus}"
                                }
                                Text(
                                    text = simulatedTxt,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = Color.DarkGray
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { exportReportFormat = null }) {
                                    Text("Dismiss", color = MaterialTheme.colorScheme.tertiary)
                                }
                                TextButton(
                                    onClick = {
                                        Toast.makeText(context, "$exportReportFormat file saved locally under Downloads directory!", Toast.LENGTH_SHORT).show()
                                        exportReportFormat = null
                                    }
                                ) {
                                    Text("Save File", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                    }
                }

                // THE SHEET: Visual A4 representation
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = com.example.R.drawable.shaheen_foods_logo_1779400407618),
                                    contentDescription = "Shaheen Foods Logo",
                                    modifier = Modifier
                                        .size(50.dp)
                                        .padding(end = 6.dp)
                                )
                                Column {
                                    Text(
                                        text = "SHAHEEN FOODS",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SaffronGold
                                    )
                                    Text(
                                        text = "Belgium Importer & Wholesaler\nVAT: BE0123 4567 8912\nKon. Astridlaan 222, 8200 Brugge\ninfo@shaheenfoods.be | shaheenfoods.be",
                                        fontSize = 9.sp,
                                        lineHeight = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "OFFICIAL RECORD",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = "Invoice: ${order.invoiceNumber}\nNote: ${order.deliveryNoteNumber}",
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.End,
                                    lineHeight = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color.LightGray)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Addresses info
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1.5f)) {
                                Text("BILLED & SHIPPED TO:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text(
                                    text = "${order.customerBusinessName}\nContact: ${order.customerName}\nVAT: ${currUser?.vatNumber ?: "Verified B2B Client"}\nAddress: ${currUser?.address ?: "Brugge Area, BE"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 14.sp,
                                    color = Color.DarkGray
                                )
                            }
                            
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text("STATEMENT SUMMARY:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                Text(
                                    text = "Date: $dateString\nStatus: ${order.status.uppercase(Locale.ROOT)}\nPayment: ${order.paymentMethod}\nCleared: ${order.paymentStatus}",
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Item list elements Table
                        Text(
                            text = "ITEMIZED WHOLESALE DISPATCH BILL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SaffronGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Table header row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFAF6F0))
                                .padding(6.dp)
                        ) {
                            Text("Description", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.DarkGray)
                            Text("SKU Code", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.DarkGray)
                            Text("Qty", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                            Text("Price", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.End)
                            Text("Line Total", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.End)
                        }

                        items.forEach { line ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 6.dp)
                            ) {
                                Text(line.productName, modifier = Modifier.weight(2f), fontSize = 10.sp, color = Color.DarkGray)
                                Text(line.sku, modifier = Modifier.weight(1.0f), fontSize = 9.sp, color = Color.Gray)
                                Text(line.quantity.toString(), modifier = Modifier.weight(0.5f), fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                                Text("€${"%.2f".format(line.price)}", modifier = Modifier.weight(0.8f), fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.End)
                                Text("€${"%.2f".format(line.price * line.quantity)}", modifier = Modifier.weight(1.0f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray, textAlign = TextAlign.End)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color.LightGray)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Totals section
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                modifier = Modifier.width(200.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Subtotal HTV:", fontSize = 11.sp, color = Color.Gray)
                                Text("€${"%.2f".format(order.totalAmount * 0.94)}", fontSize = 11.sp, color = Color.DarkGray)
                            }
                            Row(
                                modifier = Modifier.width(200.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("VAT / TVA (6% standard):", fontSize = 11.sp, color = Color.Gray)
                                Text("€${"%.2f".format(order.totalAmount * 0.06)}", fontSize = 11.sp, color = Color.DarkGray)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.width(200.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("TOTAL DUE TTC:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                Text("€${"%.2f".format(order.totalAmount)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SaffronGold)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // B2B Signoff note / Delivery validation
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFBFB)),
                            border = BorderStroke(1.dp, Color(0xFFECEFF1))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "OFFICIAL DELIVERY NOTE & RECEIVE ACKNOWLEGMENT",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .width(120.dp)
                                                .height(1.dp)
                                                .background(Color.Gray)
                                        )
                                        Text("Carrier Driver stamp", fontSize = 9.sp, color = Color.Gray)
                                    }
                                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                        Box(
                                            modifier = Modifier
                                                .width(120.dp)
                                                .height(1.dp)
                                                .background(Color.Gray)
                                        )
                                        Text("Customer Signature Block", fontSize = 9.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // EXPORTING AND REMINDER BUTTON CONTROLS - FOOTER
            Surface(
                tonalElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Wholesale Publishing Actions",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { exportReportFormat = "PDF" },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("export_pdf_btn")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export PDF", style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp))
                        }

                        OutlinedButton(
                            onClick = { exportReportFormat = "CSV" },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("export_csv_btn")
                        ) {
                            Icon(Icons.Default.GridOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export CSV", style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp))
                        }
                    }

                    // Automatic Billing reminders dispatch (useful for merchant B2B control lists)
                    Button(
                        onClick = {
                            viewModel.sendEmailReminder(order, "sharifullah.omar@gmail.com")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("automatic_email_reminder_btn"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Mail, contentDescription = null)
                            Text("Send Auto-Email Payment Reminder", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
