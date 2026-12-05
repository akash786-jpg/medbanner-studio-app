package com.example.engine

import com.example.model.BannerAspectRatio
import com.example.model.BannerFormData
import com.example.model.BannerProjectDomain
import com.example.model.BengaliFontOption
import com.example.model.CanvasLayer
import com.example.model.EnglishFontOption
import com.example.model.FrameShape
import com.example.model.LayerBindingKey
import com.example.model.LayerType
import com.example.model.MedicalCategory

/**
 * Generates pre-built bilingual medical banner templates for each of the 6 medical categories,
 * binds Smart Form inputs to tagged layers in real time, and intelligently reflows layer bounds
 * when switching aspect ratios.
 */
object MedicalTemplateFactory {

    data class ColorThemePreset(
        val name: String,
        val primaryHex: String,
        val accentHex: String,
        val backgroundHex: String
    )

    val clinicalThemePalettes: List<ColorThemePreset> = listOf(
        ColorThemePreset("Clinical Teal & Coral", "#00796B", "#E53935", "#F4FBF9"),
        ColorThemePreset("Royal Cardiac Navy", "#1A365D", "#DC2626", "#F8FAFC"),
        ColorThemePreset("Dental Sky & Mint", "#0284C7", "#0D9488", "#F0F9FF"),
        ColorThemePreset("Mother & Child Plum", "#6D28D9", "#DB2777", "#FAF5FF"),
        ColorThemePreset("Pharmacy Emerald", "#15803D", "#EA580C", "#F0FDF4"),
        ColorThemePreset("Ophthalmic Deep Cyan", "#0F766E", "#2563EB", "#F0FDFA"),
        ColorThemePreset("Prestige Gold & Slate", "#1E293B", "#D97706", "#FFFBEB")
    )

