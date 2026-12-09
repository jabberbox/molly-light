package org.thoughtcrime.securesms.lightsetup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupClassifierTest {

  private fun facts(
    lightOs: Boolean = true,
    home: String? = "com.lightos",
    homeLabel: String? = "LightOS",
    keyFilters: List<String> = emptyList(),
    wheel: Boolean = true
  ) = SetupFacts(lightOs, home, homeLabel, keyFilters, wheel)

  @Test
  fun lightOsAsTheHomeScreenIsStock() {
    val detection = SetupClassifier.classify(facts())
    assertEquals(Setup.STOCK, detection.setup)
    assertTrue(detection.reasons.single().contains("home screen"))
    assertTrue(detection.warnings.isEmpty())
  }

  @Test
  fun lightOsInstalledWithAnotherHomeScreenIsHybridAndNamesTheLauncher() {
    val detection = SetupClassifier.classify(facts(home = "com.vandam.luma", homeLabel = "Luma"))
    assertEquals(Setup.HYBRID, detection.setup)
    assertTrue(detection.reasons.single().contains("Luma"))
  }

  @Test
  fun noLightOsIsFullAndroid() {
    assertEquals(Setup.FULL_ANDROID, SetupClassifier.classify(facts(lightOs = false, home = "com.google.android.apps.nexuslauncher")).setup)
  }

  @Test
  fun aDisabledLightOsCountsAsAbsentWhateverTheHomeScreenIs() {
    assertEquals(Setup.FULL_ANDROID, SetupClassifier.classify(facts(lightOs = false, home = "com.lightos")).setup)
  }

  @Test
  fun noChosenHomeScreenWithLightOsInstalledIsHybridNotStock() {
    val detection = SetupClassifier.classify(facts(home = null, homeLabel = null))
    assertEquals(Setup.HYBRID, detection.setup)
    assertTrue(detection.reasons.single().contains("another launcher"))
  }

  @Test
  fun aKeyFilteringServiceWarnsAboutTheWheelButDoesNotChangeTheSetup() {
    val detection = SetupClassifier.classify(facts(keyFilters = listOf("Luma"), home = "com.vandam.luma", homeLabel = "Luma"))
    assertEquals(Setup.HYBRID, detection.setup)
    assertTrue(detection.warnings.single().contains("scroll wheel"))
    assertTrue(detection.warnings.single().contains("Luma"))

    val stock = SetupClassifier.classify(facts(keyFilters = listOf("Some Service")))
    assertEquals(Setup.STOCK, stock.setup)
    assertEquals(1, stock.warnings.size)
  }

  @Test
  fun noWheelMeansNoWheelWarning() {
    assertTrue(SetupClassifier.classify(facts(wheel = false, keyFilters = listOf("Some Service"))).warnings.isEmpty())
  }

  @Test
  fun allThreeSetupsCanBeLookedUpByNameAndNoTipMentionsTheAsterisk() {
    Setup.entries.forEach {
      assertTrue(SetupAdvice.tips(it).none { tip -> tip.contains("asterisk") })
      assertEquals(it, Setup.fromName(it.name))
    }
    assertEquals(null, Setup.fromName("nonsense"))
    assertEquals(null, Setup.fromName(null))
  }
}
