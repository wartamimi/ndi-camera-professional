package id.lcscam.app.ui.about

import id.lcscam.app.i18n.tr
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.lcscam.app.BuildConfig
import id.lcscam.app.di.AppContainer
import id.lcscam.app.ui.components.KeyValue
import id.lcscam.app.ui.components.SectionTitle
import id.lcscam.app.ui.components.SettingsPage
import id.lcscam.app.ui.theme.Cine
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import id.lcscam.app.R

@Composable
fun AboutScreen(c: AppContainer, onBack: () -> Unit) = SettingsPage(tr("About", "Tentang"), onBack) {
    val version by c.streamController.ndiVersion.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val tier by c.billing.tier.collectAsStateWithLifecycle()
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp).clip(Cine.RLarge).background(Cine.Panel).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.layout.Box(Modifier.size(68.dp).clip(Cine.RMedium)
            .background(Brush.verticalGradient(listOf(Color(0xFF191D2A), Color(0xFF0A0D18))))) {
            // Adaptive-icon foreground keeps the logo inside the inner 2/3, so scale it up to fill the tile.
            Image(painterResource(R.mipmap.ic_launcher_foreground), null, Modifier.size(68.dp).scale(1.45f))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text("LCS Cam", style = Cine.title.copy(fontSize = 22.sp))
            Text(tr("Professional mobile broadcast camera", "Kamera broadcast mobile profesional"), style = Cine.caption)
            Text("Dibuat oleh Munawar Tamimi", color = Cine.Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp))
        }
    }
    SectionTitle(tr("Developer", "Pengembang"))
    KeyValue(tr("Developer", "Pengembang"), "Munawar Tamimi")
    KeyValue(tr("Active plan", "Paket aktif"), tier.label)
    Text("© ${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)} Munawar Tamimi. All rights reserved.",
        color = Cine.Dim, fontSize = 12.sp)
    SectionTitle("Privasi")
    Text("Kebijakan Privasi / Privacy Policy", color = Cine.Accent, fontSize = 14.sp,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.padding(vertical = 8.dp).clickable {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
        })
    SectionTitle("Build")
    KeyValue(tr("Version", "Versi"), "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
    KeyValue(tr("Build type", "Tipe build"), BuildConfig.BUILD_TYPE + if (BuildConfig.NDI_VALIDATION_BUILD) tr(" · CI validation (no NDI SDK)", " · validasi CI (tanpa NDI SDK)") else "")
    KeyValue("NDI® SDK runtime", version ?: tr("not loaded", "belum dimuat"))
    SectionTitle("NDI®")
    Text(tr("This application uses the NDI® SDK to send video and audio over IP. ",
        "Aplikasi ini memakai NDI® SDK untuk mengirim video dan audio lewat IP. ") +
        "NDI® is a registered trademark of Vizrt NDI AB.", color = Cine.Text, fontSize = 13.sp)
    Text("https://ndi.video/", color = Cine.Accent, fontSize = 14.sp, textDecoration = TextDecoration.Underline,
        modifier = Modifier.padding(vertical = 8.dp).clickable {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://ndi.video/")))
        })
    Text(tr("NDI Tools (Studio Monitor, Access Manager) for testing reception: https://ndi.video/tools/", "NDI Tools (Studio Monitor, Access Manager) untuk menguji penerimaan: https://ndi.video/tools/"),
        color = Cine.Dim, fontSize = 12.sp)
    SectionTitle(tr("Licences", "Lisensi"))
    Text(tr("The NDI SDK is licensed under the NDI SDK License Agreement and is not covered by this project's source licence. " +
        "Third-party notices for libndi are shipped by NDI in libndi_licenses.txt. " +
        "AndroidX and Kotlin libraries are licensed under the Apache License 2.0. " +
        "The Plus Jakarta Sans and Space Grotesk typefaces are licensed under the SIL Open Font License 1.1 (full text in the app's assets/licenses).",
        "NDI SDK dilisensikan di bawah NDI SDK License Agreement dan tidak termasuk lisensi kode sumber proyek ini. " +
        "Pemberitahuan pihak ketiga untuk libndi disertakan NDI di libndi_licenses.txt. " +
        "Library AndroidX dan Kotlin dilisensikan di bawah Apache License 2.0. " +
        "Huruf Plus Jakarta Sans dan Space Grotesk dilisensikan di bawah SIL Open Font License 1.1 (teks lengkap di assets/licenses aplikasi)."), color = Cine.Dim, fontSize = 12.sp)
}

const val PRIVACY_POLICY_URL = "https://wartamimi.github.io/ndi-camera-professional/privacy/"
