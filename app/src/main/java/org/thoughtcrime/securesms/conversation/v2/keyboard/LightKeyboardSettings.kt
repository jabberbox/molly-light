package org.thoughtcrime.securesms.conversation.v2.keyboard

import android.content.Context
import android.hardware.input.InputManager
import com.thelightphone.lp3Keyboard.ui.LP3_KEYBOARD_HEIGHT_DP
import org.thoughtcrime.securesms.util.LightPrefs

/**
 * Light's keyboard for the message box. It is on by default on a Light Phone III, which is recognised by the wheel's
 * input device, and off anywhere else. The setting always wins, so it can be switched back to the system keyboard.
 */
object LightKeyboardSettings {
  private const val KEY = "pref_light_keyboard"
  private const val WHEEL_DEVICE = "Pixart pat9126ja"

  /** The keyboard library draws a 164 dp keyboard with a 36 dp strip under it. */
  private const val PANEL_HEIGHT_DP = LP3_KEYBOARD_HEIGHT_DP + 36

  /** The width, in dp, the keyboard was designed for. See [AtDesignDensity]. */
  const val DESIGN_WIDTH_DP = 360f

  @JvmStatic
  fun isLightPhone(context: Context): Boolean {
    val manager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager ?: return false
    return manager.inputDeviceIds.any { manager.getInputDevice(it)?.name == WHEEL_DEVICE }
  }

  @JvmStatic
  fun isEnabled(context: Context): Boolean =
    LightPrefs.getBoolean(context, KEY, isLightPhone(context))

  @JvmStatic
  fun setEnabled(context: Context, enabled: Boolean) {
    LightPrefs.setBoolean(context, KEY, enabled)
  }

  /** The panel's height in pixels, which is what the keyboard needs at the density it is drawn at. */
  @JvmStatic
  fun panelHeightPx(context: Context): Int =
    (PANEL_HEIGHT_DP * context.resources.displayMetrics.widthPixels / DESIGN_WIDTH_DP).toInt()
}