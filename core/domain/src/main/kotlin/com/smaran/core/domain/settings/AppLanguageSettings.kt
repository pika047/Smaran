package com.smaran.core.domain.settings

/** The language Smaran shows itself in, chosen inside the app rather than for the whole phone. */
interface AppLanguageSettings {
    /** Language tag the person picked, such as "hi", or null when Smaran follows the phone. */
    fun current(): String?

    /**
     * Saves [tag] and applies it. Null means follow the phone's language again.
     * Returns true when the open screen must be rebuilt to show the new language
     * (Android 12 and older). From Android 13 the system rebuilds it.
     */
    fun choose(tag: String?): Boolean
}
