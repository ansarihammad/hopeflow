package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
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
import org.alphacode.hopeflow.data.FirebaseService
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*

@Composable
fun DonorProfileScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    var name by remember { mutableStateOf(user?.name ?: "John Doe") }
    var email by remember { mutableStateOf(user?.email ?: "john@example.com") }
    var phone by remember { mutableStateOf(user?.phone ?: "+91 98765 43210") }
    var dob by remember { mutableStateOf(user?.dateOfBirth ?: "15/06/2001") }
    var address by remember { mutableStateOf(user?.address ?: "123, 4th Cross, MG Road, Bangalore - 560001") }
    var about by remember { mutableStateOf(user?.description ?: "I am passionate about helping communities and contribute through donations to support those in need.") }

    var prefClothing by remember { mutableStateOf(true) }
    var prefFood by remember { mutableStateOf(true) }
    var prefBooks by remember { mutableStateOf(true) }
    var prefMedical by remember { mutableStateOf(false) }

    var isSaved by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxSize().background(HopeColors.Background)) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.DONOR_PROFILE,
            onNavigate = onNavigate,
            onLogout = onLogout
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(32.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Update Profile",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = HopeColors.TextPrimary
                )
                Text(
                    text = "Keep your information up to date and be a part of a better tomorrow.",
                    fontSize = 14.sp,
                    color = HopeColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (isSaved) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(HopeColors.SuccessLight)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "✓ Profile details updated and synced with Firebase!",
                            color = HopeColors.Success,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left Editor Column
                    Column(modifier = Modifier.weight(1.3f)) {
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Text(
                                text = "Personal Information",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.TextPrimary
                            )
                            Text(
                                text = "Update your basic information and profile details.",
                                fontSize = 12.sp,
                                color = HopeColors.TextMuted
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = "Full Name",
                                    modifier = Modifier.weight(1f)
                                )
                                HopeTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = "Email Address",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = "Phone Number",
                                    modifier = Modifier.weight(1f)
                                )
                                HopeTextField(
                                    value = dob,
                                    onValueChange = { dob = it },
                                    label = "Date of Birth",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            HopeTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = "Address",
                                singleLine = false,
                                minLines = 2
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            HopeTextField(
                                value = about,
                                onValueChange = { about = it },
                                label = "About",
                                singleLine = false,
                                minLines = 3
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Preferences & Notifications
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Text(
                                text = "Preferred Donation Categories",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = prefClothing, onCheckedChange = { prefClothing = it })
                                    Text("Clothing", fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = prefFood, onCheckedChange = { prefFood = it })
                                    Text("Food", fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = prefBooks, onCheckedChange = { prefBooks = it })
                                    Text("Books", fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = prefMedical, onCheckedChange = { prefMedical = it })
                                    Text("Medical", fontSize = 13.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        HopeButton(
                            text = "Save Changes",
                            onClick = {
                                val updated = (user ?: User()).copy(
                                    name = name,
                                    email = email,
                                    phone = phone,
                                    dateOfBirth = dob,
                                    address = address,
                                    description = about
                                )
                                firebaseService.updateUser(updated)
                                isSaved = true
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )
                    }

                    // Right Live Profile Preview
                    Column(modifier = Modifier.weight(0.7f)) {
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Text(
                                text = "Profile Preview",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.TextMuted
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(HopeColors.PrimaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (name.firstOrNull() ?: 'U').toString().uppercase(),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HopeColors.Primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.TextPrimary,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Text(
                                text = email,
                                fontSize = 13.sp,
                                color = HopeColors.TextMuted,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(18.dp))
                            Divider(color = HopeColors.BorderLight)
                            Spacer(modifier = Modifier.height(14.dp))

                            Text("📞 $phone", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("📍 $address", fontSize = 13.sp, color = HopeColors.TextSecondary)

                            Spacer(modifier = Modifier.height(18.dp))

                            Text("Interested in Donating", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (prefClothing) TagBadge("Clothing")
                                if (prefFood) TagBadge("Food")
                                if (prefBooks) TagBadge("Books")
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text("About", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = about,
                                fontSize = 12.sp,
                                color = HopeColors.TextSecondary,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TagBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(HopeColors.PrimaryLight)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, fontSize = 11.sp, color = HopeColors.Primary, fontWeight = FontWeight.SemiBold)
    }
}
