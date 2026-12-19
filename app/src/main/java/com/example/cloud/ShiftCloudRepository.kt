package com.example.cloud

import android.content.Context
import com.example.R
import com.example.game.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ShiftCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfileDoc> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated UID mismatch." }
        val docRef = db.collection("users").document(uid)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: defaultProfile(uid)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePublicLeaderboard(userId: String): Flow<List<LeaderboardEntryDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Authenticated UID mismatch." }
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserInitialized(displayName: String?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val userRef = db.collection("users").document(uid)
        return try {
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val safeName = sanitizeBadgeName(displayName)
                userRef.set(createUserPayload(uid, safeName)).await()
            }
            val lbRef = db.collection("leaderboard").document(uid)
            val lbSnap = lbRef.get().await()
            if (!lbSnap.exists()) {
                val safeName = sanitizeBadgeName(displayName)
                lbRef.set(createLeaderboardPayload(uid, safeName)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomization(
        profile: UserProfileDoc,
        favoriteShop: ShopType
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val userRef = db.collection("users").document(uid)
        val lbRef = db.collection("leaderboard").document(uid)
        return try {
            val cleanBadge = sanitizeBadgeName(profile.badgeName)
            val updates = mapOf(
                "badgeName" to cleanBadge,
                "language" to profile.appLanguage().code,
                "skinToneIndex" to profile.skinToneIndex.coerceIn(0L, 5L),
                "hairStyleIndex" to profile.hairStyleIndex.coerceIn(0L, 4L),
                "hairColorIndex" to profile.hairColorIndex.coerceIn(0L, 5L),
                "accessoryIndex" to profile.accessoryIndex.coerceIn(0L, 4L),
                "uniformColorIndex" to profile.uniformColorIndex.coerceIn(0L, 5L),
                "electronicsName" to sanitizeShopName(profile.electronicsName, ShopType.ELECTRONICS),
                "electronicsTheme" to profile.electronicsTheme.coerceIn(0L, 2L),
                "clothingName" to sanitizeShopName(profile.clothingName, ShopType.CLOTHING),
                "clothingTheme" to profile.clothingTheme.coerceIn(0L, 2L),
                "restaurantName" to sanitizeShopName(profile.restaurantName, ShopType.RESTAURANT),
                "restaurantTheme" to profile.restaurantTheme.coerceIn(0L, 2L),
                "accessoriesName" to sanitizeShopName(profile.accessoriesName, ShopType.ACCESSORIES),
                "accessoriesTheme" to profile.accessoriesTheme.coerceIn(0L, 2L),
                "supermarketName" to sanitizeShopName(profile.supermarketName, ShopType.SUPERMARKET),
                "supermarketTheme" to profile.supermarketTheme.coerceIn(0L, 2L),
                "pharmacyName" to sanitizeShopName(profile.pharmacyName, ShopType.PHARMACY),
                "pharmacyTheme" to profile.pharmacyTheme.coerceIn(0L, 2L),
                "tobacconistName" to sanitizeShopName(profile.tobacconistName, ShopType.TOBACCONIST),
                "tobacconistTheme" to profile.tobacconistTheme.coerceIn(0L, 2L),
                "cafeName" to sanitizeShopName(profile.cafeName, ShopType.CAFE),
                "cafeTheme" to profile.cafeTheme.coerceIn(0L, 2L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (userRef.get().await().exists()) {
                userRef.update(updates).await()
            } else {
                userRef.set(createUserPayload(uid, cleanBadge) + updates).await()
            }

            val favName = sanitizeShopName(profile.shopName(favoriteShop), favoriteShop)
            val lbAvatarUpdates = mapOf(
                "badgeName" to cleanBadge,
                "skinToneIndex" to profile.skinToneIndex.coerceIn(0L, 5L),
                "hairStyleIndex" to profile.hairStyleIndex.coerceIn(0L, 4L),
                "hairColorIndex" to profile.hairColorIndex.coerceIn(0L, 5L),
                "accessoryIndex" to profile.accessoryIndex.coerceIn(0L, 4L),
                "uniformColorIndex" to profile.uniformColorIndex.coerceIn(0L, 5L),
                "favoriteShop" to favoriteShop.name,
                "favoriteShopName" to favName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (lbRef.get().await().exists()) {
                lbRef.update(lbAvatarUpdates).await()
            } else {
                lbRef.set(createLeaderboardPayload(uid, cleanBadge) + lbAvatarUpdates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(language: AppLanguage): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val userRef = db.collection("users").document(uid)
        return try {
            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "language" to language.code,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.set(createUserPayload(uid, sanitizeBadgeName(auth.currentUser?.displayName)) + mapOf("language" to language.code)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateSettings(soundEnabled: Boolean, hapticsEnabled: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val userRef = db.collection("users").document(uid)
        return try {
            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "soundEnabled" to soundEnabled,
                        "hapticsEnabled" to hapticsEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleWishlistedPerk(perkId: String, currentList: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val userRef = db.collection("users").document(uid)
        return try {
            val next = if (perkId in currentList) {
                currentList - perkId
            } else {
                (currentList + perkId).distinct().take(10)
            }
            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "wishlistedPerks" to next,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordCompletedShift(
        shop: ShopType,
        shopDisplayName: String,
        score: Int,
        ejectedCount: Int,
        newlyUnlockedQuoteIds: List<String>,
        currentProfile: UserProfileDoc
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val userRef = db.collection("users").document(uid)
        val lbRef = db.collection("leaderboard").document(uid)
        val safeScore = score.coerceIn(0, 999999).toLong()
        val safeEjected = ejectedCount.coerceIn(0, 5000).toLong()
        val cleanShopName = sanitizeShopName(shopDisplayName, shop)

        return try {
            // 1. Update private user stats & unlocked quotes
            val mergedQuotes = (currentProfile.unlockedQuoteIds + newlyUnlockedQuoteIds)
                .distinct()
                .take(120)
            val newTotalEjected = (currentProfile.totalEjected + safeEjected).coerceAtMost(1000000L)
            val newGamesPlayed = (currentProfile.gamesPlayed + 1L).coerceAtMost(1000000L)

            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "unlockedQuoteIds" to mergedQuotes,
                        "totalEjected" to newTotalEjected,
                        "gamesPlayed" to newGamesPlayed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.set(
                    createUserPayload(uid, sanitizeBadgeName(currentProfile.badgeName)) + mapOf(
                        "unlockedQuoteIds" to mergedQuotes,
                        "totalEjected" to newTotalEjected,
                        "gamesPlayed" to newGamesPlayed
                    )
                ).await()
            }

            // 2. Update public leaderboard entry preserving exact 8-shop sum invariant
            val lbSnap = lbRef.get().await()
            val existingLb = if (lbSnap.exists()) {
                lbSnap.toObject(LeaderboardEntryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null

            val bElec = maxOf(existingLb?.bestElectronics ?: 0L, if (shop == ShopType.ELECTRONICS) safeScore else 0L)
            val bCloth = maxOf(existingLb?.bestClothing ?: 0L, if (shop == ShopType.CLOTHING) safeScore else 0L)
            val bRest = maxOf(existingLb?.bestRestaurant ?: 0L, if (shop == ShopType.RESTAURANT) safeScore else 0L)
            val bAcc = maxOf(existingLb?.bestAccessories ?: 0L, if (shop == ShopType.ACCESSORIES) safeScore else 0L)
            val bSuper = maxOf(existingLb?.bestSupermarket ?: 0L, if (shop == ShopType.SUPERMARKET) safeScore else 0L)
            val bPharm = maxOf(existingLb?.bestPharmacy ?: 0L, if (shop == ShopType.PHARMACY) safeScore else 0L)
            val bTob = maxOf(existingLb?.bestTobacconist ?: 0L, if (shop == ShopType.TOBACCONIST) safeScore else 0L)
            val bCafe = maxOf(existingLb?.bestCafe ?: 0L, if (shop == ShopType.CAFE) safeScore else 0L)
            val total = bElec + bCloth + bRest + bAcc + bSuper + bPharm + bTob + bCafe

            val lbScoreFields = mapOf(
                "favoriteShop" to shop.name,
                "favoriteShopName" to cleanShopName,
                "bestElectronics" to bElec,
                "bestClothing" to bCloth,
                "bestRestaurant" to bRest,
                "bestAccessories" to bAcc,
                "bestSupermarket" to bSuper,
                "bestPharmacy" to bPharm,
                "bestTobacconist" to bTob,
                "bestCafe" to bCafe,
                "totalScore" to total,
                "totalEjected" to newTotalEjected,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (existingLb != null) {
                lbRef.update(lbScoreFields).await()
            } else {
                val base = createLeaderboardPayload(uid, sanitizeBadgeName(currentProfile.badgeName))
                lbRef.set(
                    base + mapOf(
                        "skinToneIndex" to currentProfile.skinToneIndex.coerceIn(0L, 5L),
                        "hairStyleIndex" to currentProfile.hairStyleIndex.coerceIn(0L, 4L),
                        "hairColorIndex" to currentProfile.hairColorIndex.coerceIn(0L, 5L),
                        "accessoryIndex" to currentProfile.accessoryIndex.coerceIn(0L, 4L),
                        "uniformColorIndex" to currentProfile.uniformColorIndex.coerceIn(0L, 5L)
                    ) + lbScoreFields
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, lbRef.path)
            Result.failure(e)
        }
    }

    private fun defaultProfile(uid: String): UserProfileDoc = UserProfileDoc(
        userId = uid,
        badgeName = sanitizeBadgeName(auth.currentUser?.displayName)
    )

    private fun sanitizeBadgeName(raw: String?): String {
        val cleaned = (raw ?: "").trim().take(24)
        return if (cleaned.isEmpty()) "Commesso" else cleaned
    }

    private fun sanitizeShopName(raw: String?, shop: ShopType): String {
        val cleaned = (raw ?: "").trim().take(28)
        return if (cleaned.isEmpty()) shop.defaultNameIt else cleaned
    }

    private fun createUserPayload(uid: String, badgeName: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "badgeName" to badgeName,
        "language" to "IT",
        "skinToneIndex" to 1L,
        "hairStyleIndex" to 0L,
        "hairColorIndex" to 0L,
        "accessoryIndex" to 0L,
        "uniformColorIndex" to 0L,
        "electronicsName" to ShopType.ELECTRONICS.defaultNameIt,
        "electronicsTheme" to 0L,
        "clothingName" to ShopType.CLOTHING.defaultNameIt,
        "clothingTheme" to 0L,
        "restaurantName" to ShopType.RESTAURANT.defaultNameIt,
        "restaurantTheme" to 0L,
        "accessoriesName" to ShopType.ACCESSORIES.defaultNameIt,
        "accessoriesTheme" to 0L,
        "supermarketName" to ShopType.SUPERMARKET.defaultNameIt,
        "supermarketTheme" to 0L,
        "pharmacyName" to ShopType.PHARMACY.defaultNameIt,
        "pharmacyTheme" to 0L,
        "tobacconistName" to ShopType.TOBACCONIST.defaultNameIt,
        "tobacconistTheme" to 0L,
        "cafeName" to ShopType.CAFE.defaultNameIt,
        "cafeTheme" to 0L,
        "unlockedQuoteIds" to emptyList<String>(),
        "wishlistedPerks" to emptyList<String>(),
        "totalEjected" to 0L,
        "gamesPlayed" to 0L,
        "soundEnabled" to true,
        "hapticsEnabled" to true,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun createLeaderboardPayload(uid: String, badgeName: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "visibility" to "public",
        "badgeName" to badgeName,
        "skinToneIndex" to 1L,
        "hairStyleIndex" to 0L,
        "hairColorIndex" to 0L,
        "accessoryIndex" to 0L,
        "uniformColorIndex" to 0L,
        "favoriteShop" to ShopType.ELECTRONICS.name,
        "favoriteShopName" to ShopType.ELECTRONICS.defaultNameIt,
        "bestElectronics" to 0L,
        "bestClothing" to 0L,
        "bestRestaurant" to 0L,
        "bestAccessories" to 0L,
        "bestSupermarket" to 0L,
        "bestPharmacy" to 0L,
        "bestTobacconist" to 0L,
        "bestCafe" to 0L,
        "totalScore" to 0L,
        "totalEjected" to 0L,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
