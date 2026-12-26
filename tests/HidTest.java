package dev.deskkeys.rustdeskweb;

import static android.view.KeyEvent.*;

public class HidTest {
    private static int count;

    private static void check(int key, int expected) {
        if (Hid.usage(key) != expected)
            throw new AssertionError("Android " + key + " != HID " + expected);
        count++;
    }

    public static void main(String[] args) {
        check(KEYCODE_ALT_LEFT, 226);
        check(KEYCODE_TAB, 43);
        check(KEYCODE_ALT_RIGHT, 230);
        check(KEYCODE_SHIFT_LEFT, 225);
        check(KEYCODE_SHIFT_RIGHT, 229);
        check(KEYCODE_CTRL_LEFT, 224);
        check(KEYCODE_CTRL_RIGHT, 228);
        check(KEYCODE_META_LEFT, 227);
        check(KEYCODE_META_RIGHT, 231);
        check(KEYCODE_ESCAPE, 41);
        check(KEYCODE_DEL, 42);
        check(KEYCODE_FORWARD_DEL, 76);
        check(KEYCODE_F1, 58);
        check(KEYCODE_F4, 61);
        check(KEYCODE_F8, 65);
        check(KEYCODE_F9, 66);
        check(KEYCODE_F12, 69);
        check(KEYCODE_ENTER, 40);
        check(KEYCODE_SPACE, 44);
        check(KEYCODE_C, 6);
        check(KEYCODE_V, 25);
        check(KEYCODE_T, 23);
        check(KEYCODE_R, 21);
        check(KEYCODE_0, 39);
        check(KEYCODE_9, 38);
        check(KEYCODE_MOVE_HOME, 74);
        check(KEYCODE_MOVE_END, 77);
        check(KEYCODE_DPAD_LEFT, 80);
        check(KEYCODE_DPAD_RIGHT, 79);
        check(KEYCODE_DPAD_UP, 82);
        check(KEYCODE_DPAD_DOWN, 81);
        check(KEYCODE_HOME, 0);
        check(KEYCODE_APP_SWITCH, 0);
        check(KEYCODE_POWER, 0);
        check(KEYCODE_VOLUME_UP, 0);
        check(KEYCODE_BACK, 0);
        System.out.println(count + " Android -> HID checks passed");
    }
}
