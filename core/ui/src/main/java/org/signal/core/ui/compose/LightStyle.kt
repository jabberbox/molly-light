package org.signal.core.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * LIGHT-STYLE PASS: the look of LightOS's own settings, shared by every settings screen built from [Rows].
 *
 * Big plain names, a small gray line under them, no icons and no ripples. An on/off setting is a short line with a dot
 * on it, and a choice is a dot that is filled or empty. Sizes were measured against the Light Phone III at 408 dpi.
 */
internal object LightStyle {
  /** A row's name. */
  val RowText = TextStyle(fontSize = 28.sp, lineHeight = 33.sp)

  /** The gray line under a row's name. */
  val RowLabel = TextStyle(fontSize = 17.sp, lineHeight = 22.sp)

  /** A section's heading. */
  val Header = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = 2.sp)
}

/** Dot on the right of a line when on, a ring on the left of a line when off. */
@Composable
internal fun LightSwitchGraphic(on: Boolean, modifier: Modifier = Modifier) {
  val color = MaterialTheme.colorScheme.onSurface
  Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start) {
    if (on) {
      Box(Modifier.width(14.5.dp).height(2.22.dp).background(color))
      Box(Modifier.size(9.8.dp).clip(CircleShape).background(color))
    } else {
      Box(Modifier.size(9.8.dp).border(2.5.dp, color, CircleShape))
      Box(Modifier.width(14.5.dp).height(2.22.dp).background(color))
    }
  }
}

/** A filled dot for the chosen option, an empty ring for the others. */
@Composable
internal fun LightRadioDot(selected: Boolean, modifier: Modifier = Modifier) {
  val color = MaterialTheme.colorScheme.onSurface
  Box(
    modifier
      .size(12.dp)
      .let { if (selected) it.clip(CircleShape).background(color) else it.border(2.5.dp, color, CircleShape) }
  )
}
