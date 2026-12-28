package wl.smartled.rgb.ui.theme

/**
 * Motion tokens (standard Material 3, 200–300 ms).
 *
 * Pure Kotlin so the "reduce motion" decision can be unit tested on the JVM.
 */
object MlMotion {
    const val FAST_MS: Int = 200
    const val STANDARD_MS: Int = 250
    const val THEME_MS: Int = 300

    /** Returns 0 when the user asked the system to remove animations. */
    fun effectiveDuration(durationMs: Int, reduceMotion: Boolean): Int =
        if (reduceMotion) 0 else durationMs.coerceAtLeast(0)
}
