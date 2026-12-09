package org.thoughtcrime.securesms.conversation.v2

import android.view.View
import androidx.annotation.ColorRes
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LifecycleOwner
import com.google.android.material.R as MaterialR
import org.thoughtcrime.securesms.R
import org.thoughtcrime.securesms.util.Material3OnScrollHelper
import org.thoughtcrime.securesms.wallpaper.ChatWallpaper

/**
 * Scroll helper to manage the color state of the top bar and status bar.
 *
 * @param onSetToolbarColor Receives every animated frame, for scrims drawn outside the view hierarchy.
 */
class ConversationToolbarOnScrollHelper(
  activity: FragmentActivity,
  toolbarBackgrounds: List<View>,
  onSetToolbarColor: (Int) -> Unit,
  private val wallpaperProvider: () -> ChatWallpaper?,
  private val releaseNotesProvider: () -> Boolean,
  lifecycleOwner: LifecycleOwner,
  private val incognito: Boolean = false
) : Material3OnScrollHelper(
  activity = activity,
  views = toolbarBackgrounds,
  onSetToolbarColor = onSetToolbarColor,
  lifecycleOwner = lifecycleOwner
) {
  override val activeColorSet: ColorSet
    = when {
      incognito -> ColorSet.from(activity, R.color.conversation_toolbar_color_incognito)
      releaseNotesProvider() -> ColorSet.from(activity, R.color.release_notes_toolbar_scrolled)
      else -> ColorSet.from(activity, getActiveToolbarColor(wallpaperProvider() != null))
    }

  override val inactiveColorSet: ColorSet
    = when {
      incognito -> ColorSet.from(activity, R.color.conversation_toolbar_color_incognito)
      releaseNotesProvider() -> ColorSet.from(activity, R.color.release_notes_toolbar_transparent)
      else -> ColorSet.from(activity, getInactiveToolbarColor(wallpaperProvider() != null))
    }

  @ColorRes
  private fun getActiveToolbarColor(hasWallpaper: Boolean): Int {
    // LIGHT-STYLE PASS: the scrolled ("active") toolbar color used to be a
    // Material3 surface-container tone, which is visibly lighter than the
    // app's solid black background -- matching the inactive/resting color
    // here keeps the top bar the same black at all scroll positions.
    return if (hasWallpaper) R.color.conversation_toolbar_color_wallpaper_scrolled else MaterialR.attr.colorSurface
  }

  @ColorRes
  private fun getInactiveToolbarColor(hasWallpaper: Boolean): Int {
    return if (hasWallpaper) R.color.conversation_toolbar_color_wallpaper else MaterialR.attr.colorSurface
  }
}
