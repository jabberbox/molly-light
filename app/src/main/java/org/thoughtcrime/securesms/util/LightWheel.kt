package org.thoughtcrime.securesms.util

import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.RecyclerView

/**
 * The Light Phone III's scroll wheel.
 *
 * The wheel is an optical sensor, a "Pixart pat9126ja", that sends one key down and up per notch. Light changed the
 * phone's keylayout so the notches arrive as WHEEL_CCW and WHEEL_CW, and the press as WHEEL_CLICK, to whichever app
 * is in front. Those are not standard Android key codes, so they are looked up by name at run time, and the raw Linux
 * scan codes (19, 20 and 66) are the fallback. The fallback is only trusted from the devices that really send them, so
 * the R and T keys of a Bluetooth keyboard cannot scroll anything.
 *
 * If a launcher or accessibility service on the phone filters keys, it can take the wheel before any app sees it.
 * Nothing here can get around that.
 */
object LightWheel {
  enum class Turn { UP, DOWN, CLICK }

  private const val WHEEL_DEVICE = "Pixart pat9126ja"
  private const val CLICK_DEVICE = "gpio-keys"
  private const val SCAN_UP = 19
  private const val SCAN_DOWN = 20
  private const val SCAN_CLICK = 66

  /** How far one notch scrolls, in dp. */
  private const val NOTCH_DP = 120

  /** One wheel unit scrolls about 64 dp in Compose and in ordinary lists, so this is about one notch. */
  private const val NOTCH_WHEEL_UNITS = 2f

  // Looked up on first use, so the pure functions below never touch Android and can run in a plain JVM test.
  private val labelUp by lazy { KeyEvent.keyCodeFromString("KEYCODE_WHEEL_CCW") }
  private val labelDown by lazy { KeyEvent.keyCodeFromString("KEYCODE_WHEEL_CW") }
  private val labelClick by lazy { KeyEvent.keyCodeFromString("KEYCODE_WHEEL_CLICK") }

  @JvmStatic
  fun classify(event: KeyEvent): Turn? =
    classify(event.keyCode, event.scanCode, event.device?.name, labelUp, labelDown, labelClick)

  /** Pure, so it can be tested without a phone. A label of 0 means the name did not resolve on this device. */
  @JvmStatic
  fun classify(keyCode: Int, scanCode: Int, deviceName: String?, up: Int, down: Int, click: Int): Turn? {
    if (up != 0 && keyCode == up) return Turn.UP
    if (down != 0 && keyCode == down) return Turn.DOWN
    if (click != 0 && keyCode == click) return Turn.CLICK
    return when {
      deviceName == WHEEL_DEVICE && scanCode == SCAN_UP -> Turn.UP
      deviceName == WHEEL_DEVICE && scanCode == SCAN_DOWN -> Turn.DOWN
      deviceName == CLICK_DEVICE && scanCode == SCAN_CLICK -> Turn.CLICK
      else -> null
    }
  }

  /** Scrolls the first visible list or scroll view under [root] that can move in [turn]'s direction. */
  @JvmStatic
  fun scroll(root: View, turn: Turn, density: Float): Boolean {
    val direction = when (turn) {
      Turn.UP -> -1
      Turn.DOWN -> 1
      Turn.CLICK -> return false
    }
    val target = findScrollable(root, direction)
    if (target != null) {
      target.scrollBy(0, direction * (NOTCH_DP * density).toInt())
      return true
    }
    return scrollWithPointer(root, direction)
  }

  /**
   * Compose lists are not scroll views, so there is nothing above to move. They, like ordinary lists, do respond to a
   * mouse wheel, so one notch is sent to the middle of the screen as a wheel scroll.
   */
  private fun scrollWithPointer(root: View, direction: Int): Boolean {
    if (root.width == 0 || root.height == 0) return false
    val now = SystemClock.uptimeMillis()
    val properties = MotionEvent.PointerProperties().apply {
      id = 0
      toolType = MotionEvent.TOOL_TYPE_MOUSE
    }
    val coords = MotionEvent.PointerCoords().apply {
      x = root.width / 2f
      y = root.height / 2f
      // A wheel turned up reports a positive value and moves the content down, towards the top of the list.
      setAxisValue(MotionEvent.AXIS_VSCROLL, -direction * NOTCH_WHEEL_UNITS)
    }
    val event = MotionEvent.obtain(
      now, now, MotionEvent.ACTION_SCROLL, 1, arrayOf(properties), arrayOf(coords),
      0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_MOUSE, 0,
    )
    return try {
      root.dispatchGenericMotionEvent(event)
    } finally {
      event.recycle()
    }
  }

  private fun findScrollable(view: View, direction: Int): View? {
    if (view.visibility != View.VISIBLE) return null
    if ((view is RecyclerView || view is ScrollView || view is NestedScrollView) && view.canScrollVertically(direction)) {
      return view
    }
    if (view is ViewGroup) {
      for (i in view.childCount - 1 downTo 0) {
        findScrollable(view.getChildAt(i), direction)?.let { return it }
      }
    }
    return null
  }
}