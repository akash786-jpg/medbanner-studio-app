package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.local.BannerProjectDao
import com.example.data.local.BannerProjectEntity
import com.example.data.local.MedBannerRoomDatabase
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.engine.MedicalTemplateFactory
import com.example.model.BannerAspectRatio
import com.example.model.BannerFormData
import com.example.model.BannerProjectDomain
import com.example.model.BengaliFontOption
import com.example.model.CanvasLayer
import com.example.model.EnglishFontOption
import com.example.model.MedicalCategory
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Canonical Firestore DTO matching `/users/{userId}/banners/{bannerId}` in `firestore.rules` 1:1.
 * NEVER stores `"id"` as a field inside the document map because `@DocumentId` is used.
 */
@Keep
@IgnoreExtraProperties
data class BannerProjectFirestoreDto(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "GENERAL_PHYSICIAN",
    val aspectRatio: String = "CHAMBER_SIGNBOARD",
    val clinicName: String = "",
    val doctorName: String = "",
    val qualifications: String = "",
    val registrationNo: String = "",
    val scheduleText: String = "",
    val contactText: String = "",
    val addressText: String = "",
    val treatmentsText: String = "",
    val specialtyField1: String = "",
    val specialtyField2: String = "",
    val themeColorHex: String = "#00796B",
    val accentColorHex: String = "#E53935",
    val backgroundColorHex: String = "#F4FBF9",
    val bengaliFont: String = "HIND_SILIGURI",
    val englishFont: String = "PLUS_JAKARTA_SANS",
    val layerConfigs: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): BannerProjectDomain {
        val cat = MedicalCategory.fromNameSafe(category)
        val ratio = BannerAspectRatio.fromNameSafe(aspectRatio)
        val bnFont = BengaliFontOption.fromNameSafe(bengaliFont)
        val enFont = EnglishFontOption.fromNameSafe(englishFont)
        val form = BannerFormData(
            clinicName = clinicName,
            doctorName = doctorName,
            qualifications = qualifications,
            registrationNo = registrationNo,
            scheduleText = scheduleText,
            contactText = contactText,
            addressText = addressText,
            treatmentsText = treatmentsText,
            specialtyField1 = specialtyField1,
            specialtyField2 = specialtyField2
        )
        val rawLayers = layerConfigs
            .mapNotNull { CanvasLayer.decodeFromConfigString(it) }
            .sortedBy { it.zIndex }
            .ifEmpty {
                if (ratio == BannerAspectRatio.PRESCRIPTION_HEADER) {
                    MedicalTemplateFactory.buildPrescriptionHeaderLayers(
                        form = form,
                        themeHex = themeColorHex,
                        accentHex = accentColorHex,
                        bnFont = bnFont,
                        enFont = enFont
                    )
                } else {
                    MedicalTemplateFactory.buildDefaultLayersForCategory(
                        category = cat,
                        form = form,
                        themeHex = themeColorHex,
                        accentHex = accentColorHex,
                        bnFont = bnFont,
                        enFont = enFont
                    )
                }
            }
        val restoredLayers = MedicalTemplateFactory.applyFormToLayers(rawLayers, form)

        val createdMs = createdAt?.toDate()?.time ?: System.currentTimeMillis()
        val updatedMs = updatedAt?.toDate()?.time ?: createdMs

        return BannerProjectDomain(
            id = id,
            userId = userId,
            title = title.ifBlank { cat.titleBn },
            category = cat,
            aspectRatio = ratio,
            formData = form,
            themeColorHex = themeColorHex,
            accentColorHex = accentColorHex,
            backgroundColorHex = backgroundColorHex,
            bengaliFont = bnFont,
            englishFont = enFont,
            layers = restoredLayers,
            syncedToCloud = true,
            createdAtEpochMs = createdMs,
            updatedAtEpochMs = updatedMs
        )
    }
}

