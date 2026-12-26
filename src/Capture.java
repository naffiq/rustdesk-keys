package dev.deskkeys.rustdeskweb;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.Window;
import android.view.WindowManager;

/**
 * Public Android API, available from 36.1. An accepted request is not proof of hardware delivery.
 */
final class Capture {
    static boolean supported(Window w) {
        return Build.VERSION.SDK_INT >= 36
                && Build.VERSION.SDK_INT_FULL >= 3600001
                && w.getContext().checkSelfPermission(Manifest.permission.CAPTURE_KEYBOARD)
                        == PackageManager.PERMISSION_GRANTED;
    }

    static boolean request(Window w, boolean on) {
        if (!supported(w)) return false;
        try {
            return Api361.apply(w, on);
        } catch (RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    private static class Api361 {
        static boolean apply(Window w, boolean on) {
            WindowManager.LayoutParams p = w.getAttributes();
            if (p.hasKeyboardCapture() != on) {
                p.setKeyboardCaptureEnabled(on);
                w.setAttributes(p);
            }
            return w.getAttributes().hasKeyboardCapture();
        }
    }
}
