package dev.deskkeys.rustdeskweb;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.webkit.*;
import android.widget.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class MainActivity extends Activity {
    static final String HOME = "https://rustdesk.com/web/";
    static final int NAVY = 0xff0b2035, MINT = 0xff51e1c1, STEEL = 0xff213c54, LIGHT = 0xffecf4ff;
    final Handler ui = new Handler(Looper.getMainLooper());
    WebView web;
    FrameLayout body;
    ScrollView welcome;
    TextView notice;
    LinearLayout bar;
    ScrollView test;
    TextView state, mode, probe, status, result, altResult, shortcuts;
    String adapter;
    boolean focused, resumed, testing, ready, loaded, captured, asked, altSeen;
    boolean enabled = true, fallback;
    int epoch;
    final Runnable escape =
            () -> {
                if (testing) showTest(false);
                enabled = false;
                sync();
            };

    int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    TextView label(String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(12), dp(5), dp(12), dp(5));
        return t;
    }

    void paint(TextView t, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(9));
        bg.setColor(active ? MINT : STEEL);
        t.setBackground(bg);
        t.setTextColor(active ? NAVY : LIGHT);
    }

    TextView chip(String s, Runnable action) {
        TextView t = label(s, 14, LIGHT);
        t.setSingleLine(true);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setFocusable(false);
        paint(t, false);
        t.setOnClickListener(v -> action.run());
        t.setOnTouchListener(
                (v, e) -> {
                    v.setAlpha(e.getActionMasked() == MotionEvent.ACTION_DOWN ? .62f : 1f);
                    return false;
                });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(40));
        p.setMargins(dp(3), dp(5), dp(3), dp(5));
        bar.addView(t, p);
        return t;
    }

    void chord(String name, int... ids) {
        chip(
                name,
                () -> {
                    if (testing || !loaded) return;
                    web.requestFocus();
                    web.evaluateJavascript(
                            "window.deskKeysV1?.chord(" + Arrays.toString(ids) + ")",
                            v -> {
                                if (!"true".equals(v))
                                    tell("Нужен активный сеанс с разрешённым вводом");
                            });
                });
    }

    void tell(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(NAVY);
        root.setFitsSystemWindows(true);
        root.setOnApplyWindowInsetsListener(
                (v, i) -> {
                    if (android.os.Build.VERSION.SDK_INT >= 30) {
                        android.graphics.Insets a =
                                i.getInsets(
                                        WindowInsets.Type.systemBars()
                                                | WindowInsets.Type.displayCutout()
                                                | WindowInsets.Type.ime());
                        v.setPadding(a.left, a.top, a.right, a.bottom);
                    } else
                        v.setPadding(
                                i.getSystemWindowInsetLeft(),
                                i.getSystemWindowInsetTop(),
                                i.getSystemWindowInsetRight(),
                                i.getSystemWindowInsetBottom());
                    return i;
                });
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(5), 0, dp(5), 0);
        scroll.addView(bar);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, -2));
        mode =
                chip(
                        "Клавиши ПК",
                        () -> {
                            if (!testing) {
                                enabled = !enabled;
                                sync();
                            }
                        });
        probe = chip("Тест", () -> showTest(!testing));
        chord("Alt+Tab", 226, 43);
        chord("Alt+Shift+Tab", 226, 225, 43);
        chord("Win", 227);
        chord("Win+Tab", 227, 43);
        chord("Ctrl+Shift+Esc", 224, 225, 41);
        chord("Alt+F4", 226, 61);
        chord("Esc", 41);
        shortcuts =
                chip(
                        "F8 / F9",
                        () -> {
                            fallback = !fallback;
                            sync();
                            tell(
                                    fallback
                                            ? "F8 → Alt+Tab, Shift+F8 → Alt+Shift+Tab, F9 → Win+Tab"
                                            : "Обычные F8 и F9");
                        });
        chip("Справка", () -> help());
        chip(
                "Перезагрузить",
                () -> {
                    if (!testing && web != null)
                        new AlertDialog.Builder(this)
                                .setMessage("Перезагрузить RustDesk Web? Текущий сеанс завершится.")
                                .setPositiveButton("Перезагрузить", (d, w) -> web.loadUrl(HOME))
                                .setNegativeButton("Отмена", null)
                                .show();
                });
        state = label("RustDesk Web", 13, MINT);
        bar.addView(state);
        body = new FrameLayout(this);
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        welcome = new ScrollView(this);
        welcome.setFillViewport(true);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(20), dp(20), dp(20), dp(20));
        welcome.addView(panel);
        TextView title = label("DeskKeys", 32, LIGHT);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(title);
        notice = label("Управление компьютером через rustdesk.com/web/", 16, LIGHT);
        notice.setGravity(Gravity.CENTER);
        panel.addView(notice);
        TextView start = label("Открыть RustDesk Web", 16, NAVY);
        start.setGravity(Gravity.CENTER);
        start.setTypeface(Typeface.DEFAULT_BOLD);
        paint(start, true);
        start.setOnClickListener(v -> startWeb());
        LinearLayout.LayoutParams btn = new LinearLayout.LayoutParams(dp(272), dp(52));
        btn.setMargins(0, dp(24), 0, dp(10));
        panel.addView(start, btn);
        TextView check = label("Проверить клавиатуру", 16, LIGHT);
        check.setGravity(Gravity.CENTER);
        paint(check, false);
        check.setOnClickListener(v -> showTest(true));
        panel.addView(check, new LinearLayout.LayoutParams(dp(272), dp(52)));
        TextView info =
                label("Тест работает без сети. Удерживайте Esc для выхода из захвата.", 13, LIGHT);
        info.setGravity(Gravity.CENTER);
        panel.addView(info);
        body.addView(welcome);
        test = new ScrollView(this);
        test.setBackgroundColor(NAVY);
        test.setVisibility(View.GONE);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(16), dp(15), dp(16));
        test.addView(card);
        card.addView(label("Локальная проверка клавиатуры", 23, LIGHT));
        status = label("", 15, MINT);
        card.addView(status);
        card.addView(
                label(
                        "На физической клавиатуре нажмите Alt+Tab, затем Win+Tab и Ctrl+C. Если DeX"
                            + " переключил окно, сочетание осталось у системы. В этом режиме ввод"
                            + " не отправляется на компьютер. Не вводите пароли.",
                        16,
                        LIGHT));
        result = label("Ожидание нажатия", 25, MINT);
        card.addView(result);
        altResult = label("", 17, LIGHT);
        card.addView(altResult);
        card.addView(
                label(
                        "Выход в сеанс — кнопка «Готово». Удержание Esc отключает захват.",
                        15,
                        LIGHT));
        body.addView(test);
        setContentView(root);
    }

    void help() {
        new AlertDialog.Builder(this)
                .setTitle("DeskKeys  ·  RustDesk Web")
                .setMessage(
                        "Неофициальный клиент. Страница загружается с rustdesk.com/web/. Она"
                            + " использует интернет и хранилище WebView.\n\n"
                            + "После подключения щёлкните по рабочему столу. Зелёная кнопка"
                            + " означает, что запрошен захват сочетаний. Реальную доставку покажет"
                            + " «Тест». Для физического ввода используйте Input source 1. Раскладку"
                            + " выбирайте на ПК.\n\n"
                            + "Удерживайте Esc или выключите «Клавиши ПК», чтобы вернуть сочетания"
                            + " Android. Переключатель F8 / F9 заменяет их на Alt+Tab и Win+Tab."
                            + " Панель прокручивается по горизонтали.")
                .setPositiveButton("Понятно", null)
                .show();
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        fallback = !Capture.supported(getWindow());
        try (InputStream in = getAssets().open("keys.js");
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            adapter = new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        buildUi();
    }

    void startWeb() {
        if (web != null || testing) return;
        try {
            web = new WebView(this);
            body.addView(web, 0);
            configure();
            welcome.setVisibility(View.GONE);
            web.requestFocus();
            sync();
        } catch (RuntimeException error) {
            resetWeb(
                    "Не удалось запустить Android System WebView. Проверьте его установку и"
                        + " обновления.");
        }
    }

    void resetWeb(String reason) {
        epoch++;
        ready = loaded = false;
        if (web != null) {
            body.removeView(web);
            web.destroy();
            web = null;
        }
        notice.setText(reason);
        welcome.setVisibility(testing ? View.GONE : View.VISIBLE);
        sync();
    }

    void configure() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setUserAgentString(
                s.getUserAgentString()
                        .replaceFirst("\\([^)]*\\)", "(X11; Linux x86_64)")
                        .replace(" Mobile ", " "));
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false);
        web.setWebChromeClient(
                new WebChromeClient() {
                    @Override
                    public void onPermissionRequest(PermissionRequest r) {
                        r.deny();
                    }
                });
        web.setWebViewClient(
                new WebViewClient() {
                    @Override
                    public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail detail) {
                        if (v == web && !isDestroyed())
                            resetWeb("WebView завершил работу. Откройте RustDesk заново.");
                        return true;
                    }

                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                        return r.isForMainFrame() && !trusted(r.getUrl());
                    }

                    @Override
                    public void onPageStarted(WebView v, String url, android.graphics.Bitmap icon) {
                        epoch++;
                        loaded = false;
                        ready = false;
                        sync();
                        if (!trusted(Uri.parse(url))) v.stopLoading();
                    }

                    @Override
                    public void onPageFinished(WebView v, String url) {
                        if (web != v || !trusted(Uri.parse(url))) return;
                        int seq = epoch;
                        web.evaluateJavascript(
                                adapter,
                                a -> {
                                    if (seq == epoch) {
                                        loaded = "true".equals(a);
                                        sync();
                                    }
                                });
                    }

                    @Override
                    public void onReceivedError(
                            WebView v, WebResourceRequest r, WebResourceError e) {
                        if (r.isForMainFrame())
                            tell(
                                    "Нет соединения с RustDesk Web. Проверьте сеть и нажмите"
                                            + " «Перезагрузить».");
                    }
                });
        web.loadUrl(HOME);
    }

    boolean trusted(Uri u) {
        return "https".equals(u.getScheme())
                && "rustdesk.com".equals(u.getEncodedAuthority())
                && u.getPath() != null
                && u.getPath().startsWith("/web/");
    }

    void showTest(boolean on) {
        if (testing == on) return;
        release();
        testing = on;
        ready = false;
        altSeen = false;
        test.setVisibility(on ? View.VISIBLE : View.GONE);
        if (web == null) welcome.setVisibility(on ? View.GONE : View.VISIBLE);
        else web.setVisibility(on ? View.INVISIBLE : View.VISIBLE);
        if (on) {
            result.setText("Ожидание нажатия");
            altResult.setText("Alt+Tab пока не получен");
            ((HorizontalScrollView) bar.getParent()).scrollTo(0, 0);
        } else if (web != null) web.requestFocus();
        sync();
    }

    void release() {
        ui.removeCallbacks(escape);
        if (loaded) web.evaluateJavascript("window.deskKeysV1?.release()", null);
    }

    void sync() {
        boolean want = resumed && focused && (testing || (enabled && ready));
        if (want != asked) {
            asked = want;
            captured = Capture.request(getWindow(), want);
            if (!want) release();
        }
        String text =
                testing
                        ? "Тест клавиш"
                        : !enabled
                                ? "Клавиши ПК выкл."
                                : !ready ? "Клавиши ПК · авто" : captured ? "Захват ПК" : "Ввод ПК";
        mode.setText(text);
        paint(mode, captured);
        probe.setText(testing ? "Готово" : "Тест");
        paint(probe, testing);
        paint(shortcuts, fallback);
        state.setText(
                web == null
                        ? "DeskKeys"
                        : !loaded ? "Загрузка…" : ready ? "ПК подключён" : "RustDesk Web");
        status.setText(
                captured
                        ? "Android принял запрос захвата. Проверьте доставку ниже."
                        : "Системный захват не подтверждён. Доступны экранные сочетания и режим F8"
                                + " / F9.");
    }

    final Runnable poll =
            new Runnable() {
                public void run() {
                    if (!resumed) return;
                    if (focused && loaded && !testing) {
                        int seq = epoch;
                        web.evaluateJavascript(
                                "window.deskKeysV1?.ready()",
                                v -> {
                                    if (seq != epoch || testing || !focused || !resumed) return;
                                    boolean next = "true".equals(v);
                                    if (ready != next) {
                                        ready = next;
                                        sync();
                                    }
                                });
                    }
                    ui.postDelayed(this, 350);
                }
            };

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        focused = focus;
        if (mode == null) return;
        if (!focus) {
            ready = false;
            release();
            if (testing && !altSeen) altResult.setText("Фокус потерян. Alt+Tab не получен.");
        }
        sync();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (web != null) web.onResume();
        sync();
        ui.post(poll);
    }

    @Override
    protected void onPause() {
        resumed = false;
        ready = false;
        ui.removeCallbacks(poll);
        release();
        sync();
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        epoch++;
        ui.removeCallbacksAndMessages(null);
        if (web != null) web.destroy();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (testing) showTest(false);
        else if (ready && enabled) {
            enabled = false;
            sync();
        } else if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    boolean route(KeyEvent e) {
        if (!resumed
                || !focused
                || !(testing || (ready && enabled && loaded))
                || !e.isFromSource(InputDevice.SOURCE_KEYBOARD)
                || e.getAction() == KeyEvent.ACTION_MULTIPLE) return false;
        int k = e.getKeyCode(), hid = Hid.usage(k);
        if (hid == 0) return false;
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (k == KeyEvent.KEYCODE_ESCAPE) {
            if (down && e.getRepeatCount() == 0) ui.postDelayed(escape, 750);
            else if (!down) ui.removeCallbacks(escape);
        }
        if (testing) {
            if (down) {
                String name = KeyEvent.keyCodeToString(k).replace("KEYCODE_", "");
                String prefix =
                        KeyEvent.isModifierKey(k)
                                ? ""
                                : (e.isCtrlPressed() ? "Ctrl + " : "")
                                        + (e.isAltPressed() ? "Alt + " : "")
                                        + (e.isShiftPressed() ? "Shift + " : "")
                                        + (e.isMetaPressed() ? "Win + " : "");
                result.setText(prefix + name);
                if (k == KeyEvent.KEYCODE_TAB && e.isAltPressed()) {
                    altSeen = true;
                    altResult.setText("Alt+Tab получен приложением");
                }
            }
            return true;
        }
        int mods =
                (e.isCtrlPressed() ? 1 : 0)
                        | (e.isShiftPressed() ? 2 : 0)
                        | (e.isAltPressed() ? 4 : 0)
                        | (e.isMetaPressed() ? 8 : 0);
        int locks =
                (e.isCapsLockOn() ? 2 : 0)
                        | (e.isNumLockOn() ? 4 : 0)
                        | (e.isScrollLockOn() ? 8 : 0);
        web.evaluateJavascript(
                "window.deskKeysV1?.key("
                        + hid
                        + ","
                        + down
                        + ","
                        + locks
                        + ","
                        + mods
                        + ","
                        + fallback
                        + ")",
                null);
        return true;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        return route(e) || super.dispatchKeyEvent(e);
    }

    @Override
    public boolean dispatchKeyShortcutEvent(KeyEvent e) {
        return route(e) || super.dispatchKeyShortcutEvent(e);
    }
}
