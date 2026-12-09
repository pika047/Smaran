package com.smaran.feature.settings

/**
 * Languages Smaran is translated into. Each name is written in its own script, so a
 * person can always find their language, whatever language the app is showing.
 * Adding a language: add an entry here, a values-<tag> folder of strings in every
 * module, and the tag to app/src/main/res/xml/locales_config.xml.
 */
internal enum class AppLanguage(val tag: String, val nativeName: String) {
    English("en", "English"),
    Hindi("hi", "हिन्दी"),
    Bengali("bn", "বাংলা"),
    Marathi("mr", "मराठी"),
    Tamil("ta", "தமிழ்"),
    Telugu("te", "తెలుగు"),
    ;

    companion object {
        /** The listed language for a saved tag such as "hi" or "hi-IN", or null for the phone's language. */
        fun fromTag(tag: String?): AppLanguage? {
            val language = tag?.substringBefore('-')?.lowercase() ?: return null
            return entries.firstOrNull { it.tag == language }
        }
    }
}
