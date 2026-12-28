package wl.smartled.rgb.ui.colore

import android.graphics.Color as AndroidColor
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

class ColorState(
    initialArgb: Int = 0xff00ffcf.toInt(),
) {
    var argb by mutableStateOf(initialArgb)
    var brightness by mutableStateOf(100)
    var mode by mutableStateOf(0)
    var colorTemperature by mutableStateOf(intArrayOf(0, 0))
    var rgbwOn by mutableStateOf(0)

    val outputColor: Color
        get() = newColorCompose(brightness, argb)

    val hex: String
        get() = "%06X".format(argb and 0xFFFFFF)

    val red: Int get() = (argb shr 16) and 0xff
    val green: Int get() = (argb shr 8) and 0xff
    val blue: Int get() = argb and 0xff

    fun setFromHex(hex: String) {
        val c = hexToArgb(hex)
        if (c != -1) {
            argb = c
        }
    }

    fun setFromRgb(r: Int, g: Int, b: Int) {
        argb = 0xff000000.toInt() or ((r shl 16) and 0xff0000) or ((g shl 8) and 0x00ff00) or (b and 0xff)
    }

    companion object {
        const val FALLBACK_SEED = 0xff00ffcf.toInt()
    }
}

@Composable
fun rememberColorState(initialArgb: Int = ColorState.FALLBACK_SEED): ColorState {
    return remember { ColorState(initialArgb) }
}

fun newColorCompose(brightness: Int, argb: Int): Color {
    val hsv = FloatArray(3)
    AndroidColor.colorToHSV(argb, hsv)
    hsv[2] = brightness / 100f
    return Color(AndroidColor.HSVToColor(hsv))
}

fun hexToArgb(hex: String): Int {
    var h = hex.trim().uppercase()
    if (h.startsWith("#")) {
        h = h.substring(1)
    }
    return try {
        if (h.length == 6) {
            java.lang.Integer.parseInt("FF" + h, 16)
        } else if (h.length == 8) {
            java.lang.Integer.parseInt(h, 16)
        } else {
            -1
        }
    } catch (_: NumberFormatException) {
        -1
    }
}

class ColorSender {
    private val handler = Handler(Looper.getMainLooper())
    private var pendingArgb: Int = -1
    private var pendingBrightness: Int = -1
    private var scheduled = false
    private val runnable = Runnable {
        scheduled = false
        val a = pendingArgb
        val b = pendingBrightness
        pendingArgb = -1
        pendingBrightness = -1
        onSend?.invoke(a, b)
    }

    private var onSend: ((Int, Int) -> Unit)? = null

    fun setOnSend(onSend: (Int, Int) -> Unit) {
        this.onSend = onSend
    }

    fun requestSend(argb: Int, brightness: Int, callback: ((Int, Int) -> Unit)? = null) {
        pendingArgb = argb
        pendingBrightness = brightness
        if (callback != null) {
            callback(argb, brightness)
            return
        }
        if (!scheduled) {
            scheduled = true
            handler.postDelayed(runnable, 50)
        }
    }

    fun flush() {
        if (pendingArgb != -1) {
            handler.removeCallbacks(runnable)
            scheduled = false
            val a = pendingArgb
            val b = pendingBrightness
            pendingArgb = -1
            pendingBrightness = -1
            onSend?.invoke(a, b)
        }
    }

    companion object {
        val Instance = ColorSender()
    }
}

@Composable
fun rememberColorSender(): ColorSender {
    return remember { ColorSender.Instance }
}
