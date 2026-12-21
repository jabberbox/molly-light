package org.thoughtcrime.securesms.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.thoughtcrime.securesms.MainActivity
import org.thoughtcrime.securesms.R

/**
 * A notification that goes out on the same channel as incoming messages, so what it does on a phone, such as the sound,
 * the buzz, a banner or a lock screen entry, is what a real message does. It is for finding out whether notifications
 * work on a given phone and launcher without waiting for someone to write to you.
 *
 * On LightOS there is no way to dismiss another app's notification, and its asterisk stays until the notification is
 * gone. So this one removes itself after [LIFETIME_MS], and again as soon as the app is opened.
 */
object TestNotification {
  private const val NOTIFICATION_ID = 313402
  private const val LIFETIME_MS = 30_000L

  @JvmStatic
  fun send(context: Context): Boolean {
    val app = context.applicationContext
    val allowed = NotificationManagerCompat.from(app).areNotificationsEnabled() &&
      (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    if (!allowed) {
      Toast.makeText(app, "Notifications are turned off for this app in Android's settings.", Toast.LENGTH_LONG).show()
      return false
    }
    val open = PendingIntent.getActivity(
      app,
      0,
      Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    val notification = NotificationCompat.Builder(app, NotificationChannels.getInstance().messagesChannel)
      .setSmallIcon(R.drawable.ic_notification)
      .setContentTitle("Test notification")
      .setContentText("If you can see and hear this, message notifications work on this phone.")
      .setCategory(NotificationCompat.CATEGORY_MESSAGE)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .setTimeoutAfter(LIFETIME_MS)
      .setContentIntent(open)
      .build()
    NotificationManagerCompat.from(app).notify(NOTIFICATION_ID, notification)
    return true
  }

  /** Takes the test notification down if it is still showing. */
  @JvmStatic
  fun clear(context: Context) {
    NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
  }

  /** Sends the notification after [delayMs], so the phone can be locked or put away first. */
  @JvmStatic
  fun sendAfter(context: Context, delayMs: Long) {
    val app = context.applicationContext
    Handler(Looper.getMainLooper()).postDelayed({ send(app) }, delayMs)
  }
}