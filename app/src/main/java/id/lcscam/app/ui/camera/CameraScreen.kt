package id.lcscam.app.ui.camera

import id.lcscam.app.i18n.tr
import android.content.res.Configuration
import android.os.Build
import android.os.SystemClock
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.lcscam.app.BuildConfig
import id.lcscam.app.billing.Feature
import id.lcscam.app.billing.PlanLimits
import id.lcscam.app.billing.Tier
import id.lcscam.app.camera.ModeSelection
import id.lcscam.app.camera.OrientationMath
import id.lcscam.app.camera.ZoomRamp
import id.lcscam.app.domain.model.AntibandingMode
import id.lcscam.app.domain.model.CameraCapabilities
import id.lcscam.app.domain.model.CameraControlState
import id.lcscam.app.domain.model.CameraState
import id.lcscam.app.domain.model.CaptureTelemetry
import id.lcscam.app.domain.model.FocusMode
import id.lcscam.app.domain.model.LensFacing
import id.lcscam.app.domain.model.NdiStatus
import id.lcscam.app.domain.model.Transport
import id.lcscam.app.domain.model.WhiteBalanceMode
import id.lcscam.app.ui.components.AnalysisMask
import id.lcscam.app.ui.components.AudioMeter
import id.lcscam.app.ui.components.CineChip
import id.lcscam.app.ui.components.GuideOverlay
import id.lcscam.app.ui.components.Histogram
import id.lcscam.app.ui.components.InfoCell
import id.lcscam.app.ui.components.StatusPill
import id.lcscam.app.ui.theme.Cine
import kotlinx.coroutines.delay
import java.util.Locale

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import id.lcscam.app.ui.components.GlassIconButton
import id.lcscam.app.ui.components.GlassPill
import id.lcscam.app.ui.components.Glyphs
import id.lcscam.app.ui.components.ParamTile
import id.lcscam.app.ui.components.PrimaryButton
import id.lcscam.app.ui.components.glass

private enum class Panel { LENS, FOCUS, ISO, SHUTTER, WB, ZOOM, EV, TOOLS, STAB }

@Composable
fun CameraScreen(vm: CameraViewModel, onOpenSettings: () -> Unit, onOpenPlans: () -> Unit) {
    val camState by vm.cameraState.collectAsStateWithLifecycle()
    val caps by vm.capabilities.collectAsStateWithLifecycle()
    val tel by vm.telemetry.collectAsStateWithLifecycle()
    val ctl by vm.controls.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val limitReached by vm.sessionLimitReached.collectAsStateWithLifecycle()
    var panel by remember { mutableStateOf<Panel?>(null) }
    // Last opened panel, kept so the panel can animate out with its content.
    var lastPanel by remember { mutableStateOf(Panel.LENS) }
    val portrait = LocalConfiguration.current.orientation != Configuration.ORIENTATION_LANDSCAPE
    val hudHidden = settings.hudHidden
    val collapsed = settings.controlsCollapsed
    // Collapsing the controls also closes an open control panel.
    LaunchedEffect(collapsed) { if (collapsed) panel = null }

    DisposableEffect(Unit) {
        vm.onVisible(true)
        onDispose { vm.onVisible(false) }
    }

    val onSelect: (Panel) -> Unit = { p -> if (panel == p) panel = null else { panel = p; lastPanel = p } }
    val previewBox: @Composable (Modifier) -> Unit = { m ->
        Box(m) {
            PreviewArea(vm, caps, hudHidden)
            TopOverlay(vm, camState, hudHidden, onOpenSettings, onOpenPlans,
                Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)))
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                CameraStateBanner(camState, Modifier)
                AnimatedVisibility(panel == null && !hudHidden, enter = fadeIn(), exit = fadeOut()) {
                    ZoomPresets(vm, caps, ctl, Modifier.padding(bottom = if (portrait) 36.dp else 14.dp))
                }
                AnimatedVisibility(panel != null,
                    enter = fadeIn(tween(160)) + slideInVertically(tween(220)) { it / 3 },
                    exit = fadeOut(tween(120)) + slideOutVertically(tween(160)) { it / 3 }) {
                    ControlPanel(lastPanel, vm, caps, tel, ctl, settings.overlays, onOpenPlans,
                        onClose = { panel = null },
                        modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = if (portrait) 34.dp else 10.dp))
                }
            }
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (portrait) {
            Column(Modifier.fillMaxSize()) {
                previewBox(Modifier.weight(1f).fillMaxWidth())
                // The sheet overlaps the preview by its corner radius so the image runs under the curve.
                Box(Modifier.overlapTop(24.dp)) {
                    BottomSheet(vm, caps, ctl, panel, onSelect, collapsed)
                }
            }
        } else {
            Row(Modifier.fillMaxSize()) {
                previewBox(Modifier.weight(1f).fillMaxHeight())
                SideRail(vm, caps, ctl, panel, onSelect, collapsed)
            }
        }
    }

    if (limitReached) {
        AlertDialog(
            onDismissRequest = { vm.dismissSessionLimit() },
            containerColor = Cine.Panel,
            shape = Cine.RLarge,
            title = { Text(tr("Free session limit reached", "Batas sesi gratis tercapai"), style = Cine.title.copy(fontSize = 22.sp)) },
            text = {
                Text(tr("The Free version stops the stream after ${PlanLimits.FREE_SESSION_MS / 60_000} minutes. " +
                    "Start again, or upgrade to Pro or Max for unlimited streaming without a watermark.",
                    "Versi Free menghentikan stream setelah ${PlanLimits.FREE_SESSION_MS / 60_000} menit. " +
                    "Mulai lagi, atau upgrade ke Pro atau Max untuk streaming tanpa batas waktu dan tanpa watermark."),
                    style = Cine.body.copy(color = Cine.Dim))
            },
            confirmButton = { PrimaryButton(tr("See plans", "Lihat paket")) { vm.dismissSessionLimit(); onOpenPlans() } },
            dismissButton = { TextButton(onClick = { vm.dismissSessionLimit() }) { Text(tr("Close", "Tutup"), color = Cine.Dim) } },
        )
    }
}

