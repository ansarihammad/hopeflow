package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import org.alphacode.hopeflow.models.NGOPost
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*
import kotlinx.coroutines.launch

@Composable
fun NGOAddPostScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    var title by remember { mutableStateOf("Clothes for underprivileged children") }
    var category by remember { mutableStateOf("Clothing") }
    var quantity by remember { mutableStateOf("50") }
    var urgency by remember { mutableStateOf("High Priority") }
    var description by remember { mutableStateOf("We are looking for good quality clothes for underprivileged children in our education program (ages 5-14). Clean and packed condition preferred.") }
    var neededByDate by remember { mutableStateOf("12 Nov 2026") }
    var pickupPreference by remember { mutableStateOf("Donor Drop-off at NGO") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    var isCreated by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxSize().background(HopeColors.Background)) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.NGO_ADD_POST,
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
                            text = "Add Post",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HopeColors.TextPrimary
                        )
                        Text(
                            text = "Create a new request for items your organization needs. Get support from generous donors.",
                            fontSize = 14.sp,
                            color = HopeColors.TextSecondary
                        )
                    }

                    OutlinedButton(
                        onClick = { onNavigate(Screen.NGO_DASHBOARD) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("← Back to Dashboard")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (isCreated) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(HopeColors.SuccessLight)
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✓", color = HopeColors.Success, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Requirement post published successfully to Firestore! Donors can now view and contribute.",
                                color = HopeColors.Success,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    // Left Form Column
                    Column(modifier = Modifier.weight(1.3f)) {
                        // Step 1: Basic Information
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StepNumberBadge(1)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("Provide basic details about your request.", fontSize = 12.sp, color = HopeColors.TextMuted)
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = "Post Title",
                                    placeholder = "e.g. Clothes for underprivileged children",
                                    modifier = Modifier.weight(1.5f)
                                )
                                HopeTextField(
                                    value = category,
                                    onValueChange = { category = it },
                                    label = "Category",
                                    placeholder = "Clothing / Food / Books",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = quantity,
                                    onValueChange = { quantity = it },
                                    label = "Quantity Needed",
                                    placeholder = "e.g. 50 items",
                                    modifier = Modifier.weight(1f)
                                )

                                Column(modifier = Modifier.weight(1.5f)) {
                                    Text("Urgency Level", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = HopeColors.TextPrimary)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("High Priority", "Medium", "Low").forEach { level ->
                                            val isSelected = urgency == level
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) HopeColors.Primary else HopeColors.Background)
                                                    .clickable { urgency = level }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = level,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) Color.White else HopeColors.TextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Step 2: Detailed Description
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StepNumberBadge(2)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Detailed Description", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("Help donors understand your requirements.", fontSize = 12.sp, color = HopeColors.TextMuted)
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            HopeTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = "Description",
                                placeholder = "Provide details about items needed, beneficiary age group, conditions...",
                                singleLine = false,
                                minLines = 4
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Step 3: Additional Information
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StepNumberBadge(3)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Additional Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Text("Specify timelines and logistics preference.", fontSize = 12.sp, color = HopeColors.TextMuted)
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                HopeTextField(
                                    value = neededByDate,
                                    onValueChange = { neededByDate = it },
                                    label = "Needed By Date",
                                    placeholder = "DD/MM/YYYY",
                                    modifier = Modifier.weight(1f)
                                )
                                HopeTextField(
                                    value = pickupPreference,
                                    onValueChange = { pickupPreference = it },
                                    label = "Pickup Preference",
                                    placeholder = "Donor Drop-off / Pickup",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        HopeButton(
                            text = if (isSaving) "Publishing..." else "Create Post",
                            onClick = {
                                if (isSaving) return@HopeButton

                                errorMessage = null

                                if (user?.id.isNullOrBlank()) {
                                    errorMessage = "Your NGO account could not be identified. Please log in again."
                                    return@HopeButton
                                }

                                if (title.isBlank() || category.isBlank() ||
                                    description.isBlank() || quantity.toIntOrNull() == null ||
                                    quantity.toIntOrNull()!! <= 0
                                ) {
                                    errorMessage =
                                        "Enter a title, category, description, and a valid quantity greater than zero."
                                    return@HopeButton
                                }

                                val newPost = NGOPost(
                                    id = "post-${(100000..999999).random()}",
                                    ngoId = user.id,
                                    ngoName = user.name,
                                    title = title.trim(),
                                    category = category.trim(),
                                    quantityNeeded = quantity.toInt(),
                                    urgency = urgency,
                                    description = description.trim(),
                                    neededByDate = neededByDate,
                                    pickupPreference = pickupPreference,
                                    datePosted = "30 Oct 2026",
                                    status = "Active"
                                )

                                coroutineScope.launch {
                                    isSaving = true

                                    firebaseService.addNGOPost(newPost)
                                        .onSuccess {
                                            isCreated = true
                                            errorMessage = null
                                        }
                                        .onFailure { error ->
                                            errorMessage = error.message ?: "Failed to publish post."
                                        }

                                    isSaving = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        )
                        errorMessage?.let { message ->
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = message,
                                color = HopeColors.Danger,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // Right Live Post Preview
                    Column(modifier = Modifier.weight(0.7f)) {
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 24.dp) {
                            Text("Post Preview", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HopeColors.TextMuted)
                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(HopeColors.PrimaryLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📦 $category Campaign", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HopeColors.Primary)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HopeColors.TextPrimary)
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(urgency)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(HopeColors.Background)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("$quantity items needed", fontSize = 11.sp, color = HopeColors.TextSecondary)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text("📅 Needed by: $neededByDate", fontSize = 12.sp, color = HopeColors.TextMuted)
                            Text("🚚 Mode: $pickupPreference", fontSize = 12.sp, color = HopeColors.TextMuted)

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(description, fontSize = 12.sp, color = HopeColors.TextSecondary, lineHeight = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Tips Card
                        HopeCard(modifier = Modifier.fillMaxWidth(), padding = 20.dp) {
                            Text("💡 Tips for a Good Post", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("• Use a clear and specific title", fontSize = 12.sp, color = HopeColors.TextSecondary)
                            Text("• Provide accurate quantity and age groups", fontSize = 12.sp, color = HopeColors.TextSecondary)
                            Text("• Set a realistic deadline for donors", fontSize = 12.sp, color = HopeColors.TextSecondary)
                            Text("• Mention pickup/drop-off requirements clearly", fontSize = 12.sp, color = HopeColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