    fun defaultFormDataForCategory(category: MedicalCategory): BannerFormData {
        return when (category) {
            MedicalCategory.GENERAL_PHYSICIAN -> BannerFormData(
                clinicName = "শেফা মেডিসিন ও ডায়াবেটিস চেম্বার • Shefa Medical Chamber",
                doctorName = "ডাঃ তানভীর আহমেদ (Dr. Tanvir Ahmed)",
                qualifications = "MBBS (DMC), BCS (Health), FCPS (Medicine), MACP (USA)",
                registrationNo = "BMDC Reg. No: A-62410",
                scheduleText = "রোগী দেখার সময়: শনি - বৃহস্পতি বিকাল ৫টা - রাত ৯টা (শুক্রবার বন্ধ)",
                contactText = "সিরিয়ালের জন্য: 01711-223344, 01819-556677",
                addressText = "বাড়ি ১৪, রোড ৫, ধানমন্ডি, ঢাকা-১২০৫",
                treatmentsText = "• মেডিসিন, ডায়াবেটিস ও থাইরয়েড রোগ\n• উচ্চ রক্তচাপ, বুক ধড়ফড় ও হাপানি\n• লিভার, গ্যাস্ট্রিক ও কিডনি জনিত সমস্যা\n• বাত-ব্যথা ও দীর্ঘমেয়াদী জ্বর চিকিৎসা",
                specialtyField1 = "কনসালটেন্ট (মেডিসিন বিভাগ), ঢাকা মেডিকেল কলেজ হাসপাতাল",
                specialtyField2 = "চেম্বার ও অনলাইন ভিডিও কনসালটেশন সেবা উপলব্ধ"
            )
            MedicalCategory.DENTAL_ORTHODONTICS -> BannerFormData(
                clinicName = "স্মাইল কেয়ার ডেন্টাল অ্যান্ড ইমপ্ল্যান্ট সেন্টার • SmileCare Dental",
                doctorName = "ডাঃ নুসরাত জাহান (Dr. Nusrat Jahan)",
                qualifications = "BDS (DU), MPH, PGT (Oral & Maxillofacial Surgery), Fellow Orthodontics",
                registrationNo = "BMDC Dental Reg: D-11842",
                scheduleText = "প্রতিদিন সকাল ১০টা - দুপুর ২টা এবং বিকাল ৪টা - রাত ৯টা",
                contactText = "অ্যাপয়েন্টমেন্ট হটলাইন: 01715-889900",
                addressText = "লেভেল ৩, মিরপুর রোড, কলাবাগান, ঢাকা",
                treatmentsText = "• ব্যথামুক্ত সিঙ্গেল ভিজিট রুট ক্যানেল (RCT)\n• ডেন্টাল ইমপ্ল্যান্ট ও ফিক্সড ক্যাপ/ব্রিজ\n• আঁকাবাঁকা দাঁতের অর্থোডন্টিক ব্রেসেস\n• আল্ট্রাসনিক স্কেলিং, পলিশিং ও লেজার হোয়াইটেনিং",
                specialtyField1 = "১০০% বি-ক্লাস অটোক্লেভ জীবাণুমুক্ত যন্ত্রপাতি ও ডিজিটাল RVG এক্স-রে",
                specialtyField2 = "শিশু ও বয়স্কদের বিশেষ যত্নসহকারে ব্যথামুক্ত দন্ত চিকিৎসা"
            )
            MedicalCategory.CARDIOLOGY_DIAGNOSTICS -> BannerFormData(
                clinicName = "লাইফলাইন হার্ট ও আধুনিক ডায়াগনস্টিক সেন্টার • LifeLine Diagnostics",
                doctorName = "অধ্যাপক ডাঃ মাহমুদুল হাসান (Prof. Dr. Mahmudul Hasan)",
                qualifications = "MBBS, MD (Cardiology - NICVD), FACC (USA), FRCP",
                registrationNo = "BMDC Reg: A-34901 • DGHS License: 8821",
                scheduleText = "হৃদরোগ চেম্বার: বিকাল ৪টা - রাত ৮টা • ডায়াগনস্টিক ল্যাব: সকাল ৭টা - রাত ১০টা",
                contactText = "সিরিয়াল ও রিপোর্ট তথ্য: 01911-334455, 09612-112233",
                addressText = "মেডিকেল কলেজ মোড়, চট্টগ্রাম / ঢাকা",
                treatmentsText = "• হৃদরোগ, বুকে ব্যথা ও হার্ট অ্যাটাক পরবর্তী চিকিৎসা\n• উচ্চ রক্তচাপ, কোলেস্টেরল ও বাতজ্বর নিয়ন্ত্রণ\n• পেসমেকার ও এনজিওগ্রাম পরবর্তী ফলোআপ\n• সকল প্রকার রক্ত, হরমোন ও বায়োকেমিস্ট্রি টেস্ট",
                specialtyField1 = "4D Color Doppler Echo • 12-Channel Digital ECG • Treadmill ETT • 24hr Holter",
                specialtyField2 = "জরুরি কার্ডিয়াক হটলাইন ও ২ ঘণ্টায় অনলাইন ডিজিটাল রিপোর্ট ডেলিভারি"
            )
            MedicalCategory.PEDIATRICS_GYNECOLOGY -> BannerFormData(
                clinicName = "মাতৃছায়া মা ও শিশু স্পেশালাইজড ক্লিনিক • MatriChaya Care",
                doctorName = "ডাঃ ফারজানা করিম (Dr. Farzana Karim)",
                qualifications = "MBBS, FCPS (Obs & Gynae), DGO, CMU (Ultrasound)",
                registrationLabelOrDefault = "BMDC Reg: A-51209",
                scheduleText = "প্রতিদিন বিকাল ৪:৩০টা - রাত ৮:৩০টা (বৃহস্পতিবার ও শুক্রবার সকাল ১০টা - ১টা)",
                contactText = "সিরিয়াল ও জরুরি যোগাযোগ: 01712-778899",
                addressText = "উত্তরা সেক্টর ৭, মেইন রোড, ঢাকা-১২৩০",
                treatmentsText = "• গর্ভকালীন চেকআপ ও নিরাপদ নরমাল ডেলিভারি\n• বন্ধ্যাত্ব (Infertility) ও জরায়ু রোগের চিকিৎসা\n• নবজাতক ও শিশুদের বৃদ্ধি, পুষ্টি ও শ্বাসকষ্ট চিকিৎসা\n• শিশুদের সকল প্রকার সরকারি ও বেসরকারি টিকাদান",
                specialtyField1 = "৪ডি কালার আল্ট্রাসনোগ্রাম ও ব্যথামুক্ত প্রসব সেবা (Painless Delivery)",
                specialtyField2 = "২৪ ঘণ্টা জরুরি প্রসূতি সেবা ও নবজাতক (NICU) রেফারেল সাপোর্ট"
            )
            MedicalCategory.OPHTHALMOLOGY_EYECARE -> BannerFormData(
                clinicName = "দৃষ্টি চক্ষু হাসপাতাল ও ফ্যাকো সেন্টার • Drishti Eye Center",
                doctorName = "ডাঃ সাইফুল ইসলাম (Dr. Saiful Islam)",
                qualifications = "MBBS, DO (NIIO), FCPS (Ophthalmology), Fellow Phaco Surgery",
                registrationNo = "BMDC Reg: A-48912",
                scheduleText = "শনিবার - বৃহস্পতিবার সকাল ৯টা - দুপুর ১টা ও বিকাল ৫টা - রাত ৮টা",
                contactText = "অ্যাপয়েন্টমেন্ট: 01716-445566",
                addressText = "স্টেশন রোড, সিলেট / ঢাকা",
                treatmentsText = "• সেলাই ও ইনজেকশনবিহীন ফ্যাকো (Phaco) ছানি অপারেশন\n• কম্পিউটারের সাহায্যে চোখের পাওয়ার নির্ণয়\n• গ্লুকোমা, রেটিনা ও ডায়াবেটিক চক্ষু চিকিৎসা\n• শিশুদের ট্যারা চোখ ও নেত্রনালী অপারেশন",
                specialtyField1 = "আমেরিকান আলকন মেশিনে ফ্যাকো সার্জারি ও ফোল্ডেবল লেন্স সংযোজন",
                specialtyField2 = "মেডিকেল অপটিক্যাল শপ: উন্নতমানের চশমা ও কন্টাক্ট লেন্স পাওয়া যায়"
            )
            MedicalCategory.PHARMACY_PATHOLOGY -> BannerFormData(
                clinicName = "মেডিপ্লাস মডেল ফার্মেসি ও ডিজিটাল প্যাথলজি • MediPlus Pharmacy",
                doctorName = "মোঃ রাশেদুল আলম (A-Grade Pharmacist) ও প্যাথলজি টিম",
                qualifications = "B.Pharm (Hons), M.Pharm • DGDA Approved Model Pharmacy",
                registrationNo = "Drug License No: DL-99420/Dhaka",
                scheduleText = "সপ্তাহে ৭ দিন ২৪ ঘণ্টা খোলা (24/7 Open)",
                contactText = "ঔষধ অর্ডার ও হোম ডেলিভারি: 01811-990011",
                addressText = "হাসপাতাল রোড, গুলশান / ধানমন্ডি, ঢাকা",
                treatmentsText = "• ১০০% খাঁটি দেশি ও বিদেশি জীবনরক্ষাকারী ঔষধ\n• সঠিক তাপমাত্রায় ইনসুলিন ও ভ্যাকসিন সংরক্ষণ\n• ডায়াবেটিস, প্রেশার ও নেবুলাইজার মেশিন বিক্রয়\n• সিবিসি, লিপিড প্রোফাইল, থাইরয়েড ও ডায়াবেটিস পরীক্ষা",
                specialtyField1 = "সকল ঔষধে ১০% পর্যন্ত বিশেষ ছাড় • রেজিস্টার্ড ফার্মাসিস্টের পরামর্শ",
                specialtyField2 = "বাসা থেকে রক্ত/নমুনা সংগ্রহ ও দ্রুত ফ্রি হোম ডেলিভারি সুবিধা"
            )
        }
    }