/** Draws the element [by] higher than its slot and gives that height back to the element above. */
private fun Modifier.overlapTop(by: androidx.compose.ui.unit.Dp) = layout { measurable, constraints ->
    val px = by.roundToPx()
    val p = measurable.measure(constraints)
    layout(p.width, (p.height - px).coerceAtLeast(0)) { p.place(0, -px) }
}

/** Live state shared by the portrait sheet and the landscape rail. */
private class LiveUi(val live: Boolean, val canStart: Boolean, val busy: Boolean)

@Composable
private fun rememberLiveUi(vm: CameraViewModel): LiveUi {
    val ndi by vm.ndiStatus.collectAsStateWithLifecycle()
    val live = ndi is NdiStatus.SourceActive || ndi is NdiStatus.SenderInitialized
    val canStart = ndi is NdiStatus.LibraryReady || ndi is NdiStatus.TransmissionStopped || ndi is NdiStatus.SenderError
    return LiveUi(live, canStart, !live && !canStart)
}

@Composable
private fun rememberElapsed(vm: CameraViewModel): Long {
    val stats by vm.stats.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(stats.running) { while (stats.running) { now = SystemClock.elapsedRealtime(); delay(500) } }
    return if (stats.running) ((now - stats.startedAtElapsedMs) / 1000).coerceAtLeast(0) else 0
}

private fun hms(sec: Long) = if (sec >= 3600) String.format(Locale.US, "%d:%02d:%02d", sec / 3600, (sec / 60) % 60, sec % 60)
    else String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60)

/** Status pills floating over the top of the preview. */
@Composable
private fun TopOverlay(vm: CameraViewModel, camState: CameraState, hidden: Boolean, onOpenSettings: () -> Unit, onOpenPlans: () -> Unit, modifier: Modifier) {
    val ndi by vm.ndiStatus.collectAsStateWithLifecycle()
    val net by vm.network.collectAsStateWithLifecycle()
    val health by vm.health.collectAsStateWithLifecycle()
    val tier by vm.tier.collectAsStateWithLifecycle()
    val elapsed = rememberElapsed(vm)
    val free = rememberFreeRemaining(vm)
    val mode = (camState as? CameraState.Running)?.mode

    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            when (val s = ndi) {
                is NdiStatus.SourceActive -> {
                    val pulse by rememberInfiniteTransition(label = "tally").animateFloat(1f, 0.35f,
                        infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "dot")
                    val label = when {
                        s.onProgram -> "ON AIR"
                        s.onPreview -> "PREVIEW"
                        else -> "LIVE"
                    }
                    GlassPill("$label  ${hms(elapsed)}", dot = Color.White.copy(alpha = pulse),
                        container = if (s.onPreview && !s.onProgram) Cine.Ok else Cine.Rec, contentColor = Color.White)
                    if (!hidden) GlassPill(tr("${s.connections} receiver" + if (s.connections == 1) "" else "s", "${s.connections} penerima"))
                }
                else -> if (!hidden) {
                    val (txt, col) = ndiPill(s)
                    GlassPill(txt, dot = col)
                }
            }
            Spacer(Modifier.weight(1f))
            val batt = "${health.batteryPercent ?: "--"}%"
            val temp = health.batteryTempC?.let { String.format(Locale.US, "  %.0f°C", it) } ?: ""
            if (!hidden) GlassPill(batt + temp, contentColor = if (health.throttling) Cine.Warn else Cine.Text)
            GlassIconButton(if (hidden) Glyphs.Eye else Glyphs.EyeOff,
                if (hidden) tr("Show overlay", "Tampilkan overlay") else tr("Hide overlay", "Sembunyikan overlay")) { vm.setHudHidden(!hidden) }
            GlassIconButton(Glyphs.Sliders, tr("Settings", "Pengaturan"), onClick = onOpenSettings)
        }
        if (!hidden) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            mode?.let { GlassPill("${it.resolution.label} · ${it.fps}") }
            val netText = when (net.transport) {
                Transport.WIFI -> "Wi-Fi"
                Transport.ETHERNET -> "Ethernet"
                Transport.NONE -> tr("Offline", "Offline")
                else -> tr("Cellular", "Seluler")
            }
            GlassPill(netText, dot = if (net.connected && (net.transport == Transport.WIFI || net.transport == Transport.ETHERNET)) Cine.Ok else Cine.Rec)
            if (health.thermalStatus > 0) GlassPill(health.thermalLabel.lowercase().replaceFirstChar { it.uppercase() },
                dot = if (health.throttling) Cine.Rec else Cine.Warn)
            Spacer(Modifier.weight(1f))
            if (tier == Tier.FREE) {
                GlassPill(free ?: "Free", container = Cine.Accent, contentColor = Color(0xFF111111), onClick = onOpenPlans)
            } else {
                GlassPill(tier.label, contentColor = Cine.Accent, onClick = onOpenPlans)
            }
        }
    }
}

/** Quick zoom presets floating above the sheet (hidden when a control panel is open). */
@Composable
private fun ZoomPresets(vm: CameraViewModel, caps: CameraCapabilities?, c: CameraControlState, modifier: Modifier) {
    val r = caps?.zoomRange ?: return
    if (r.upper <= r.lower) return
    val ramping by vm.zoomRamping.collectAsStateWithLifecycle()
    val presets = listOf(r.lower, 1f, 2f, 3f, 5f).filter { it in r.lower..r.upper }.distinct()
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        presets.forEach { z ->
            val on = !ramping && kotlin.math.abs(c.zoom - z) < 0.05f
            val label = if (z < 1f) String.format(Locale.US, ".%d", Math.round(z * 10)) else if (z % 1f == 0f) "${z.toInt()}x" else String.format(Locale.US, "%.1fx", z)
            Box(
                Modifier.size(if (on) 44.dp else 38.dp).then(if (on) Modifier.clip(CircleShape).background(Cine.Text) else Modifier.glass(CircleShape))
                    .clickable { vm.zoomTo(z) },
                contentAlignment = Alignment.Center,
            ) {
                Text(if (on) String.format(Locale.US, "%.1fx", c.zoom) else label, fontFamily = Cine.Display, fontWeight = FontWeight.Bold,
                    fontSize = if (on) 12.sp else 11.sp, color = if (on) Color(0xFF111111) else Cine.Text)
            }
        }
    }
}

