package wl.smartled.rgb.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Spacing, size and shape tokens from the Magic Lantern redesign. */
object MlDimens {
    /** 4 dp base grid. */
    val Grid = 4.dp

    /** Screen side margin. */
    val Margin = 20.dp

    /** Vertical gap between blocks. */
    val BlockGap = 20.dp

    val ScreenTop = 8.dp
    val ScreenBottom = 24.dp
    val CardPadding = 20.dp
    val RowHorizontal = 16.dp
    val RowVertical = 12.dp
    val MinTouch = 48.dp
    val MinColorDot = 44.dp
    val ColorWheel = 272.dp
    val FabSize = 56.dp
    val FabRadius = 36.dp
    val IconSize = 24.dp
}

/** Corner shapes: cards/sheets 28, rows 16, pill buttons, large FAB 36. */
object MlShapes {
    val Card = RoundedCornerShape(28.dp)
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val Dialog = RoundedCornerShape(28.dp)
    val Row = RoundedCornerShape(16.dp)
    val Pill = RoundedCornerShape(percent = 50)
    val Fab = RoundedCornerShape(36.dp)
    val Circle = RoundedCornerShape(percent = 50)
}
