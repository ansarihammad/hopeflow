package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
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
import org.alphacode.hopeflow.models.DonationRequest
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.launch

@Composable
fun NGORequestsScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf<String?>(null) }
    var refreshTrigger by remember { mutableStateOf(0) }

    var requests by remember {
        mutableStateOf<List<DonationRequest>>(emptyList())
    }

    var selectedRequest by remember {
        mutableStateOf<DonationRequest?>(null)
    }

    val coroutineScope = rememberCoroutineScope()
    var isUpdatingStatus by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }


    LaunchedEffect(user?.id, refreshTrigger) {
        val currentNgoId = user?.id

        if (currentNgoId.isNullOrBlank()) {
            requests = emptyList()
            selectedRequest = null
            println("Cannot load NGO requests: NGO ID is missing.")
            return@LaunchedEffect
        }

        val result =
            firebaseService.fetchDonationsFromFirestore(currentNgoId)

        result.onSuccess { loadedDonations ->
            requests = loadedDonations
            selectedRequest = requests.firstOrNull()

            println("NGO requests loaded: ${requests.size}")
        }.onFailure { error ->
            println("Failed to load NGO requests: ${error.message}")
        }
    }

    val filtered = requests.filter { req ->
        val matchesSearch = searchQuery.isBlank() ||
                req.donorName.contains(searchQuery, ignoreCase = true) ||
                req.itemName.contains(searchQuery, ignoreCase = true) ||
                req.location.contains(searchQuery, ignoreCase = true)
        val matchesStatus = selectedStatusFilter == null || req.status.equals(selectedStatusFilter, ignoreCase = true)
        matchesSearch && matchesStatus
    }

    Row(modifier = Modifier.fillMaxSize().background(HopeColors.Background)) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.NGO_REQUESTS,
            onNavigate = onNavigate,
            onLogout = onLogout
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(16.dp)
        ) {
            // Header
            Text(
                text = "Donation Requests",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = HopeColors.TextPrimary
            )
            Text(
                text = "Debug: NGO ID = ${user?.id ?: "NULL"} | " +
                        "NGO Name = ${user?.name ?: "NULL"} | " +
                        "Loaded Requests = ${requests.size}",
                fontSize = 12.sp,
                color = Color.Red
            )
            Text(
                text = "Review and manage requests from donors. Accept, schedule pickups, or decline requests.",
                fontSize = 14.sp,
                color = HopeColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4 Status Counters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MetricBox(
                    count = "${requests.size}",
                    label = "Total Requests",
                    icon = HopeIcons.Requests,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    count = "${requests.count { it.status == "Accepted" || it.status == "Completed" }}",
                    label = "Accepted Requests",
                    badgeColor = HopeColors.SuccessLight,
                    iconColor = HopeColors.Success,
                    icon = HopeIcons.Check,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    count = "${requests.count { it.status == "Pending" }}",
                    label = "Pending Requests",
                    badgeColor = HopeColors.WarningLight,
                    iconColor = HopeColors.Warning,
                    icon = HopeIcons.Calendar,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    count = "${requests.count { it.status == "Declined" }}",
                    label = "Declined Requests",
                    badgeColor = HopeColors.DangerLight,
                    iconColor = HopeColors.Danger,
                    icon = HopeIcons.Logout,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Content: Table + Detail Pane
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // Left Column: Table
                Column(modifier = Modifier.weight(1.3f)) {
                    // Search & Filters Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search by donor, item, or location...", color = HopeColors.TextMuted) },
                            leadingIcon = { Icon(HopeIcons.Search, contentDescription = null, tint = HopeColors.TextMuted) },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        listOf("All Requests" to null, "Pending" to "Pending", "Accepted" to "Accepted", "Declined" to "Declined").forEach { (label, statusVal) ->
                            val isSelected = selectedStatusFilter == statusVal
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) HopeColors.Primary else Color.White)
                                    .border(1.dp, if (isSelected) HopeColors.Primary else HopeColors.Border, RoundedCornerShape(10.dp))
                                    .clickable { selectedStatusFilter = statusVal }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else HopeColors.TextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    HopeCard(modifier = Modifier.fillMaxWidth(), padding = 0.dp) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(HopeColors.Background)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.width(28.dp))
                            Text("DONOR DETAILS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1.3f))
                            Text("ITEMS OFFERED", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(1.2f))
                            Text("QUANTITY", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(0.8f))
                            Text("DATE", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(0.9f))
                            Text("STATUS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(0.9f))
                            Text("ACTION", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HopeColors.TextSecondary, modifier = Modifier.weight(0.7f))
                        }

                        Divider(color = HopeColors.Border)

                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            itemsIndexed(filtered) { index, req ->
                                val isSelected = selectedRequest?.id == req.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isSelected) HopeColors.PrimaryLight.copy(alpha = 0.5f) else Color.White)
                                        .clickable { selectedRequest = req }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${index + 1}", fontSize = 12.sp, color = HopeColors.TextSecondary, modifier = Modifier.width(28.dp))
                                    Column(modifier = Modifier.weight(1.3f)) {
                                        Text(req.donorName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = HopeColors.TextPrimary)
                                        Text(req.donorPhone, fontSize = 11.sp, color = HopeColors.TextMuted)
                                    }
                                    Column(modifier = Modifier.weight(1.2f)) {
                                        Text(req.category, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = HopeColors.TextPrimary)
                                        Text(req.itemName, fontSize = 11.sp, color = HopeColors.TextMuted, maxLines = 1)
                                    }
                                    Text("${req.quantity} items", fontSize = 12.sp, modifier = Modifier.weight(0.8f))
                                    Text(req.requestDate.ifEmpty { "12 Oct 2026" }, fontSize = 12.sp, color = HopeColors.TextMuted, modifier = Modifier.weight(0.9f))
                                    Box(modifier = Modifier.weight(0.9f)) {
                                        StatusBadge(req.status)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            selectedRequest = req
                                            println("Selected request: ${req.id} - ${req.itemName}")
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(
                                            horizontal = 8.dp,
                                            vertical = 2.dp
                                        ),
                                        modifier = Modifier
                                            .weight(0.7f)
                                            .height(28.dp)
                                    ) {
                                        Text("Review Request", fontSize = 11.sp)
                                    }
                                }
                                Divider(color = HopeColors.BorderLight)
                            }
                        }
                    }
                }

                // Right Column: Detail Pane
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    val req = selectedRequest
                    if (req != null) {
                        HopeCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 650.dp),
                            padding = 24.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Request Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                StatusBadge(req.status)
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(HopeColors.PrimaryLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📦 ${req.itemName}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HopeColors.Primary)
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text("Donor Information", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HopeColors.TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("👤 ${req.donorName}", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("📞 ${req.donorPhone}", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("✉️ ${req.donorEmail}", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("📍 ${req.location}", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("📅 Submitted: ${req.requestDate.ifEmpty { "12 Oct 2026" }}", fontSize = 13.sp, color = HopeColors.TextSecondary)

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = HopeColors.BorderLight)
                            Spacer(modifier = Modifier.height(14.dp))

                            Text("Message / Instructions from Donor", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = req.description.ifEmpty { "We have some good condition items that we would like to donate to support your organization." },
                                fontSize = 12.sp,
                                color = HopeColors.TextSecondary,
                                lineHeight = 17.sp
                            )

                            if (req.mode == "PICKUP" && req.pickupAddress.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("🚚 Pickup Address:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HopeColors.Primary)
                                Text(req.pickupAddress, fontSize = 12.sp, color = HopeColors.TextSecondary)
                                Text("Preferred: ${req.preferredDate} at ${req.preferredTime}", fontSize = 12.sp, color = HopeColors.TextMuted)
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            isUpdatingStatus = true
                                            statusMessage = null

                                            try {
                                                val result = firebaseService.updateDonationStatus(
                                                    req.id,
                                                    "Accepted"
                                                )

                                                result.onSuccess {
                                                    requests = requests.map { request ->
                                                        if (request.id == req.id) {
                                                            request.copy(status = "Accepted")
                                                        } else {
                                                            request
                                                        }
                                                    }

                                                    selectedRequest = selectedRequest?.copy(
                                                        status = "Accepted"
                                                    )

                                                    statusMessage = "Donation request accepted successfully."
                                                }.onFailure { error ->
                                                    statusMessage = error.message
                                                        ?: "Failed to accept donation request."
                                                }
                                            } finally {
                                                isUpdatingStatus = false
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = HopeColors.Success),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Text("✓ Accept", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            isUpdatingStatus = true
                                            statusMessage = null

                                            try {
                                                val result = firebaseService.updateDonationStatus(
                                                    req.id,
                                                    "Declined"
                                                )

                                                result.onSuccess {
                                                    requests = requests.map { request ->
                                                        if (request.id == req.id) {
                                                            request.copy(status = "Declined")
                                                        } else {
                                                            request
                                                        }
                                                    }

                                                    selectedRequest = selectedRequest?.copy(
                                                        status = "Declined"
                                                    )

                                                    statusMessage = "Donation request declined successfully."
                                                }.onFailure { error ->
                                                    statusMessage = error.message
                                                        ?: "Failed to decline donation request."
                                                }
                                            } finally {
                                                isUpdatingStatus = false
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = HopeColors.DangerLight, contentColor = HopeColors.Danger),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Text("✕ Decline", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 32.dp) {
                            Text("Select a request from the table to inspect details.", color = HopeColors.TextMuted, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