    // Helper overload to avoid named argument mismatch
    private fun BannerFormData(
        clinicName: String,
        doctorName: String,
        qualifications: String,
        registrationLabelOrDefault: String,
        scheduleText: String,
        contactText: String,
        addressText: String,
        treatmentsText: String,
        specialtyField1: String,
        specialtyField2: String
    ) = com.example.model.BannerFormData(
        clinicName = clinicName,
        doctorName = doctorName,
        qualifications = qualifications,
        registrationNo = registrationLabelOrDefault,
        scheduleText = scheduleText,
        contactText = contactText,
        addressText = addressText,
        treatmentsText = treatmentsText,
        specialtyField1 = specialtyField1,
        specialtyField2 = specialtyField2
    )

    enum class TemplateFormatGroup(val label: String) {
        ALL("All"),
        PRESCRIPTION("Prescription (Rx)"),
        BANNER_SIGNBOARD("Banners & Signboards"),
        SOCIAL_CARD("Social & Cards")
    }

    data class PreMadeMedicalTemplate(
        val templateId: String,
        val nameEn: String,
        val nameBn: String,
        val tagBadge: String,
        val category: MedicalCategory,
        val aspectRatio: BannerAspectRatio,
        val formatGroup: TemplateFormatGroup,
        val themeColorHex: String,
        val accentColorHex: String,
        val backgroundColorHex: String,
        val bengaliFont: BengaliFontOption,
        val englishFont: EnglishFontOption,
        val previewDoctorLine: String,
        val previewSubtitleBn: String
    )

