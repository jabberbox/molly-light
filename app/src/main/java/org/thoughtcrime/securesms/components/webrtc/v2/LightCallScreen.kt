/*
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.components.webrtc.v2

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.signal.core.ui.R as CoreUiR
import org.thoughtcrime.securesms.R
import org.thoughtcrime.securesms.components.webrtc.WebRtcAudioOutput
import org.thoughtcrime.securesms.events.WebRtcViewModel
import org.thoughtcrime.securesms.recipients.Recipient

/**
 * LIGHT-STYLE PASS: call screens that follow the stock LightOS call screen. Solid black, a small lowercase
 * status line over a large name, bare line icons with no backgrounds, and nothing animated. The incoming
 * screen has an X to decline at the bottom left and an outline triangle to answer at the bottom right. The
 * in-call screen has a row of mute, speaker and bluetooth, and a single X to hang up at the bottom centre.
 */

private val LightWhite = Color.White

@Composable
fun LightIncomingCallScreen(
  callRecipient: Recipient,
  isVideoCall: Boolean,
  callScreenControlsListener: CallScreenControlsListener
) {
  val status = when {
    callRecipient.isGroup -> stringResource(R.string.LightCall__incoming_group)
    isVideoCall -> stringResource(R.string.LightCall__incoming_video)
    else -> stringResource(R.string.LightCall__incoming)
  }

  LightCallScaffold {
    LightCallHeader(
      status = status,
      name = callRecipient.getDisplayName(LocalContext.current),
      // The stock incoming page sits a little above the middle of the screen.
      modifier = Modifier.align(Alignment.Center).offset(y = (-26).dp)
    )

    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
      LightCallIconButton(
        icon = ImageVector.vectorResource(R.drawable.light_ic_call_decline),
        description = stringResource(R.string.LightCall__decline),
        onClick = callScreenControlsListener::onDenyCallPressed
      )

      Spacer(modifier = Modifier.weight(1f))

      if (isVideoCall && !callRecipient.isGroup) {
        Text(
          text = stringResource(R.string.LightCall__voice_only),
          color = LightWhite,
          fontSize = 18.sp,
          modifier = Modifier
            .lightClickable(onClick = callScreenControlsListener::onAcceptCallWithVoiceOnlyPressed, role = Role.Button)
            .padding(12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))
      }

      LightCallIconButton(
        icon = ImageVector.vectorResource(R.drawable.light_ic_call_answer),
        description = stringResource(R.string.LightCall__answer),
        onClick = callScreenControlsListener::onAcceptCallPressed
      )
    }
  }
}

