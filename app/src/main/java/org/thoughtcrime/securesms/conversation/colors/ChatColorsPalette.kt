package org.thoughtcrime.securesms.conversation.colors

import androidx.compose.ui.graphics.toArgb
import org.signal.core.ui.compose.theme.NameColors

/**
 * Namespaced collection of supported bubble colors and name colors.
 *
 * LIGHT-STYLE MONOCHROME PASS: every solid/gradient here is now a neutral
 * gray so the message bubbles read as monochrome by default. Values stay
 * within the same dark/medium luminance range as the original palette
 * since bubble text is always fixed white (conversation_item_sent_text_primary_color)
 * and never recomputed per bubble color -- going lighter than this would
 * make text unreadable.
 */
object ChatColorsPalette {
  object Bubbles {

    // region Default

    @JvmField
    val INDIGO = ChatColors.forColor(
      ChatColors.Id.BuiltIn,
      0xFF5D5D5D.toInt()
    )

    // endregion

    // region Solids

    @JvmField
    val CRIMSON = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF383838.toInt())

    @JvmField
    val VERMILION = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF3D3D3D.toInt())

    @JvmField
    val BURLAP = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF424242.toInt())

    @JvmField
    val FOREST = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF484848.toInt())

    @JvmField
    val WINTERGREEN = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF4D4D4D.toInt())

    @JvmField
    val TEAL = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF525252.toInt())

    @JvmField
    val BLUE = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF585858.toInt())

    @JvmField
    val ULTRAMARINE = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF4B4B4B.toInt())

    @JvmField
    val VIOLET = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF626262.toInt())

    @JvmField
    val PLUM = ChatColors.forColor(ChatColors.Id.BuiltIn, 0xFF686868.toInt())

    @JvmField
    val TAUPE = ChatColors.forColor(
      ChatColors.Id.BuiltIn,
      0xFF6D6D6D.toInt()
    )

    @JvmField
    val STEEL = ChatColors.forColor(
      ChatColors.Id.BuiltIn,
      0xFF707070.toInt()
    )

    // endregion

    // region Gradients

    @JvmField
    val EMBER = ULTRAMARINE

    @JvmField
    val MIDNIGHT = ChatColors.forGradient(
      ChatColors.Id.BuiltIn,
      ChatColors.LinearGradient(
        180f,
        intArrayOf(0xFF2C2C2C.toInt(), 0xFF787878.toInt()),
        floatArrayOf(0f, 1f)
      )
    )

    @JvmField
    val INFRARED = ChatColors.forGradient(
      ChatColors.Id.BuiltIn,
      ChatColors.LinearGradient(
        192f,
        intArrayOf(0xFF202020.toInt(), 0xFF909090.toInt()),
        floatArrayOf(0f, 1f)
      )
    )

    @JvmField
    val LAGOON = ChatColors.forGradient(
      ChatColors.Id.BuiltIn,
      ChatColors.LinearGradient(
        180f,
        intArrayOf(0xFF252525.toInt(), 0xFF6E6E6E.toInt()),
        floatArrayOf(0f, 1f)
      )
    )

    @JvmField
    val FLUORESCENT = ChatColors.forGradient(
      ChatColors.Id.BuiltIn,
      ChatColors.LinearGradient(
        192f,
        intArrayOf(0xFF1A1A1A.toInt(), 0xFF858585.toInt()),
        floatArrayOf(0f, 1f)
      )
    )

    @JvmField
    val BASIL = ChatColors.forGradient(
      ChatColors.Id.BuiltIn,
      ChatColors.LinearGradient(
        180f,
        intArrayOf(0xFF3A3A3A.toInt(), 0xFF606060.toInt()),
        floatArrayOf(0f, 1f)
      )
    )

    @JvmField
    val SUBLIME = ChatColors.forGradient(
      ChatColors.Id.BuiltIn,
      ChatColors.LinearGradient(
        180f,
        intArrayOf(
          0xFF454545.toInt(),
          0xFF6B6B6B.toInt()
        ),
        floatArrayOf(0f, 1f)
      )
    )

    @JvmField
    val SEA = ChatColors.forGradient(
      ChatColors.Id.BuiltIn,
      ChatColors.LinearGradient(
        180f,
        intArrayOf(0xFF404040.toInt(), 0xFF585858.toInt()),
        floatArrayOf(0f, 1f)
      )
    )

    @JvmField
    val TANGERINE = ChatColors.forGradient(
      ChatColors.Id.BuiltIn,
      ChatColors.LinearGradient(
        192f,
        intArrayOf(0xFF505050.toInt(), 0xFF303030.toInt()),
        floatArrayOf(0f, 1f)
      )
    )

    // endregion

    @JvmStatic
    val default = ULTRAMARINE

    /*
     * If updating this list of colors, make sure to update the backup import/export colors as well.
     */
    val solids = listOf(
      CRIMSON,
      VERMILION,
      BURLAP,
      FOREST,
      WINTERGREEN,
      TEAL,
      BLUE,
      INDIGO,
      VIOLET,
      PLUM,
      TAUPE,
      STEEL
    )
    val gradients =
      listOf(EMBER, MIDNIGHT, INFRARED, LAGOON, FLUORESCENT, BASIL, SUBLIME, SEA, TANGERINE)
    val all = listOf(default) + solids + gradients
  }

  object Names {
    @JvmStatic
    val all = NameColors.all.map { NameColor(lightColor = it.light.toArgb(), darkColor = it.dark.toArgb()) }
  }

  @JvmField
  val UNKNOWN_CONTACT = Bubbles.STEEL
}