    val preMadeTemplateCatalog: List<PreMadeMedicalTemplate> = listOf(
        // 1. General Medicine — Rx Prescription Pad Header
        PreMadeMedicalTemplate(
            templateId = "tpl_rx_general_classic",
            nameEn = "Classic Medicine Rx Pad",
            nameBn = "মেডিসিন প্রেসক্রিপশন হেডার",
            tagBadge = "Rx 3:1",
            category = MedicalCategory.GENERAL_PHYSICIAN,
            aspectRatio = BannerAspectRatio.PRESCRIPTION_HEADER,
            formatGroup = TemplateFormatGroup.PRESCRIPTION,
            themeColorHex = "#00796B",
            accentColorHex = "#D97706",
            backgroundColorHex = "#FFFFFF",
            bengaliFont = BengaliFontOption.NOTO_SERIF_BENGALI,
            englishFont = EnglishFontOption.PLAYFAIR_DISPLAY,
            previewDoctorLine = "Dr. Tanvir Ahmed • MBBS, FCPS",
            previewSubtitleBn = "মেডিসিন ও ডায়াবেটিস প্রেসক্রিপশন প্যাড"
        ),
        // 2. General Medicine — Chamber Signboard
        PreMadeMedicalTemplate(
            templateId = "tpl_sign_general_teal",
            nameEn = "Clinical Teal Signboard",
            nameBn = "ডাক্তার চেম্বার সাইনবোর্ড",
            tagBadge = "Signboard 2:1",
            category = MedicalCategory.GENERAL_PHYSICIAN,
            aspectRatio = BannerAspectRatio.CHAMBER_SIGNBOARD,
            formatGroup = TemplateFormatGroup.BANNER_SIGNBOARD,
            themeColorHex = "#00796B",
            accentColorHex = "#E53935",
            backgroundColorHex = "#F4FBF9",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.PLUS_JAKARTA_SANS,
            previewDoctorLine = "ডাঃ তানভীর আহমেদ (MBBS, FCPS)",
            previewSubtitleBn = "আধুনিক চেম্বার সাইনবোর্ড ও সময়সূচি"
        ),
        // 3. Dental — Rx Prescription Header
        PreMadeMedicalTemplate(
            templateId = "tpl_rx_dental_clean",
            nameEn = "Modern Dental Rx Header",
            nameBn = "ডেন্টাল প্রেসক্রিপশন প্যাড",
            tagBadge = "Rx 3:1",
            category = MedicalCategory.DENTAL_ORTHODONTICS,
            aspectRatio = BannerAspectRatio.PRESCRIPTION_HEADER,
            formatGroup = TemplateFormatGroup.PRESCRIPTION,
            themeColorHex = "#0284C7",
            accentColorHex = "#0D9488",
            backgroundColorHex = "#F8FDFF",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.OUTFIT,
            previewDoctorLine = "Dr. Nusrat Jahan • BDS, Orthodontics",
            previewSubtitleBn = "ডেন্টাল ও অর্থোডন্টিক্স প্রেসক্রিপশন"
        ),
        // 4. Dental — Social Square Promo
        PreMadeMedicalTemplate(
            templateId = "tpl_social_dental_smile",
            nameEn = "SmileCare Dental Promo",
            nameBn = "ডেন্টাল সোশ্যাল পোস্ট",
            tagBadge = "Social 1:1",
            category = MedicalCategory.DENTAL_ORTHODONTICS,
            aspectRatio = BannerAspectRatio.SOCIAL_SQUARE,
            formatGroup = TemplateFormatGroup.SOCIAL_CARD,
            themeColorHex = "#0284C7",
            accentColorHex = "#0D9488",
            backgroundColorHex = "#F0F9FF",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.PLUS_JAKARTA_SANS,
            previewDoctorLine = "স্মাইল কেয়ার ডেন্টাল সেন্টার",
            previewSubtitleBn = "রুট ক্যানেল, ইমপ্ল্যান্ট ও ব্রেসেস ব্যানার"
        ),
        // 5. Cardiology — Diagnostic Center Banner
        PreMadeMedicalTemplate(
            templateId = "tpl_banner_cardio_navy",
            nameEn = "Heart & Diagnostic Wide",
            nameBn = "কার্ডিওলজি ডায়াগনস্টিক ব্যানার",
            tagBadge = "Wide 16:9",
            category = MedicalCategory.CARDIOLOGY_DIAGNOSTICS,
            aspectRatio = BannerAspectRatio.SOCIAL_LANDSCAPE,
            formatGroup = TemplateFormatGroup.BANNER_SIGNBOARD,
            themeColorHex = "#1A365D",
            accentColorHex = "#E53935",
            backgroundColorHex = "#F8FAFC",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.OUTFIT,
            previewDoctorLine = "Prof. Dr. Mahmudul Hasan • MD",
            previewSubtitleBn = "4D Echo • ECG • ২৪ ঘণ্টা কার্ডিয়াক সেবা"
        ),
        // 6. Cardiology — Rx Prescription Pad
        PreMadeMedicalTemplate(
            templateId = "tpl_rx_cardio_prestige",
            nameEn = "Cardiology Specialist Rx",
            nameBn = "হৃদরোগ বিশেষজ্ঞ প্রেসক্রিপশন",
            tagBadge = "Rx 3:1",
            category = MedicalCategory.CARDIOLOGY_DIAGNOSTICS,
            aspectRatio = BannerAspectRatio.PRESCRIPTION_HEADER,
            formatGroup = TemplateFormatGroup.PRESCRIPTION,
            themeColorHex = "#1A365D",
            accentColorHex = "#DC2626",
            backgroundColorHex = "#FFFFFF",
            bengaliFont = BengaliFontOption.NOTO_SERIF_BENGALI,
            englishFont = EnglishFontOption.PLAYFAIR_DISPLAY,
            previewDoctorLine = "অধ্যাপক ডাঃ মাহমুদুল হাসান (FACC)",
            previewSubtitleBn = "হৃদরোগ ও উচ্চ রক্তচাপ প্রেসক্রিপশন হেডার"
        ),
        // 7. Pediatrics & Gynecology — Wall Poster
        PreMadeMedicalTemplate(
            templateId = "tpl_poster_peds_gynae",
            nameEn = "Mother & Child Wall Poster",
            nameBn = "মা ও শিশু ক্লিনিক পোস্টার",
            tagBadge = "Poster 4:3",
            category = MedicalCategory.PEDIATRICS_GYNECOLOGY,
            aspectRatio = BannerAspectRatio.PRINT_POSTER,
            formatGroup = TemplateFormatGroup.BANNER_SIGNBOARD,
            themeColorHex = "#6D28D9",
            accentColorHex = "#DB2777",
            backgroundColorHex = "#FAF5FF",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.PLUS_JAKARTA_SANS,
            previewDoctorLine = "ডাঃ ফারজানা করিম (FCPS Gynae)",
            previewSubtitleBn = "গর্ভকালীন চেকআপ ও নবজাতক টিকাদান"
        ),
        // 8. Pediatrics & Gynecology — Rx Prescription Pad
        PreMadeMedicalTemplate(
            templateId = "tpl_rx_peds_care",
            nameEn = "Mother & Child Rx Header",
            nameBn = "গাইনী ও শিশু প্রেসক্রিপশন",
            tagBadge = "Rx 3:1",
            category = MedicalCategory.PEDIATRICS_GYNECOLOGY,
            aspectRatio = BannerAspectRatio.PRESCRIPTION_HEADER,
            formatGroup = TemplateFormatGroup.PRESCRIPTION,
            themeColorHex = "#7C3AED",
            accentColorHex = "#DB2777",
            backgroundColorHex = "#FDFBFF",
            bengaliFont = BengaliFontOption.NOTO_SERIF_BENGALI,
            englishFont = EnglishFontOption.PLAYFAIR_DISPLAY,
            previewDoctorLine = "Dr. Farzana Karim • MBBS, FCPS",
            previewSubtitleBn = "নবজাতক ও প্রসূতি রোগ প্রেসক্রিপশন প্যাড"
        ),
        // 9. Ophthalmology — Eye Care Signboard
        PreMadeMedicalTemplate(
            templateId = "tpl_sign_eye_phaco",
            nameEn = "Phaco Eye Center Signboard",
            nameBn = "চক্ষু ও ফ্যাকো সেন্টার সাইনবোর্ড",
            tagBadge = "Signboard 2:1",
            category = MedicalCategory.OPHTHALMOLOGY_EYECARE,
            aspectRatio = BannerAspectRatio.CHAMBER_SIGNBOARD,
            formatGroup = TemplateFormatGroup.BANNER_SIGNBOARD,
            themeColorHex = "#0F766E",
            accentColorHex = "#0284C7",
            backgroundColorHex = "#F0FDFA",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.OUTFIT,
            previewDoctorLine = "ডাঃ সাইফুল ইসলাম • FCPS (Eye)",
            previewSubtitleBn = "সেলাইবিহীন ফ্যাকো ছানি অপারেশন কেন্দ্র"
        ),
        // 10. Ophthalmology — Visiting Card
        PreMadeMedicalTemplate(
            templateId = "tpl_card_eye_visiting",
            nameEn = "Ophthalmologist Visiting Card",
            nameBn = "চক্ষু বিশেষজ্ঞ ভিজিটিং কার্ড",
            tagBadge = "Card 1.75:1",
            category = MedicalCategory.OPHTHALMOLOGY_EYECARE,
            aspectRatio = BannerAspectRatio.VISITING_CARD,
            formatGroup = TemplateFormatGroup.SOCIAL_CARD,
            themeColorHex = "#0F766E",
            accentColorHex = "#2563EB",
            backgroundColorHex = "#FFFFFF",
            bengaliFont = BengaliFontOption.NOTO_SERIF_BENGALI,
            englishFont = EnglishFontOption.PLUS_JAKARTA_SANS,
            previewDoctorLine = "Dr. Saiful Islam • Eye Surgeon",
            previewSubtitleBn = "দৃষ্টি চক্ষু হাসপাতাল ভিজিটিং কার্ড"
        ),
        // 11. Pharmacy & Pathology — 24/7 Signboard
        PreMadeMedicalTemplate(
            templateId = "tpl_sign_pharmacy_247",
            nameEn = "Model Pharmacy 24/7 Banner",
            nameBn = "মডেল ফার্মেসি ও ল্যাব ব্যানার",
            tagBadge = "Signboard 2:1",
            category = MedicalCategory.PHARMACY_PATHOLOGY,
            aspectRatio = BannerAspectRatio.CHAMBER_SIGNBOARD,
            formatGroup = TemplateFormatGroup.BANNER_SIGNBOARD,
            themeColorHex = "#15803D",
            accentColorHex = "#DC2626",
            backgroundColorHex = "#F0FDF4",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.OUTFIT,
            previewDoctorLine = "মেডিপ্লাস মডেল ফার্মেসি ও প্যাথলজি",
            previewSubtitleBn = "খাঁটি ঔষধ, ১০% ছাড় ও ফ্রি হোম ডেলিভারি"
        ),
        // 12. Pharmacy & Pathology — Social Promo
        PreMadeMedicalTemplate(
            templateId = "tpl_social_pathology_lab",
            nameEn = "Home Sample Lab Post",
            nameBn = "ডিজিটাল প্যাথলজি সোশ্যাল পোস্ট",
            tagBadge = "Social 1:1",
            category = MedicalCategory.PHARMACY_PATHOLOGY,
            aspectRatio = BannerAspectRatio.SOCIAL_SQUARE,
            formatGroup = TemplateFormatGroup.SOCIAL_CARD,
            themeColorHex = "#15803D",
            accentColorHex = "#EA580C",
            backgroundColorHex = "#F0FDF4",
            bengaliFont = BengaliFontOption.HIND_SILIGURI,
            englishFont = EnglishFontOption.PLUS_JAKARTA_SANS,
            previewDoctorLine = "ডিজিটাল প্যাথলজি ও ব্লাড টেস্ট",
            previewSubtitleBn = "বাসা থেকে নমুনা সংগ্রহ ও দ্রুত রিপোর্ট"
        ),
        // 13. Prestige Gold — Executive Doctor Visiting Card
        PreMadeMedicalTemplate(
            templateId = "tpl_card_gold_executive",
            nameEn = "Executive Consultant Card",
            nameBn = "সিনিয়র কনসালটেন্ট ভিজিটিং কার্ড",
            tagBadge = "Card 1.75:1",
            category = MedicalCategory.GENERAL_PHYSICIAN,
            aspectRatio = BannerAspectRatio.VISITING_CARD,
            formatGroup = TemplateFormatGroup.SOCIAL_CARD,
            themeColorHex = "#1E293B",
            accentColorHex = "#D97706",
            backgroundColorHex = "#FFFBEB",
            bengaliFont = BengaliFontOption.NOTO_SERIF_BENGALI,
            englishFont = EnglishFontOption.PLAYFAIR_DISPLAY,
            previewDoctorLine = "Dr. Tanvir Ahmed • Medicine",
            previewSubtitleBn = "এক্সিকিউটিভ চেম্বার ভিজিটিং কার্ড"
        ),
        // 14. Ophthalmology — Rx Prescription Header
        PreMadeMedicalTemplate(
            templateId = "tpl_rx_eye_clinic",
            nameEn = "Ophthalmology Rx Pad",
            nameBn = "চক্ষু রোগ প্রেসক্রিপশন হেডার",
            tagBadge = "Rx 3:1",
            category = MedicalCategory.OPHTHALMOLOGY_EYECARE,
            aspectRatio = BannerAspectRatio.PRESCRIPTION_HEADER,
            formatGroup = TemplateFormatGroup.PRESCRIPTION,
            themeColorHex = "#0F766E",
            accentColorHex = "#0284C7",
            backgroundColorHex = "#FFFFFF",
            bengaliFont = BengaliFontOption.NOTO_SERIF_BENGALI,
            englishFont = EnglishFontOption.PLAYFAIR_DISPLAY,
            previewDoctorLine = "Dr. Saiful Islam • MBBS, DO, FCPS",
            previewSubtitleBn = "চক্ষু ও ফ্যাকো সার্জারি প্রেসক্রিপশন"
        )
    )

