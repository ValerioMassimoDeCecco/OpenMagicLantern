package wl.smartled.rgb.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Where the Material color scheme comes from. */
enum class AppThemeMode {
    /** Dynamic scheme from the current LED color (default). */
    LIGHTS,

    /** Material You colors provided by the phone wallpaper. */
    PHONE,

    /** Fixed Magic Lantern cyan theme. */
    FIXED,
}

/** Light / dark override. */
enum class AppDarkMode { SYSTEM, LIGHT, DARK }

/** True when the system asks apps to remove animations. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * True when the system animator duration scale is 0 (or animations are disabled).
 * Re-reads the setting when it changes so the app reacts without a restart.
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    var reduce by remember { mutableStateOf(readReduceMotion(context)) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduce = readReduceMotion(context)
            }
        }
        val registered = runCatching {
            context.contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer,
            )
            true
        }.getOrDefault(false)
        onDispose {
            if (registered) {
                runCatching { context.contentResolver.unregisterContentObserver(observer) }
            }
        }
    }
    return reduce
}

private fun readReduceMotion(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f
}.getOrDefault(false)

/**
 * Magic Lantern Material 3 theme.
 *
 * - [themeMode] picks the seed source: LED color, phone dynamic colors or the fixed seed.
 * - When the LED color changes while the screen is visible, the scheme cross-fades in 300 ms
 *   (skipped entirely when "reduce animations" is enabled).
 * - Status/navigation bar icons follow the displayed scheme luminance.
 */
@Composable
fun MagicLanternTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHTS,
    darkMode: AppDarkMode = AppDarkMode.SYSTEM,
    lightSeedColor: Color = Color(MlColors.FALLBACK_SEED),
    fixedSeedColor: Color = Color(MlColors.FALLBACK_SEED),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val dark = when (darkMode) {
        AppDarkMode.SYSTEM -> systemDark
        AppDarkMode.LIGHT -> false
        AppDarkMode.DARK -> true
    }

    val target: MlScheme = when (themeMode) {
        AppThemeMode.PHONE -> {
            val phoneScheme = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            phoneScheme.toMlScheme(dark)
        }
        AppThemeMode.FIXED -> MlColors.schemeFor(fixedSeedColor.toArgb(), dark)
        AppThemeMode.LIGHTS -> MlColors.schemeFor(lightSeedColor.toArgb(), dark)
    }

    val systemReduceMotion = rememberReduceMotion()
    var displayed by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(target, systemReduceMotion) {
        val from = displayed
        if (from == target) return@LaunchedEffect
        if (systemReduceMotion) {
            displayed = target
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = MlMotion.effectiveDuration(MlMotion.THEME_MS, false),
                easing = FastOutSlowInEasing,
            ),
        ) {
            displayed = lerpScheme(from, target, value)
        }
        displayed = target
    }

    val colorScheme = displayed.toColorScheme()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !displayed.isDark
                isAppearanceLightNavigationBars = !displayed.isDark
            }
        }
    }

    CompositionLocalProvider(LocalReduceMotion provides systemReduceMotion) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MlTypography,
            content = content,
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun MlScheme.toColorScheme(): ColorScheme =
    if (isDark) {
        darkColorScheme(
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    primaryContainer = Color(primaryContainer),
    onPrimaryContainer = Color(onPrimaryContainer),
    inversePrimary = Color(inversePrimary),
    secondary = Color(secondary),
    onSecondary = Color(onSecondary),
    secondaryContainer = Color(secondaryContainer),
    onSecondaryContainer = Color(onSecondaryContainer),
    tertiary = Color(tertiary),
    onTertiary = Color(onTertiary),
    tertiaryContainer = Color(tertiaryContainer),
    onTertiaryContainer = Color(onTertiaryContainer),
    background = Color(background),
    onBackground = Color(onBackground),
    surface = Color(surface),
    onSurface = Color(onSurface),
    surfaceVariant = Color(surfaceVariant),
    onSurfaceVariant = Color(onSurfaceVariant),
    surfaceTint = Color(surfaceTint),
    inverseSurface = Color(inverseSurface),
    inverseOnSurface = Color(inverseOnSurface),
    error = Color(error),
    onError = Color(onError),
    errorContainer = Color(errorContainer),
    onErrorContainer = Color(onErrorContainer),
    outline = Color(outline),
    outlineVariant = Color(outlineVariant),
    scrim = Color(scrim),
    surfaceBright = Color(surfaceBright),
    surfaceDim = Color(surfaceDim),
    surfaceContainer = Color(surfaceContainer),
    surfaceContainerHigh = Color(surfaceContainerHigh),
    surfaceContainerHighest = Color(surfaceContainerHighest),
    surfaceContainerLow = Color(surfaceContainerLow),
    surfaceContainerLowest = Color(surfaceContainerLowest),
    primaryFixed = Color(primaryFixed),
    primaryFixedDim = Color(primaryFixedDim),
    onPrimaryFixed = Color(onPrimaryFixed),
    onPrimaryFixedVariant = Color(onPrimaryFixedVariant),
    secondaryFixed = Color(secondaryFixed),
    secondaryFixedDim = Color(secondaryFixedDim),
    onSecondaryFixed = Color(onSecondaryFixed),
    onSecondaryFixedVariant = Color(onSecondaryFixedVariant),
    tertiaryFixed = Color(tertiaryFixed),
    tertiaryFixedDim = Color(tertiaryFixedDim),
    onTertiaryFixed = Color(onTertiaryFixed),
    onTertiaryFixedVariant = Color(onTertiaryFixedVariant),
        )
    } else {
        lightColorScheme(
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    primaryContainer = Color(primaryContainer),
    onPrimaryContainer = Color(onPrimaryContainer),
    inversePrimary = Color(inversePrimary),
    secondary = Color(secondary),
    onSecondary = Color(onSecondary),
    secondaryContainer = Color(secondaryContainer),
    onSecondaryContainer = Color(onSecondaryContainer),
    tertiary = Color(tertiary),
    onTertiary = Color(onTertiary),
    tertiaryContainer = Color(tertiaryContainer),
    onTertiaryContainer = Color(onTertiaryContainer),
    background = Color(background),
    onBackground = Color(onBackground),
    surface = Color(surface),
    onSurface = Color(onSurface),
    surfaceVariant = Color(surfaceVariant),
    onSurfaceVariant = Color(onSurfaceVariant),
    surfaceTint = Color(surfaceTint),
    inverseSurface = Color(inverseSurface),
    inverseOnSurface = Color(inverseOnSurface),
    error = Color(error),
    onError = Color(onError),
    errorContainer = Color(errorContainer),
    onErrorContainer = Color(onErrorContainer),
    outline = Color(outline),
    outlineVariant = Color(outlineVariant),
    scrim = Color(scrim),
    surfaceBright = Color(surfaceBright),
    surfaceDim = Color(surfaceDim),
    surfaceContainer = Color(surfaceContainer),
    surfaceContainerHigh = Color(surfaceContainerHigh),
    surfaceContainerHighest = Color(surfaceContainerHighest),
    surfaceContainerLow = Color(surfaceContainerLow),
    surfaceContainerLowest = Color(surfaceContainerLowest),
    primaryFixed = Color(primaryFixed),
    primaryFixedDim = Color(primaryFixedDim),
    onPrimaryFixed = Color(onPrimaryFixed),
    onPrimaryFixedVariant = Color(onPrimaryFixedVariant),
    secondaryFixed = Color(secondaryFixed),
    secondaryFixedDim = Color(secondaryFixedDim),
    onSecondaryFixed = Color(onSecondaryFixed),
    onSecondaryFixedVariant = Color(onSecondaryFixedVariant),
    tertiaryFixed = Color(tertiaryFixed),
    tertiaryFixedDim = Color(tertiaryFixedDim),
    onTertiaryFixed = Color(onTertiaryFixed),
    onTertiaryFixedVariant = Color(onTertiaryFixedVariant),
        )
    }

