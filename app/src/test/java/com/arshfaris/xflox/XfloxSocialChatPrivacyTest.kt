package com.arshfaris.xflox

import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.model.ChatMessage
import com.arshfaris.xflox.model.PresencePrivacyPolicy
import com.arshfaris.xflox.model.StoryItem
import com.arshfaris.xflox.model.StoryPrivacyPolicy
import com.arshfaris.xflox.model.UserNote
import com.arshfaris.xflox.model.UserProfile
import com.arshfaris.xflox.model.VanishChatPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XfloxSocialChatPrivacyTest {

    @Test
    fun formatExactElapsedLabel_formatsSingularAndPluralAcrossSecondsMinutesHoursDays() {
        val now = 1_700_000_000_000L

        assertEquals(
            "Last seen 1 second ago",
            PresencePrivacyPolicy.formatExactElapsedLabel("Last seen", now - 500L, now)
        )
        assertEquals(
            "Last seen 42 seconds ago",
            PresencePrivacyPolicy.formatExactElapsedLabel("Last seen", now - 42_000L, now)
        )
        assertEquals(
            "Last seen 1 minute ago",
            PresencePrivacyPolicy.formatExactElapsedLabel("Last seen", now - 60_000L, now)
        )
        assertEquals(
            "Last seen 14 minutes ago",
            PresencePrivacyPolicy.formatExactElapsedLabel("Last seen", now - 14 * 60_000L, now)
        )
        assertEquals(
            "Last seen 1 hour ago",
            PresencePrivacyPolicy.formatExactElapsedLabel("Last seen", now - 3_600_000L, now)
        )
        assertEquals(
            "Last seen 5 hours ago",
            PresencePrivacyPolicy.formatExactElapsedLabel("Last seen", now - 5 * 3_600_000L, now)
        )
        assertEquals(
            "Last seen 1 day ago",
            PresencePrivacyPolicy.formatExactElapsedLabel("Last seen", now - 86_400_000L, now)
        )
        assertEquals(
            "Last seen 3 days ago",
            PresencePrivacyPolicy.formatExactElapsedLabel("Last seen", now - 3 * 86_400_000L, now)
        )
    }

    @Test
    fun presencePrivacyPolicy_enforcesMutualFairnessAndFounderRule() {
        val now = 1_700_000_000_000L
        val viewerVisible = UserProfile(uid = "u_viewer", showOnlineStatus = true, isOnline = true)
        val viewerHidden = UserProfile(uid = "u_viewer", showOnlineStatus = false, isOnline = true)
        val targetVisible = UserProfile(uid = "u_target", showOnlineStatus = true, isOnline = false, lastSeen = now - 15_000L)
        val targetHidden = UserProfile(uid = "u_target", showOnlineStatus = false, isOnline = true, lastSeen = now - 15_000L)
        val founder = UserProfile(uid = "u_founder", email = AppConfig.FOUNDER_ADMIN_EMAIL, showOnlineStatus = false)

        // Regular users with both ON see each other
        val bothVisible = PresencePrivacyPolicy.resolvePresenceStatus(
            viewer = viewerVisible,
            target = targetVisible,
            viewerIsFounderAdmin = false,
            viewerGhostMode = false,
            nowMillis = now
        )
        assertTrue(bothVisible.visible)
        assertEquals("Last seen 15 seconds ago", bothVisible.label)

        // Regular viewer OFF -> cannot see even visible target (fairness rule)
        val viewerOffStatus = PresencePrivacyPolicy.resolvePresenceStatus(
            viewer = viewerHidden,
            target = targetVisible,
            viewerIsFounderAdmin = false,
            viewerGhostMode = false,
            nowMillis = now
        )
        assertFalse(viewerOffStatus.visible)
        assertEquals("", viewerOffStatus.label)

        // Target OFF -> regular viewer cannot see target
        val targetOffStatus = PresencePrivacyPolicy.resolvePresenceStatus(
            viewer = viewerVisible,
            target = targetHidden,
            viewerIsFounderAdmin = false,
            viewerGhostMode = false,
            nowMillis = now
        )
        assertFalse(targetOffStatus.visible)

        // Founder retains full visibility when Ghost Mode is OFF
        val founderVisibleStatus = PresencePrivacyPolicy.resolvePresenceStatus(
            viewer = founder,
            target = targetHidden,
            viewerIsFounderAdmin = true,
            viewerGhostMode = false,
            nowMillis = now
        )
        assertTrue(founderVisibleStatus.visible)
        assertTrue(founderVisibleStatus.isOnline)
        assertEquals("Online", founderVisibleStatus.label)

        // Founder with Ghost Mode ON suppresses target visibility check
        val founderGhostStatus = PresencePrivacyPolicy.resolvePresenceStatus(
            viewer = founder,
            target = targetVisible,
            viewerIsFounderAdmin = true,
            viewerGhostMode = true,
            nowMillis = now
        )
        assertFalse(founderGhostStatus.visible)
    }

    @Test
    fun storyPrivacyPolicy_blocksHiddenUsersAndNonCloseFriendsWhileKeepingAuthorVisible() {
        val now = 1_700_000_000_000L
        val author = UserProfile(
            uid = "author_1",
            hiddenStoryUsers = listOf("blocked_viewer")
        )
        val publicStory = StoryItem(
            id = "s_pub",
            authorUid = "author_1",
            audience = "FOLLOWERS",
            expiresAt = now + 60_000L
        )
        val closeFriendsStory = StoryItem(
            id = "s_cf",
            authorUid = "author_1",
            audience = "CLOSE_FRIENDS",
            expiresAt = now + 60_000L
        )

        // Author always sees own stories
        assertTrue(StoryPrivacyPolicy.isStoryVisibleToViewer(publicStory, "author_1", author, emptySet(), now))
        assertTrue(StoryPrivacyPolicy.isStoryVisibleToViewer(closeFriendsStory, "author_1", author, emptySet(), now))

        // Excluded user cannot see public OR close friends story
        assertFalse(StoryPrivacyPolicy.isStoryVisibleToViewer(publicStory, "blocked_viewer", author, setOf("author_1"), now))
        assertFalse(StoryPrivacyPolicy.isStoryVisibleToViewer(closeFriendsStory, "blocked_viewer", author, setOf("author_1"), now))

        // Normal follower sees public story, but not CLOSE_FRIENDS unless in closeFriendAuthorsForMe
        assertTrue(StoryPrivacyPolicy.isStoryVisibleToViewer(publicStory, "normal_friend", author, emptySet(), now))
        assertFalse(StoryPrivacyPolicy.isStoryVisibleToViewer(closeFriendsStory, "normal_friend", author, emptySet(), now))
        assertTrue(StoryPrivacyPolicy.isStoryVisibleToViewer(closeFriendsStory, "normal_friend", author, setOf("author_1"), now))
    }

    @Test
    fun userNote_isActiveOnlyBefore24HourExpiryAndNonBlank() {
        val now = 1_700_000_000_000L
        val activeNote = UserNote(id = "n1", uid = "u1", text = "Listening to neon synth", expiresAt = now + 10_000L)
        val expiredNote = UserNote(id = "n2", uid = "u2", text = "Old thought", expiresAt = now - 1L)
        val blankNote = UserNote(id = "n3", uid = "u3", text = "   ", expiresAt = now + 10_000L)

        assertTrue(activeNote.isActive(now))
        assertFalse(expiredNote.isActive(now))
        assertFalse(blankNote.isActive(now))
    }

    @Test
    fun vanishChatPolicy_deletesSeenOrReceivedVanishMessagesAndPreservesRegularMessages() {
        val me = "uid_me"
        val peer = "uid_peer"

        val normalMsg = ChatMessage(id = "m1", senderUid = peer, receiverUid = me, isVanish = false, isRead = true)
        val vanishReceived = ChatMessage(id = "m2", senderUid = peer, receiverUid = me, isVanish = true, isRead = false)
        val vanishSentAndRead = ChatMessage(id = "m3", senderUid = me, receiverUid = peer, isVanish = true, isRead = true)
        val vanishSentUnread = ChatMessage(id = "m4", senderUid = me, receiverUid = peer, isVanish = true, isRead = false)

        assertFalse(VanishChatPolicy.shouldDeleteSeenVanishMessage(normalMsg, me))
        assertTrue(VanishChatPolicy.shouldDeleteSeenVanishMessage(vanishReceived, me))
        assertTrue(VanishChatPolicy.shouldDeleteSeenVanishMessage(vanishSentAndRead, me))
        assertFalse(VanishChatPolicy.shouldDeleteSeenVanishMessage(vanishSentUnread, me))
    }
}
