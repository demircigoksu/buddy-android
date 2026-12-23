package app.buddy.assistant;

import android.os.Build;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import static app.buddy.assistant.Ui.*;

/**
 * The tour: what Buddy does and how to stay in charge of it, before anything is set up. Shown once, between the
 * welcome and the setup steps (OnboardingActivity), and again from Settings. Swiped or tapped through; Skip ends it.
 */
public class TutorialActivity extends Screen {
    private static final int[][] PAGES = {
            {R.string.tour_bubble_title, R.string.tour_bubble_text, R.string.tour_bubble_tip},
            {R.string.tour_work_title, R.string.tour_work_text, R.string.tour_work_tip},
            {R.string.tour_ask_title, R.string.tour_ask_text, R.string.tour_ask_tip},
            {R.string.tour_stop_title, R.string.tour_stop_text, R.string.tour_stop_tip},
    };
    /** The last page: what the setup will ask for, so nobody starts it without Wi-Fi or an account at hand. */
    private static final int READY = PAGES.length, COUNT = PAGES.length + 1;

    private LinearLayout marks, page, bottom;
    private GestureDetector swipes;
    private Object back;
    private int at;
    private boolean again;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        again = getIntent().getBooleanExtra("again", false);
        at = state == null ? 0 : state.getInt("at", 0);

        LinearLayout root = column(this);
        root.setBackgroundColor(BG);
        root.setFitsSystemWindows(true);
        LinearLayout top = row(this);
        top.setPaddingRelative(dp(this, 24), dp(this, 10), dp(this, 8), dp(this, 6));
        marks = row(this);
        top.addView(marks, weight1());
        Button skip = button(this, getString(again ? R.string.tour_close : R.string.tour_skip), false);
        skip.setTextSize(15);
        skip.setBackgroundResource(ripple(this, false));
        skip.setTextColor(TEXT2);
        skip.setOnClickListener(v -> done());
        LinearLayout.LayoutParams sp = wrap();
        sp.setMarginStart(dp(this, 12));
        top.addView(skip, sp);
        root.addView(top, full());