@Composable
fun LightInCallScreen(
  callRecipient: Recipient,
  webRtcCallState: WebRtcViewModel.State,
  callStatus: String?,
  callControlsState: CallControlsState,
  callScreenControlsListener: CallScreenControlsListener
) {
  val connectedText = stringResource(R.string.LightCall__connected)
  val callingText = stringResource(R.string.LightCall__calling)
  val ringingText = stringResource(R.string.LightCall__ringing)
  val reconnectingText = stringResource(R.string.LightCall__reconnecting)

  val endedText = stringResource(R.string.LightCall__ended)
  val isEnding = webRtcCallState == WebRtcViewModel.State.CALL_DISCONNECTED ||
    webRtcCallState == WebRtcViewModel.State.CALL_BUSY ||
    webRtcCallState == WebRtcViewModel.State.CALL_ACCEPTED_ELSEWHERE ||
    webRtcCallState == WebRtcViewModel.State.CALL_DECLINED_ELSEWHERE

  val status = when {
    isEnding && !callStatus.isNullOrBlank() -> callStatus.lowercase()
    isEnding -> endedText
    webRtcCallState == WebRtcViewModel.State.CALL_CONNECTED -> connectedText
    webRtcCallState == WebRtcViewModel.State.CALL_RECONNECTING -> reconnectingText
    webRtcCallState == WebRtcViewModel.State.CALL_RINGING -> ringingText
    !callStatus.isNullOrBlank() -> callStatus.lowercase()
    else -> callingText
  }

  LightCallScaffold {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.align(Alignment.Center)
    ) {
      LightCallHeader(
        status = status,
        name = callRecipient.getDisplayName(LocalContext.current)
      )

      Spacer(modifier = Modifier.height(20.dp))

      // Hidden while the call is ending, but still laid out, so the name does not jump.
      Row(
        modifier = Modifier.alpha(if (isEnding) 0f else 1f),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        val isMicOn = callControlsState.isMicEnabled
        LightCallIconButton(
          icon = ImageVector.vectorResource(if (isMicOn) CoreUiR.drawable.symbol_mic_24 else R.drawable.symbol_mic_slash_24),
          description = stringResource(if (isMicOn) R.string.LightCall__mute else R.string.LightCall__unmute),
          onClick = { callScreenControlsListener.onMicChanged(!isMicOn) }
        )

        val isSpeakerOn = callControlsState.audioOutput == WebRtcAudioOutput.SPEAKER
        LightCallIconButton(
          icon = ImageVector.vectorResource(if (isSpeakerOn) R.drawable.symbol_speaker_fill_24 else CoreUiR.drawable.symbol_speaker_24),
          description = stringResource(R.string.LightCall__speaker),
          onClick = {
            callScreenControlsListener.onAudioOutputChanged(
              when {
                isSpeakerOn && callControlsState.isBluetoothHeadsetAvailable -> WebRtcAudioOutput.BLUETOOTH_HEADSET
                isSpeakerOn -> WebRtcAudioOutput.HANDSET
                else -> WebRtcAudioOutput.SPEAKER
              }
            )
          }
        )

        if (callControlsState.isBluetoothHeadsetAvailable) {
          val isBluetoothOn = callControlsState.audioOutput == WebRtcAudioOutput.BLUETOOTH_HEADSET
          LightCallIconButton(
            icon = ImageVector.vectorResource(if (isBluetoothOn) R.drawable.symbol_speaker_bluetooth_fill_white_24 else R.drawable.symbol_speaker_bluetooth_outline_24),
            description = stringResource(R.string.LightCall__bluetooth),
            onClick = {
              callScreenControlsListener.onAudioOutputChanged(
                if (isBluetoothOn) WebRtcAudioOutput.HANDSET else WebRtcAudioOutput.BLUETOOTH_HEADSET
              )
            }
          )
        }
      }
    }

    LightCallIconButton(
      icon = ImageVector.vectorResource(R.drawable.light_ic_call_decline),
      description = stringResource(R.string.LightCall__end),
      onClick = callScreenControlsListener::onEndCallPressed,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 24.dp)
    )
  }
}

@Composable
private fun LightCallScaffold(content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black)
      .systemBarsPadding(),
    content = content
  )
}

@Composable
private fun LightCallHeader(
  status: String,
  name: String,
  modifier: Modifier = Modifier
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp)
  ) {
    Text(
      text = status,
      color = LightWhite,
      fontSize = 20.sp,
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(20.dp))

    Text(
      text = name,
      color = LightWhite,
      fontSize = 48.sp,
      lineHeight = 52.sp,
      textAlign = TextAlign.Center,
      maxLines = 3
    )
  }
}

@Composable
private fun LightCallIconButton(
  icon: ImageVector,
  description: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .size(width = 72.dp, height = 88.dp)
      .lightClickable(onClick = onClick, role = Role.Button)
  ) {
    Image(
      imageVector = icon,
      contentDescription = description,
      colorFilter = ColorFilter.tint(LightWhite),
      modifier = Modifier.size(36.dp)
    )
  }
}

/** Clickable with no ripple, since Light's style has no animation. */
@Composable
private fun Modifier.lightClickable(onClick: () -> Unit, role: Role): Modifier {
  val interactionSource = remember { MutableInteractionSource() }
  return this.clickable(
    interactionSource = interactionSource,
    indication = null,
    role = role,
    onClick = onClick
  )
}
