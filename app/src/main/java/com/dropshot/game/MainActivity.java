package com.dropshot.game;

import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Full-screen WebView that runs the game from assets/index.html and
 * forwards Fire TV remote / game controller buttons to it.
 */
public class MainActivity extends Activity {

    private WebView web;

    /** Lets the page know it is running inside the TV app. */
    public static class AppBridge {
        @JavascriptInterface public String version() { return "1.0"; }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_FULLSCREEN);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                  // saves your best score
        s.setMediaPlaybackRequiresUserGesture(false);  // sound effects
        s.setAllowFileAccess(true);
        web.setBackgroundColor(0xFF0B1F3D);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new AppBridge(), "DropShotApp");
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);

        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        web.requestFocus();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        String key = null;
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_BUTTON_A:
            case KeyEvent.KEYCODE_SPACE:
                key = "select"; break;
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                key = "playpause"; break;
            case KeyEvent.KEYCODE_MENU:
            case KeyEvent.KEYCODE_BUTTON_START:
                key = "menu"; break;
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_BUTTON_B:
                key = "back"; break;
            case KeyEvent.KEYCODE_DPAD_UP:    key = "up"; break;
            case KeyEvent.KEYCODE_DPAD_DOWN:  key = "down"; break;
            case KeyEvent.KEYCODE_DPAD_LEFT:  key = "left"; break;
            case KeyEvent.KEYCODE_DPAD_RIGHT: key = "right"; break;
        }
        if (key == null) return super.dispatchKeyEvent(e);

        if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) {
            final boolean isBack = key.equals("back");
            // Wall-clock time when Android received the press. The game compares it with
            // Date.now() to measure exactly how late the press reached it, and rewinds the swing.
            long pressedAt = System.currentTimeMillis()
                    - (SystemClock.uptimeMillis() - e.getEventTime());
            web.evaluateJavascript(
                    "(window.fireRemote ? window.fireRemote('" + key + "'," + pressedAt + ") : false)",
                    new ValueCallback<String>() {
                        @Override public void onReceiveValue(String handled) {
                            // On the title screen or pause screen, Back leaves the app.
                            if (isBack && !"true".equals(handled)) finish();
                        }
                    });
        }
        return true;
    }

    @Override
    protected void onPause() {
        if (web != null) {
            web.evaluateJavascript("window.fireRemote && window.fireRemote('menu')", null);
            web.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override
    protected void onDestroy() {
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
