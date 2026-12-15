package id.lcscam.app.ui

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.view.Surface
import android.os.Build
import android.os.Bundle
import android.view.OrientationEventListener
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.lcscam.app.LcsCamApp
import id.lcscam.app.camera.OrientationMath
import id.lcscam.app.i18n.I18n
import id.lcscam.app.i18n.tr
import id.lcscam.app.ui.splash.AnimatedSplash
import id.lcscam.app.settings.UiOrientation
import id.lcscam.app.ui.about.AboutScreen
import id.lcscam.app.ui.camera.CameraScreen
import id.lcscam.app.ui.camera.CameraViewModel
import id.lcscam.app.ui.diagnostics.NetworkDiagnosticsScreen
import id.lcscam.app.ui.onboarding.OnboardingScreen
import id.lcscam.app.ui.plans.PlansScreen
import id.lcscam.app.ui.diagnostics.PerformanceDiagnosticsScreen
import id.lcscam.app.ui.settings.AudioSettingsScreen
import id.lcscam.app.ui.settings.CameraSettingsScreen
import id.lcscam.app.ui.settings.NdiSettingsScreen
import id.lcscam.app.ui.settings.SettingsHome
import id.lcscam.app.ui.theme.Cine
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.ui.text.style.TextAlign
import id.lcscam.app.ui.components.Glyphs
import id.lcscam.app.ui.components.PrimaryButton
import id.lcscam.app.ui.theme.LcsCamTheme

class MainActivity : ComponentActivity() {
    private val container get() = (application as LcsCamApp).container
    private var permissionsGranted by mutableStateOf(false)
    private var orientationListener: OrientationEventListener? = null
    private var snapped = 0

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        // Only flip the state here: showing the camera screen opens the camera exactly once.
        permissionsGranted = hasCameraPermission()
        container.audioEngine.refreshDevices()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Edge-to-edge without androidx.activity.enableEdgeToEdge(): that helper calls the
        // Window.setStatusBarColor / setNavigationBarColor / SHORT_EDGES APIs that Android 15
        // deprecates (Play Console flags them). Transparent bars and the cutout mode come from the
        // theme (values-v29 / values-v30); every screen pads itself with WindowInsets.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        permissionsGranted = hasCameraPermission()
        I18n.apply(container.settings.settings.value.language)
        orientationListener = object : OrientationEventListener(this) {
            override fun onOrientationChanged(orientation: Int) {
                reportScreenRotation()
                val s = OrientationMath.snap(orientation, snapped)
                if (s != snapped) {
                    snapped = s
                    container.streamController.onDeviceOrientation(s)
                }
            }
        }
        setContent {
            LcsCamTheme {
                val settings by container.settings.settings.collectAsStateWithLifecycle()
                var showSplash by rememberSaveable { mutableStateOf(savedInstanceState == null) }
                LaunchedEffect(settings.language) { I18n.apply(settings.language) }
                LaunchedEffect(settings.uiOrientation) {
                    requestedOrientation = when (settings.uiOrientation) {
                        UiOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        UiOrientation.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        UiOrientation.AUTO -> ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                    }
                }
                LaunchedEffect(settings.keepScreenOn) {
                    if (settings.keepScreenOn) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
                when {
                    showSplash -> AnimatedSplash { showSplash = false }
                    !settings.onboardingDone -> OnboardingScreen {
                        container.settings.update { it.copy(onboardingDone = true) }
                        if (!hasCameraPermission()) requestPermissions()
                    }
                    !permissionsGranted -> PermissionScreen { requestPermissions() }
                    else -> AppNav()
                }
            }
        }
        if (!permissionsGranted && container.settings.settings.value.onboardingDone) requestPermissions()
    }

    override fun onResume() {
        super.onResume()
        reportScreenRotation()
        orientationListener?.takeIf { it.canDetectOrientation() }?.enable()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        reportScreenRotation()
        I18n.apply(container.settings.settings.value.language) // device language may have changed
    }

    /** Tells the stream which way the interface is displayed (used by "Follow screen" output). */
    private fun reportScreenRotation() {
        val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display?.rotation
            else @Suppress("DEPRECATION") windowManager.defaultDisplay.rotation
        val deg = when (rotation) {
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }
        container.streamController.onScreenRotation(deg)
    }

    override fun onPause() {
        orientationListener?.disable()
        super.onPause()
    }

    /** Full screen on the camera screen only; Settings and the other pages show the status bar. */
    private fun setFullScreen(on: Boolean) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            if (on) hide(WindowInsetsCompat.Type.systemBars()) else show(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun hasCameraPermission() = checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    private fun requestPermissions() {
        val perms = mutableListOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) perms += Manifest.permission.POST_NOTIFICATIONS
        permissionLauncher.launch(perms.toTypedArray())
    }

    @Composable
    private fun AppNav() {
        val nav = rememberNavController()
        val c = container
        NavHost(nav, startDestination = "camera", modifier = Modifier.fillMaxSize().background(Cine.Black)) {
            composable("camera") {
                DisposableEffect(Unit) {
                    setFullScreen(true)
                    onDispose { setFullScreen(false) }
                }
                val vm: CameraViewModel = viewModel(factory = CameraViewModel.Factory(c))
                CameraScreen(vm, onOpenSettings = { nav.navigate("settings") }, onOpenPlans = { nav.navigate("plans") })
            }
            val back: () -> Unit = { nav.popBackStack() }
            composable("settings") { SettingsHome(c, back) { nav.navigate(it) } }
            composable("settings/camera") { CameraSettingsScreen(c, back) }
            composable("settings/ndi") { NdiSettingsScreen(c, back) }
            composable("settings/audio") { AudioSettingsScreen(c, back) }
            composable("network") { NetworkDiagnosticsScreen(c, back) }
            composable("diagnostics") { PerformanceDiagnosticsScreen(c, back) }
            composable("about") { AboutScreen(c, back) }
            composable("plans") { PlansScreen(c, back) }
        }
    }
}

@Composable
private fun PermissionScreen(onRequest: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Cine.Black).safeDrawingPadding().padding(32.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(88.dp).background(Cine.AccentSoft, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Glyphs.Camera, null, tint = Cine.Accent, modifier = Modifier.size(40.dp))
        }
        Text(tr("Camera access required", "Akses kamera diperlukan"), style = Cine.title.copy(fontSize = 24.sp),
            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 24.dp))
        Text(tr("LCS Cam needs the camera to send video and the microphone to send audio over NDI. " +
            "If you denied permanently, enable them in Android Settings › Apps.",
            "LCS Cam membutuhkan kamera untuk mengirim video dan mikrofon untuk mengirim audio lewat NDI. " +
            "Jika Anda menolak secara permanen, aktifkan di Pengaturan Android › Aplikasi."),
            style = Cine.body.copy(color = Cine.Dim), textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, bottom = 28.dp))
        PrimaryButton(tr("Grant permissions", "Beri izin"), Modifier.fillMaxWidth(), onClick = onRequest)
    }
}
