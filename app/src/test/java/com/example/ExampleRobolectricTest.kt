package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.engine.BilingualTypographyEngine
import com.example.engine.MedicalTemplateFactory
import com.example.model.BannerAspectRatio
import com.example.model.BengaliFontOption
import com.example.model.CanvasLayer
import com.example.model.EnglishFontOption
import com.example.model.LayerBindingKey
import com.example.model.MedicalCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context matches MedBanner Studio`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MedBanner Studio", appName)
    }

    @Test
    fun `all 6 medical categories create valid templates with real-time form binding and layer roundtrip`() {
        assertEquals(6, MedicalCategory.entries.size)
        for (category in MedicalCategory.entries) {
            val project = MedicalTemplateFactory.createStarterProject(
                category = category,
                userId = "test_uid",
                aspectRatio = BannerAspectRatio.CHAMBER_SIGNBOARD
            )
            assertTrue(project.layers.size in 1..30)

            // Verify real-time Smart Form update propagates to bound doctor name layer
            val updatedForm = project.formData.copy(
                doctorName = "ডাঃ রাশেদ করিম (Dr. Rashed Karim)"
            )
            val reboundLayers = MedicalTemplateFactory.applyFormToLayers(project.layers, updatedForm)
            val doctorLayer = reboundLayers.firstOrNull { it.bindingKey == LayerBindingKey.DOCTOR_NAME }
            assertNotNull(doctorLayer)
            assertEquals("ডাঃ রাশেদ করিম (Dr. Rashed Karim)", doctorLayer?.customText)

            // Verify layer config encoding stays within Firestore rules 600-char limit and round-trips cleanly
            for (layer in reboundLayers) {
                val encoded = layer.encodeToConfigString()
                assertTrue("Encoded layer exceeds 600 char Firestore rule bound", encoded.length <= 600)
                val decoded = CanvasLayer.decodeFromConfigString(encoded)
                assertNotNull(decoded)
                assertEquals(layer.layerId, decoded?.layerId)
                assertEquals(layer.bindingKey, decoded?.bindingKey)
                assertEquals(layer.type, decoded?.type)
            }
        }
    }

    @Test
    fun `bilingual typography engine detects Bengali and English scripts and builds spans`() {
        val mixedText = "ডাঃ মাহমুদুল হাসান (MBBS, FCPS - Medicine)"
        assertTrue(BilingualTypographyEngine.containsBengaliScript(mixedText))
        assertTrue(BilingualTypographyEngine.containsEnglishScript(mixedText))
        assertFalse(BilingualTypographyEngine.containsBengaliScript("Cardiology Diagnostics"))

        val annotated = BilingualTypographyEngine.buildBilingualAnnotatedString(
            text = mixedText,
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.PLUS_JAKARTA_SANS,
            baseFontSizeSp = 18f
        )
        assertEquals(mixedText, annotated.text)
        assertTrue(annotated.spanStyles.size >= 2)
    }

    @Test
    fun `pre-made template gallery catalog covers prescriptions and banners across all 6 specialties`() {
        val catalog = MedicalTemplateFactory.preMadeTemplateCatalog
        assertTrue("Expected at least 12 pre-made templates", catalog.size >= 12)

        val representedCategories = catalog.map { it.category }.toSet()
        assertEquals(MedicalCategory.entries.toSet(), representedCategories)

        val rxTemplates = catalog.filter {
            it.formatGroup == MedicalTemplateFactory.TemplateFormatGroup.PRESCRIPTION
        }
        assertTrue("Expected at least 4 Rx prescription templates", rxTemplates.size >= 4)

        val bannerTemplates = catalog.filter {
            it.formatGroup == MedicalTemplateFactory.TemplateFormatGroup.BANNER_SIGNBOARD
        }
        assertTrue("Expected at least 4 banner/signboard templates", bannerTemplates.size >= 4)

        for (template in catalog) {
            val project = MedicalTemplateFactory.createProjectFromTemplate(
                template = template,
                userId = "gallery_test_uid"
            )
            assertEquals(template.category, project.category)
            assertEquals(template.aspectRatio, project.aspectRatio)
            assertTrue("Layer count must stay within 1..30", project.layers.size in 1..30)

            for (layer in project.layers) {
                val encoded = layer.encodeToConfigString()
                assertTrue(
                    "Template ${template.templateId} layer ${layer.layerId} exceeds 600 chars",
                    encoded.length <= 600
                )
            }

            if (template.aspectRatio == BannerAspectRatio.PRESCRIPTION_HEADER) {
                assertTrue(
                    "Prescription header template ${template.templateId} should include an Rx badge layer",
                    project.layers.any { it.customText == "Rx" }
                )
            }
        }
    }

    @Test
    fun `clearing bound smart form fields clears layer text and Room reload preserves long treatment lists`() {
        val base = MedicalTemplateFactory.createStarterProject(
            category = MedicalCategory.CARDIOLOGY_DIAGNOSTICS,
            userId = "audit_uid"
        )

        // 1. Clearing registrationNo and schedule/contact/address must genuinely clear bound layers
        val clearedForm = base.formData.copy(
            registrationNo = "",
            scheduleText = "",
            contactText = "",
            addressText = ""
        )
        val clearedLayers = MedicalTemplateFactory.applyFormToLayers(base.layers, clearedForm)
        assertEquals("", clearedLayers.first { it.bindingKey == LayerBindingKey.REGISTRATION_NO }.customText)
        assertEquals("", clearedLayers.first { it.bindingKey == LayerBindingKey.SCHEDULE_TIMING }.customText)

        // 2. Long (>250 char) Bengali treatment list must survive Room entity serialization without truncation
        val longTreatments = "• হৃদরোগ, বুকে ব্যথা ও হার্ট অ্যাটাক পরবর্তী আধুনিক চিকিৎসা\n" +
            "• উচ্চ রক্তচাপ, কোলেস্টেরল, ডায়াবেটিস ও বাতজ্বর নিয়ন্ত্রণ\n" +
            "• পেসমেকার, রিং ও এনজিওগ্রাম পরবর্তী নিয়মিত ফলোআপ\n" +
            "• ৪ডি কালার ডপলার ইকো, ডিজিটাল ১২-চ্যানেল ইসিজি ও ইটিটি পরীক্ষা\n" +
            "• ২৪ ঘণ্টা জরুরি কার্ডিয়াক পরামর্শ ও অনলাইন রিপোর্ট সেবা"
        assertTrue(longTreatments.length > 250)

        val longProject = base.copy(
            formData = base.formData.copy(treatmentsText = longTreatments),
            layers = MedicalTemplateFactory.applyFormToLayers(
                base.layers,
                base.formData.copy(treatmentsText = longTreatments)
            )
        )
        val roundTripped = com.example.data.local.BannerProjectEntity.fromDomain(longProject).toDomain()
        val restoredTreatmentsLayer = roundTripped.layers.first { it.bindingKey == LayerBindingKey.TREATMENT_LIST }
        assertEquals(longTreatments, restoredTreatmentsLayer.customText)
    }

    @Test
    fun `quick phrases route to proper bindings and Rx aspect ratio adaptation preserves user data`() {
        val phrases = BilingualTypographyEngine.quickMedicalPhrases
        assertEquals(LayerBindingKey.SCHEDULE_TIMING, phrases.first { it.labelEn == "Chamber Hours" }.targetBinding)
        assertEquals(LayerBindingKey.CONTACT_FOOTER, phrases.first { it.labelEn == "Serial Hotline" }.targetBinding)
        assertEquals(LayerBindingKey.REGISTRATION_NO, phrases.first { it.labelEn == "BMDC Reg" }.targetBinding)

        val signboard = MedicalTemplateFactory.createStarterProject(
            category = MedicalCategory.GENERAL_PHYSICIAN,
            userId = "audit_uid",
            aspectRatio = BannerAspectRatio.CHAMBER_SIGNBOARD
        )
        val adaptedToRx = MedicalTemplateFactory.adaptLayersForAspectRatioChange(
            current = signboard,
            targetRatio = BannerAspectRatio.PRESCRIPTION_HEADER
        )
        assertTrue("Switching to PRESCRIPTION_HEADER must create Rx badge", adaptedToRx.any { it.customText == "Rx" })
        assertEquals(
            signboard.formData.doctorName,
            adaptedToRx.first { it.bindingKey == LayerBindingKey.DOCTOR_NAME }.customText
        )

        val context = ApplicationProvider.getApplicationContext<Context>()
        val spanned = BilingualTypographyEngine.buildNativeBilingualSpanned(
            context = context,
            text = "• মেডিসিন ও Diabetes চেম্বার",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.PLUS_JAKARTA_SANS,
            bold = true
        )
        val sizeSpans = spanned.getSpans(0, spanned.length, android.text.style.RelativeSizeSpan::class.java)
        assertTrue("Bengali runs should use safe RelativeSizeSpan", sizeSpans.isNotEmpty())
    }
}
