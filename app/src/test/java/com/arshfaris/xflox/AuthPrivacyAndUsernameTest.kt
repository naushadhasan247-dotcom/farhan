package com.arshfaris.xflox

import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.data.AuthSession
import com.arshfaris.xflox.data.AuthValidationUtils
import com.arshfaris.xflox.data.MAX_SAVED_ACCOUNTS
import com.arshfaris.xflox.data.SavedAccountEntry
import com.arshfaris.xflox.data.SavedAccountsPolicy
import com.arshfaris.xflox.model.UserIdentityPolicy
import com.arshfaris.xflox.model.suggestUsernameVariants
import com.arshfaris.xflox.ui.components.FOUNDER_CROWN_REACTION
import com.arshfaris.xflox.ui.components.hasFounderCrownReaction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthPrivacyAndUsernameTest {

    @Test
    fun sanitizeUsername_preservesValidRegistrationUsername() {
        assertEquals("arshfaris_07", AuthValidationUtils.sanitizeUsername("  @ArshFaris_07  "))
        assertEquals("cooluser", AuthValidationUtils.sanitizeUsername("Cool User!!"))
        assertNull(AuthValidationUtils.validateUsername("arsh_07"))
        assertNotNull(AuthValidationUtils.validateUsername("ab"))
    }

    @Test
    fun emailValidation_acceptsValidAndRejectsInvalidEmails() {
        assertTrue(AuthValidationUtils.isValidEmail("arshfaris5507@gmail.com"))
        assertFalse(AuthValidationUtils.isValidEmail("invalid-email"))
        assertFalse(AuthValidationUtils.isValidEmail("a@b"))
        assertTrue(AuthValidationUtils.isValidPassword("secret123"))
        assertFalse(AuthValidationUtils.isValidPassword("123"))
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
    fun savedAccountsPolicy_enforcesFiveAccountLimit() {
        val list = (1..MAX_SAVED_ACCOUNTS).map { i ->
            SavedAccountEntry(
                session = AuthSession(
                    userId = "uid_$i",
                    email = "user$i@gmail.com",
                    displayName = "User $i",
                    username = "user_$i",
                    accessToken = "tok_$i"
                ),
                unreadCount = i
            )
        }
        assertEquals(MAX_SAVED_ACCOUNTS, list.size)
        assertFalse(SavedAccountsPolicy.canAddAccount(list))
        assertTrue(SavedAccountsPolicy.canAddAccount(list.drop(1)))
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
