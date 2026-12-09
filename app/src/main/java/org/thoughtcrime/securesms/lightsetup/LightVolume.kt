package org.thoughtcrime.securesms.lightsetup

import android.content.Context
import android.media.AudioManager
import android.view.KeyEvent
import org.thoughtcrime.securesms.util.LightPrefs
import java.util.concurrent.Executors

/**
 * Volume keys on a Light Phone III.
 *
 * Stock LightOS ignores the volume keys when a third-party app is in front, so they do nothing in Molly Light. The
 * real volume overlay belongs to LightOS, so the keys are handed to it, which gives the same overlay and levels as in
 * the phone's own apps. If LightOS will not take them (it is not there, or the user's level for outside tools does
 * not allow it), the app changes the volume itself so the keys still do something.
 */
object LightVolume {
  private const val KEY = "pref_light_volume"
  private const val RETRY_AFTER_MS = 30_000L

  private val worker = Executors.newSingleThreadExecutor { Thread(it, "light-volume").apply { isDaemon = true } }

  @Volatile private var link: LightLink? = null

  @Volatile private var lastFailure = 0L

  /** What the user chose, or null if they never touched it. */
  @JvmStatic
  fun saved(context: Context): Boolean? =
    LightPrefs.getString(context, KEY, null)?.let { it == "on" }

  /** On by default for a stock LightOS phone, off otherwise, until the user says. */
  @JvmStatic
  fun defaultFor(setup: Setup, lightOsEnabled: Boolean): Boolean = setup == Setup.STOCK && lightOsEnabled

  @JvmStatic
  fun isEnabled(context: Context): Boolean =
    saved(context) ?: defaultFor(LightSetupSettings.current(context), SetupDetector.gather(context).lightOsEnabled)

  @JvmStatic
  fun setEnabled(context: Context, enabled: Boolean) {
    LightPrefs.setString(context, KEY, if (enabled) "on" else "off")
  }

  /** Takes a volume key if this feature is on. Returns whether the key was used up. */
  @JvmStatic
  fun handle(context: Context, event: KeyEvent): Boolean {
    val direction = direction(event.keyCode) ?: return false
    if (!isEnabled(context)) return false
    // The key goes down and up; the change is made on the way down, and a held key repeats.
    if (event.action == KeyEvent.ACTION_DOWN) {
      val app = context.applicationContext
      val keyCode = event.keyCode
      val repeat = event.repeatCount
      val relaunch = launcherComponent(app)
      worker.execute { if (!forward(app, keyCode, repeat, relaunch)) adjustHere(app, direction) }
    }
    return true
  }

  private fun forward(context: Context, keyCode: Int, repeat: Int, relaunch: String?): Boolean {
    if (System.currentTimeMillis() - lastFailure < RETRY_AFTER_MS) return false
    val current = link ?: LightLink(context).also { link = it }
    if (!current.connect()) {
      lastFailure = System.currentTimeMillis()
      return false
    }
    val reply = current.request("DeviceKeyEvent", keyEventJson(keyCode, repeat, relaunch))
    if (!reply.ok) {
      // A refusal or a dropped connection: use the fallback now, and try LightOS again after a pause.
      lastFailure = System.currentTimeMillis()
      current.disconnect()
      return false
    }
    return true
  }

  private fun adjustHere(context: Context, direction: Int) {
    val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
    try {
      audio.adjustStreamVolume(streamFor(audio.mode), direction, AudioManager.FLAG_SHOW_UI)
    } catch (e: SecurityException) {
      // Do Not Disturb can refuse a change; there is nothing more to do.
    }
  }

  /** The AudioManager direction for a volume key, or null for any other key. */
  @JvmStatic
  fun direction(keyCode: Int): Int? = when (keyCode) {
    KeyEvent.KEYCODE_VOLUME_UP -> AudioManager.ADJUST_RAISE
    KeyEvent.KEYCODE_VOLUME_DOWN -> AudioManager.ADJUST_LOWER
    else -> null
  }

  /** Which volume the keys change: the call's while on a call, otherwise media, which is what voice notes use. */
  @JvmStatic
  fun streamFor(audioMode: Int): Int =
    if (audioMode == AudioManager.MODE_IN_CALL || audioMode == AudioManager.MODE_IN_COMMUNICATION) {
      AudioManager.STREAM_VOICE_CALL
    } else {
      AudioManager.STREAM_MUSIC
    }

  /**
   * Molly Light's launcher activity. LightOS shows its volume bar by taking over the screen, and starts this
   * afterwards to give the screen back. As the root of Molly Light's task it brings the task forward as it was, rather
   * than opening a new screen on top.
   */
  private fun launcherComponent(context: Context): String? =
    context.packageManager.getLaunchIntentForPackage(context.packageName)?.component?.flattenToString()

  /** The SDK's DeviceKeyEvent request. [relaunch] is the flattened component LightOS starts when it is done. */
  @JvmStatic
  fun keyEventJson(keyCode: Int, repeatCount: Int, relaunch: String?): String {
    val component = if (relaunch == null) "null" else "\"$relaunch\""
    return "{\"keyCode\":$keyCode,\"repeatCount\":$repeatCount,\"action\":${KeyEvent.ACTION_DOWN},\"characters\":null," +
      "\"unicodeChar\":0,\"componentToRelaunch\":$component}"
  }
}