    fun createProjectFromTemplate(
        template: PreMadeMedicalTemplate,
        userId: String = "local_user",
        projectId: String = "banner_${template.templateId}_${System.currentTimeMillis()}"
    ): BannerProjectDomain {
        val form = defaultFormDataForCategory(template.category)
        val rawLayers = if (template.aspectRatio == BannerAspectRatio.PRESCRIPTION_HEADER) {
            buildPrescriptionHeaderLayers(
                form = form,
                themeHex = template.themeColorHex,
                accentHex = template.accentColorHex,
                bnFont = template.bengaliFont,
                enFont = template.englishFont
            )
        } else {
            buildDefaultLayersForCategory(
                category = template.category,
                form = form,
                themeHex = template.themeColorHex,
                accentHex = template.accentColorHex,
                bnFont = template.bengaliFont,
                enFont = template.englishFont
            )
        }
        return BannerProjectDomain(
            id = projectId,
            userId = userId,
            title = "${template.nameBn} • ${template.nameEn}",
            category = template.category,
            aspectRatio = template.aspectRatio,
            formData = form,
            themeColorHex = template.themeColorHex,
            accentColorHex = template.accentColorHex,
            backgroundColorHex = template.backgroundColorHex,
            bengaliFont = template.bengaliFont,
            englishFont = template.englishFont,
            layers = reflowLayersForAspectRatio(rawLayers, template.aspectRatio),
            syncedToCloud = false
        )
    }

