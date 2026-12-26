package dev.deskkeys.rustdeskweb;

import static android.view.KeyEvent.*;

// Android KeyEvent key codes to USB HID keyboard page (0x07), without page prefix.
final class Hid {
    static int usage(int k) {
        if (k >= KEYCODE_A && k <= KEYCODE_Z) return 4 + k - KEYCODE_A;
        if (k >= KEYCODE_1 && k <= KEYCODE_9) return 30 + k - KEYCODE_1;
        if (k >= KEYCODE_F1 && k <= KEYCODE_F12) return 58 + k - KEYCODE_F1;
        if (k >= KEYCODE_NUMPAD_1 && k <= KEYCODE_NUMPAD_9) return 89 + k - KEYCODE_NUMPAD_1;
        switch (k) {
            case KEYCODE_0:
                return 39;
            case KEYCODE_ENTER:
                return 40;
            case KEYCODE_ESCAPE:
                return 41;
            case KEYCODE_DEL:
                return 42;
            case KEYCODE_TAB:
                return 43;
            case KEYCODE_SPACE:
                return 44;
            case KEYCODE_MINUS:
                return 45;
            case KEYCODE_EQUALS:
                return 46;
            case KEYCODE_LEFT_BRACKET:
                return 47;
            case KEYCODE_RIGHT_BRACKET:
                return 48;
            case KEYCODE_BACKSLASH:
                return 49;
            case KEYCODE_SEMICOLON:
                return 51;
            case KEYCODE_APOSTROPHE:
                return 52;
            case KEYCODE_GRAVE:
                return 53;
            case KEYCODE_COMMA:
                return 54;
            case KEYCODE_PERIOD:
                return 55;
            case KEYCODE_SLASH:
                return 56;
            case KEYCODE_CAPS_LOCK:
                return 57;
            case KEYCODE_SYSRQ:
                return 70;
            case KEYCODE_SCROLL_LOCK:
                return 71;
            case KEYCODE_INSERT:
                return 73;
            case KEYCODE_MOVE_HOME:
                return 74;
            case KEYCODE_PAGE_UP:
                return 75;
            case KEYCODE_FORWARD_DEL:
                return 76;
            case KEYCODE_MOVE_END:
                return 77;
            case KEYCODE_PAGE_DOWN:
                return 78;
            case KEYCODE_DPAD_RIGHT:
                return 79;
            case KEYCODE_DPAD_LEFT:
                return 80;
            case KEYCODE_DPAD_DOWN:
                return 81;
            case KEYCODE_DPAD_UP:
                return 82;
            case KEYCODE_NUM_LOCK:
                return 83;
            case KEYCODE_NUMPAD_DIVIDE:
                return 84;
            case KEYCODE_NUMPAD_MULTIPLY:
                return 85;
            case KEYCODE_NUMPAD_SUBTRACT:
                return 86;
            case KEYCODE_NUMPAD_ADD:
                return 87;
            case KEYCODE_NUMPAD_ENTER:
                return 88;
            case KEYCODE_NUMPAD_0:
                return 98;
            case KEYCODE_NUMPAD_DOT:
                return 99;
            case KEYCODE_NUMPAD_EQUALS:
                return 103;
            case KEYCODE_CTRL_LEFT:
                return 224;
            case KEYCODE_SHIFT_LEFT:
                return 225;
            case KEYCODE_ALT_LEFT:
                return 226;
            case KEYCODE_META_LEFT:
                return 227;
            case KEYCODE_CTRL_RIGHT:
                return 228;
            case KEYCODE_SHIFT_RIGHT:
                return 229;
            case KEYCODE_ALT_RIGHT:
                return 230;
            case KEYCODE_META_RIGHT:
                return 231;
            default:
                return 0;
        }
    }
}
