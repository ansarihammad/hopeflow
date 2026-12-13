
package org.alphacode.hopeflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.alphacode.hopeflow.data.FirebaseService
import org.alphacode.hopeflow.models.User
import org.alphacode.hopeflow.ui.*
import org.alphacode.hopeflow.models.NGOInfo

@Composable
fun NearbyNGOScreen(
    firebaseService: FirebaseService,
    user: User?,
    onNavigate: (Screen) -> Unit,
    onSelectNGO: (NGOInfo) -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    var ngos by remember {
        mutableStateOf(firebaseService.getAllNGOs())
    }
    var isLoadingNGOs by remember { mutableStateOf(true) }
    var ngoLoadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(firebaseService, user?.id) {
        isLoadingNGOs = true
        ngoLoadError = null

        firebaseService.fetchNGOsFromFirestore()
            .onSuccess { loadedNGOs ->
                ngos = loadedNGOs
            }
            .onFailure { error ->
                ngoLoadError =
                    error.message ?: "Unable to load NGOs."
            }

        isLoadingNGOs = false
    }

    val filteredNgos = ngos.filter { ngo ->
        val matchesSearch =
            searchQuery.isBlank() ||
                    ngo.name.contains(searchQuery, ignoreCase = true)

        val matchesCategory =
            selectedCategory == null ||
                    ngo.category.equals(selectedCategory, ignoreCase = true)

        matchesSearch && matchesCategory
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(HopeColors.Background)
    ) {
        HopeSidebar(
            user = user,
            currentScreen = Screen.NEARBY_NGOS,
            onNavigate = onNavigate,
            onLogout = onLogout
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(24.dp)
        ) {
            Text(
                text = "Nearby NGOs",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = HopeColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Discover foundations and find ways to help.",
                fontSize = 14.sp,
                color = HopeColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search NGOs") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Keep your existing category filter controls here
            // if your original Nearby NGOs screen has them.

            when {
                isLoadingNGOs -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                ngoLoadError != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = ngoLoadError
                                ?: "Unable to load NGOs.",
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                // Trigger a fresh load by updating
                                // the existing screen's load state.
                                isLoadingNGOs = true
                                ngoLoadError = null
                            }
                        ) {
                            Text("Try Again")
                        }
                    }
                }

                else -> {
                    Text(
                        text = "Nearby NGOs (${filteredNgos.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HopeColors.TextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 260.dp),
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp),
                        horizontalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {
                        items(
                            items = filteredNgos,
                            key = { it.id }
                        ) { ngo ->
                            NGOCard(
                                ngo = ngo,
                                onDonateClick = {
                                    onSelectNGO(ngo)
                                    onNavigate(Screen.DONOR_DONATE)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
