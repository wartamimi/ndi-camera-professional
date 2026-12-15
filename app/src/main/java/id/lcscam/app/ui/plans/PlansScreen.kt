package id.lcscam.app.ui.plans

import id.lcscam.app.i18n.tr
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.lcscam.app.BuildConfig
import id.lcscam.app.billing.BillingStatus
import id.lcscam.app.billing.Feature
import id.lcscam.app.billing.PlanCatalog
import id.lcscam.app.billing.PlanLimits
import id.lcscam.app.billing.Tier
import id.lcscam.app.di.AppContainer
import id.lcscam.app.ui.components.CineChip
import id.lcscam.app.ui.components.SectionTitle
import id.lcscam.app.ui.components.SettingsPage
import id.lcscam.app.ui.theme.Cine
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import id.lcscam.app.ui.components.Glyphs
import id.lcscam.app.ui.components.StatusPill

private fun Context.findActivity(): Activity? {
    var c = this
    while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }
    return null
}

/** What the Free plan is limited to, in plain language (mirrors [PlanLimits]). */
private fun freeLimits() = listOf(
    tr("Up to 720p 30 fps", "Maksimal 720p 30 fps"),
    tr("${PlanLimits.FREE_SESSION_MS / 60_000}-minute stream sessions, then it stops automatically",
        "Sesi stream ${PlanLimits.FREE_SESSION_MS / 60_000} menit, lalu berhenti otomatis"),
    tr("\"${PlanLimits.WATERMARK_TEXT}\" watermark on the NDI output", "Watermark \"${PlanLimits.WATERMARK_TEXT}\" pada output NDI"),
    tr("Mono audio, built-in microphone", "Audio mono, mikrofon internal"),
    tr("Default NDI source name", "Nama source NDI default"),
    tr("Main front/rear camera only", "Kamera utama depan/belakang saja"),
    tr("Automatic exposure, focus and white balance", "Exposure, fokus dan white balance otomatis"),
    tr("Stream stops when the app is closed / screen is off", "Stream berhenti saat app ditutup / layar mati"),
)

private fun tierTagline(t: Tier) = when (t) {
    Tier.PRO -> tr("Everything for production up to 1080p60: no time limit, no watermark, full manual control",
        "Semua untuk produksi hingga 1080p60: tanpa batas waktu, tanpa watermark, kontrol manual penuh")
    Tier.MAX -> tr("Every Pro feature plus 4K, pay once, keep forever", "Semua fitur Pro plus 4K, sekali bayar selamanya")
    Tier.FREE -> tr("Try all the NDI basics", "Coba semua dasar NDI")
}

