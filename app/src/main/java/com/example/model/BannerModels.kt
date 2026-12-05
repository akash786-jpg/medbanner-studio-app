package com.example.model

import androidx.annotation.Keep

enum class MedicalCategory(
    val titleEn: String,
    val titleBn: String,
    val badgeSubtitleBn: String,
    val clinicLabel: String,
    val doctorLabel: String,
    val qualificationsLabel: String,
    val registrationLabel: String,
    val scheduleLabel: String,
    val contactLabel: String,
    val addressLabel: String,
    val treatmentsLabel: String,
    val specialtyField1Label: String,
    val specialtyField1Hint: String,
    val specialtyField2Label: String,
    val specialtyField2Hint: String,
    val defaultThemeHex: String,
    val defaultAccentHex: String,
    val defaultBgHex: String
) {
    GENERAL_PHYSICIAN(
        titleEn = "General Physician & Internal Medicine",
        titleBn = "জেনারেল ফিজিশিয়ান ও মেডিসিন বিশেষজ্ঞ",
        badgeSubtitleBn = "মেডিসিন, ডায়াবেটিস ও হরমোন রোগ বিশেষজ্ঞ",
        clinicLabel = "Chamber / Clinic Name (চেম্বার বা ক্লিনিকের নাম)",
        doctorLabel = "Doctor Name (ডাক্তারের নাম)",
        qualificationsLabel = "Degrees & Designations (ডিগ্রি ও পদবি)",
        registrationLabel = "BMDC Registration No. (বিএমডিসি রেজিঃ নং)",
        scheduleLabel = "Chamber Visiting Hours (রোগী দেখার সময়)",
        contactLabel = "Appointment & Serial Phone (সিরিয়ালের নম্বর)",
        addressLabel = "Chamber Address (চেম্বারের ঠিকানা)",
        treatmentsLabel = "Treatments & Consultations (চিকিৎসা সমূহ - প্রতি লাইনে একটি)",
        specialtyField1Label = "Hospital / College Affiliation (কর্মস্থল বা হাসপাতাল)",
        specialtyField1Hint = "প্রাক্তন কনসালটেন্ট, ঢাকা মেডিকেল কলেজ হাসপাতাল",
        specialtyField2Label = "Consultation Fee / Telemedicine Note (ভিজিট বা বিশেষ নোট)",
        specialtyField2Hint = "অনলাইন ভিডিও কনসালটেশন ও চেম্বার সেবা উপলব্ধ",
        defaultThemeHex = "#00796B",
        defaultAccentHex = "#D97706",
        defaultBgHex = "#F4FBF9"
    ),
    DENTAL_ORTHODONTICS(
        titleEn = "Dental & Orthodontics",
        titleBn = "ডেন্টাল সার্জারি ও অর্থোডন্টিক্স",
        badgeSubtitleBn = "আধুনিক দন্ত ও মুখগহ্বর সার্জারি সেন্টার",
        clinicLabel = "Dental Clinic Name (ডেন্টাল ক্লিনিকের নাম)",
        doctorLabel = "Dental Surgeon Name (ডেন্টাল সার্জনের নাম)",
        qualificationsLabel = "BDS / MDS & Fellowships (বিডিএস ও উচ্চতর প্রশিক্ষণ)",
        registrationLabel = "BMDC Dental Reg. No. (বিএমডিসি রেজিঃ নং)",
        scheduleLabel = "Clinic Hours (চেম্বারের সময়সূচি)",
        contactLabel = "Booking Hotline (অ্যাপয়েন্টমেন্ট নম্বর)",
        addressLabel = "Clinic Location (ক্লিনিকের ঠিকানা)",
        treatmentsLabel = "Dental Procedures (দন্ত চিকিৎসা সমূহ - প্রতি লাইনে একটি)",
        specialtyField1Label = "Sterilization & Tech Highlight (আধুনিক প্রযুক্তি ও জীবাণুমুক্তকরণ)",
        specialtyField1Hint = "১০০% অটোক্লেভ স্টেরিলাইজেশন ও ডিজিটাল RVG এক্স-রে",
        specialtyField2Label = "Implant & Braces Offer / Note (ইমপ্ল্যান্ট ও ব্রেসেস সুবিধা)",
        specialtyField2Hint = "ব্যথামুক্ত রুট ক্যানেল ও কসমেটিক ফিলিং সেবা",
        defaultThemeHex = "#0284C7",
        defaultAccentHex = "#0D9488",
        defaultBgHex = "#F0F9FF"
    ),
    CARDIOLOGY_DIAGNOSTICS(
        titleEn = "Cardiology & Diagnostics Center",
        titleBn = "কার্ডিওলজি ও ডায়াগনস্টিক সেন্টার",
        badgeSubtitleBn = "হৃদরোগ, বাতজ্বর, উচ্চ রক্তচাপ ও আধুনিক ডায়াগনস্টিক সেবা",
        clinicLabel = "Diagnostic / Heart Center Name (ডায়াগনস্টিক সেন্টারের নাম)",
        doctorLabel = "Chief Cardiologist / Consultant (হৃদরোগ বিশেষজ্ঞের নাম)",
        qualificationsLabel = "Cardiology Credentials (MBBS, MD, FCPS)",
        registrationLabel = "BMDC Reg. / Center License (রেজিস্ট্রেশন নম্বর)",
        scheduleLabel = "Consultation & Test Hours (পরীক্ষা ও রোগী দেখার সময়)",
        contactLabel = "Serial & Inquiry Hotline (সিরিয়াল ও তথ্য)",
        addressLabel = "Center Address (সেন্টারের ঠিকানা)",
        treatmentsLabel = "Cardiac & Diagnostic Services (পরীক্ষা ও সেবা সমূহ)",
        specialtyField1Label = "Diagnostic Modalities & Machines (আধুনিক যন্ত্রপাতি)",
        specialtyField1Hint = "4D Color Doppler Echo • Digital ECG • ETT • 24hr Holter",
        specialtyField2Label = "Emergency Cardiac Hotline & Report Delivery (জরুরি হটলাইন)",
        specialtyField2Hint = "জরুরি কার্ডিয়াক সেবা ও ২ ঘণ্টায় ডিজিটাল রিপোর্ট প্রদান",
        defaultThemeHex = "#1A365D",
        defaultAccentHex = "#E53935",
        defaultBgHex = "#F8FAFC"
    ),
    PEDIATRICS_GYNECOLOGY(
        titleEn = "Pediatrics & Gynecology",
        titleBn = "মা ও শিশু এবং গাইনী বিশেষজ্ঞ",
        badgeSubtitleBn = "নবজাতক, শিশু কিশোর ও প্রসূতি রোগ বিশেষজ্ঞ",
        clinicLabel = "Mother & Child Clinic Name (মা ও শিশু ক্লিনিকের নাম)",
        doctorLabel = "Specialist Name (বিশেষজ্ঞ ডাক্তারের নাম)",
        qualificationsLabel = "Degrees (MBBS, FCPS - Gynae/Paediatrics, DCH)",
        registrationLabel = "BMDC Registration No. (বিএমডিসি রেজিঃ নং)",
        scheduleLabel = "Chamber Schedule (রোগী দেখার সময়)",
        contactLabel = "Appointment Contact (সিরিয়ালের নম্বর)",
        addressLabel = "Chamber Address (চেম্বারের ঠিকানা)",
        treatmentsLabel = "Mother & Child Care Services (সেবা সমূহ - প্রতি লাইনে একটি)",
        specialtyField1Label = "Vaccination & Antenatal Highlight (টিকাদান ও গর্ভকালীন সেবা)",
        specialtyField1Hint = "গর্ভকালীন চেকআপ, নরমাল ডেলিভারি ও শিশুদের সকল টিকা",
        specialtyField2Label = "Emergency / NICU Support Note (জরুরি প্রসূতি ও শিশু সেবা)",
        specialtyField2Hint = "২৪ ঘণ্টা জরুরি প্রসূতি ও নবজাতক পরামর্শ সেবা",
        defaultThemeHex = "#7C3AED",
        defaultAccentHex = "#DB2777",
        defaultBgHex = "#FAF5FF"
    ),
    OPHTHALMOLOGY_EYECARE(
        titleEn = "Ophthalmology & Eye Care",
        titleBn = "চক্ষু রোগ ও ফ্যাকো সার্জারি সেন্টার",
        badgeSubtitleBn = "আধুনিক চক্ষু চিকিৎসা ও মাইক্রোসার্জারি কেন্দ্র",
        clinicLabel = "Eye Hospital / Center Name (চক্ষু সেন্টারের নাম)",
        doctorLabel = "Ophthalmologist & Surgeon (চক্ষু বিশেষজ্ঞ ও ফ্যাকো সার্জন)",
        qualificationsLabel = "Ophthalmology Degrees (MBBS, DO, FCPS - Eye)",
        registrationLabel = "BMDC Registration No. (বিএমডিসি রেজিঃ নং)",
        scheduleLabel = "Consultation & Surgery Schedule (রোগী দেখার সময়)",
        contactLabel = "Eye Care Hotline (অ্যাপয়েন্টমেন্ট নম্বর)",
        addressLabel = "Eye Center Address (ঠিকানা)",
        treatmentsLabel = "Eye Care & Microsurgery List (চক্ষু সেবা সমূহ)",
        specialtyField1Label = "Phaco & Computerized Vision Tech (ফ্যাকো ও কম্পিউটার পরীক্ষা)",
        specialtyField1Hint = "সেলাইবিহীন ফ্যাকো ছানি অপারেশন ও কম্পিউটারে চোখ পরীক্ষা",
        specialtyField2Label = "Optical Shop & Lens Facility (চশমা ও লেন্স কর্নার)",
        specialtyField2Hint = "বিদেশি ফোল্ডেবল লেন্স ও মেডিকেল অপটিক্যাল কর্নার",
        defaultThemeHex = "#0F766E",
        defaultAccentHex = "#0284C7",
        defaultBgHex = "#F0FDFA"
    ),
    PHARMACY_PATHOLOGY(
        titleEn = "Pharmacy & Pathology Lab",
        titleBn = "মডেল ফার্মেসি ও প্যাথলজি ল্যাব",
        badgeSubtitleBn = "খাঁটি ঔষধ ও নির্ভরযোগ্য ডিজিটাল প্যাথলজি সেবা",
        clinicLabel = "Pharmacy / Pathology Lab Name (ফার্মেসি বা ল্যাবের নাম)",
        doctorLabel = "Chief Pharmacist / Pathologist (চীফ ফার্মাসিস্ট / প্যাথলজিস্ট)",
        qualificationsLabel = "Credentials & Certification (ডিগ্রি ও অনুমোদন)",
        registrationLabel = "Drug License / Lab Reg. No. (ড্রাগ লাইসেন্স নম্বর)",
        scheduleLabel = "Opening Hours (খোলা থাকার সময়)",
        contactLabel = "Order & Home Delivery Hotline (হোম ডেলিভারি নম্বর)",
        addressLabel = "Store / Lab Address (দোকান বা ল্যাবের ঠিকানা)",
        treatmentsLabel = "Available Medicines & Lab Tests (ঔষধ ও প্যাথলজি টেস্ট সমূহ)",
        specialtyField1Label = "Discount & Cold-Chain Guarantee (বিশেষ ছাড় ও মান নিশ্চয়তা)",
        specialtyField1Hint = "সকল দেশি-বিদেশি ঔষধে বিশেষ ছাড় • সঠিক তাপমাত্রায় ইনসুলিন সংরক্ষণ",
        specialtyField2Label = "Home Sample Collection & 24/7 Service (হোম কালেকশন ও ডেলিভারি)",
        specialtyField2Hint = "বাসা থেকে রক্ত/নমুনা সংগ্রহ ও দ্রুত ফ্রি হোম ডেলিভারি",
        defaultThemeHex = "#15803D",
        defaultAccentHex = "#DC2626",
        defaultBgHex = "#F0FDF4"
    );

    companion object {
        fun fromNameSafe(name: String?): MedicalCategory =
            entries.firstOrNull { it.name == name } ?: GENERAL_PHYSICIAN
    }
}

