package wl.smartled.rgb.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests for the dynamic color logic (no Android framework types). */
class MlColorsTest {

    private val white = 0xFFFFFFFF.toInt()
    private val black = 0xFF000000.toInt()
    private val cyan = MlColors.FALLBACK_SEED
    private val red = 0xFFFF0000.toInt()
    private val blue = 0xFF0000FF.toInt()
    private val green = 0xFF00FF00.toInt()

    @Test
    fun fallbackDarkPaletteMatchesDesignSpecExactly() {
        val scheme = MlColors.schemeFor(cyan, dark = true)
        assertEquals(0xFF0F1513.toInt(), scheme.background)
        assertEquals(0xFF0F1513.toInt(), scheme.surface)
        assertEquals(0xFF0F1513.toInt(), scheme.surfaceDim)
        assertEquals(0xFF1B211F.toInt(), scheme.surfaceContainer)
        assertEquals(0xFF252B29.toInt(), scheme.surfaceContainerHigh)
        assertEquals(0xFFDEE4E0.toInt(), scheme.onSurface)
        assertEquals(0xFFDEE4E0.toInt(), scheme.onBackground)
        assertEquals(0xFFBEC9C4.toInt(), scheme.onSurfaceVariant)
        assertEquals(0xFF5BDBB8.toInt(), scheme.primary)
        assertEquals(0xFF5BDBB8.toInt(), scheme.surfaceTint)
        assertEquals(0xFF00382B.toInt(), scheme.onPrimary)
        assertEquals(0xFF005140.toInt(), scheme.primaryContainer)
        assertEquals(0xFF7AF8D3.toInt(), scheme.onPrimaryContainer)
        assertEquals(0xFF89938F.toInt(), scheme.outline)
        assertEquals(0xFF3F4945.toInt(), scheme.outlineVariant)
        assertTrue(scheme.isDark)
    }

    @Test
    fun lowChromaColorsUseTheSignatureSeed() {
        assertTrue(MlColors.isLowChroma(white))
        assertTrue(MlColors.isLowChroma(black))
        assertTrue(MlColors.isLowChroma(0xFFE0E0E0.toInt()))
        assertTrue(MlColors.isLowChroma(0xFF808080.toInt()))

        assertFalse(MlColors.isLowChroma(cyan))
        assertFalse(MlColors.isLowChroma(red))
        assertFalse(MlColors.isLowChroma(blue))
        assertFalse(MlColors.isLowChroma(green))

        assertEquals(MlColors.FALLBACK_SEED, MlColors.seedFor(white))
        assertEquals(MlColors.FALLBACK_SEED, MlColors.seedFor(0xFFE0E0E0.toInt()))
        assertEquals(cyan, MlColors.seedFor(cyan))
        assertEquals(red, MlColors.seedFor(red))
        assertEquals(blue, MlColors.seedFor(blue))
    }

    @Test
    fun whiteAndFallbackSeedProduceTheSameSchemeInBothModes() {
        assertEquals(MlColors.schemeFor(cyan, dark = true), MlColors.schemeFor(white, dark = true))
        assertEquals(MlColors.schemeFor(cyan, dark = false), MlColors.schemeFor(white, dark = false))
        assertNotEquals(MlColors.schemeFor(cyan, dark = true), MlColors.schemeFor(cyan, dark = false))
    }

    @Test
    fun darkFallbackKeepsGeneratedSecondaryTertiaryErrorRoles() {
        val scheme = MlColors.schemeFor(cyan, dark = true)
        assertEquals(0xFF000000.toInt() or (scheme.scrim and 0x00FFFFFF), scheme.scrim)
        // Secondary/tertiary/error are still produced by TonalSpot, not zeroed.
        assertNotEquals(0, scheme.secondary)
        assertNotEquals(0, scheme.tertiary)
        assertNotEquals(0, scheme.error)
    }

    @Test
    fun lightSchemeIsGeneratedWithTonalSpotFromFallbackSeed() {
        val scheme = MlColors.schemeFor(cyan, dark = false)
        assertFalse(scheme.isDark)
        // Light surfaces have high relative luminance.
        assertTrue(MlColors.relativeLuminance(scheme.background) > 0.8)
        // Not the dark fallback palette.
        assertNotEquals(0xFF0F1513.toInt(), scheme.background)
    }

    @Test
    fun fixedSchemeMatchesFallbackSeed() {
        assertEquals(MlColors.schemeFor(cyan, true), MlColors.fixedScheme(true))
        assertEquals(MlColors.schemeFor(cyan, false), MlColors.fixedScheme(false))
    }

