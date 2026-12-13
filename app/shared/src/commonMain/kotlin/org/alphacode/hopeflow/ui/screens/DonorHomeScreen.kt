package org.alphacode.hopeflow.ui.screens

import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import org.alphacode.hopeflow.models.NGOInfo
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import org.alphacode.hopeflow.models.NGOPost
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


@Composable
fun DonorHomeScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onSelectNGO: (NGOInfo) -> Unit,
    onLogout: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var posts by remember {
        mutableStateOf<List<NGOPost>>(emptyList())
    }
    var isLoadingPosts by remember { mutableStateOf(true) }
    var postError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(firebaseService, user?.id) {
        isLoadingPosts = true
        postError = null

        firebaseService.fetchNGOPostsFromFirestore()
            .onSuccess { fetchedPosts ->
                posts = fetchedPosts.filter {
                    it.status.equals("Active", ignoreCase = true)
                }
            }
            .onFailure { error ->
                postError = error.message ?: "Unable to load NGO posts."
            }

        isLoadingPosts = false
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(HopeColors.Background)
    ) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.DONOR_HOME,
            onNavigate = onNavigate,
            onLogout = onLogout
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(32.dp)
        ) {
            Text(
                text = "Welcome, ${user?.name ?: "Donor"}!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = HopeColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Make a difference through HOPE FLOW.",
                fontSize = 16.sp,
                color = HopeColors.TextMuted
            )

            Spacer(modifier = Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onNavigate(Screen.NEARBY_NGOS)
                }
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Discover Nearby NGOs",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Explore organizations and find where your donations can help."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Browse NGOs →",
                        color = HopeColors.Primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "NGO Requirements",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = HopeColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Explore active requirements published by NGOs.",
                fontSize = 14.sp,
                color = HopeColors.TextMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                isLoadingPosts -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                postError != null -> {
                    Column {
                        Text(
                            text = postError ?: "Unable to load posts.",
                            color = HopeColors.Danger
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                onNavigate(Screen.DONOR_HOME)
                            }
                        ) {
                            Text("Reload Home")
                        }
                    }
                }

                posts.isEmpty() -> {
                    Text(
                        text = "No active NGO requirements are available yet.",
                        color = HopeColors.TextMuted
                    )
                }

                else -> {
                    posts.forEach { post ->
                        HopeCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            padding = 20.dp
                        ) {
                            Text(
                                text = post.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = HopeColors.TextPrimary
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = post.ngoName,
                                fontWeight = FontWeight.Medium,
                                color = HopeColors.Primary
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(text = "Category: ${post.category}")
                            Text(text = "Quantity needed: ${post.quantityNeeded}")
                            Text(text = "Urgency: ${post.urgency}")

                            if (post.neededByDate.isNotBlank()) {
                                Text(text = "Needed by: ${post.neededByDate}")
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = post.description,
                                color = HopeColors.TextSecondary
                            )

                            Spacer(modifier = Modifier.height(16.dp))


                            HopeButton(
                                text = "Donate",
                                onClick = {
                                    coroutineScope.launch {
                                        val result = firebaseService.fetchNGOsFromFirestore()

                                        result.onSuccess { ngos ->
                                            val matchingNGO = ngos.firstOrNull {
                                                it.id == post.ngoId
                                            }

                                            if (matchingNGO != null) {
                                                onSelectNGO(matchingNGO)
                                                onNavigate(Screen.DONOR_DONATE)
                                            } else {
                                                postError =
                                                    "Foundation '${post.ngoName}' was not found in the NGO directory."
                                            }
                                        }.onFailure { error ->
                                            postError = error.message
                                                ?: "Unable to load the foundation. Please try again."
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NGOCard(
    ngo: NGOInfo,
    onDonateClick: () -> Unit
) {
    HopeCard(
        modifier = Modifier.fillMaxWidth(),
        padding = 20.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(HopeColors.PrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ngo.name.take(2).uppercase(),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = HopeColors.Primary
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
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

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = ngo.description,
            fontSize = 13.sp,
            color = HopeColors.TextSecondary,
            lineHeight = 18.sp,
            maxLines = 2
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Tags
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ngo.tags.take(3).forEach { tag ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(HopeColors.Background)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = tag,
                        fontSize = 11.sp,
                        color = HopeColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        HopeButton(
            text = "View Details & Donate",
            onClick = onDonateClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