/** Parameter tiles. Shown as a scrolling row (portrait) or a grid (landscape). */
@Composable
private fun paramTiles(vm: CameraViewModel, caps: CameraCapabilities?, c: CameraControlState, active: Panel?, onSelect: (Panel) -> Unit): List<@Composable (Modifier) -> Unit> {
    vm.tier.collectAsStateWithLifecycle().value // recompose lock icons when the plan changes
    val t by vm.telemetry.collectAsStateWithLifecycle()
    val noExp = !vm.has(Feature.MANUAL_EXPOSURE)
    val manualExp = !c.autoExposure
    return listOf(
        { m -> ParamTile(tr("LENS", "LENSA"), lensShort(caps), active == Panel.LENS, caps != null, m) { onSelect(Panel.LENS) } },
        { m -> ParamTile("ISO", if (c.autoExposure) "A ${t.iso ?: ""}".trim() else c.iso.toString(), active == Panel.ISO, caps?.manualIsoAvailable == true, m,
            locked = noExp, manual = manualExp) { onSelect(Panel.ISO) } },
        { m -> ParamTile("SHUTTER", if (c.autoExposure) (t.exposureTimeNs?.let { "A " + ModeSelection.shutterLabel(it) } ?: "AUTO") else ModeSelection.shutterLabel(c.exposureTimeNs),
            active == Panel.SHUTTER, caps?.manualShutterAvailable == true, m, locked = noExp, manual = manualExp) { onSelect(Panel.SHUTTER) } },
        { m -> ParamTile("WB", if (c.whiteBalanceMode == WhiteBalanceMode.KELVIN) "${c.kelvin}K" else c.awbPreset.label.take(8), active == Panel.WB,
            caps != null && (caps.awbPresets.size > 1 || caps.manualPostProcessing), m, manual = c.whiteBalanceMode == WhiteBalanceMode.KELVIN || c.awbLock) { onSelect(Panel.WB) } },
        { m -> ParamTile(tr("FOCUS", "FOKUS"), when (c.focusMode) { FocusMode.CONTINUOUS -> "AF-C"; FocusMode.AUTO_LOCKED -> "AF-L"; FocusMode.MANUAL -> "MF" },
            active == Panel.FOCUS, caps != null && (caps.autofocusAvailable || caps.manualFocusAvailable), m, manual = c.focusMode != FocusMode.CONTINUOUS) { onSelect(Panel.FOCUS) } },
        { m -> ParamTile("EV", if (caps != null && caps.exposureCompensationStep > 0f) String.format(Locale.US, "%+.1f", c.exposureCompensation * caps.exposureCompensationStep) else "--",
            active == Panel.EV, caps?.exposureCompensationRange != null && c.autoExposure, m, locked = noExp, manual = c.exposureCompensation != 0 || c.aeLock) { onSelect(Panel.EV) } },
        { m -> ParamTile("ZOOM", String.format(Locale.US, "%.1fx", c.zoom), active == Panel.ZOOM, caps != null && caps.zoomRange.upper > caps.zoomRange.lower, m) { onSelect(Panel.ZOOM) } },
        { m -> ParamTile("STAB", listOfNotNull(if (c.ois && caps?.oisAvailable == true) "OIS" else null,
            if (c.eis && caps?.eisAvailable == true) "EIS" else null).joinToString("+").ifEmpty { "OFF" }, active == Panel.STAB, caps != null, m) { onSelect(Panel.STAB) } },
        { m -> ParamTile(tr("VIEW", "TAMPILAN"), tr("Tools", "Alat"), active == Panel.TOOLS, true, m) { onSelect(Panel.TOOLS) } },
        { m -> ParamTile(tr("TORCH", "SENTER"), if (c.torch) tr("ON", "NYALA") else tr("OFF", "MATI"), false, caps?.flashAvailable == true, m, manual = c.torch) { vm.setTorch(!c.torch) } },
    )
}

/** Short lens name for a tile: focal length when known ("24mm"), else front/rear. */
private fun lensShort(caps: CameraCapabilities?): String {
    val l = caps?.lens ?: return "--"
    l.focalLengthsMm.firstOrNull()?.let { return String.format(Locale.US, "%.0fmm", it) }
    return if (l.facing == LensFacing.FRONT) tr("Front", "Depan") else tr("Rear", "Belakang")
}

/** Round start/stop button. Idle: red disc. Live: red rounded square inside a white ring. */
@Composable
private fun LiveButton(vm: CameraViewModel, ui: LiveUi, size: androidx.compose.ui.unit.Dp = 80.dp) {
    val inner by animateDpAsState(if (ui.live) size * 0.36f else size * 0.74f, tween(220), label = "inner")
    val corner by animateDpAsState(if (ui.live) 8.dp else size * 0.37f, tween(220), label = "corner")
    val color by animateColorAsState(if (ui.busy) Cine.Faint else Cine.Rec, label = "rec")
    Box(
        Modifier.size(size).clip(CircleShape).border(4.dp, Color.White.copy(alpha = if (ui.busy) 0.4f else 1f), CircleShape)
            .clickable(enabled = ui.live || ui.canStart, onClickLabel = if (ui.live) tr("Stop stream", "Hentikan stream") else tr("Start stream", "Mulai stream")) {
                if (ui.live) vm.stop() else vm.start()
            }
            .semantics { contentDescription = if (ui.live) tr("Stop stream", "Hentikan stream") else tr("Start stream", "Mulai stream") },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(inner).clip(RoundedCornerShape(corner)).background(color))
    }
}

