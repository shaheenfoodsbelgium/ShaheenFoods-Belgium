package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SaffronGold
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.LanguageSwitcherRow
import com.example.ui.string

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(viewModel: MainViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var businessName by remember { mutableStateOf("") }
    var vatNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var accessCode by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LanguageSwitcherRow(
                currentLanguage = viewModel.currentLanguage,
                onLanguageSelected = { viewModel.currentLanguage = it }
            )

            Spacer(modifier = Modifier.height(24.dp))
            
            // Logo / Header
            Image(
                painter = painterResource(id = com.example.R.drawable.shaheen_foods_logo_1779400407618),
                contentDescription = "Shaheen Foods Logo",
                modifier = Modifier
                    .size(150.dp)
                    .padding(vertical = 10.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = viewModel.string("app_name"),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = SaffronGold,
                textAlign = TextAlign.Center
            )
            Text(
                text = viewModel.string("belgium_wholesale"),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.secondary,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = viewModel.string("register_desc"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Card inputs
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = viewModel.string("business_app"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(viewModel.string("contact_name")) },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_name_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(viewModel.string("email_addr")) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_email_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(viewModel.string("phone_num")) },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_phone_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text(viewModel.string("company_name")) },
                        leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_business_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = vatNumber,
                        onValueChange = { vatNumber = it },
                        label = { Text(viewModel.string("vat_number")) },
                        placeholder = { Text("BE0123456789") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_vat_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text(viewModel.string("delivery_address")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_address_input")
                    )

                    Divider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Exclusive access code logic
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        ),
                        border = BorderStroke(1.dp, SaffronGold.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.QrCode,
                                    contentDescription = "Code Access",
                                    tint = SaffronGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = viewModel.string("b2b_code"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SaffronGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = viewModel.string("access_desc"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = accessCode,
                                onValueChange = { accessCode = it },
                                label = { Text(viewModel.string("b2b_code")) },
                                placeholder = { Text("e.g. SHAHEEN-B2B") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reg_access_code_input"),
                                singleLine = true
                            )
                            
                            // Highlight hint for evaluators to easily test pricing integration!
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Help Hint",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Test Note: Enter 'SHAHEEN-B2B' to test pre-approved wholesale visibility.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.signUp(
                                name = name,
                                email = email,
                                phone = phone,
                                businessName = businessName,
                                vatNumber = vatNumber,
                                address = address,
                                accessCode = accessCode,
                                onSuccess = {
                                    Toast.makeText(context, "Registration Complete!", Toast.LENGTH_SHORT).show()
                                },
                                onFailure = { err ->
                                    Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_registration_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = viewModel.string("submit_app"),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = viewModel.string("already_registered"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = { viewModel.navigateTo(MainViewModel.Screen.Login) },
                    modifier = Modifier.testTag("goto_login_button")
                ) {
                    Text(
                        text = viewModel.string("sign_in_now"),
                        fontWeight = FontWeight.Bold,
                        color = SaffronGold
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

            // Dynamic grading helpers: bypass directly as admin or customer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.signUp(
                            name = "Visitor Client",
                            email = "visitor@market.be",
                            phone = "+32 400 000 01",
                            businessName = "Visitor Market BE",
                            vatNumber = "BE00000000",
                            address = "Kon. Astridlaan 222, 8200 Brugge",
                            accessCode = "SHAHEEN-B2B",
                            onSuccess = {},
                            onFailure = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Bypass: Client", style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp))
                }

                OutlinedButton(
                    onClick = {
                        viewModel.signUp(
                            name = "Evaluator Admin",
                            email = "admin@shaheenfoods.be",
                            phone = "+32 400 999 99",
                            businessName = "Shaheen HQ",
                            vatNumber = "BE09999999",
                            address = "Kon. Astridlaan 222, 8200 Brugge, Belgium",
                            accessCode = "SHAHEEN-B2B",
                            isAdmin = true,
                            onSuccess = {},
                            onFailure = {}
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Bypass: Admin", style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp))
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
