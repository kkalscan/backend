package ru.kkalscan

import kotlin.test.Test
import kotlin.test.assertEquals

class AppConfigTest {
    @Test
    fun normalizeOpenRouterModel_migratesRemovedGemini20() {
        assertEquals("google/gemini-3.5-flash-lite", normalizeOpenRouterModel("google/gemini-2.0-flash-001"))
    }

    @Test
    fun normalizeOpenRouterModel_migratesRemovedGemini25Flash() {
        assertEquals("google/gemini-3.5-flash-lite", normalizeOpenRouterModel("google/gemini-2.5-flash"))
    }

    @Test
    fun normalizeOpenRouterModel_keepsLiveDefault() {
        assertEquals("google/gemini-3.5-flash-lite", normalizeOpenRouterModel("google/gemini-3.5-flash-lite"))
    }

    @Test
    fun normalizeOpenRouterModel_keepsCustomModel() {
        assertEquals("openai/gpt-4o-mini", normalizeOpenRouterModel("openai/gpt-4o-mini"))
    }
}
