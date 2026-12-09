package org.thoughtcrime.securesms.conversation.v2.keyboard

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * Light's keyboard library draws in fixed dp, for a screen [LightKeyboardSettings.DESIGN_WIDTH_DP] across, which is the
 * Light Phone III at 3.0 pixels per dp. LightOS runs the phone at 2.55, so the keyboard would come out about 15% smaller
 * than the one in the stock tools. This draws [content] as if the screen were the design width across. The density and
 * the reported screen size move by the same factor, so anything sized from the two together does not change.
 */
@Composable
internal fun AtDesignDensity(content: @Composable () -> Unit) {
  val current = LocalDensity.current
  val configuration = LocalConfiguration.current
  val widthPx = configuration.screenWidthDp * current.density
  val heightPx = configuration.screenHeightDp * current.density
  val target = widthPx / LightKeyboardSettings.DESIGN_WIDTH_DP
  val scaled = remember(target, current.fontScale) { Density(target, current.fontScale) }
  val scaledConfiguration = remember(configuration, target) {
    Configuration(configuration).apply {
      screenWidthDp = (widthPx / target).toInt()
      screenHeightDp = (heightPx / target).toInt()
    }
  }
  CompositionLocalProvider(LocalDensity provides scaled, LocalConfiguration provides scaledConfiguration) {
    content()
  }
}