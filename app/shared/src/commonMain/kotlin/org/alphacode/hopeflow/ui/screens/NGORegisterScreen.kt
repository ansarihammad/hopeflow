package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.alphacode.hopeflow.data.FirebaseService
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*

@Composable
fun NGORegisterScreen(
    firebaseService: FirebaseService,
    onNavigate: (Screen) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var ngoName by remember { mutableStateOf("Helping Hands Foundation") }
    var regNumber by remember { mutableStateOf("HHF2024IN0896") }
    var email by remember { mutableStateOf("contact@helpinghands.org") }
    var phone by remember { mutableStateOf("+91 98765 43210") }
    var password by remember { mutableStateOf("password123") }
    var orgType by remember { mutableStateOf("Education, Food, Shelter") }
    var address by remember { mutableStateOf("123, 4th Cross, MG Road") }
    var state by remember { mutableStateOf("Karnataka") }
    var city by remember { mutableStateOf("Bangalore") }
    var description by remember { mutableStateOf("Dedicated to supporting underprivileged communities through essential item donations and educational welfare.") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HopeColors.Background)
    ) {
        HopeTopNav(onNavigate = onNavigate, currentScreen = Screen.NGO_REGISTER)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1200.dp)
                    .padding(horizontal = 48.dp, vertical = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(64.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left Presentation
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.Top
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(HopeColors.PrimaryLight)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Join Our Community",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HopeColors.Primary
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Register Your\nNGO with\nHOPE FLOW",
                        fontSize = 50.sp,
                        lineHeight = 56.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = HopeColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Be a part of a supportive community working towards a better tomorrow. Register your NGO and start receiving donations, support and making a bigger impact.",
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = HopeColors.TextSecondary
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    FeatureItem("🤝", "Get More Support", "Receive donations and resources from generous individuals and organizations.")
                    Spacer(modifier = Modifier.height(20.dp))
                    FeatureItem("📋", "Manage Your Needs", "Post your requirements and track donation requests easily.")
                    Spacer(modifier = Modifier.height(20.dp))
                    FeatureItem("📈", "Create Greater Impact", "Help your community grow and create lasting change.")
                }

                // Right Registration Form
                HopeCard(
                    modifier = Modifier.weight(1.2f),
                    padding = 36.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "NGO Registration",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = HopeColors.TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Donor? ", fontSize = 12.sp, color = HopeColors.TextMuted)
                            Text(
                                text = "Register as Donor",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.Primary,
                                modifier = Modifier.clickable { onNavigate(Screen.DONOR_REGISTER) }
                            )
                        }
                    }

                    Text(
                        text = "Create your NGO account and start making a difference.",
                        fontSize = 13.sp,
                        color = HopeColors.TextMuted,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    // Logo Uploader
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(HopeColors.Primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏛️", fontSize = 28.sp)
                        }
                    }
                    Text(
                        text = "Upload NGO Logo (Optional)",
                        fontSize = 12.sp,
                        color = HopeColors.TextMuted,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 6.dp, bottom = 18.dp)
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            color = HopeColors.Danger,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HopeTextField(
                            value = ngoName,
                            onValueChange = { ngoName = it },
                            label = "NGO Name",
                            placeholder = "Helping Hands Foundation",
                            modifier = Modifier.weight(1f)
                        )
                        HopeTextField(
                            value = regNumber,
                            onValueChange = { regNumber = it },
                            label = "Registration Number",
                            placeholder = "HHF2024IN0896",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HopeTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = "Email Address",
                            placeholder = "contact@ngo.org",
                            modifier = Modifier.weight(1f)
                        )
                        HopeTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = "Phone Number",
                            placeholder = "+91 98765 43210",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HopeTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Password",
                            placeholder = "Create password",
                            isPassword = true,
                            modifier = Modifier.weight(1f)
                        )
                        HopeTextField(
                            value = orgType,
                            onValueChange = { orgType = it },
                            label = "Organization Type",
                            placeholder = "Education, Health, Food",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    HopeTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = "Address",
                        placeholder = "Office / Headquarters Address"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HopeTextField(
                            value = state,
                            onValueChange = { state = it },
                            label = "Select State",
                            placeholder = "Karnataka",
                            modifier = Modifier.weight(1f)
                        )
                        HopeTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = "Select City",
                            placeholder = "Bangalore",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    HopeTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Brief Description",
                        placeholder = "Explain what your organization does...",
                        singleLine = false,
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    HopeButton(
                        text = if (isLoading) "Registering NGO with Firebase..." else "Register",
                        enabled = !isLoading && ngoName.isNotBlank() && email.isNotBlank(),
                        onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                errorMessage = null
                                val newNgoUser = User(
                                    userType = "NGO",
                                    name = ngoName,
                                    email = email,
                                    phone = phone,
                                    registrationNumber = regNumber,
                                    organizationType = orgType,
                                    address = address,
                                    state = state,
                                    city = city,
                                    description = description
                                )
                                val res = firebaseService.signUp(email, password, newNgoUser)
                                isLoading = false
                                if (res.isSuccess) {
                                    onNavigate(Screen.NGO_DASHBOARD)
                                } else {
                                    errorMessage = "Registration failed. Please check inputs."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "By registering, you agree to our Terms & Conditions and Privacy Policy.",
                        fontSize = 11.sp,
                        color = HopeColors.TextMuted,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}
