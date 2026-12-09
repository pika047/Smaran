package com.smaran.app.language

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import java.util.Locale

/**
 * Applies the chosen language on Android 12 and older, which have no per-app language
 * setting. From Android 13 the system's LocaleManager stores and applies it instead,
 * so everything here does nothing there.
 *
 * Kept free of Hilt because it runs in attachBaseContext, before injection.
 */
internal object StoredLanguage {
    private const val PREFS = "smaran_settings"
    private const val KEY = "language"

    private val usesSystemSetting: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    fun read(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)

    fun write(context: Context, tag: String?) {
        val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (tag == null) editor.remove(KEY) else editor.putString(KEY, tag)
        editor.apply()
    }

    /** A context that shows the chosen language. Used by the activity. */
    fun wrap(base: Context): Context {
        if (usesSystemSetting) return base
        val locale = chosenLocale(base)
        Locale.setDefault(locale)
        return base.createConfigurationContext(configFor(base.resources, locale))
    }

    /**
     * Switches the app-wide resources too, so notifications and calendar titles made
     * outside the activity also use the chosen language.
     */
    @Suppress("DEPRECATION") // The only way to change the application's own resources before Android 13.
    fun applyToApp(context: Context) {
        if (usesSystemSetting) return
        val locale = chosenLocale(context)
        Locale.setDefault(locale)
        val resources = context.applicationContext.resources
        resources.updateConfiguration(configFor(resources, locale), resources.displayMetrics)
    }

    private fun chosenLocale(context: Context): Locale =
        read(context)?.let(Locale::forLanguageTag) ?: Resources.getSystem().configuration.locales[0]

    private fun configFor(resources: Resources, locale: Locale) =
        Configuration(resources.configuration).apply { setLocale(locale) }
}
