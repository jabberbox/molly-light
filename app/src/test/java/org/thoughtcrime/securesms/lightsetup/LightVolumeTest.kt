package org.thoughtcrime.securesms.lightsetup

import android.media.AudioManager
import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LightVolumeTest {
  @Test
  fun `only the two volume keys are taken`() {
    assertEquals(AudioManager.ADJUST_RAISE, LightVolume.direction(KeyEvent.KEYCODE_VOLUME_UP))
    assertEquals(AudioManager.ADJUST_LOWER, LightVolume.direction(KeyEvent.KEYCODE_VOLUME_DOWN))
    assertNull(LightVolume.direction(KeyEvent.KEYCODE_ENTER))
    assertNull(LightVolume.direction(KeyEvent.KEYCODE_VOLUME_MUTE))
  }

  @Test
  fun `a call changes the call volume and everything else changes media`() {
    assertEquals(AudioManager.STREAM_VOICE_CALL, LightVolume.streamFor(AudioManager.MODE_IN_COMMUNICATION))
    assertEquals(AudioManager.STREAM_VOICE_CALL, LightVolume.streamFor(AudioManager.MODE_IN_CALL))
    assertEquals(AudioManager.STREAM_MUSIC, LightVolume.streamFor(AudioManager.MODE_NORMAL))
  }

  @Test
  fun `the volume keys are on by default only for stock LightOS`() {
    assertEquals(true, LightVolume.defaultFor(Setup.STOCK, lightOsEnabled = true))
    assertEquals(false, LightVolume.defaultFor(Setup.STOCK, lightOsEnabled = false))
    assertEquals(false, LightVolume.defaultFor(Setup.HYBRID, lightOsEnabled = true))
    assertEquals(false, LightVolume.defaultFor(Setup.FULL_ANDROID, lightOsEnabled = false))
  }

  @Test
  fun `the key event request has the fields LightOS expects and the screen to come back to`() {
    val json = LightVolume.keyEventJson(KeyEvent.KEYCODE_VOLUME_UP, 2, "im.mollylight.app/org.thoughtcrime.securesms.RoutingActivity")
    assertEquals(
      "{\"keyCode\":24,\"repeatCount\":2,\"action\":0,\"characters\":null,\"unicodeChar\":0," +
        "\"componentToRelaunch\":\"im.mollylight.app/org.thoughtcrime.securesms.RoutingActivity\"}",
      json
    )
    assertEquals(true, LightVolume.keyEventJson(KeyEvent.KEYCODE_VOLUME_DOWN, 0, null).endsWith("\"componentToRelaunch\":null}"))
  }
}
