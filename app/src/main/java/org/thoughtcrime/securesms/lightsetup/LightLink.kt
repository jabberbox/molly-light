package org.thoughtcrime.securesms.lightsetup

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.os.Parcel
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Talks to LightOS's SDK service the way a Light SDK tool does: bind to the service, ask for a token, then send
 * requests as a method name and a JSON payload. LightOS lets an app in only if it declares the SDK marker receiver
 * (see [LightMarkerReceiver]) and the user's "outside tools" level allows it. Everything stays on this phone.
 *
 * Calls block, so they belong on a background thread.
 */
class LightLink(context: Context) {
  private val context = context.applicationContext

  @Volatile private var binder: IBinder? = null
  @Volatile private var token = NO_AUTH
  @Volatile private var connected = CountDownLatch(1)

  class Reply(val code: Int, val text: String?) {
    val ok: Boolean get() = code == OK
  }

  private val connection = object : ServiceConnection {
    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
      binder = service
      connected.countDown()
    }

    override fun onServiceDisconnected(name: ComponentName?) {
      binder = null
      token = NO_AUTH
      connected = CountDownLatch(1)
    }
  }

  /** Binds and gets a token. False if LightOS is not there, refuses the bind or does not answer in a few seconds. */
  @Synchronized
  fun connect(): Boolean {
    if (binder != null && token != NO_AUTH) return true
    if (binder == null) {
      val intent = Intent(ACTION_BIND).setPackage(LIGHTOS)
      val bound = try {
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
      } catch (e: SecurityException) {
        false
      }
      if (!bound || !connected.await(4, TimeUnit.SECONDS)) {
        disconnect()
        return false
      }
    }
    val reply = request("GetToken", "{}")
    if (!reply.ok) return false
    // The token is a secret between this app and LightOS: keep it, never log it.
    token = TOKEN_PATTERN.find(reply.text ?: "")?.groupValues?.get(1) ?: return false
    return true
  }

  @Synchronized
  fun disconnect() {
    runCatching { context.unbindService(connection) }
    binder = null
    token = NO_AUTH
    connected = CountDownLatch(1)
  }

  fun request(method: String, json: String): Reply {
    val service = binder ?: return Reply(NOT_CONNECTED, null)
    val data = Parcel.obtain()
    val out = Parcel.obtain()
    return try {
      data.writeInterfaceToken(ACTION_BIND)
      data.writeString(method)
      data.writeString(json)
      data.writeString(token)
      service.transact(TRANSACTION_REQUEST, data, out, 0)
      out.readException()
      val code = out.readInt()
      Reply(code, out.readString())
    } catch (t: Throwable) {
      Reply(NOT_CONNECTED, null)
    } finally {
      data.recycle()
      out.recycle()
    }
  }

  companion object {
    const val LIGHTOS = "com.lightos"
    const val ACTION_BIND = "com.thelightphone.sdk.action.BIND_SERVICE"
    private const val TRANSACTION_REQUEST = 1
    private const val OK = -1
    private const val NOT_CONNECTED = 0
    private const val NO_AUTH = "no_auth"
    private val TOKEN_PATTERN = Regex("\"token\"\\s*:\\s*\"([^\"]+)\"")
  }
}
