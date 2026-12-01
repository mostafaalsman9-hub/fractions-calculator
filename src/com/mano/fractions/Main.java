package com.mano.fractions;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class Main extends Activity {
    static final int BG = Color.parseColor("#160A0A"), CARD = Color.parseColor("#2C1414"), ACC = Color.parseColor("#FB7185"),
            TXT = Color.parseColor("#FFF0F0"), SUB = Color.parseColor("#C29A9A"), RED = Color.parseColor("#F87171");
    EditText[] e = new EditText[4]; int op = 0; TextView[] ops = new TextView[4]; LinearLayout res;
    static final String[] SYM = {"+", "−", "×", "÷"};

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    static long gcd(long a, long b) { a = Math.abs(a); b = Math.abs(b); while (b != 0) { long t = a % b; a = b; b = t; } return a; }

    LinearLayout frac(int i) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setGravity(Gravity.CENTER); c.setPadding(dp(10), dp(10), dp(10), dp(10)); c.setBackground(bg(CARD, 14));
        for (int k = 0; k < 2; k++) {
            EditText x = new EditText(this); x.setGravity(Gravity.CENTER); x.setTextColor(TXT); x.setHintTextColor(SUB); x.setTextSize(22); x.setHint(k == 0 ? "البسط" : "المقام"); x.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED); x.setSingleLine(true);
            x.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int c2) {} public void onTextChanged(CharSequence s, int a, int b, int c2) {} public void afterTextChanged(Editable ed) { calc(); } });
            e[i * 2 + k] = x; c.addView(x, new LinearLayout.LayoutParams(dp(100), -2));
            if (k == 0) { View l = new View(this); l.setBackgroundColor(ACC); c.addView(l, new LinearLayout.LayoutParams(dp(90), dp(2))); }
        }
        return c;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); c.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); sv.addView(c);
        c.addView(tv("➗ حاسبة الكسور", 28, ACC, true));
        c.addView(tv("جمع وطرح وضرب وقسمة الكسور مع الاختصار والعدد الكسري والعشري", 14, SUB, false));
        LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER); row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        row.addView(frac(0));
        final TextView sym = tv("+", 30, ACC, true); sym.setGravity(Gravity.CENTER); sym.setPadding(dp(14), 0, dp(14), 0); row.addView(sym);
        row.addView(frac(1));
        c.addView(row, lp(18));
        LinearLayout ol = new LinearLayout(this); ol.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        for (int i = 0; i < 4; i++) {
            final int k = i; TextView t = tv(SYM[i], 22, i == 0 ? Color.BLACK : TXT, true); t.setGravity(Gravity.CENTER); t.setPadding(0, dp(10), 0, dp(10)); t.setBackground(bg(i == 0 ? ACC : CARD, 12)); ops[i] = t;
            t.setOnClickListener(v -> { op = k; sym.setText(SYM[k]); for (int j = 0; j < 4; j++) { ops[j].setBackground(bg(j == k ? ACC : CARD, 12)); ops[j].setTextColor(j == k ? Color.BLACK : TXT); } calc(); });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(dp(3), 0, dp(3), 0); ol.addView(t, p);
        }
        c.addView(ol, lp(14));
        res = new LinearLayout(this); res.setOrientation(LinearLayout.VERTICAL); res.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); c.addView(res, lp(14));
        setContentView(sv);
    }

    void card(String l, String v, boolean big) { LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(10), dp(14), dp(10)); c.setBackground(bg(CARD, 12)); c.addView(tv(l, 12, SUB, false)); TextView t = tv(v, big ? 24 : 18, TXT, true); t.setTextDirection(View.TEXT_DIRECTION_LTR); t.setGravity(Gravity.START); c.addView(t); res.addView(c, lp(7)); }

    void calc() {
        res.removeAllViews();
        long[] v = new long[4];
        try { for (int i = 0; i < 4; i++) { String s = e[i].getText().toString().trim(); if (s.isEmpty()) return; v[i] = Long.parseLong(s); } } catch (Exception ex) { return; }
        if (v[1] == 0 || v[3] == 0) { res.addView(tv("المقام لا يمكن أن يساوي صفر", 15, RED, true)); return; }
        long n, d;
        switch (op) {
            case 0: n = v[0] * v[3] + v[2] * v[1]; d = v[1] * v[3]; break;
            case 1: n = v[0] * v[3] - v[2] * v[1]; d = v[1] * v[3]; break;
            case 2: n = v[0] * v[2]; d = v[1] * v[3]; break;
            default: if (v[2] == 0) { res.addView(tv("لا يمكن القسمة على صفر", 15, RED, true)); return; } n = v[0] * v[3]; d = v[1] * v[2];
        }
        if (d < 0) { n = -n; d = -d; }
        long g = gcd(n, d); if (g > 1) { n /= g; d /= g; }
        card("الناتج", n == 0 ? "0" : (d == 1 ? String.valueOf(n) : n + " / " + d), true);
        if (d != 1 && Math.abs(n) > d) { long w = Math.abs(n) / d, r = Math.abs(n) % d; card("عدد كسري", (n < 0 ? "-" : "") + w + " و " + r + "/" + d, false); }
        card("عشري", String.format(Locale.US, "%.6f", (double) n / d).replaceAll("0+$", "").replaceAll("\\.$", ""), false);
        card("النسبة المئوية", String.format(Locale.US, "%.2f%%", 100.0 * n / d), false);
    }
}