class BannerProjectRepository(
    private val db: FirebaseFirestore,
    private val dao: BannerProjectDao,
    private val auth: FirebaseAuth = Firebase.auth
) {
    // Convenience constructor resolving the named Firestore database ID and local Room database
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        dao = MedBannerRoomDatabase.getInstance(context.applicationContext).bannerProjectDao()
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeDocumentId(rawId: String): String {
        val cleaned = rawId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "banner_${System.currentTimeMillis()}" }
    }

    /**
     * Observes the offline-first local Room cache for rapid zero-latency access.
     */
    fun observeLocalCachedBanners(userId: String): Flow<List<BannerProjectDomain>> {
        return dao.observeBannersForUser(userId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    /**
     * Seeds initial bilingual starter templates for all 6 medical categories into the local Room cache
     * if the user has no cached projects yet.
     */
    suspend fun seedInitialTemplatesIfEmpty(userId: String) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        if (userId.isBlank()) return@withContext
        val existingCount = dao.countBannersForUser(userId)
        if (existingCount == 0) {
            val starters = MedicalCategory.entries.mapIndexed { index, category ->
                val ratio = when (index % 3) {
                    0 -> BannerAspectRatio.CHAMBER_SIGNBOARD
                    1 -> BannerAspectRatio.SOCIAL_LANDSCAPE
                    else -> BannerAspectRatio.PRESCRIPTION_HEADER
                }
                val domain = MedicalTemplateFactory.createStarterProject(
                    category = category,
                    userId = userId,
                    aspectRatio = ratio,
                    projectId = "starter_${category.name.lowercase()}"
                )
                BannerProjectEntity.fromDomain(domain)
            }
            dao.upsertBanners(starters)
        }
    }

    /**
     * Real-time Firestore listener on `/users/{userId}/banners` using first-party `snapshots()`
     * with `ServerTimestampBehavior.ESTIMATE`. Automatically caches incoming cloud documents
     * into the local Room database for offline access.
     */
    fun observeAndSyncCloudBanners(): Flow<List<BannerProjectDomain>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/banners"
        emitAll(
            db.collection("users").document(uid).collection("banners")
                .snapshots()
                .map { snapshot ->
                    val dtos = snapshot.toObjects(
                        BannerProjectFirestoreDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    val domains = dtos.map { it.toDomain() }
                    if (domains.isNotEmpty()) {
                        // Timestamp-aware merge: never overwrite a newer unsynced local offline draft
                        val entitiesToUpsert = domains.mapNotNull { cloudDomain ->
                            val localExisting = dao.getBannerById(cloudDomain.id, uid)
                            if (localExisting != null &&
                                !localExisting.syncedToCloud &&
                                localExisting.updatedAtEpochMs > cloudDomain.updatedAtEpochMs
                            ) {
                                null
                            } else {
                                BannerProjectEntity.fromDomain(cloudDomain.copy(syncedToCloud = true))
                            }
                        }
                        if (entitiesToUpsert.isNotEmpty()) {
                            dao.upsertBanners(entitiesToUpsert)
                        }
                    }
                    domains
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Creates or updates a banner project: writes immediately to local Room cache for offline speed,
     * then writes to Firestore `/users/{uid}/banners/{bannerId}` with strict schema parity.
     */
    suspend fun saveAndSyncBanner(project: BannerProjectDomain): Result<BannerProjectDomain> {
        val safeDocId = sanitizeDocumentId(project.id)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/banners/$safeDocId"
        return try {
            val uid = requireUserId()
            val normalizedProject = project.copy(
                id = safeDocId,
                userId = uid,
                title = project.title.trim().take(150).ifBlank { project.category.titleBn },
                updatedAtEpochMs = System.currentTimeMillis()
            )

            // 1. Write immediately to local Room cache (offline-first)
            dao.upsertBanner(BannerProjectEntity.fromDomain(normalizedProject.copy(syncedToCloud = false)))

            // 2. Prepare Firestore payload strictly adhering to `isValidBannerProject` in firestore.rules
            val encodedLayerList = normalizedProject.layers
                .take(30)
                .map { it.encodeToConfigString() }

            val docRef = db.collection("users").document(uid).collection("banners").document(safeDocId)
            docPath = docRef.path

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                // Partial update preserving immutable `userId` and `createdAt`
                val updatePayload = mapOf(
                    "title" to normalizedProject.title.take(150),
                    "category" to normalizedProject.category.name,
                    "aspectRatio" to normalizedProject.aspectRatio.name,
                    "clinicName" to normalizedProject.formData.clinicName.take(200),
                    "doctorName" to normalizedProject.formData.doctorName.take(200),
                    "qualifications" to normalizedProject.formData.qualifications.take(400),
                    "registrationNo" to normalizedProject.formData.registrationNo.take(120),
                    "scheduleText" to normalizedProject.formData.scheduleText.take(400),
                    "contactText" to normalizedProject.formData.contactText.take(250),
                    "addressText" to normalizedProject.formData.addressText.take(300),
                    "treatmentsText" to normalizedProject.formData.treatmentsText.take(800),
                    "specialtyField1" to normalizedProject.formData.specialtyField1.take(400),
                    "specialtyField2" to normalizedProject.formData.specialtyField2.take(400),
                    "themeColorHex" to normalizedProject.themeColorHex.take(20).ifBlank { "#00796B" },
                    "accentColorHex" to normalizedProject.accentColorHex.take(20).ifBlank { "#E53935" },
                    "backgroundColorHex" to normalizedProject.backgroundColorHex.take(20).ifBlank { "#F4FBF9" },
                    "bengaliFont" to normalizedProject.bengaliFont.name,
                    "englishFont" to normalizedProject.englishFont.name,
                    "layerConfigs" to encodedLayerList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            } else {
                // Full create payload with all 22 required keys (NEVER include @DocumentId "id")
                val createPayload = mapOf(
                    "userId" to uid,
                    "title" to normalizedProject.title.take(150),
                    "category" to normalizedProject.category.name,
                    "aspectRatio" to normalizedProject.aspectRatio.name,
                    "clinicName" to normalizedProject.formData.clinicName.take(200),
                    "doctorName" to normalizedProject.formData.doctorName.take(200),
                    "qualifications" to normalizedProject.formData.qualifications.take(400),
                    "registrationNo" to normalizedProject.formData.registrationNo.take(120),
                    "scheduleText" to normalizedProject.formData.scheduleText.take(400),
                    "contactText" to normalizedProject.formData.contactText.take(250),
                    "addressText" to normalizedProject.formData.addressText.take(300),
                    "treatmentsText" to normalizedProject.formData.treatmentsText.take(800),
                    "specialtyField1" to normalizedProject.formData.specialtyField1.take(400),
                    "specialtyField2" to normalizedProject.formData.specialtyField2.take(400),
                    "themeColorHex" to normalizedProject.themeColorHex.take(20).ifBlank { "#00796B" },
                    "accentColorHex" to normalizedProject.accentColorHex.take(20).ifBlank { "#E53935" },
                    "backgroundColorHex" to normalizedProject.backgroundColorHex.take(20).ifBlank { "#F4FBF9" },
                    "bengaliFont" to normalizedProject.bengaliFont.name,
                    "englishFont" to normalizedProject.englishFont.name,
                    "layerConfigs" to encodedLayerList,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            }

            val syncedDomain = normalizedProject.copy(syncedToCloud = true)
            dao.upsertBanner(BannerProjectEntity.fromDomain(syncedDomain))
            Result.success(syncedDomain)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Saves only to local Room cache (instant auto-save on keystrokes without network chatter).
     */
    suspend fun saveLocalDraftOnly(project: BannerProjectDomain) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: project.userId
        val safeDocId = sanitizeDocumentId(project.id)
        val entity = BannerProjectEntity.fromDomain(
            project.copy(
                id = safeDocId,
                userId = uid,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        dao.upsertBanner(entity)
    }

    /**
     * Pushes all unsynced local Room drafts for the signed-in user to Firestore.
     * Returns the count of successfully synced projects.
     */
    suspend fun syncAllPendingLocalBanners(): Result<Int> {
        return try {
            val uid = requireUserId()
            val pending = dao.getUnsyncedBannersForUser(uid)
            var syncedCount = 0
            for (entity in pending) {
                val res = saveAndSyncBanner(entity.toDomain())
                if (res.isSuccess) syncedCount++
            }
            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deletes a banner project from both local Room cache and Firestore cloud storage.
     */
    suspend fun deleteBannerProject(bannerId: String): Result<Unit> {
        val safeDocId = sanitizeDocumentId(bannerId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/banners/$safeDocId"
        return try {
            val uid = requireUserId()
            require(safeDocId.isNotBlank()) { "Banner ID must not be blank for delete" }
            dao.deleteBannerById(safeDocId, uid)
            val docRef = db.collection("users").document(uid).collection("banners").document(safeDocId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
