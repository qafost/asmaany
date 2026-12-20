package com.qafost.asmaany.data

/**
 * تطبيع النص العربي للبحث: بيتجاهل التشكيل وأشكال الألف والهمزات
 * والتاء المربوطة والياء، ويوحّد الأرقام العربية.
 * عشان «اغنيه» تلاقي «أغنية»، و«فاطمه» تلاقي «فاطمة».
 */
object ArabicText {

    private val diacritics = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    fun normalize(input: String): String {
        var text = input.trim().lowercase()
        text = diacritics.replace(text, "")
        val builder = StringBuilder(text.length)
        for (ch in text) {
            builder.append(
                when (ch) {
                    'أ', 'إ', 'آ', 'ٱ', 'ا' -> 'ا'
                    'ة' -> 'ه'
                    'ى', 'ي', 'ئ' -> 'ي'
                    'ؤ' -> 'و'
                    'ء' -> '\u0000'
                    '٠' -> '0'
                    '١' -> '1'
                    '٢' -> '2'
                    '٣' -> '3'
                    '٤' -> '4'
                    '٥' -> '5'
                    '٦' -> '6'
                    '٧' -> '7'
                    '٨' -> '8'
                    '٩' -> '9'
                    else -> ch
                },
            )
        }
        return builder.toString().replace("\u0000", "")
    }

    /** مطابقة متسامحة: كل كلمة في الاستعلام لازم تكون موجودة في النص. */
    fun matches(query: String, vararg fields: String): Boolean {
        val normalizedQuery = normalize(query)
        if (normalizedQuery.isBlank()) return true
        val haystack = fields.joinToString(" ") { normalize(it) }
        return normalizedQuery.split(" ").filter { it.isNotBlank() }.all { haystack.contains(it) }
    }
}
