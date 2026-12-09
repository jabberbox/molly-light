/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.core.ui.compose

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode

/**
 * LIGHT-STYLE PASS: LightOS has no press highlight or animation, so a pressed row draws nothing extra. Signal's
 * rounded animated highlight used to live here; the name stays so every row that asks for it keeps compiling.
 */
object RowPressIndication : IndicationNodeFactory {
  override fun create(interactionSource: InteractionSource): DelegatableNode = NoIndicationNode()

  override fun equals(other: Any?): Boolean = other === this

  override fun hashCode(): Int = javaClass.hashCode()
}

private class NoIndicationNode : Modifier.Node(), DrawModifierNode {
  override fun ContentDrawScope.draw() {
    drawContent()
  }
}
