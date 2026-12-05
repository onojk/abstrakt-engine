package com.onojk.abstrakt

import android.content.Context
import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics

/**
 * First-run funnel events for Firebase Analytics (first_open is logged automatically).
 * "first_*" style events are logged once per install (tracked in prefs). Parameters only
 * ever carry app-state labels - never file names, song titles or anything personal.
 */
object Funnel {
    private const val PREFS = "abstrakt_prefs"

    fun log(name: String, params: Bundle? = null) {
        try { Firebase.analytics.logEvent(name, params) } catch (_: Exception) {}
    }

    /** Logs [name] only the first time it happens on this install. */
    fun once(context: Context, name: String, params: Bundle? = null) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = "funnel_logged_$name"
        if (prefs.getBoolean(key, false)) return
        prefs.edit().putBoolean(key, true).apply()
        log(name, params)
    }

    fun params(vararg pairs: Pair<String, Any>): Bundle = Bundle().apply {
        for ((k, v) in pairs) when (v) {
            is String  -> putString(k, v)
            is Int     -> putLong(k, v.toLong())
            is Long    -> putLong(k, v)
            is Boolean -> putString(k, v.toString())
        }
    }

    // Event names
    const val ONBOARDING_STARTED    = "onboarding_started"
    const val ONBOARDING_SKIPPED    = "onboarding_skipped"
    const val ONBOARDING_COMPLETED  = "onboarding_completed"
    const val SAMPLE_TRACK_PLAYED   = "sample_track_played"
    const val OWN_AUDIO_LOADED      = "own_audio_loaded"
    const val FIRST_PATTERN_CHANGE  = "first_pattern_change"
    const val FIRST_EXPORT_STARTED  = "first_export_started"
    const val FIRST_EXPORT_COMPLETED = "first_export_completed"
    const val DEMO_MUTED            = "demo_muted"
    /** Share sheet opened for an exported video (Android does not report the chosen app here). */
    const val VIDEO_SHARED          = "video_shared"
}