enum class BannerAspectRatio(
    val displayTitle: String,
    val subtitle: String,
    val widthPx: Int,
    val heightPx: Int
) {
    SOCIAL_SQUARE("Social Post (1:1)", "Instagram / Facebook Square • 1080×1080", 1080, 1080),
    SOCIAL_LANDSCAPE("Social Banner (16:9)", "Facebook Cover / Wide Display • 1920×1080", 1920, 1080),
    CHAMBER_SIGNBOARD("Chamber Signboard (2:1)", "Outdoor Clinic Signboard • 2000×1000", 2000, 1000),
    VISITING_CARD("Visiting Card (1.75:1)", "Doctor Business Card • 1050×600", 1050, 600),
    PRESCRIPTION_HEADER("Prescription Pad Header (3:1)", "Rx Top Banner • 1800×600", 1800, 600),
    PRINT_POSTER("Print Poster (4:3)", "Chamber Wall Poster • 1600×1200", 1600, 1200);

    val ratioFloat: Float
        get() = widthPx.toFloat() / heightPx.toFloat()

    companion object {
        fun fromNameSafe(name: String?): BannerAspectRatio =
            entries.firstOrNull { it.name == name } ?: CHAMBER_SIGNBOARD
    }
}

enum class BengaliFontOption(val displayName: String, val sampleBn: String) {
    HIND_SILIGURI("Hind Siliguri (হিন্দ শিলিগুড়ি)", "আধুনিক ও স্পষ্ট বাংলা ফন্ট"),
    NOTO_SERIF_BENGALI("Noto Serif Bengali (নোটো সেরিফ)", "ঐতিহ্যবাহী ও মার্জিত বাংলা ফন্ট");

