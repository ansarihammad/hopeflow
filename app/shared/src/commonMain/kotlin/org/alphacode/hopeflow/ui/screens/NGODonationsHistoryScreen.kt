package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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
import org.alphacode.hopeflow.data.FirebaseService
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*

@Composable
fun NGODonationsHistoryScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val donations = remember {
        firebaseService.getNGODonations(user?.id ?: "ngo-1").filter { it.status == "Accepted" || it.status == "Completed" }
    }

    val filtered = donations.filter {
        searchQuery.isBlank() ||
                it.donorName.contains(searchQuery, ignoreCase = true) ||
                it.itemName.contains(searchQuery, ignoreCase = true)
    }

    Row(modifier = Modifier.fillMaxSize().background(HopeColors.Background)) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.NGO_DONATIONS,
            onNavigate = onNavigate,
            onLogout = onLogout
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(32.dp)
        ) {
            Text(
                text = "NGO Donation History",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = HopeColors.TextPrimary
            )
            Text(
                text = "A record of all the generous contributions received by your organization.",
                fontSize = 14.sp,
                color = HopeColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 4 Stats Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MetricBox(count = "48", label = "Total Donations Received", icon = HopeIcons.Donation, modifier = Modifier.weight(1f))
                MetricBox(count = "312", label = "Total Items Received", icon = HopeIcons.Requests, badgeColor = HopeColors.SuccessLight, iconColor = HopeColors.Success, modifier = Modifier.weight(1f))
                MetricBox(count = "27", label = "Unique Donors", icon = HopeIcons.Profile, badgeColor = Color(0xFFFDF2F8), iconColor = Color(0xFFEC4899), modifier = Modifier.weight(1f))
                MetricBox(count = "4", label = "Cities Reached", icon = HopeIcons.Location, badgeColor = Color(0xFFF3E8FF), iconColor = Color(0xFF9333EA), modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // Table
                Column(modifier = Modifier.weight(1.3f)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by item, donor name, date...", color = HopeColors.TextMuted) },
                        leadingIcon = { Icon(HopeIcons.Search, contentDescription = null, tint = HopeColors.TextMuted) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    HopeCard(modifier = Modifier.fillMaxWidth(), padding = 0.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HopeColors.Background)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.width(28.dp))
                            Text("ITEM DETAILS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1.3f))
                            Text("DONOR", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1.1f))
                            Text("QUANTITY", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(0.8f))
                            Text("DATE RECEIVED", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1f))
                            Text("METHOD", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(0.9f))
                            Text("STATUS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(0.9f))
                        }

                        Divider(color = HopeColors.Border)

                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            itemsIndexed(filtered) { index, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${index + 1}", fontSize = 12.sp, color = HopeColors.TextSecondary, modifier = Modifier.width(28.dp))
                                    Column(modifier = Modifier.weight(1.3f)) {
                                        Text(item.itemName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = HopeColors.TextPrimary)
                                        Text(item.category, fontSize = 11.sp, color = HopeColors.TextMuted)
                                    }
                                    Text(item.donorName, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.1f))
                                    Text("${item.quantity} items", fontSize = 12.sp, modifier = Modifier.weight(0.8f))
                                    Text(item.requestDate.ifEmpty { "12 Oct 2026" }, fontSize = 12.sp, color = HopeColors.TextMuted, modifier = Modifier.weight(1f))
                                    Text(if (item.mode == "PICKUP") "🚚 Pickup" else "📍 Drop-off", fontSize = 11.sp, modifier = Modifier.weight(0.9f))
                                    Box(modifier = Modifier.weight(0.9f)) {
                                        StatusBadge("Received")
                                    }
                                }
                                Divider(color = HopeColors.BorderLight)
                            }
                        }
                    }
                }

                // Right Category Distribution Card
                Column(modifier = Modifier.weight(0.7f)) {
                    HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                        Text("Donation Categories", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(18.dp))

                        CategoryProgressBar("Clothing", 28, Color(0xFF3B82F6))
                        Spacer(modifier = Modifier.height(12.dp))
                        CategoryProgressBar("Food Items", 20, Color(0xFF10B981))
                        Spacer(modifier = Modifier.height(12.dp))
                        CategoryProgressBar("Books", 18, Color(0xFFF59E0B))
                        Spacer(modifier = Modifier.height(12.dp))
                        CategoryProgressBar("Medical", 12, Color(0xFFEF4444))
                        Spacer(modifier = Modifier.height(12.dp))
                        CategoryProgressBar("School Supplies", 15, Color(0xFF8B5CF6))
                        Spacer(modifier = Modifier.height(12.dp))
                        CategoryProgressBar("Others", 7, Color(0xFF6B7280))

                        Spacer(modifier = Modifier.height(24.dp))
                        Divider(color = HopeColors.Border)
                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Recent Donors", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))

                        listOf("John Doe", "Priya Sharma", "Rahul Verma", "Ayesha Khan").forEach { donor ->
                            Row(
                                modifier = Modifier.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(HopeColors.PrimaryLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(donor.take(1), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HopeColors.Primary)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(donor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Donated items recently", fontSize = 11.sp, color = HopeColors.TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryProgressBar(label: String, percentage: Int, color: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HopeColors.TextPrimary)
            Text("$percentage%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(HopeColors.BorderLight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percentage / 100f)
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}
