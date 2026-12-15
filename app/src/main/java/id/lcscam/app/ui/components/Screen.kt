package id.lcscam.app.ui.components

import id.lcscam.app.i18n.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.lcscam.app.ui.theme.Cine

/** Standard page scaffold: round back button, large title, scrollable centred content. */
@Composable
fun SettingsPage(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Cine.Black).safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 720.dp).fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp).padding(bottom = 32.dp),
        ) {
            Spacer(Modifier.height(12.dp))
            GlassIconButton(Glyphs.Back, tr("Back", "Kembali"), container = Cine.GlassHi, size = 44.dp, onClick = onBack)
            Text(title, style = Cine.title, modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 6.dp))
            content()
        }
    }
}

/** Rounded group that holds rows, like a card in a settings list. */
@Composable
fun GroupCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(Cine.RLarge).background(Cine.Panel).padding(horizontal = 16.dp, vertical = 8.dp), content = content)
}

@Composable
fun SwitchRow(title: String, subtitle: String? = null, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.4f).clickable(enabled = enabled) { onChange(!checked) }.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = Cine.body.copy(fontWeight = FontWeight.Medium))
            subtitle?.let { Text(it, style = Cine.caption) }
        }
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF111111), checkedTrackColor = Cine.Accent, checkedBorderColor = Cine.Accent,
                uncheckedThumbColor = Cine.Dim, uncheckedTrackColor = Cine.PanelRaised, uncheckedBorderColor = Cine.Line,
            ))
    }
}

@Composable
fun KeyValue(key: String, value: String, warn: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(key, style = Cine.caption.copy(fontSize = 13.sp), modifier = Modifier.weight(0.45f))
        Text(value, color = if (warn) Cine.Warn else Cine.Text, fontSize = 13.sp, fontFamily = Cine.Display,
            fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.55f))
    }
}

/** Navigation row shown as its own rounded tile with an icon. */
@Composable
fun NavRow(title: String, subtitle: String, icon: ImageVector? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(Cine.RMedium).background(Cine.Panel)
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(Modifier.size(36.dp).clip(Cine.RSmall).background(Cine.AccentSoft), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Cine.Accent, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = Cine.body.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold))
            Text(subtitle, style = Cine.caption)
        }
        Icon(Glyphs.Chevron, null, tint = Cine.Faint, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun cineFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Cine.Accent, unfocusedBorderColor = Cine.Line,
    focusedLabelColor = Cine.Accent, unfocusedLabelColor = Cine.Dim,
    cursorColor = Cine.Accent, focusedTextColor = Cine.Text, unfocusedTextColor = Cine.Text,
    focusedContainerColor = Cine.Panel, unfocusedContainerColor = Cine.Panel,
)
