package com.onojk.abstrakt

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * First-run experience: bundled sample track, a ~24 s showcase of the main looks with
 * one-line captions, then a 3-step coach-mark tour over the real controls.
 *
 * Shown once per install to NEW users only. Existing users (who already saw the old
 * swipe hint) are never shown it. "Replay intro" in settings shows it again on demand.
 */
object FirstRun {
    private const val KEY_STATE = "onboarding_state"   // "pending" | "done"
    const val KEY_DEMO_MUTED  = "demo_muted"
    const val KEY_DEMO_PAUSED = "demo_paused"

    const val SAMPLE_TITLE  = "Lluvia en Oaxaca"
    const val SAMPLE_CREDIT = "Music: Lluvia en Oaxaca by Jonathan Kendall"

    fun sampleTrackUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/raw/sample_track")

    fun isSampleTrack(context: Context, uri: Uri?): Boolean =
        uri != null && uri == sampleTrackUri(context)

    /** Decides once per install whether this is a brand-new user; then remembers it. */
    fun shouldShowIntro(prefs: SharedPreferences): Boolean {
        val state = prefs.getString(KEY_STATE, null)
        if (state == null) {
            // swipe_hint_seen is written ~1 s into the first launch of every earlier version.
            val existingUser = prefs.getBoolean("swipe_hint_seen", false)
            prefs.edit().putString(KEY_STATE, if (existingUser) "done" else "pending").apply()
            return !existingUser
        }
        return state == "pending"
    }

    fun markDone(prefs: SharedPreferences) {
        prefs.edit().putString(KEY_STATE, "done").apply()
    }

    private val _replayRequests = MutableStateFlow(0)
    /** Incremented by "Replay intro" in settings; VisualizerScreen restarts the intro. */
    val replayRequests: StateFlow<Int> = _replayRequests.asStateFlow()
    fun requestReplay() { _replayRequests.value++ }
}

/** Where the first-run intro is. */
internal sealed class IntroPhase {
    object Off : IntroPhase()
    /** Waiting for the renderer, the consent form and the sample track before starting. */
    object Starting : IntroPhase()
    data class Showcase(val step: Int) : IntroPhase()
    data class Tour(val step: Int) : IntroPhase()
}

/** One showcase beat: what to show and the one-line caption explaining it. */
internal data class ShowcaseStep(val caption: String)

internal val SHOWCASE_STEPS = listOf(
    ShowcaseStep("It moves to the music: bass, beat and pitch"),
    ShowcaseStep("Swipe to switch between visual modes"),
    ShowcaseStep("One-tap styles, or ✦ Surprise me"),
    ShowcaseStep("Effects, colours, 40+ settings to master"),
)
internal const val SHOWCASE_STEP_MS = 6_000L

/** Coach-mark steps: which toolbar targets to ring, and what to say. */
internal data class TourStep(val targets: List<String>, val title: String, val body: String)

internal object TourTarget {
    const val MIC = "mic"; const val EXPORT = "export"; const val SURPRISE = "surprise"
    const val SETTINGS = "settings"; const val PICK_AUDIO = "pick_audio"
    /** Not a tour stop: the banner ad's bounds, which captions/cards must never cover. */
    const val BANNER = "banner"
}

/**
 * Width for bottom captions/cards. Portrait: full width (the banner sits in the top half).
 * Landscape: the banner reaches the bottom area, so keep to the strip left of it.
 */
@Composable
private fun avoidBannerWidth(avoid: Rect?): androidx.compose.ui.unit.Dp? {
    val cfg = androidx.compose.ui.platform.LocalConfiguration.current
    if (cfg.screenWidthDp <= cfg.screenHeightDp || avoid == null || avoid.width <= 0f) return null
    val density = androidx.compose.ui.platform.LocalDensity.current
    val leftDp = with(density) { avoid.left.toDp() }
    return (leftDp - 24.dp).coerceIn(220.dp, 420.dp)
}

internal val TOUR_STEPS = listOf(
    TourStep(
        listOf(TourTarget.SURPRISE, TourTarget.SETTINGS),
        "Change the look",
        "✦ surprises you, ⚙ has every setting. Swipe the screen to switch modes.",
    ),
    TourStep(
        listOf(TourTarget.PICK_AUDIO, TourTarget.MIC),
        "Use your own music",
        "Pick a song file, or tap the mic to react to music playing out loud nearby.",
    ),
    TourStep(
        listOf(TourTarget.EXPORT),
        "Export a video",
        "Turn what you see into a video to share, with this track or your own.",
    ),
)

/** Bottom caption + Skip shown during the showcase. Sits at the bottom, clear of the banner. */
@Composable
internal fun ShowcaseCaption(step: Int, onSkip: () -> Unit, avoid: Rect? = null, modifier: Modifier = Modifier) {
    val caption = SHOWCASE_STEPS.getOrNull(step)?.caption ?: return
    val narrow = avoidBannerWidth(avoid)
    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .then(if (narrow != null) Modifier.width(narrow + 40.dp) else Modifier.fillMaxWidth())
            .padding(start = 20.dp, end = 20.dp, bottom = if (narrow != null) 12.dp else 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text       = caption,
            color      = NeonCyan,
            fontSize   = if (narrow != null) 15.sp else 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign  = TextAlign.Center,
            modifier   = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.70f))
                .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .padding(horizontal = 18.dp, vertical = 12.dp),
        )
        Spacer(Modifier.height(if (narrow != null) 6.dp else 10.dp))
        Row(
            modifier              = Modifier.fillMaxWidth(),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ProgressDots(count = SHOWCASE_STEPS.size, active = step)
            SkipButton(onSkip)
        }
        // Own line so the full credit is always readable, even on narrower phones.
        CreditLine(Modifier.fillMaxWidth().padding(top = 4.dp))
    }
}

