package com.arshfaris.xflox

import com.arshfaris.xflox.ui.components.LiquidChatTheme
import com.arshfaris.xflox.ui.components.LiquidKeyboardTheme
import com.arshfaris.xflox.ui.components.predictHindiEnglishWords
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiquidChatKeyboardTest {

    @Test
    fun liquidKeyboardHasThreeThemesWithAquaFallback() {
        assertEquals(3, LiquidKeyboardTheme.entries.size)
        assertEquals(
            listOf(
                LiquidKeyboardTheme.AQUA_SPLASH,
                LiquidKeyboardTheme.NEON_CYBER,
                LiquidKeyboardTheme.MIDNIGHT_GOLD
            ),
            LiquidKeyboardTheme.entries
        )
        assertEquals(LiquidKeyboardTheme.AQUA_SPLASH, LiquidKeyboardTheme.fromId("unknown_id"))
        assertEquals(LiquidKeyboardTheme.NEON_CYBER, LiquidKeyboardTheme.fromId(LiquidKeyboardTheme.NEON_CYBER.id))
        assertEquals(LiquidKeyboardTheme.MIDNIGHT_GOLD, LiquidKeyboardTheme.fromId(LiquidKeyboardTheme.MIDNIGHT_GOLD.id))
    }

    @Test
    fun liquidChatHasFiveThemesWithSapphireFallback() {
        assertEquals(5, LiquidChatTheme.entries.size)
        assertEquals(
            listOf(
                LiquidChatTheme.SAPPHIRE_AURA,
                LiquidChatTheme.AQUA_OCEAN,
                LiquidChatTheme.CYBER_NEON,
                LiquidChatTheme.OBSIDIAN_GOLD,
                LiquidChatTheme.AURORA_VIOLET
            ),
            LiquidChatTheme.entries
        )
        assertEquals(LiquidChatTheme.SAPPHIRE_AURA, LiquidChatTheme.fromId(null))
        assertEquals(LiquidChatTheme.SAPPHIRE_AURA, LiquidChatTheme.fromId("nonexistent"))
        assertEquals(LiquidChatTheme.CYBER_NEON, LiquidChatTheme.fromId(LiquidChatTheme.CYBER_NEON.id))
        assertEquals(LiquidChatTheme.OBSIDIAN_GOLD, LiquidChatTheme.fromId(LiquidChatTheme.OBSIDIAN_GOLD.id))
    }

    @Test
    fun predictionsIncludeCoreHindiEnglishWordsAndMatchPrefixes() {
        val defaults = predictHindiEnglishWords("")
        assertTrue(defaults.contains("ho"))
        assertTrue(defaults.contains("hai"))
        assertTrue(defaults.contains("to"))

        val prefixMatches = predictHindiEnglishWords("kya h")
        assertTrue(prefixMatches.isNotEmpty())
        assertTrue(prefixMatches.all { it.startsWith("h", ignoreCase = true) })
    }
}