    companion object {
        fun fromNameSafe(name: String?): BengaliFontOption =
            entries.firstOrNull { it.name == name } ?: HIND_SILIGURI
    }
}

enum class EnglishFontOption(val displayName: String, val sampleEn: String) {
    PLUS_JAKARTA_SANS("Plus Jakarta Sans", "Clean Clinical Sans-Serif"),
    PLAYFAIR_DISPLAY("Playfair Display", "Authoritative Editorial Serif"),
    OUTFIT("Outfit Geometric", "Bold Modern Display");

    companion object {
        fun fromNameSafe(name: String?): EnglishFontOption =
            entries.firstOrNull { it.name == name } ?: PLUS_JAKARTA_SANS
    }
}

enum class LayerType(val displayName: String) {
    TEXT("Text Block"),
    DOCTOR_PHOTO("Doctor Portrait"),
    LOGO_BADGE("Clinic Logo / Emblem"),
    TREATMENT_LIST_BOX("Treatment List Card"),
    SHAPE_BANNER("Header / Ribbon Banner"),
    SCHEDULE_CARD("Chamber Schedule & Contact Box");

    companion object {
        fun fromNameSafe(name: String?): LayerType =
            entries.firstOrNull { it.name == name } ?: TEXT
    }
}

enum class LayerBindingKey(val displayName: String) {
    NONE("Custom Unbound Layer"),
    CLINIC_NAME("Clinic / Center Name"),
    DOCTOR_NAME("Doctor / Specialist Name"),
    QUALIFICATIONS("Degrees & Qualifications"),
    REGISTRATION_NO("BMDC / License No."),
    SCHEDULE_TIMING("Chamber Schedule"),
    CONTACT_FOOTER("Appointment Contact"),
    ADDRESS_LINE("Chamber Address"),
    TREATMENT_LIST("Treatment / Service List"),
    SPECIALTY_EXTRA_1("Specialty Highlight 1"),
    SPECIALTY_EXTRA_2("Specialty Highlight 2");

