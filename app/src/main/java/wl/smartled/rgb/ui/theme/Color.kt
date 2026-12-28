package wl.smartled.rgb.ui.theme

import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.DynamicScheme
import com.materialkolor.scheme.SchemeTonalSpot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Role palette expressed as opaque ARGB integers.
 *
 * Kept free of Android/Compose types so the color logic can be unit tested on the JVM.
 * Field names mirror [androidx.compose.material3.ColorScheme].
 */
data class MlScheme(
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
    val inversePrimary: Int,
    val secondary: Int,
    val onSecondary: Int,
    val secondaryContainer: Int,
    val onSecondaryContainer: Int,
    val tertiary: Int,
    val onTertiary: Int,
    val tertiaryContainer: Int,
    val onTertiaryContainer: Int,
    val background: Int,
    val onBackground: Int,
    val surface: Int,
    val onSurface: Int,
    val surfaceVariant: Int,
    val onSurfaceVariant: Int,
    val surfaceTint: Int,
    val inverseSurface: Int,
    val inverseOnSurface: Int,
    val error: Int,
    val onError: Int,
    val errorContainer: Int,
    val onErrorContainer: Int,
    val outline: Int,
    val outlineVariant: Int,
    val scrim: Int,
    val surfaceBright: Int,
    val surfaceDim: Int,
    val surfaceContainer: Int,
    val surfaceContainerHigh: Int,
    val surfaceContainerHighest: Int,
    val surfaceContainerLow: Int,
    val surfaceContainerLowest: Int,
    val primaryFixed: Int,
    val primaryFixedDim: Int,
    val onPrimaryFixed: Int,
    val onPrimaryFixedVariant: Int,
    val secondaryFixed: Int,
    val secondaryFixedDim: Int,
    val onSecondaryFixed: Int,
    val onSecondaryFixedVariant: Int,
    val tertiaryFixed: Int,
    val tertiaryFixedDim: Int,
    val onTertiaryFixed: Int,
    val onTertiaryFixedVariant: Int,
    val isDark: Boolean,
)

object MlColors {
    /** Signature Magic Lantern cyan, used both as seed fallback and for low-chroma colors. */
    const val FALLBACK_SEED: Int = 0xFF00FFCF.toInt()

    /** HCT chroma below which a color is treated as white/very low saturation. */
    const val LOW_CHROMA_THRESHOLD: Double = 12.0

    fun isLowChroma(argb: Int): Boolean =
        Hct.fromInt(opaque(argb)).chroma < LOW_CHROMA_THRESHOLD

    /** Seed used to derive the dynamic scheme for the given LED color. */
    fun seedFor(argb: Int): Int =
        if (isLowChroma(argb)) FALLBACK_SEED else opaque(argb)

    /**
     * Dynamic TonalSpot scheme derived from the LED color.
     *
     * White / very low saturation colors fall back to [FALLBACK_SEED]. In dark mode the
     * fallback seed uses the explicit Magic Lantern dark palette; every other color and the
     * light scheme are generated with TonalSpot (Material Color Utilities, spec 2021).
     */
    fun schemeFor(color: Int, dark: Boolean): MlScheme {
        val seed = seedFor(color)
        val ds = tonalSpot(seed, dark)
        val base = fromDynamicScheme(ds)
        return if (dark && seed == FALLBACK_SEED) base.withFallbackDark() else base
    }

    /** Theme "Fisso": low-chroma fallback seed, independent from the current LED color. */
    fun fixedScheme(dark: Boolean): MlScheme = schemeFor(FALLBACK_SEED, dark)

    private fun tonalSpot(seed: Int, dark: Boolean): DynamicScheme =
        SchemeTonalSpot(
            sourceColorHct = Hct.fromInt(seed),
            isDark = dark,
            contrastLevel = 0.0,
            specVersion = ColorSpec.SpecVersion.SPEC_2021,
            platform = DynamicScheme.Platform.PHONE,
        )

