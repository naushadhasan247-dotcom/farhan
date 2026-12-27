package com.arshfaris.xflox

import com.arshfaris.xflox.model.CameraFilterPreset
import com.arshfaris.xflox.model.ChatVaultState
import com.arshfaris.xflox.model.ContactAlertStyle
import com.arshfaris.xflox.model.ContactEdgeColorPreset
import com.arshfaris.xflox.model.ContactVibrationPreset
import com.arshfaris.xflox.model.FilterCategory
import com.arshfaris.xflox.model.LiveRoom
import com.arshfaris.xflox.model.LiveRoomParticipant
import com.arshfaris.xflox.model.ScheduledMessageRecord
import com.arshfaris.xflox.model.UserAppPreferences
import com.arshfaris.xflox.security.VaultCryptoHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class XfloxFeatureUpgradesTest {

    @Test
    fun decoyVaultStateDetectsConfiguredDecoyPin() {
        val noDecoy = ChatVaultState(isConfigured = true, pinHash = "abc", pinSalt = "123")
        assertFalse(noDecoy.hasDecoyPin)

        val withDecoy = noDecoy.copy(decoyPinHash = "def", decoyPinSalt = "456")
        assertTrue(withDecoy.hasDecoyPin)

        assertEquals("9876", VaultCryptoHelper.normalizePin("98-76 "))
    }

    @Test
    fun contactAlertPresetsResolveValidColorsAndVibrationPatterns() {
        assertEquals(ContactEdgeColorPreset.CYBER_CYAN, ContactEdgeColorPreset.fromId("unknown"))
        assertEquals(ContactEdgeColorPreset.ROYAL_GOLD, ContactEdgeColorPreset.fromId("royal_gold"))
        assertEquals(ContactVibrationPreset.DEFAULT, ContactVibrationPreset.fromId(null))
        assertEquals(ContactVibrationPreset.HEARTBEAT, ContactVibrationPreset.fromId("heartbeat"))

        ContactVibrationPreset.entries.forEach { preset ->
            assertTrue("Message pattern missing for ${preset.id}", preset.messagePattern.size >= 4)
            assertTrue("Call pattern missing for ${preset.id}", preset.callPattern.size >= 4)
        }
    }

    @Test
    fun scheduledMessagesAndUserPreferencesHoldDefaultsSafely() {
        val prefs = UserAppPreferences()
        assertTrue(prefs.beatReactiveEdgeGlowEnabled)
        assertTrue(prefs.reelsEdgeGlowEnabled)
        assertTrue(prefs.contactAlertStyles.isEmpty())

        val vipPrefs = prefs.copy(
            contactAlertStyles = mapOf(
                "peer_1" to ContactAlertStyle(
                    peerUid = "peer_1",
                    edgeColorId = ContactEdgeColorPreset.NEON_MAGENTA.id,
                    vibrationId = ContactVibrationPreset.SOS.id
                )
            )
        )
        assertEquals("neon_magenta", vipPrefs.contactAlertStyles["peer_1"]?.edgeColorId)

        val scheduled = ScheduledMessageRecord(
            id = "sched_1",
            chatId = "a_b",
            peerUid = "b",
            text = "Happy Birthday!",
            scheduledAt = 2_000_000L,
            createdAt = 1_000_000L
        )
        assertTrue(scheduled.scheduledAt > scheduled.createdAt)
    }

    @Test
    fun liveRoomTracksHostParticipantsAndReactions() {
        val host = LiveRoomParticipant(
            uid = "u1",
            displayName = "Arsh",
            isMuted = false,
            isVideoOn = true,
            joinedAt = 100L
        )
        val guest = LiveRoomParticipant(
            uid = "u2",
            displayName = "Faris",
            isMuted = true,
            isVideoOn = false,
            joinedAt = 200L
        )
        val room = LiveRoom(
            id = "room_1",
            title = "Night Squad",
            hostUid = "u1",
            hostName = "Arsh",
            channelName = "xflox_room_1",
            videoRoom = true,
            participants = mapOf("u1" to host, "u2" to guest),
            lastReaction = "🔥"
        )
        assertEquals(2, room.participants.size)
        assertTrue(room.videoRoom)
        assertEquals("🔥", room.lastReaction)
    }

    @Test
    fun cameraFilterCatalogHasInstagramPresetsAndArFaceLenses() {
        assertEquals(29, CameraFilterPreset.entries.size)
        val names = CameraFilterPreset.entries.map { it.displayName }
        assertEquals(names.size, names.distinct().size)

        FilterCategory.entries.filter { it != FilterCategory.ALL }.forEach { category ->
            val matching = CameraFilterPreset.entries.filter { it.category == category }
            assertTrue("Category ${category.label} should not be empty", matching.isNotEmpty())
        }

        val tokyo = CameraFilterPreset.fromName("Tokyo")
        assertEquals(CameraFilterPreset.TOKYO, tokyo)
        assertNotNull(tokyo.toComposeColorFilter(1f))
        assertTrue(tokyo.toComposeColorFilter(0f) == null)
        assertEquals(CameraFilterPreset.PORCELAIN_BEAUTY, CameraFilterPreset.fromName("Porcelain Beauty"))
        assertEquals(CameraFilterPreset.CYBER_NEON_VIOLET, CameraFilterPreset.fromName("Cyber Violet"))
        assertEquals(CameraFilterPreset.VHS_90S_CAMCORDER, CameraFilterPreset.fromName("VHS 90s Camcorder"))
        assertEquals(CameraFilterPreset.GLITCH_RGB_SPLIT, CameraFilterPreset.fromName("Glitch & RGB Split"))
        assertTrue(CameraFilterPreset.VHS_90S_CAMCORDER.hasScanlines)
        assertTrue(CameraFilterPreset.VHS_90S_CAMCORDER.hasDateStamp)
        assertTrue(CameraFilterPreset.GOLDEN_SUNSET_CINEMATIC.hasAnamorphicFlare)
        assertTrue(CameraFilterPreset.GLITCH_RGB_SPLIT.isBeatReactiveGlitch)

        val arEntries = com.arshfaris.xflox.model.ArFaceFilter.entries
        assertEquals(22, arEntries.size)
        val arNames = arEntries.map { it.displayName }
        assertEquals(arNames.size, arNames.distinct().size)
        val arShortLabels = arEntries.map { it.shortLabel }
        assertEquals(arShortLabels.size, arShortLabels.distinct().size)

        assertTrue(com.arshfaris.xflox.model.ArFaceFilter.BIG_EYES.requiresBitmapWarp)
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.BUTTERFLY_CROWN))
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.ANIME_FACE))
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.DEVIL_HORNS))
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.FLOWER_CROWN))
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.THUG_LIFE_SHADES))
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.HEART_EYES))
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.BUNNY_EARS))
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.ANGEL_HALO))
        assertTrue(arEntries.contains(com.arshfaris.xflox.model.ArFaceFilter.GOLD_BEAUTY_24K))
        assertTrue(
            com.arshfaris.xflox.camera.GreenScreenMode.entries.contains(
                com.arshfaris.xflox.camera.GreenScreenMode.DSLR_BOKEH
            )
        )
    }

    @Test
    fun followNotificationSanitizesRawUidPrefixesToUsernames() {
        val rawUid = "b31b9ba8-1234-4abc-9999-abcdef123456"
        assertTrue(com.arshfaris.xflox.notifications.NotificationHelper.looksLikeRawUidOrHex("b31b9ba8", rawUid))
        assertTrue(com.arshfaris.xflox.notifications.NotificationHelper.looksLikeRawUidOrHex(rawUid, rawUid))
        assertFalse(com.arshfaris.xflox.notifications.NotificationHelper.looksLikeRawUidOrHex("arsh_faris23", rawUid))

        assertEquals(
            "@arsh_faris23",
            com.arshfaris.xflox.notifications.NotificationHelper.preferredActorLabel(
                actorUid = rawUid,
                actorName = "b31b9ba8",
                actorHandle = "arsh_faris23"
            )
        )
        assertEquals(
            "X Flox Creator",
            com.arshfaris.xflox.notifications.NotificationHelper.preferredActorLabel(
                actorUid = rawUid,
                actorName = "b31b9ba8",
                actorHandle = ""
            )
        )
        assertEquals(
            "@arsh_faris23 Floxed you!",
            com.arshfaris.xflox.notifications.NotificationHelper.sanitizeFollowNotificationTitle(
                rawTitle = "b31b9ba8 Floxed you!",
                actorUid = rawUid,
                actorName = "b31b9ba8",
                actorHandle = "arsh_faris23",
                type = "follow"
            )
        )
        assertEquals(
            "X Flox Creator Floxed you back! ⚡",
            com.arshfaris.xflox.notifications.NotificationHelper.sanitizeFollowNotificationTitle(
                rawTitle = "b31b9ba8 Floxed you back! ⚡",
                actorUid = rawUid,
                actorName = "",
                actorHandle = "",
                type = "follow_back"
            )
        )
    }

    @Test
    fun snapseedAdjustmentsCombineWithPresetsCleanly() {
        val neutral = com.arshfaris.xflox.model.SnapseedAdjustments()
        assertTrue(neutral.isDefault)
        assertFalse(neutral.hasColorMatrixAdjustments)
        assertTrue(neutral.toComposeColorFilter(CameraFilterPreset.ORIGINAL, 1f) == null)

        val tuned = neutral.copy(brightness = 0.25f, contrast = 0.30f, warmth = 0.20f, vignette = 0.4f)
        assertFalse(tuned.isDefault)
        assertTrue(tuned.hasColorMatrixAdjustments)
        val matrix = tuned.toColorMatrixValues()
        assertEquals(20, matrix.size)
        val combined = tuned.combineWithPreset(CameraFilterPreset.TOKYO, 0.85f)
        assertEquals(20, combined.size)
        assertEquals(16, tuned.toOpenGl4x4Matrix(CameraFilterPreset.TOKYO, 0.85f).size)
    }

    @Test
    fun dataSaverWebpScalingAndReelsSeekbarUtilitiesWork() {
        assertEquals(
            810 to 1080,
            com.arshfaris.xflox.media.ImageCompressionUtils.computeScaledDimensions(3000, 4000, 1080)
        )
        assertEquals(
            800 to 600,
            com.arshfaris.xflox.media.ImageCompressionUtils.computeScaledDimensions(800, 600, 1080)
        )
        assertEquals(
            0,
            com.arshfaris.xflox.media.DevicePerformanceOptimizer.maxPreloadReels(
                deviceTier = com.arshfaris.xflox.media.DevicePerformanceTier.FLAGSHIP,
                networkTier = com.arshfaris.xflox.sync.NetworkGenerationTier.FIVE_G,
                manualDataSaver = true
            )
        )
        assertEquals("1:05", com.arshfaris.xflox.ui.components.formatSeekTime(65_000L))
        assertEquals("0:00", com.arshfaris.xflox.ui.components.formatSeekTime(0L))
        assertEquals(2, com.arshfaris.xflox.ui.components.ReelsFeedTab.entries.size)
    }
}
