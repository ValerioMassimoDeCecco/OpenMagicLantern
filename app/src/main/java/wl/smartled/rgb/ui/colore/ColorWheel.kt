package wl.smartled.rgb.ui.colore

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

const val COLOR_WHEEL_SIZE_DP = 272f
const val CENTER_PREVIEW_RATIO = 0.35f

/**
 * Circular color wheel (preview only; touch interaction handled by parent).
 *
 * [selectedColor] is the current color shown in the center preview.
 */
@Composable
fun ColorWheel(
    selectedColor: ComposeColor,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val sizePx = with(density) { COLOR_WHEEL_SIZE_DP.dp.toPx() }
    val centerPx = sizePx / 2f
    val radiusPx = centerPx
    val previewRadiusPx = radiusPx * CENTER_PREVIEW_RATIO

    Canvas(
        modifier = modifier
            .size(COLOR_WHEEL_SIZE_DP.dp, COLOR_WHEEL_SIZE_DP.dp)
            .clip(CircleShape),
    ) {
        // 1. Hue wheel: sweep gradient around the center
        drawCircle(
            brush = Brush.sweepGradient(
                center = Offset(centerPx, centerPx),
                colors = listOf(
                    ComposeColor(0xFFFF0000), ComposeColor(0xFFFFFF00), ComposeColor(0xFF00FF00),
                    ComposeColor(0xFF00FFFF), ComposeColor(0xFF0000FF), ComposeColor(0xFFFF00FF),
                    ComposeColor(0xFFFF0000),
                ),
            ),
            radius = radiusPx,
            center = Offset(centerPx, centerPx),
        )

        // 2. Saturation overlay: transparent in center, opaque black at edge
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ComposeColor(0x00000000), ComposeColor(0xFF000000)),
                center = Offset(centerPx, centerPx),
                radius = radiusPx,
            ),
            radius = radiusPx,
            center = Offset(centerPx, centerPx),
        )

        // 3. Subtle vignette for depth
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ComposeColor(0x1A000000),
                    ComposeColor(0x5A000000),
                ),
                center = Offset(centerPx, centerPx),
                radius = radiusPx,
            ),
            radius = radiusPx,
            center = Offset(centerPx, centerPx),
        )

        // 4. Center preview circle
        drawCircle(
            color = selectedColor,
            radius = previewRadiusPx,
            center = Offset(centerPx, centerPx),
        )
        drawCircle(
            color = ComposeColor(0x33000000),
            radius = previewRadiusPx,
            center = Offset(centerPx, centerPx),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f),
        )
    }
}
