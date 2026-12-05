package com.onojk.abstrakt

import android.app.Activity
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Observable ad-consent state shared by MainActivity (which runs the UMP flow on every
 * launch), the banner (which only loads once ads may be requested) and the settings sheet
 * ("Privacy options" entry).
 */
object AdsConsent {
    private val _adsReady = MutableStateFlow(false)
    /** True once UMP says ads may be requested AND MobileAds.initialize() has been called. */
    val adsReady: StateFlow<Boolean> = _adsReady.asStateFlow()

    private val _privacyOptionsRequired = MutableStateFlow(false)
    /** True when UMP requires a way for the user to change their consent choice (e.g. EEA). */
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired.asStateFlow()

    private val _settled = MutableStateFlow(false)
    /**
     * True once this launch's consent flow is out of the way: consent already known, the form
     * was dismissed, or the update failed. The first-run showcase waits for this so it never
     * plays underneath the GDPR form.
     */
    val settled: StateFlow<Boolean> = _settled.asStateFlow()

    internal fun markAdsReady() { _adsReady.value = true }
    internal fun markSettled()  { _settled.value = true }

    internal fun refresh(info: ConsentInformation) {
        _privacyOptionsRequired.value = info.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }

    /** Re-opens the consent form so the user can change their choice. */
    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) Log.w("AdMob", "Privacy options form error: ${formError.message}")
            refresh(UserMessagingPlatform.getConsentInformation(activity))
        }
    }
}
