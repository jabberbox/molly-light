package org.thoughtcrime.securesms.lightsetup

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Does nothing. LightOS's SDK service only talks to apps that declare a receiver for the SDK marker action, and this
 * is that receiver. Without it LightOS would refuse the volume keys Molly Light hands to it.
 */
class LightMarkerReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) = Unit
}
