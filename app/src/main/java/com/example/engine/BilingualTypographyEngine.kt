package com.example.engine

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.MetricAffectingSpan
import android.text.style.RelativeSizeSpan
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.BengaliFontOption
import com.example.model.EnglishFontOption
import com.example.model.LayerBindingKey
import com.example.ui.theme.HindSiliguriFontFamily
import com.example.ui.theme.NotoSerifBengaliFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Bilingual Typography Engine that detects Bengali Unicode blocks (\u0980-\u09FF)
 * and Latin/English scripts, seamlessly pairing distinct Bengali and English fonts
 * both in Jetpack Compose UI (via AnnotatedString) and in native Android offscreen
 * Canvas/StaticLayout bitmap export.
 */
object BilingualTypographyEngine {

    data class BilingualPhrasePreset(
        val labelEn: String,
        val textBnEn: String,
        val targetBinding: LayerBindingKey
    )

    val quickMedicalPhrases: List<BilingualPhrasePreset> = listOf(
        BilingualPhrasePreset(
            labelEn = "Chamber Hours",
            textBnEn = "রোগী দেখার সময়: প্রতিদিন বিকাল ৫টা - রাত ৯টা",
            targetBinding = LayerBindingKey.SCHEDULE_TIMING
        ),
        BilingualPhrasePreset(
            labelEn = "Serial Hotline",
            textBnEn = "সিরিয়ালের জন্য: 01711-000000, 01819-000000",
            targetBinding = LayerBindingKey.CONTACT_FOOTER
        ),
        BilingualPhrasePreset(
            labelEn = "BMDC Reg",
            textBnEn = "বিএমডিসি রেজিঃ নং: A-45821",
            targetBinding = LayerBindingKey.REGISTRATION_NO
        ),
        BilingualPhrasePreset(
            labelEn = "Emergency 24/7",
            textBnEn = "২৪ ঘণ্টা জরুরি চিকিৎসা ও অ্যাম্বুলেন্স সেবা",
            targetBinding = LayerBindingKey.SPECIALTY_EXTRA_2
        ),
        BilingualPhrasePreset(
            labelEn = "Digital Diagnostics",
            textBnEn = "ডিজিটাল এক্স-রে, ইসিজি, ৪ডি কালার ডপলার ইকো ও প্যাথলজি",
            targetBinding = LayerBindingKey.SPECIALTY_EXTRA_1
        ),
        BilingualPhrasePreset(
            labelEn = "Diabetes & Medicine",
            textBnEn = "মেডিসিন, ডায়াবেটিস, থাইরয়েড ও হরমোন রোগ চিকিৎসা",
            targetBinding = LayerBindingKey.TREATMENT_LIST
        ),
        BilingualPhrasePreset(
            labelEn = "Dental Care",
            textBnEn = "ব্যথামুক্ত রুট ক্যানেল, ডেন্টাল ইমপ্ল্যান্ট ও ব্রেসেস",
            targetBinding = LayerBindingKey.TREATMENT_LIST
        ),
        BilingualPhrasePreset(
            labelEn = "Mother & Child",
            textBnEn = "গর্ভকালীন চেকআপ, প্রসূতি সেবা ও নবজাতক টিকাদান",
            targetBinding = LayerBindingKey.TREATMENT_LIST
        ),
        BilingualPhrasePreset(
            labelEn = "Eye & Phaco",
            textBnEn = "সেলাইবিহীন ফ্যাকো ছানি অপারেশন ও কম্পিউটারে চক্ষু পরীক্ষা",
            targetBinding = LayerBindingKey.TREATMENT_LIST
        ),
        BilingualPhrasePreset(
            labelEn = "Pharmacy Delivery",
            textBnEn = "সকল ঔষধে বিশেষ ছাড় ও ফ্রি হোম ডেলিভারি সেবা",
            targetBinding = LayerBindingKey.SPECIALTY_EXTRA_2
        )
    )

    fun isBengaliChar(ch: Char): Boolean {
        val code = ch.code
        // Bengali Unicode block U+0980..U+09FF plus Bengali danda U+0964..U+0965
        return (code in 0x0980..0x09FF) || (code in 0x0964..0x0965)
    }

    private fun isJoinerChar(ch: Char): Boolean {
        // ZWJ / ZWNJ used in Bengali conjunct ligatures (যুক্তাক্ষর)
        return ch == '\u200D' || ch == '\u200C'
    }

    fun containsBengaliScript(text: String): Boolean = text.any { isBengaliChar(it) }
    fun containsEnglishScript(text: String): Boolean = text.any { it in 'A'..'Z' || it in 'a'..'z' }

    fun getComposeBengaliFont(option: BengaliFontOption): FontFamily = when (option) {
        BengaliFontOption.HIND_SILIGURI -> HindSiliguriFontFamily
        BengaliFontOption.NOTO_SERIF_BENGALI -> NotoSerifBengaliFontFamily
    }

    fun getComposeEnglishFont(option: EnglishFontOption): FontFamily = when (option) {
        EnglishFontOption.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
        EnglishFontOption.PLAYFAIR_DISPLAY -> PlayfairDisplayFontFamily
        EnglishFontOption.OUTFIT -> OutfitFontFamily
    }

    private fun initialScriptIsBengali(text: String): Boolean {
        // Look ahead past leading punctuation/bullets/whitespace to detect the first real letter
        for (ch in text) {
            if (isBengaliChar(ch)) return true
            if (ch.isLetterOrDigit()) return false
        }
        return false
    }

