package app.exhale.tv;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

public final class MainActivity extends Activity {
    private BreathView view;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        view = new BreathView(this);
        setContentView(view);
        hideBars();
    }

    @Override
    public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) hideBars();
    }

    @SuppressWarnings("deprecation") // the replacement needs API 30; this one works from 26 up
    private void hideBars() {
        view.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    /** The screen stays on during a session only, so a forgotten menu still lets the screensaver start. */
    void keepAwake(boolean on) {
        if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    public boolean onKeyDown(int code, KeyEvent event) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_BUTTON_A:
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                if (event.getRepeatCount() == 0) view.press();
                return true;
            case KeyEvent.KEYCODE_DPAD_LEFT: view.move(-1, 0); return true;
            case KeyEvent.KEYCODE_DPAD_RIGHT: view.move(1, 0); return true;
            case KeyEvent.KEYCODE_DPAD_UP: view.move(0, 1); return true;
            case KeyEvent.KEYCODE_DPAD_DOWN: view.move(0, -1); return true;
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_ESCAPE:
                if (view.back()) return true;
                finish();
                return true;
            default:
                return super.onKeyDown(code, event);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        view.interrupt();
    }
}
