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
fun NGODashboardScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    val requests = remember { firebaseService.getNGODonations(user?.id ?: "ngo-1") }
    val posts = remember { firebaseService.getNGOPosts(user?.id ?: "ngo-1") }

    Row(modifier = Modifier.fillMaxSize().background(HopeColors.Background)) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.NGO_DASHBOARD,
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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Welcome Back!",
                            fontSize = 14.sp,
                            color = HopeColors.TextMuted,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = user?.name ?: "Helping Hands Foundation",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HopeColors.TextPrimary
                        )
                        Text(
                            text = "Manage your requests, track donations and create a bigger impact together.",
                            fontSize = 14.sp,
                            color = HopeColors.TextSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    HopeButton(
                        text = "+ Add New Post",
                        onClick = { onNavigate(Screen.NGO_ADD_POST) }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 4 KPI Stat Boxes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    MetricBox(
                        count = "${requests.count { it.status == "Pending" }.coerceAtLeast(4)}",
                        label = "Active Requests",
                        icon = HopeIcons.Requests,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        count = "48",
                        label = "Items Received",
                        icon = HopeIcons.Donation,
                        badgeColor = HopeColors.SuccessLight,
                        iconColor = HopeColors.Success,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        count = "32",
                        label = "Donors Supported",
                        icon = HopeIcons.Profile,
                        badgeColor = Color(0xFFFDF2F8),
                        iconColor = Color(0xFFEC4899),
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        count = "4",
                        label = "Cities Reached",
                        icon = HopeIcons.Location,
                        badgeColor = Color(0xFFF3E8FF),
                        iconColor = Color(0xFF9333EA),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                    // Left Column: Current Requests & Recent Donations
                    Column(modifier = Modifier.weight(1.3f)) {
                        // Current Requests Table
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 20.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Current Donation Requests",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HopeColors.TextPrimary
                                )
                                TextButton(onClick = { onNavigate(Screen.NGO_REQUESTS) }) {
                                    Text("View All", fontSize = 13.sp, color = HopeColors.Primary, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            requests.take(4).forEachIndexed { idx, req ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(HopeColors.Background),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                when (req.category) {
                                                    "Clothing" -> "👕"
                                                    "Food", "Food Items" -> "🍲"
                                                    "Books" -> "📚"
                                                    else -> "📦"
                                                },
                                                fontSize = 16.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = req.itemName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = HopeColors.TextPrimary
                                            )
                                            Text(
                                                text = "From: ${req.donorName} • ${req.quantity} items",
                                                fontSize = 12.sp,
                                                color = HopeColors.TextMuted
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StatusBadge(req.status)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        OutlinedButton(
                                            onClick = { onNavigate(Screen.NGO_REQUESTS) },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Review", fontSize = 12.sp)
                                        }
                                    }
                                }
                                Divider(color = HopeColors.BorderLight)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Active Requirements Posts Table
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 20.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Active Requirements Posts",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HopeColors.TextPrimary
                                )
                                TextButton(onClick = { onNavigate(Screen.NGO_ADD_POST) }) {
                                    Text("+ New Post", fontSize = 13.sp, color = HopeColors.Primary, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            posts.forEach { post ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = post.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HopeColors.TextPrimary
                                        )
                                        Text(
                                            text = "Needed: ${post.quantityNeeded} items • By: ${post.neededByDate}",
                                            fontSize = 12.sp,
                                            color = HopeColors.TextMuted
                                        )
                                    }
                                    StatusBadge(post.urgency)
                                }
                                Divider(color = HopeColors.BorderLight)
                            }
                        }
                    }

                    // Right Column: NGO Profile & Quick Actions
                    Column(modifier = Modifier.weight(0.7f)) {
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "NGO Profile",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HopeColors.TextPrimary
                                )
                                OutlinedButton(
                                    onClick = { onNavigate(Screen.NGO_PROFILE) },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Edit", fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(HopeColors.PrimaryLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🏛️", fontSize = 24.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = user?.name ?: "Helping Hands Foundation",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = HopeColors.TextPrimary
                                    )
                                    Text(
                                        text = user?.organizationType ?: "Education, Food, Shelter",
                                        fontSize = 12.sp,
                                        color = HopeColors.TextMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text("📍 ${user?.address ?: "Bangalore, Karnataka"}", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("📋 Reg No: ${user?.registrationNumber ?: "HHF2024IN0896"}", fontSize = 13.sp, color = HopeColors.TextSecondary)

                            Spacer(modifier = Modifier.height(20.dp))
                            Divider(color = HopeColors.Border)
                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Quick Actions", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                QuickActionButton("Add Post", "➕", Modifier.weight(1f)) { onNavigate(Screen.NGO_ADD_POST) }
                                QuickActionButton("Requests", "📋", Modifier.weight(1f)) { onNavigate(Screen.NGO_REQUESTS) }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                QuickActionButton("Donations", "📦", Modifier.weight(1f)) { onNavigate(Screen.NGO_DONATIONS) }
                                QuickActionButton("Profile", "👤", Modifier.weight(1f)) { onNavigate(Screen.NGO_PROFILE) }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Impact banner
                        HopeCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = HopeColors.PrimaryLight,
                            borderColor = Color.Transparent,
                            padding = 20.dp
                        ) {
                            Text("🌱 Our Mission", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HopeColors.Primary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Together we are creating a brighter tomorrow for underprivileged communities.",
                                fontSize = 13.sp,
                                color = HopeColors.TextPrimary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = HopeColors.Background, contentColor = HopeColors.TextPrimary),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = modifier.height(44.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