    companion object {
        fun fromNameSafe(name: String?): LayerBindingKey =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class FrameShape(val displayName: String) {
    CIRCLE("Circle Frame"),
    ROUNDED_RECT("Rounded Card"),
    ARCH("Clinical Arch"),
    PILL("Pill Badge");

    companion object {
        fun fromNameSafe(name: String?): FrameShape =
            entries.firstOrNull { it.name == name } ?: ROUNDED_RECT
    }
}

@Keep
data class CanvasLayer(
    val layerId: String,
    val name: String,
    val type: LayerType,
    val bindingKey: LayerBindingKey = LayerBindingKey.NONE,
    val xPercent: Float = 0.05f,
    val yPercent: Float = 0.05f,
    val widthPercent: Float = 0.45f,
    val heightPercent: Float = 0.14f,
    val zIndex: Int = 1,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val fontSizeSp: Int = 16,
    val textColorHex: String = "#0F172A",
    val backgroundColorHex: String = "#00000000",
    val customText: String = "",
    val bengaliFont: BengaliFontOption = BengaliFontOption.HIND_SILIGURI,
    val englishFont: EnglishFontOption = EnglishFontOption.PLUS_JAKARTA_SANS,
    val frameShape: FrameShape = FrameShape.ROUNDED_RECT,
    val avatarPreset: Int = 0, // 0 = Doctor Portrait, 1 = Caduceus Emblem, 2 = Heart/Cross Vector
    val customImageUri: String = ""
) {
    fun encodeToConfigString(): String {
        val safeUri = customImageUri.replace("|", "").take(140)
        val safeName = name.replace("|", "/").take(40)
        // Bound layers restore full text (up to 800 chars) from BannerFormData on load,
        // while unbound custom layers can safely keep up to 160 chars within the 600-char rule bound.
        val maxTextLen = if (bindingKey == LayerBindingKey.NONE) 160 else 120
        val safeText = customText
            .replace("|", "/")
            .replace("\n", "\\n")
            .take(maxTextLen)
        return listOf(
            layerId.take(32),
            type.name,
            bindingKey.name,
            "%.3f".format(java.util.Locale.US, xPercent.coerceIn(0f, 0.95f)),
            "%.3f".format(java.util.Locale.US, yPercent.coerceIn(0f, 0.95f)),
            "%.3f".format(java.util.Locale.US, widthPercent.coerceIn(0.08f, 1f)),
            "%.3f".format(java.util.Locale.US, heightPercent.coerceIn(0.06f, 1f)),
            zIndex.toString(),
            visible.toString(),
            locked.toString(),
            fontSizeSp.coerceIn(8, 42).toString(),
            textColorHex.take(12),
            backgroundColorHex.take(12),
            safeText,
            bengaliFont.name,
            englishFont.name,
            frameShape.name,
            avatarPreset.toString(),
            safeUri,
            safeName
        ).joinToString("|").take(595)
    }

    companion object {
        fun decodeFromConfigString(raw: String): CanvasLayer? {
            val parts = raw.split("|")
            if (parts.size < 18) return null
            return try {
                val type = LayerType.fromNameSafe(parts[1])
                val binding = LayerBindingKey.fromNameSafe(parts[2])
                CanvasLayer(
                    layerId = parts[0].ifBlank { "layer_${System.nanoTime()}" },
                    type = type,
                    bindingKey = binding,
                    xPercent = parts[3].toFloatOrNull()?.coerceIn(0f, 0.95f) ?: 0.05f,
                    yPercent = parts[4].toFloatOrNull()?.coerceIn(0f, 0.95f) ?: 0.05f,
                    widthPercent = parts[5].toFloatOrNull()?.coerceIn(0.08f, 1f) ?: 0.45f,
                    heightPercent = parts[6].toFloatOrNull()?.coerceIn(0.06f, 1f) ?: 0.14f,
                    zIndex = parts[7].toIntOrNull() ?: 1,
                    visible = parts[8].toBooleanStrictOrNull() ?: true,
                    locked = parts[9].toBooleanStrictOrNull() ?: false,
                    fontSizeSp = parts[10].toIntOrNull()?.coerceIn(8, 42) ?: 16,
                    textColorHex = parts[11].ifBlank { "#0F172A" },
                    backgroundColorHex = parts[12].ifBlank { "#00000000" },
                    customText = parts[13].replace("\\n", "\n"),
                    bengaliFont = BengaliFontOption.fromNameSafe(parts[14]),
                    englishFont = EnglishFontOption.fromNameSafe(parts[15]),
                    frameShape = FrameShape.fromNameSafe(parts[16]),
                    avatarPreset = parts[17].toIntOrNull() ?: 0,
                    customImageUri = parts.getOrNull(18).orEmpty(),
                    name = parts.getOrNull(19)?.ifBlank { null }
                        ?: if (binding != LayerBindingKey.NONE) binding.displayName else type.displayName
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

@Keep
data class BannerFormData(
    val clinicName: String = "",
    val doctorName: String = "",
    val qualifications: String = "",
    val registrationNo: String = "",
    val scheduleText: String = "",
    val contactText: String = "",
    val addressText: String = "",
    val treatmentsText: String = "",
    val specialtyField1: String = "",
    val specialtyField2: String = ""
) {
    fun resolveBoundText(bindingKey: LayerBindingKey, fallback: String): String {
        return when (bindingKey) {
            LayerBindingKey.NONE -> fallback
            LayerBindingKey.CLINIC_NAME -> clinicName
            LayerBindingKey.DOCTOR_NAME -> doctorName
            LayerBindingKey.QUALIFICATIONS -> qualifications
            LayerBindingKey.REGISTRATION_NO -> registrationNo
            LayerBindingKey.SCHEDULE_TIMING -> scheduleText
            LayerBindingKey.CONTACT_FOOTER -> contactText
            LayerBindingKey.ADDRESS_LINE -> addressText
            LayerBindingKey.TREATMENT_LIST -> treatmentsText
            LayerBindingKey.SPECIALTY_EXTRA_1 -> specialtyField1
            LayerBindingKey.SPECIALTY_EXTRA_2 -> specialtyField2
        }
    }
}

@Keep
data class BannerProjectDomain(
    val id: String,
    val userId: String,
    val title: String,
    val category: MedicalCategory,
    val aspectRatio: BannerAspectRatio,
    val formData: BannerFormData,
    val themeColorHex: String,
    val accentColorHex: String,
    val backgroundColorHex: String,
    val bengaliFont: BengaliFontOption,
    val englishFont: EnglishFontOption,
    val layers: List<CanvasLayer>,
    val syncedToCloud: Boolean = false,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)
