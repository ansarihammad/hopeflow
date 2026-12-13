package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun ForgotPasswordScreen(
    firebaseService: FirebaseService,
    onNavigate: (Screen) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var successMsg by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HopeColors.Background)
    ) {
        HopeTopNav(onNavigate = onNavigate, currentScreen = Screen.FORGOT_PASSWORD)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1100.dp)
                    .padding(48.dp),
                horizontalArrangement = Arrangement.spacedBy(64.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Forgot\nPassword?",
                        fontSize = 54.sp,
                        lineHeight = 60.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = HopeColors.Primary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "No worries! Enter your registered email address and we'll send you a link to reset your password.",
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = HopeColors.TextSecondary
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(HopeColors.PrimaryLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✉️ 🔒", fontSize = 54.sp)
                    }
                }

                // Right Column - Reset Form
                HopeCard(
                    modifier = Modifier.weight(1f),
                    padding = 36.dp
                ) {
                    Text(
                        text = "Reset Your Password",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = HopeColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Enter your registered email address and we'll send you a password reset link.",
                        fontSize = 14.sp,
                        color = HopeColors.TextMuted
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    if (successMsg != null) {
                        Text(
                            text = successMsg ?: "",
                            color = HopeColors.Success,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 14.dp)
                        )
                    }

                    if (errorMsg != null) {
                        Text(
                            text = errorMsg ?: "",
                            color = HopeColors.Danger,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 14.dp)
                        )
                    }

                    HopeTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email Address",
                        placeholder = "Enter your registered email address",
                        leadingIcon = HopeIcons.Mail
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    HopeButton(
                        text = if (isLoading) "Sending Firebase Reset Link..." else "Send Reset Link",
                        enabled = !isLoading && email.isNotBlank(),
                        onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                errorMsg = null
                                val res = firebaseService.sendPasswordReset(email)
                                isLoading = false
                                if (res.isSuccess) {
                                    successMsg = "Password reset instructions sent to $email! Please check your inbox."
                                } else {
                                    errorMsg = "Unable to send reset link. Please check your email."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedButton(
                        onClick = { onNavigate(Screen.LANDING_LOGIN) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, HopeColors.Border)
                    ) {
                        Text("Back to Login", color = HopeColors.Primary, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Need Help Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(HopeColors.Background)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("❓", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Need Help?", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                "If you don't receive the email, check your spam folder or contact support.",
                                fontSize = 12.sp,
                                color = HopeColors.TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