        page = column(this);
        root.addView(page, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        bottom = row(this);
        bottom.setPaddingRelative(dp(this, 20), dp(this, 8), dp(this, 20), dp(this, 16));
        root.addView(bottom, full());
        setContentView(root);

        final boolean rtl = getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        swipes = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                if (a == null || Math.abs(vx) < Math.abs(vy) * 1.5f || Math.abs(b.getX() - a.getX()) < dp(TutorialActivity.this, 48)) return false;
                boolean next = vx < 0 != rtl;
                if (next && at < COUNT - 1) go(at + 1);
                else if (!next && at > 0) go(at - 1);
                return true;
            }
        });
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("at", at);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        swipes.onTouchEvent(e);
        return super.dispatchTouchEvent(e);
    }

    /** Back is the page before (Android 13+ asks for it this way, earlier ones call onBackPressed). */
    private void backHandled(boolean on) {
        if (Build.VERSION.SDK_INT < 33 || on == (back != null)) return;
        if (on) {
            android.window.OnBackInvokedCallback cb = () -> go(at - 1);
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
            back = cb;
        } else {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback((android.window.OnBackInvokedCallback) back);
            back = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (at > 0) go(at - 1);
        else super.onBackPressed();
    }

    private void go(int to) {
        int from = at;
        at = Math.max(0, Math.min(COUNT - 1, to));
        if (at == from) return;
        render();
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) return;
        boolean rtl = page.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        page.setAlpha(0);
        page.setTranslationX((at > from) != rtl ? dp(this, 40) : -dp(this, 40));
        page.animate().alpha(1).translationX(0).setDuration(220).start();
    }

    private void done() {
        Prefs.setTourSeen(this, true);
        finish();
    }

    private void render() {
        backHandled(at > 0);
        marks.removeAllViews();
        for (int i = 0; i < COUNT; i++) {
            View m = new View(this);
            m.setBackground(rounded(this, i <= at ? ACCENT : CARD2, 2));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(this, 4), 1);
            if (i > 0) p.setMarginStart(dp(this, 5));
            marks.addView(m, p);
        }
        marks.setContentDescription(getString(R.string.onboarding_progress, at + 1, COUNT));

        page.removeAllViews();
        LinearLayout words = column(this);
        words.setPaddingRelative(dp(this, 24), dp(this, 22), dp(this, 24), dp(this, 12));
        if (at < READY) {
            page.addView(new TourArt(this, at), new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 12));
            words.addView(title(this, getString(PAGES[at][0]), 27));
            TextView t = text(this, getString(PAGES[at][1]), 17, TEXT2);
            t.setLineSpacing(0, 1.12f);
            t.setPaddingRelative(0, dp(this, 8), 0, 0);
            words.addView(t);
            LinearLayout tip = row(this);
            tip.setGravity(Gravity.TOP);
            View bar = new View(this);
            bar.setBackgroundColor(TourArt.BACK[at]);
            tip.addView(bar, new LinearLayout.LayoutParams(dp(this, 3), LinearLayout.LayoutParams.MATCH_PARENT));
            TextView tt = text(this, getString(PAGES[at][2]), 15, TEXT);
            tt.setPaddingRelative(dp(this, 12), dp(this, 2), 0, dp(this, 2));
            tip.addView(tt, weight1());
            LinearLayout.LayoutParams tp = full();
            tp.topMargin = dp(this, 16);
            words.addView(tip, tp);
        } else {
            words.addView(title(this, getString(R.string.tour_ready_title), 27));
            TextView t = text(this, getString(R.string.tour_ready_text), 17, TEXT2);
            t.setPaddingRelative(0, dp(this, 8), 0, dp(this, 10));
            words.addView(t);
            int[][] need = {
                    {R.drawable.ms_download, R.string.tour_need_wifi, R.string.tour_need_wifi_text},
                    {R.drawable.ms_person, R.string.tour_need_account, R.string.tour_need_account_text},
                    {R.drawable.ms_shield_person, R.string.tour_need_access, R.string.tour_need_access_text},
                    {R.drawable.ms_schedule, R.string.tour_need_time, R.string.tour_need_time_text},
            };
            for (int i = 0; i < need.length; i++) {
                LinearLayout r = row(this);
                r.setGravity(Gravity.TOP);
                r.setPaddingRelative(0, dp(this, 14), 0, dp(this, 14));
                FrameLayout ic = new FrameLayout(this);
                ic.setBackground(rounded(this, TourArt.BACK[i], 8));
                ic.addView(icon(this, need[i][0], 0xFFFBF7F0, 24), new FrameLayout.LayoutParams(dp(this, 24), dp(this, 24), Gravity.CENTER));
                r.addView(ic, new LinearLayout.LayoutParams(dp(this, 44), dp(this, 44)));
                LinearLayout w = column(this);
                w.setPaddingRelative(dp(this, 14), 0, 0, 0);
                w.addView(title(this, getString(need[i][1]), 17));
                TextView d = text(this, getString(need[i][2]), 15, TEXT2);
                d.setPaddingRelative(0, dp(this, 2), 0, 0);
                w.addView(d);
                r.addView(w, weight1());
                words.addView(r, full());
                if (i < need.length - 1) {
                    View l = new View(this);
                    l.setBackgroundColor(LINE);
                    words.addView(l, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(this, 1)));
                }
            }
        }
        ScrollView sv = new ScrollView(this); // (big letters, small phones)
        sv.addView(words);
        page.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, at < READY ? 8 : 1));

        bottom.removeAllViews();
        if (at > 0) {
            Button b = button(this, getString(R.string.tour_back), false);
            b.setTextSize(16);
            b.setOnClickListener(v -> go(at - 1));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, dp(this, 54), 2);
            bp.setMarginEnd(dp(this, 10));
            bottom.addView(b, bp);
        }
        boolean last = at == COUNT - 1;
        Button n = button(this, getString(!last ? R.string.tour_next : again ? R.string.tour_close : R.string.tour_to_setup), true);
        n.setTextSize(16);
        n.setOnClickListener(v -> {
            if (last) done();
            else go(at + 1);
        });
        bottom.addView(n, new LinearLayout.LayoutParams(0, dp(this, 54), 3));
    }
}
