package org.thoughtcrime.securesms.lightsetup

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.thoughtcrime.securesms.PassphraseRequiredActivity
import org.thoughtcrime.securesms.R

/**
 * Asks which Light Phone setup the user runs. On the first launch it comes before anything else; the app says what it
 * found and pre-selects that, but every option stays open to pick. From Settings it is the same screen, and backing
 * out leaves the choice as it was.
 *
 * It deliberately is not a [PassphraseRequiredActivity], so it can show before the passphrase exists.
 */
class LightSetupActivity : ComponentActivity() {

  private val firstRun: Boolean get() = !intent.getBooleanExtra(EXTRA_FROM_SETTINGS, false)

  // Whether Molly Light may open its own call page over other apps. Changed in Android's settings, so it is
  // read again every time this screen comes back to the front.
  private var overlayAllowed by mutableStateOf(false)
  private var overlayNeedsAdb by mutableStateOf(false)

  override fun onResume() {
    super.onResume()
    overlayAllowed = Settings.canDrawOverlays(this)
  }

  private fun askForOverlay() {
    // The same page also lets the user switch it off again.
    try {
      startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
    } catch (e: ActivityNotFoundException) {
      overlayNeedsAdb = true
    } catch (e: SecurityException) {
      overlayNeedsAdb = true
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val detection = SetupDetector.detect(this)
    val startingChoice = LightSetupSettings.chosen(this) ?: detection.setup

    setContent {
      var selected by remember { mutableStateOf(startingChoice) }
      val lightOsPresent = remember { SetupDetector.gather(this).lightOsEnabled }
      // Until the user touches it, the volume keys follow the setup that is selected.
      var volumeChoice by remember { mutableStateOf(LightVolume.saved(this)) }
      val volumeOn = volumeChoice ?: LightVolume.defaultFor(selected, lightOsPresent)
      LightSetupScreen(
        detection = detection,
        selected = selected,
        firstRun = firstRun,
        volumeKeys = if (lightOsPresent) volumeOn else null,
        onVolumeKeys = {
          volumeChoice = !volumeOn
          LightVolume.setEnabled(this, !volumeOn)
        },
        fullScreenCalls = overlayAllowed,
        fullScreenCallsNeedsAdb = overlayNeedsAdb,
        packageName = packageName,
        onFullScreenCalls = ::askForOverlay,
        onSelect = { selected = it },
        onContinue = { finishWith(selected) },
        onBack = { finish() }
      )
      // On the first launch there is nothing behind this screen to go back to.
      BackHandler(enabled = firstRun) { }
    }
  }

  private fun finishWith(setup: Setup) {
    LightSetupSettings.choose(this, setup)
    if (firstRun) {
      @Suppress("DEPRECATION")
      val next = intent.getParcelableExtra<Intent>(PassphraseRequiredActivity.NEXT_INTENT_EXTRA)
      if (next != null) startActivity(next)
    }
    finish()
  }

  companion object {
    const val EXTRA_FROM_SETTINGS = "light_setup_from_settings"

    @JvmStatic
    fun fromSettings(context: android.content.Context): Intent =
      Intent(context, LightSetupActivity::class.java).putExtra(EXTRA_FROM_SETTINGS, true)
  }
}

private val Title = TextStyle(color = Color.White, fontSize = 22.sp)
private val Name = TextStyle(color = Color.White, fontSize = 28.sp)
private val Body = TextStyle(color = Color.White, fontSize = 19.sp)
private val Caption = TextStyle(color = Color(0xFFBBBBBB), fontSize = 17.sp)

@Composable
private fun LightSetupScreen(
  detection: Detection,
  selected: Setup,
  firstRun: Boolean,
  volumeKeys: Boolean?,
  onVolumeKeys: () -> Unit,
  fullScreenCalls: Boolean,
  fullScreenCallsNeedsAdb: Boolean,
  packageName: String,
  onFullScreenCalls: () -> Unit,
  onSelect: (Setup) -> Unit,
  onContinue: () -> Unit,
  onBack: () -> Unit
) {
  Column(Modifier.fillMaxSize().background(Color.Black)) {
    Column(
      Modifier
        .weight(1f)
        .fillMaxWidth()
        .statusBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 34.dp, vertical = 24.dp)
    ) {
      Text(if (firstRun) "Which setup do you use?" else "Light setup", style = Title)
      Spacer(Modifier.height(10.dp))
      Text("It looks like you're running ${detection.setup.label}.", style = Body)
      detection.reasons.forEach { Text(it, style = Caption, modifier = Modifier.padding(top = 4.dp)) }
      Spacer(Modifier.height(24.dp))

      Setup.entries.forEach { setup ->
        Row(
          Modifier
            .fillMaxWidth()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(setup) }
            .padding(vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // Always laid out, so the names never shift when the selection moves.
          Box(
            Modifier
              .size(10.dp)
              .clip(CircleShape)
              .background(if (setup == selected) Color.White else Color.Black)
          )
          Spacer(Modifier.width(14.dp))
          Column {
            Text(setup.label, style = Name)
            Text(setup.summary, style = Caption)
          }
        }
      }

      if (volumeKeys != null) {
        Column(
          Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onVolumeKeys)
        ) {
          Text("Volume keys: ${if (volumeKeys) "on" else "off"}", style = Name)
          Text(
            "Stock LightOS ignores the volume keys in other apps, so Molly Light hands them to LightOS, which shows its own volume bar. Tap to turn this on or off.",
            style = Caption
          )
        }
      }

      Column(
        Modifier
          .fillMaxWidth()
          .padding(top = 18.dp)
          .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onFullScreenCalls)
      ) {
        Text("Full-screen calls: ${if (fullScreenCalls) "on" else "off"}", style = Name)
        Text(
          "Lets an incoming Signal call open as a full page, like a normal call, instead of a banner. Tap to open Android's \"Display over other apps\" page for Molly Light.",
          style = Caption
        )
        if (fullScreenCallsNeedsAdb) {
          Text(
            "This phone has no page for that. With a USB cable, run: adb shell appops set $packageName SYSTEM_ALERT_WINDOW allow",
            style = Caption,
            modifier = Modifier.padding(top = 6.dp)
          )
        }
      }

      detection.warnings.forEach {
        Text(it, style = Caption, modifier = Modifier.padding(top = 18.dp))
      }

      Spacer(Modifier.height(18.dp))
      SetupAdvice.tips(selected).forEach {
        Text(it, style = Caption, modifier = Modifier.padding(top = 6.dp))
      }
      if (firstRun) {
        Text("You can change this any time in Settings.", style = Caption, modifier = Modifier.padding(top = 18.dp))
      }
    }

    Row(
      Modifier.fillMaxWidth().navigationBarsPadding().height(76.dp).padding(horizontal = 16.dp),
      horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // From Settings only: leave without saving. On the first launch there is nothing behind this screen.
      if (firstRun) {
        Spacer(Modifier.size(56.dp))
      } else {
        Box(
          Modifier
            .size(56.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onBack),
          contentAlignment = Alignment.Center
        ) {
          Icon(painterResource(R.drawable.light_ic_back), contentDescription = "Back", tint = Color.White, modifier = Modifier.size(32.dp))
        }
      }
      Box(
        Modifier
          .size(56.dp)
          .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onContinue),
        contentAlignment = Alignment.Center
      ) {
        Icon(painterResource(R.drawable.light_ic_send), contentDescription = "Continue", tint = Color.White, modifier = Modifier.size(32.dp))
      }
    }
  }
}
