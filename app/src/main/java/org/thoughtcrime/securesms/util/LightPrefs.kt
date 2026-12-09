package org.thoughtcrime.securesms.util

import android.content.Context
import androidx.preference.PreferenceManager

/**
 * Molly Light's own small preference helper. Upstream Molly removed TextSecurePreferences, which
 * Molly Light used for its flags. These read and write the same default SharedPreferences file and
 * keys as before, so a choice made on an older build is still honoured after updating.
 */
object LightPrefs {

  private const val PIN_LOCK_ENABLED = "pref_pin_lock_enabled"

  @JvmStatic
  fun getString(context: Context, key: String, default: String?): String? =
    PreferenceManager.getDefaultSharedPreferences(context).getString(key, default)

  @JvmStatic
  fun setString(context: Context, key: String, value: String?) {
    PreferenceManager.getDefaultSharedPreferences(context).edit().putString(key, value).apply()
  }

  @JvmStatic
  fun getBoolean(context: Context, key: String, default: Boolean): Boolean =
    PreferenceManager.getDefaultSharedPreferences(context).getBoolean(key, default)

  @JvmStatic
  fun setBoolean(context: Context, key: String, value: Boolean) {
    PreferenceManager.getDefaultSharedPreferences(context).edit().putBoolean(key, value).apply()
  }

  @JvmStatic
  fun isPinLockEnabled(context: Context): Boolean = getBoolean(context, PIN_LOCK_ENABLED, false)

  @JvmStatic
  fun setPinLockEnabled(context: Context, enabled: Boolean) = setBoolean(context, PIN_LOCK_ENABLED, enabled)
}