fun ColorScheme.toMlScheme(isDark: Boolean): MlScheme = MlScheme(
    primary = primary.toArgb(),
    onPrimary = onPrimary.toArgb(),
    primaryContainer = primaryContainer.toArgb(),
    onPrimaryContainer = onPrimaryContainer.toArgb(),
    inversePrimary = inversePrimary.toArgb(),
    secondary = secondary.toArgb(),
    onSecondary = onSecondary.toArgb(),
    secondaryContainer = secondaryContainer.toArgb(),
    onSecondaryContainer = onSecondaryContainer.toArgb(),
    tertiary = tertiary.toArgb(),
    onTertiary = onTertiary.toArgb(),
    tertiaryContainer = tertiaryContainer.toArgb(),
    onTertiaryContainer = onTertiaryContainer.toArgb(),
    background = background.toArgb(),
    onBackground = onBackground.toArgb(),
    surface = surface.toArgb(),
    onSurface = onSurface.toArgb(),
    surfaceVariant = surfaceVariant.toArgb(),
    onSurfaceVariant = onSurfaceVariant.toArgb(),
    surfaceTint = surfaceTint.toArgb(),
    inverseSurface = inverseSurface.toArgb(),
    inverseOnSurface = inverseOnSurface.toArgb(),
    error = error.toArgb(),
    onError = onError.toArgb(),
    errorContainer = errorContainer.toArgb(),
    onErrorContainer = onErrorContainer.toArgb(),
    outline = outline.toArgb(),
    outlineVariant = outlineVariant.toArgb(),
    scrim = scrim.toArgb(),
    surfaceBright = surfaceBright.toArgb(),
    surfaceDim = surfaceDim.toArgb(),
    surfaceContainer = surfaceContainer.toArgb(),
    surfaceContainerHigh = surfaceContainerHigh.toArgb(),
    surfaceContainerHighest = surfaceContainerHighest.toArgb(),
    surfaceContainerLow = surfaceContainerLow.toArgb(),
    surfaceContainerLowest = surfaceContainerLowest.toArgb(),
    primaryFixed = primaryFixed.toArgb(),
    primaryFixedDim = primaryFixedDim.toArgb(),
    onPrimaryFixed = onPrimaryFixed.toArgb(),
    onPrimaryFixedVariant = onPrimaryFixedVariant.toArgb(),
    secondaryFixed = secondaryFixed.toArgb(),
    secondaryFixedDim = secondaryFixedDim.toArgb(),
    onSecondaryFixed = onSecondaryFixed.toArgb(),
    onSecondaryFixedVariant = onSecondaryFixedVariant.toArgb(),
    tertiaryFixed = tertiaryFixed.toArgb(),
    tertiaryFixedDim = tertiaryFixedDim.toArgb(),
    onTertiaryFixed = onTertiaryFixed.toArgb(),
    onTertiaryFixedVariant = onTertiaryFixedVariant.toArgb(),
    isDark = isDark,
)
