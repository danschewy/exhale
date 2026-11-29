package app.exhale.tv;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

/**
 * Everything on screen. The projector is the lamp: black throws no light, so the room brightens as the bloom opens
 * and dims as it closes. Nothing is allocated per frame except while the colours change.
 */
final class BreathView extends View {
    private static final int CHOOSE = 0, SETTLE = 1, BREATHE = 2, PAUSED = 3, DONE = 4;
    private static final int PETALS = 6;
    private static final int[] MINUTES = {1, 2, 3, 5, 10};
    private static final long SETTLE_MS = 4000;
    /** Petals are drawn at this radius and scaled, so their gradients never have to be rebuilt to grow. */
    private static final float UNIT = 200f;

    private final MainActivity activity;
    private final SharedPreferences prefs;
    private final Paint petalA = new Paint(Paint.ANTI_ALIAS_FLAG), petalB = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** One paint per weight: changing a paint's weight builds a new font, far too slow to do while drawing. */
    private final Paint light = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint regular = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint mark = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path triangle = new Path();

    private int state = CHOOSE;
    private int technique, length;
    private long stateSince, sessionStart, pausedAt, peekUntil;
    private int doneBreaths;

    private long lastFrame;
    /**
     * Average frame time. Below about 30 frames a second the ghost layer fades out, so the breath itself stays
     * smooth. The first seconds do not count: every device stutters while an app starts.
     */
    private float pace = 0.016f, ghost = 1f;
    private long watchFrom;
    private boolean plain;
    private float shown, trail, scale = 0.55f, centre = 0.32f, colour = 1f, lean, hum, slide;
    private final float[] nameX = new float[Technique.ALL.length];
    private float measuredFor;
    private int fromA, fromB, nowA, nowB;

