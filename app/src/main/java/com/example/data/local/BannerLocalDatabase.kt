package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.BannerAspectRatio
import com.example.model.BannerFormData
import com.example.model.BannerProjectDomain
import com.example.model.BengaliFontOption
import com.example.model.CanvasLayer
import com.example.model.EnglishFontOption
import com.example.model.MedicalCategory
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "banner_projects")
data class BannerProjectEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val category: String,
    val aspectRatio: String,
    val clinicName: String,
    val doctorName: String,
    val qualifications: String,
    val registrationNo: String,
    val scheduleText: String,
    val contactText: String,
    val addressText: String,
    val treatmentsText: String,
    val specialtyField1: String,
    val specialtyField2: String,
    val themeColorHex: String,
    val accentColorHex: String,
    val backgroundColorHex: String,
    val bengaliFont: String,
    val englishFont: String,
    val encodedLayersBlob: String, // Double-newline separated encoded layer strings
    val syncedToCloud: Boolean,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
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
        val rawLayers = encodedLayersBlob
            .split("\n---\n")
            .filter { it.isNotBlank() }
            .mapNotNull { CanvasLayer.decodeFromConfigString(it) }
            .sortedBy { it.zIndex }
            .ifEmpty {
                if (ratio == BannerAspectRatio.PRESCRIPTION_HEADER) {
                    com.example.engine.MedicalTemplateFactory.buildPrescriptionHeaderLayers(
                        form = form,
                        themeHex = themeColorHex,
                        accentHex = accentColorHex,
                        bnFont = bnFont,
                        enFont = enFont
                    )
                } else {
                    com.example.engine.MedicalTemplateFactory.buildDefaultLayersForCategory(
                        category = cat,
                        form = form,
                        themeHex = themeColorHex,
                        accentHex = accentColorHex,
                        bnFont = bnFont,
                        enFont = enFont
                    )
                }
            }
        val restoredLayers = com.example.engine.MedicalTemplateFactory.applyFormToLayers(rawLayers, form)

        return BannerProjectDomain(
            id = id,
            userId = userId,
            title = title,
            category = cat,
            aspectRatio = ratio,
            formData = form,
            themeColorHex = themeColorHex,
            accentColorHex = accentColorHex,
            backgroundColorHex = backgroundColorHex,
            bengaliFont = bnFont,
            englishFont = enFont,
            layers = restoredLayers,
            syncedToCloud = syncedToCloud,
            createdAtEpochMs = createdAtEpochMs,
            updatedAtEpochMs = updatedAtEpochMs
        )
    }

    companion object {
        fun fromDomain(domain: BannerProjectDomain): BannerProjectEntity {
            val blob = domain.layers
                .take(30)
                .joinToString("\n---\n") { it.encodeToConfigString() }
            return BannerProjectEntity(
                id = domain.id,
                userId = domain.userId,
                title = domain.title.take(150).ifBlank { "Untitled Medical Banner" },
                category = domain.category.name,
                aspectRatio = domain.aspectRatio.name,
                clinicName = domain.formData.clinicName.take(200),
                doctorName = domain.formData.doctorName.take(200),
                qualifications = domain.formData.qualifications.take(400),
                registrationNo = domain.formData.registrationNo.take(120),
                scheduleText = domain.formData.scheduleText.take(400),
                contactText = domain.formData.contactText.take(250),
                addressText = domain.formData.addressText.take(300),
                treatmentsText = domain.formData.treatmentsText.take(800),
                specialtyField1 = domain.formData.specialtyField1.take(400),
                specialtyField2 = domain.formData.specialtyField2.take(400),
                themeColorHex = domain.themeColorHex.take(20),
                accentColorHex = domain.accentColorHex.take(20),
                backgroundColorHex = domain.backgroundColorHex.take(20),
                bengaliFont = domain.bengaliFont.name,
                englishFont = domain.englishFont.name,
                encodedLayersBlob = blob,
                syncedToCloud = domain.syncedToCloud,
                createdAtEpochMs = domain.createdAtEpochMs,
                updatedAtEpochMs = domain.updatedAtEpochMs
            )
        }
    }
}

@Dao
interface BannerProjectDao {
    @Query("SELECT * FROM banner_projects WHERE userId = :userId ORDER BY updatedAtEpochMs DESC")
    fun observeBannersForUser(userId: String): Flow<List<BannerProjectEntity>>

    @Query("SELECT * FROM banner_projects WHERE userId = :userId AND syncedToCloud = 0")
    suspend fun getUnsyncedBannersForUser(userId: String): List<BannerProjectEntity>

    @Query("SELECT COUNT(*) FROM banner_projects WHERE userId = :userId")
    suspend fun countBannersForUser(userId: String): Int

    @Query("SELECT * FROM banner_projects WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getBannerById(id: String, userId: String): BannerProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBanner(entity: BannerProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBanners(entities: List<BannerProjectEntity>)

    @Query("DELETE FROM banner_projects WHERE id = :id AND userId = :userId")
    suspend fun deleteBannerById(id: String, userId: String)
}

@Database(entities = [BannerProjectEntity::class], version = 1, exportSchema = false)
abstract class MedBannerRoomDatabase : RoomDatabase() {
    abstract fun bannerProjectDao(): BannerProjectDao

    companion object {
        @Volatile
        private var INSTANCE: MedBannerRoomDatabase? = null

        fun getInstance(context: Context): MedBannerRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MedBannerRoomDatabase::class.java,
                    "medbanner_offline_cache.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
