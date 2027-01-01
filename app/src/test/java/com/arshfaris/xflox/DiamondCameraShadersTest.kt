package com.arshfaris.xflox

import android.graphics.Color
import com.arshfaris.xflox.camera.AiGreenScreenEngine
import com.arshfaris.xflox.camera.DiamondFilterShader
import com.arshfaris.xflox.camera.SkinToneShaderMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DiamondCameraShadersTest {

    @Test
    fun allTwentyExactShaderNamesExist() {
        val expected = listOf(
            "Normal",
            "Snow White",
            "Paris Glow",
            "Korean Glass Skin",
            "Pearl Mist",
            "Rose Blush",
            "iPhone Vivid",
            "Golden Hour",
            "Tokyo Neon",
            "Teal & Orange",
            "Velvet Rose",
            "Retro 90s Film",
            "Crystal HDR",
            "Soft Latte",
            "Arctic Frost",
            "Peach Soft",
            "Moody Dark",
            "Royal Gold",
            "Neon Lavender",
            "Noir B&W"
        )
        val actual = DiamondFilterShader.entries.map { it.displayName }
        assertEquals(20, actual.size)
        assertEquals(expected, actual)
    }

    @Test
    fun skinMaskDetectsHumanSkinTonesAndRejectsBackgroundColors() {
        val darkSkinMask = SkinToneShaderMath.computeSkinMask(112, 74, 52)
        val mediumSkinMask = SkinToneShaderMath.computeSkinMask(188, 138, 108)
        val fairSkinMask = SkinToneShaderMath.computeSkinMask(232, 194, 170)

        val skyBlueMask = SkinToneShaderMath.computeSkinMask(40, 140, 240)
        val foliageGreenMask = SkinToneShaderMath.computeSkinMask(30, 165, 45)
        val whiteWallMask = SkinToneShaderMath.computeSkinMask(254, 254, 254)

        assertTrue("Dark skin should be detected", darkSkinMask > 0.45f)
        assertTrue("Medium skin should be detected", mediumSkinMask > 0.70f)
        assertTrue("Fair skin should be detected", fairSkinMask > 0.35f)

        assertTrue("Sky blue should be rejected", skyBlueMask < 0.05f)
        assertTrue("Foliage green should be rejected", foliageGreenMask < 0.05f)
        assertTrue("Blown-out white wall should be rejected", whiteWallMask < 0.05f)
    }

    @Test
    fun skinLiftBrightensSkinWithoutOverexposingBackground() {
        val darkSkin = Color.argb(255, 118, 76, 54)
        val liftedSkin = SkinToneShaderMath.applySkinLiftPixel(darkSkin, glowStrength = 0.85f)
        assertTrue(
            "Dark skin red channel should lift brighter",
            Color.red(liftedSkin) > Color.red(darkSkin) + 12
        )
        assertTrue(
            "Dark skin green channel should lift brighter",
            Color.green(liftedSkin) > Color.green(darkSkin) + 8
        )

        val blueSky = Color.argb(255, 30, 130, 235)
        val untouchedSky = SkinToneShaderMath.applySkinLiftPixel(blueSky, glowStrength = 0.85f)
        assertEquals("Sky background must remain unexposed", blueSky, untouchedSky)
    }

    @Test
    fun shaderMatricesClampOffsetsAndScaleWithFairGlow() {
        for (shader in DiamondFilterShader.entries) {
            val mat = shader.toBlendedMatrixValues(fairGlow = 1f, intensity = 1f)
            assertEquals(20, mat.size)
            assertTrue("Red offset clamped", mat[4] in -60f..52f)
            assertTrue("Green offset clamped", mat[9] in -60f..52f)
            assertTrue("Blue offset clamped", mat[14] in -60f..52f)
            val (glMat3, glOff) = shader.toGlColorMatrix3AndOffset(1f)
            assertEquals(9, glMat3.size)
            assertEquals(3, glOff.size)
        }
    }

    @Test
    fun separableBilinearBokehBlurSmoothsEdgesCleanly() {
        val w = 32
        val h = 32
        val src = IntArray(w * h) { idx ->
            val x = idx % w
            if (x < w / 2) Color.rgb(0, 0, 0) else Color.rgb(255, 255, 255)
        }
        val dst = IntArray(w * h)
        AiGreenScreenEngine.fastBoxBlur(src, dst, w, h, radius = 12)
        val midPixel = dst[(h / 2) * w + (w / 2)]
        val midLuma = Color.red(midPixel)
        assertTrue("Edge pixel should be smoothly interpolated ($midLuma)", midLuma in 40..215)
    }
}