    BreathView(MainActivity activity) {
        super(activity);
        this.activity = activity;
        prefs = activity.getPreferences(0);
        technique = clamp(prefs.getInt("technique", 0), Technique.ALL.length);
        length = clamp(prefs.getInt("length", 2), MINUTES.length);
        for (Paint p : new Paint[] {light, regular}) {
            p.setTypeface(getResources().getFont(R.font.outfit));
            p.setFontVariationSettings(p == light ? "'wght' 300" : "'wght' 400");
            p.setTextAlign(Paint.Align.CENTER);
        }
        for (Paint p : new Paint[] {petalA, petalB, glow}) {
            p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN));
            p.setDither(true); // dark gradients band badly on a wall
        }
        setBackgroundColor(Color.BLACK);
        setFocusable(true);
        setDefaultFocusHighlightEnabled(false); // it washes the whole screen grey on a remote-driven device
        stateSince = SystemClock.uptimeMillis();
        nowA = fromA = current().colorA;
        nowB = fromB = current().colorB;
        buildShaders();
        describe();
    }

    private static int clamp(int i, int size) {
        return Math.max(0, Math.min(size - 1, i));
    }

    private Technique current() {
        return Technique.ALL[technique];
    }

    private void go(int next) {
        state = next;
        stateSince = SystemClock.uptimeMillis();
        activity.keepAwake(next == SETTLE || next == BREATHE);
        invalidate();
    }

    // ---- remote ----

    void press() {
        long now = SystemClock.uptimeMillis();
        switch (state) {
            case CHOOSE:
            case DONE:
                go(SETTLE);
                announceForAccessibility("Get comfortable");
                break;
            case SETTLE:
                break;
            case BREATHE:
                pausedAt = now;
                go(PAUSED);
                break;
            case PAUSED:
                sessionStart += now - pausedAt;
                go(BREATHE);
                break;
        }
    }

    void move(int dx, int dy) {
        if (state != CHOOSE) {
            peekUntil = SystemClock.uptimeMillis() + 3500;
            return;
        }
        int r = clamp(technique + dx, Technique.ALL.length), l = clamp(length + dy, MINUTES.length);
        if (r == technique && l == length) return;
        if (r != technique) {
            fromA = nowA;
            fromB = nowB;
            colour = 0f;
            stateSince = SystemClock.uptimeMillis();
        }
        technique = r;
        length = l;
        prefs.edit().putInt("technique", r).putInt("length", l).apply();
        describe();
        announceForAccessibility(getContentDescription());
    }

    private void describe() {
        setContentDescription(current().name + ", " + current().purpose + ", " + current().detail + ", " + minutes(MINUTES[length]));
    }

    /** True when Back was used up by leaving a session; false when the app should close. */
    boolean back() {
        if (state == CHOOSE) return false;
        go(CHOOSE);
        return true;
    }

    /** Home, the screensaver or another app took over. */
    void interrupt() {
        if (state == BREATHE) {
            pausedAt = SystemClock.uptimeMillis();
            go(PAUSED);
        } else if (state == SETTLE) {
            go(CHOOSE);
        }
    }

    // ---- drawing ----

    private void buildShaders() {
        petalA.setShader(petal(nowA));
        petalB.setShader(petal(nowB));
        int mid = mix(nowA, nowB, 0.5f);
        glow.setShader(new RadialGradient(0, 0, UNIT, new int[] {alpha(mid, 0.30f), alpha(mid, 0.10f), alpha(mid, 0f)},
            new float[] {0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
    }

    private static Shader petal(int c) {
        return new RadialGradient(0, 0, UNIT, new int[] {alpha(c, 0.30f), alpha(c, 0.42f), alpha(c, 0.50f), alpha(c, 0f)},
            new float[] {0f, 0.7f, 0.965f, 1f}, Shader.TileMode.CLAMP);
    }

    private static int alpha(int c, float a) {
        return (c & 0xFFFFFF) | (Math.round(a * 255) << 24);
    }

    private static int mix(int a, int b, float t) {
        return Color.rgb(Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t),
            Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
            Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float approach(float from, float to, float dt, float tau) {
        return to + (from - to) * (float) Math.exp(-dt / tau);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        long gap = now - lastFrame; // huge on the first frame, and after the app was away
        float dt = lastFrame == 0 ? 0.016f : Math.min(0.1f, gap / 1000f);
        lastFrame = now;
        if (gap > 250) {
            watchFrom = now + 3000;
            pace = 0.016f;
        } else if (now > watchFrom) {
            pace = approach(pace, dt, dt, 3f);
            if (pace > 0.034f) plain = true;
        }
        ghost = approach(ghost, plain ? 0f : 1f, dt, 0.6f);
        Technique r = current();

        if (state == SETTLE && now - stateSince >= SETTLE_MS) {
            sessionStart = now;
            go(BREATHE);
        }
        if (state == BREATHE && now - sessionStart >= r.sessionLength(MINUTES[length])) {
            doneBreaths = r.breaths(MINUTES[length]);
            go(DONE);
            announceForAccessibility("Done");
        }

        boolean open = state != CHOOSE;
        float target;
        switch (state) {
            case CHOOSE: target = 0.15f + 0.85f * r.level(now - stateSince); break; // a preview at real speed
            case BREATHE: target = r.level(now - sessionStart); break;
            case PAUSED: target = r.level(pausedAt - sessionStart); break;
            case DONE: target = 0.35f; break;
            default: target = 0f;
        }
        float tau = state == BREATHE && now - stateSince > 800 ? 0.06f : 0.45f;
        shown = approach(shown, target, dt, tau);
        trail = approach(trail, shown, dt, 0.40f);
        scale = approach(scale, open ? 1f : 0.55f, dt, 0.5f);
        // Alternate nostril: the light sits on the side to breathe through. Humming makes it tremble.
        Technique.Step step = state == CHOOSE ? r.step(now - stateSince) : state == BREATHE ? r.step(now - sessionStart)
            : state == PAUSED ? r.step(pausedAt - sessionStart) : null;
        lean = approach(lean, step == null ? (state == SETTLE ? r.step(0).lean : 0) : step.lean, dt, 0.7f);
        hum = approach(hum, step != null && step.hum && state != PAUSED ? 1f : 0f, dt, 0.5f);
        centre = approach(centre, open ? 0.43f : 0.32f, dt, 0.5f);
        if (colour < 1f) {
            colour = Math.min(1f, colour + dt / 0.7f);
            nowA = mix(fromA, r.colorA, colour);
            nowB = mix(fromB, r.colorB, colour);
            buildShaders();
        }

        float w = getWidth(), h = getHeight(), middle = w / 2f, cx = middle + lean * scale * h * 0.30f, cy = h * centre;
        float light = state == PAUSED ? 0.55f : 1f;

        canvas.save();
        canvas.translate(cx, cy);
        float g = h * (0.35f + 0.55f * shown) / UNIT;
        canvas.scale(g, g);
        glow.setAlpha(Math.round(255 * light * (0.12f + 0.88f * shown)));
        canvas.drawCircle(0, 0, UNIT, glow);
        canvas.restore();

        float drift = (now % 180000L) / 180000f * 360f;
        if (ghost > 0.01f) bloom(canvas, cx, cy, h * scale, trail, drift - 14f, 0.40f * light * ghost, now);
        bloom(canvas, cx, cy, h * scale, shown, drift, light, now);

        words(canvas, now, r, middle, h, dt);
        postInvalidateOnAnimation();
    }

    private void bloom(Canvas canvas, float cx, float cy, float size, float b, float turn, float strength, long now) {
        float radius = size * lerp(0.060f, 0.175f, b) / UNIT;
        float reach = size * 0.168f * b;
        int a = Math.round(255 * strength * lerp(0.62f, 1f, b));
        petalA.setAlpha(a);
        petalB.setAlpha(a);
        canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(turn + 80f * b);
        for (int i = 0; i < PETALS; i++) {
            canvas.save();
            canvas.rotate(i * 360f / PETALS);
            canvas.translate(reach, 0);
            float own = hum < 0.01f ? radius : radius * (1f + 0.045f * hum * (float) Math.sin((now % 100000) * 0.021 + i * 2.1));
            canvas.scale(own, own);
            canvas.drawCircle(0, 0, UNIT, (i & 1) == 0 ? petalA : petalB);
            canvas.restore();
        }
        canvas.restore();
    }

    private void words(Canvas canvas, long now, Technique r, float cx, float h, float dt) {
        float in = Math.min(1f, (now - stateSince) / 600f);
        switch (state) {
            case CHOOSE: {
                // A row of names that slides so the chosen one is always in the middle.
                float size = h * 0.060f;
                if (measuredFor != h) {
                    measuredFor = h;
                    light.setTextSize(size);
                    float x = 0f;
                    for (int i = 0; i < nameX.length; i++) {
                        float half = light.measureText(Technique.ALL[i].name) / 2f;
                        x += half;
                        nameX[i] = x;
                        x += half + h * 0.085f;
                    }
                }
                slide = slide == 0f ? nameX[technique] : approach(slide, nameX[technique], dt, 0.11f);
                for (int i = 0; i < nameX.length; i++) {
                    float at = cx + nameX[i] - slide;
                    float edge = Math.max(0f, 1f - Math.abs(at - cx) / (h * 0.80f));
                    line(canvas, Technique.ALL[i].name, at, h * 0.655f, size, light, i == technique ? 1f : 0.55f * edge);
                }
                line(canvas, r.purpose, cx, h * 0.735f, h * 0.036f, light, 0.85f);
                line(canvas, r.detail, cx, h * 0.788f, h * 0.031f, light, 0.60f);
                String time = minutes(MINUTES[length]);
                line(canvas, time, cx, h * 0.870f, h * 0.040f, regular, 0.95f);
                float half = regular.measureText(time) / 2f + h * 0.045f;
                arrow(canvas, cx - half, h * 0.857f, h * 0.011f, false, length > 0);
                arrow(canvas, cx + half, h * 0.857f, h * 0.011f, true, length < MINUTES.length - 1);
                line(canvas, "Press OK to begin", cx, h * 0.935f, h * 0.030f, light, 0.60f);
                break;
            }
            case SETTLE: {
                float t = (now - stateSince) / (float) SETTLE_MS;
                line(canvas, "Get comfortable", cx, h * 0.89f, h * 0.050f, light, Math.min(1f, Math.min(t * 5f, (1f - t) * 5f)));
                break;
            }
            case BREATHE: {
                long t = now - sessionStart;
                Technique.Step instruction = r.step(t);
                float into = r.into(t), left = instruction.ms - into, soft = Math.min(500f, instruction.ms / 3f);
                float fade = Math.max(0f, Math.min(1f, Math.min(into / soft, left / soft)));
                // After three rounds the pace is yours: the words step back.
                float quiet = t < 3 * r.cycle ? 1f : 0.38f;
                line(canvas, instruction.word, cx, h * 0.89f, h * 0.050f, light, fade * quiet);
                if (now < peekUntil) {
                    float peek = Math.min(1f, (peekUntil - now) / 600f);
                    line(canvas, clock(r.sessionLength(MINUTES[length]) - t) + " left", cx, h * 0.945f, h * 0.030f, light, 0.6f * peek);
                }
                break;
            }
            case PAUSED:
                line(canvas, "Paused", cx, h * 0.87f, h * 0.050f, light, in);
                line(canvas, clock(r.sessionLength(MINUTES[length]) - (pausedAt - sessionStart))
                    + " left. Press OK to continue or Back to stop.", cx, h * 0.932f, h * 0.030f, light, 0.65f * in);
                break;
            case DONE:
                line(canvas, doneBreaths == 1 ? "1 breath" : doneBreaths + " breaths", cx, h * 0.87f, h * 0.050f, light, in);
                line(canvas, "Press OK to go again or Back to choose another.", cx, h * 0.932f, h * 0.030f, light, 0.65f * in);
                break;
        }
    }

    private void line(Canvas canvas, String s, float x, float y, float size, Paint paint, float opacity) {
        if (opacity <= 0.004f) return;
        paint.setTextSize(size);
        paint.setColor(alpha(0xF3F1EC, Math.min(1f, opacity)));
        canvas.drawText(s, x, y, paint);
    }

    /** Up adds time and down takes it away, so the marks point the way the remote does. */
    private void arrow(Canvas canvas, float x, float y, float s, boolean up, boolean available) {
        triangle.rewind();
        float d = up ? -s : s;
        triangle.moveTo(x - s * 1.2f, y - d * 0.6f);
        triangle.lineTo(x + s * 1.2f, y - d * 0.6f);
        triangle.lineTo(x, y + d);
        triangle.close();
        mark.setColor(alpha(0xF3F1EC, available ? 0.8f : 0.2f));
        canvas.drawPath(triangle, mark);
    }

    private static String minutes(int n) {
        return n == 1 ? "1 minute" : n + " minutes";
    }

    private static String clock(long ms) {
        long s = Math.max(0, (ms + 999) / 1000);
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }
}
