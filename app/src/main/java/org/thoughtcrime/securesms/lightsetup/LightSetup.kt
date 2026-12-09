package org.thoughtcrime.securesms.lightsetup

/**
 * The three ways a Light Phone III is run, which decide what Molly Light can count on.
 *
 *  - Stock: LightOS is the phone's home screen and its dialer. Notifications from other apps go through LightOS.
 *  - Hybrid: LightOS is still installed, but a different launcher (Luma, for example) is the home screen.
 *  - Full Android: LightOS is not installed or is turned off, so none of its services exist.
 */
enum class Setup(val label: String, val summary: String) {
  STOCK("Stock LightOS", "LightOS is your home screen."),
  HYBRID("Hybrid", "LightOS is installed, with another launcher as the home screen."),
  FULL_ANDROID("Full Android", "LightOS is not installed or is turned off.");

  companion object {
    fun fromName(name: String?): Setup? = entries.firstOrNull { it.name == name }
  }
}

/**
 * What was found on the phone, kept plain so the decision made from it can be tested without a phone. Labels are what
 * the user would call the app, falling back to the package name when the phone will not say.
 */
data class SetupFacts(
  /** LightOS is installed and not disabled. */
  val lightOsEnabled: Boolean,
  /** The package of the home screen the phone would open, or null if none is set. */
  val homePackage: String?,
  val homeLabel: String?,
  /** Accessibility services, other than this app, that are allowed to see and take key presses. */
  val keyFilterLabels: List<String>,
  /** The phone has the Light Phone III's scroll wheel. */
  val hasWheel: Boolean
) {
  val homeIsLightOs: Boolean get() = homePackage == LIGHTOS_PACKAGE

  companion object {
    const val LIGHTOS_PACKAGE = "com.lightos"
  }
}

/** The setup that looks most likely, and the facts behind it in words the user can check. */
data class Detection(
  val setup: Setup,
  val reasons: List<String>,
  val warnings: List<String>
)

object SetupClassifier {
  fun classify(facts: SetupFacts): Detection {
    val reasons = ArrayList<String>()
    val warnings = ArrayList<String>()

    val setup = when {
      !facts.lightOsEnabled -> {
        reasons += "LightOS was not found, or is turned off."
        Setup.FULL_ANDROID
      }
      facts.homeIsLightOs -> {
        reasons += "LightOS is installed and is your home screen."
        Setup.STOCK
      }
      else -> {
        reasons += "LightOS is installed, but your home screen is ${facts.homeLabel ?: facts.homePackage ?: "another launcher"}."
        Setup.HYBRID
      }
    }

    if (facts.hasWheel && facts.keyFilterLabels.isNotEmpty()) {
      val who = facts.keyFilterLabels.joinToString(", ")
      warnings += "$who can take key presses before apps see them, so the scroll wheel may not work in Molly Light. " +
        "That is set by $who, not by Molly Light."
    }

    return Detection(setup, reasons, warnings)
  }
}

/** Short advice for a setup, limited to what is known to be true of it. */
object SetupAdvice {
  fun tips(setup: Setup): List<String> = when (setup) {
    Setup.STOCK -> emptyList()
    Setup.HYBRID -> listOf(
      "If the scroll wheel does nothing, your launcher or an accessibility service may be taking it."
    )
    Setup.FULL_ANDROID -> listOf(
      "LightOS is not there to deliver notifications, so Molly Light uses its own background connection, or another UnifiedPush app if you choose one."
    )
  }
}