/** Mute toggle; the live input level fills the button from the bottom, red when clipping. */
@Composable
private fun MicButton(vm: CameraViewModel, size: androidx.compose.ui.unit.Dp) {
    val levels by vm.audioLevels.collectAsStateWithLifecycle()
    val audioState by vm.audioState.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    var m by remember { mutableStateOf(vm.c.audioEngine.currentConfig().muted) }
    val capturing = audioState is id.lcscam.app.domain.model.AudioState.Capturing
    val peak = levels.peakDb.maxOrNull() ?: -120f
    val target = if (m || !capturing) 0f else ((peak + 60f) / 60f).coerceIn(0f, 1f)
    val level by animateFloatAsState(target, tween(90), label = "level")
    val enabled = settings.audioEnabled
    Box(
        Modifier.size(size).clip(CircleShape).background(if (m) Cine.Rec.copy(alpha = 0.22f) else Cine.GlassHi)
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(enabled = enabled) { m = !m; vm.setMuted(m) }
            .semantics { contentDescription = if (m) tr("Unmute", "Nyalakan mikrofon") else tr("Mute", "Bisukan") },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(level)
            .background(if (levels.clipped) Cine.Rec.copy(alpha = 0.55f) else Cine.Ok.copy(alpha = 0.45f)))
        Icon(if (m) Glyphs.MicOff else Glyphs.Mic, null, tint = if (m) Cine.Rec else if (capturing) Cine.Text else Cine.Dim,
            modifier = Modifier.size(size * 0.44f))
    }
}

/** Opens the other-facing camera, or the lens panel when there is nothing to switch to. */
private fun switchCamera(vm: CameraViewModel, caps: CameraCapabilities?, onSelect: (Panel) -> Unit) {
    val cur = caps?.lens
    val other = vm.lenses.value.firstOrNull { it.facing != cur?.facing && vm.lensAllowed(it) }
    if (other != null) vm.selectLens(other) else onSelect(Panel.LENS)
}

