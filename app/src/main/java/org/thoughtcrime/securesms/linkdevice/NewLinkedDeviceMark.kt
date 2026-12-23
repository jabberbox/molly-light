package org.thoughtcrime.securesms.linkdevice

/**
 * The chat-list avatar and the Linked devices row show an asterisk while a newly linked device
 * has not been opened. Opening Linked devices clears the id this reads.
 */
fun newLinkedDeviceMarkVisible(isPrimaryDevice: Boolean, newLinkedDeviceId: Int): Boolean {
  return isPrimaryDevice && newLinkedDeviceId > 0
}
