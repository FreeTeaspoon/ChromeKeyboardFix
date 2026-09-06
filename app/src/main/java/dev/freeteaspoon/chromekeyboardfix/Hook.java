package dev.freeteaspoon.chromekeyboardfix;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.util.Log;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

/**
 * Chrome's LocationBarMediator runs a clearFocus()/requestFocus() workaround when the omnibox is
 * focused from the NTP fakebox and AccessibilityState.isAccessibilityEnabled() is true. Since
 * Chromium ~150 that clearFocus() posts a keyboard hide, so the keyboard shows and immediately
 * disappears. isAccessibilityEnabled() is touchExploration || performGestures, and Chrome derives
 * performGestures by OR-ing AccessibilityServiceInfo.getCapabilities() over the enabled services.
 *
 * GKD declares CAN_PERFORM_GESTURES but is not a screen reader. This hook clears that one bit,
 * for the listed services, inside the browser process only. GKD itself is untouched.
 */
public class Hook implements IXposedHookLoadPackage {
    private static final String TAG = "ChromeKeyboardFix";

    /** Accessibility service id prefixes ("package/") whose gesture capability Chrome should not see. */
    private static final String[] TARGET_SERVICE_PREFIXES = {
            "li.songe.gkd/",
    };

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) {
        // Only the browser process reads accessibility state; skip renderer/GPU child processes.
        if (!lpparam.packageName.equals(lpparam.processName)) return;

        XposedHelpers.findAndHookMethod(
                AccessibilityServiceInfo.class,
                "getCapabilities",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        int caps = (int) param.getResult();
                        if ((caps & AccessibilityServiceInfo.CAPABILITY_CAN_PERFORM_GESTURES) == 0) {
                            return;
                        }
                        String id = ((AccessibilityServiceInfo) param.thisObject).getId();
                        if (!isTarget(id)) return;

                        param.setResult(caps & ~AccessibilityServiceInfo.CAPABILITY_CAN_PERFORM_GESTURES);
                        Log.d(TAG, "Hid CAN_PERFORM_GESTURES from " + lpparam.packageName + " for " + id);
                    }
                });

        XposedBridge.log(TAG + ": hooked AccessibilityServiceInfo.getCapabilities in " + lpparam.processName);
    }

    private static boolean isTarget(String serviceId) {
        if (serviceId == null) return false;
        for (String prefix : TARGET_SERVICE_PREFIXES) {
            if (serviceId.startsWith(prefix)) return true;
        }
        return false;
    }
}
