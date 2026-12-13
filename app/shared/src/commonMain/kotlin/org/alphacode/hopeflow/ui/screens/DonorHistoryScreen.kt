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
fun DonorHistoryScreen(
    firebaseService: FirebaseService,
    user: User?,
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val donations = remember { firebaseService.getUserDonations(user?.id ?: "user-1") }

    val filtered = donations.filter {
        searchQuery.isBlank() ||
                it.itemName.contains(searchQuery, ignoreCase = true) ||
                it.ngoName.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
    }

    Row(modifier = Modifier.fillMaxSize().background(HopeColors.Background)) {
        HopeSidebar(
            user = user,
            currentScreen = currentScreen,
            onNavigate = onNavigate,
            onLogout = onLogout
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Donation History",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = HopeColors.TextPrimary
                    )
                    Text(
                        text = "A record of your contributions towards a better tomorrow.",
                        fontSize = 14.sp,
                        color = HopeColors.TextSecondary
                    )
                }

                Button(
                    onClick = { onNavigate(Screen.DONOR_HOME) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = HopeColors.Primary)
                ) {
                    Text("+ Donate New Items", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // Left Column: Table of Donations
                Column(modifier = Modifier.weight(1.4f)) {
                    // Search & Filters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search donations (item, NGO, date...)", color = HopeColors.TextMuted) },
                            leadingIcon = { Icon(HopeIcons.Search, contentDescription = null, tint = HopeColors.TextMuted) },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, HopeColors.Border, RoundedCornerShape(10.dp))
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text("📅 All Time", fontSize = 13.sp, color = HopeColors.TextPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    HopeCard(modifier = Modifier.fillMaxWidth(), padding = 0.dp) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HopeColors.Background)
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HopeColors.TextSecondary, modifier = Modifier.width(36.dp))
                            Text("ITEM DETAILS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1.5f))
                            Text("NGO", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1.3f))
                            Text("DATE", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1f))
                            Text("PICKUP/DROP", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1f))
                            Text("STATUS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1f))
                        }

                        Divider(color = HopeColors.Border)

                        if (filtered.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No donations found.", color = HopeColors.TextMuted, fontSize = 14.sp)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                                itemsIndexed(filtered) { index, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${index + 1}", fontSize = 13.sp, color = HopeColors.TextSecondary, modifier = Modifier.width(36.dp))
                                        Column(modifier = Modifier.weight(1.5f)) {
                                            Text(item.itemName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HopeColors.TextPrimary)
                                            Text("${item.quantity} items • ${item.category}", fontSize = 12.sp, color = HopeColors.TextMuted)
                                        }
                                        Text(item.ngoName, fontSize = 13.sp, color = HopeColors.TextPrimary, modifier = Modifier.weight(1.3f))
                                        Text(item.requestDate.ifEmpty { "12 Oct 2026" }, fontSize = 13.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1f))
                                        Text(
                                            if (item.mode == "PICKUP") "🚚 Pickup" else "📍 Drop-off",
                                            fontSize = 12.sp,
                                            color = HopeColors.TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(modifier = Modifier.weight(1f)) {
                                            StatusBadge(item.status)
                                        }
                                    }
                                    Divider(color = HopeColors.BorderLight)
                                }
                            }
                        }
                    }
                }

                // Right Column: Your Impact & Statistics
                Column(modifier = Modifier.weight(0.7f)) {
                    HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                        Text(
                            text = "Your Impact",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = HopeColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ImpactCounterBox(
                                count = "${filtered.size}",
                                label = "Total Donations",
                                icon = "📦",
                                modifier = Modifier.weight(1f)
                            )
                            ImpactCounterBox(
                                count = "${filtered.sumOf { it.quantity }}",
                                label = "Items Donated",
                                icon = "💚",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ImpactCounterBox(
                                count = "${filtered.map { it.ngoName }.distinct().size}",
                                label = "NGOs Supported",
                                icon = "🤝",
                                modifier = Modifier.weight(1f)
                            )
                            ImpactCounterBox(
                                count = "2",
                                label = "Cities Reached",
                                icon = "🏙️",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Divider(color = HopeColors.Border)
                        Spacer(modifier = Modifier.height(18.dp))

                        Text("Recent Activity", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))

                        filtered.take(3).forEach { req ->
                            Row(
                                modifier = Modifier.padding(bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(HopeColors.Primary)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Donated ${req.quantity} ${req.category} to ${req.ngoName}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = HopeColors.TextPrimary
                                    )
                                    Text(
                                        text = req.requestDate.ifEmpty { "Recently" },
                                        fontSize = 11.sp,
                                        color = HopeColors.TextMuted
                                    )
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
fun ImpactCounterBox(
    count: String,
    label: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(HopeColors.Background)
            .padding(14.dp)
    ) {
        Column {
            Text(icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(count, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = HopeColors.TextPrimary)
            Text(label, fontSize = 11.sp, color = HopeColors.TextSecondary)
        }
    }
}