    /**
     * Dedicated 3:1 Prescription Pad Header (Rx) layout:
     * Left = Doctor Name, Credentials, Hospital Affiliation & BMDC Reg.
     * Center = Clinic Emblem Crest + Rx Badge.
     * Right = Clinic Name, Chamber Hours & Appointment Contact.
     */
    fun buildPrescriptionHeaderLayers(
        form: BannerFormData,
        themeHex: String,
        accentHex: String,
        bnFont: BengaliFontOption,
        enFont: EnglishFontOption
    ): List<CanvasLayer> {
        return listOf(
            // Top slim accent bar with clinic name
            CanvasLayer(
                layerId = "rx_clinic_bar",
                name = "Rx Top Clinic Banner",
                type = LayerType.SHAPE_BANNER,
                bindingKey = LayerBindingKey.CLINIC_NAME,
                xPercent = 0.02f,
                yPercent = 0.04f,
                widthPercent = 0.96f,
                heightPercent = 0.21f,
                zIndex = 1,
                fontSizeSp = 15,
                textColorHex = "#FFFFFF",
                backgroundColorHex = themeHex,
                customText = form.clinicName,
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.ROUNDED_RECT
            ),
            // Left: Doctor Name
            CanvasLayer(
                layerId = "rx_doctor_name",
                name = "Doctor Name (Left)",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.DOCTOR_NAME,
                xPercent = 0.03f,
                yPercent = 0.29f,
                widthPercent = 0.44f,
                heightPercent = 0.18f,
                zIndex = 2,
                fontSizeSp = 15,
                textColorHex = themeHex,
                backgroundColorHex = "#00000000",
                customText = form.doctorName,
                bengaliFont = bnFont,
                englishFont = enFont
            ),
            // Left: Qualifications
            CanvasLayer(
                layerId = "rx_qualifications",
                name = "Degrees & Credentials",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.QUALIFICATIONS,
                xPercent = 0.03f,
                yPercent = 0.47f,
                widthPercent = 0.44f,
                heightPercent = 0.20f,
                zIndex = 3,
                fontSizeSp = 10,
                textColorHex = "#1E293B",
                backgroundColorHex = "#00000000",
                customText = form.qualifications,
                bengaliFont = bnFont,
                englishFont = enFont
            ),
            // Left: BMDC Registration Badge
            CanvasLayer(
                layerId = "rx_bmdc_reg",
                name = "BMDC Registration No.",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.REGISTRATION_NO,
                xPercent = 0.03f,
                yPercent = 0.70f,
                widthPercent = 0.28f,
                heightPercent = 0.16f,
                zIndex = 4,
                fontSizeSp = 9,
                textColorHex = themeHex,
                backgroundColorHex = "#E2E8F0",
                customText = form.registrationNo,
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.PILL
            ),
            // Center: Clinic Crest Logo
            CanvasLayer(
                layerId = "rx_center_logo",
                name = "Rx Center Crest Emblem",
                type = LayerType.LOGO_BADGE,
                bindingKey = LayerBindingKey.NONE,
                xPercent = 0.485f,
                yPercent = 0.30f,
                widthPercent = 0.09f,
                heightPercent = 0.36f,
                zIndex = 5,
                backgroundColorHex = "#FFFFFF",
                frameShape = FrameShape.CIRCLE,
                avatarPreset = 1
            ),
            // Center: Rx Symbol Pill
            CanvasLayer(
                layerId = "rx_symbol_badge",
                name = "Rx Prescription Badge",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.NONE,
                xPercent = 0.485f,
                yPercent = 0.70f,
                widthPercent = 0.09f,
                heightPercent = 0.18f,
                zIndex = 6,
                fontSizeSp = 13,
                textColorHex = "#FFFFFF",
                backgroundColorHex = accentHex,
                customText = "Rx",
                bengaliFont = bnFont,
                englishFont = EnglishFontOption.PLAYFAIR_DISPLAY,
                frameShape = FrameShape.PILL
            ),
            // Right: Specialty Highlight
            CanvasLayer(
                layerId = "rx_specialty_right",
                name = "Specialty Note (Right)",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.SPECIALTY_EXTRA_1,
                xPercent = 0.60f,
                yPercent = 0.29f,
                widthPercent = 0.37f,
                heightPercent = 0.22f,
                zIndex = 7,
                fontSizeSp = 10,
                textColorHex = accentHex,
                backgroundColorHex = "#00000000",
                customText = form.specialtyField1,
                bengaliFont = bnFont,
                englishFont = enFont
            ),
            // Right: Chamber Schedule & Contact Footer
            CanvasLayer(
                layerId = "rx_schedule_contact",
                name = "Chamber Timing & Serial",
                type = LayerType.SCHEDULE_CARD,
                bindingKey = LayerBindingKey.SCHEDULE_TIMING,
                xPercent = 0.60f,
                yPercent = 0.53f,
                widthPercent = 0.37f,
                heightPercent = 0.38f,
                zIndex = 8,
                fontSizeSp = 9,
                textColorHex = "#FFFFFF",
                backgroundColorHex = "#0F172A",
                customText = "${form.scheduleText}\n${form.contactText} • ${form.addressText}",
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.ROUNDED_RECT
            )
        )
    }

