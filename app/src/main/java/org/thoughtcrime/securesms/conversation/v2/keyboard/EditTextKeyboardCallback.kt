package org.thoughtcrime.securesms.conversation.v2.keyboard

import android.text.InputType
import android.text.Selection
import android.text.TextUtils
import android.view.KeyEvent
import android.widget.EditText
import com.thelightphone.lp3Keyboard.ui.SpecialKey
import com.thelightphone.lp3Keyboard.ui.viewmodel.Lp3KeyboardViewModel
import com.thelightphone.lp3Keyboard.ui.viewmodel.Lp3RepeatableKeyboardCallback

/** Turns Light's key presses into edits of a normal text box, the way an input method would. */
internal class EditTextKeyboardCallback(
  private val editText: EditText,
  private val onClose: () -> Unit,
) : Lp3RepeatableKeyboardCallback {

  var viewModel: Lp3KeyboardViewModel<*>? = null

  override fun onKeyPressed(code: Int) = Unit

  override fun onSpecialKeyPressed(key: SpecialKey) {
    if (key == SpecialKey.Space) insert(" ")
  }

  override fun onKeyReleased(code: Int) = insert(String(Character.toChars(code)))

  override fun onSpecialKeyReleased(key: SpecialKey) {
    when (key) {
      SpecialKey.Backspace -> deleteBackward()
      SpecialKey.Return -> pressEnter()
      SpecialKey.Close -> onClose()
      else -> Unit
    }
  }

  override fun onKeyLongPressed(code: Int) = Unit

  override fun onSpecialKeyLongPressed(key: SpecialKey) {
    if (key == SpecialKey.Backspace) deleteWord()
  }

  override fun onSubmitWord(word: CharSequence) = insert("$word ")

  override fun onKeyRepeated(code: Int) = onKeyReleased(code)

  override fun onSpecialKeyRepeated(specialKey: SpecialKey) {
    when (specialKey) {
      SpecialKey.Space -> insert(" ")
      SpecialKey.Backspace -> deleteWord()
      else -> Unit
    }
  }

  /** The keyboard starts a sentence in capitals, as the stock one does. */
  fun refreshCaps() {
    val text = editText.text ?: return
    val caps = TextUtils.getCapsMode(text, editText.selectionStart.coerceAtLeast(0), InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
    viewModel?.setCapsMode(caps != 0)
  }

  private fun insert(text: String) {
    val editable = editText.text ?: return
    val start = minOf(editText.selectionStart, editText.selectionEnd).coerceAtLeast(0)
    val end = maxOf(editText.selectionStart, editText.selectionEnd).coerceAtLeast(0)
    editable.replace(start, end, text)
    Selection.setSelection(editable, (start + text.length).coerceAtMost(editable.length))
    refreshCaps()
  }

  private fun deleteBackward() {
    val editable = editText.text ?: return
    val start = minOf(editText.selectionStart, editText.selectionEnd).coerceAtLeast(0)
    val end = maxOf(editText.selectionStart, editText.selectionEnd).coerceAtLeast(0)
    if (end > start) {
      editable.delete(start, end)
    } else if (start > 0) {
      editable.delete(start - Character.charCount(Character.codePointBefore(editable, start)), start)
    }
    refreshCaps()
  }

  /** Deletes back to the start of the word before the cursor, trailing spaces included. */
  private fun deleteWord() {
    val editable = editText.text ?: return
    val start = minOf(editText.selectionStart, editText.selectionEnd).coerceAtLeast(0)
    val end = maxOf(editText.selectionStart, editText.selectionEnd).coerceAtLeast(0)
    if (end > start) {
      editable.delete(start, end)
    } else if (start > 0) {
      val trimmed = editable.subSequence(0, start).trimEnd()
      val lastSpace = trimmed.indexOfLast { it.isWhitespace() }
      editable.delete(if (lastSpace >= 0) lastSpace + 1 else 0, start)
    }
    refreshCaps()
  }

  /** The Return key goes through the text box's own key handling, so "Enter sends" and new lines both work. */
  private fun pressEnter() {
    editText.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
    editText.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
    refreshCaps()
  }
}