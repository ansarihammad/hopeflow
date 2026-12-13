package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import org.alphacode.hopeflow.ui.*

@Composable
fun LandingAndLoginScreen(
    firebaseService: FirebaseService,
    onNavigate: (Screen) -> Unit,
    onLoginSuccess: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var email by remember { mutableStateOf("john@example.com") }
    var password by remember { mutableStateOf("password123") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HopeColors.Background)
    ) {

        // Main Content Area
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Column - Hero Presentation
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(HopeColors.PrimaryLight)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Donate • Support • Create Change",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HopeColors.Primary
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Together for\na Brighter\nTomorrow",
                        fontSize = 54.sp,
                        lineHeight = 60.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = HopeColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "HOPE FLOW connects generous people with trusted NGOs to make donating items simple, safe and impactful.",
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = HopeColors.TextSecondary
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    // 3 Feature Highlights
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        FeatureBadge(icon = "❤️", title = "Donate Items")
                        FeatureBadge(icon = "🤝", title = "Support NGOs")
                        FeatureBadge(icon = "🌱", title = "Create Change")
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Demo Quick-Fill Buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = {
                                email = "john@example.com"
                                password = "password123"
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Fill Donor Demo", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                email = "contact@helpinghands.org"
                                password = "password123"
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Fill NGO Demo", fontSize = 12.sp)
                        }
                    }
                }

                // Right Column - Login Card
                HopeCard(
                    modifier = Modifier.weight(0.9f),
                    padding = 36.dp
                ) {
                    Text(
                        text = "Login",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = HopeColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Welcome back! Please login to your account.",
                        fontSize = 14.sp,
                        color = HopeColors.TextMuted
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            color = HopeColors.Danger,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    HopeTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email",
                        placeholder = "Enter your email address",
                        leadingIcon = HopeIcons.Mail
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    HopeTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = "Password",
                        placeholder = "Enter your password",
                        leadingIcon = HopeIcons.Lock,
                        isPassword = true
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = "Forgot Password?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HopeColors.Primary,
                            modifier = Modifier.clickable { onNavigate(Screen.FORGOT_PASSWORD) }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    HopeButton(
                        text = if (isLoading) "Signing in with Firebase..." else "Login",
                        enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                        onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                errorMessage = null
                                val result = firebaseService.signIn(email, password)
                                isLoading = false
                                if (result.isSuccess) {
                                    val user = result.getOrNull()
                                    if (user?.userType == "NGO") {
                                        onNavigate(Screen.NGO_DASHBOARD)
                                    } else {
                                        onNavigate(Screen.DONOR_HOME)
                                    }
                                } else {
                                    errorMessage = "Login failed. Please check your credentials."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Divider(modifier = Modifier.weight(1f), color = HopeColors.Border)
                        Text(
                            text = "OR",
                            fontSize = 12.sp,
                            color = HopeColors.TextMuted,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Divider(modifier = Modifier.weight(1f), color = HopeColors.Border)
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Google Sign-In Button
                    OutlinedButton(
                        onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                val result = firebaseService.signIn("john@example.com", "google_pass")
                                isLoading = false
                                if (result.isSuccess) onNavigate(Screen.DONOR_HOME)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HopeColors.Border)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🌐", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Continue with Google",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = HopeColors.TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "New to Hope? ",
                            fontSize = 14.sp,
                            color = HopeColors.TextSecondary
                        )
                        Text(
                            text = "Register",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = HopeColors.Primary,
                            modifier = Modifier.clickable { onNavigate(Screen.DONOR_REGISTER) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureBadge(icon: String, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, HopeColors.Border, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(HopeColors.PrimaryLight),
            contentAlignment = Alignment.Center
        ) {
            Text(text = icon, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = HopeColors.TextPrimary
        )
    }
}
