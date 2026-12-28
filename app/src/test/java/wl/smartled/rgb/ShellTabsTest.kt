package wl.smartled.rgb

import org.junit.Assert.assertEquals
import org.junit.Test

class ShellTabsTest {
    @Test
    fun tabsForNormalDeviceHasFiveTabs() {
        assertEquals(listOf("Colore", "Effetti", "Musica", "Microfono", "Timer"), ShellTabs.tabsFor(null))
        assertEquals(listOf("Colore", "Effetti", "Musica", "Microfono", "Timer"), ShellTabs.tabsFor("MELK-OA10"))
    }

    @Test
    fun tabsForMelkTxHidesTimer() {
        assertEquals(listOf("Colore", "Effetti", "Musica", "Microfono"), ShellTabs.tabsFor("MELK-TX-01"))
        assertEquals(listOf("Colore", "Effetti", "Musica", "Microfono"), ShellTabs.tabsFor("MELK-TX"))
    }
}
