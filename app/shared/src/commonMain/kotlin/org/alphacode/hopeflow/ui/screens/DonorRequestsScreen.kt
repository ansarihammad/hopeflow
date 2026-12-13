
package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.alphacode.hopeflow.data.FirebaseService
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*

@Composable
fun DonorRequestsScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val pickupRequests = remember(user?.id) {
        firebaseService.getUserDonations(user?.id ?: "user-1")
            .filter { it.mode.equals("PICKUP", ignoreCase = true) }
    }

    val filteredRequests = pickupRequests.filter { request ->
        searchQuery.isBlank() ||
                request.itemName.contains(searchQuery, ignoreCase = true) ||
                request.ngoName.contains(searchQuery, ignoreCase = true) ||
                request.category.contains(searchQuery, ignoreCase = true) ||
                request.status.contains(searchQuery, ignoreCase = true)
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(HopeColors.Background)
    ) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.DONOR_REQUESTS,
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
                text = "My Pickup Requests",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = HopeColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Track your scheduled pickups and their current status.",
                fontSize = 14.sp,
                color = HopeColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Search by item, NGO, category or status")
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RequestSummaryCard(
                    title = "Total Requests",
                    count = pickupRequests.size.toString(),
                    modifier = Modifier.weight(1f)
                )

                RequestSummaryCard(
                    title = "Pending",
                    count = pickupRequests.count {
                        it.status.equals("Pending", ignoreCase = true)
                    }.toString(),
                    modifier = Modifier.weight(1f)
                )

                RequestSummaryCard(
                    title = "Completed",
                    count = pickupRequests.count {
                        it.status.equals("Completed", ignoreCase = true)
                    }.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (filteredRequests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (pickupRequests.isEmpty()) {
                            "You haven't submitted any pickup requests yet."
                        } else {
                            "No pickup requests match your search."
                        },
                        fontSize = 14.sp,
                        color = HopeColors.TextMuted
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = filteredRequests,
                        key = { it.id }
                    ) { request ->
                        HopeCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = 20.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = request.itemName,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HopeColors.TextPrimary
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "${request.quantity} items • ${request.category}",
                                        fontSize = 13.sp,
                                        color = HopeColors.TextSecondary
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "NGO",
                                        fontSize = 12.sp,
                                        color = HopeColors.TextMuted
                                    )

                                    Text(
                                        text = request.ngoName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HopeColors.TextPrimary
                                    )
                                }

                                StatusBadge(request.status)
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = HopeColors.Border)
                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Pickup address",
                                fontSize = 12.sp,
                                color = HopeColors.TextMuted
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = request.pickupAddress.ifBlank {
                                    "No pickup address provided"
                                },
                                fontSize = 13.sp,
                                color = HopeColors.TextPrimary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Preferred date",
                                        fontSize = 12.sp,
                                        color = HopeColors.TextMuted
                                    )
                                    Text(
                                        text = request.preferredDate.ifBlank {
                                            "Not specified"
                                        },
                                        fontSize = 13.sp,
                                        color = HopeColors.TextPrimary
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Preferred time",
                                        fontSize = 12.sp,
                                        color = HopeColors.TextMuted
                                    )
                                    Text(
                                        text = request.preferredTime.ifBlank {
                                            "Not specified"
                                        },
                                        fontSize = 13.sp,
                                        color = HopeColors.TextPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Request submitted: ${
                                    request.requestDate.ifBlank { "Date unavailable" }
                                }",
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

@Composable
private fun RequestSummaryCard(
    title: String,
    count: String,
    modifier: Modifier = Modifier
) {
    HopeCard(
        modifier = modifier,
        padding = 16.dp
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            color = HopeColors.TextSecondary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = count,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = HopeColors.TextPrimary
        )
    }
}