/** One-line stream numbers + the most relevant warning. */
@Composable
private fun StreamReadout(vm: CameraViewModel, modifier: Modifier = Modifier, center: Boolean = true) {
    val ndi by vm.ndiStatus.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val warnings by vm.warnings.collectAsStateWithLifecycle()
    val lag by vm.lagReport.collectAsStateWithLifecycle()
    val rx = (ndi as? NdiStatus.SourceActive)?.connections ?: 0
    val settings by vm.settings.collectAsStateWithLifecycle()
    val name = when (val s = ndi) {
        is NdiStatus.SourceActive -> s.sourceName
        is NdiStatus.SenderInitialized -> s.sourceName
        else -> settings.sourceName
    }
    Column(modifier, horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val st = Cine.caption.copy(fontWeight = FontWeight.Medium)
        Text(
            "$name  ·  " + String.format(Locale.US, "%.0f fps  ·  %.0f Mbps  ·  %d RX  ·  ", stats.currentFps, stats.txBitsPerSecond / 1e6, rx) +
                tr("${stats.totalDropped} dropped", "${stats.totalDropped} drop"),
            style = st.copy(color = if (stats.totalDropped > 0) Cine.Warn else Cine.Dim),
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
        )
        val detail = when (val s = ndi) {
            is NdiStatus.SdkNotInstalled -> s.detail
            is NdiStatus.InitFailed -> s.detail
            is NdiStatus.SenderError -> s.detail
            else -> null
        }
        val msg = detail ?: warnings.firstOrNull()?.message ?: lag.firstOrNull()
        if (msg != null) {
            val col = if (detail != null) Cine.Rec else Cine.Warn
            Row(
                Modifier.clip(Cine.RMedium).background(col.copy(alpha = 0.12f)).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Glyphs.Warning, null, tint = col, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(8.dp))
                Text(msg, color = col, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Portrait: frosted sheet with parameter tiles, live button, audio and stream readout. Drag down to collapse it to the live button only, drag up (or tap the handle) to expand. */
@Composable
private fun BottomSheet(
    vm: CameraViewModel, caps: CameraCapabilities?, c: CameraControlState, active: Panel?,
    onSelect: (Panel) -> Unit, collapsed: Boolean,
) {
    val ui = rememberLiveUi(vm)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val threshold = with(density) { 36.dp.toPx() }
    var drag by remember { mutableStateOf(0f) }
    val dragState = rememberDraggableState { d -> drag += d }
    Column(
        Modifier.fillMaxWidth().clip(Cine.RSheet).background(Cine.Panel)
            .draggable(dragState, Orientation.Vertical,
                onDragStarted = { drag = 0f },
                onDragStopped = {
                    if (drag > threshold && !collapsed) vm.setControlsCollapsed(true)
                    else if (drag < -threshold && collapsed) vm.setControlsCollapsed(false)
                    drag = 0f
                })
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(bottom = 12.dp)
            .animateContentSize(tween(220)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SheetHandle(collapsed) { vm.setControlsCollapsed(!collapsed) }
        if (!collapsed) TileGrid(paramTiles(vm, caps, c, active, onSelect), columns = 5, Modifier.padding(horizontal = 12.dp))
        // Switch camera, live and mic stay available when the sheet is collapsed.
        Row(Modifier.fillMaxWidth().padding(horizontal = 32.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                GlassIconButton(Glyphs.SwitchCamera, tr("Switch camera", "Ganti kamera"), size = 52.dp, container = Cine.GlassHi,
                    enabled = caps != null) { switchCamera(vm, caps, onSelect) }
            }
            LiveButton(vm, ui, 76.dp)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { MicButton(vm, 52.dp) }
        }
        if (!collapsed) StreamReadout(vm, Modifier.fillMaxWidth().padding(horizontal = 16.dp))
    }
}

/** Grab handle at the top of the sheet; tapping it toggles the sheet. */
@Composable
private fun SheetHandle(collapsed: Boolean, onToggle: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(26.dp)
            .clickable(onClickLabel = if (collapsed) tr("Show controls", "Tampilkan kontrol") else tr("Hide controls", "Sembunyikan kontrol"),
                onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.width(40.dp).height(5.dp).clip(Cine.RPill).background(Cine.Faint))
    }
}

/** Equal-width tiles laid out in rows of [columns]. */
@Composable
private fun TileGrid(tiles: List<@Composable (Modifier) -> Unit>, columns: Int, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        tiles.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { it(Modifier.weight(1f)) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Landscape: rail on the right with the same controls stacked vertically; collapses to the live button only. */
@Composable
private fun SideRail(
    vm: CameraViewModel, caps: CameraCapabilities?, c: CameraControlState, active: Panel?,
    onSelect: (Panel) -> Unit, collapsed: Boolean,
) {
    val ui = rememberLiveUi(vm)
    Column(
        Modifier.animateContentSize(tween(220)).width(if (collapsed) 108.dp else 232.dp).fillMaxHeight().background(Cine.Panel)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            GlassIconButton(if (collapsed) Glyphs.ChevronLeft else Glyphs.ChevronRight,
                if (collapsed) tr("Show controls", "Tampilkan kontrol") else tr("Hide controls", "Sembunyikan kontrol"),
                size = 36.dp, container = Cine.GlassHi) { vm.setControlsCollapsed(!collapsed) }
        }
        if (collapsed) {
            Spacer(Modifier.weight(1f))
            GlassIconButton(Glyphs.SwitchCamera, tr("Switch camera", "Ganti kamera"), size = 44.dp, container = Cine.GlassHi,
                enabled = caps != null) { switchCamera(vm, caps, onSelect) }
            LiveButton(vm, ui, 72.dp)
            MicButton(vm, 44.dp)
            Spacer(Modifier.weight(1f))
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TileGrid(paramTiles(vm, caps, c, active, onSelect), columns = 3)
                StreamReadout(vm, Modifier.fillMaxWidth().padding(top = 6.dp), center = false)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                GlassIconButton(Glyphs.SwitchCamera, tr("Switch camera", "Ganti kamera"), size = 44.dp, container = Cine.GlassHi,
                    enabled = caps != null) { switchCamera(vm, caps, onSelect) }
                LiveButton(vm, ui, 72.dp)
                MicButton(vm, 44.dp)
            }
        }
    }
}

fun ndiPill(s: NdiStatus): Pair<String, Color> = when (s) {
    is NdiStatus.SdkNotInstalled -> tr("NDI SDK missing", "NDI SDK tidak ada") to Cine.Rec
    is NdiStatus.InitFailed -> tr("NDI failed to load", "NDI gagal dimuat") to Cine.Rec
    is NdiStatus.LibraryReady -> tr("NDI ready", "NDI siap") to Cine.Dim
    is NdiStatus.SenderInitialized -> tr("NDI sender up", "NDI sender aktif") to Cine.Warn
    is NdiStatus.SourceActive -> when {
        s.onProgram -> "ON AIR" to Cine.Rec
        s.onPreview -> "PREVIEW" to Cine.Ok
        else -> "LIVE · ${s.connections} RX" to Cine.Accent
    }
    NdiStatus.TransmissionStopped -> tr("NDI stopped", "NDI berhenti") to Cine.Dim
    is NdiStatus.SenderError -> tr("NDI error", "NDI gagal") to Cine.Rec
}

@Composable
private fun rememberFreeRemaining(vm: CameraViewModel): String? {
    val stats by vm.stats.collectAsStateWithLifecycle()
    val tier by vm.tier.collectAsStateWithLifecycle()
    val limit = PlanLimits.sessionLimitMs(tier) ?: return null
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(stats.running) { while (stats.running) { now = SystemClock.elapsedRealtime(); delay(500) } }
    if (!stats.running) return "FREE ${limit / 60_000} MIN"
    val left = ((limit - (now - stats.startedAtElapsedMs)) / 1000).coerceAtLeast(0)
    return String.format(Locale.US, tr("FREE %02d:%02d LEFT", "FREE SISA %02d:%02d"), left / 60, left % 60)
}

/** Compact NDI output strip for the vertical layout: status, start/stop, key stats, audio. */

@Composable
private fun PreviewArea(vm: CameraViewModel, caps: CameraCapabilities?, hudHidden: Boolean) {
    val previewSize by vm.previewSize.collectAsStateWithLifecycle()
    val rawSettings by vm.settings.collectAsStateWithLifecycle()
    val tier by vm.tier.collectAsStateWithLifecycle()
    val gated = if (Feature.PRO_OVERLAYS.availableIn(tier)) rawSettings
        else rawSettings.copy(overlays = rawSettings.overlays.copy(zebra = false, peaking = false, safeAreas = false, histogram = false))
    // Clean view: guides and histogram go away; zebra/peaking stay (exposure and focus aids, toggled in Tools).
    val settings = if (!hudHidden) gated
        else gated.copy(overlays = gated.overlays.copy(thirds = false, crosshair = false, safeAreas = false, histogram = false))
    val overlay by vm.overlay.collectAsStateWithLifecycle()
    val tel by vm.telemetry.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val config = LocalConfiguration.current
    val displayRotation = remember(config) {
        val r = displayRotationOf(context)
        when (r) { Surface.ROTATION_90 -> 90; Surface.ROTATION_180 -> 180; Surface.ROTATION_270 -> 270; else -> 0 }
    }
    val front = caps?.lens?.facing == LensFacing.FRONT
    val rotation = OrientationMath.previewRotation(caps?.sensorOrientation ?: 90, displayRotation, front)
    val swap = rotation == 90 || rotation == 270
    val aspect = if (swap) previewSize.height.toFloat() / previewSize.width else previewSize.width.toFloat() / previewSize.height
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var focusAt by remember { mutableLongStateOf(0L) }
    LaunchedEffect(focusAt) { if (focusAt != 0L) { delay(2500); focusPoint = null } }
    val controls by vm.controls.collectAsStateWithLifecycle()
    val currentZoom by rememberUpdatedState(controls.zoom)
    var pinching by remember { mutableStateOf(false) }
    var pinchEndedAt by remember { mutableLongStateOf(0L) }
    LaunchedEffect(pinchEndedAt) { if (pinchEndedAt != 0L) { delay(900); pinchEndedAt = 0L } }
    val canZoom = caps != null && caps.zoomRange.upper > caps.zoomRange.lower

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(Modifier.aspectRatio(aspect).background(Color.Black)) {
            androidx.compose.runtime.key(previewSize) {
                AndroidView(
                    factory = { ctx ->
                        SurfaceView(ctx).apply {
                            holder.setFixedSize(previewSize.width, previewSize.height)
                            holder.addCallback(object : SurfaceHolder.Callback {
                                override fun surfaceCreated(h: SurfaceHolder) {}
                                override fun surfaceChanged(h: SurfaceHolder, format: Int, w: Int, hgt: Int) {
                                    if (w == previewSize.width && hgt == previewSize.height) vm.c.cameraEngine.setPreviewSurface(h.surface)
                                }
                                override fun surfaceDestroyed(h: SurfaceHolder) { vm.c.cameraEngine.detachPreviewBlocking(h.surface) }
                            })
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (settings.overlays.zebra || settings.overlays.peaking) AnalysisMask(overlay, rotation, front)
            val afColor = when (tel.afState) { 2, 4 -> Cine.Ok; 5, 6 -> Cine.Rec; else -> Color.White }
            GuideOverlay(settings.overlays, focusPoint, afColor,
                Modifier.pointerInput(canZoom) {
                    // Two-finger pinch = zoom (Camera2 zoom ratio / crop region via the engine).
                    // Runs in the Initial pass and consumes the events, so a pinch never also
                    // triggers tap-to-focus underneath.
                    if (!canZoom) return@pointerInput
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        var startZoom = 0f
                        var startSpan = 0f
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.isEmpty()) break
                            if (pressed.size < 2) { startSpan = 0f; continue }
                            val span = (pressed[0].position - pressed[1].position).getDistance()
                            if (startSpan <= 0f) {
                                // Second finger down (or a finger replaced): restart from the current zoom.
                                startSpan = span; startZoom = currentZoom; pinching = true
                            } else if (span > 0f) {
                                vm.pinchZoom(startZoom, span / startSpan)
                            }
                            event.changes.forEach { it.consume() }
                        }
                        if (pinching) { pinching = false; pinchEndedAt = SystemClock.elapsedRealtime() }
                    }
                }.pointerInput(rotation, front, caps) {
                    detectTapGestures(
                        onTap = { o ->
                            if (caps?.autofocusAvailable == true) {
                                val (sx, sy) = OrientationMath.displayToSensor(o.x / size.width, o.y / size.height, rotation, front)
                                vm.focusAt(sx, sy, lock = false)
                                focusPoint = o; focusAt = SystemClock.elapsedRealtime()
                            }
                        },
                        onLongPress = { o ->
                            if (caps?.autofocusAvailable == true) {
                                val (sx, sy) = OrientationMath.displayToSensor(o.x / size.width, o.y / size.height, rotation, front)
                                vm.focusAt(sx, sy, lock = true)
                                focusPoint = o; focusAt = SystemClock.elapsedRealtime()
                            }
                        },
                    )
                })
            if (pinching || pinchEndedAt != 0L) {
                Text(String.format(Locale.US, "%.1fx", controls.zoom), color = Color.White, fontFamily = Cine.Display,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.Center).background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp))
            }
            if (settings.overlays.histogram) {
                Histogram(overlay, Modifier.align(Alignment.CenterEnd).padding(10.dp).clip(Cine.RSmall).size(width = 128.dp, height = 56.dp))
            }
            if (BuildConfig.NDI_VALIDATION_BUILD) {
                Text(tr("CI VALIDATION BUILD · NO NDI SDK", "BUILD VALIDASI CI · TANPA NDI SDK"), color = Cine.Rec, fontFamily = Cine.Display, fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.Center).clip(Cine.RSmall).background(Color.Black.copy(alpha = 0.6f)).padding(8.dp))
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun displayRotationOf(context: android.content.Context): Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) context.display?.rotation ?: Surface.ROTATION_0
    else context.getSystemService(android.view.WindowManager::class.java).defaultDisplay.rotation

@Composable
private fun CameraStateBanner(state: CameraState, modifier: Modifier) {
    val text = when (state) {
        is CameraState.Error -> state.message
        is CameraState.Disconnected -> state.reason
        CameraState.PermissionRequired -> tr("Camera permission required", "Izin kamera diperlukan")
        CameraState.Opening -> tr("Opening camera…", "Membuka kamera…")
        else -> null
    } ?: return
    Text(text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium,
        modifier = modifier.padding(12.dp).clip(Cine.RMedium).background(Cine.Rec.copy(alpha = 0.85f)).padding(horizontal = 14.dp, vertical = 10.dp))
}


@Composable
private fun ControlPanel(
    panel: Panel, vm: CameraViewModel, caps: CameraCapabilities?, t: CaptureTelemetry, c: CameraControlState,
    overlays: id.lcscam.app.settings.OverlaySettings, onOpenPlans: () -> Unit,
    onClose: () -> Unit, modifier: Modifier = Modifier,
) {
    val lenses by vm.lenses.collectAsStateWithLifecycle()
    vm.tier.collectAsStateWithLifecycle().value
    if (caps == null) return
    val noExp = !vm.has(Feature.MANUAL_EXPOSURE)
    val noMf = !vm.has(Feature.MANUAL_FOCUS)
    val noWb = !vm.has(Feature.MANUAL_WB)
    val noOv = !vm.has(Feature.PRO_OVERLAYS)
    /** Runs [action] when [locked] is false, otherwise opens the plans screen. */
    fun gate(locked: Boolean, action: () -> Unit): () -> Unit = { if (locked) onOpenPlans() else action() }
    Column(modifier.fillMaxWidth().glass(Cine.RLarge, strong = true).padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 10.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(panelTitle(panel), style = Cine.body.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
            GlassIconButton(Glyphs.Close, tr("Close", "Tutup"), size = 32.dp, container = Cine.GlassHi, onClick = onClose)
        }
        val chipRow: @Composable (content: @Composable () -> Unit) -> Unit = { content ->
            Row(Modifier.horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) { content() }
        }
        when (panel) {
            Panel.LENS -> {
                chipRow {
                    lenses.forEach { l ->
                        val lk = !vm.lensAllowed(l)
                        CineChip(l.label, caps.lens?.key == l.key, locked = lk, onClick = gate(lk) { vm.selectLens(l) })
                    }
                }
                val modes = caps.modes.orEmpty()
                val cur = (vm.cameraState.value as? CameraState.Running)?.mode
                // Resolution and frame rate are chosen separately; only combinations the
                // camera verified are reachable, the other value adapts when needed.
                chipRow {
                    ModeSelection.resolutions(modes).forEach { r ->
                        val target = ModeSelection.modeForResolution(modes, cur, r)
                        val lk = target == null || !vm.modeAllowed(target)
                        CineChip(r.label, cur?.resolution == r, locked = lk,
                            onClick = gate(lk) { target?.let { vm.selectMode(it) } })
                    }
                }
                chipRow {
                    ModeSelection.frameRates(modes).forEach { f ->
                        val target = ModeSelection.modeForFps(modes, cur, f)
                        val lk = target == null || !vm.modeAllowed(target)
                        CineChip("$f fps", cur?.fps == f, locked = lk,
                            onClick = gate(lk) { target?.let { vm.selectMode(it) } })
                    }
                }
            }
            Panel.FOCUS -> {
                chipRow {
                    CineChip("AF-C", c.focusMode == FocusMode.CONTINUOUS, caps.autofocusAvailable == true) { vm.setFocusMode(FocusMode.CONTINUOUS) }
                    CineChip("AF LOCK", c.focusMode == FocusMode.AUTO_LOCKED, caps.autofocusAvailable == true, locked = noMf,
                        onClick = gate(noMf) { vm.setFocusMode(FocusMode.AUTO_LOCKED) })
                    CineChip("MF", c.focusMode == FocusMode.MANUAL, caps.manualFocusAvailable == true, locked = noMf,
                        onClick = gate(noMf) { vm.setFocusMode(FocusMode.MANUAL) })
                    Text(tr("  Tap preview: focus · Long-press: focus lock", "  Ketuk preview: fokus · Tekan lama: kunci fokus"), style = Cine.label)
                }
                if (caps.manualFocusAvailable == true && !noMf) {
                    LabeledSlider("FOCUS ${if (c.focusDistanceDiopters <= 0.01f) "∞" else String.format(Locale.US, "%.2fm", 1f / c.focusDistanceDiopters)}",
                        c.focusDistanceDiopters, 0f..caps.minFocusDistanceDiopters, enabled = c.focusMode == FocusMode.MANUAL) { vm.setFocusDistance(it) }
                }
            }
            Panel.ISO -> {
                chipRow {
                    CineChip("AUTO", c.autoExposure, locked = noExp, onClick = gate(noExp) { vm.setManualExposure(!c.autoExposure) })
                    val r = caps.isoRange
                    if (r != null) ModeSelection.isoStops(r.lower, r.upper).forEach { iso ->
                        CineChip(iso.toString(), !c.autoExposure && c.iso == iso, caps.manualIsoAvailable, locked = noExp,
                            onClick = gate(noExp) { vm.setManualExposure(true); vm.setIso(iso) })
                    }
                }
            }
            Panel.SHUTTER -> {
                val fps = (vm.cameraState.value as? CameraState.Running)?.mode?.fps ?: 30
                chipRow {
                    CineChip("AUTO", c.autoExposure, locked = noExp, onClick = gate(noExp) { vm.setManualExposure(!c.autoExposure) })
                    val r = caps.exposureTimeRangeNs
                    if (r != null) ModeSelection.shutterStops(r.lower, minOf(r.upper, 1_000_000_000L / fps)).forEach { ns ->
                        CineChip("${ModeSelection.shutterLabel(ns)} ${ModeSelection.shutterAngle(ns, fps)}°", !c.autoExposure && c.exposureTimeNs == ns,
                            caps.manualShutterAvailable, locked = noExp, onClick = gate(noExp) { vm.setManualExposure(true); vm.setShutter(ns) })
                    }
                }
            }
            Panel.WB -> {
                chipRow {
                    caps.awbPresets?.forEach { p ->
                        CineChip(p.label, c.whiteBalanceMode == WhiteBalanceMode.PRESET && c.awbPreset == p) { vm.setAwbPreset(p) }
                    }
                    CineChip("AWB LOCK", c.awbLock, caps.awbLockAvailable == true && c.whiteBalanceMode == WhiteBalanceMode.PRESET,
                        locked = noWb, onClick = gate(noWb) { vm.setAwbLock(!c.awbLock) })
                }
                if (noWb) {
                    LockedNote(tr("Kelvin, tint and AWB lock need the Pro plan or higher.", "Kelvin, tint dan kunci AWB butuh paket Pro atau lebih tinggi."), onOpenPlans)
                } else if (caps.manualWhiteBalanceKelvinAvailable == true) {
                    LabeledSlider(tr("KELVIN ~${c.kelvin}K (approx.)", "KELVIN ~${c.kelvin}K (perkiraan)"), c.kelvin.toFloat(), 2000f..10000f) { vm.setKelvin((it / 50).toInt() * 50) }
                    LabeledSlider(String.format(Locale.US, "TINT %+.2f", c.tint), c.tint, -1f..1f,
                        enabled = c.whiteBalanceMode == WhiteBalanceMode.KELVIN) { vm.setTint(it) }
                } else {
                    Text(tr("Manual Kelvin needs MANUAL_POST_PROCESSING, which this camera does not report.", "Kelvin manual butuh MANUAL_POST_PROCESSING, yang tidak dilaporkan kamera ini."), style = Cine.label)
                }
            }
            Panel.ZOOM -> {
                val r = caps.zoomRange
                if (r != null) {
                    val ramping by vm.zoomRamping.collectAsStateWithLifecycle()
                    val settings by vm.settings.collectAsStateWithLifecycle()
                    val sec = settings.zoomDurationSec
                    // Duration of every zoom move started from this panel (presets, IN, OUT).
                    chipRow {
                        Text(tr("  SPEED ", "  DURASI "), style = Cine.label)
                        ZoomRamp.DURATIONS_SEC.forEach { d ->
                            CineChip(if (d == 0) tr("INSTANT", "INSTAN") else tr("${d}s", "${d} dtk"), sec == d) { vm.setZoomDuration(d) }
                        }
                    }
                    chipRow {
                        CineChip(tr("◀ ZOOM OUT", "◀ ZOOM OUT"), false, c.zoom > r.lower + 0.01f) { vm.zoomOut() }
                        CineChip(tr("■ STOP", "■ STOP"), ramping, ramping) { vm.stopZoom() }
                        CineChip(tr("ZOOM IN ▶", "ZOOM IN ▶"), false, c.zoom < r.upper - 0.01f) { vm.zoomIn() }
                        listOf(r.lower, 1f, 2f, 3f, 5f).filter { it in r.lower..r.upper }.distinct().forEach { z ->
                            CineChip(String.format(Locale.US, "%.1fx", z), !ramping && kotlin.math.abs(c.zoom - z) < 0.05f) { vm.zoomTo(z) }
                        }
                    }
                    LabeledSlider(String.format(Locale.US, "ZOOM %.2fx", c.zoom), c.zoom, r.lower..r.upper) { vm.setZoom(it) }
                    Text(if (sec == 0) tr("Presets and IN/OUT jump instantly. The slider is always immediate.",
                            "Preset dan IN/OUT langsung berpindah. Slider selalu langsung.")
                        else tr("Presets and IN/OUT glide smoothly over $sec s. Tap STOP to hold the current zoom.",
                            "Preset dan IN/OUT bergerak halus selama $sec detik. Ketuk STOP untuk menahan zoom saat ini."),
                        style = Cine.label)
                }
            }
            Panel.EV -> {
                val r = caps.exposureCompensationRange
                if (r != null) {
                    if (noExp) LockedNote(tr("EV compensation and AE lock need the Pro plan or higher.", "Kompensasi EV dan kunci AE butuh paket Pro atau lebih tinggi."), onOpenPlans)
                    LabeledSlider(String.format(Locale.US, "EV %+.1f", c.exposureCompensation * caps.exposureCompensationStep),
                        c.exposureCompensation.toFloat(), r.lower.toFloat()..r.upper.toFloat(), enabled = c.autoExposure && !noExp,
                        steps = (r.upper - r.lower - 1).coerceAtLeast(0)) { vm.setEv(Math.round(it)) }
                    chipRow { CineChip("AE LOCK", c.aeLock, caps.aeLockAvailable && c.autoExposure, locked = noExp, onClick = gate(noExp) { vm.setAeLock(!c.aeLock) }) }
                }
            }
            Panel.TOOLS -> chipRow {
                CineChip("ZEBRA ${overlays.zebraLevel}%", overlays.zebra && !noOv, locked = noOv,
                    onClick = gate(noOv) { vm.updateOverlays { it.copy(zebra = !it.zebra) } })
                CineChip("PEAKING", overlays.peaking && !noOv, locked = noOv, onClick = gate(noOv) { vm.updateOverlays { it.copy(peaking = !it.peaking) } })
                CineChip("THIRDS", overlays.thirds) { vm.updateOverlays { it.copy(thirds = !it.thirds) } }
                CineChip("CROSS", overlays.crosshair) { vm.updateOverlays { it.copy(crosshair = !it.crosshair) } }
                CineChip("SAFE", overlays.safeAreas && !noOv, locked = noOv, onClick = gate(noOv) { vm.updateOverlays { it.copy(safeAreas = !it.safeAreas) } })
                CineChip("HISTO", overlays.histogram && !noOv, locked = noOv, onClick = gate(noOv) { vm.updateOverlays { it.copy(histogram = !it.histogram) } })
            }
            Panel.STAB -> chipRow {
                CineChip("OIS", c.ois, caps.oisAvailable == true) { vm.setOis(!c.ois) }
                CineChip("EIS", c.eis, caps.eisAvailable == true) { vm.setEis(!c.eis) }
                Text("  ANTI-BANDING ", style = Cine.label)
                AntibandingMode.entries.forEach { m ->
                    CineChip(m.label, c.antibanding == m, caps.antibandingModes?.contains(m) == true) { vm.setAntibanding(m) }
                }
            }
        }
    }
}

private fun panelTitle(p: Panel) = when (p) {
    Panel.LENS -> tr("Lens & video mode", "Lensa & mode video")
    Panel.FOCUS -> tr("Focus", "Fokus")
    Panel.ISO -> "ISO"
    Panel.SHUTTER -> "Shutter"
    Panel.WB -> "White balance"
    Panel.ZOOM -> "Zoom"
    Panel.EV -> tr("Exposure compensation", "Kompensasi exposure")
    Panel.TOOLS -> tr("Monitoring tools", "Alat monitoring")
    Panel.STAB -> tr("Stabilisation & anti-banding", "Stabilisasi & anti-banding")
}

@Composable
private fun LockedNote(text: String, onOpenPlans: () -> Unit) {
    Row(Modifier.padding(vertical = 6.dp).clip(Cine.RPill).background(Cine.AccentSoft).clickable(onClick = onOpenPlans)
        .padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Glyphs.Lock, null, tint = Cine.Accent, modifier = Modifier.size(13.dp))
        Text("  $text  ", color = Cine.Text, fontSize = 12.sp, modifier = Modifier.weight(1f, fill = false))
        Text(tr("Upgrade ›", "Upgrade ›"), color = Cine.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LabeledSlider(
    label: String, value: Float, range: ClosedFloatingPointRange<Float>, enabled: Boolean = true, steps: Int = 0,
    onChange: (Float) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = Cine.value.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium), modifier = Modifier.width(150.dp))
        Slider(
            value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range,
            enabled = enabled, steps = steps, modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Cine.Accent, inactiveTrackColor = Cine.GlassHi,
                activeTickColor = Color(0x66111111), inactiveTickColor = Cine.Faint),
        )
    }
}