    fun createStarterProject(
        category: MedicalCategory,
        userId: String = "local_user",
        aspectRatio: BannerAspectRatio = BannerAspectRatio.CHAMBER_SIGNBOARD,
        projectId: String = "preset_${category.name.lowercase()}"
    ): BannerProjectDomain {
        val form = defaultFormDataForCategory(category)
        val bnFont = BengaliFontOption.HIND_SILIGURI
        val enFont = EnglishFontOption.PLUS_JAKARTA_SANS
        val layers = if (aspectRatio == BannerAspectRatio.PRESCRIPTION_HEADER) {
            buildPrescriptionHeaderLayers(
                form = form,
                themeHex = category.defaultThemeHex,
                accentHex = category.defaultAccentHex,
                bnFont = bnFont,
                enFont = enFont
            )
        } else {
            buildDefaultLayersForCategory(
                category = category,
                form = form,
                themeHex = category.defaultThemeHex,
                accentHex = category.defaultAccentHex,
                bnFont = bnFont,
                enFont = enFont
            )
        }
        return BannerProjectDomain(
            id = projectId,
            userId = userId,
            title = "${category.titleBn} (${aspectRatio.displayTitle})",
            category = category,
            aspectRatio = aspectRatio,
            formData = form,
            themeColorHex = category.defaultThemeHex,
            accentColorHex = category.defaultAccentHex,
            backgroundColorHex = category.defaultBgHex,
            bengaliFont = bnFont,
            englishFont = enFont,
            layers = reflowLayersForAspectRatio(layers, aspectRatio),
            syncedToCloud = false
        )
    }

    fun buildDefaultLayersForCategory(
        category: MedicalCategory,
        form: BannerFormData,
        themeHex: String,
        accentHex: String,
        bnFont: BengaliFontOption,
        enFont: EnglishFontOption
    ): List<CanvasLayer> {
        return listOf(
            // Layer 1: Top Header Banner Ribbon (Clinic Name)
            CanvasLayer(
                layerId = "layer_clinic_header",
                name = "Clinic Header Ribbon",
                type = LayerType.SHAPE_BANNER,
                bindingKey = LayerBindingKey.CLINIC_NAME,
                xPercent = 0.03f,
                yPercent = 0.03f,
                widthPercent = 0.94f,
                heightPercent = 0.13f,
                zIndex = 1,
                fontSizeSp = 19,
                textColorHex = "#FFFFFF",
                backgroundColorHex = themeHex,
                customText = form.clinicName,
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.ROUNDED_RECT
            ),
            // Layer 2: Clinic Logo Emblem (Top Left overlay)
            CanvasLayer(
                layerId = "layer_clinic_logo",
                name = "Clinic Emblem Badge",
                type = LayerType.LOGO_BADGE,
                bindingKey = LayerBindingKey.NONE,
                xPercent = 0.05f,
                yPercent = 0.045f,
                widthPercent = 0.09f,
                heightPercent = 0.10f,
                zIndex = 10,
                fontSizeSp = 12,
                textColorHex = "#FFFFFF",
                backgroundColorHex = "#FFFFFF",
                customText = "LOGO",
                frameShape = FrameShape.CIRCLE,
                avatarPreset = 1
            ),
            // Layer 3: Specialty Highlight Pill (Specialty Field 1)
            CanvasLayer(
                layerId = "layer_specialty_badge",
                name = "Specialty Tech / Highlight",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.SPECIALTY_EXTRA_1,
                xPercent = 0.03f,
                yPercent = 0.175f,
                widthPercent = 0.66f,
                heightPercent = 0.085f,
                zIndex = 2,
                fontSizeSp = 12,
                textColorHex = "#FFFFFF",
                backgroundColorHex = accentHex,
                customText = form.specialtyField1,
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.PILL
            ),
            // Layer 4: Doctor Name & Qualifications Card
            CanvasLayer(
                layerId = "layer_doctor_name",
                name = "Doctor Name & Title",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.DOCTOR_NAME,
                xPercent = 0.03f,
                yPercent = 0.275f,
                widthPercent = 0.65f,
                heightPercent = 0.11f,
                zIndex = 3,
                fontSizeSp = 20,
                textColorHex = themeHex,
                backgroundColorHex = "#00000000",
                customText = form.doctorName,
                bengaliFont = bnFont,
                englishFont = enFont
            ),
            // Layer 5: Qualifications & Degrees
            CanvasLayer(
                layerId = "layer_qualifications",
                name = "Degrees & Credentials",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.QUALIFICATIONS,
                xPercent = 0.03f,
                yPercent = 0.385f,
                widthPercent = 0.65f,
                heightPercent = 0.09f,
                zIndex = 4,
                fontSizeSp = 13,
                textColorHex = "#1E293B",
                backgroundColorHex = "#00000000",
                customText = form.qualifications,
                bengaliFont = bnFont,
                englishFont = enFont
            ),
            // Layer 6: BMDC / License Registration Badge
            CanvasLayer(
                layerId = "layer_reg_no",
                name = "BMDC / License Badge",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.REGISTRATION_NO,
                xPercent = 0.03f,
                yPercent = 0.48f,
                widthPercent = 0.34f,
                heightPercent = 0.07f,
                zIndex = 5,
                fontSizeSp = 11,
                textColorHex = themeHex,
                backgroundColorHex = "#E2E8F0",
                customText = form.registrationNo,
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.PILL
            ),
            // Layer 7: Treatment / Services List Box
            CanvasLayer(
                layerId = "layer_treatments_box",
                name = "Treatment & Service List",
                type = LayerType.TREATMENT_LIST_BOX,
                bindingKey = LayerBindingKey.TREATMENT_LIST,
                xPercent = 0.03f,
                yPercent = 0.565f,
                widthPercent = 0.65f,
                heightPercent = 0.25f,
                zIndex = 6,
                fontSizeSp = 12,
                textColorHex = "#0F172A",
                backgroundColorHex = "#FFFFFF",
                customText = form.treatmentsText,
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.ROUNDED_RECT
            ),
            // Layer 8: Doctor Photo Layer (Right Side Framed Portrait)
            CanvasLayer(
                layerId = "layer_doctor_photo",
                name = "Doctor Portrait Layer",
                type = LayerType.DOCTOR_PHOTO,
                bindingKey = LayerBindingKey.NONE,
                xPercent = 0.71f,
                yPercent = 0.18f,
                widthPercent = 0.25f,
                heightPercent = 0.50f,
                zIndex = 8,
                fontSizeSp = 12,
                textColorHex = "#FFFFFF",
                backgroundColorHex = themeHex,
                customText = category.badgeSubtitleBn,
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.ARCH,
                avatarPreset = 0
            ),
            // Layer 9: Secondary Specialty Highlight Note (Under Portrait)
            CanvasLayer(
                layerId = "layer_specialty_note2",
                name = "Secondary Highlight / Offer",
                type = LayerType.TEXT,
                bindingKey = LayerBindingKey.SPECIALTY_EXTRA_2,
                xPercent = 0.695f,
                yPercent = 0.695f,
                widthPercent = 0.275f,
                heightPercent = 0.12f,
                zIndex = 7,
                fontSizeSp = 11,
                textColorHex = "#FFFFFF",
                backgroundColorHex = themeHex,
                customText = form.specialtyField2,
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.ROUNDED_RECT
            ),
            // Layer 10: Bottom Schedule, Contact & Address Bar
            CanvasLayer(
                layerId = "layer_schedule_footer",
                name = "Schedule & Contact Footer",
                type = LayerType.SCHEDULE_CARD,
                bindingKey = LayerBindingKey.SCHEDULE_TIMING,
                xPercent = 0.03f,
                yPercent = 0.83f,
                widthPercent = 0.94f,
                heightPercent = 0.145f,
                zIndex = 9,
                fontSizeSp = 12,
                textColorHex = "#FFFFFF",
                backgroundColorHex = "#0F172A",
                customText = "${form.scheduleText}\n${form.contactText} • ${form.addressText}",
                bengaliFont = bnFont,
                englishFont = enFont,
                frameShape = FrameShape.ROUNDED_RECT
            )
        )
    }

