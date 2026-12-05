package com.onojk.abstrakt

import java.util.Random
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.onojk.abstrakt.audio.AudioFile
import com.onojk.abstrakt.audio.AudioSnapshot
import com.onojk.abstrakt.audio.StreamingAnalyzer
import com.onojk.abstrakt.audio.loadAndAnalyze
import com.onojk.abstrakt.audio.snapshotAt
import com.onojk.abstrakt.color.ColorHarmony
import com.onojk.abstrakt.gl.AbstraktGLSurfaceView
import com.onojk.abstrakt.gl.GlVizMode
import com.onojk.abstrakt.gl.Painter
import com.onojk.abstrakt.skin.BuiltinLuts
import com.onojk.abstrakt.skin.CubeLut
import com.onojk.abstrakt.skin.parseCubeLut
import com.onojk.abstrakt.skin.CubeLutParseResult
import com.onojk.abstrakt.ui.theme.MyFistAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.layout.onGloballyPositioned
import com.onojk.abstrakt.gl.PainterSnapshotter
import com.onojk.abstrakt.gl.CaptureMosaicController
import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import java.util.concurrent.atomic.AtomicBoolean

// Carousel mode model — sealed hierarchy for the swipe carousel.
sealed class Mode {
    object Cyclone : Mode()
    data class Builtin(val skinIndex: Int) : Mode()  // 1..5 → SKIN1..SKIN5
    data class UserSlot(val slotIndex: Int) : Mode() // 0..39
    object AddSlot : Mode()
}

internal val BgColor  = Color(0xFF0A0A0F)
internal val NeonCyan = Color(0xFF00FFFF)
internal val DimWhite = Color(0x99FFFFFF)


