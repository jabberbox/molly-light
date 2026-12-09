package org.thoughtcrime.securesms.lightsetup

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityManager
import org.thoughtcrime.securesms.conversation.v2.keyboard.LightKeyboardSettings

/** Looks at the phone and fills in [SetupFacts]. Reads only what apps are allowed to read; it changes nothing. */
object SetupDetector {

  fun detect(context: Context): Detection = SetupClassifier.classify(gather(context))

  fun gather(context: Context): SetupFacts {
    val pm = context.packageManager
    val home = homeActivityPackage(pm)
    return SetupFacts(
      lightOsEnabled = isEnabled(pm, SetupFacts.LIGHTOS_PACKAGE),
      homePackage = home,
      homeLabel = home?.let { labelOf(pm, it) },
      keyFilterLabels = keyFilteringServices(context, pm),
      hasWheel = LightKeyboardSettings.isLightPhone(context)
    )
  }

  private fun isEnabled(pm: PackageManager, packageName: String): Boolean =
    try {
      pm.getApplicationInfo(packageName, 0).enabled
    } catch (e: PackageManager.NameNotFoundException) {
      false
    }

  /** The home screen the phone opens, or null when none is chosen and the phone would ask. */
  private fun homeActivityPackage(pm: PackageManager): String? {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
    // "android" is the chooser the system shows when no home screen has been picked.
    return resolved?.takeIf { it != "android" }
  }

  private fun keyFilteringServices(context: Context, pm: PackageManager): List<String> {
    val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager ?: return emptyList()
    return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
      .filter { it.capabilities and AccessibilityServiceInfo.CAPABILITY_CAN_REQUEST_FILTER_KEY_EVENTS != 0 }
      .mapNotNull { it.resolveInfo?.serviceInfo?.packageName }
      .filter { it != context.packageName }
      .distinct()
      .map { labelOf(pm, it) }
  }

  private fun labelOf(pm: PackageManager, packageName: String): String =
    try {
      pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
    } catch (e: PackageManager.NameNotFoundException) {
      packageName
    }
}
