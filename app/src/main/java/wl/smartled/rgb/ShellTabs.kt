package wl.smartled.rgb

/** Pure navigation-shell helper so tab behavior can be unit tested on the JVM. */
object ShellTabs {
    private const val TIMER = "Timer"

    fun tabsFor(deviceName: String?): List<String> {
        val list = mutableListOf("Colore", "Effetti", "Musica", "Microfono")
        if (deviceName == null || !deviceName.contains("MELK-TX")) {
            list.add(TIMER)
        }
        return list.toList()
    }
}
