package org.thoughtcrime.securesms.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LightWheelTest {
  private val up = 317
  private val down = 318
  private val click = 319

  private fun classify(keyCode: Int, scan: Int, device: String?, u: Int = up, d: Int = down, c: Int = click) =
    LightWheel.classify(keyCode, scan, device, u, d, c)

  @Test
  fun theNamedKeysAreTheWheel() {
    assertEquals(LightWheel.Turn.UP, classify(317, 19, "Pixart pat9126ja"))
    assertEquals(LightWheel.Turn.DOWN, classify(318, 20, "Pixart pat9126ja"))
    assertEquals(LightWheel.Turn.CLICK, classify(319, 66, "gpio-keys"))
  }

  @Test
  fun theScanCodesStandInWhenTheNamesDoNotResolve() {
    assertEquals(LightWheel.Turn.UP, classify(46, 19, "Pixart pat9126ja", 0, 0, 0))
    assertEquals(LightWheel.Turn.DOWN, classify(47, 20, "Pixart pat9126ja", 0, 0, 0))
    assertEquals(LightWheel.Turn.CLICK, classify(131, 66, "gpio-keys", 0, 0, 0))
  }

  @Test
  fun aBluetoothKeyboardCannotScroll() {
    // The R and T keys have the same scan codes as the wheel.
    assertNull(classify(46, 19, "Some Keyboard", 0, 0, 0))
    assertNull(classify(47, 20, null, 0, 0, 0))
  }

  @Test
  fun volumeAndOtherKeysAreLeftAlone() {
    assertNull(classify(24, 115, "gpio-keys"))
    assertNull(classify(25, 114, "pmic_resin"))
  }

  @Test
  fun anUnresolvedNameNeverMatchesKeyCodeZero() {
    assertNull(classify(0, 0, "Pixart pat9126ja", 0, 0, 0))
  }
}