package id.lcscam.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Line icons drawn for LCS Cam on a 24x24 grid, 2 px stroke. Tinted by Icon(tint = ...),
 * so the stroke colour here is only a placeholder.
 */
object Glyphs {
    private fun stroke(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach { d ->
                addPath(
                    pathData = addPathNodes(d),
                    stroke = SolidColor(Color.White),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()

    val Back by lazy { stroke("back", "M15 18L9 12L15 6") }
    val Chevron by lazy { stroke("chevron", "M9 6L15 12L9 18") }
    val Close by lazy { stroke("close", "M6 6L18 18", "M18 6L6 18") }
    val Eye by lazy { stroke("eye", "M2 12C4.5 7 8 5 12 5C16 5 19.5 7 22 12C19.5 17 16 19 12 19C8 19 4.5 17 2 12Z", "M12 9A3 3 0 1 1 12 15A3 3 0 1 1 12 9Z") }
    val EyeOff by lazy {
        stroke("eyeoff", "M10.6 5.1A10 10 0 0 1 12 5C16 5 19.5 7 22 12A16 16 0 0 1 19.6 15.5", "M6.6 6.6C4.7 7.8 3.2 9.6 2 12C4.5 17 8 19 12 19C13.9 19 15.6 18.5 17.2 17.5",
            "M9.9 9.9A3 3 0 0 0 14.1 14.1", "M3 3L21 21")
    }
    val ChevronDown by lazy { stroke("chevdown", "M6 9L12 15L18 9") }
    val ChevronRight by lazy { stroke("chevright", "M9 6L15 12L9 18") }
    val ChevronLeft by lazy { stroke("chevleft", "M15 6L9 12L15 18") }
    val Check by lazy { stroke("check", "M5 12.5L10 17.5L19 7") }
    val Sliders by lazy {
        stroke("sliders", "M4 6H13", "M17 6H20", "M4 12H7", "M11 12H20", "M4 18H15", "M19 18H20",
            "M15 4V8", "M9 10V14", "M17 16V20")
    }
    val SwitchCamera by lazy {
        stroke("switch", "M3 12A9 9 0 0 1 18 5.3L21 8", "M21 3V8H16", "M21 12A9 9 0 0 1 6 18.7L3 16", "M3 21V16H8")
    }
    val Mic by lazy { stroke("mic", "M12 3A3 3 0 0 1 15 6V11A3 3 0 0 1 9 11V6A3 3 0 0 1 12 3Z", "M5 11A7 7 0 0 0 19 11", "M12 18V21") }
    val MicOff by lazy {
        stroke("micoff", "M15 9.3V6A3 3 0 0 0 9.4 4.5", "M9 9V11A3 3 0 0 0 14.1 13.1", "M5 11A7 7 0 0 0 16.4 16.4",
            "M19 11A7 7 0 0 1 18.6 13.4", "M12 18V21", "M3 3L21 21")
    }
    val Camera by lazy {
        stroke("camera", "M4 7H7.5L9.5 4.5H14.5L16.5 7H20A1 1 0 0 1 21 8V18A1 1 0 0 1 20 19H4A1 1 0 0 1 3 18V8A1 1 0 0 1 4 7Z",
            "M12 9.5A3.5 3.5 0 1 1 12 16.5A3.5 3.5 0 1 1 12 9.5Z")
    }
    val Broadcast by lazy {
        stroke("broadcast", "M12 10.5A1.5 1.5 0 1 1 12 13.5A1.5 1.5 0 1 1 12 10.5Z", "M8.5 15.5A5 5 0 0 1 8.5 8.5",
            "M15.5 8.5A5 5 0 0 1 15.5 15.5", "M5.6 18.4A9 9 0 0 1 5.6 5.6", "M18.4 5.6A9 9 0 0 1 18.4 18.4")
    }
    val Wave by lazy { stroke("wave", "M3 12H5", "M7 8V16", "M11 5V19", "M15 9V15", "M19 11V13", "M21 12H21") }
    val Network by lazy {
        stroke("network", "M2 8.5A15 15 0 0 1 22 8.5", "M5.5 12.5A10 10 0 0 1 18.5 12.5", "M9 16.3A5 5 0 0 1 15 16.3", "M12 20H12.01")
    }
    val Gauge by lazy { stroke("gauge", "M4 16A8 8 0 1 1 20 16", "M12 16L16 10", "M12 16H12.01") }
    val Crown by lazy { stroke("crown", "M3 8L7.5 12L12 5L16.5 12L21 8L19 18H5Z") }
    val Info by lazy { stroke("info", "M12 3A9 9 0 1 1 12 21A9 9 0 1 1 12 3Z", "M12 11V16", "M12 8H12.01") }
    val Globe by lazy {
        stroke("globe", "M12 3A9 9 0 1 1 12 21A9 9 0 1 1 12 3Z", "M3 12H21", "M12 3C14.5 5.5 15.5 8.5 15.5 12C15.5 15.5 14.5 18.5 12 21",
            "M12 3C9.5 5.5 8.5 8.5 8.5 12C8.5 15.5 9.5 18.5 12 21")
    }
    val Torch by lazy { stroke("torch", "M8 3H16V7L14 10V21H10V10L8 7Z", "M12 13V15") }
    val Lock by lazy { stroke("lock", "M6 11H18V20H6Z", "M8.5 11V8A3.5 3.5 0 0 1 15.5 8V11") }
    val Grid by lazy { stroke("grid", "M9 4V20", "M15 4V20", "M4 9H20", "M4 15H20") }
    val Battery by lazy { stroke("battery", "M3 8H18V16H3Z", "M21 11V13") }
    val Warning by lazy { stroke("warning", "M12 3L22 20H2Z", "M12 10V14", "M12 17H12.01") }
    val Restore by lazy { stroke("restore", "M3 12A9 9 0 1 0 6 5.3L3 8", "M3 3V8H8") }
}
