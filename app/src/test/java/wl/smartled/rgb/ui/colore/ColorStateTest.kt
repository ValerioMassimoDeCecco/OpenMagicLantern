package wl.smartled.rgb.ui.colore

import org.junit.Assert.assertEquals
import org.junit.Test

class ColorStateTest {
    @Test
    fun hexAndRgbAreUnified() {
        val state = ColorState()
        // Set via HEX
        state.setFromHex("00FFCF")
        assertEquals(0xFF00FFCF.toInt(), state.argb)
        assertEquals("00FFCF", state.hex)
        assertEquals(0, state.red)
        assertEquals(255, state.green)
        assertEquals(207, state.blue)

        // Set via RGB
        state.setFromRgb(255, 128, 0)
        assertEquals(0xFFFF8000.toInt(), state.argb)
        assertEquals("FF8000", state.hex)
        assertEquals(255, state.red)
        assertEquals(128, state.green)
        assertEquals(0, state.blue)
    }

    @Test
    fun fallbackSeedIsCyan() {
        assertEquals(0xFF00FFCF.toInt(), ColorState.FALLBACK_SEED)
    }
}
