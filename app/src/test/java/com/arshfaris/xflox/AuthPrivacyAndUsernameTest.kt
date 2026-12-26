package com.arshfaris.xflox

import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.data.MAX_SAVED_ACCOUNTS
import com.arshfaris.xflox.data.SavedAccountEntry
import com.arshfaris.xflox.data.SavedAccountsPolicy
import com.arshfaris.xflox.data.SupabaseAuthService
import com.arshfaris.xflox.data.SupabaseSession
import com.arshfaris.xflox.model.UserIdentityPolicy
import com.arshfaris.xflox.model.suggestUsernameVariants
import com.arshfaris.xflox.ui.components.FOUNDER_CROWN_REACTION
import com.arshfaris.xflox.ui.components.hasFounderCrownReaction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthPrivacyAndUsernameTest {

    @Test
    fun sanitizeUsername_preservesValidRegistrationUsernameExactly() {
        assertEquals("arsh.faris_07", SupabaseAuthService.sanitizeUsername("  @Arsh.Faris_07  "))
        assertEquals("cooluser", SupabaseAuthService.sanitizeUsername("Cool User!!"))
        assertEquals("a.b_c", SupabaseAuthService.sanitizeUsername("...a..b_c..."))
    }

    @Test
    fun generateDefaultUsernameFromGoogle_combinesNameAndEmailPrefixWithUniqueSuffix() {
        val username = SupabaseAuthService.generateDefaultUsernameFromGoogle(
            fullName = "Zara Khan",
            email = "zkhan99@gmail.com",
            uniqueSeed = "uid-alpha-1"
        )
        assertTrue("Expected username to stay <= 24 chars, got: $username", username.length <= 24)
        assertTrue("Expected clean lowercase handle chars, got: $username", Regex("^[a-z0-9_]+$").matches(username))
        assertTrue("Expected name segment in handle: $username", username.contains("zarakha"))
        assertTrue("Expected email prefix segment in handle: $username", username.contains("zkhan"))
        assertTrue("Expected 4-digit numeric suffix: $username", Regex("_\\d{4}$").containsMatchIn(username))
    }

    @Test
    fun generateDefaultUsernameFromGoogle_avoidsDuplicatingMatchingNameAndEmailPrefix() {
        val username = SupabaseAuthService.generateDefaultUsernameFromGoogle(
            fullName = "Arsh Faris",
            email = "arshfaris@gmail.com",
            uniqueSeed = "uid-same-1"
        )
        assertTrue("Expected consolidated base without duplication: $username", username.startsWith("arshfaris_"))
        assertTrue("Expected 4-digit suffix: $username", Regex("^arshfaris_\\d{4}$").matches(username))
    }

    @Test
    fun generateDefaultUsernameFromGoogle_producesDistinctUsernamesForDifferentSeeds() {
        val first = SupabaseAuthService.generateDefaultUsernameFromGoogle(
            fullName = "Alex Roy",
            email = "alexroy@gmail.com",
            uniqueSeed = "user-seed-101"
        )
        val second = SupabaseAuthService.generateDefaultUsernameFromGoogle(
            fullName = "Alex Roy",
            email = "alexroy@gmail.com",
            uniqueSeed = "user-seed-202"
        )
        assertNotEquals(first, second)
    }

    @Test
    fun generateDefaultUsernameFromGoogle_fallsBackCleanlyWhenNameAndEmailAreEmpty() {
        val username = SupabaseAuthService.generateDefaultUsernameFromGoogle(
            fullName = "   ",
            email = "",
            uniqueSeed = "seed-fallback"
        )
        assertTrue("Expected xfloxuser fallback: $username", username.startsWith("xfloxuser_"))
    }

    @Test
    fun reservedImpersonationPolicy_blocksNonOwnerAndAllowsFounderEmail() {
        assertTrue(UserIdentityPolicy.isReservedImpersonationName("xflox_official", "someone@gmail.com"))
        assertTrue(UserIdentityPolicy.isReservedImpersonationName("admin_team", "user@yahoo.com"))
        assertTrue(UserIdentityPolicy.isReservedImpersonationName("app_owner", "user@gmail.com"))
        assertTrue(UserIdentityPolicy.isReservedImpersonationName("real.founder", "user@gmail.com"))

        assertNotNull(
            UserIdentityPolicy.validatePublicNameOrUsername(
                displayName = "Xflox Official",
                rawUsername = "zara_01",
                email = "zara@gmail.com"
            )
        )
        assertNull(
            UserIdentityPolicy.validatePublicNameOrUsername(
                displayName = "Xflox Founder",
                rawUsername = "xflox",
                email = AppConfig.FOUNDER_ADMIN_EMAIL
            )
        )
        assertFalse(UserIdentityPolicy.isReservedImpersonationName("xflox", AppConfig.FOUNDER_ADMIN_EMAIL))
    }

    @Test
    fun suggestUsernameVariants_neverSuggestsReservedKeywords() {
        val suggestions = suggestUsernameVariants("xflox_admin")
        assertTrue(suggestions.isNotEmpty())
        assertTrue(suggestions.none { UserIdentityPolicy.isReservedImpersonationName(it) })
    }

    @Test
    fun savedAccountsPolicy_enforcesFiveAccountLimitAndPreservesUnreadCount() {
        var list = emptyList<SavedAccountEntry>()
        for (i in 1..6) {
            list = SavedAccountsPolicy.upsertAccount(
                existing = list,
                session = SupabaseSession(
                    userId = "uid_$i",
                    email = "user$i@gmail.com",
                    fullName = "User $i",
                    username = "user_$i",
                    accessToken = "tok_$i"
                ),
                unreadCount = i,
                nowMs = i * 1_000L
            )
        }
        assertEquals(MAX_SAVED_ACCOUNTS, list.size)
        assertFalse(SavedAccountsPolicy.canAddAccount(list, "uid_7"))
        assertTrue(SavedAccountsPolicy.canAddAccount(list, "uid_6"))
        assertEquals("uid_6", list.first().session.userId)
        assertFalse(list.any { it.session.userId == "uid_1" })
    }

    @Test
    fun founderCrownReaction_detectsOnlyFounderCrown() {
        val founderUid = "founder-uid-1"
        assertTrue(
            hasFounderCrownReaction(
                reactions = mapOf("other-uid" to "❤️", founderUid to FOUNDER_CROWN_REACTION),
                founderUid = founderUid
            )
        )
        assertFalse(
            hasFounderCrownReaction(
                reactions = mapOf("other-uid" to FOUNDER_CROWN_REACTION),
                founderUid = founderUid
            )
        )
        assertFalse(
            hasFounderCrownReaction(
                reactions = mapOf(founderUid to "🔥"),
                founderUid = founderUid
            )
        )
    }
}
