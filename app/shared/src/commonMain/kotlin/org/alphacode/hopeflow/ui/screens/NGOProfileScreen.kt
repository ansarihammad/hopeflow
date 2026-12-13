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
fun NGOProfileScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    var orgName by remember { mutableStateOf(user?.name ?: "Helping Hands Foundation") }
    var regNumber by remember { mutableStateOf(user?.registrationNumber ?: "HHF2024IN0896") }
    var category by remember { mutableStateOf(user?.organizationType ?: "Education, Food, Shelter") }
    var year by remember { mutableStateOf(user?.yearEstablished ?: "2020") }
    var email by remember { mutableStateOf(user?.email ?: "contact@helpinghands.org") }
    var phone by remember { mutableStateOf(user?.phone ?: "+91 98765 43210") }
    var website by remember { mutableStateOf(user?.website ?: "https://www.helpinghands.org") }
    var location by remember { mutableStateOf(user?.address ?: "Bangalore, Karnataka") }
    var description by remember { mutableStateOf(user?.description ?: "Helping Hands Foundation works for the education, health and overall welfare of underprivileged children. We collect and distribute essential items such as clothes, books, food and medical supplies to those in need.") }

    var isUpdated by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxSize().background(HopeColors.Background)) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.NGO_PROFILE,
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
                    text = "NGO Profile",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = HopeColors.TextPrimary
                )
                Text(
                    text = "Manage your organization details and keep your profile up to date.",
                    fontSize = 14.sp,
                    color = HopeColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (isUpdated) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(HopeColors.SuccessLight)
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "✓ NGO profile updated and synchronized with Firestore!",
                            color = HopeColors.Success,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    // Left Form Column
                    Column(modifier = Modifier.weight(1.3f)) {
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Text("Organization Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Update your basic organization details.", fontSize = 12.sp, color = HopeColors.TextMuted)

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = orgName,
                                    onValueChange = { orgName = it },
                                    label = "Organization Name",
                                    modifier = Modifier.weight(1f)
                                )
                                HopeTextField(
                                    value = regNumber,
                                    onValueChange = { regNumber = it },
                                    label = "Registration Number",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = category,
                                    onValueChange = { category = it },
                                    label = "Category",
                                    modifier = Modifier.weight(1f)
                                )
                                HopeTextField(
                                    value = year,
                                    onValueChange = { year = it },
                                    label = "Year of Establishment",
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
                                    modifier = Modifier.weight(1f)
                                )
                                HopeTextField(
                                    value = phone,
                                    onValueChange = { phone = it },
                                    label = "Phone Number",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = website,
                                    onValueChange = { website = it },
                                    label = "Website",
                                    modifier = Modifier.weight(1f)
                                )
                                HopeTextField(
                                    value = location,
                                    onValueChange = { location = it },
                                    label = "Location",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            HopeTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = "About Organization",
                                singleLine = false,
                                minLines = 4
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        HopeButton(
                            text = "Update Profile",
                            onClick = {
                                val updated = (user ?: User()).copy(
                                    name = orgName,
                                    registrationNumber = regNumber,
                                    organizationType = category,
                                    yearEstablished = year,
                                    email = email,
                                    phone = phone,
                                    website = website,
                                    address = location,
                                    description = description
                                )
                                firebaseService.updateUser(updated)
                                isUpdated = true
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        )
                    }

                    // Right Column: Live Preview & Impact
                    Column(modifier = Modifier.weight(0.7f)) {
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Text("Profile Preview", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HopeColors.TextMuted)
                            Spacer(modifier = Modifier.height(18.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(HopeColors.PrimaryLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🏛️", fontSize = 24.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(orgName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HopeColors.TextPrimary)
                                    Text(category, fontSize = 12.sp, color = HopeColors.TextMuted)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("📍 $location", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("📅 Established in $year", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("📋 Reg No: $regNumber", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("🌐 $website", fontSize = 13.sp, color = HopeColors.Primary)

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(description, fontSize = 12.sp, color = HopeColors.TextSecondary, lineHeight = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Impact Overview
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 20.dp) {
                            Text("Impact Overview", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ImpactCounterBox("48", "Donations", "📦", Modifier.weight(1f))
                                ImpactCounterBox("312", "Items Distributed", "💚", Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ImpactCounterBox("27", "Donors", "🤝", Modifier.weight(1f))
                                ImpactCounterBox("4", "Cities Reached", "🏙️", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
