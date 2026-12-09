package org.thoughtcrime.securesms.lightsetup

import android.content.Context
import org.thoughtcrime.securesms.crypto.MasterSecretUtil
import org.thoughtcrime.securesms.conversation.v2.keyboard.LightKeyboardSettings
import org.thoughtcrime.securesms.util.LightPrefs

/**
 * Which setup the user told Molly Light they run. It is asked once, on the first launch, and can be changed under
 * Settings. What the app detected is only ever a suggestion: this choice is what counts.
 */
object LightSetupSettings {
  private const val KEY = "pref_light_setup"

  @JvmStatic
  fun chosen(context: Context): Setup? = Setup.fromName(LightPrefs.getString(context, KEY, null))

  /** The choice, or what looks most likely when nothing was chosen yet. */
  @JvmStatic
  fun current(context: Context): Setup = chosen(context) ?: SetupDetector.detect(context).setup

  /**
   * Whether the first-launch screen should come up now. Someone who already had the app before this existed is not
   * asked: they get what was detected, silently, and can change it under Settings.
   */
  @JvmStatic
  fun needsFirstRunScreen(context: Context): Boolean {
    if (chosen(context) != null) return false
    if (MasterSecretUtil.isPassphraseInitialized(context)) {
      choose(context, SetupDetector.detect(context).setup, applyDefaults = false)
      return false
    }
    return true
  }

  /**
   * Remembers the choice. On the first choice it also sets what depends on it, as far as there is something to set,
   * and never touches a setting the user changed by hand later.
   */
  @JvmStatic
  fun choose(context: Context, setup: Setup, applyDefaults: Boolean = true) {
    val first = chosen(context) == null
    LightPrefs.setString(context, KEY, setup.name)
    if (first && applyDefaults) {
      // The keyboard is for the Light Phone's own hardware, whichever way it is run.
      LightKeyboardSettings.setEnabled(context, LightKeyboardSettings.isLightPhone(context))
    }
  }
}