@Composable
private fun CreditLine(modifier: Modifier) {
    Text(
        text      = FirstRun.SAMPLE_CREDIT,
        color     = DimWhite,
        fontSize  = 11.sp,
        maxLines  = 1,
        overflow  = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier  = modifier,
    )
}

/**
 * Coach-mark overlay: cyan rings around the real toolbar buttons and a card in the lower
 * third with Next / Skip. Nothing is dimmed and nothing is drawn over the banner area.
 * Taps outside the card are swallowed so the user doesn't trigger buttons by accident.
 */
@Composable
internal fun CoachMarkOverlay(
    step: Int,
    targets: Map<String, Rect>,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onExportNow: () -> Unit,
    avoid: Rect? = null,
) {
    val s = TOUR_STEPS.getOrNull(step) ?: return
    val narrow = avoidBannerWidth(avoid)
    val isLast = step == TOUR_STEPS.lastIndex
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(step) { detectTapGestures { } },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val pad = 6.dp.toPx()
            for (key in s.targets) {
                val r = targets[key] ?: continue
                drawRoundRect(
                    color        = NeonCyan,
                    topLeft      = Offset(r.left - pad, r.top - pad),
                    size         = Size(r.width + 2 * pad, r.height + 2 * pad),
                    cornerRadius = CornerRadius(r.height / 2 + pad),
                    style        = Stroke(width = 3.dp.toPx()),
                )
            }
        }
        Column(
            modifier = Modifier
                .align(if (narrow != null) Alignment.BottomStart else Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .then(if (narrow != null) Modifier.width(narrow + 20.dp) else Modifier.fillMaxWidth())
                .padding(start = 20.dp, end = if (narrow != null) 0.dp else 20.dp, bottom = 40.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.82f))
                .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(20.dp),
        ) {
            Text(s.title, color = NeonCyan, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(s.body, color = Color.White, fontSize = 15.sp)
            Spacer(Modifier.height(16.dp))
            // Narrow card (landscape strip): dots on their own line so the buttons fit.
            if (narrow != null) {
                ProgressDots(count = TOUR_STEPS.size, active = step)
                Spacer(Modifier.height(10.dp))
            }
            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = if (narrow != null) Arrangement.End else Arrangement.SpaceBetween,
            ) {
                if (narrow == null) ProgressDots(count = TOUR_STEPS.size, active = step)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isLast) SkipButton(onSkip)
                    if (isLast) {
                        TextButton(onClick = onNext) { Text("Done", color = DimWhite, maxLines = 1, softWrap = false) }
                        Spacer(Modifier.width(4.dp))
                        Button(
                            onClick = onExportNow,
                            colors  = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        ) { Text("Export now", color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
                    } else {
                        Spacer(Modifier.width(4.dp))
                        Button(
                            onClick = onNext,
                            colors  = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        ) { Text("Next", color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkipButton(onSkip: () -> Unit) {
    Text(
        text       = "Skip",
        color      = Color.White,
        fontSize   = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier   = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onSkip)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

@Composable
private fun ProgressDots(count: Int, active: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { i ->
            Box(
                Modifier
                    .width(if (i == active) 16.dp else 6.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (i == active) NeonCyan else DimWhite.copy(alpha = 0.5f)),
            )
        }
    }
}

/**
 * Big mute + play/pause buttons for the demo track, top-left. The toolbar row is
 * right-aligned and the banner sits far below, so this corner is always free.
 */
@Composable
internal fun DemoAudioControls(
    muted: Boolean,
    playing: Boolean,
    onMute: () -> Unit,
    onPlayPause: () -> Unit,
    toolbarBottomPx: Float? = null,
) {
    val cfg = androidx.compose.ui.platform.LocalConfiguration.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    // Portrait: the toolbar spans most of the top row on narrower phones, so the controls
    // stack vertically just below it instead of sitting beside it.
    val portrait = cfg.screenWidthDp < cfg.screenHeightDp
    val buttons: @Composable () -> Unit = {
            RoundControl(
                onClick = onMute,
                icon    = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                label   = if (muted) "Unmute demo music" else "Mute demo music",
                active  = muted,
            )
            RoundControl(
                onClick = onPlayPause,
                icon    = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                label   = if (playing) "Pause demo music" else "Play demo music",
                active  = !playing,
            )
    }
    Box(Modifier.fillMaxSize()) {
        if (portrait) {
            val belowToolbar = toolbarBottomPx?.let { with(density) { it.toDp() } + 10.dp }
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .then(
                        if (belowToolbar != null) Modifier.padding(top = belowToolbar)
                        else Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                            .padding(top = 72.dp),
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) { buttons() }
        } else {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .padding(start = 12.dp, top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) { buttons() }
        }
    }
}

@Composable
private fun RoundControl(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.60f))
            .border(1.dp, (if (active) Color(0xFFFF2D78) else NeonCyan).copy(alpha = 0.6f), CircleShape)
            .clickable(onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = if (active) Color(0xFFFF2D78) else NeonCyan,
             modifier = Modifier.size(28.dp))
    }
}
