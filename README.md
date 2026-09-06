# Chrome Keyboard Fix

LSPosed module that stops Chrome for Android dismissing the keyboard the first time you tap the
search box on a new tab.

## The bug

Chrome's `LocationBarMediator.setUrlFocusChangeInProgress()` contains an old accessibility
workaround: when the omnibox is focused from the new tab page fakebox and
`AccessibilityState.isAccessibilityEnabled()` is true, it calls `clearFocus()` then
`requestFocus()` on the URL bar. Since the LocationBar focus refactor in Chromium ~150,
`clearFocus()` posts a keyboard hide, so the keyboard appears and vanishes ~250 ms later. A second
tap works because no focus animation runs.

`isAccessibilityEnabled()` is `touchExploration || performGestures`, and Chrome derives
`performGestures` by OR-ing `AccessibilityServiceInfo.getCapabilities()` across enabled services.
Any automation app that declares `CAN_PERFORM_GESTURES` (GKD, for example) trips it even though it
is not a screen reader.

Upstream: the TODO in Chromium points at crbug.com/475620206. Same report against Vanadium:
[GrapheneOS/Vanadium#1199](https://github.com/GrapheneOS/Vanadium/issues/1199).

## What the module does

Hooks `AccessibilityServiceInfo.getCapabilities()` inside the browser process and clears the
`CAN_PERFORM_GESTURES` bit for services listed in `Hook.TARGET_SERVICE_PREFIXES` (GKD by default).
The service itself is untouched; only what the browser sees changes. Renderer and GPU child
processes are skipped.

Default scope: Chrome (stable, beta, dev, canary) and Titanium Browser. Add other Chromium forks
in LSPosed's scope screen if needed.

## Install

1. Download the APK from [Releases](../../releases) and install it.
2. LSPosed Manager, Modules, enable "Chrome Keyboard Fix" with the recommended scope.
3. Force-stop the browser and reopen it.

`adb logcat -s ChromeKeyboardFix` shows a line the first time the browser queries a hidden
capability.

## Build

```bash
./gradlew :app:assembleRelease
```

Signed with the debug key unless `CHROMEKEYBOARDFIX_STORE_FILE`, `_STORE_PASSWORD`, `_KEY_ALIAS`
and `_KEY_PASSWORD` are set in `~/.gradle/gradle.properties`.
