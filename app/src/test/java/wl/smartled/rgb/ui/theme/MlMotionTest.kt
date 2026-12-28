package wl.smartled.rgb.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MlMotionTest {
    @Test
    fun durationsStayWithinMaterialMotionRange() {
        assertTrue(MlMotion.FAST_MS in 200..300)
        assertTrue(MlMotion.STANDARD_MS in 200..300)
        assertTrue(MlMotion.THEME_MS in 200..300)
        assertEquals(300, MlMotion.THEME_MS)
    }

    @Test
    fun reduceMotionCollapsesEveryDurationToZero() {
        assertEquals(0, MlMotion.effectiveDuration(MlMotion.FAST_MS, true))
        assertEquals(0, MlMotion.effectiveDuration(MlMotion.STANDARD_MS, true))
        assertEquals(0, MlMotion.effectiveDuration(MlMotion.THEME_MS, true))
    }

    @Test
    fun normalMotionKeepsConfiguredDurations() {
        assertEquals(200, MlMotion.effectiveDuration(MlMotion.FAST_MS, false))
        assertEquals(250, MlMotion.effectiveDuration(MlMotion.STANDARD_MS, false))
        assertEquals(300, MlMotion.effectiveDuration(MlMotion.THEME_MS, false))
        assertEquals(0, MlMotion.effectiveDuration(-5, false))
    }
}
