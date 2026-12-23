package org.thoughtcrime.securesms.linkdevice

import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.Test

class NewLinkedDeviceMarkTest {

  @Test
  fun `visible on the primary device while a new link is unviewed`() {
    assertThat(newLinkedDeviceMarkVisible(isPrimaryDevice = true, newLinkedDeviceId = 2)).isTrue()
  }

  @Test
  fun `hidden once the link has been viewed`() {
    assertThat(newLinkedDeviceMarkVisible(isPrimaryDevice = true, newLinkedDeviceId = 0)).isFalse()
  }

  @Test
  fun `hidden on a linked device`() {
    assertThat(newLinkedDeviceMarkVisible(isPrimaryDevice = false, newLinkedDeviceId = 2)).isFalse()
  }
}
