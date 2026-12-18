package com.padippupal.app

import com.padippupal.app.ui.theme.BotanicalSageDarkPalette
import com.padippupal.app.ui.theme.BotanicalSageLightPalette
import com.padippupal.app.ui.theme.ThemeMode
import com.padippupal.app.ui.theme.formatBoardBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PadippuPalThemeTest {
    @Test
    fun themeModeParsesStoredKeysAndFallsBackToSystem() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorage("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorage("DARK"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage("system"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage("unknown"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromStorage(null))
    }

    @Test
    fun boardBadgeFormatsShortLabelsCleanly() {
        assertEquals("TN Board", formatBoardBadge("Tamil Nadu State Board"))
        assertEquals("CBSE", formatBoardBadge("CBSE"))
        assertEquals("CBSE", formatBoardBadge("   "))
    }

    @Test
    fun lightAndDarkPalettesRemainDistinctAndTyped() {
        assertFalse(BotanicalSageLightPalette.isDark)
        assertTrue(BotanicalSageDarkPalette.isDark)
        assertNotEquals(BotanicalSageLightPalette.canvas, BotanicalSageDarkPalette.canvas)
        assertNotEquals(BotanicalSageLightPalette.inkPrimary, BotanicalSageDarkPalette.inkPrimary)
    }
}
