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
fun DonorRegisterScreen(
    firebaseService: FirebaseService,
    onNavigate: (Screen) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var fullName by remember { mutableStateOf("John Doe") }
    var phone by remember { mutableStateOf("+91 98765 43210") }
    var email by remember { mutableStateOf("john@example.com") }
    var password by remember { mutableStateOf("password123") }
    var dob by remember { mutableStateOf("15/06/2001") }
    var gender by remember { mutableStateOf("Male") }
    var address by remember { mutableStateOf("123, 4th Cross, MG Road, Bangalore - 560001") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HopeColors.Background)
    ) {
        HopeTopNav(onNavigate = onNavigate, currentScreen = Screen.DONOR_REGISTER)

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
                // Left Column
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
                        text = "Create Your\nAccount\nMake a Difference",
                        fontSize = 50.sp,
                        lineHeight = 56.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = HopeColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Join HOPE FLOW as a donor and be part of a kindness-driven community. Donate items, support NGOs and create a brighter tomorrow.",
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = HopeColors.TextSecondary
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    FeatureItem("🎁", "Easy to Donate", "Find NGOs and donate items quickly")
                    Spacer(modifier = Modifier.height(20.dp))
                    FeatureItem("📊", "Track Your Impact", "See your donations make a real difference")
                    Spacer(modifier = Modifier.height(20.dp))
                    FeatureItem("🤝", "Be Part of a Community", "Support trusted NGOs and local causes")
                }

                // Right Column - Registration Form
                HopeCard(
                    modifier = Modifier.weight(1.1f),
                    padding = 36.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "User Registration",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = HopeColors.TextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("An NGO? ", fontSize = 12.sp, color = HopeColors.TextMuted)
                            Text(
                                text = "Register as NGO",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.Primary,
                                modifier = Modifier.clickable { onNavigate(Screen.NGO_REGISTER) }
                            )
                        }
                    }

                    Text(
                        text = "Create your account and start making a difference.",
                        fontSize = 13.sp,
                        color = HopeColors.TextMuted,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    // Avatar placeholder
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
                            Text("📷", fontSize = 28.sp)
                        }
                    }
                    Text(
                        text = "Upload Profile Photo",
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

                    HopeTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = "Full Name",
                        placeholder = "e.g. John Doe"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    HopeTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Phone Number",
                        placeholder = "+91 98765 43210"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    HopeTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email",
                        placeholder = "john@example.com"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    HopeTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        placeholder = "Create a password",
                        isPassword = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HopeTextField(
                            value = dob,
                            onValueChange = { dob = it },
                            label = "Date of Birth",
                            placeholder = "DD/MM/YYYY",
                            modifier = Modifier.weight(1f)
                        )
                        HopeTextField(
                            value = gender,
                            onValueChange = { gender = it },
                            label = "Gender",
                            placeholder = "Male / Female / Other",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    HopeTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = "Address",
                        placeholder = "Enter your residential address",
                        singleLine = false,
                        minLines = 2,
                        maxLines =4
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    HopeButton(
                        text = if (isLoading) "Registering with Firebase..." else "Register",
                        enabled = !isLoading && fullName.isNotBlank() && email.isNotBlank(),
                        onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                errorMessage = null
                                val newUser = User(
                                    userType = "DONOR",
                                    name = fullName,
                                    email = email,
                                    phone = phone,
                                    gender = gender,
                                    dateOfBirth = dob,
                                    address = address
                                )
                                val res = firebaseService.signUp(email, password, newUser)
                                isLoading = false
                                if (res.isSuccess) {
                                    onNavigate(Screen.DONOR_HOME)
                                } else {
                                    errorMessage = "Registration failed. Please check inputs."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("Already have an account? ", fontSize = 13.sp, color = HopeColors.TextSecondary)
                        Text(
                            text = "Sign In",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = HopeColors.Primary,
                            modifier = Modifier.clickable { onNavigate(Screen.LANDING_LOGIN) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureItem(icon: String, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(text = icon, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = HopeColors.TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = HopeColors.TextSecondary
            )
        }
    }
}
