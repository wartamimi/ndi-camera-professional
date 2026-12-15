package id.lcscam.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.lcscam.app.R

/**
 * "Glass" design language: the camera image fills the screen, controls float on
 * frosted dark surfaces with large radii, one amber accent, red only for live/tally.
 */
object Cine {
    // Grounds (navy-tinted near-black, matches the launcher icon and splash)
    val Black = Color(0xFF0B0D12)
    val Panel = Color(0xFF13151C)
    val PanelRaised = Color(0xFF1C1F28)
    val Line = Color(0xFF262A35)

    /** Translucent surfaces that float over the camera preview. */
    val Glass = Color(0x9E0F1117)
    val GlassStrong = Color(0xD90C0E13)
    val GlassHi = Color(0x1FFFFFFF)
    val GlassLine = Color(0x14FFFFFF)

    // Text
    val Text = Color(0xFFF4F5F8)
    val Dim = Color(0xFFA6A9B4)
    val Faint = Color(0xFF5F6370)

    // Signals
    val Accent = Color(0xFFFFB000)
    val AccentSoft = Color(0x24FFB000)
    val Rec = Color(0xFFE5322D)
    val Ok = Color(0xFF3CCB6B)
    val Warn = Color(0xFFFFC233)
    val Preview = Color(0xFF4FC3FF)

    // Shapes
    val RSmall = RoundedCornerShape(10.dp)
    val RMedium = RoundedCornerShape(14.dp)
    val RLarge = RoundedCornerShape(22.dp)
    val RPill = RoundedCornerShape(50)
    val RSheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    // Type
    val Sans = FontFamily(
        Font(R.font.jakarta_regular, FontWeight.Normal),
        Font(R.font.jakarta_medium, FontWeight.Medium),
        Font(R.font.jakarta_semibold, FontWeight.SemiBold),
        Font(R.font.jakarta_bold, FontWeight.Bold),
        Font(R.font.jakarta_extrabold, FontWeight.ExtraBold),
        Font(R.font.jakarta_extrabold, FontWeight.Black),
    )
    val Display = FontFamily(
        Font(R.font.space_grotesk_medium, FontWeight.Medium),
        Font(R.font.space_grotesk_bold, FontWeight.Bold),
        Font(R.font.space_grotesk_bold, FontWeight.ExtraBold),
        Font(R.font.space_grotesk_bold, FontWeight.Black),
        Font(R.font.space_grotesk_medium, FontWeight.Normal),
        Font(R.font.space_grotesk_medium, FontWeight.SemiBold),
    )

    /** Numeric readout (ISO, shutter, fps...). */
    val value = TextStyle(fontFamily = Display, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Text)
    /** Small caption above a value. */
    val label = TextStyle(fontFamily = Sans, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp, color = Dim)
    val title = TextStyle(fontFamily = Display, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Text)
    val body = TextStyle(fontFamily = Sans, fontSize = 14.sp, fontWeight = FontWeight.Normal, color = Text)
    val caption = TextStyle(fontFamily = Sans, fontSize = 12.sp, fontWeight = FontWeight.Normal, color = Dim)
}

private val scheme = darkColorScheme(
    primary = Cine.Accent,
    onPrimary = Color(0xFF111111),
    secondary = Cine.Preview,
    background = Cine.Black,
    onBackground = Cine.Text,
    surface = Cine.Panel,
    onSurface = Cine.Text,
    surfaceVariant = Cine.PanelRaised,
    onSurfaceVariant = Cine.Dim,
    surfaceContainerHigh = Cine.PanelRaised,
    outline = Cine.Line,
    error = Cine.Rec,
)

private val typography = Typography().let { t ->
    Typography(
        displayLarge = t.displayLarge.copy(fontFamily = Cine.Display, letterSpacing = 0.sp),
        displayMedium = t.displayMedium.copy(fontFamily = Cine.Display, letterSpacing = 0.sp),
        displaySmall = t.displaySmall.copy(fontFamily = Cine.Display, letterSpacing = 0.sp),
        headlineLarge = t.headlineLarge.copy(fontFamily = Cine.Display, letterSpacing = 0.sp),
        headlineMedium = t.headlineMedium.copy(fontFamily = Cine.Display, letterSpacing = 0.sp),
        headlineSmall = t.headlineSmall.copy(fontFamily = Cine.Display, letterSpacing = 0.sp),
        titleLarge = t.titleLarge.copy(fontFamily = Cine.Display, letterSpacing = 0.sp),
        titleMedium = t.titleMedium.copy(fontFamily = Cine.Sans, letterSpacing = 0.sp),
        titleSmall = t.titleSmall.copy(fontFamily = Cine.Sans, letterSpacing = 0.sp),
        bodyLarge = t.bodyLarge.copy(fontFamily = Cine.Sans, letterSpacing = 0.sp),
        bodyMedium = t.bodyMedium.copy(fontFamily = Cine.Sans, letterSpacing = 0.sp),
        bodySmall = t.bodySmall.copy(fontFamily = Cine.Sans, letterSpacing = 0.sp),
        labelLarge = t.labelLarge.copy(fontFamily = Cine.Sans, letterSpacing = 0.sp),
        labelMedium = t.labelMedium.copy(fontFamily = Cine.Sans, letterSpacing = 0.sp),
        labelSmall = t.labelSmall.copy(fontFamily = Cine.Sans, letterSpacing = 0.sp),
    )
}

@Composable
fun LcsCamTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}
