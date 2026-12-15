package id.lcscam.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.lcscam.app.ui.theme.Cine

/** Small labelled value, e.g. "ISO" / "800". */
@Composable
fun InfoCell(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Cine.Text) {
    Column(modifier.padding(vertical = 3.dp)) {
        Text(label, style = Cine.label)
        Text(value, style = Cine.value.copy(color = valueColor), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Translucent surface that floats over the camera image. */
fun Modifier.glass(shape: Shape = Cine.RPill, strong: Boolean = false): Modifier =
    this.clip(shape).background(if (strong) Cine.GlassStrong else Cine.Glass).border(1.dp, Cine.GlassLine, shape)

/** Rounded, frosted pill with an optional leading dot, used for status over the preview. */
@Composable
fun GlassPill(
    text: String, modifier: Modifier = Modifier, dot: Color? = null, container: Color? = null,
    contentColor: Color = Cine.Text, onClick: (() -> Unit)? = null,
) {
    val base = if (container != null) modifier.clip(Cine.RPill).background(container) else modifier.glass()
    Row(
        base.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dot != null) {
            Box(Modifier.size(7.dp).background(dot, CircleShape))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = contentColor, fontFamily = Cine.Sans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
    }
}

/** Round icon button on glass. */
@Composable
fun GlassIconButton(
    icon: ImageVector, contentDescription: String, modifier: Modifier = Modifier, size: Dp = 40.dp,
    tint: Color = Cine.Text, container: Color? = null, enabled: Boolean = true, onClick: () -> Unit,
) {
    val base = if (container != null) modifier.clip(CircleShape).background(container) else modifier.glass(CircleShape)
    Box(
        base.size(size).alpha(if (enabled) 1f else 0.4f).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(size * 0.48f))
    }
}

/** Selectable chip used for presets and options. Disabled chips are visibly greyed and inert. */
@Composable
fun CineChip(text: String, selected: Boolean, enabled: Boolean = true, locked: Boolean = false, onClick: () -> Unit) {
    val on = selected && enabled
    Row(
        Modifier
            .padding(3.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(Cine.RPill)
            .background(if (on) Cine.Text else Cine.GlassHi)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (locked) {
            Icon(Glyphs.Lock, null, tint = Cine.Dim, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text, fontFamily = Cine.Sans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
            color = when { locked -> Cine.Dim; on -> Color(0xFF111111); else -> Cine.Text })
    }
}

/**
 * Camera parameter tile: caption + current value. [active] = its panel is open,
 * [manual] = the value is set by hand (shown in the accent colour).
 */
@Composable
fun ParamTile(
    label: String, value: String, active: Boolean, enabled: Boolean, modifier: Modifier = Modifier,
    locked: Boolean = false, manual: Boolean = false, onClick: () -> Unit,
) {
    Column(
        modifier
            .height(54.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(Cine.RMedium)
            .background(if (active) Cine.Accent else Cine.GlassHi)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (locked) {
                Icon(Glyphs.Lock, null, tint = if (active) Color(0xFF111111) else Cine.Dim, modifier = Modifier.size(10.dp))
                Spacer(Modifier.width(3.dp))
            }
            Text(label, style = Cine.label.copy(fontSize = 9.sp, color = if (active) Color(0xCC111111) else Cine.Dim),
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(value, style = Cine.value.copy(fontSize = 14.sp, color = when {
            active -> Color(0xFF111111); locked -> Cine.Dim; manual -> Cine.Accent; else -> Cine.Text
        }), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(Cine.RPill).background(color.copy(alpha = 0.16f)).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
        Text(" $text", fontFamily = Cine.Sans, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = Cine.label.copy(fontSize = 13.sp, color = Cine.Accent, letterSpacing = 0.2.sp),
        modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 8.dp, start = 4.dp))
}

/** Primary filled button (pill). */
@Composable
fun PrimaryButton(
    text: String, modifier: Modifier = Modifier, enabled: Boolean = true, container: Color = Cine.Accent,
    content: Color = Color(0xFF111111), onClick: () -> Unit,
) {
    Box(
        modifier.height(48.dp).alpha(if (enabled) 1f else 0.4f).clip(Cine.RPill).background(container)
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = content, fontFamily = Cine.Sans, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
    }
}

/** Secondary (outlined) pill button. */
@Composable
fun SecondaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier.height(48.dp).alpha(if (enabled) 1f else 0.4f).clip(Cine.RPill)
            .border(BorderStroke(1.dp, Cine.Line), Cine.RPill)
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Cine.Text, fontFamily = Cine.Sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1)
    }
}

/** Segmented control: one pill track, the selected option is a white pill. */
@Composable
fun Segmented(options: List<String>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    Row(modifier.fillMaxWidth().clip(Cine.RPill).background(Cine.GlassHi).padding(4.dp)) {
        options.forEachIndexed { i, o ->
            SegmentCell(o, i == selected) { onSelect(i) }
        }
    }
}

@Composable
private fun RowScope.SegmentCell(text: String, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.weight(1f).height(38.dp).clip(Cine.RPill).background(if (on) Cine.Text else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (on) Color(0xFF111111) else Cine.Dim, fontFamily = Cine.Sans, fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
