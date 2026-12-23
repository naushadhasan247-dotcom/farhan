package com.arshfaris.xflox

import com.arshfaris.xflox.ai.XaiSupportService
import com.arshfaris.xflox.model.AppUpdateConfig
import com.arshfaris.xflox.model.SelfDestructOption
import com.arshfaris.xflox.model.computeChatId
import com.arshfaris.xflox.ui.components.ReelsVoiceAction
import com.arshfaris.xflox.ui.components.parseReelsVoiceCommand
import com.arshfaris.xflox.ui.screens.CameraFrameQuality
import com.arshfaris.xflox.ui.screens.analyzeCameraPixels
import com.arshfaris.xflox.update.AutoUpdateManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun deterministicChatIdIsSymmetric() {
        assertEquals(computeChatId("alice", "bob"), computeChatId("bob", "alice"))
    }

    @Test
    fun selfDestructLookupMatchesDurations() {
        assertEquals(SelfDestructOption.TEN_SECONDS, SelfDestructOption.fromSeconds(10L))
        assertEquals(SelfDestructOption.ONE_MINUTE, SelfDestructOption.fromSeconds(60L))
        assertEquals(SelfDestructOption.TWENTY_FOUR_HOURS, SelfDestructOption.fromSeconds(86400L))
        assertEquals(SelfDestructOption.OFF, SelfDestructOption.fromSeconds(0L))
    }

    @Test
    fun reelsVoiceCommandParserRecognizesHindiAndEnglishCommands() {
        assertEquals(ReelsVoiceAction.NEXT, parseReelsVoiceCommand(listOf("next reel")))
        assertEquals(ReelsVoiceAction.NEXT, parseReelsVoiceCommand(listOf("reels upar karo")))
        assertEquals(ReelsVoiceAction.NEXT, parseReelsVoiceCommand(listOf("रील ऊपर")))
        assertEquals(ReelsVoiceAction.PREV, parseReelsVoiceCommand(listOf("back reel")))
        assertEquals(ReelsVoiceAction.PREV, parseReelsVoiceCommand(listOf("piche")))
        assertEquals(ReelsVoiceAction.PREV, parseReelsVoiceCommand(listOf("बैक")))
        assertEquals(ReelsVoiceAction.PAUSE, parseReelsVoiceCommand(listOf("ruko")))
        assertEquals(ReelsVoiceAction.PLAY, parseReelsVoiceCommand(listOf("chalu")))
        assertNull(parseReelsVoiceCommand(listOf("hello how are you")))
    }

    @Test
    fun compareSemVerHandlesPrefixesAndLengths() {
        assertTrue(AppUpdateConfig.compareSemVer("v1.0.2", "1.0") > 0)
        assertTrue(AppUpdateConfig.compareSemVer("1.2", "1.1.9") > 0)
        assertEquals(0, AppUpdateConfig.compareSemVer("v1.0.0", "1.0"))
        assertTrue(AppUpdateConfig.compareSemVer("1.0.1", "1.1.0") < 0)
    }

    @Test
    fun updateUrlValidationRequiresHttps() {
        assertTrue(AutoUpdateManager.isSafeHttpsUrl("https://github.com/arshfaris/xflox/releases/download/v1.0.2/app.apk"))
        assertTrue(AutoUpdateManager.isDirectApkUrl("https://github.com/arshfaris/xflox/releases/download/v1.0.2/app.apk"))
        assertFalse(AutoUpdateManager.isSafeHttpsUrl("http://insecure.example.com/app.apk"))
        assertFalse(AutoUpdateManager.isSafeHttpsUrl("javascript:alert(1)"))
    }

    @Test
    fun xaiOwnerAndLocationRepliesMatchRequiredIdentity() {
        val ownerReply = XaiSupportService.matchCreatorOwnerReply("ऐप का मालिक कौन है? तुम्हें किसने बनाया है?")
        assertNotNull(ownerReply)
        assertTrue(ownerReply!!.contains("फ़ाज़िल अर्श फ़ारिस"))

        val locationReply = XaiSupportService.matchCreatorOwnerReply("उनका गांव और घर कहाँ है?")
        assertNotNull(locationReply)
        assertTrue(locationReply!!.contains("इंडिया"))
        assertTrue(locationReply.contains("झारखंड"))
        assertTrue(locationReply.contains("मुंबई"))
        assertTrue(locationReply.contains("महाराष्ट्र"))

        assertNull(XaiSupportService.matchCreatorOwnerReply("How do I change my chat wallpaper?"))
    }

    @Test
    fun analyzeCameraPixelsDetectsEmulatorYellowGreenBlocksAndBars() {
        // Blank uniform frame
        val blank = analyzeCameraPixels(200, 300, strictEmulatorChecks = true) { _, _ -> 0xFF101010.toInt() }
        assertEquals(CameraFrameQuality.BLANK_OR_PENDING, blank)

        // Yellow/green emulator synthetic block pattern (2x2 quadrants)
        val yellowGreenBlocks = analyzeCameraPixels(200, 300, strictEmulatorChecks = true) { x, y ->
            when {
                x < 100 && y < 150 -> 0xFFE8E230.toInt() // Yellow block
                x >= 100 && y < 150 -> 0xFF28B84A.toInt() // Green block
                x < 100 && y >= 150 -> 0xFF202020.toInt() // Dark block
                else -> 0xFFE6E6E6.toInt() // Light grey block
            }
        }
        assertEquals(CameraFrameQuality.SYNTHETIC_PATTERN, yellowGreenBlocks)

        // Classic vertical SMPTE color bars
        val bars = intArrayOf(
            0xFFEBEBEB.toInt(), 0xFFEBEB00.toInt(), 0xFF00EBEB.toInt(),
            0xFF00EB00.toInt(), 0xFFEB00EB.toInt(), 0xFFEB0000.toInt(), 0xFF0000EB.toInt()
        )
        val smpte = analyzeCameraPixels(280, 400, strictEmulatorChecks = false) { x, _ ->
            bars[(x * bars.size / 280).coerceIn(0, bars.lastIndex)]
        }
        assertEquals(CameraFrameQuality.SYNTHETIC_PATTERN, smpte)

        // Realistic textured scene with continuous gradient + sensor grain
        val realScene = analyzeCameraPixels(240, 320, strictEmulatorChecks = true) { x, y ->
            val noise = ((x * 37 + y * 17) % 19) - 9
            val r = (95 + x / 4 + y / 8 + noise).coerceIn(0, 255)
            val g = (82 + x / 5 + y / 7 - noise / 2).coerceIn(0, 255)
            val b = (76 + x / 6 + y / 6 + noise / 2).coerceIn(0, 255)
            (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        }
        assertEquals(CameraFrameQuality.REAL_SCENE, realScene)
    }
}