class MainActivity : ComponentActivity() {
    private val interstitialAdManager by lazy { InterstitialAdManager(this) }
    private val mobileAdsInitialized = AtomicBoolean(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFistAppTheme(darkTheme = true) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val billingMgr = (LocalContext.current.applicationContext as AbstraktApp).billingManager
                    val hasPro by billingMgr.hasProState.collectAsState()
                    VisualizerScreen(
                        onExportSuccess = {
                            if (!hasPro) interstitialAdManager.show(this@MainActivity)
                        },
                    )
                }
            }
        }
        // Hardware volume keys always control music volume in the app (not ringer).
        volumeControlStream = android.media.AudioManager.STREAM_MUSIC
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowInsetsControllerCompat(window, window.decorView).let { ctrl ->
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
        }
        val firebaseAnalytics = Firebase.analytics
        firebaseAnalytics.logEvent(FirebaseAnalytics.Event.APP_OPEN, null)
        initializeMobileAdsWithConsent()
    }

    /**
     * Runs the UMP consent flow on every launch (required by Google).
     * Only calls MobileAds.initialize() once consent is established.
     *
     * Flow:
     *  - Non-EEA / consent already given  → canRequestAds() is true immediately
     *                                        → SDK initialises right away
     *  - EEA first launch                 → form is shown; callback fires after dismiss
     *                                        → SDK initialises then
     *  - Consent update fails             → fall back to canRequestAds() gate
     */
    private fun initializeMobileAdsWithConsent() {
        // getConsentInformation() is the correct UMP 4.x API — not ConsentInformation.getInstance()
        val consentInfo = com.google.android.ump.UserMessagingPlatform.getConsentInformation(this)
        val params = com.google.android.ump.ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        consentInfo.requestConsentInfoUpdate(
            this, params,
            {
                // Consent info refreshed — show form if still required.
                com.google.android.ump.UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                    this@MainActivity,
                ) { formError ->
                    if (formError != null) {
                        android.util.Log.w("AdMob", "Consent form error: ${formError.message}")
                    }
                    AdsConsent.refresh(consentInfo)
                    AdsConsent.markSettled()
                    if (consentInfo.canRequestAds()) initializeMobileAds()
                }
            },
            { requestConsentError: com.google.android.ump.FormError ->
                android.util.Log.w("AdMob", "Consent info update failed: ${requestConsentError.message}")
                AdsConsent.refresh(consentInfo)
                AdsConsent.markSettled()
                if (consentInfo.canRequestAds()) initializeMobileAds()
            },
        )

        // If consent was already granted on a previous launch, initialize immediately
        // without waiting for the network round-trip above to complete.
        if (consentInfo.canRequestAds()) {
            AdsConsent.refresh(consentInfo)
            AdsConsent.markSettled()
            initializeMobileAds()
        }
    }

    /** Initializes the GMA SDK once, then preloads the interstitial on the main thread. */
    private fun initializeMobileAds() {
        if (!mobileAdsInitialized.compareAndSet(false, true)) return
        // Banner (and interstitial) requests are allowed from here on - consent is settled.
        AdsConsent.markAdsReady()
        com.google.android.gms.ads.MobileAds.initialize(this@MainActivity) {
            // MobileAds.initialize callback fires on a background thread; AdMob load/show
            // calls (including InterstitialAd.load) must run on the main UI thread.
            runOnUiThread { interstitialAdManager.preload() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VisualizerScreen(onExportSuccess: () -> Unit = {}) {
    val context       = LocalContext.current
    val scope         = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val exportVm: ExportViewModel = viewModel()
    val isWizardOpen by exportVm.isWizardOpen.collectAsStateWithLifecycle()
    val exportStep   by exportVm.step.collectAsStateWithLifecycle()

    LaunchedEffect(exportStep) {
        when (exportStep) {
            WizardStep.PROGRESS -> Funnel.once(context, Funnel.FIRST_EXPORT_STARTED)
            WizardStep.DONE     -> Funnel.once(context, Funnel.FIRST_EXPORT_COMPLETED)
            else                -> {}
        }
        if (exportStep == WizardStep.DONE) {
            android.os.Handler(android.os.Looper.getMainLooper()).post { onExportSuccess() }
        }
    }

    val kaleidoVm: KaleidoSettingsViewModel = viewModel()
    val kaleidoSettings by kaleidoVm.settings.collectAsStateWithLifecycle()

    var audioFile        by remember { mutableStateOf<AudioFile?>(null) }
    var isLoading        by remember { mutableStateOf(false) }
    var errorMsg         by remember { mutableStateOf<String?>(null) }
    var isPlaying        by remember { mutableStateOf(false) }
    var playbackFraction by remember { mutableFloatStateOf(0f) }
    var currentMode      by remember { mutableStateOf<Mode>(Mode.Cyclone) }
    var registryVersion  by remember { mutableIntStateOf(0) }
    var showCropper      by remember { mutableStateOf(false) }
    var pendingPhotoUri  by remember { mutableStateOf<Uri?>(null) }
    val isRendererReadyState = remember { mutableStateOf(false) }
    var isRendererReady  by isRendererReadyState
    // Temp file for camera capture — held so it can be deleted after crop completes.
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    // "Replace" flow: slotIndex being replaced (null = fresh add).
    var replacingSlotIndex by remember { mutableStateOf<Int?>(null) }
    // Delete-skin flow.
    var showDeletePicker      by remember { mutableStateOf(false) }
    var skinSlotPendingDelete by remember { mutableStateOf<Int?>(null) }

    // Mic state.
    var isMicActive         by remember { mutableStateOf(false) }
    var wasPlayingBeforeMic by remember { mutableStateOf(false) }
    val micAnalyzer = remember { StreamingAnalyzer() }
    val micCapture  = remember { MicCapture(micAnalyzer) }

    // pitchToHue: EMA hue state — survives recomposition, no Compose state needed.
    val pitchHueState   = remember { PitchHueState() }
    // keyChangePartyTrigger: cooldown + previous key state for both render loops.
    val keyTriggerState = remember { KeyTriggerState() }

    // SHAKEDIAG debug toggle — forces renderer to see a frozen silent snapshot every frame.
    // Tap "DIAG SILENT" button (DEBUG builds only) to confirm whether shake is audio-driven.
    var debugForceSilent by remember { mutableStateOf(false) }

    // Long-press sheet state.
    var showSlotSheet    by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    // Add-skin sheet — whether the bottom sheet for adding/managing skins is open.
    var showAddSheet         by remember { mutableStateOf(false) }
    // Random Mosaic state
    var excludeDefaultSkins  by remember { mutableStateOf(false) }
    var isMosaicGenerating   by remember { mutableStateOf(false) }
    var builtinSnapshotFiles by remember { mutableStateOf<List<File>>(emptyList()) }
    // Capture Mosaic state
    var isCapturing          by remember { mutableStateOf(false) }
    var captureProgress      by remember { mutableIntStateOf(0) }
    var showCapturePickerFor by remember { mutableStateOf(false) }
    // Kaleido settings sheet — survives rotation via ViewModel StateFlow.
    val isSettingsOpen by kaleidoVm.isSheetOpen.collectAsStateWithLifecycle()

    // First-run intro (sample track + showcase + coach marks) — see Onboarding.kt.
    val introPrefs = remember { context.getSharedPreferences("abstrakt_prefs", Context.MODE_PRIVATE) }
    var introPhase by remember {
        mutableStateOf<IntroPhase>(
            if (FirstRun.shouldShowIntro(introPrefs)) IntroPhase.Starting else IntroPhase.Off
        )
    }
    // Bumped to re-push the user's saved settings to the renderer after the showcase.
    var restoreNonce by remember { mutableIntStateOf(0) }
    // Bounds of the real toolbar controls, for the coach-mark rings.
    val tourTargets = remember { mutableStateMapOf<String, androidx.compose.ui.geometry.Rect>() }
    // Set once MediaPlayer has prepared a given track (the intro waits for it).
    var preparedUri by remember { mutableStateOf<Uri?>(null) }
    // Demo-track mute / pause, remembered across launches. Muting only silences the player:
    // the visuals are driven by the pre-analysed track, so they keep reacting.
    var demoMuted  by remember { mutableStateOf(introPrefs.getBoolean(FirstRun.KEY_DEMO_MUTED, false)) }
    // Focus is lost while the GDPR form, the notification shade or a dialog is up.
    val windowInfo = androidx.compose.ui.platform.LocalWindowInfo.current

    val view     = LocalView.current
    val activity = context as Activity
    var isToolbarVisible  by remember { mutableStateOf(false) }
    var lastInteractionMs by remember { mutableLongStateOf(0L) }

    // Sync system bar visibility whenever chrome state changes.
    LaunchedEffect(isToolbarVisible) {
        val ctrl = WindowInsetsControllerCompat(activity.window, activity.window.decorView)
        if (isToolbarVisible) ctrl.show(WindowInsetsCompat.Type.systemBars())
        else                  ctrl.hide(WindowInsetsCompat.Type.systemBars())
    }

    // Auto-hide chrome after 3 s of inactivity.
    LaunchedEffect(isToolbarVisible, lastInteractionMs, isSettingsOpen, introPhase) {
        if (isToolbarVisible && !isSettingsOpen && introPhase !is IntroPhase.Tour) {
            delay(3_000)
            if (System.currentTimeMillis() - lastInteractionMs >= 3_000) {
                isToolbarVisible = false
            }
        }
    }

    val mediaPlayer = remember { MediaPlayer() }
    DisposableEffect(Unit) { onDispose { mediaPlayer.release() } }

    // Hoist GL view so it survives mode switches (including AddSlot).
    val glView = remember {
        AbstraktGLSurfaceView(context).also { view ->
            view.setRendererReadyCallback { isRendererReadyState.value = true }
        }
    }
    DisposableEffect(lifecycleOwner) {
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) glView.onResume()
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE  -> {
                    glView.onPause()
                    micCapture.stop()
                    isMicActive = false
                    glView.captureMosaicController().cancel()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView.onPause()
        }
    }

    val lockedParamsFn: () -> Set<LockableParam> = { kaleidoVm.settings.value.lockedParams }
    val partyEngine    = remember { PartyEngine(
        applyChange = { r -> applyRandomChangeToView(glView, lockedParamsFn, r) },
        onWarp      = { glView.triggerSuddenWarp() },
    ) }
    val randomEngine   = remember { RandomEngine   { r -> applyRandomChangeToView(glView, lockedParamsFn, r) } }
    val reactiveEngine = remember { ReactiveEngine { glView.cyclePainter() } }
    val engineScope  = rememberCoroutineScope()

    LaunchedEffect(Unit) { randomEngine.start(engineScope) }
    DisposableEffect(Unit) { onDispose { randomEngine.stop() } }

    LaunchedEffect(audioFile?.uri) {
        val af = audioFile ?: return@LaunchedEffect
        isPlaying = false
        playbackFraction = 0f
        withContext(Dispatchers.IO) {
            try {
                mediaPlayer.reset()
                mediaPlayer.setDataSource(context, af.uri)
                mediaPlayer.prepare()
            } catch (_: Exception) {}
        }
        mediaPlayer.setOnCompletionListener {
            isPlaying = false
            playbackFraction = 0f
        }
        // The bundled ~60 s sample is cut to loop seamlessly; user songs play once as before.
        try { mediaPlayer.isLooping = FirstRun.isSampleTrack(context, af.uri) } catch (_: IllegalStateException) {}
        val vol = if (FirstRun.isSampleTrack(context, af.uri) && demoMuted) 0f else 1f
        try { mediaPlayer.setVolume(vol, vol) } catch (_: IllegalStateException) {}
        preparedUri = af.uri
        reactiveEngine.reset()
    }

    LaunchedEffect(isPlaying) {
        glView.setLiveSnapshot(null)  // resuming: clear any prior silence override
        while (isPlaying) {
            val dur = audioFile?.durationMs ?: 0L
            if (dur > 0) {
                playbackFraction = mediaPlayer.currentPosition.toFloat() / dur
                val snap = audioFile?.let { snapshotAt(it, playbackFraction) }
                if (snap?.isBeat == true) partyEngine.onBeat()
                if (snap != null) {
                    reactiveEngine.onSnapshot(snap)
                    applyPitchVisuals(snap, kaleidoSettings, glView, pitchHueState, keyTriggerState, partyEngine)
                    glView.setRotationSpeedTarget(bpmRotationTarget(snap, kaleidoSettings))
                }
            }
            delay(16L)
        }
        glView.setLiveSnapshot(AudioSnapshot(FloatArray(8), 0f, false))
    }

    // Push all kaleido settings to the GL renderer whenever any field changes.
    // Single effect ensures every setting is re-applied atomically — prevents stale
    // uniforms when one setting changes and another (e.g. invertColors) is skipped.
    LaunchedEffect(kaleidoSettings, restoreNonce) {
        // Settings only change from the sheet, so a change while it's open is the user's.
        if (isSettingsOpen) Funnel.once(context, Funnel.FIRST_PATTERN_CHANGE, Funnel.params("how" to "setting"))
        glView.setFoldCount(kaleidoSettings.foldCount)
        glView.setSquareRotationLocked(kaleidoSettings.squareRotationLocked)
        glView.setFrameShape(kaleidoSettings.frameShape)
        glView.setFrameColorArgb(kaleidoSettings.frameColorArgb)
        glView.setZoomMultiplier(kaleidoSettings.zoomMultiplier)
        glView.setShapeKind(kaleidoSettings.shapeKind)
        glView.setInvertColors(kaleidoSettings.invertColors)
        // pitchToHue overrides colorize: force it on and let the render loop drive the hue.
        glView.setColorizeEnabled(kaleidoSettings.colorizeEnabled || kaleidoSettings.pitchToHue)
        if (!kaleidoSettings.pitchToHue) glView.setColorizeHue(kaleidoSettings.colorizeHue)
        glView.setDistortionEnabled(kaleidoSettings.distortionEnabled)
        glView.setDistortionAmplitude(kaleidoSettings.distortionAmplitude)
        glView.setDistortionFrequency(kaleidoSettings.distortionFrequency)
        glView.setBassZoomIntensity(kaleidoSettings.bassZoomIntensity)
        glView.setContrast(kaleidoSettings.contrast)
        glView.setContrastPasses(kaleidoSettings.contrastPasses)
        glView.setSaturation(kaleidoSettings.saturation)
        glView.setDistortionPlusEnabled(kaleidoSettings.distortionPlusEnabled)
        glView.setDistortionPlusYaw(kaleidoSettings.distortionPlusYaw)
        glView.setDistortionPlusPitch(kaleidoSettings.distortionPlusPitch)
        glView.setDistortionPlusRoll(kaleidoSettings.distortionPlusRoll)
        // When BPM lock is toggled off, immediately revert to natural rotation speed.
        if (!kaleidoSettings.bpmRotationLock) glView.setRotationSpeedTarget(null)
        glView.setChromaAberrationEnabled(kaleidoSettings.chromaAberrationEnabled)
        glView.setChromaAberrationIntensity(kaleidoSettings.chromaAberrationIntensity)
        glView.setChromaAberrationAudioReact(kaleidoSettings.chromaAberrationAudioReact)
        glView.setSuddenWarpEnabled(kaleidoSettings.suddenWarpEnabled)
        glView.setLightningEnabled(kaleidoSettings.lightningEnabled)
        glView.setLightningSpritesLimit5s(kaleidoSettings.lightningSpritesLimit5s)
        if (!kaleidoSettings.lightningEnabled) glView.setLightningTouch(0f, 0f, false)
        glView.setBlackholeEnabled(kaleidoSettings.blackholeEnabled)
        glView.setBlackholeStrength(kaleidoSettings.blackholeStrength)
        glView.setBlackholeShrinkRate(kaleidoSettings.blackholeShrinkRate)
        glView.setBlackholeAlphaRadius(kaleidoSettings.blackholeAlphaRadius)
        glView.setBlackholeWanderAmount(kaleidoSettings.blackholeWanderAmount)
        glView.setPaletteMode(kaleidoSettings.paletteMode)
        glView.setPaletteTint(kaleidoSettings.paletteTint)
        glView.setPaletteMonoHue(kaleidoSettings.paletteMonoHue)
        glView.setHarmonyType(kaleidoSettings.harmonyType)
        glView.setHarmonyAnchorHue(kaleidoSettings.harmonyAnchorHue)
        glView.setHarmonySaturation(kaleidoSettings.harmonySaturation)
        glView.setHarmonyValue(kaleidoSettings.harmonyValue)
        glView.setHarmonyStrength(kaleidoSettings.harmonyStrength)
        glView.setLutEnabled(kaleidoSettings.lutSelection != "none")
        glView.setLutStrength(kaleidoSettings.lutStrength)
    }

    // Resolve lutSelection to a CubeLut and upload whenever it changes.
    // "none" clears the LUT; any other value is a bare asset ID (e.g. "warm").
    // Old "builtin:X" persisted values are normalised to "X" on first read.
    // Old "user:..." values (removed feature) are reset to "none".
    LaunchedEffect(kaleidoSettings.lutSelection) {
        val selection = kaleidoSettings.lutSelection
        val id = when {
            selection == "none"                   -> null
            selection.startsWith("builtin:")      -> selection.removePrefix("builtin:")
            selection.startsWith("user:")         -> { kaleidoVm.setLutSelection("none"); null }
            else                                  -> selection
        }
        if (id == null) {
            glView.setLut(null)
        } else {
            val lut = withContext(Dispatchers.IO) {
                try {
                    context.assets.open("luts/$id.cube").use { stream ->
                        when (val r = parseCubeLut(id, stream)) {
                            is CubeLutParseResult.Success -> r.lut
                            is CubeLutParseResult.Failure -> null
                        }
                    }
                } catch (e: Exception) { null }
            }
            if (lut != null) {
                // Normalise "builtin:X" → "X" in persisted state
                if (selection.startsWith("builtin:")) kaleidoVm.setLutSelection(id)
                glView.setLut(lut)
            } else {
                kaleidoVm.setLutSelection("none"); glView.setLut(null)
            }
        }
    }

    // Auto-disable lightning after 5 s when the limit is ON.
    // LaunchedEffect cancels and restarts whenever lightningEnabled or the limit flag changes,
    // so turning lightning off manually before the deadline cleanly cancels the countdown.
    LaunchedEffect(kaleidoSettings.lightningEnabled, kaleidoSettings.lightningSpritesLimit5s) {
        if (kaleidoSettings.lightningEnabled && kaleidoSettings.lightningSpritesLimit5s) {
            kotlinx.coroutines.delay(5_000L)
            kaleidoVm.setLightningEnabled(false)
        }
    }

    LaunchedEffect(kaleidoSettings.partyEnabled)     { partyEngine.enabled    = kaleidoSettings.partyEnabled }
    LaunchedEffect(kaleidoSettings.randomEnabled)    { randomEngine.enabled   = kaleidoSettings.randomEnabled }
    LaunchedEffect(kaleidoSettings.partyIntensity)   {
        partyEngine.intensity  = kaleidoSettings.partyIntensity
        randomEngine.intensity = kaleidoSettings.partyIntensity
    }
    LaunchedEffect(kaleidoSettings.reactiveEnabled)  { reactiveEngine.enabled   = kaleidoSettings.reactiveEnabled }
    LaunchedEffect(kaleidoSettings.reactiveIntensity){ reactiveEngine.intensity = kaleidoSettings.reactiveIntensity }

    // When both engines turn off, restore all saved settings to renderer.
    // LaunchedEffect(kaleidoSettings) already does this atomically on any setting change,
    // but the explicit re-apply here makes the intent clear.
    LaunchedEffect(kaleidoSettings.partyEnabled, kaleidoSettings.randomEnabled) {
        if (!kaleidoSettings.partyEnabled && !kaleidoSettings.randomEnabled) {
            glView.setShapeKind(kaleidoSettings.shapeKind)
            glView.setFoldCount(kaleidoSettings.foldCount)
            glView.setFrameShape(kaleidoSettings.frameShape)
            glView.setFrameColorArgb(kaleidoSettings.frameColorArgb)
            glView.setInvertColors(kaleidoSettings.invertColors)
            glView.setColorizeEnabled(kaleidoSettings.colorizeEnabled || kaleidoSettings.pitchToHue)
            if (!kaleidoSettings.pitchToHue) glView.setColorizeHue(kaleidoSettings.colorizeHue)
            glView.setDistortionEnabled(kaleidoSettings.distortionEnabled)
            glView.setDistortionAmplitude(kaleidoSettings.distortionAmplitude)
            glView.setDistortionFrequency(kaleidoSettings.distortionFrequency)
            glView.setZoomMultiplier(kaleidoSettings.zoomMultiplier)
            glView.setBassZoomIntensity(kaleidoSettings.bassZoomIntensity)
            glView.setContrast(kaleidoSettings.contrast)
            glView.setContrastPasses(kaleidoSettings.contrastPasses)
            glView.setSaturation(kaleidoSettings.saturation)
            glView.setDistortionPlusEnabled(kaleidoSettings.distortionPlusEnabled)
            glView.setDistortionPlusYaw(kaleidoSettings.distortionPlusYaw)
            glView.setDistortionPlusPitch(kaleidoSettings.distortionPlusPitch)
            glView.setDistortionPlusRoll(kaleidoSettings.distortionPlusRoll)
        }
    }

    val livePulse = remember { Animatable(0.4f) }

    // Feeds streaming mic snapshots into the GL renderer and drives the LIVE pulse animation.
    LaunchedEffect(isMicActive) {
        if (isMicActive) {
            launch {
                while (true) {
                    livePulse.animateTo(1.0f, animationSpec = tween<Float>(500))
                    livePulse.animateTo(0.4f, animationSpec = tween<Float>(500))
                }
            }
            while (true) {
                val micSnap = micAnalyzer.streamingSnapshot()
                glView.setLiveSnapshot(micSnap)
                if (micSnap.isBeat) partyEngine.onBeat()
                reactiveEngine.onSnapshot(micSnap)
                applyPitchVisuals(micSnap, kaleidoSettings, glView, pitchHueState, keyTriggerState, partyEngine)
                glView.setRotationSpeedTarget(bpmRotationTarget(micSnap, kaleidoSettings))
                delay(16L)
            }
        } else {
            livePulse.snapTo(0.4f)
            if (!isPlaying) {
                glView.setLiveSnapshot(AudioSnapshot(FloatArray(8), 0f, false))
            } else {
                glView.setLiveSnapshot(null)
            }
            glView.setRotationSpeedTarget(null)  // mic stopped: revert to natural speed
        }
    }

    // ── Photo picker (gallery) ────────────────────────────────────────────────
    val photoPickerLauncher = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) { validatePhotoForSkin(context, uri) }
                when (result) {
                    is ValidationResult.Ok     -> { pendingPhotoUri = uri; showCropper = true }
                    is ValidationResult.Reject ->
                        Toast.makeText(context, result.reason, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // ── Camera capture ────────────────────────────────────────────────────────
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            val uri = pendingCameraUri
            if (uri != null) {
                scope.launch {
                    val result = withContext(Dispatchers.IO) { validatePhotoForSkin(context, uri) }
                    when (result) {
                        is ValidationResult.Ok     -> { pendingPhotoUri = uri; showCropper = true }
                        is ValidationResult.Reject -> {
                            Toast.makeText(context, result.reason, Toast.LENGTH_LONG).show()
                            pendingCameraFile?.delete()
                            pendingCameraFile = null
                            pendingCameraUri  = null
                        }
                    }
                }
            }
        } else {
            // User cancelled or capture failed — discard temp file.
            pendingCameraFile?.delete()
            pendingCameraFile = null
            pendingCameraUri  = null
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera(context) { file, uri ->
            pendingCameraFile = file
            pendingCameraUri  = uri
            try {
                takePictureLauncher.launch(uri)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(context, "No camera app available — pick a photo instead", Toast.LENGTH_SHORT).show()
                pendingCameraFile?.delete()
                pendingCameraFile = null
                pendingCameraUri  = null
            }
        } else {
            Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            wasPlayingBeforeMic = isPlaying
            if (isPlaying) { mediaPlayer.pause(); isPlaying = false }
            micCapture.start(scope)
            isMicActive = true
        } else {
            Toast.makeText(
                context,
                "Microphone permission denied. Enable it in Settings → App permissions.",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    fun onTakePhoto() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            launchCamera(context) { file, uri ->
                pendingCameraFile = file
                pendingCameraUri  = uri
                try {
                    takePictureLauncher.launch(uri)
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(context, "No camera app available — pick a photo instead", Toast.LENGTH_SHORT).show()
                    pendingCameraFile?.delete()
                    pendingCameraFile = null
                    pendingCameraUri  = null
                }
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun onPickGallery() {
        try {
            photoPickerLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No photo picker available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    fun onMicToggle() {
        if (isMicActive) {
            micCapture.stop()
            isMicActive = false
            if (wasPlayingBeforeMic && audioFile != null) {
                try { mediaPlayer.start(); isPlaying = true } catch (_: IllegalStateException) {}
            }
        } else {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED
            ) {
                wasPlayingBeforeMic = isPlaying
                if (isPlaying) { mediaPlayer.pause(); isPlaying = false }
                micCapture.start(scope)
                isMicActive = true
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    // Shared "save skin" logic used by both fresh add and replace.
    fun onCropConfirm(file: File) {
        val replacing = replacingSlotIndex
        if (replacing != null) {
            // Replace: invalidate old texture, swap file.
            val old = SkinSlotRegistry.filledSlots().find { it.index == replacing }?.file
            if (old != null) glView.invalidateUserSkinTexture(old.absolutePath)
            SkinSlotRegistry.replaceSlot(replacing, file)
            registryVersion++
            currentMode = Mode.UserSlot(replacing)
        } else {
            val slot = SkinSlotRegistry.firstEmptySlotIndex()
            if (slot == null) {
                Toast.makeText(context, "All 40 slots are full", Toast.LENGTH_SHORT).show()
            } else {
                SkinSlotRegistry.fillSlot(slot, file)
                registryVersion++
                currentMode = Mode.UserSlot(slot)
                Toast.makeText(context, "Skin saved to slot ${slot + 1}", Toast.LENGTH_SHORT).show()
            }
        }
        replacingSlotIndex = null
    }

    // ── Audio launcher ────────────────────────────────────────────────────────
    val audioLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                isLoading = true
                errorMsg  = null
                try {
                    audioFile = loadAndAnalyze(context, uri)
                    Funnel.once(context, Funnel.OWN_AUDIO_LOADED, Funnel.params("from" to "main"))
                } catch (e: Exception) {
                    errorMsg = e.message ?: "Unknown error"
                } finally {
                    isLoading = false
                }
            }
        }
    }

    // Swipe hint — once on first launch.
    val prefs = remember { context.getSharedPreferences("abstrakt_prefs", Context.MODE_PRIVATE) }
    var hintVisible by remember { mutableStateOf(!prefs.getBoolean("swipe_hint_seen", false)) }
    val hintAlpha by animateFloatAsState(
        targetValue  = if (hintVisible) 1f else 0f,
        animationSpec = if (hintVisible) snap() else tween(1500),
        label = "swipe_hint",
    )
    // Fades to 0 once the GL renderer is ready — drives the loading overlay opacity.
    val loadingOverlayAlpha by animateFloatAsState(
        targetValue  = if (!isRendererReady) 1f else 0f,
        animationSpec = tween(300),
        label = "renderer_ready",
    )
    LaunchedEffect(Unit) {
        if (hintVisible) {
            delay(1000L)
            hintVisible = false
            prefs.edit().putBoolean("swipe_hint_seen", true).apply()
        }
    }

    // Deferred painter snapshots. On a fresh install these are rendered offscreen on the GPU
    // (~1 s), which used to run during startup and hold back the first visualizer frame.
    // Now: instant for returning users (files cached), otherwise 30 s after the visualizer is
    // up, or immediately when the user opens a sheet that needs them.
    LaunchedEffect(isRendererReady) {
        if (!isRendererReady) return@LaunchedEffect
        if (!PainterSnapshotter.hasBuiltinSnapshots(context)) delay(30_000L)
        builtinSnapshotFiles = PainterSnapshotter.ensureBuiltinSnapshots(context)
    }
    LaunchedEffect(showAddSheet, showCapturePickerFor) {
        if ((showAddSheet || showCapturePickerFor) && builtinSnapshotFiles.isEmpty()) {
            builtinSnapshotFiles = PainterSnapshotter.ensureBuiltinSnapshots(context)
        }
    }

    // Poll capture progress while a Capture Mosaic is active.
    LaunchedEffect(isCapturing) {
        if (!isCapturing) return@LaunchedEffect
        while (true) {
            captureProgress = glView.captureMosaicController().capturedCount
            delay(30L)
        }
    }

    val hasShownImmersiveTooltip by kaleidoVm.hasShownImmersiveTooltip.collectAsStateWithLifecycle()

    // Auto-dismiss tooltip once the toolbar is revealed for the first time.
    LaunchedEffect(isToolbarVisible) {
        if (isToolbarVisible && !hasShownImmersiveTooltip) {
            kaleidoVm.markImmersiveTooltipShown()
        }
    }

    // Auto-dismiss tooltip after 8 seconds if the user never taps it or reveals chrome.
    LaunchedEffect(Unit) {
        delay(8_000L)
        kaleidoVm.markImmersiveTooltipShown()
    }

    // Shape name flash — shown for ~1.5s whenever the cycle button changes the shape.
    val currentShapeName by glView.currentShapeName.collectAsStateWithLifecycle()
    val flashAlpha = remember { Animatable(0f) }
    var shapeFlashFirstEmission by remember { mutableStateOf(true) }
    LaunchedEffect(currentShapeName) {
        if (shapeFlashFirstEmission) { shapeFlashFirstEmission = false; return@LaunchedEffect }
        flashAlpha.snapTo(1f)
        delay(800L)
        flashAlpha.animateTo(0f, animationSpec = tween(durationMillis = 700, easing = LinearEasing))
    }

    // Carousel — rebuilt whenever the registry changes.
    val modes: List<Mode> = remember(registryVersion) {
        buildList {
            add(Mode.Cyclone)
            for (i in 1..5) add(Mode.Builtin(i))
            for (slot in SkinSlotRegistry.filledSlots()) add(Mode.UserSlot(slot.index))
            if (SkinSlotRegistry.firstEmptySlotIndex() != null) add(Mode.AddSlot)
        }
    }

    // ── First-run intro driver ────────────────────────────────────────────────
    val consentSettled by AdsConsent.settled.collectAsState()
    val replayRequests by FirstRun.replayRequests.collectAsState()
    var introStartMode by remember { mutableStateOf<Mode>(Mode.Cyclone) }
    var introAudioUri  by remember { mutableStateOf<Uri?>(null) }

    fun restoreUserLook() {
        restoreNonce++
        glView.setBeatReactivity(kaleidoSettings.beatReactivity)
    }
    var introSource by remember { mutableStateOf("first_run") }
    /** outcome: "completed" (watched through), "skip_button" or "took_over" (user did something). */
    fun endIntro(outcome: String) {
        val where = when (val ph = introPhase) {
            is IntroPhase.Showcase -> "showcase_${ph.step + 1}"
            is IntroPhase.Tour     -> "tour_${ph.step + 1}"
            else                   -> "starting"
        }
        if (introPhase != IntroPhase.Off) {
            if (outcome == "completed") {
                Funnel.log(Funnel.ONBOARDING_COMPLETED, Funnel.params("source" to introSource))
            } else {
                Funnel.log(Funnel.ONBOARDING_SKIPPED,
                    Funnel.params("source" to introSource, "method" to outcome, "at" to where))
            }
        }
        if (introPhase is IntroPhase.Showcase || introPhase is IntroPhase.Starting) {
            restoreUserLook()
            if (currentMode == showcaseMode(introPhase, introStartMode)) currentMode = introStartMode
        }
        introPhase = IntroPhase.Off
        FirstRun.markDone(introPrefs)
        kaleidoVm.markImmersiveTooltipShown()
    }

    LaunchedEffect(replayRequests) {
        if (replayRequests > 0 && introPhase == IntroPhase.Off) {
            kaleidoVm.closeSheet()
            introSource = "replay"
            introPhase = IntroPhase.Starting
        }
    }

    // Starting: load the sample (unless the user already has a song), then wait for the
    // renderer, the player and the GDPR form before the showcase begins.
    LaunchedEffect(introPhase == IntroPhase.Starting) {
        if (introPhase != IntroPhase.Starting) return@LaunchedEffect
        if (audioFile == null) {
            try {
                audioFile = loadAndAnalyze(context, FirstRun.sampleTrackUri(context))
            } catch (e: Exception) {
                android.util.Log.w("FirstRun", "Sample track failed to load: ${e.message}")
                endIntro("load_failed"); return@LaunchedEffect
            }
        }
        // Wait for the renderer and player; give the consent check up to 2 s, and never start
        // while another window (e.g. the GDPR form) has focus.
        val t0 = System.currentTimeMillis()
        while (!isRendererReady || preparedUri != audioFile?.uri || !windowInfo.isWindowFocused ||
               (!consentSettled && System.currentTimeMillis() - t0 < 2_000L)) {
            delay(100L)
        }
        introStartMode = currentMode
        introAudioUri  = audioFile?.uri
        if (!isPlaying && !introPrefs.getBoolean(FirstRun.KEY_DEMO_PAUSED, false)) {
            val sample = FirstRun.isSampleTrack(context, audioFile?.uri)
            try {
                if (sample && !demoMuted) mediaPlayer.setVolume(0f, 0f)
                mediaPlayer.start(); isPlaying = true
            } catch (_: IllegalStateException) {}
            // Screen scope, not this effect's: the effect is cancelled the moment the phase
            // changes to Showcase, which would leave the player stuck at volume 0.
            if (sample && !demoMuted) scope.launch { fadeInVolume(mediaPlayer) { demoMuted } }
            if (sample && isPlaying) Funnel.once(context, Funnel.SAMPLE_TRACK_PLAYED,
                Funnel.params("muted" to demoMuted))
        }
        Funnel.log(Funnel.ONBOARDING_STARTED, Funnel.params("source" to introSource))
        introPhase = IntroPhase.Showcase(0)
    }

    // Showcase: one look per step; the user taking over (swipe, settings, export, own song)
    // ends the intro quietly so it never fights them.
    val showcaseStep = (introPhase as? IntroPhase.Showcase)?.step
    LaunchedEffect(showcaseStep) {
        val step = showcaseStep ?: return@LaunchedEffect
        applyShowcaseLook(step, glView, kaleidoSettings, ::restoreUserLook)
        val expected = showcaseMode(introPhase, introStartMode)
        currentMode = expected
        // Real time on screen; the clock stops while another window (GDPR form, shade) has focus.
        var shown = 0L
        var last = android.os.SystemClock.uptimeMillis()
        while (shown < SHOWCASE_STEP_MS) {
            if (currentMode != expected || isSettingsOpen || isWizardOpen || audioFile?.uri != introAudioUri) {
                endIntro("took_over"); return@LaunchedEffect
            }
            delay(100L)
            val now = android.os.SystemClock.uptimeMillis()
            if (windowInfo.isWindowFocused) shown += now - last
            last = now
        }
        if (step < SHOWCASE_STEPS.lastIndex) {
            introPhase = IntroPhase.Showcase(step + 1)
        } else {
            restoreUserLook()
            currentMode = introStartMode
            introPhase = IntroPhase.Tour(0)
        }
    }

    // Tour: keep the real controls on screen while the coach marks point at them.
    LaunchedEffect(introPhase) {
        if (introPhase is IntroPhase.Tour) isToolbarVisible = true
    }

    // ── Export wizard swap ────────────────────────────────────────────────────
    if (isWizardOpen) {
        ExportWizard(
            viewModel = exportVm,
            onClose   = { exportVm.closeWizard() },
        )
        return
    }

    // ── Crop screen swap ──────────────────────────────────────────────────────
    val uri = pendingPhotoUri
    if (showCropper && uri != null) {
        CropSliderScreen(
            photoUri  = uri,
            onCancel  = {
                showCropper = false
                pendingCameraFile?.delete()
                pendingCameraFile = null
                pendingCameraUri  = null
                replacingSlotIndex = null
            },
            onConfirm = { file ->
                onCropConfirm(file)
                showCropper = false
                pendingCameraFile?.delete()
                pendingCameraFile = null
                pendingCameraUri  = null
            },
        )
        return
    }

    val swipeThresholdPx = with(LocalDensity.current) { 80.dp.toPx() }
    var dragAccum    by remember { mutableFloatStateOf(0f) }
    val currentModeIdx = modes.indexOf(currentMode).coerceAtLeast(0)
    val updatedModeIdx = rememberUpdatedState(currentModeIdx)
    val updatedModes   = rememberUpdatedState(modes)

    val title = when (val m = currentMode) {
        Mode.Cyclone     -> "abstrakt"
        is Mode.Builtin  -> "abstrakt / skin ${m.skinIndex}"
        is Mode.UserSlot -> "abstrakt / user ${m.slotIndex + 1}"
        Mode.AddSlot     -> "abstrakt"
    }

    // ── Add-skin entry point — always shows menu; delete option works even when full ──
    fun onAddSkinTapped() {
        showAddSheet = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor),
    ) {
        AnimatedVisibility(
            visible  = isToolbarVisible,
            enter    = slideInVertically { -it } + fadeIn(),
            exit     = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).zIndex(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.72f))
                    // Edge-to-edge: in landscape the cutout / 3-button nav bar sits at the side.
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            lastInteractionMs = System.currentTimeMillis()
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.windowInsetsTopHeight(WindowInsets.safeDrawing))
        // ── Top control row ────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Mic toggle button
            Box(
                modifier = Modifier
                    .onGloballyPositioned { tourTargets[TourTarget.MIC] = it.boundsInRoot() }
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isMicActive) Color(0xFFFF2D78).copy(alpha = 0.20f)
                        else NeonCyan.copy(alpha = 0.15f)
                    )
                    .alpha(if (isRendererReady) 1f else 0.3f)
                    .clickable(enabled = isRendererReady) { onMicToggle() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isMicActive) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = if (isMicActive) "Stop microphone" else "Use microphone",
                    tint = if (isMicActive) Color(0xFFFF2D78) else NeonCyan,
                    modifier = Modifier.size(22.dp),
                )
            }

            // Export button
            Box(
                modifier = Modifier
                    .onGloballyPositioned { tourTargets[TourTarget.EXPORT] = it.boundsInRoot() }
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NeonCyan.copy(alpha = 0.15f))
                    .alpha(if (isRendererReady) 1f else 0.3f)
                    .clickable(enabled = isRendererReady) {
                        exportVm.openWizard(currentMode, audioFile)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text("↓", color = NeonCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            // ✦ Surprise me button — randomize all unlocked params in one tap
            Box(
                modifier = Modifier
                    .onGloballyPositioned { tourTargets[TourTarget.SURPRISE] = it.boundsInRoot() }
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NeonCyan.copy(alpha = 0.15f))
                    .alpha(if (isRendererReady) 1f else 0.3f)
                    .clickable(enabled = isRendererReady) {
                        applyAllRandomChangesToView(glView, lockedParamsFn, Random())
                        Funnel.once(context, Funnel.FIRST_PATTERN_CHANGE, Funnel.params("how" to "surprise"))
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector        = Icons.Default.AutoAwesome,
                    contentDescription = "Surprise me",
                    tint               = NeonCyan,
                    modifier           = Modifier.size(22.dp),
                )
            }

            // "+" button — Add Skin
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NeonCyan.copy(alpha = 0.15f))
                    .alpha(if (isRendererReady) 1f else 0.3f)
                    .clickable(enabled = isRendererReady) { onAddSkinTapped() },
                contentAlignment = Alignment.Center,
            ) {
                Text("+", color = NeonCyan, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }

            // ⚙ Settings button
            Box(
                modifier = Modifier
                    .onGloballyPositioned { tourTargets[TourTarget.SETTINGS] = it.boundsInRoot() }
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NeonCyan.copy(alpha = 0.15f))
                    .clickable { kaleidoVm.openSheet() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector        = Icons.Default.Settings,
                    contentDescription = "Visual settings",
                    tint               = NeonCyan,
                    modifier           = Modifier.size(22.dp),
                )
            }
        }

        // "● LIVE" pulsing indicator
        if (isMicActive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 12.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text          = "● LIVE",
                    color         = Color(0xFFFF2D78).copy(alpha = livePulse.value),
                    fontSize      = 11.sp,
                    fontWeight    = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
        }
                Text(
                    text = title,
                    color = NeonCyan,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        try {
                            audioLauncher.launch(arrayOf("audio/*"))
                        } catch (e: ActivityNotFoundException) {
                            Toast.makeText(context, "No file picker available on this device", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    modifier = Modifier.onGloballyPositioned { tourTargets[TourTarget.PICK_AUDIO] = it.boundsInRoot() },
                ) {
                    Text("Pick audio file", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                // SHAKEDIAG isolation button — DEBUG builds only; not present in release.
                if (BuildConfig.DEBUG) {
                    Spacer(Modifier.height(6.dp))
                    val diagLabel = if (debugForceSilent) "DIAG: SILENT ON" else "DIAG: SILENT OFF"
                    val diagColor = if (debugForceSilent) Color(0xFFFF2D78) else Color(0xFF666666)
                    TextButton(onClick = {
                        debugForceSilent = !debugForceSilent
                        glView.setDebugForceSilent(debugForceSilent)
                        android.util.Log.d("SHAKEDIAG",
                            "forceSilent toggled -> $debugForceSilent  " +
                            "(if shake PERSISTS -> renderer-driven; if STOPS -> audio-driven)")
                    }) {
                        Text(diagLabel, color = diagColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                audioFile?.let { af ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${af.durationMs / 1000}s · ${af.sampleRate} Hz · " +
                            if (af.channelCount == 1) "mono" else "stereo",
                        color = DimWhite,
                        fontSize = 13.sp,
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isRendererReady) 1f else 0.3f),
                    verticalAlignment    = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    DotsRow(
                        modes = modes,
                        currentMode = currentMode,
                        currentModeIdx = currentModeIdx,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick  = {
                            val next = pickRandomMode(currentMode, SkinSlotRegistry.listAvailableModes())
                            if (next != currentMode) Funnel.once(context, Funnel.FIRST_PATTERN_CHANGE, Funnel.params("how" to "shuffle"))
                            currentMode = next
                        },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector        = Icons.Default.Shuffle,
                            contentDescription = "Shuffle skin",
                            tint               = NeonCyan,
                            modifier           = Modifier.size(16.dp),
                        )
                    }
                }

                // ── AdMob banner ──────────────────────────────────────────────────
                val billingManager = (LocalContext.current.applicationContext as AbstraktApp).billingManager
                val hasPro by billingManager.hasProState.collectAsState()
                val showAds = !hasPro
                // Same banner as before; it only requests an ad once UMP consent allows it.
                val adsReady by AdsConsent.adsReady.collectAsState()
                if (showAds) {
                    Spacer(Modifier.height(8.dp))
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            // Recorded so intro captions/cards can keep clear of the banner.
                            .onGloballyPositioned { tourTargets[TourTarget.BANNER] = it.boundsInRoot() },
                        factory = { ctx ->
                            com.google.android.gms.ads.AdView(ctx).apply {
                                setAdSize(com.google.android.gms.ads.AdSize.BANNER)
                                adUnitId = AdUnits.bannerId
                            }
                        },
                        update = { adView ->
                            if (adsReady && adView.tag != "loaded") {
                                adView.tag = "loaded"
                                adView.loadAd(com.google.android.gms.ads.AdRequest.Builder().build())
                            }
                        },
                    )
                }

                if (audioFile != null && !isLoading && currentMode != Mode.AddSlot) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (isPlaying) {
                                mediaPlayer.pause()
                                isPlaying = false
                            } else {
                                try {
                                    mediaPlayer.start()
                                    isPlaying = true
                                } catch (_: IllegalStateException) {}
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPlaying) Color(0xFFFF2D78) else NeonCyan,
                        ),
                    ) {
                        Text(
                            text = if (isPlaying) "Pause" else "Play",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
                Spacer(Modifier.navigationBarsPadding())
            }  // end chrome Column
        }  // end AnimatedVisibility

        // ── Base layer: GL canvas fills the full screen ───────────────────────
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            // Visualizer canvas / AddSlot prompt.
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    currentMode == Mode.AddSlot -> AddSlotPrompt(
                        onClick      = { onAddSkinTapped() },
                        onDelete     = { showDeletePicker = true },
                        hasUserSkins = SkinSlotRegistry.filledSlots().isNotEmpty(),
                        onSwipe      = { delta -> dragAccum += delta },
                        onSwipeEnd   = {
                            val idx      = updatedModeIdx.value
                            val modeList = updatedModes.value
                            val next = when {
                                dragAccum >  swipeThresholdPx ->
                                    modeList.getOrElse(idx - 1) { modeList.first() }
                                dragAccum < -swipeThresholdPx ->
                                    modeList.getOrElse(idx + 1) { modeList.last() }
                                else -> currentMode
                            }
                            if (next != currentMode) Funnel.once(context, Funnel.FIRST_PATTERN_CHANGE, Funnel.params("how" to "swipe"))
                            currentMode = next
                            dragAccum = 0f
                        },
                    )
                    isLoading -> CircularProgressIndicator(color = NeonCyan)
                    errorMsg != null -> Text(
                        text = "Error: $errorMsg",
                        color = Color(0xFFFF4040),
                        fontSize = 14.sp,
                    )
                    else -> GlCanvas(
                        glView = glView,
                        audioFile = audioFile,
                        playbackFraction = playbackFraction,
                        currentMode = currentMode,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Mosaic generation overlay — shown while generateMosaic() runs.
                if (isMosaicGenerating) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(56.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("Generating mosaic…", color = DimWhite, fontSize = 16.sp)
                        }
                    }
                }

                // Capture Mosaic HUD — non-blocking corner chip while 64-frame capture runs.
                if (isCapturing) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 16.dp, end = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text       = "Capturing… ($captureProgress/64)",
                            color      = NeonCyan,
                            fontSize   = 12.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }

                // Loading overlay — fades out once the GL renderer signals ready.
                if (loadingOverlayAlpha > 0f && currentMode != Mode.AddSlot && !isLoading && errorMsg == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = loadingOverlayAlpha)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.alpha(loadingOverlayAlpha),
                        ) {
                            CircularProgressIndicator(
                                color    = NeonCyan,
                                modifier = Modifier.size(56.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("Loading visualizer...", color = DimWhite, fontSize = 16.sp)
                        }
                    }
                }

                // Transparent overlay — above GLSurfaceView, captures swipe + long-press.
                // Only when GL is active and ready (AddSlotPrompt handles its own gestures).
                if (currentMode != Mode.AddSlot && !isLoading && errorMsg == null && isRendererReady) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(kaleidoSettings.lightningEnabled) {
                                if (!kaleidoSettings.lightningEnabled) return@pointerInput
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val c = event.changes.firstOrNull() ?: continue
                                        glView.setLightningTouch(
                                            c.position.x / size.width.toFloat(),
                                            c.position.y / size.height.toFloat(),
                                            c.pressed,
                                        )
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        val idx      = updatedModeIdx.value
                                        val modeList = updatedModes.value
                                        val next = when {
                                            dragAccum >  swipeThresholdPx ->
                                                modeList.getOrElse(idx - 1) { modeList.first() }
                                            dragAccum < -swipeThresholdPx ->
                                                modeList.getOrElse(idx + 1) { modeList.last() }
                                            else -> currentMode
                                        }
                                        if (next != currentMode) Funnel.once(context, Funnel.FIRST_PATTERN_CHANGE, Funnel.params("how" to "swipe"))
                            currentMode = next
                                        dragAccum = 0f
                                    },
                                    onHorizontalDrag = { _, delta -> dragAccum += delta },
                                )
                            }
                            .pointerInput(currentMode) {
                                detectTapGestures(
                                    onTap = {
                                        lastInteractionMs = System.currentTimeMillis()
                                        isToolbarVisible  = true
                                    },
                                    onLongPress = {
                                        if (currentMode is Mode.UserSlot) showSlotSheet = true
                                        else glView.triggerPainterStatsDump()
                                    },
                                )
                            },
                    )
                }

                if (hintAlpha > 0f) {
                    Text(
                        text = "← swipe to change mode →",
                        color = NeonCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.alpha(hintAlpha),
                    )
                }

                // Shape name flash — appears on cycle, fades after ~1.5s.
                if (flashAlpha.value > 0.001f) {
                    Text(
                        text = currentShapeName,
                        style = MaterialTheme.typography.displayLarge,
                        color = NeonCyan.copy(alpha = flashAlpha.value),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(
                                color = Color.Black.copy(alpha = flashAlpha.value * 0.5f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .padding(horizontal = 32.dp, vertical = 16.dp),
                    )
                }
            }
        }  // end base layer Box

        // ── First-launch immersive tooltip ────────────────────────────────────
        if (!hasShownImmersiveTooltip && !isToolbarVisible && introPhase == IntroPhase.Off) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(2f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.80f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(24.dp)
                    .clickable { kaleidoVm.markImmersiveTooltipShown() },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector        = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint               = NeonCyan,
                        modifier           = Modifier.size(48.dp),
                    )
                    Text(
                        text       = "Tap anywhere",
                        color      = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp,
                    )
                    Text(
                        text     = "to reveal controls",
                        color    = Color.White,
                        fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text      = "Tap to dismiss",
                        color     = DimWhite,
                        fontSize  = 11.sp,
                        fontStyle = FontStyle.Italic,
                    )
                }
            }
        }
    }

    // ── Demo-track controls: top-left, clear of the right-aligned toolbar and the banner ──
    if (FirstRun.isSampleTrack(context, audioFile?.uri) && !isWizardOpen) {
        DemoAudioControls(
            muted     = demoMuted,
            playing   = isPlaying,
            onMute    = {
                demoMuted = !demoMuted
                introPrefs.edit().putBoolean(FirstRun.KEY_DEMO_MUTED, demoMuted).apply()
                if (demoMuted) Funnel.log(Funnel.DEMO_MUTED,
                    Funnel.params("during_intro" to (introPhase != IntroPhase.Off)))
                val v = if (demoMuted) 0f else 1f
                try { mediaPlayer.setVolume(v, v) } catch (_: IllegalStateException) {}
            },
            onPlayPause = {
                if (isPlaying) {
                    try { mediaPlayer.pause() } catch (_: IllegalStateException) {}
                    isPlaying = false
                } else {
                    try { mediaPlayer.start(); isPlaying = true } catch (_: IllegalStateException) {}
                    if (isPlaying) Funnel.once(context, Funnel.SAMPLE_TRACK_PLAYED,
                        Funnel.params("muted" to demoMuted))
                }
                introPrefs.edit().putBoolean(FirstRun.KEY_DEMO_PAUSED, !isPlaying).apply()
            },
            toolbarBottomPx = tourTargets[TourTarget.MIC]?.bottom,
        )
    }

    // ── First-run intro overlays (drawn last, clear of the banner) ─────────────
    when (val phase = introPhase) {
        is IntroPhase.Showcase -> Box(
            Modifier.fillMaxSize(),
            contentAlignment = if (LocalConfiguration.current.screenWidthDp > LocalConfiguration.current.screenHeightDp)
                Alignment.BottomStart else Alignment.BottomCenter,
        ) {
            ShowcaseCaption(step = phase.step, onSkip = { endIntro("skip_button") },
                            avoid = tourTargets[TourTarget.BANNER])
        }
        is IntroPhase.Tour -> CoachMarkOverlay(
            step        = phase.step,
            targets     = tourTargets,
            onNext      = {
                if (phase.step < TOUR_STEPS.lastIndex) introPhase = IntroPhase.Tour(phase.step + 1)
                else endIntro("completed")
            },
            onSkip      = { endIntro("skip_button") },
            avoid       = tourTargets[TourTarget.BANNER],
            onExportNow = {
                endIntro("completed")
                exportVm.openWizard(currentMode, audioFile)
            },
        )
        else -> {}
    }

    // ── Long-press bottom sheet ───────────────────────────────────────────────
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    if (showSlotSheet) {
        val slotMode = currentMode as? Mode.UserSlot
        ModalBottomSheet(
            onDismissRequest = { showSlotSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF1A1A24),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Skin ${(slotMode?.slotIndex ?: 0) + 1}",
                    color = NeonCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                TextButton(
                    onClick = {
                        showSlotSheet = false
                        slotMode?.let { replacingSlotIndex = it.slotIndex }
                        showAddSheet = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Replace photo", color = NeonCyan, fontSize = 16.sp)
                }
                TextButton(
                    onClick = { showSlotSheet = false; showClearConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Clear this slot", color = Color(0xFFFF4040), fontSize = 16.sp)
                }
                TextButton(
                    onClick = { showSlotSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Cancel", color = DimWhite, fontSize = 16.sp)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // ── Add-skin bottom sheet ─────────────────────────────────────────────────
    fun startCaptureMosaic() {
        val slotIdx = SkinSlotRegistry.firstEmptySlotIndex() ?: run {
            Toast.makeText(context, "All 10 slots full", Toast.LENGTH_SHORT).show()
            return
        }
        isCapturing     = true
        captureProgress = 0
        glView.captureMosaicController().requestCapture(
            fboWidth  = glView.kaleidoFboWidth(),
            fboHeight = glView.kaleidoFboHeight(),
            onComplete = { buffers ->
                scope.launch {
                    val dir     = File(context.filesDir, "user_skins").also { it.mkdirs() }
                    val outFile = File(dir, "capture_${System.currentTimeMillis()}.jpg")
                    try {
                        MosaicAssembler.assembleCaptureMosaic(context, buffers, outFile)
                        withContext(Dispatchers.Main) {
                            SkinSlotRegistry.fillSlot(slotIdx, outFile)
                            registryVersion++
                            currentMode     = Mode.UserSlot(slotIdx)
                            captureProgress = 0
                            isCapturing     = false
                            Toast.makeText(context, "Captured to slot ${slotIdx + 1}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            captureProgress = 0
                            isCapturing     = false
                            Toast.makeText(context, "Capture failed: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onCancel = {
                captureProgress = 0
                isCapturing     = false
            },
        )
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState       = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor   = Color(0xFF1A1A24),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    "Add a Skin",
                    color      = NeonCyan,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.padding(bottom = 8.dp),
                )
                TextButton(
                    onClick  = { showAddSheet = false; onTakePhoto() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Take Photo", color = NeonCyan, fontSize = 16.sp)
                }
                TextButton(
                    onClick  = { showAddSheet = false; onPickGallery() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pick from Gallery", color = NeonCyan, fontSize = 16.sp)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { excludeDefaultSkins = !excludeDefaultSkins }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked         = excludeDefaultSkins,
                        onCheckedChange = { excludeDefaultSkins = it },
                        colors          = CheckboxDefaults.colors(checkedColor = NeonCyan),
                    )
                    Text("Exclude default skins", fontSize = 14.sp, color = DimWhite)
                }

                val mosaicSources = remember(registryVersion, excludeDefaultSkins, builtinSnapshotFiles) {
                    SkinSlotRegistry.filledSlots().map { it.file } +
                        (if (!excludeDefaultSkins) builtinSnapshotFiles else emptyList())
                }
                val canMosaic = mosaicSources.isNotEmpty()

                TextButton(
                    onClick = {
                        showAddSheet = false
                        scope.launch {
                            isMosaicGenerating = true
                            try {
                                val builtins = if (excludeDefaultSkins) emptyList()
                                              else PainterSnapshotter.ensureBuiltinSnapshots(context)
                                val userFiles = SkinSlotRegistry.filledSlots().map { it.file }
                                val sources   = userFiles + builtins
                                if (sources.isEmpty()) return@launch
                                val slotIdx = SkinSlotRegistry.firstEmptySlotIndex()
                                if (slotIdx == null) {
                                    Toast.makeText(context, "All 10 slots full — clear one first", Toast.LENGTH_SHORT).show()
                                    return@launch
                                }
                                val dir     = File(context.filesDir, "user_skins").also { it.mkdirs() }
                                val outFile = File(dir, "mosaic_${System.currentTimeMillis()}.jpg")
                                MosaicGenerator.generateMosaic(context, sources, outFile)
                                SkinSlotRegistry.fillSlot(slotIdx, outFile)
                                registryVersion++
                                currentMode = Mode.UserSlot(slotIdx)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Mosaic failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isMosaicGenerating = false
                            }
                        }
                    },
                    enabled  = canMosaic,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Random Mosaic", color = if (canMosaic) NeonCyan else DimWhite, fontSize = 16.sp)
                }
                if (!canMosaic) {
                    Text(
                        "Add a photo skin first or include defaults.",
                        color    = DimWhite.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }

                val canCaptureMosaic = remember(registryVersion, isCapturing) {
                    !SkinSlotRegistry.isFull() && !isCapturing
                }
                TextButton(
                    onClick = {
                        showAddSheet = false
                        if (currentMode == Mode.AddSlot) {
                            showCapturePickerFor = true
                        } else {
                            startCaptureMosaic()
                        }
                    },
                    enabled  = canCaptureMosaic,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Capture Mosaic", color = if (canCaptureMosaic) NeonCyan else DimWhite, fontSize = 16.sp)
                }
                if (SkinSlotRegistry.isFull()) {
                    Text(
                        "All slots full — clear one first.",
                        color    = DimWhite.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                val canDelete = SkinSlotRegistry.filledSlots().isNotEmpty()
                TextButton(
                    onClick  = { showAddSheet = false; showDeletePicker = true },
                    enabled  = canDelete,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF4040))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete a skin", color = Color(0xFFFF4040), fontSize = 16.sp)
                }
                Text(
                    "Photos: 1024×256 to 8000×6000, max 50 MB",
                    color    = DimWhite.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                )
            }
        }
    }

    // ── Capture-skin picker (launched from AddSlot) ───────────────────────────
    if (showCapturePickerFor) {
        SkinPickerDialog(
            builtinSnapshots = builtinSnapshotFiles,
            userSlots        = SkinSlotRegistry.filledSlots(),
            purpose          = SkinPickerPurpose.CAPTURE,
            onPick           = { _, _, mode ->
                showCapturePickerFor = false
                currentMode = mode
                scope.launch {
                    // Wait for GL to finish remounting and create the FBO.
                    // GlCanvas reattaches on currentMode change; FBO is allocated
                    // in onSurfaceChanged which fires after layout.
                    val timeoutMs = 3000L
                    val pollMs    = 50L
                    var waited    = 0L
                    var fboReady  = false
                    while (waited < timeoutMs) {
                        if (glView.kaleidoFboWidth() > 0 && glView.kaleidoFboHeight() > 0) {
                            fboReady = true
                            break
                        }
                        delay(pollMs)
                        waited += pollMs
                    }
                    if (fboReady) {
                        startCaptureMosaic()
                    } else {
                        Toast.makeText(
                            context,
                            "Couldn't capture — try again in a moment",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                }
            },
            onDismiss = { showCapturePickerFor = false },
        )
    }

    // ── Clear confirmation dialog ─────────────────────────────────────────────
    if (showClearConfirm) {
        val slotMode = currentMode as? Mode.UserSlot
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = Color(0xFF1A1A24),
            title = { Text("Remove this skin?", color = NeonCyan) },
            text  = { Text("This cannot be undone.", color = DimWhite) },
            confirmButton = {
                TextButton(onClick = {
                    showClearConfirm = false
                    val idx = slotMode?.slotIndex ?: return@TextButton
                    val old = SkinSlotRegistry.filledSlots().find { it.index == idx }?.file
                    if (old != null) glView.invalidateUserSkinTexture(old.absolutePath)
                    SkinSlotRegistry.clearSlot(idx)
                    registryVersion++
                    // Navigate to the mode before the one just removed.
                    val newModes = buildList {
                        add(Mode.Cyclone)
                        for (i in 1..5) add(Mode.Builtin(i))
                        for (slot in SkinSlotRegistry.filledSlots()) add(Mode.UserSlot(slot.index))
                        if (SkinSlotRegistry.firstEmptySlotIndex() != null) add(Mode.AddSlot)
                    }
                    val removedIdx = modes.indexOf(slotMode)
                    currentMode = newModes.getOrElse(
                        (removedIdx - 1).coerceAtLeast(0)
                    ) { Mode.Cyclone }
                }) {
                    Text("Remove", color = Color(0xFFFF4040))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = DimWhite)
                }
            },
        )
    }

    // ── Delete-skin picker dialog ─────────────────────────────────────────────
    if (showDeletePicker) {
        val filledSlots = SkinSlotRegistry.filledSlots()
        AlertDialog(
            onDismissRequest = { showDeletePicker = false },
            containerColor   = Color(0xFF1A1A24),
            title = { Text("Delete a skin", color = NeonCyan) },
            text  = {
                if (filledSlots.isEmpty()) {
                    Text("No user skins to delete.", color = DimWhite)
                } else {
                    LazyVerticalGrid(
                        columns               = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp),
                        modifier              = Modifier.height(300.dp),
                    ) {
                        items(filledSlots, key = { it.index }) { slot ->
                            UserSkinThumbnail(
                                file    = slot.file,
                                label   = "Slot ${slot.index + 1}",
                                onClick = {
                                    skinSlotPendingDelete = slot.index
                                    showDeletePicker = false
                                },
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDeletePicker = false }) {
                    Text("Cancel", color = DimWhite)
                }
            },
        )
    }

    // ── Delete-skin confirmation dialog ───────────────────────────────────────
    val pendingDeleteIdx = skinSlotPendingDelete
    if (pendingDeleteIdx != null) {
        AlertDialog(
            onDismissRequest = { skinSlotPendingDelete = null },
            containerColor   = Color(0xFF1A1A24),
            title = { Text("Delete this skin?", color = NeonCyan) },
            text  = { Text("Slot ${pendingDeleteIdx + 1} will be permanently removed.", color = DimWhite) },
            confirmButton = {
                TextButton(onClick = {
                    val old = SkinSlotRegistry.filledSlots().find { it.index == pendingDeleteIdx }?.file
                    if (old != null) glView.invalidateUserSkinTexture(old.absolutePath)
                    SkinSlotRegistry.clearSlot(pendingDeleteIdx)
                    registryVersion++
                    skinSlotPendingDelete = null
                    if (currentMode == Mode.UserSlot(pendingDeleteIdx)) {
                        val newModes = buildList {
                            add(Mode.Cyclone)
                            for (i in 1..5) add(Mode.Builtin(i))
                            for (slot in SkinSlotRegistry.filledSlots()) add(Mode.UserSlot(slot.index))
                            if (SkinSlotRegistry.firstEmptySlotIndex() != null) add(Mode.AddSlot)
                        }
                        val removedIdx = modes.indexOf(Mode.UserSlot(pendingDeleteIdx))
                        currentMode = newModes.getOrElse(
                            (removedIdx - 1).coerceAtLeast(0)
                        ) { Mode.Cyclone }
                    }
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { skinSlotPendingDelete = null }) {
                    Text("Cancel", color = DimWhite)
                }
            },
        )
    }

    // ── Kaleido settings sheet ────────────────────────────────────────────────
    if (isSettingsOpen) {
        ModalBottomSheet(
            onDismissRequest = { kaleidoVm.closeSheet() },
            sheetState       = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor   = Color(0xFF1A1A24).copy(alpha = 0.85f),
            scrimColor       = Color.Black.copy(alpha = 0.2f),
        ) {
            KaleidoSettingsContent(
                settings                     = kaleidoSettings,
                onShapeKindChange            = { kaleidoVm.setShapeKind(it) },
                onInvertColorsChange         = { kaleidoVm.setInvertColors(it) },
                onFoldCountChange            = { kaleidoVm.setFoldCount(it) },
                onSquareRotationLockedChange = { kaleidoVm.setSquareRotationLocked(it) },
                onFrameShapeChange           = { kaleidoVm.setFrameShape(it) },
                onFrameColorChange           = { kaleidoVm.setFrameColorArgb(it) },
                onZoomMultiplierChange       = { kaleidoVm.setZoomMultiplier(it) },
                onResetZoom                  = { kaleidoVm.resetZoomMultiplier() },
                onColorizeEnabledChange      = { kaleidoVm.setColorizeEnabled(it) },
                onColorizeHueChange          = { kaleidoVm.setColorizeHue(it) },
                onDistortionEnabledChange    = { kaleidoVm.setDistortionEnabled(it) },
                onDistortionAmplitudeChange  = { kaleidoVm.setDistortionAmplitude(it) },
                onDistortionFrequencyChange  = { kaleidoVm.setDistortionFrequency(it) },
                onDistortionPlusEnabledChange = { kaleidoVm.setDistortionPlusEnabled(it) },
                onDistortionPlusYawChange    = { kaleidoVm.setDistortionPlusYaw(it) },
                onDistortionPlusPitchChange  = { kaleidoVm.setDistortionPlusPitch(it) },
                onDistortionPlusRollChange   = { kaleidoVm.setDistortionPlusRoll(it) },
                onPartyEnabledChange         = { kaleidoVm.setPartyEnabled(it) },
                onRandomEnabledChange        = { kaleidoVm.setRandomEnabled(it) },
                onPartyIntensityChange       = { kaleidoVm.setPartyIntensity(it) },
                onBassZoomIntensityChange    = { kaleidoVm.setBassZoomIntensity(it) },
                onContrastChange             = { kaleidoVm.setContrast(it) },
                onContrastPassesChange       = { kaleidoVm.setContrastPasses(it) },
                onSaturationChange            = { kaleidoVm.setSaturation(it) },
                onPitchToHueChange            = { kaleidoVm.setPitchToHue(it) },
                onKeyChangePartyTriggerChange = { kaleidoVm.setKeyChangePartyTrigger(it) },
                onBpmRotationLockChange       = { kaleidoVm.setBpmRotationLock(it) },
                onBeatsPerRevolutionChange    = { kaleidoVm.setBeatsPerRevolution(it) },
                onReactiveEnabledChange          = { kaleidoVm.setReactiveEnabled(it) },
                onReactiveIntensityChange        = { kaleidoVm.setReactiveIntensity(it) },
                onChromaAberrationEnabledChange  = { kaleidoVm.setChromaAberrationEnabled(it) },
                onChromaAberrationIntensityChange = { kaleidoVm.setChromaAberrationIntensity(it) },
                onChromaAberrationAudioReactChange = { kaleidoVm.setChromaAberrationAudioReact(it) },
                onSuddenWarpEnabledChange        = { kaleidoVm.setSuddenWarpEnabled(it) },
                onLightningEnabledChange         = { kaleidoVm.setLightningEnabled(it) },
                onLightningSpritesLimit5sChange  = { kaleidoVm.setLightningSpritesLimit5s(it) },
                onBlackholeEnabledChange      = { kaleidoVm.setBlackholeEnabled(it) },
                onBlackholeStrengthChange     = { kaleidoVm.setBlackholeStrength(it) },
                onBlackholeShrinkRateChange   = { kaleidoVm.setBlackholeShrinkRate(it) },
                onBlackholeAlphaRadiusChange  = { kaleidoVm.setBlackholeAlphaRadius(it) },
                onBlackholeWanderAmountChange = { kaleidoVm.setBlackholeWanderAmount(it) },
                onPaletteModeChange      = { kaleidoVm.setPaletteMode(it) },
                onPaletteTintChange      = { kaleidoVm.setPaletteTint(it) },
                onPaletteMonoHueChange   = { kaleidoVm.setPaletteMonoHue(it) },
                onHarmonyTypeChange      = { kaleidoVm.setHarmonyType(it) },
                onHarmonyAnchorHueChange = { kaleidoVm.setHarmonyAnchorHue(it) },
                onHarmonySaturationChange = { kaleidoVm.setHarmonySaturation(it) },
                onHarmonyValueChange     = { kaleidoVm.setHarmonyValue(it) },
                onHarmonyStrengthChange  = { kaleidoVm.setHarmonyStrength(it) },
                onLutSelectionChange     = { kaleidoVm.setLutSelection(it) },
                onLutStrengthChange      = { kaleidoVm.setLutStrength(it) },
                onBundleApply                 = {
                    it.applyToView(glView)
                    Funnel.once(context, Funnel.FIRST_PATTERN_CHANGE, Funnel.params("how" to "style_bundle"))
                },
                onToggleLock                  = { kaleidoVm.toggleLock(it) },
            )
        }
    }
}

// ── Camera helpers ────────────────────────────────────────────────────────────

private fun launchCamera(context: Context, onReady: (File, Uri) -> Unit) {
    val dir  = File(context.filesDir, "camera_captures").also { it.mkdirs() }
    val file = File(dir, "cap_${System.currentTimeMillis()}.jpg")
    val uri  = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file,
    )
    onReady(file, uri)
}

// ── Dots indicator ────────────────────────────────────────────────────────────

@Composable
private fun DotsRow(
    modes: List<Mode>,
    currentMode: Mode,
    currentModeIdx: Int,
    modifier: Modifier = Modifier,
) {
    val hasEllipsis = SkinSlotRegistry.hasMoreEmptyAfterFirst()
    val totalDots   = modes.size + (if (hasEllipsis) 3 else 0)
    val listState   = rememberLazyListState()

    LaunchedEffect(currentModeIdx) {
        if (totalDots > 12) listState.animateScrollToItem(currentModeIdx.coerceAtLeast(0))
    }

    if (totalDots <= 12) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            modes.forEachIndexed { i, mode -> ModeDot(mode, active = i == currentModeIdx) }
            if (hasEllipsis) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(DimWhite.copy(alpha = 0.20f)),
                    )
                }
            }
        }
    } else {
        LazyRow(
            modifier = modifier,
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            itemsIndexed(modes) { i, mode -> ModeDot(mode, active = i == currentModeIdx) }
            if (hasEllipsis) {
                items(3) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(DimWhite.copy(alpha = 0.20f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeDot(mode: Mode, active: Boolean) {
    if (mode == Mode.AddSlot) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = if (active) NeonCyan else DimWhite.copy(alpha = 0.30f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "+",
                color = if (active) NeonCyan else DimWhite.copy(alpha = 0.30f),
                fontSize = 5.sp,
                lineHeight = 8.sp,
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (active) NeonCyan else DimWhite.copy(alpha = 0.30f)),
        )
    }
}

// ── AddSlot prompt ────────────────────────────────────────────────────────────

@Composable
private fun AddSlotPrompt(
    onClick: () -> Unit,
    onDelete: () -> Unit,
    hasUserSkins: Boolean,
    onSwipe: (Float) -> Unit,
    onSwipeEnd: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = { onSwipeEnd() },
                    onHorizontalDrag = { _, delta -> onSwipe(delta) },
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("+", color = NeonCyan, fontSize = 64.sp, fontWeight = FontWeight.Light)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onClick,
            colors  = ButtonDefaults.buttonColors(containerColor = NeonCyan),
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
            Spacer(Modifier.width(8.dp))
            Text("Add a skin", color = Color.Black, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick  = onDelete,
            enabled  = hasUserSkins,
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Delete a skin")
        }
    }
}

// ── GL canvas ─────────────────────────────────────────────────────────────────

@Composable
private fun GlCanvas(
    glView: AbstraktGLSurfaceView,
    audioFile: AudioFile?,
    playbackFraction: Float,
    currentMode: Mode,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { glView },
        update  = { view ->
            view.setAudioFile(audioFile)
            view.setPlaybackFraction(playbackFraction)
            view.setGlMode(GlVizMode.CYCLONE)
            view.setCurrentMode(currentMode)

            when (val m = currentMode) {
                Mode.AddSlot -> { /* not rendered */ }
                else -> {
                    val cfg = skinConfigForMode(m)
                    val userPath = if (m is Mode.UserSlot)
                        SkinSlotRegistry.filledSlots().find { it.index == m.slotIndex }?.file?.absolutePath
                    else null
                    view.setPainter(cfg.painter)
                    view.setSkinIndex(cfg.skinIndex)
                    view.setUserSkinFile(userPath)
                    view.setRibbonColor(cfg.rr, cfg.rg, cfg.rb)
                    view.setBeatThreshold(cfg.beatThreshold)
                }
            }
        },
        modifier = modifier,
    )
}

// ── Kaleido settings sheet content ────────────────────────────────────────────

@Composable
private fun SettingsSectionHeader(title: String) {
    Spacer(Modifier.height(12.dp))
    Text(
        text          = title.uppercase(),
        style         = MaterialTheme.typography.labelMedium,
        color         = NeonCyan,
        letterSpacing = 1.5.sp,
    )
    Spacer(Modifier.height(4.dp))
    Box(
        Modifier.fillMaxWidth().height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    )
    Spacer(Modifier.height(8.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LockIconButton(
    param: LockableParam,
    lockedParams: Set<LockableParam>,
    onToggle: (LockableParam) -> Unit,
    modifier: Modifier = Modifier,
) {
    val locked = param in lockedParams
    IconButton(onClick = { onToggle(param) }, modifier = modifier) {
        Icon(
            imageVector        = if (locked) Icons.Filled.Lock else Icons.Filled.LockOpen,
            contentDescription = if (locked) "Unlock ${param.name}" else "Lock ${param.name}",
            tint               = if (locked) NeonCyan else DimWhite.copy(alpha = 0.5f),
            modifier           = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun KaleidoSettingsContent(
    settings: KaleidoSettings,
    onShapeKindChange: (ShapeKind) -> Unit,
    onInvertColorsChange: (Boolean) -> Unit,
    onFoldCountChange: (Int) -> Unit,
    onSquareRotationLockedChange: (Boolean) -> Unit,
    onFrameShapeChange: (FrameShape) -> Unit,
    onFrameColorChange: (Long) -> Unit,
    onZoomMultiplierChange: (Float) -> Unit,
    onResetZoom: () -> Unit,
    onColorizeEnabledChange: (Boolean) -> Unit,
    onColorizeHueChange: (Float) -> Unit,
    onDistortionEnabledChange: (Boolean) -> Unit,
    onDistortionAmplitudeChange: (Float) -> Unit,
    onDistortionFrequencyChange: (Float) -> Unit,
    onDistortionPlusEnabledChange: (Boolean) -> Unit,
    onDistortionPlusYawChange: (Float) -> Unit,
    onDistortionPlusPitchChange: (Float) -> Unit,
    onDistortionPlusRollChange: (Float) -> Unit,
    onPartyEnabledChange: (Boolean) -> Unit,
    onRandomEnabledChange: (Boolean) -> Unit,
    onPartyIntensityChange: (Float) -> Unit,
    onReactiveEnabledChange: (Boolean) -> Unit,
    onReactiveIntensityChange: (Float) -> Unit,
    onBassZoomIntensityChange: (Float) -> Unit,
    onContrastChange: (Float) -> Unit,
    onContrastPassesChange: (Int) -> Unit,
    onSaturationChange: (Float) -> Unit,
    onPitchToHueChange: (Boolean) -> Unit,
    onKeyChangePartyTriggerChange: (Boolean) -> Unit,
    onBpmRotationLockChange: (Boolean) -> Unit,
    onBeatsPerRevolutionChange: (Int) -> Unit,
    onChromaAberrationEnabledChange: (Boolean) -> Unit,
    onChromaAberrationIntensityChange: (Float) -> Unit,
    onChromaAberrationAudioReactChange: (Boolean) -> Unit,
    onSuddenWarpEnabledChange: (Boolean) -> Unit,
    onLightningEnabledChange: (Boolean) -> Unit,
    onLightningSpritesLimit5sChange: (Boolean) -> Unit,
    onBlackholeEnabledChange: (Boolean) -> Unit,
    onBlackholeStrengthChange: (Float) -> Unit,
    onBlackholeShrinkRateChange: (Float) -> Unit,
    onBlackholeAlphaRadiusChange: (Float) -> Unit,
    onBlackholeWanderAmountChange: (Float) -> Unit,
    onPaletteModeChange: (PaletteMode) -> Unit,
    onPaletteTintChange: (Float) -> Unit,
    onPaletteMonoHueChange: (Float) -> Unit,
    onHarmonyTypeChange: (ColorHarmony) -> Unit,
    onHarmonyAnchorHueChange: (Float) -> Unit,
    onHarmonySaturationChange: (Float) -> Unit,
    onHarmonyValueChange: (Float) -> Unit,
    onHarmonyStrengthChange: (Float) -> Unit,
    onLutSelectionChange: (String) -> Unit,
    onLutStrengthChange: (Float) -> Unit,
    onBundleApply: (StyleBundle) -> Unit,
    onToggleLock: (LockableParam) -> Unit,
) {
    var showColorPicker by rememberSaveable { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val sheetContext = LocalContext.current
    val assetLuts = remember { BuiltinLuts.listFromAssets(sheetContext.assets) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Text(
            "Kaleido Settings",
            style = MaterialTheme.typography.titleLarge,
            color = NeonCyan,
        )

        // ── STYLE BUNDLES ─────────────────────────────────────────────────────
        SettingsSectionHeader("Style bundles")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding        = PaddingValues(horizontal = 4.dp),
        ) {
            items(StyleBundle.ALL) { bundle ->
                FilterChip(
                    selected    = false,
                    onClick     = { onBundleApply(bundle) },
                    label       = { Text(bundle.name) },
                )
            }
        }

        // ── GEOMETRY ─────────────────────────────────────────────────────────
        SettingsSectionHeader("Geometry")
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LazyRow(
                modifier              = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding        = PaddingValues(horizontal = 4.dp),
            ) {
                items(ShapeKind.entries.toList()) { kind ->
                    FilterChip(
                        selected    = settings.shapeKind == kind,
                        onClick     = { onShapeKindChange(kind) },
                        label       = { Text(kind.name) },
                        leadingIcon = if (settings.shapeKind == kind) {
                            { Icon(Icons.Default.Check, contentDescription = null) }
                        } else null,
                    )
                }
            }
            LockIconButton(LockableParam.SHAPE_KIND, settings.lockedParams, onToggleLock)
        }

        // ── KALEIDOSCOPE ─────────────────────────────────────────────────────
        SettingsSectionHeader("Kaleidoscope")
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Fold count: ${settings.foldCount}",
                style    = MaterialTheme.typography.bodyLarge,
                color    = Color.White,
                modifier = Modifier.weight(1f),
            )
            LockIconButton(LockableParam.FOLD_COUNT, settings.lockedParams, onToggleLock)
        }
        Slider(
            value         = settings.foldCount.toFloat(),
            onValueChange = { onFoldCountChange(it.toInt()) },
            valueRange    = 2f..24f,
            steps         = 21,
        )
        Text(
            text  = foldCountHint(settings.foldCount),
            style = MaterialTheme.typography.bodySmall,
            color = DimWhite,
        )

        if (settings.foldCount == 4) {
            Spacer(Modifier.height(12.dp))
            Text("Orientation", style = MaterialTheme.typography.bodyLarge, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected    = !settings.squareRotationLocked,
                    onClick     = { onSquareRotationLockedChange(false) },
                    label       = { Text("Diamond") },
                    leadingIcon = if (!settings.squareRotationLocked) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                    modifier    = Modifier.weight(1f),
                )
                FilterChip(
                    selected    = settings.squareRotationLocked,
                    onClick     = { onSquareRotationLockedChange(true) },
                    label       = { Text("Square") },
                    leadingIcon = if (settings.squareRotationLocked) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                    modifier    = Modifier.weight(1f),
                )
            }
            Text(
                text     = if (settings.squareRotationLocked)
                    "Pattern aligned to vertical and horizontal axes"
                else
                    "Pattern aligned to diagonal axes (default)",
                style    = MaterialTheme.typography.bodySmall,
                color    = DimWhite,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Spacer(Modifier.height(12.dp))
        Text("Zoom", style = MaterialTheme.typography.bodyLarge, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text       = "${(settings.zoomMultiplier * 100).toInt()}%",
                style      = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color      = Color.White,
                modifier   = Modifier.width(48.dp),
            )
            Slider(
                value         = settings.zoomMultiplier,
                onValueChange = { onZoomMultiplierChange(it) },
                valueRange    = 0.5f..1.5f,
                steps         = 19,
                modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            TextButton(onClick = onResetZoom) {
                Text("Reset", color = NeonCyan)
            }
            LockIconButton(LockableParam.ZOOM_MULTIPLIER, settings.lockedParams, onToggleLock)
        }
        Text(
            text  = when {
                settings.zoomMultiplier > 1.05f -> "Zoomed in (less border)"
                settings.zoomMultiplier < 0.95f -> "Zoomed out (more border)"
                else                            -> "Default"
            },
            style    = MaterialTheme.typography.bodySmall,
            color    = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )

        Spacer(Modifier.height(8.dp))
        Text("Bass pulse", style = MaterialTheme.typography.bodyLarge, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text       = "${(settings.bassZoomIntensity * 100).toInt()}%",
                style      = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color      = Color.White,
                modifier   = Modifier.width(48.dp),
            )
            Slider(
                value         = settings.bassZoomIntensity,
                onValueChange = { onBassZoomIntensityChange(it) },
                valueRange    = 0f..1f,
                modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            LockIconButton(LockableParam.BASS_ZOOM_INTENSITY, settings.lockedParams, onToggleLock)
        }
        Text(
            text  = when {
                settings.bassZoomIntensity < 0.05f -> "Off — no bass modulation"
                settings.bassZoomIntensity > 0.75f -> "Max pulse"
                else                               -> "Bass-driven zoom pulse"
            },
            style    = MaterialTheme.typography.bodySmall,
            color    = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )

        // ── FRAME ────────────────────────────────────────────────────────────
        SettingsSectionHeader("Frame")
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Frame shape",
                style    = MaterialTheme.typography.bodyLarge,
                color    = Color.White,
                modifier = Modifier.weight(1f),
            )
            LockIconButton(LockableParam.FRAME_SHAPE, settings.lockedParams, onToggleLock)
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding        = PaddingValues(horizontal = 4.dp),
        ) {
            items(FrameShape.entries) { shape ->
                FilterChip(
                    selected    = settings.frameShape == shape,
                    onClick     = { onFrameShapeChange(shape) },
                    label       = { Text(shape.name) },
                    leadingIcon = if (settings.frameShape == shape) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Frame color",
                style    = MaterialTheme.typography.bodyLarge,
                color    = Color.White,
                modifier = Modifier.weight(1f),
            )
            LockIconButton(LockableParam.FRAME_COLOR, settings.lockedParams, onToggleLock)
        }
        Spacer(Modifier.height(8.dp))

        val currentColor = Color(settings.frameColorArgb.toInt())
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .clickable { showColorPicker = true },
            ) {
                Checkerboard(Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(currentColor))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text       = "#%08X".format(settings.frameColorArgb),
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                )
                Text(
                    text  = "Tap to change",
                    style = MaterialTheme.typography.bodySmall,
                    color = DimWhite,
                )
            }
        }

        if (showColorPicker) {
            FrameColorPickerDialog(
                initialColorArgb = settings.frameColorArgb,
                onDismiss        = { showColorPicker = false },
                onConfirm        = { newArgb ->
                    onFrameColorChange(newArgb)
                    showColorPicker = false
                },
            )
        }

        // ── EFFECTS ──────────────────────────────────────────────────────────
        SettingsSectionHeader("Effects")

        // Invert
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onInvertColorsChange(!settings.invertColors) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Invert colors", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "Flip RGB on painter texture (white↔black, hues inverted)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LockIconButton(LockableParam.INVERT_COLORS, settings.lockedParams, onToggleLock)
            Switch(checked = settings.invertColors, onCheckedChange = { onInvertColorsChange(it) })
        }

        // Colorize
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onColorizeEnabledChange(!settings.colorizeEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Colorize", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "Tint output with a chosen hue",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LockIconButton(LockableParam.COLORIZE_ENABLED, settings.lockedParams, onToggleLock)
            Switch(checked = settings.colorizeEnabled, onCheckedChange = { onColorizeEnabledChange(it) })
        }

        if (settings.colorizeEnabled && !settings.pitchToHue) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(hsvToComposeColor(settings.colorizeHue, 1f, 1f))
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                )
                Spacer(Modifier.width(12.dp))
                Slider(
                    value         = settings.colorizeHue,
                    onValueChange = { onColorizeHueChange(it) },
                    valueRange    = 0f..360f,
                    modifier      = Modifier.weight(1f),
                )
                Text(
                    text       = "${settings.colorizeHue.toInt()}°",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp).padding(start = 8.dp),
                )
                LockIconButton(LockableParam.COLORIZE_HUE, settings.lockedParams, onToggleLock)
            }
        }

        // Distortion
        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onDistortionEnabledChange(!settings.distortionEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Distortion", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "Stretch pixels with animated waves",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LockIconButton(LockableParam.DISTORTION_ENABLED, settings.lockedParams, onToggleLock)
            Switch(
                checked         = settings.distortionEnabled,
                onCheckedChange = { onDistortionEnabledChange(it) },
            )
        }

        if (settings.distortionEnabled) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Amp",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(48.dp),
                )
                Slider(
                    value         = settings.distortionAmplitude,
                    onValueChange = { onDistortionAmplitudeChange(it) },
                    valueRange    = 0f..1f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.distortionAmplitude * 100).toInt()}%",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.DISTORTION_AMPLITUDE, settings.lockedParams, onToggleLock)
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Freq",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(48.dp),
                )
                Slider(
                    value         = settings.distortionFrequency,
                    onValueChange = { onDistortionFrequencyChange(it) },
                    valueRange    = 0.5f..8f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = String.format("%.1f", settings.distortionFrequency),
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.DISTORTION_FREQUENCY, settings.lockedParams, onToggleLock)
            }
        }

        // Distortion Plus
        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onDistortionPlusEnabledChange(!settings.distortionPlusEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Distortion Plus", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "Spherical warp of the rendered scene",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LockIconButton(LockableParam.DISTORTION_PLUS_ENABLED, settings.lockedParams, onToggleLock)
            Switch(
                checked         = settings.distortionPlusEnabled,
                onCheckedChange = { onDistortionPlusEnabledChange(it) },
            )
        }

        if (settings.distortionPlusEnabled) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Yaw",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(80.dp),
                )
                Slider(
                    value         = settings.distortionPlusYaw,
                    onValueChange = { onDistortionPlusYawChange(it) },
                    valueRange    = -180f..180f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${settings.distortionPlusYaw.toInt()}°",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.DISTORTION_PLUS_YAW, settings.lockedParams, onToggleLock)
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Pitch",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(80.dp),
                )
                Slider(
                    value         = settings.distortionPlusPitch,
                    onValueChange = { onDistortionPlusPitchChange(it) },
                    valueRange    = -90f..90f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${settings.distortionPlusPitch.toInt()}°",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.DISTORTION_PLUS_PITCH, settings.lockedParams, onToggleLock)
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Roll",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(80.dp),
                )
                Slider(
                    value         = settings.distortionPlusRoll,
                    onValueChange = { onDistortionPlusRollChange(it) },
                    valueRange    = -180f..180f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${settings.distortionPlusRoll.toInt()}°",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.DISTORTION_PLUS_ROLL, settings.lockedParams, onToggleLock)
            }
        }

        // Chromatic Aberration
        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onChromaAberrationEnabledChange(!settings.chromaAberrationEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Chromatic Aberration", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "RGB channel split — VHS / prism fringe",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LockIconButton(LockableParam.CHROMA_ABERRATION_ENABLED, settings.lockedParams, onToggleLock)
            Switch(
                checked         = settings.chromaAberrationEnabled,
                onCheckedChange = { onChromaAberrationEnabledChange(it) },
            )
        }

        if (settings.chromaAberrationEnabled) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Intensity",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(80.dp),
                )
                Slider(
                    value         = settings.chromaAberrationIntensity,
                    onValueChange = { onChromaAberrationIntensityChange(it) },
                    valueRange    = 0f..0.02f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.chromaAberrationIntensity * 1000).toInt()}‰",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .clickable { onChromaAberrationAudioReactChange(!settings.chromaAberrationAudioReact) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pulse on beats", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text(
                        "Scale intensity by beat energy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked         = settings.chromaAberrationAudioReact,
                    onCheckedChange = { onChromaAberrationAudioReactChange(it) },
                )
            }
        }

        // Sudden Warp
        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onSuddenWarpEnabledChange(!settings.suddenWarpEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Sudden Warp", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "Beat-triggered traveling wave distortion",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LockIconButton(LockableParam.SUDDEN_WARP, settings.lockedParams, onToggleLock)
            Switch(
                checked         = settings.suddenWarpEnabled,
                onCheckedChange = { onSuddenWarpEnabledChange(it) },
            )
        }

        // Lightning Overlay
        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onLightningEnabledChange(!settings.lightningEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Lightning Overlay", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "Fractal plasma lightning plates — touch to guide",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked         = settings.lightningEnabled,
                onCheckedChange = { onLightningEnabledChange(it) },
            )
        }

        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onLightningSpritesLimit5sChange(!settings.lightningSpritesLimit5s) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Limit Lightning Sprites to 5s", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    if (settings.lightningSpritesLimit5s) "Auto-off after 5 s" else "Stays on until manually cleared",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked         = settings.lightningSpritesLimit5s,
                onCheckedChange = { onLightningSpritesLimit5sChange(it) },
            )
        }

        // ── BLACKHOLE ─────────────────────────────────────────────────────────
        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onBlackholeEnabledChange(!settings.blackholeEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Blackhole", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "Gravitational lens warp with event horizon",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LockIconButton(LockableParam.BLACKHOLE_ENABLED, settings.lockedParams, onToggleLock)
            Switch(
                checked         = settings.blackholeEnabled,
                onCheckedChange = { onBlackholeEnabledChange(it) },
            )
        }

        if (settings.blackholeEnabled) {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Feedback",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(80.dp),
                )
                Slider(
                    value         = settings.blackholeStrength,
                    onValueChange = { onBlackholeStrengthChange(it) },
                    valueRange    = 0f..0.98f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${"%.2f".format(settings.blackholeStrength)}",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.BLACKHOLE_STRENGTH, settings.lockedParams, onToggleLock)
            }
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Tunnel",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(80.dp),
                )
                Slider(
                    value         = settings.blackholeShrinkRate,
                    onValueChange = { onBlackholeShrinkRateChange(it) },
                    valueRange    = 0.90f..0.999f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${"%.3f".format(settings.blackholeShrinkRate)}",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.BLACKHOLE_SHRINK_RATE, settings.lockedParams, onToggleLock)
            }
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Edge bleed",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(80.dp),
                )
                Slider(
                    value         = settings.blackholeAlphaRadius,
                    onValueChange = { onBlackholeAlphaRadiusChange(it) },
                    valueRange    = 0.1f..0.9f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${"%.2f".format(settings.blackholeAlphaRadius)}",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.BLACKHOLE_ALPHA_RADIUS, settings.lockedParams, onToggleLock)
            }
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Wander",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(80.dp),
                )
                Slider(
                    value         = settings.blackholeWanderAmount,
                    onValueChange = { onBlackholeWanderAmountChange(it) },
                    valueRange    = 0f..0.02f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.blackholeWanderAmount * 1000).toInt()}‰",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.BLACKHOLE_WANDER, settings.lockedParams, onToggleLock)
            }
        }

        // ── PALETTE ───────────────────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(16.dp))

        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Palette",
                style      = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color      = Color.White,
                modifier   = Modifier.weight(1f),
            )
            LockIconButton(LockableParam.PALETTE_MODE, settings.lockedParams, onToggleLock)
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding        = PaddingValues(horizontal = 4.dp),
        ) {
            items(PaletteMode.entries) { mode ->
                FilterChip(
                    selected    = settings.paletteMode == mode,
                    onClick     = { onPaletteModeChange(mode) },
                    label       = { Text(mode.label) },
                    leadingIcon = if (settings.paletteMode == mode) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                )
            }
        }

        if (settings.paletteMode != PaletteMode.Off) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Tint", modifier = Modifier.width(72.dp), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value         = settings.paletteTint,
                    onValueChange = { onPaletteTintChange(it) },
                    valueRange    = 0f..1f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.paletteTint * 100).toInt()}%",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.PALETTE_TINT, settings.lockedParams, onToggleLock)
            }
        }

        if (settings.paletteMode == PaletteMode.Monochrome) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Hue", modifier = Modifier.width(72.dp), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value         = settings.paletteMonoHue,
                    onValueChange = { onPaletteMonoHueChange(it) },
                    valueRange    = 0f..360f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${settings.paletteMonoHue.toInt()}°",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.PALETTE_MONO_HUE, settings.lockedParams, onToggleLock)
            }
        }

        if (settings.paletteMode == PaletteMode.Harmony) {
            Spacer(Modifier.height(8.dp))
            // Harmony type picker
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Type", modifier = Modifier.width(72.dp), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                LazyRow(
                    modifier              = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding        = PaddingValues(horizontal = 4.dp),
                ) {
                    items(ColorHarmony.entries) { h ->
                        FilterChip(
                            selected    = settings.harmonyType == h,
                            onClick     = { onHarmonyTypeChange(h) },
                            label       = { Text(h.displayName(), style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = if (settings.harmonyType == h) {
                                { Icon(Icons.Default.Check, contentDescription = null) }
                            } else null,
                        )
                    }
                }
                LockIconButton(LockableParam.PALETTE_HARMONY_TYPE, settings.lockedParams, onToggleLock)
            }
            // Anchor hue
            Spacer(Modifier.height(4.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Anchor", modifier = Modifier.width(72.dp), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value         = settings.harmonyAnchorHue,
                    onValueChange = { onHarmonyAnchorHueChange(it) },
                    valueRange    = 0f..360f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${settings.harmonyAnchorHue.toInt()}°",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.PALETTE_HARMONY_ANCHOR, settings.lockedParams, onToggleLock)
            }
            // Strength
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Strength", modifier = Modifier.width(72.dp), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value         = settings.harmonyStrength,
                    onValueChange = { onHarmonyStrengthChange(it) },
                    valueRange    = 0f..1f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.harmonyStrength * 100).toInt()}%",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.PALETTE_HARMONY_STRENGTH, settings.lockedParams, onToggleLock)
            }
            // Saturation target
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Sat", modifier = Modifier.width(72.dp), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value         = settings.harmonySaturation,
                    onValueChange = { onHarmonySaturationChange(it) },
                    valueRange    = 0f..1f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.harmonySaturation * 100).toInt()}%",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
            }
            // Value target
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Val", modifier = Modifier.width(72.dp), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value         = settings.harmonyValue,
                    onValueChange = { onHarmonyValueChange(it) },
                    valueRange    = 0f..1f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.harmonyValue * 100).toInt()}%",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
            }
        }

        // ── SKIN / IMAGE LUT ─────────────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Skin / Image LUT",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            LockIconButton(LockableParam.LUT_SELECTION, settings.lockedParams, onToggleLock)
        }
        Spacer(Modifier.height(8.dp))
        // Normalise old "builtin:X" persisted values so chip highlights work during migration.
        val activeLutId = settings.lutSelection.removePrefix("builtin:")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) {
            item {
                FilterChip(
                    selected = activeLutId == "none",
                    onClick  = { onLutSelectionChange("none") },
                    label    = { Text("None") },
                    leadingIcon = if (activeLutId == "none") {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                )
            }
            // Bundled asset LUTs — enumerated from assets/luts/ at runtime, no hardcoded names
            items(assetLuts) { entry ->
                FilterChip(
                    selected = activeLutId == entry.id,
                    onClick  = { onLutSelectionChange(entry.id) },
                    label    = { Text(entry.label) },
                    leadingIcon = if (activeLutId == entry.id) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                )
            }
        }

        if (activeLutId != "none") {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Strength",
                    modifier = Modifier.width(72.dp),
                    color    = Color.White,
                    style    = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value         = settings.lutStrength,
                    onValueChange = { onLutStrengthChange(it) },
                    valueRange    = 0f..1f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.lutStrength * 100).toInt()}%",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
                LockIconButton(LockableParam.LUT_STRENGTH, settings.lockedParams, onToggleLock)
            }
        }

        // ── COLOR SHAPING ─────────────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        SettingsSectionHeader("Color shaping")

        // Contrast
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Contrast",
                style    = MaterialTheme.typography.bodyMedium,
                color    = Color.White,
                modifier = Modifier.width(80.dp),
            )
            Slider(
                value         = settings.contrast,
                onValueChange = { onContrastChange(it) },
                valueRange    = 0f..2f,
                modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            Text(
                text       = String.format("%.2f", settings.contrast),
                style      = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color      = Color.White,
                modifier   = Modifier.width(48.dp),
            )
            LockIconButton(LockableParam.CONTRAST, settings.lockedParams, onToggleLock)
        }

        // Contrast passes
        Spacer(Modifier.height(4.dp))
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Passes",
                style    = MaterialTheme.typography.bodyMedium,
                color    = Color.White,
                modifier = Modifier.width(80.dp),
            )
            Slider(
                value         = settings.contrastPasses.toFloat(),
                onValueChange = { onContrastPassesChange(it.toInt().coerceIn(1, 6)) },
                valueRange    = 1f..6f,
                steps         = 4,
                modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            Text(
                text       = "${settings.contrastPasses}",
                style      = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color      = Color.White,
                modifier   = Modifier.width(48.dp),
            )
            LockIconButton(LockableParam.CONTRAST_PASSES, settings.lockedParams, onToggleLock)
        }

        // Saturation
        Spacer(Modifier.height(4.dp))
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Saturation",
                style    = MaterialTheme.typography.bodyMedium,
                color    = Color.White,
                modifier = Modifier.width(80.dp),
            )
            Slider(
                value         = settings.saturation,
                onValueChange = { onSaturationChange(it) },
                valueRange    = 0f..2f,
                modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
            Text(
                text       = String.format("%.2f", settings.saturation),
                style      = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color      = Color.White,
                modifier   = Modifier.width(48.dp),
            )
            LockIconButton(LockableParam.SATURATION, settings.lockedParams, onToggleLock)
        }

        // ── PARTY / RANDOM ───────────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(16.dp))

        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onPartyEnabledChange(!settings.partyEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector        = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.primary,
                        modifier           = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Party mode",
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White,
                    )
                }
                Text(
                    text  = "Random changes triggered by music beats",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = settings.partyEnabled, onCheckedChange = { onPartyEnabledChange(it) })
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onRandomEnabledChange(!settings.randomEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector        = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.primary,
                        modifier           = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Random mode",
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White,
                    )
                }
                Text(
                    text  = "Random changes on a timer (no music required)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = settings.randomEnabled, onCheckedChange = { onRandomEnabledChange(it) })
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onReactiveEnabledChange(!settings.reactiveEnabled) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector        = Icons.Default.GraphicEq,
                        contentDescription = null,
                        tint               = MaterialTheme.colorScheme.primary,
                        modifier           = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Reactive mode",
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White,
                    )
                }
                Text(
                    text  = "Cycles painter on strong musical peaks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = settings.reactiveEnabled, onCheckedChange = { onReactiveEnabledChange(it) })
        }

        if (settings.reactiveEnabled) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text     = "Reactive",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(72.dp),
                )
                Slider(
                    value         = settings.reactiveIntensity,
                    onValueChange = { onReactiveIntensityChange(it) },
                    valueRange    = 0f..1f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.reactiveIntensity * 100).toInt()}%",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
            }
            Text(
                text     = when {
                    settings.reactiveIntensity < 0.25f -> "Subtle peaks only"
                    settings.reactiveIntensity < 0.55f -> "Musical"
                    settings.reactiveIntensity < 0.85f -> "Frequent"
                    else                               -> "Maximum"
                },
                style    = MaterialTheme.typography.bodySmall,
                color    = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (settings.partyEnabled || settings.randomEnabled) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text     = "Intensity",
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = Color.White,
                    modifier = Modifier.width(72.dp),
                )
                Slider(
                    value         = settings.partyIntensity,
                    onValueChange = { onPartyIntensityChange(it) },
                    valueRange    = 0f..1f,
                    modifier      = Modifier.weight(1f).padding(horizontal = 8.dp),
                )
                Text(
                    text       = "${(settings.partyIntensity * 100).toInt()}%",
                    style      = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color      = Color.White,
                    modifier   = Modifier.width(48.dp),
                )
            }
            Text(
                text     = when {
                    settings.partyIntensity < 0.25f -> "Subtle"
                    settings.partyIntensity < 0.55f -> "Lively"
                    settings.partyIntensity < 0.85f -> "Wild"
                    else                            -> "Maximum chaos"
                },
                style    = MaterialTheme.typography.bodySmall,
                color    = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        // ── AUDIO REACTIVITY ─────────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(16.dp))

        // Pitch → Hue
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onPitchToHueChange(!settings.pitchToHue) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Pitch → Hue", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Text(
                    "Color tracks the dominant note (overrides manual hue)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = settings.pitchToHue, onCheckedChange = { onPitchToHueChange(it) })
        }

        // Key change trigger
        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onKeyChangePartyTriggerChange(!settings.keyChangePartyTrigger) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Key change trigger",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                )
                Text(
                    "Party mode fires on key transitions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked         = settings.keyChangePartyTrigger,
                onCheckedChange = { onKeyChangePartyTriggerChange(it) },
            )
        }

        // BPM rotation lock
        Spacer(Modifier.height(8.dp))
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable { onBpmRotationLockChange(!settings.bpmRotationLock) }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Lock rotation to BPM",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                )
                Text(
                    "Spins to the detected tempo (requires audio)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked         = settings.bpmRotationLock,
                onCheckedChange = { onBpmRotationLockChange(it) },
            )
        }

        if (settings.bpmRotationLock) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Beats per revolution",
                style    = MaterialTheme.typography.bodyMedium,
                color    = Color.White,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding        = PaddingValues(horizontal = 4.dp),
            ) {
                items(listOf(1, 2, 3, 4, 6, 8, 16)) { bpr ->
                    FilterChip(
                        selected  = settings.beatsPerRevolution == bpr,
                        onClick   = { onBeatsPerRevolutionChange(bpr) },
                        label     = { Text(bpr.toString()) },
                        leadingIcon = if (settings.beatsPerRevolution == bpr) {
                            { Icon(Icons.Default.Check, contentDescription = null) }
                        } else null,
                    )
                }
            }
        }

        // ── SUPPORT THE DEVELOPER ────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(16.dp))
        Text(
            "Support the developer",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
        Spacer(Modifier.height(8.dp))

        // Capture context once in Composable scope; reused by both the activity lookup
        // and the Toast fallback inside onClick (which is a plain lambda, not Composable).
        val localContext = LocalContext.current
        val billingManager = (localContext.applicationContext as AbstraktApp).billingManager
        val hasPro by billingManager.hasProState.collectAsState()
        val activity = localContext.findActivity()
        // Price from Play — localised and formatted by the Play Billing library.
        // Falls back to a display string while the billing client is still connecting.
        val price by billingManager.formattedPrice.collectAsState()
        val priceLabel = price ?: "$2.99"

        if (hasPro) {
            Text(
                "Thanks for supporting abstrakt engine!",
                color = NeonCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        } else {
            Column {
                Text(
                    "Free version is ad-supported. One-time $priceLabel purchase removes all ads.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (activity != null) {
                            billingManager.launchPurchaseFlow(activity)
                        } else {
                            android.util.Log.e("BillingUI", "launchPurchaseFlow: activity is null — context chain broken")
                            android.widget.Toast.makeText(
                                localContext,
                                "Unable to open purchase screen — please restart the app.",
                                android.widget.Toast.LENGTH_LONG,
                            ).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                ) {
                    Text("Remove ads — $priceLabel", color = Color.Black, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ── PRIVACY ──────────────────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(16.dp))
        Text(
            "Privacy",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
        )
        Spacer(Modifier.height(8.dp))

        val privacyContext = androidx.compose.ui.platform.LocalContext.current
        var crashReportingEnabled by remember {
            mutableStateOf(CrashReporting.isEnabled(privacyContext))
        }
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Crash reporting",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
                Text(
                    "Anonymous crash data helps fix bugs. No personal info, no skins, no audio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked         = crashReportingEnabled,
                onCheckedChange = { newVal ->
                    crashReportingEnabled = newVal
                    CrashReporting.setEnabled(privacyContext, newVal)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = NeonCyan,
                    checkedTrackColor = NeonCyan.copy(alpha = 0.4f),
                ),
            )
        }

        // Ad consent choices (GDPR) - only shown where Google's UMP requires it.
        val privacyOptionsRequired by AdsConsent.privacyOptionsRequired.collectAsState()
        if (privacyOptionsRequired && activity != null) {
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { AdsConsent.showPrivacyOptions(activity) }
                    .padding(vertical = 8.dp),
            ) {
                Text("Privacy options", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Text(
                    "Change your ad consent choices.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // ── HELP ─────────────────────────────────────────────────────────────
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Spacer(Modifier.height(16.dp))
        Text("Help", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { FirstRun.requestReplay() }
                .padding(vertical = 8.dp),
        ) {
            Text("Replay intro", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Text(
                "Watch the 30-second tour of what abstrakt can do.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(96.dp))
    }
}

private fun hsvToComposeColor(hue: Float, saturation: Float, value: Float): Color {
    val hsv = floatArrayOf(hue, saturation, value)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

private fun foldCountHint(count: Int): String = when (count) {
    2          -> "Mirror — split-screen reflection"
    3          -> "Tri-mirror — three-way symmetry"
    4          -> "Cross — four-way symmetry"
    5          -> "Penta — five-way star"
    6          -> "Hex — hexagonal symmetry"
    7, 8       -> "Octagonal feel"
    9, 10, 11  -> "Decagonal — many sides"
    12         -> "Clock-face — classic kaleidoscope"
    in 13..16  -> "Fine pinwheel"
    in 17..20  -> "Very fine pinwheel"
    in 21..24  -> "Pinwheel — almost rotationally smooth"
    else       -> ""
}

// ── User skin thumbnail (for the delete picker grid) ─────────────────────────

@Composable
private fun UserSkinThumbnail(file: File, label: String, onClick: () -> Unit) {
    var bitmap by remember(file.absolutePath) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(file.absolutePath) {
        withContext(Dispatchers.IO) {
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            bitmap = BitmapFactory.decodeFile(file.absolutePath, opts)
        }
    }
    Column(
        modifier            = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF2A2A38))
                .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            val bm = bitmap
            if (bm != null) {
                Image(
                    bitmap             = bm.asImageBitmap(),
                    contentDescription = label,
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier.fillMaxSize(),
                )
            } else {
                CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = DimWhite, fontSize = 11.sp)
    }
}

// ── Pitch visual consumers ────────────────────────────────────────────────────

private class PitchHueState(var ema: Float = 0f)
private class KeyTriggerState(var lastMs: Long = 0L, var prevRoot: Int? = null)

private fun applyPitchVisuals(
    snap:            com.onojk.abstrakt.audio.AudioSnapshot,
    settings:        KaleidoSettings,
    glView:          com.onojk.abstrakt.gl.AbstraktGLSurfaceView,
    pitchHueState:   PitchHueState,
    keyTriggerState: KeyTriggerState,
    partyEngine:     PartyEngine,
) {
    if (settings.pitchToHue) {
        val target = snap.chromaPeak * 30f
        // Shortest-path EMA on 360° circle to avoid the 359°→1° wrap-around jump.
        val diff = ((target - pitchHueState.ema) + 540f) % 360f - 180f
        pitchHueState.ema = (pitchHueState.ema + diff * 0.12f + 360f) % 360f
        glView.setColorizeHue(pitchHueState.ema)
    }

    if (settings.keyChangePartyTrigger) {
        val changed = snap.keyChanged || (snap.keyRoot != null && snap.keyRoot != keyTriggerState.prevRoot)
        if (changed && snap.keyConfidence >= 0.75f) {
            val nowMs = System.currentTimeMillis()
            if (nowMs - keyTriggerState.lastMs >= 2_000L) {
                partyEngine.onBeat()
                keyTriggerState.lastMs = nowMs
            }
        }
        keyTriggerState.prevRoot = snap.keyRoot
    }
}

// Returns the BPM-derived rotation speed in rad/s, or null when the lock is off
// or BPM has not yet locked in (first ~6-7 s of audio). Null causes the renderer
// to fall back to the shape's natural rotation speed.
private fun bpmRotationTarget(snap: AudioSnapshot, settings: KaleidoSettings): Float? {
    if (!settings.bpmRotationLock) return null
    val bpm = snap.currentBpm ?: return null
    return (2.0 * Math.PI / settings.beatsPerRevolution * (bpm / 60.0)).toFloat()
}


// ── First-run showcase looks ─────────────────────────────────────────────────
// Applied to the renderer only (like the style chips in settings); never persisted.

private const val SHOWCASE_SKIN = 2   // built-in skin shown in step 1

/** Mode each showcase step displays: step 1 shows a skin; the others use colourful Cyclone. */
private fun showcaseMode(phase: IntroPhase, startMode: Mode): Mode = when (phase) {
    is IntroPhase.Showcase -> if (phase.step == 1) Mode.Builtin(SHOWCASE_SKIN) else Mode.Cyclone
    else                   -> startMode
}

private fun applyShowcaseLook(
    step: Int,
    glView: AbstraktGLSurfaceView,
    settings: KaleidoSettings,
    restoreUserLook: () -> Unit,
) {
    when (step) {
        0, 1 -> restoreUserLook()
        // Picked from all 7 bundles on Cyclone: these stay bright on a phone screen.
        2    -> StyleBundle.MINIMAL.applyToView(glView)
        3    -> {
            StyleBundle.CALM.applyToView(glView)
            glView.setChromaAberrationEnabled(true)
            glView.setChromaAberrationIntensity(0.014f)
            glView.setChromaAberrationAudioReact(true)
        }
    }
}


/** Ramps the player from silent to full volume over ~1.5 s (stops early if muted). */
private suspend fun fadeInVolume(player: MediaPlayer, isMuted: () -> Boolean) {
    val steps = 15
    for (i in 1..steps) {
        delay(100L)
        if (isMuted()) return
        val v = i / steps.toFloat()
        try { player.setVolume(v, v) } catch (_: IllegalStateException) { return }
    }
}