    @Test
    fun saturatedColorsDeriveTheirOwnScheme() {
        val redScheme = MlColors.schemeFor(red, dark = true)
        val cyanScheme = MlColors.schemeFor(cyan, dark = true)
        assertNotEquals(cyanScheme.primary, redScheme.primary)
        assertNotEquals(cyanScheme.primaryContainer, redScheme.primaryContainer)
        // Red should stay in the warm hue region, cyan in the cool/teal region.
        val redHue = com.materialkolor.hct.Hct.fromInt(redScheme.primary).hue
        val cyanHue = com.materialkolor.hct.Hct.fromInt(cyanScheme.primary).hue
        assertTrue("red hue $redHue", redHue < 120.0 || redHue > 330.0)
        assertTrue("cyan hue $cyanHue", cyanHue in 120.0..240.0)
    }

    @Test
    fun darkFallbackTextPairsMeetWcagAA() {
        val s = MlColors.schemeFor(cyan, dark = true)
        val pairs = listOf(
            "onPrimary/primary" to (s.onPrimary to s.primary),
            "onPrimaryContainer/primaryContainer" to (s.onPrimaryContainer to s.primaryContainer),
            "onSurface/surface" to (s.onSurface to s.surface),
            "onSurface/surfaceContainer" to (s.onSurface to s.surfaceContainer),
            "onSurfaceVariant/surface" to (s.onSurfaceVariant to s.surface),
            "onSurfaceVariant/surfaceContainer" to (s.onSurfaceVariant to s.surfaceContainer),
            "primary/surface" to (s.primary to s.surface),
            "primary/surfaceContainer" to (s.primary to s.surfaceContainer),
            "error/surface" to (s.error to s.surface),
            "onError/error" to (s.onError to s.error),
        )
        for ((name, pair) in pairs) {
            val ratio = MlColors.contrastRatio(pair.first, pair.second)
            assertTrue("$name contrast was $ratio", ratio >= 4.5)
        }
    }

    @Test
    fun generatedSchemesTextPairsMeetWcagAA() {
        val seeds = listOf(red, green, blue, 0xFFFFAA00.toInt())
        for (seed in seeds) {
            for (dark in listOf(true, false)) {
                val s = MlColors.schemeFor(seed, dark)
                val label = "seed=${Integer.toHexString(seed)} dark=$dark"
                val pairs = listOf(
                    "onPrimary/primary" to (s.onPrimary to s.primary),
                    "onPrimaryContainer/primaryContainer" to (s.onPrimaryContainer to s.primaryContainer),
                    "onSurface/surface" to (s.onSurface to s.surface),
                    "onSurface/surfaceContainer" to (s.onSurface to s.surfaceContainer),
                    "onSurfaceVariant/surface" to (s.onSurfaceVariant to s.surface),
                    "onSurfaceVariant/surfaceContainer" to (s.onSurfaceVariant to s.surfaceContainer),
                    "primary/surface" to (s.primary to s.surface),
                    "error/surface" to (s.error to s.surface),
                )
                for ((name, pair) in pairs) {
                    val ratio = MlColors.contrastRatio(pair.first, pair.second)
                    assertTrue("$label $name contrast was $ratio", ratio >= 4.5)
                }
            }
        }
    }

    @Test
    fun opaqueForcesFullAlpha() {
        assertEquals(0xFF112233.toInt(), MlColors.opaque(0x00112233))
        assertEquals(0xFF112233.toInt(), MlColors.opaque(0xFF112233.toInt()))
    }

    @Test
    fun lerpArgbInterpolatesChannelsIncludingEndpoints() {
        assertEquals(black, MlColors.lerpArgb(black, white, 0f))
        assertEquals(white, MlColors.lerpArgb(black, white, 1f))
        assertEquals(0xFF808080.toInt(), MlColors.lerpArgb(black, white, 0.5f))
        val mid = MlColors.lerpArgb(0xFF000000.toInt(), 0xFFFF8000.toInt(), 0.5f)
        assertEquals(0xFF804000.toInt(), mid)
        assertEquals(black, MlColors.lerpArgb(black, white, -1f))
        assertEquals(white, MlColors.lerpArgb(black, white, 2f))
    }

    @Test
    fun lerpSchemeInterpolatesAndKeepsEndpoints() {
        val a = MlColors.schemeFor(red, dark = true)
        val b = MlColors.schemeFor(blue, dark = true)
        assertEquals(a, lerpScheme(a, b, 0f))
        assertEquals(b, lerpScheme(a, b, 1f))
        val mid = lerpScheme(a, b, 0.5f)
        assertEquals(MlColors.lerpArgb(a.primary, b.primary, 0.5f), mid.primary)
        assertEquals(MlColors.lerpArgb(a.background, b.background, 0.5f), mid.background)
        assertEquals(a.isDark, mid.isDark)
    }

    @Test
    fun contrastRatioMatchesKnownAnchors() {
        assertEquals(21.0, MlColors.contrastRatio(black, white), 1e-9)
        assertEquals(1.0, MlColors.contrastRatio(white, white), 1e-9)
        assertEquals(
            MlColors.contrastRatio(black, white),
            MlColors.contrastRatio(white, black),
            1e-9,
        )
    }
}
