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
import org.alphacode.hopeflow.models.DonationRequest
import org.alphacode.hopeflow.models.NGOInfo
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*

@Composable
fun DonateWizardScreen(
    firebaseService: FirebaseService,
    user: User?,
    selectedNGO: NGOInfo?,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {

    val coroutineScope = rememberCoroutineScope()
    val ngo = selectedNGO

    var selectedCategory by remember { mutableStateOf("Clothing") }
    var itemName by remember { mutableStateOf("Shirts & Blankets") }
    var quantity by remember { mutableStateOf("5") }
    var itemDescription by remember {
        mutableStateOf("Gently used warm winter clothes, clean and packed in a carton.")
    }
    var mode by remember { mutableStateOf("PICKUP") }
    var pickupAddress by remember {
        mutableStateOf(user?.address ?: "123, 4th Cross, MG Road, Bangalore")
    }
    var preferredDate by remember { mutableStateOf("12/11/2026") }
    var preferredTime by remember {
        mutableStateOf("10:00 AM - 12:00 PM")
    }

    var isSubmitting by remember { mutableStateOf(false) }
    var submittedSuccess by remember { mutableStateOf(false) }

    if (ngo == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(HopeColors.Background)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Please select a foundation before donating.")

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { onNavigate(Screen.NEARBY_NGOS) }) {
                Text("Choose Foundation")
            }
        }
        return
    }

    val activeNgo = ngo


    Row(modifier = Modifier.fillMaxSize().background(HopeColors.Background)) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.DONOR_HOME,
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
                            text = "Donate Items",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HopeColors.TextPrimary
                        )
                        Text(
                            text = "Give what you can. Help create a better tomorrow.",
                            fontSize = 14.sp,
                            color = HopeColors.TextSecondary
                        )
                    }

                    OutlinedButton(
                        onClick = { onNavigate(Screen.DONOR_HOME) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("← Back to NGOs", fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (submittedSuccess) {
                    HopeCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = HopeColors.SuccessLight,
                        borderColor = HopeColors.Success
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎉", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Donation Request Submitted Successfully!",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HopeColors.Success
                                )
                                Text(
                                    text = "Your request has been saved to Cloud Firestore. ${ngo.name} will review your request shortly.",
                                    fontSize = 14.sp,
                                    color = HopeColors.TextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            HopeButton(
                                text = "View My Donations",
                                onClick = { onNavigate(Screen.DONOR_DONATIONS) }
                            )
                            OutlinedButton(
                                onClick = { submittedSuccess = false },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Donate More Items")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    // Left Wizard Steps Form
                    Column(modifier = Modifier.weight(1.3f)) {
                        // Step 1: Select Category
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StepNumberBadge(1)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Select Item Category",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HopeColors.TextPrimary
                                    )
                                    Text(
                                        text = "Choose the category of items you want to donate.",
                                        fontSize = 12.sp,
                                        color = HopeColors.TextMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val categories = listOf(
                                    "Clothing" to "👕",
                                    "Food" to "🍲",
                                    "Books" to "📚",
                                    "Medical" to "💊",
                                    "Other" to "📦"
                                )
                                categories.forEach { (cat, icon) ->
                                    val isSelected = selectedCategory == cat
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) HopeColors.PrimaryLight else Color.White)
                                            .border(
                                                2.dp,
                                                if (isSelected) HopeColors.Primary else HopeColors.Border,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedCategory = cat }
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(icon, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = cat,
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) HopeColors.Primary else HopeColors.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Step 2: Item Details
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StepNumberBadge(2)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Item Details",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HopeColors.TextPrimary
                                    )
                                    Text(
                                        text = "Provide details about the items you want to donate.",
                                        fontSize = 12.sp,
                                        color = HopeColors.TextMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = itemName,
                                    onValueChange = { itemName = it },
                                    label = "Item Name",
                                    placeholder = "e.g. Shirts, Jeans, Blankets",
                                    modifier = Modifier.weight(1.5f)
                                )
                                HopeTextField(
                                    value = quantity,
                                    onValueChange = { quantity = it },
                                    label = "Quantity",
                                    placeholder = "e.g. 5",
                                    modifier = Modifier.weight(0.7f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            HopeTextField(
                                value = itemDescription,
                                onValueChange = { itemDescription = it },
                                label = "Item Description (Optional)",
                                placeholder = "Provide any additional details about the condition, size, packaging, etc.",
                                singleLine = false,
                                minLines = 3
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Step 3: Pickup Details
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StepNumberBadge(3)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Pickup Details",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HopeColors.TextPrimary
                                    )
                                    Text(
                                        text = "Choose how you want to deliver the items to the NGO.",
                                        fontSize = 12.sp,
                                        color = HopeColors.TextMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Request Pickup Option
                                ModeOptionCard(
                                    title = "Request Pickup",
                                    subtitle = "NGO or volunteer will pick up from your location",
                                    icon = "🚚",
                                    isSelected = mode == "PICKUP",
                                    onClick = { mode = "PICKUP" },
                                    modifier = Modifier.weight(1f)
                                )
                                // Drop Off Option
                                ModeOptionCard(
                                    title = "Self Drop-off",
                                    subtitle = "You will drop the items directly at the NGO address",
                                    icon = "📍",
                                    isSelected = mode == "DROPOFF",
                                    onClick = { mode = "DROPOFF" },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            if (mode == "PICKUP") {
                                HopeTextField(
                                    value = pickupAddress,
                                    onValueChange = { pickupAddress = it },
                                    label = "Pickup Address",
                                    placeholder = "Enter your full pickup address"
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    HopeTextField(
                                        value = preferredDate,
                                        onValueChange = { preferredDate = it },
                                        label = "Preferred Date",
                                        placeholder = "DD/MM/YYYY",
                                        modifier = Modifier.weight(1f)
                                    )
                                    HopeTextField(
                                        value = preferredTime,
                                        onValueChange = { preferredTime = it },
                                        label = "Preferred Time",
                                        placeholder = "e.g. 10:00 AM - 12:00 PM",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(HopeColors.PrimaryLight)
                                        .padding(16.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "NGO Drop-off Address:",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = HopeColors.Primary
                                        )
                                        Text(
                                            text = ngo.address,
                                            fontSize = 14.sp,
                                            color = HopeColors.TextPrimary,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Submit Button
                        HopeButton(
                            text = if (isSubmitting) "Submitting to Cloud Firestore..." else "Submit Donation Request",
                            enabled = !isSubmitting && itemName.isNotBlank() && quantity.isNotBlank(),
                            onClick = {
                                coroutineScope.launch {
                                    isSubmitting = true
                                    val newReq = DonationRequest(
                                        id = "don-${(1000..9999).random()}",
                                        donorId = user?.id ?: "donor-1",
                                        donorName = user?.name ?: "John Doe",
                                        donorPhone = user?.phone ?: "+91 98765 43210",
                                        donorEmail = user?.email ?: "john@example.com",
                                        ngoId = ngo.id,
                                        ngoName = ngo.name,
                                        category = selectedCategory,
                                        itemName = itemName,
                                        quantity = quantity.toIntOrNull() ?: 1,
                                        description = itemDescription,
                                        mode = mode,
                                        pickupAddress = if (mode == "PICKUP") pickupAddress else "",
                                        preferredDate = preferredDate,
                                        preferredTime = preferredTime,
                                        status = "Pending",
                                        requestDate = "29 Oct 2026",
                                        location = ngo.location
                                    )
                                    firebaseService.saveDonationToFirestore(newReq)
                                    isSubmitting = false
                                    submittedSuccess = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        )
                    }

                    // Right Summary Column: Selected NGO Profile
                    Column(modifier = Modifier.weight(0.7f)) {
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(HopeColors.PrimaryLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(ngo.name.take(2).uppercase(), fontWeight = FontWeight.Bold, color = HopeColors.Primary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = ngo.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = HopeColors.TextPrimary
                                    )
                                    Text(
                                        text = ngo.location,
                                        fontSize = 12.sp,
                                        color = HopeColors.TextMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "About This NGO",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.TextPrimary
                            )
                            Text(
                                text = ngo.description,
                                fontSize = 13.sp,
                                color = HopeColors.TextSecondary,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "Items Urgently Needed",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ngo.itemsNeeded.take(3).forEach { item ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(HopeColors.Background)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(item, fontSize = 11.sp, color = HopeColors.TextSecondary)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Divider(color = HopeColors.Border)
                            Spacer(modifier = Modifier.height(16.dp))

                            Text("Contact Information", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("📞 ${ngo.phone}", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("✉️ ${ngo.email}", fontSize = 13.sp, color = HopeColors.TextSecondary)
                            Text("🌐 ${ngo.website}", fontSize = 13.sp, color = HopeColors.Primary)
                            Text("📍 ${ngo.address}", fontSize = 13.sp, color = HopeColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StepNumberBadge(step: Int) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(HopeColors.Primary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$step",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun ModeOptionCard(
    title: String,
    subtitle: String,
    icon: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) HopeColors.PrimaryLight else Color.White)
            .border(
                2.dp,
                if (isSelected) HopeColors.Primary else HopeColors.Border,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) HopeColors.Primary else HopeColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = HopeColors.TextMuted,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