@Composable
fun PlansScreen(c: AppContainer, onBack: () -> Unit) = SettingsPage(tr("Plans & Pricing", "Paket & Harga"), onBack) {
    val billing = c.billing
    val tier by billing.tier.collectAsStateWithLifecycle()
    val status by billing.status.collectAsStateWithLifecycle()
    val offers by billing.offers.collectAsStateWithLifecycle()
    val message by billing.message.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { billing.refresh() }

    Text(tr("Active plan: ${tier.label}", "Paket aktif: ${tier.label}"), style = Cine.body.copy(color = Cine.Accent, fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(start = 4.dp))
    when (val s = status) {
        BillingStatus.Connecting -> Text(tr("Connecting to Google Play…", "Menghubungkan ke Google Play…"), color = Cine.Dim, fontSize = 12.sp)
        is BillingStatus.Unavailable -> Text(tr("Google Play Billing unavailable: ${s.reason}", "Google Play Billing tidak tersedia: ${s.reason}"), color = Cine.Warn, fontSize = 12.sp)
        BillingStatus.Ready -> Unit
    }
    message?.let { m ->
        Text(m, color = Cine.Warn, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp).clickable { billing.clearMessage() })
    }

    PlanCard(title = "Free", tagline = tierTagline(Tier.FREE), current = tier == Tier.FREE) {
        freeLimits().forEach { Bullet(it, dim = true) }
    }

    Tier.entries.filter { it != Tier.FREE }.forEach { t ->
        val product = PlanCatalog.productFor(t)!!
        val tierOffers = offers.filter { it.tier == t }
        PlanCard(title = t.label, tagline = tierTagline(t), current = tier == t, featured = t == Tier.PRO) {
            val newHere = Feature.entries.filter { it.minTier == t }
            if (t == Tier.MAX) {
                Bullet(tr("Every Pro feature", "Semua fitur Pro"))
                newHere.forEach { Bullet(it.title) }
                Bullet(tr("No subscription: pay once, valid forever", "Tanpa langganan: bayar sekali, berlaku selamanya"))
            } else {
                newHere.forEach { Bullet(it.title) }
            }
            if (tierOffers.isEmpty()) {
                Text(tr("Price not yet available from Google Play (product \"${product.productId}\" is not active in Play Console " +
                    "or the app was not installed from Google Play). Suggested price: ${product.suggestedPrice}",
                    "Harga belum tersedia dari Google Play (produk \"${product.productId}\" belum aktif di Play Console " +
                    "atau app tidak diinstal dari Google Play). Harga yang disarankan: ${product.suggestedPrice}"),
                    color = Cine.Dim, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            } else if (!tier.atLeast(t)) {
                tierOffers.forEach { o ->
                    Button(
                        onClick = { ctx.findActivity()?.let { billing.launchPurchase(it, o) } },
                        colors = ButtonDefaults.buttonColors(containerColor = Cine.Accent),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(48.dp),
                    ) {
                        val period = when (o.periodLabel) {
                            "monthly" -> tr("/ month", "/ bulan"); "yearly" -> tr("/ year", "/ tahun"); "lifetime" -> tr("one-time", "sekali bayar"); else -> "/ ${o.periodLabel}"
                        }
                        Text("${o.formattedPrice} $period", color = Cine.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    SectionTitle(tr("Manage", "Kelola"))
    val restoring by billing.restoring.collectAsStateWithLifecycle()
    val restoreResult by billing.restoreResult.collectAsStateWithLifecycle()
    // Restore sits above the Play subscriptions button: it asks Google Play for this account's purchases.
    OutlinedButton(onClick = { billing.restorePurchases() }, enabled = !restoring, modifier = Modifier.fillMaxWidth().height(48.dp), border = BorderStroke(1.dp, Cine.Line)) {
        if (restoring) {
            CircularProgressIndicator(color = Cine.Accent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("Checking Google Play…", "Memeriksa Google Play…"), color = Cine.Dim)
        } else {
            Text(tr("Restore purchases", "Pulihkan pembelian"), color = Cine.Text)
        }
    }
    restoreResult?.let { r ->
        Text(r.text, color = if (r.restored) Cine.Ok else Cine.Warn, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
    OutlinedButton(onClick = {
        val uri = Uri.parse("https://play.google.com/store/account/subscriptions?package=${ctx.packageName}")
        ctx.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp), border = BorderStroke(1.dp, Cine.Line)) { Text(tr("Subscriptions on Play", "Langganan di Play"), color = Cine.Text) }
    Text(tr("Subscriptions renew automatically and can be cancelled any time in Google Play. Payment is handled by Google Play.",
        "Langganan diperpanjang otomatis dan bisa dibatalkan kapan saja di Google Play. Pembayaran ditangani oleh Google Play."),
        color = Cine.Dim, fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp))

    if (BuildConfig.DEBUG) {
        SectionTitle(tr("Debug: force plan (debug builds only)", "Debug: paksa paket (hanya build debug)"))
        Row {
            CineChip("PLAY", billing.debugOverride == null) { billing.debugOverride = null }
            Tier.entries.forEach { t -> CineChip(t.label, billing.debugOverride == t) { billing.debugOverride = t } }
        }
    }
}

@Composable
private fun PlanCard(title: String, tagline: String, current: Boolean, featured: Boolean = false, content: @Composable () -> Unit) {
    val shape = Cine.RLarge
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp).clip(shape)
            .background(if (featured) Brush.linearGradient(listOf(Color(0xFF3A2A0E), Color(0xFF17161A))) else Brush.linearGradient(listOf(Cine.Panel, Cine.Panel)))
            .border(1.5.dp, if (current) Cine.Accent else Color.Transparent, shape)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = Cine.title.copy(fontSize = 24.sp, color = if (featured) Cine.Accent else Cine.Text), modifier = Modifier.weight(1f))
            if (current) StatusPill(tr("Active", "Aktif"), Cine.Ok)
        }
        Text(tagline, style = Cine.body.copy(color = Cine.Dim), modifier = Modifier.padding(bottom = 8.dp))
        content()
    }
}

@Composable
private fun Bullet(text: String, dim: Boolean = false) {
    Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
        Icon(if (dim) Glyphs.Info else Glyphs.Check, null, tint = if (dim) Cine.Faint else Cine.Accent, modifier = Modifier.padding(top = 2.dp).size(14.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = Cine.body.copy(fontSize = 13.sp, color = if (dim) Cine.Dim else Cine.Text))
    }
}
