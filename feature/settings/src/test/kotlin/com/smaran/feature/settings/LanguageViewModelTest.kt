package com.smaran.feature.settings

import com.smaran.core.domain.settings.AppLanguageSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageViewModelTest {
    private class FakeSettings(var tag: String?, private val needsRestart: Boolean = true) : AppLanguageSettings {
        var chooseCalls = 0
        override fun current(): String? = tag
        override fun choose(tag: String?): Boolean {
            chooseCalls++
            this.tag = tag
            return needsRestart
        }
    }

    @Test
    fun `starts on the saved language, matching regional tags`() {
        val viewModel = LanguageViewModel(FakeSettings("hi-IN"))
        assertEquals(AppLanguage.Hindi, viewModel.uiState.value.selected)
    }

    @Test
    fun `no saved language means following the phone`() {
        assertNull(LanguageViewModel(FakeSettings(null)).uiState.value.selected)
    }

    @Test
    fun `choosing saves the tag and reports whether to rebuild the screen`() {
        val settings = FakeSettings(null)
        val viewModel = LanguageViewModel(settings)

        assertTrue(viewModel.choose(AppLanguage.Tamil))
        assertEquals("ta", settings.tag)
        assertEquals(AppLanguage.Tamil, viewModel.uiState.value.selected)

        assertTrue(viewModel.choose(null))
        assertNull(settings.tag)
    }

    @Test
    fun `choosing the current language does nothing`() {
        val settings = FakeSettings("bn")
        val viewModel = LanguageViewModel(settings)
        assertFalse(viewModel.choose(AppLanguage.Bengali))
        assertEquals(0, settings.chooseCalls)
    }
}
