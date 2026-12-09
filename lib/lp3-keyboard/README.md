# LP3 keyboard (vendored)

Light's open-source keyboard for the Light Phone III, copied from the `ui` module of
https://github.com/lightphone/light-keyboard at commit 6e941d1 (version 0.0.19). MIT license, see LICENSE.

It is kept as Light wrote it, with these changes only:

- `Lp3Keyboard.kt` and `Lp3KeyboardWrapper.kt` use Material 3 `Text`, `Icon` and `Button` instead of Material 1, so Molly
  Light does not need a second Compose Material library. The close button's colors use the Material 3 parameter names.
- The minimum Android version is Molly's, not 33. The library only needed 33 because of how Light's app is set up.
- The tests are not copied.