    /** Exact dark fallback palette from the design specification. */
    fun fallbackDarkOverrides(): Map<String, Int> = mapOf(
        "background" to 0xFF0F1513.toInt(),
        "onBackground" to 0xFFDEE4E0.toInt(),
        "surface" to 0xFF0F1513.toInt(),
        "onSurface" to 0xFFDEE4E0.toInt(),
        "surfaceVariant" to 0xFF3F4945.toInt(),
        "onSurfaceVariant" to 0xFFBEC9C4.toInt(),
        "surfaceTint" to 0xFF5BDBB8.toInt(),
        "surfaceDim" to 0xFF0F1513.toInt(),
        "surfaceContainer" to 0xFF1B211F.toInt(),
        "surfaceContainerHigh" to 0xFF252B29.toInt(),
        "primary" to 0xFF5BDBB8.toInt(),
        "onPrimary" to 0xFF00382B.toInt(),
        "primaryContainer" to 0xFF005140.toInt(),
        "onPrimaryContainer" to 0xFF7AF8D3.toInt(),
        "outline" to 0xFF89938F.toInt(),
        "outlineVariant" to 0xFF3F4945.toInt(),
    )

    fun opaque(argb: Int): Int = argb or 0xFF000000.toInt()

    fun lerpArgb(from: Int, to: Int, fraction: Float): Int {
        if (fraction <= 0f) return from
        if (fraction >= 1f) return to
        val t = fraction
        fun ch(shift: Int): Int {
            val a = (from ushr shift) and 0xFF
            val b = (to ushr shift) and 0xFF
            return (a + (b - a) * t).roundToInt().coerceIn(0, 255)
        }
        return (ch(24) shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }

    /** WCAG 2.x relative luminance of an opaque sRGB color. */
    fun relativeLuminance(argb: Int): Double {
        fun linear(c: Int): Double {
            val s = c / 255.0
            return if (s <= 0.04045) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * linear((argb shr 16) and 0xFF) +
            0.7152 * linear((argb shr 8) and 0xFF) +
            0.0722 * linear(argb and 0xFF)
    }

    /** WCAG 2.x contrast ratio between two opaque colors (1.0 .. 21.0). */
    fun contrastRatio(foreground: Int, background: Int): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }
}

private fun fromDynamicScheme(ds: DynamicScheme): MlScheme = MlScheme(
        primary = ds.primary,
        onPrimary = ds.onPrimary,
        primaryContainer = ds.primaryContainer,
        onPrimaryContainer = ds.onPrimaryContainer,
        inversePrimary = ds.inversePrimary,
        secondary = ds.secondary,
        onSecondary = ds.onSecondary,
        secondaryContainer = ds.secondaryContainer,
        onSecondaryContainer = ds.onSecondaryContainer,
        tertiary = ds.tertiary,
        onTertiary = ds.onTertiary,
        tertiaryContainer = ds.tertiaryContainer,
        onTertiaryContainer = ds.onTertiaryContainer,
        background = ds.background,
        onBackground = ds.onBackground,
        surface = ds.surface,
        onSurface = ds.onSurface,
        surfaceVariant = ds.surfaceVariant,
        onSurfaceVariant = ds.onSurfaceVariant,
        surfaceTint = ds.surfaceTint,
        inverseSurface = ds.inverseSurface,
        inverseOnSurface = ds.inverseOnSurface,
        error = ds.error,
        onError = ds.onError,
        errorContainer = ds.errorContainer,
        onErrorContainer = ds.onErrorContainer,
        outline = ds.outline,
        outlineVariant = ds.outlineVariant,
        scrim = ds.scrim,
        surfaceBright = ds.surfaceBright,
        surfaceDim = ds.surfaceDim,
        surfaceContainer = ds.surfaceContainer,
        surfaceContainerHigh = ds.surfaceContainerHigh,
        surfaceContainerHighest = ds.surfaceContainerHighest,
        surfaceContainerLow = ds.surfaceContainerLow,
        surfaceContainerLowest = ds.surfaceContainerLowest,
        primaryFixed = ds.primaryFixed,
        primaryFixedDim = ds.primaryFixedDim,
        onPrimaryFixed = ds.onPrimaryFixed,
        onPrimaryFixedVariant = ds.onPrimaryFixedVariant,
        secondaryFixed = ds.secondaryFixed,
        secondaryFixedDim = ds.secondaryFixedDim,
        onSecondaryFixed = ds.onSecondaryFixed,
        onSecondaryFixedVariant = ds.onSecondaryFixedVariant,
        tertiaryFixed = ds.tertiaryFixed,
        tertiaryFixedDim = ds.tertiaryFixedDim,
        onTertiaryFixed = ds.onTertiaryFixed,
        onTertiaryFixedVariant = ds.onTertiaryFixedVariant,
    isDark = ds.isDark,
)

private fun MlScheme.withFallbackDark(): MlScheme = copy(
        background = 0xFF0F1513.toInt(),
        onBackground = 0xFFDEE4E0.toInt(),
        surface = 0xFF0F1513.toInt(),
        onSurface = 0xFFDEE4E0.toInt(),
        surfaceVariant = 0xFF3F4945.toInt(),
        onSurfaceVariant = 0xFFBEC9C4.toInt(),
        surfaceTint = 0xFF5BDBB8.toInt(),
        surfaceDim = 0xFF0F1513.toInt(),
        surfaceContainer = 0xFF1B211F.toInt(),
        surfaceContainerHigh = 0xFF252B29.toInt(),
        primary = 0xFF5BDBB8.toInt(),
        onPrimary = 0xFF00382B.toInt(),
        primaryContainer = 0xFF005140.toInt(),
        onPrimaryContainer = 0xFF7AF8D3.toInt(),
        outline = 0xFF89938F.toInt(),
        outlineVariant = 0xFF3F4945.toInt(),
)

/** Linear ARGB interpolation used for the 300 ms theme transition. */
fun lerpScheme(a: MlScheme, b: MlScheme, fraction: Float): MlScheme {
    if (fraction <= 0f) return a
    if (fraction >= 1f) return b
    return MlScheme(
        primary = MlColors.lerpArgb(a.primary, b.primary, fraction),
        onPrimary = MlColors.lerpArgb(a.onPrimary, b.onPrimary, fraction),
        primaryContainer = MlColors.lerpArgb(a.primaryContainer, b.primaryContainer, fraction),
        onPrimaryContainer = MlColors.lerpArgb(a.onPrimaryContainer, b.onPrimaryContainer, fraction),
        inversePrimary = MlColors.lerpArgb(a.inversePrimary, b.inversePrimary, fraction),
        secondary = MlColors.lerpArgb(a.secondary, b.secondary, fraction),
        onSecondary = MlColors.lerpArgb(a.onSecondary, b.onSecondary, fraction),
        secondaryContainer = MlColors.lerpArgb(a.secondaryContainer, b.secondaryContainer, fraction),
        onSecondaryContainer = MlColors.lerpArgb(a.onSecondaryContainer, b.onSecondaryContainer, fraction),
        tertiary = MlColors.lerpArgb(a.tertiary, b.tertiary, fraction),
        onTertiary = MlColors.lerpArgb(a.onTertiary, b.onTertiary, fraction),
        tertiaryContainer = MlColors.lerpArgb(a.tertiaryContainer, b.tertiaryContainer, fraction),
        onTertiaryContainer = MlColors.lerpArgb(a.onTertiaryContainer, b.onTertiaryContainer, fraction),
        background = MlColors.lerpArgb(a.background, b.background, fraction),
        onBackground = MlColors.lerpArgb(a.onBackground, b.onBackground, fraction),
        surface = MlColors.lerpArgb(a.surface, b.surface, fraction),
        onSurface = MlColors.lerpArgb(a.onSurface, b.onSurface, fraction),
        surfaceVariant = MlColors.lerpArgb(a.surfaceVariant, b.surfaceVariant, fraction),
        onSurfaceVariant = MlColors.lerpArgb(a.onSurfaceVariant, b.onSurfaceVariant, fraction),
        surfaceTint = MlColors.lerpArgb(a.surfaceTint, b.surfaceTint, fraction),
        inverseSurface = MlColors.lerpArgb(a.inverseSurface, b.inverseSurface, fraction),
        inverseOnSurface = MlColors.lerpArgb(a.inverseOnSurface, b.inverseOnSurface, fraction),
        error = MlColors.lerpArgb(a.error, b.error, fraction),
        onError = MlColors.lerpArgb(a.onError, b.onError, fraction),
        errorContainer = MlColors.lerpArgb(a.errorContainer, b.errorContainer, fraction),
        onErrorContainer = MlColors.lerpArgb(a.onErrorContainer, b.onErrorContainer, fraction),
        outline = MlColors.lerpArgb(a.outline, b.outline, fraction),
        outlineVariant = MlColors.lerpArgb(a.outlineVariant, b.outlineVariant, fraction),
        scrim = MlColors.lerpArgb(a.scrim, b.scrim, fraction),
        surfaceBright = MlColors.lerpArgb(a.surfaceBright, b.surfaceBright, fraction),
        surfaceDim = MlColors.lerpArgb(a.surfaceDim, b.surfaceDim, fraction),
        surfaceContainer = MlColors.lerpArgb(a.surfaceContainer, b.surfaceContainer, fraction),
        surfaceContainerHigh = MlColors.lerpArgb(a.surfaceContainerHigh, b.surfaceContainerHigh, fraction),
        surfaceContainerHighest = MlColors.lerpArgb(a.surfaceContainerHighest, b.surfaceContainerHighest, fraction),
        surfaceContainerLow = MlColors.lerpArgb(a.surfaceContainerLow, b.surfaceContainerLow, fraction),
        surfaceContainerLowest = MlColors.lerpArgb(a.surfaceContainerLowest, b.surfaceContainerLowest, fraction),
        primaryFixed = MlColors.lerpArgb(a.primaryFixed, b.primaryFixed, fraction),
        primaryFixedDim = MlColors.lerpArgb(a.primaryFixedDim, b.primaryFixedDim, fraction),
        onPrimaryFixed = MlColors.lerpArgb(a.onPrimaryFixed, b.onPrimaryFixed, fraction),
        onPrimaryFixedVariant = MlColors.lerpArgb(a.onPrimaryFixedVariant, b.onPrimaryFixedVariant, fraction),
        secondaryFixed = MlColors.lerpArgb(a.secondaryFixed, b.secondaryFixed, fraction),
        secondaryFixedDim = MlColors.lerpArgb(a.secondaryFixedDim, b.secondaryFixedDim, fraction),
        onSecondaryFixed = MlColors.lerpArgb(a.onSecondaryFixed, b.onSecondaryFixed, fraction),
        onSecondaryFixedVariant = MlColors.lerpArgb(a.onSecondaryFixedVariant, b.onSecondaryFixedVariant, fraction),
        tertiaryFixed = MlColors.lerpArgb(a.tertiaryFixed, b.tertiaryFixed, fraction),
        tertiaryFixedDim = MlColors.lerpArgb(a.tertiaryFixedDim, b.tertiaryFixedDim, fraction),
        onTertiaryFixed = MlColors.lerpArgb(a.onTertiaryFixed, b.onTertiaryFixed, fraction),
        onTertiaryFixedVariant = MlColors.lerpArgb(a.onTertiaryFixedVariant, b.onTertiaryFixedVariant, fraction),
        isDark = if (fraction < 0.5f) a.isDark else b.isDark,
    )
}
