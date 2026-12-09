package com.smaran.app.language

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import com.smaran.core.domain.settings.AppLanguageSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Android 13+ uses the system's per-app language; older versions use [StoredLanguage]. */
@Singleton
internal class AndroidAppLanguageSettings @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppLanguageSettings {

    override fun current(): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            localeManager().applicationLocales.takeUnless { it.isEmpty }?.get(0)?.toLanguageTag()
        } else {
            StoredLanguage.read(context)
        }

    override fun choose(tag: String?): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            localeManager().applicationLocales =
                if (tag == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
            return false
        }
        StoredLanguage.write(context, tag)
        StoredLanguage.applyToApp(context)
        return true
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun localeManager(): LocaleManager = context.getSystemService(LocaleManager::class.java)
}
