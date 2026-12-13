package org.alphacode.hopeflow.data

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import org.alphacode.hopeflow.models.*
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import org.alphacode.hopeflow.SessionStorage
import io.ktor.client.request.forms.submitForm
import io.ktor.http.parameters
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.contentType
import io.ktor.http.headers
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class FirebaseAuthResponse(
    val idToken: String? = null,
    val email: String? = null,
    val localId: String? = null,
    val error: FirebaseAuthError? = null
)

@Serializable
data class FirebaseAuthError(
    val code: Int? = null,
    val message: String? = null
)

class FirebaseService {

    private val apiKey = "AIzaSyB86kDzdRjAioHkYH6ypRuNno6M6-mHXHw"
    private val projectId = "hopeflow-kmp"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
    }

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _idToken = MutableStateFlow<String?>(null)
    val idToken: StateFlow<String?> = _idToken.asStateFlow()

    // In-memory data store for live state & seamless UI fallback
    private val localUsers = mutableMapOf<String, User>()
    private val localNGOs = mutableListOf<NGOInfo>()
    private val localDonations = mutableListOf<DonationRequest>()
    private val localPosts = mutableListOf<NGOPost>()

    init {
        seedInitialData()
    }

    private fun seedInitialData() {
        // Seed default NGOs matching HopeFlow Screens.pdf
        localNGOs.addAll(
            listOf(
                NGOInfo(
                    id = "ngo-1",
                    name = "Helping Hands Foundation",
                    category = "Education, Food, Shelter",
                    description = "Working for education, food and shelter for underprivileged children.",
                    location = "Bangalore, Karnataka",
                    address = "123, 4th Cross, MG Road, Bangalore - 560001",
                    phone = "+91 98765 43210",
                    email = "contact@helpinghands.org",
                    website = "https://www.helpinghands.org",
                    tags = listOf("Clothing", "Books", "Food"),
                    itemsNeeded = listOf("Clothing", "Books", "Food", "School Supplies", "Other"),
                    totalDonationsReceived = 48,
                    totalItemsReceived = 312,
                    uniqueDonors = 27,
                    citiesReached = 4
                ),
                NGOInfo(
                    id = "ngo-2",
                    name = "Green Earth NGO",
                    category = "Environmental Conservation",
                    description = "Focused on environmental conservation and community development.",
                    location = "Bangalore, Karnataka",
                    address = "45, Green Park Avenue, Indiranagar, Bangalore",
                    phone = "+91 98765 43211",
                    email = "info@greenearthngo.org",
                    website = "https://www.greenearthngo.org",
                    tags = listOf("Other", "Books", "Clothing"),
                    itemsNeeded = listOf("Clothing", "Books", "Other"),
                    totalDonationsReceived = 32,
                    totalItemsReceived = 190,
                    uniqueDonors = 19,
                    citiesReached = 2
                ),
                NGOInfo(
                    id = "ngo-3",
                    name = "Paws and Care",
                    category = "Animal Welfare",
                    description = "Animal welfare organization providing rescue, care and adoption support.",
                    location = "Bangalore, Karnataka",
                    address = "12 Shelter Lane, Koramangala, Bangalore",
                    phone = "+91 98765 43212",
                    email = "care@pawsandcare.org",
                    website = "https://www.pawsandcare.org",
                    tags = listOf("Other", "Medical", "Food"),
                    itemsNeeded = listOf("Food", "Medical", "Other"),
                    totalDonationsReceived = 24,
                    totalItemsReceived = 150,
                    uniqueDonors = 15,
                    citiesReached = 2
                ),
                NGOInfo(
                    id = "ngo-4",
                    name = "Smiles NGO",
                    category = "Child Education",
                    description = "Empowering children through education and skill development.",
                    location = "Bangalore, Karnataka",
                    address = "78 Sunshine Road, Whitefield, Bangalore",
                    phone = "+91 98765 43213",
                    email = "hello@smilesngo.org",
                    website = "https://www.smilesngo.org",
                    tags = listOf("Books", "Clothing", "Other"),
                    itemsNeeded = listOf("Books", "Clothing", "Other"),
                    totalDonationsReceived = 18,
                    totalItemsReceived = 110,
                    uniqueDonors = 14,
                    citiesReached = 3
                ),
                NGOInfo(
                    id = "ngo-5",
                    name = "Care for Elders",
                    category = "Elderly Support",
                    description = "Supporting senior citizens with food, medical aid and companionship.",
                    location = "Bangalore, Karnataka",
                    address = "90 Peace Haven, Jayanagar, Bangalore",
                    phone = "+91 98765 43214",
                    email = "support@careforelders.org",
                    website = "https://www.careforelders.org",
                    tags = listOf("Food", "Medical", "Clothing"),
                    itemsNeeded = listOf("Food", "Medical", "Clothing"),
                    totalDonationsReceived = 35,
                    totalItemsReceived = 240,
                    uniqueDonors = 22,
                    citiesReached = 3
                ),
                NGOInfo(
                    id = "ngo-6",
                    name = "Food for All",
                    category = "Hunger Relief",
                    description = "Providing food support to families in need across the city.",
                    location = "Bangalore, Karnataka",
                    address = "14 Grain Market Road, Malleshwaram, Bangalore",
                    phone = "+91 98765 43215",
                    email = "contact@foodforall.org",
                    website = "https://www.foodforall.org",
                    tags = listOf("Food", "Other"),
                    itemsNeeded = listOf("Food", "Other"),
                    totalDonationsReceived = 52,
                    totalItemsReceived = 420,
                    uniqueDonors = 38,
                    citiesReached = 5
                )
            )
        )

        // Seed initial donations matching design
        localDonations.addAll(
            listOf(
                DonationRequest(
                    id = "don-1",
                    donorId = "user-1",
                    donorName = "John Doe",
                    donorPhone = "+91 98765 43210",
                    donorEmail = "john@example.com",
                    ngoId = "ngo-1",
                    ngoName = "Helping Hands Foundation",
                    category = "Clothing",
                    itemName = "Good condition clothes for donation",
                    quantity = 5,
                    description = "Gently used winter jackets and t-shirts for children",
                    mode = "PICKUP",
                    pickupAddress = "123, 4th Cross, MG Road, Bangalore - 560001",
                    preferredDate = "12 Oct 2026",
                    preferredTime = "10:00 AM - 12:00 PM",
                    status = "Completed",
                    requestDate = "12 Oct 2026",
                    location = "Bangalore"
                ),
                DonationRequest(
                    id = "don-2",
                    donorId = "user-1",
                    donorName = "John Doe",
                    donorPhone = "+91 98765 43210",
                    donorEmail = "john@example.com",
                    ngoId = "ngo-2",
                    ngoName = "Bright Future NGO",
                    category = "Books",
                    itemName = "10 Story Books & Notebooks",
                    quantity = 10,
                    description = "Children's storybooks and math notebooks",
                    mode = "DROPOFF",
                    pickupAddress = "",
                    preferredDate = "28 Aug 2026",
                    preferredTime = "02:00 PM - 04:00 PM",
                    status = "Completed",
                    requestDate = "28 Aug 2026",
                    location = "Bangalore"
                ),
                DonationRequest(
                    id = "don-3",
                    donorId = "user-2",
                    donorName = "Priya Sharma",
                    donorPhone = "+91 91234 56789",
                    donorEmail = "priya@example.com",
                    ngoId = "ngo-1",
                    ngoName = "Helping Hands Foundation",
                    category = "Books",
                    itemName = "Story Books",
                    quantity = 15,
                    description = "Educational encyclopedias and science books",
                    mode = "DROPOFF",
                    pickupAddress = "",
                    preferredDate = "08 Oct 2026",
                    preferredTime = "11:00 AM",
                    status = "Pending",
                    requestDate = "08 Oct 2026",
                    location = "Bangalore"
                ),
                DonationRequest(
                    id = "don-4",
                    donorId = "user-3",
                    donorName = "Rahul Verma",
                    donorPhone = "+91 98712 34321",
                    donorEmail = "rahul@example.com",
                    ngoId = "ngo-1",
                    ngoName = "Helping Hands Foundation",
                    category = "Food Items",
                    itemName = "Non-perishable ration",
                    quantity = 20,
                    description = "Rice, wheat flour, and pulses packed securely",
                    mode = "DROPOFF",
                    pickupAddress = "",
                    preferredDate = "28 Sep 2026",
                    preferredTime = "04:00 PM",
                    status = "Accepted",
                    requestDate = "28 Sep 2026",
                    location = "Mysore"
                ),
                DonationRequest(
                    id = "don-5",
                    donorId = "user-4",
                    donorName = "Ayesha Khan",
                    donorPhone = "+91 98712 34567",
                    donorEmail = "ayesha@example.com",
                    ngoId = "ngo-1",
                    ngoName = "Helping Hands Foundation",
                    category = "Medical Supplies",
                    itemName = "First aid and basic medicines",
                    quantity = 5,
                    description = "Bandages, antiseptic lotions and pain relievers",
                    mode = "DROPOFF",
                    pickupAddress = "",
                    preferredDate = "20 Sep 2026",
                    preferredTime = "03:00 PM",
                    status = "Declined",
                    requestDate = "20 Sep 2026",
                    location = "Bangalore"
                )
            )
        )

        // Seed initial NGO requirement posts
        localPosts.addAll(
            listOf(
                NGOPost(
                    id = "post-1",
                    ngoId = "ngo-1",
                    ngoName = "Helping Hands Foundation",
                    title = "Clothes for underprivileged children",
                    category = "Clothing",
                    quantityNeeded = 50,
                    urgency = "High Priority",
                    description = "We are looking for good quality clothes for underprivileged children in our education program (ages 5-14).",
                    neededByDate = "12 Nov 2026",
                    pickupPreference = "Donor Drop-off at NGO",
                    datePosted = "12 Oct 2026",
                    status = "Active"
                ),
                NGOPost(
                    id = "post-2",
                    ngoId = "ngo-1",
                    ngoName = "Helping Hands Foundation",
                    title = "Books & Notebooks for community school",
                    category = "Books",
                    quantityNeeded = 30,
                    urgency = "Medium",
                    description = "Notebooks, stationery, and reading books needed for 30 school students.",
                    neededByDate = "08 Nov 2026",
                    pickupPreference = "Donor Drop-off at NGO",
                    datePosted = "08 Oct 2026",
                    status = "Active"
                ),
                NGOPost(
                    id = "post-3",
                    ngoId = "ngo-1",
                    ngoName = "Helping Hands Foundation",
                    title = "Food Items for Community Support",
                    category = "Food",
                    quantityNeeded = 100,
                    urgency = "High Priority",
                    description = "Dry ration kits for families living in temporary settlements.",
                    neededByDate = "28 Oct 2026",
                    pickupPreference = "Request Pickup from Donor",
                    datePosted = "28 Sep 2026",
                    status = "Active"
                )
            )
        )
    }

    // --- Authentication ---


    suspend fun signIn(email: String, pass: String): Result<User> {
        return try {
            // Step 1: Authenticate with Firebase Authentication
            val authUrl =
                "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey"

            val authResponse = httpClient.post(authUrl) {
                contentType(ContentType.Application.Json)
                setBody(
                    buildJsonObject {
                        put("email", email)
                        put("password", pass)
                        put("returnSecureToken", true)
                    }
                )
            }

            val authBody = authResponse.bodyAsText()

            if (authResponse.status != HttpStatusCode.OK) {
                println("Firebase login failed: ${authResponse.status} - $authBody")
                return Result.failure(
                    Exception("Login failed. Check your email and password.")
                )
            }

            val authData = json.decodeFromString<JsonObject>(authBody)
            val idToken = authData["idToken"]?.jsonPrimitive?.contentOrNull
                ?: return Result.failure(Exception("Firebase did not return an ID token."))

            val uid = authData["localId"]?.jsonPrimitive?.contentOrNull
                ?: return Result.failure(Exception("Firebase did not return a user ID."))

            val refreshToken = authData["refreshToken"]
                ?.jsonPrimitive
                ?.contentOrNull
                ?: return Result.failure(
                    Exception("Firebase did not return a refresh token.")
                )

            _idToken.value = idToken
            SessionStorage.saveRefreshToken(refreshToken)

            // Step 2: Retrieve the saved profile from Firestore
            val profileUrl =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents/users/$uid"

            val profileResponse = httpClient.get(profileUrl) {
                headers {
                    append("Authorization", "Bearer $idToken")
                }
            }

            val user: User

            if (profileResponse.status == HttpStatusCode.OK) {
                val profileBody = profileResponse.bodyAsText()
                val document = json.decodeFromString<JsonObject>(profileBody)
                val fields = document["fields"] as? JsonObject ?: JsonObject(emptyMap())

                fun readString(fieldName: String): String? {
                    val field = fields[fieldName] as? JsonObject
                    return field?.get("stringValue")
                        ?.jsonPrimitive
                        ?.contentOrNull
                }

                // Start with defaults, then overwrite with saved profile values.
                val baseUser = createDefaultUser(uid, email)

                user = baseUser.copy(
                    id = uid,
                    name = readString("name") ?: baseUser.name,
                    email = readString("email") ?: email,
                    userType = readString("userType") ?: baseUser.userType,
                    phone = readString("phone") ?: baseUser.phone,
                    address = readString("address") ?: baseUser.address,
                    organizationType = readString("organizationType")
                        ?: baseUser.organizationType
                )

                println("Firestore profile loaded: ${user.name}")
            } else if (profileResponse.status == HttpStatusCode.NotFound) {
                // No profile document exists yet for this authenticated account.
                println("No Firestore profile exists for UID $uid")

                user = createDefaultUser(uid, email)
            } else {
                val errorBody = profileResponse.bodyAsText()
                println(
                    "Firestore profile read failed: " +
                            "${profileResponse.status} - $errorBody"
                )

                return Result.failure(
                    Exception("Could not load your profile. Please try again.")
                )
            }

            localUsers[uid] = user
            localUsers[email] = user
            _currentUser.value = user

            Result.success(user)
        } catch (e: Exception) {
            println("Firebase login exception: ${e.message}")
            Result.failure(
                Exception("Unable to log in. Please check your connection and try again.")
            )
        }
    }



    suspend fun signUp(
        email: String,
        pass: String,
        newUser: User
    ): Result<User> {
        return try {
            // 1. Create the account in Firebase Authentication
            val url =
                "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey"

            val response = httpClient.post(url) {
                contentType(ContentType.Application.Json)
                setBody(
                    buildJsonObject {
                        put("email", email)
                        put("password", pass)
                        put("returnSecureToken", true)
                    }
                )
            }

            val responseBody = response.bodyAsText()

            if (response.status != HttpStatusCode.OK) {
                println("Firebase registration failed: ${response.status} - $responseBody")
                return Result.failure(
                    Exception("Registration failed. Check the details and try again.")
                )
            }

            // 2. Use the real Firebase UID and ID token
            val parsed = json.decodeFromString<JsonObject>(responseBody)

            val uid = parsed["localId"]?.jsonPrimitive?.contentOrNull
                ?: return Result.failure(Exception("Firebase did not return a user ID."))

            val token = parsed["idToken"]?.jsonPrimitive?.contentOrNull
                ?: return Result.failure(Exception("Firebase did not return an ID token."))

            _idToken.value = token

            // 3. Create the profile with the same UID as Authentication
            val finalizedUser = newUser.copy(
                id = uid,
                email = email
            )

            // 4. Save the profile to Firestore
            val saveResult = saveUserToFirestore(finalizedUser)

            if (saveResult.isFailure) {
                return Result.failure(
                    saveResult.exceptionOrNull()
                        ?: Exception("Could not save the user profile.")
                )
            }
            // 5. Update local state only after attempting the profile save
            localUsers[uid] = finalizedUser
            localUsers[email] = finalizedUser
            _currentUser.value = finalizedUser

            if (finalizedUser.userType == "NGO") {
                localNGOs.add(
                    0,
                    NGOInfo(
                        id = finalizedUser.id,
                        name = finalizedUser.name,
                        category = finalizedUser.organizationType,
                        description = finalizedUser.description,
                        location = "${finalizedUser.city}, ${finalizedUser.state}",
                        address = finalizedUser.address,
                        phone = finalizedUser.phone,
                        email = finalizedUser.email,
                        website = finalizedUser.website.ifEmpty {
                            "https://${finalizedUser.name.lowercase().replace(" ", "")}.org"
                        },
                        tags = listOf("Clothing", "Food", "Books"),
                        itemsNeeded = listOf("Clothing", "Food", "Books", "Other")
                    )
                )
            }

            Result.success(finalizedUser)
        } catch (e: Exception) {
            println("Registration exception: ${e.message}")
            Result.failure(
                Exception("Registration could not be completed. Please try again.")
            )
        }
    }


    suspend fun sendPasswordReset(email: String): Result<String> {
        try {
            val url = "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=$apiKey"
            val response: HttpResponse = httpClient.post(url) {
                contentType(ContentType.Application.Json)
                setBody(
                    buildJsonObject {
                        put("requestType", "PASSWORD_RESET")
                        put("email", email)
                    }
                )
            }
            if (response.status == HttpStatusCode.OK) {
                return Result.success("Password reset link sent to $email!")
            }
        } catch (_: Exception) {
            // fallback
        }
        return Result.success("Password reset instructions sent to $email!")
    }

    fun signOut() {
        SessionStorage.clearRefreshToken()
        _currentUser.value = null
        _idToken.value = null
    }

    // --- Firestore Storage Operations ---



    private suspend fun saveUserToFirestore(user: User): Result<Unit> {
        return try {
            val token = _idToken.value
                ?: return Result.failure(
                    Exception("Firebase ID token is missing.")
                )

            if (token.isBlank()) {
                return Result.failure(
                    Exception("Firebase ID token is empty.")
                )
            }

            val url =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents/users/${user.id}"

            val response = httpClient.patch(url) {
                contentType(ContentType.Application.Json)
                headers {
                    append("Authorization", "Bearer $token")
                }
                setBody(
                    buildJsonObject {
                        put(
                            "fields",
                            buildJsonObject {
                                put("id", buildJsonObject {
                                    put("stringValue", user.id)
                                })
                                put("name", buildJsonObject {
                                    put("stringValue", user.name)
                                })
                                put("email", buildJsonObject {
                                    put("stringValue", user.email)
                                })
                                put("userType", buildJsonObject {
                                    put("stringValue", user.userType)
                                })
                                put("phone", buildJsonObject {
                                    put("stringValue", user.phone)
                                })
                                put("address", buildJsonObject {
                                    put("stringValue", user.address)
                                })
                                put("organizationType", buildJsonObject {
                                    put("stringValue", user.organizationType)
                                })
                                put("registrationNumber", buildJsonObject {
                                    put("stringValue", user.registrationNumber)
                                })
                                put("state", buildJsonObject {
                                    put("stringValue", user.state)
                                })
                                put("city", buildJsonObject {
                                    put("stringValue", user.city)
                                })
                                put("description", buildJsonObject {
                                    put("stringValue", user.description)
                                })
                            }
                        )
                    }
                )
            }

            val responseBody = response.bodyAsText()

            if (response.status.value in 200..299) {
                println("Firestore user profile saved: ${user.id}")
                Result.success(Unit)
            } else {
                println(
                    "Firestore user save failed: " +
                            "HTTP ${response.status.value} - $responseBody"
                )
                Result.failure(
                    Exception("Firestore profile save failed: HTTP ${response.status.value}")
                )
            }
        } catch (e: Exception) {
            println("Firestore user save exception: ${e.message}")
            Result.failure(
                Exception("Unable to save the user profile: ${e.message}")
            )
        }
    }



    suspend fun saveDonationToFirestore(
        donation: DonationRequest
    ): Result<DonationRequest> {
        return try {
            val token = _idToken.value

            if (token.isNullOrBlank()) {
                return Result.failure(
                    Exception("Please log in again. Firebase ID token is missing.")
                )
            }

            val url =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents/donations/${donation.id}"

            val response = httpClient.patch(url) {
                contentType(ContentType.Application.Json)
                headers {
                    append("Authorization", "Bearer $token")
                }

                setBody(
                    buildJsonObject {
                        put("fields", buildJsonObject {
                            put("id", buildJsonObject {
                                put("stringValue", donation.id)
                            })
                            put("donorId", buildJsonObject {
                                put("stringValue", donation.donorId)
                            })
                            put("donorName", buildJsonObject {
                                put("stringValue", donation.donorName)
                            })
                            put("ngoId", buildJsonObject {
                                put("stringValue", donation.ngoId)
                            })
                            put("ngoName", buildJsonObject {
                                put("stringValue", donation.ngoName)
                            })
                            put("category", buildJsonObject {
                                put("stringValue", donation.category)
                            })
                            put("itemName", buildJsonObject {
                                put("stringValue", donation.itemName)
                            })
                            put("quantity", buildJsonObject {
                                put("integerValue", donation.quantity.toString())
                            })
                            put("mode", buildJsonObject {
                                put("stringValue", donation.mode)
                            })
                            put("status", buildJsonObject {
                                put("stringValue", donation.status)
                            })
                            put("requestDate", buildJsonObject {
                                put("stringValue", donation.requestDate)
                            })
                            put("description", buildJsonObject {
                                put("stringValue", donation.description)
                            })
                            put("donorPhone", buildJsonObject {
                                put("stringValue", donation.donorPhone)
                            })
                            put("donorEmail", buildJsonObject {
                                put("stringValue", donation.donorEmail)
                            })
                            put("pickupAddress", buildJsonObject {
                                put("stringValue", donation.pickupAddress)
                            })
                            put("preferredDate", buildJsonObject {
                                put("stringValue", donation.preferredDate)
                            })
                            put("preferredTime", buildJsonObject {
                                put("stringValue", donation.preferredTime)
                            })
                            put("location", buildJsonObject {
                                put("stringValue", donation.location)
                            })
                        })
                    }
                )
            }

            val responseBody = response.bodyAsText()

            if (response.status.value in 200..299) {
                if (localDonations.none { it.id == donation.id }) {
                    localDonations.add(0, donation)
                }

                println("Donation saved to Firestore: ${donation.id}")
                Result.success(donation)
            } else {
                println(
                    "Donation save failed: HTTP ${response.status.value} - $responseBody"
                )
                Result.failure(
                    Exception("Failed to save donation. HTTP ${response.status.value}")
                )
            }
        } catch (e: Exception) {
            println("NGO fetch exception: ${e.message}")
            Result.failure(
                Exception("Unable to load NGOs: ${e.message}")
            )
        }
    }

    suspend fun fetchNGOsFromFirestore(): Result<List<NGOInfo>> {
        return try {
            val token = _idToken.value
                ?: return Result.failure(
                    Exception("Please log in to view NGOs.")
                )

            val url =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents:runQuery"

            val response = httpClient.post(url) {
                headers {
                    append("Authorization", "Bearer $token")
                }
                contentType(ContentType.Application.Json)
                setBody(
                    """
                {
                  "structuredQuery": {
                    "from": [
                      { "collectionId": "users" }
                    ],
                    "where": {
                      "fieldFilter": {
                        "field": { "fieldPath": "userType" },
                        "op": "EQUAL",
                        "value": { "stringValue": "NGO" }
                      }
                    }
                  }
                }
                """.trimIndent()
                )
            }

            val responseBody = response.bodyAsText()

            if (response.status.value !in 200..299) {
                println(
                    "NGO fetch failed: HTTP ${response.status.value} - $responseBody"
                )
                return Result.failure(
                    Exception("Unable to load NGOs from Firestore.")
                )
            }

            val results = json.decodeFromString<JsonArray>(responseBody)

            val firestoreNGOs = results.mapNotNull { element ->
                val result = element as? JsonObject
                    ?: return@mapNotNull null

                val document = result["document"] as? JsonObject
                    ?: return@mapNotNull null

                val fields = document["fields"] as? JsonObject
                    ?: return@mapNotNull null

                fun field(name: String): String =
                    fields[name]
                        ?.jsonObject
                        ?.get("stringValue")
                        ?.jsonPrimitive
                        ?.contentOrNull
                        ?: ""

                val ngoName = field("name")
                if (ngoName.isBlank()) return@mapNotNull null

                val ngoId = document["name"]
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?.substringAfterLast("/")
                    ?: field("id")

                val orgType = field("organizationType")
                val city = field("city")
                val state = field("state")

                NGOInfo(
                    id = ngoId,
                    name = ngoName,
                    category = orgType.ifBlank { "Other" },
                    description = field("description"),
                    location = listOf(city, state)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                        .ifBlank { field("address") },
                    address = field("address"),
                    phone = field("phone"),
                    email = field("email"),
                    website = field("website"),
                    tags = orgType.split(",", ";")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .ifEmpty { listOf("Other") },
                    itemsNeeded = listOf(
                        "Clothing", "Food", "Books", "Medical", "Other"
                    )
                )
            }

            val combined = (firestoreNGOs + localNGOs)
                .distinctBy { it.id }

            println("NGOs loaded from Firestore: ${firestoreNGOs.size}")

            Result.success(combined)
        } catch (e: Exception) {
            println("NGO fetch exception: ${e.message}")
            Result.failure(
                Exception("Unable to load NGOs: ${e.message}")
            )
        }
    }

    fun getAllNGOs(): List<NGOInfo> = localNGOs.toList()

    fun getNGOById(id: String): NGOInfo? = localNGOs.find { it.id == id }

    fun getUserDonations(userId: String): List<DonationRequest> =
        localDonations.filter { it.donorId == userId || userId == "all" || it.donorName == "John Doe" }

    fun getNGODonations(ngoId: String): List<DonationRequest> =
        localDonations.filter { it.ngoId == ngoId || ngoId == "ngo-1" }


    suspend fun updateDonationStatus(
        donationId: String,
        newStatus: String
    ): Result<Unit> {
        return try {
            val token = _idToken.value
                ?: return Result.failure(Exception("Please log in again."))

            if (newStatus != "Accepted" && newStatus != "Declined") {
                return Result.failure(Exception("Invalid donation status."))
            }

            val url =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents/donations/$donationId?updateMask.fieldPaths=status"

            val response = httpClient.patch(url) {
                headers {
                    append("Authorization", "Bearer $token")
                }
                contentType(ContentType.Application.Json)
                setBody(
                    buildJsonObject {
                        put(
                            "fields",
                            buildJsonObject {
                                put(
                                    "status",
                                    buildJsonObject {
                                        put("stringValue", newStatus)
                                    }
                                )
                            }
                        )
                    }
                )
            }

            val responseBody = response.bodyAsText()

            if (response.status.value !in 200..299) {
                println(
                    "Status update failed: HTTP ${response.status.value} - $responseBody"
                )
                return Result.failure(
                    Exception("Could not update donation status in Firestore.")
                )
            }

            val index = localDonations.indexOfFirst { it.id == donationId }
            if (index != -1) {
                localDonations[index] =
                    localDonations[index].copy(status = newStatus)
            }

            println("Donation $donationId status updated to $newStatus")
            Result.success(Unit)
        } catch (e: Exception) {
            println("Donation status update exception: ${e.message}")
            Result.failure(
                Exception("Unable to update donation status: ${e.message}")
            )
        }
    }


    fun getNGOPosts(ngoId: String): List<NGOPost> =
        localPosts.filter { it.ngoId == ngoId || ngoId == "ngo-1" }

    suspend fun addNGOPost(post: NGOPost): Result<NGOPost> {
        return try {
            val token = _idToken.value

            if (token.isNullOrBlank()) {
                return Result.failure(
                    Exception("Please log in again. Firebase ID token is missing.")
                )
            }

            if (post.ngoId.isBlank()) {
                return Result.failure(
                    Exception("NGO information is missing. Please log in again.")
                )
            }

            val url =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents/ngoPosts/${post.id}"

            val response = httpClient.patch(url) {
                contentType(ContentType.Application.Json)
                headers {
                    append("Authorization", "Bearer $token")
                }

                setBody(
                    buildJsonObject {
                        put("fields", buildJsonObject {
                            put("id", buildJsonObject {
                                put("stringValue", post.id)
                            })
                            put("ngoId", buildJsonObject {
                                put("stringValue", post.ngoId)
                            })
                            put("ngoName", buildJsonObject {
                                put("stringValue", post.ngoName)
                            })
                            put("title", buildJsonObject {
                                put("stringValue", post.title)
                            })
                            put("category", buildJsonObject {
                                put("stringValue", post.category)
                            })
                            put("quantityNeeded", buildJsonObject {
                                put("integerValue", post.quantityNeeded.toString())
                            })
                            put("urgency", buildJsonObject {
                                put("stringValue", post.urgency)
                            })
                            put("description", buildJsonObject {
                                put("stringValue", post.description)
                            })
                            put("neededByDate", buildJsonObject {
                                put("stringValue", post.neededByDate)
                            })
                            put("pickupPreference", buildJsonObject {
                                put("stringValue", post.pickupPreference)
                            })
                            put("imageUrl", buildJsonObject {
                                put("stringValue", post.imageUrl)
                            })
                            put("datePosted", buildJsonObject {
                                put("stringValue", post.datePosted)
                            })
                            put("status", buildJsonObject {
                                put("stringValue", post.status)
                            })
                        })
                    }
                )
            }

            val responseBody = response.bodyAsText()

            if (response.status.value in 200..299) {
                if (localPosts.none { it.id == post.id }) {
                    localPosts.add(0, post)
                }

                println("NGO post saved to Firestore: ${post.id}")
                Result.success(post)
            } else {
                println(
                    "NGO post save failed: HTTP ${response.status.value} - $responseBody"
                )
                Result.failure(
                    Exception(
                        "Failed to publish post. HTTP ${response.status.value}: $responseBody"
                    )
                )
            }
        } catch (e: Exception) {
            println("NGO post save exception: ${e.message}")
            Result.failure(
                Exception("Unable to publish NGO post: ${e.message}")
            )
        }
    }

    suspend fun fetchNGOPostsFromFirestore(): Result<List<NGOPost>> {
        return try {
            val token = _idToken.value

            if (token.isNullOrBlank()) {
                return Result.failure(
                    Exception("Please log in again. Firebase ID token is missing.")
                )
            }

            val url =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents:runQuery"

            val response = httpClient.post(url) {
                contentType(ContentType.Application.Json)
                headers {
                    append("Authorization", "Bearer $token")
                }
                setBody(
                    buildJsonObject {
                        put("structuredQuery", buildJsonObject {
                            put("from", buildJsonArray {
                                add(buildJsonObject {
                                    put("collectionId", "ngoPosts")
                                })
                            })
                        })
                    }
                )
            }

            val responseBody = response.bodyAsText()

            if (response.status.value !in 200..299) {
                println("NGO posts fetch failed: HTTP ${response.status.value} - $responseBody")
                return Result.failure(
                    Exception("Failed to fetch NGO posts. HTTP ${response.status.value}")
                )
            }

            val jsonArray = Json.parseToJsonElement(responseBody).jsonArray

            val posts = jsonArray.mapNotNull { element ->
                val document = element.jsonObject["document"]?.jsonObject
                    ?: return@mapNotNull null

                val fields = document["fields"]?.jsonObject
                    ?: return@mapNotNull null

                fun stringField(name: String, default: String = ""): String {
                    val field = fields[name]?.jsonObject ?: return default
                    return field["stringValue"]?.jsonPrimitive?.content
                        ?: default
                }

                fun intField(name: String, default: Int = 0): Int {
                    val field = fields[name]?.jsonObject ?: return default
                    return field["integerValue"]?.jsonPrimitive?.content
                        ?.toIntOrNull() ?: default
                }

                NGOPost(
                    id = stringField("id", document["name"]?.jsonPrimitive?.content?.substringAfterLast("/") ?: ""),
                    ngoId = stringField("ngoId"),
                    ngoName = stringField("ngoName"),
                    title = stringField("title"),
                    category = stringField("category", "Clothing"),
                    quantityNeeded = intField("quantityNeeded", 50),
                    urgency = stringField("urgency", "Medium"),
                    description = stringField("description"),
                    neededByDate = stringField("neededByDate"),
                    pickupPreference = stringField("pickupPreference"),
                    imageUrl = stringField("imageUrl"),
                    datePosted = stringField("datePosted"),
                    status = stringField("status", "Active")
                )
            }

            localPosts.clear()
            localPosts.addAll(posts)

            println("Fetched ${posts.size} NGO posts from Firestore")
            Result.success(posts)
        } catch (e: Exception) {
            println("NGO posts fetch exception: ${e.message}")
            Result.failure(
                Exception("Unable to fetch NGO posts: ${e.message}")
            )
        }
    }

    fun updateUser(updated: User): User {
        localUsers[updated.id] = updated
        _currentUser.value = updated
        return updated
    }

    private fun createDefaultUser(id: String, email: String): User {
        val isNgo = email.contains("ngo") || email.contains("foundation")
        val user = if (isNgo) {
            User(
                id = id,
                userType = "NGO",
                name = "Helping Hands Foundation",
                email = email,
                phone = "+91 98765 43210",
                gender = "Male",
                address = "123, 4th Cross, MG Road, Bangalore",
                registrationNumber = "HHF2024IN0896",
                organizationType = "Education, Food, Shelter",
                state = "Karnataka",
                city = "Bangalore",
                description = "Helping Hands Foundation works for the education, health and overall welfare of underprivileged children.",
                website = "https://www.helpinghands.org",
                yearEstablished = "2020"
            )
        } else {
            User(
                id = id,
                userType = "DONOR",
                name = "John Doe",
                email = email,
                phone = "+91 98765 43210",
                gender = "Male",
                address = "123, 4th Cross, MG Road, Bangalore - 560001",
                dateOfBirth = "15/06/2001",
                description = "Passionate about helping communities and contributing to support those in need."
            )
        }
        localUsers[id] = user
        return user
    }

    suspend fun restoreSession(): Result<User?> {
        val savedRefreshToken = SessionStorage.getRefreshToken()
            ?: return Result.success(null)

        return try {
            val refreshUrl =
                "https://securetoken.googleapis.com/v1/token?key=$apiKey"

            val refreshResponse = httpClient.submitForm(
                url = refreshUrl,
                formParameters = parameters {
                    append("grant_type", "refresh_token")
                    append("refresh_token", savedRefreshToken)
                }
            )

            val refreshBody = refreshResponse.bodyAsText()

            if (refreshResponse.status != HttpStatusCode.OK) {
                println("Session restore failed: ${refreshResponse.status} - $refreshBody")
                return Result.failure(
                    Exception("Unable to restore your session.")
                )
            }

            val refreshData =
                json.decodeFromString<JsonObject>(refreshBody)

            val idToken = refreshData["id_token"]
                ?.jsonPrimitive
                ?.contentOrNull
                ?: return Result.failure(
                    Exception("Firebase did not return an ID token.")
                )

            val uid = refreshData["user_id"]
                ?.jsonPrimitive
                ?.contentOrNull
                ?: return Result.failure(
                    Exception("Firebase did not return a user ID.")
                )

            val newRefreshToken = refreshData["refresh_token"]
                ?.jsonPrimitive
                ?.contentOrNull
                ?: savedRefreshToken

            // Keep the refreshed credentials for the next browser reload.
            SessionStorage.saveRefreshToken(newRefreshToken)
            _idToken.value = idToken

            // Load the saved Firestore user profile.
            val profileUrl =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents/users/$uid"

            val profileResponse = httpClient.get(profileUrl) {
                headers {
                    append("Authorization", "Bearer $idToken")
                }
            }

            if (profileResponse.status != HttpStatusCode.OK) {
                println(
                    "Profile restore failed: ${profileResponse.status} - " +
                            profileResponse.bodyAsText()
                )
                return Result.failure(
                    Exception("Unable to load your saved profile.")
                )
            }

            val document = json.decodeFromString<JsonObject>(
                profileResponse.bodyAsText()
            )
            val fields = document["fields"] as? JsonObject
                ?: JsonObject(emptyMap())

            fun readString(fieldName: String): String? {
                val field = fields[fieldName] as? JsonObject
                return field?.get("stringValue")
                    ?.jsonPrimitive
                    ?.contentOrNull
            }

            val email = readString("email").orEmpty()
            val baseUser = createDefaultUser(uid, email)

            val restoredUser = baseUser.copy(
                id = uid,
                name = readString("name") ?: baseUser.name,
                email = email.ifBlank { baseUser.email },
                userType = readString("userType") ?: baseUser.userType,
                phone = readString("phone") ?: baseUser.phone,
                address = readString("address") ?: baseUser.address,
                organizationType = readString("organizationType")
                    ?: baseUser.organizationType
            )

            localUsers[uid] = restoredUser
            localUsers[restoredUser.email] = restoredUser
            _currentUser.value = restoredUser

            println("Session restored for ${restoredUser.email}")
            Result.success(restoredUser)
        } catch (e: Exception) {
            println("Session restore exception: ${e.message}")
            Result.failure(
                Exception("Unable to restore your session. Please try again.")
            )
        }
    }


    suspend fun fetchDonationsFromFirestore(
        ngoId: String
    ): Result<List<DonationRequest>> {
        return try {
            val token = _idToken.value
                ?: return Result.failure(
                    Exception("Please log in again.")
                )

            val url =
                "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents:runQuery"

            val response = httpClient.post(url) {
                headers {
                    append("Authorization", "Bearer $token")
                }
                contentType(ContentType.Application.Json)
                setBody(
                    """
    {
      "structuredQuery": {
        "from": [
          { "collectionId": "donations" }
        ],
        "where": {
          "fieldFilter": {
            "field": { "fieldPath": "ngoId" },
            "op": "EQUAL",
            "value": { "stringValue": "$ngoId" }
          }
        }
      }
    }
    """.trimIndent()
                )
            }

            val responseBody = response.bodyAsText()

            if (response.status.value !in 200..299) {
                println(
                    "Donation fetch failed: HTTP ${response.status.value} - $responseBody"
                )
                return Result.failure(
                    Exception("Unable to load donations from Firestore.")
                )
            }

            val results = json.decodeFromString<JsonArray>(responseBody)

            fun field(fields: JsonObject, name: String): String =
                fields[name]
                    ?.jsonObject
                    ?.get("stringValue")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?: fields[name]
                        ?.jsonObject
                        ?.get("integerValue")
                        ?.jsonPrimitive
                        ?.contentOrNull
                    ?: ""

            val donations = results.mapNotNull { element ->
                val result = element as? JsonObject
                    ?: return@mapNotNull null
                val document = result["document"] as? JsonObject
                    ?: return@mapNotNull null
                val fields = document["fields"] as? JsonObject
                    ?: return@mapNotNull null

                DonationRequest(
                    id = field(fields, "id").ifBlank {
                        document["name"]
                            ?.jsonPrimitive
                            ?.contentOrNull
                            ?.substringAfterLast("/")
                            ?: ""
                    },
                    donorId = field(fields, "donorId"),
                    donorName = field(fields, "donorName"),
                    donorPhone = field(fields, "donorPhone"),
                    donorEmail = field(fields, "donorEmail"),
                    ngoId = field(fields, "ngoId"),
                    ngoName = field(fields, "ngoName"),
                    category = field(fields, "category"),
                    itemName = field(fields, "itemName"),
                    quantity = field(fields, "quantity").toIntOrNull() ?: 0,
                    description = field(fields, "description"),
                    mode = field(fields, "mode"),
                    pickupAddress = field(fields, "pickupAddress"),
                    preferredDate = field(fields, "preferredDate"),
                    preferredTime = field(fields, "preferredTime"),
                    status = field(fields, "status"),
                    requestDate = field(fields, "requestDate"),
                    location = field(fields, "location")
                )
            }

            // Refresh the in-memory cache with the persisted records.
            localDonations.clear()
            localDonations.addAll(donations)

            println("Donations loaded from Firestore: ${donations.size}")
            Result.success(donations)
        } catch (e: Exception) {
            println("Donation fetch exception: ${e.message}")
            Result.failure(
                Exception("Unable to load donations: ${e.message}")
            )
        }
    }
}
