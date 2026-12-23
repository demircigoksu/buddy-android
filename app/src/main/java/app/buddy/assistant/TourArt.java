package app.buddy.assistant;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * The tour's drawings (TutorialActivity): a phone with Buddy at work on it, played in a loop. Drawn, not pictures, so
 * they follow the app's language and need no files. With animations off in Android they stand still at the end.
 */
final class TourArt extends View {
    static final int BUBBLE = 0, WORK = 1, ASK = 2, STOP = 3;
    /** The panel's colour per scene (flat, the same in the light and the dark look), and a darker one for details. */
    static final int[] BACK = {0xFFD9683F, 0xFF2F7D6B, 0xFFE0A93B, 0xFF3D63A8};
    private static final int INK = 0xFF26211C, PAPER = 0xFFFBF7F0, LINE = 0xFFE3DACB, GREY = 0xFF8B8276, GOOD = 0xFF2F7D6B,
            BAD = 0xFFB3402B, CORAL = 0xFFD9683F;
    private static final long LOOP = 5600;

    private final int scene;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final Path path = new Path();
    private final Drawable face, tile;
    private final boolean rtl;
    private ValueAnimator anim;
    /** Where the loop is, 0 to 1. */
    private float t = 0.86f;

    TourArt(Context c, int scene) {
        super(c);
        this.scene = scene;
        face = c.getDrawable(R.drawable.bubble_face);
        tile = c.getDrawable(R.drawable.ic_launcher_background);
        rtl = c.getResources().getConfiguration().getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); // the page's text says the same
    }

    /** Stands still at this moment of the loop (0 to 1). */
    void still(float at) {
        if (anim != null) anim.cancel();
        anim = null;
        t = at;
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        anim = ValueAnimator.ofFloat(0, 1);
        anim.setDuration(LOOP);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(a -> {
            t = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (anim != null) anim.cancel();
        anim = null;
        super.onDetachedFromWindow();
    }

    /** 0 before from, 1 after to, eased between: one movement's share of the loop. */
    private float in(float from, float to) {
        float x = Math.max(0, Math.min(1, (t - from) / (to - from)));
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }

    // the drawing's own units: the phone is 220 wide, its screen starts at 0,0
    private static final float W = 220;

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        c.drawColor(BACK[scene]);
        // the phone stands on the panel's lower edge, cut off by it
        float s = Math.min(w * 0.68f / W, h * 0.90f / 268f);
        c.save();
        c.translate((w - W * s) / 2, h - 262 * s);
        c.scale(s, s);
        fill(-9, -9, W + 9, 330, 27, INK);
        c.save();
        path.reset();
        path.addRoundRect(0, 0, W, 320, 19, 19, Path.Direction.CW);
        c.clipPath(path);
        c.drawColor(PAPER);
        switch (scene) {
            case BUBBLE:
                bubble(c);
                break;
            case WORK:
                work(c);
                break;
            case ASK:
                ask(c);
                break;
            default:
                stop(c);
                break;
        }
        c.restore();
        c.restore();
    }

    private Canvas on;

    private void fill(float l, float top, float right, float b, float rad, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        r.set(l, top, right, b);
        on.drawRoundRect(r, rad, rad, p);
    }

    @Override
    public void draw(Canvas c) {
        on = c;
        super.draw(c);
    }

    private void words(String s, float x, float y, float max, float size, int weight, int color, Paint.Align align) {
        tp.setTypeface(Ui.sans(getContext(), weight));
        tp.setTextSize(size);
        tp.setColor(color);
        tp.setTextAlign(align);
        // a longer language gets smaller letters first, then an ellipsis
        while (tp.measureText(s) > max && tp.getTextSize() > size * 0.78f) tp.setTextSize(tp.getTextSize() - 0.25f);
        on.drawText(TextUtils.ellipsize(s, tp, max, TextUtils.TruncateAt.END).toString(), x, y, tp);
    }

    private void line(String s, float x, float y, float max, float size, int weight, int color) {
        words(s, rtl ? x + max : x, y, max, size, weight, color, rtl ? Paint.Align.RIGHT : Paint.Align.LEFT);
    }

    private String str(int id) {
        return getContext().getString(id);
    }

    private void buddy(float cx, float cy, float rad) {
        on.save();
        path.reset();
        path.addCircle(cx, cy, rad, Path.Direction.CW);
        on.clipPath(path);
        tile.setBounds((int) (cx - rad), (int) (cy - rad), (int) (cx + rad), (int) (cy + rad));
        tile.draw(on);
        on.restore();
        float f = rad * 1.45f;
        on.save();
        on.translate(cx - f / 2, cy - f / 2);
        on.scale(f / 100, f / 100);
        face.setBounds(0, 0, 100, 100);
        face.draw(on);
        on.restore();
    }

    /** A fingertip on the screen; press: how far it is down, with a ring going out. */
    private void finger(float x, float y, float press) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f);
        p.setColor(Theme.withAlpha(INK, Math.round(170 * (1 - press))));
        if (press > 0 && press < 1) on.drawCircle(x, y, 9 + 20 * press, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Theme.withAlpha(INK, 0xB0));
        on.drawCircle(x, y, 9.5f, p);
    }

    /** Some app's screen: a list, in outline. */
    private void app(int rows) {
        fill(16, 20, 96, 30, 3, INK);
        for (int i = 0; i < rows; i++) {
            float y = 48 + i * 40;
            fill(16, y, 42, y + 26, 6, LINE);
            fill(52, y + 4, 52 + (i % 2 == 0 ? 98 : 74), y + 11, 2, 0xFFD3C8B6);
            fill(52, y + 17, 52 + (i % 2 == 0 ? 64 : 106), y + 23, 2, LINE);
        }
    }

    private void bubble(Canvas c) {
        app(6);
        float open = in(0.30f, 0.40f), typed = Math.max(0, Math.min(1, (t - 0.42f) / 0.26f));
        float bx = 188, by = 96;
        if (open > 0) {
            c.save();
            c.scale(open, open, bx, by + 20);
            fill(18, 128, 204, 232, 14, INK);
            line(str(R.string.app_name), 32, 151, 150, 12, 600, PAPER);
            fill(30, 164, 192, 218, 9, PAPER);
            String say = str(R.string.tour_art_ask);
            int n = Math.round(say.length() * typed);
            String now = say.substring(0, n);
            // two lines: cut at the space nearest the middle
            int cut = say.lastIndexOf(' ', say.length() / 2 + 3);
            if (cut < 0) cut = say.length();
            line(now.substring(0, Math.min(n, cut)), 41, 186, 138, 13, 500, INK);
            if (n > cut + 1) line(now.substring(cut + 1), 41, 204, 138, 13, 500, INK);
            c.restore();
        }
        buddy(bx, by, 23);
        if (t < 0.36f) {
            float go = in(0.06f, 0.22f);
            finger(110 + (bx - 110) * go, 236 + (by + 8 - 236) * go, t < 0.24f ? 0 : in(0.24f, 0.36f));
        }
    }

    private void work(Canvas c) {
        int[] say = {R.string.tour_art_step1, R.string.tour_art_step2, R.string.tour_art_step3};
        buddy(36, 40, 18);
        line(str(R.string.tour_art_working), 64, 45, 142, 13, 600, INK);
        for (int i = 0; i < 3; i++) {
            float at = 0.08f + i * 0.22f, show = in(at, at + 0.08f), ok = in(at + 0.13f, at + 0.20f);
            if (show <= 0) continue;
            float y = 78 + i * 52 + (1 - show) * 14;
            int a = Math.round(255 * show);
            fill(16, y, 204, y + 42, 8, Theme.withAlpha(0xFFEFE7DA, a));
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.5f);
            p.setColor(Theme.withAlpha(GREY, a));
            if (ok < 1) on.drawCircle(36, y + 21, 8, p);
            if (ok > 0) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(GOOD);
                on.drawCircle(36, y + 21, 10 * ok, p);
                p.setStyle(Paint.Style.STROKE);
                p.setColor(PAPER);
                p.setStrokeCap(Paint.Cap.ROUND);
                path.reset();
                path.moveTo(31.5f, y + 21.5f);
                path.lineTo(35, y + 25);
                path.lineTo(41, y + 17.5f);
                on.drawPath(path, p);
                p.setStrokeCap(Paint.Cap.BUTT);
            }
            line(str(say[i]), 54, y + 26, 142, 13, 500, Theme.withAlpha(INK, a));
        }
    }

    private void ask(Canvas c) {
        app(6);
        float up = in(0.10f, 0.22f), yes = in(0.52f, 0.60f), gone = in(0.70f, 0.78f);
        float y = 62 + (1 - up) * 240;
        if (gone < 1) {
            fill(0, 0, W, 320, 0, Theme.withAlpha(INK, Math.round(120 * up * (1 - gone))));
            c.save();
            c.translate(0, gone * 260);
            fill(12, y, 208, y + 172, 14, PAPER);
            buddy(36, y + 28, 14);
            line(str(R.string.tour_art_confirm), 58, y + 33, 140, 14, 600, INK);
            fill(24, y + 54, 196, y + 106, 8, 0xFFEFE7DA);
            line(str(R.string.tour_art_to), 36, y + 74, 150, 12, 600, GREY);
            line(str(R.string.tour_art_message), 36, y + 93, 150, 13, 500, INK);
            fill(24, y + 122, 104, y + 156, 9, 0xFFE3DACB);
            words(str(R.string.card_deny), 64, y + 144, 70, 13, 600, INK, Paint.Align.CENTER);
            fill(112, y + 122, 196, y + 156, 9, Theme.blend(0xFF1F5A4C, GOOD, yes > 0 && t < 0.64f ? 1 : 0));
            words(str(R.string.onboarding_allow), 154, y + 144, 74, 13, 600, PAPER, Paint.Align.CENTER);
            c.restore();
            if (t > 0.30f && t < 0.66f) {
                float go = in(0.30f, 0.46f);
                finger(80 + 82 * go, y + 210 - 62 * go, t < 0.50f ? 0 : in(0.50f, 0.64f));
            }
        } else {
            fill(24, 92, 196, 136, 10, GOOD);
            words(str(R.string.tour_art_sent), 110, 119, 150, 14, 600, PAPER, Paint.Align.CENTER);
        }
    }

    private void stop(Canvas c) {
        app(6);
        float hit = in(0.30f, 0.44f);
        boolean held = t > 0.34f;
        fill(16, 150, 204, 214, 14, INK);
        buddy(44, 182, 17);
        line(str(held ? R.string.tour_art_paused : R.string.tour_art_working), 70, 187, 88, 13, 600, PAPER);
        fill(164, 165, 198, 199, 9, held ? 0xFF4A443D : BAD);
        if (held) { // the phone is the user's: Buddy waits
            fill(175, 175, 179, 189, 1, PAPER);
            fill(183, 175, 187, 189, 1, PAPER);
        } else {
            fill(175, 176, 187, 188, 2, PAPER);
        }
        float go = in(0.10f, 0.28f);
        if (t < 0.95f) finger(176 - 66 * go, 250 - 148 * go, t < 0.30f ? 0 : hit);
    }
}