    /**
     * Real-time Form-to-Layer Binder: updates the text of any layer bound to a Smart Form field
     * while preserving user-customized layer coordinates, colors, visibility, and fonts.
     */
    fun applyFormToLayers(
        layers: List<CanvasLayer>,
        form: BannerFormData
    ): List<CanvasLayer> {
        return layers.map { layer ->
            when (layer.bindingKey) {
                LayerBindingKey.NONE -> layer
                LayerBindingKey.SCHEDULE_TIMING -> {
                    val combinedFooter = buildString {
                        if (form.scheduleText.isNotBlank()) append(form.scheduleText)
                        if (form.contactText.isNotBlank()) {
                            if (isNotEmpty()) append("\n")
                            append(form.contactText)
                        }
                        if (form.addressText.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(form.addressText)
                        }
                    }
                    layer.copy(customText = combinedFooter)
                }
                else -> {
                    val resolved = form.resolveBoundText(layer.bindingKey, layer.customText)
                    layer.copy(customText = resolved)
                }
            }
        }
    }

    /**
     * Intelligently adjusts layer font sizes and proportions when switching aspect ratios.
     * When transitioning into or out of the ultra-wide 3:1 Rx Prescription Pad Header,
     * rebuilds the structured layout while preserving user form data, custom photos, theme, and fonts.
     */
    fun adaptLayersForAspectRatioChange(
        current: BannerProjectDomain,
        targetRatio: BannerAspectRatio
    ): List<CanvasLayer> {
        val wasRx = current.aspectRatio == BannerAspectRatio.PRESCRIPTION_HEADER
        val willBeRx = targetRatio == BannerAspectRatio.PRESCRIPTION_HEADER
        if (wasRx != willBeRx) {
            val savedLogoUri = current.layers.firstOrNull {
                it.type == LayerType.LOGO_BADGE && it.customImageUri.isNotBlank()
            }?.customImageUri.orEmpty()
            val savedPhotoUri = current.layers.firstOrNull {
                it.type == LayerType.DOCTOR_PHOTO && it.customImageUri.isNotBlank()
            }?.customImageUri.orEmpty()

            val rebuilt = if (willBeRx) {
                buildPrescriptionHeaderLayers(
                    form = current.formData,
                    themeHex = current.themeColorHex,
                    accentHex = current.accentColorHex,
                    bnFont = current.bengaliFont,
                    enFont = current.englishFont
                )
            } else {
                buildDefaultLayersForCategory(
                    category = current.category,
                    form = current.formData,
                    themeHex = current.themeColorHex,
                    accentHex = current.accentColorHex,
                    bnFont = current.bengaliFont,
                    enFont = current.englishFont
                )
            }.map { layer ->
                when {
                    layer.type == LayerType.LOGO_BADGE && savedLogoUri.isNotBlank() ->
                        layer.copy(customImageUri = savedLogoUri)
                    layer.type == LayerType.DOCTOR_PHOTO && savedPhotoUri.isNotBlank() ->
                        layer.copy(customImageUri = savedPhotoUri)
                    else -> layer
                }
            }
            return reflowLayersForAspectRatio(rebuilt, targetRatio)
        }
        return reflowLayersForAspectRatio(current.layers, targetRatio)
    }

    fun reflowLayersForAspectRatio(
        layers: List<CanvasLayer>,
        targetRatio: BannerAspectRatio
    ): List<CanvasLayer> {
        val fontScale = when (targetRatio) {
            BannerAspectRatio.PRESCRIPTION_HEADER -> 0.88f
            BannerAspectRatio.VISITING_CARD -> 0.92f
            BannerAspectRatio.SOCIAL_SQUARE -> 1.02f
            BannerAspectRatio.PRINT_POSTER -> 1.05f
            BannerAspectRatio.CHAMBER_SIGNBOARD -> 1.0f
            BannerAspectRatio.SOCIAL_LANDSCAPE -> 0.98f
        }
        return layers.map { layer ->
            val adjustedFont = (layer.fontSizeSp * fontScale).toInt().coerceIn(9, 36)
            layer.copy(
                xPercent = layer.xPercent.coerceIn(0.01f, (1f - layer.widthPercent).coerceAtLeast(0.01f)),
                yPercent = layer.yPercent.coerceIn(0.01f, (1f - layer.heightPercent).coerceAtLeast(0.01f)),
                fontSizeSp = adjustedFont
            )
        }
    }
}