    /**
     * Segments mixed Bengali + English text into script runs so each script renders
     * in its dedicated bundled font family with balanced visual x-height and weight.
     */
    fun buildBilingualAnnotatedString(
        text: String,
        bengaliFont: BengaliFontOption,
        englishFont: EnglishFontOption,
        baseFontSizeSp: Float,
        fontWeight: FontWeight = FontWeight.SemiBold
    ): AnnotatedString {
        if (text.isEmpty()) return AnnotatedString("")
        val bnFamily = getComposeBengaliFont(bengaliFont)
        val enFamily = getComposeEnglishFont(englishFont)
        // Bengali glyphs with matras benefit from a 1.04x size boost to match Latin cap height visually
        val bnSize: TextUnit = (baseFontSizeSp * 1.04f).sp
        val enSize: TextUnit = baseFontSizeSp.sp

        return buildAnnotatedString {
            var index = 0
            var activeIsBengali = initialScriptIsBengali(text)
            var runStart = 0

            while (index < text.length) {
                val ch = text[index]
                val charIsBengali = when {
                    isBengaliChar(ch) -> true
                    isJoinerChar(ch) -> activeIsBengali
                    ch.isLetterOrDigit() -> false
                    else -> activeIsBengali // Keep spaces/punctuation attached to current script run
                }
                if (charIsBengali != activeIsBengali) {
                    val segment = text.substring(runStart, index)
                    withStyle(
                        SpanStyle(
                            fontFamily = if (activeIsBengali) bnFamily else enFamily,
                            fontSize = if (activeIsBengali) bnSize else enSize,
                            fontWeight = fontWeight
                        )
                    ) {
                        append(segment)
                    }
                    runStart = index
                    activeIsBengali = charIsBengali
                }
                index++
            }
            if (runStart < text.length) {
                val segment = text.substring(runStart)
                withStyle(
                    SpanStyle(
                        fontFamily = if (activeIsBengali) bnFamily else enFamily,
                        fontSize = if (activeIsBengali) bnSize else enSize,
                        fontWeight = fontWeight
                    )
                ) {
                    append(segment)
                }
            }
        }
    }

    fun loadNativeBengaliTypeface(context: Context, option: BengaliFontOption, bold: Boolean): Typeface {
        val resId = when (option) {
            BengaliFontOption.HIND_SILIGURI -> R.font.hind_siliguri
            BengaliFontOption.NOTO_SERIF_BENGALI -> R.font.noto_serif_bengali
        }
        val base = try {
            ResourcesCompat.getFont(context, resId) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        return Typeface.create(base, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    fun loadNativeEnglishTypeface(context: Context, option: EnglishFontOption, bold: Boolean): Typeface {
        val resId = when (option) {
            EnglishFontOption.PLUS_JAKARTA_SANS -> R.font.plus_jakarta_sans
            EnglishFontOption.PLAYFAIR_DISPLAY -> R.font.playfair_display
            EnglishFontOption.OUTFIT -> R.font.outfit
        }
        val base = try {
            ResourcesCompat.getFont(context, resId) ?: Typeface.SANS_SERIF
        } catch (_: Exception) {
            Typeface.SANS_SERIF
        }
        return Typeface.create(base, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    /**
     * Builds a native Android Spanned text with script-aware Typeface spans and safe
     * RelativeSizeSpan scaling (avoiding progressive TextPaint textSize drift) for
     * high-resolution offscreen StaticLayout PNG/JPEG rendering.
     */
    fun buildNativeBilingualSpanned(
        context: Context,
        text: String,
        bengaliFont: BengaliFontOption,
        englishFont: EnglishFontOption,
        bold: Boolean = true
    ): Spanned {
        val builder = SpannableStringBuilder(text)
        if (text.isEmpty()) return builder

        val bnTypeface = loadNativeBengaliTypeface(context, bengaliFont, bold)
        val enTypeface = loadNativeEnglishTypeface(context, englishFont, bold)

        fun applyRunSpans(start: Int, end: Int, isBn: Boolean) {
            if (end <= start) return
            builder.setSpan(
                CustomTypefaceSpan(if (isBn) bnTypeface else enTypeface),
                start,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            if (isBn) {
                builder.setSpan(
                    RelativeSizeSpan(1.04f),
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        var index = 0
        var activeIsBengali = initialScriptIsBengali(text)
        var runStart = 0

        while (index < text.length) {
            val ch = text[index]
            val charIsBengali = when {
                isBengaliChar(ch) -> true
                isJoinerChar(ch) -> activeIsBengali
                ch.isLetterOrDigit() -> false
                else -> activeIsBengali
            }
            if (charIsBengali != activeIsBengali) {
                applyRunSpans(runStart, index, activeIsBengali)
                runStart = index
                activeIsBengali = charIsBengali
            }
            index++
        }
        if (runStart < text.length) {
            applyRunSpans(runStart, text.length, activeIsBengali)
        }
        return builder
    }

    private class CustomTypefaceSpan(
        private val customTypeface: Typeface
    ) : MetricAffectingSpan() {
        override fun updateDrawState(ds: TextPaint) = applyCustomTypeFace(ds, customTypeface)
        override fun updateMeasureState(paint: TextPaint) = applyCustomTypeFace(paint, customTypeface)

        private fun applyCustomTypeFace(paint: Paint, tf: Typeface) {
            paint.typeface = tf
        }
    }

    fun parseColorSafe(hex: String, fallback: Color = Color.Black): Color {
        val clean = hex.trim()
        if (clean.isEmpty()) return fallback
        return try {
            Color(android.graphics.Color.parseColor(clean))
        } catch (_: Exception) {
            fallback
        }
    }

    fun parseAndroidColorIntSafe(hex: String, fallback: Int = android.graphics.Color.BLACK): Int {
        val clean = hex.trim()
        if (clean.isEmpty()) return fallback
        return try {
            android.graphics.Color.parseColor(clean)
        } catch (_: Exception) {
            fallback
        }
    }
}
