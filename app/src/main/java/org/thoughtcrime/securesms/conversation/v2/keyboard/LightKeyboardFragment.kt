package org.thoughtcrime.securesms.conversation.v2.keyboard

import android.os.Bundle
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.thelightphone.lp3Keyboard.ui.DarkKeyboardColors
import com.thelightphone.lp3Keyboard.ui.Lp3KeyboardSwipeCallback
import com.thelightphone.lp3Keyboard.ui.Lp3KeyboardTheme
import com.thelightphone.lp3Keyboard.ui.Lp3KeyboardWrapper
import com.thelightphone.lp3Keyboard.ui.layout.LayoutRegistryItem
import com.thelightphone.lp3Keyboard.ui.layout.buildRootViewModel
import com.thelightphone.lp3Keyboard.ui.viewmodel.Lp3KeyboardViewModel

/**
 * Light's keyboard, shown in place of the system keyboard under the message box. It is one more keyboard
 * for the conversation's keyboard sheet (see [org.thoughtcrime.securesms.conversation.v2.ChatKeyboards.Light]),
 * like the emoji and attachment ones.
 */
class LightKeyboardFragment : Fragment() {
  private var target: EditText? = null
  private var onClose: (() -> Unit)? = null
  private var callback: EditTextKeyboardCallback? = null
  private var viewModel: Lp3KeyboardViewModel<Unit>? = null

  companion object {
    private var pendingTarget: EditText? = null
    private var pendingOnClose: (() -> Unit)? = null

    /**
     * Tells the next keyboard panel which text box it types into. The sheet creates the fragment itself, so
     * the conversation hands this over beforehand. Cleared with [detach] when the conversation goes away.
     */
    @JvmStatic
    fun attach(editText: EditText, onClose: () -> Unit) {
      pendingTarget = editText
      pendingOnClose = onClose
    }

    @JvmStatic
    fun detach(editText: EditText) {
      if (pendingTarget === editText) {
        pendingTarget = null
        pendingOnClose = null
      }
    }
  }

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    target = pendingTarget
    onClose = pendingOnClose
    val editText = target
    if (editText == null) {
      // The system recreated this panel without the text box it types into, so there is nothing to type into.
      parentFragmentManager.beginTransaction().remove(this).commit()
      return View(requireContext())
    }
    val keyCallback = EditTextKeyboardCallback(editText) { onClose?.invoke() }
    val model = LayoutRegistryItem.EnQwerty.buildRootViewModel(
      keyCallback,
      object : Lp3KeyboardSwipeCallback<Unit> {},
      haptic = { view?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP) },
    )
    keyCallback.viewModel = model
    keyCallback.refreshCaps()
    callback = keyCallback
    viewModel = model
    return ComposeView(requireContext()).apply {
      setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
      setContent { LightKeyboardPanel(model) }
    }
  }

  override fun onResume() {
    super.onResume()
    callback?.refreshCaps()
  }

  override fun onPause() {
    viewModel?.cancelHeldKeys()
    super.onPause()
  }
}

@Composable
private fun LightKeyboardPanel(viewModel: Lp3KeyboardViewModel<Unit>) {
  AtDesignDensity {
    Lp3KeyboardTheme(DarkKeyboardColors) {
      val layout by viewModel.layoutFlow.collectAsState()
      val keyboardOptions by viewModel.keyboardOptionsFlow.collectAsState()
      val layoutOptions by viewModel.layoutOptionsFlow.collectAsState()
      // The mic key is hidden: nothing here handles dictation, so it would do nothing when tapped.
      Lp3KeyboardWrapper(
        layout = layout,
        keyboardOptions = keyboardOptions.copy(displayVoice = false),
        layoutOptions = layoutOptions,
        callback = viewModel,
        swipeCallback = viewModel,
        handleHardwareKeyboardInput = false,
        remapKeyCode = null,
      )
    }
  }
}