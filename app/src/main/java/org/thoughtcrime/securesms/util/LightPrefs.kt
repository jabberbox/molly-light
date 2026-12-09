package org.thoughtcrime.securesms.util

import android.content.Context
import androidx.preference.PreferenceManager

/**
 * Molly Light's own small preference helper. Upstream Molly removed TextSecurePreferences, which
 * Molly Light used for its flags. The generic getters and setters use the default SharedPreferences
 * file, which is fine for flags that began with 1.27 or later. A flag that an older build kept in the
 * encrypted preferences, like the PIN lock, must keep reading from there (see [isPinLockEnabled]).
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

  /**
   * The PIN lock flag lives in the app's encrypted preferences, where 1.7 and every build before 1.27 kept it next to
   * the PIN's hash. 1.27 wrongly read it from the plain default file, so an update from 1.7 showed the lock as off.
   * If a 1.27 install already wrote the flag to the plain file, that is the newer choice: carry it over once.
   */
  @JvmStatic
  fun isPinLockEnabled(context: Context): Boolean {
    val secure = SecurePreferenceManager.getSecurePreferences(context)
    val plain = PreferenceManager.getDefaultSharedPreferences(context)
    if (plain.contains(PIN_LOCK_ENABLED)) {
      val value = plain.getBoolean(PIN_LOCK_ENABLED, false)
      secure.edit().putBoolean(PIN_LOCK_ENABLED, value).apply()
      plain.edit().remove(PIN_LOCK_ENABLED).apply()
      return value
    }
    return secure.getBoolean(PIN_LOCK_ENABLED, false)
  }

  @JvmStatic
  fun setPinLockEnabled(context: Context, enabled: Boolean) {
    SecurePreferenceManager.getSecurePreferences(context).edit().putBoolean(PIN_LOCK_ENABLED, enabled).apply()
    PreferenceManager.getDefaultSharedPreferences(context).edit().remove(PIN_LOCK_ENABLED).apply()
  }
}
