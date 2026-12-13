package com.ashikh.ramadan;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.icu.util.IslamicCalendar;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.Coordinates;
import com.batoulapps.adhan.PrayerTimes;
import com.batoulapps.adhan.data.DateComponents;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    // Salalah
    static final double LAT = 17.0151, LNG = 54.0924;
    static final int GREEN = Color.parseColor("#0B3D2E");
    static final int CARD = Color.parseColor("#14533F");
    static final int GOLD = Color.parseColor("#D4AF37");
    static final int CREAM = Color.parseColor("#F5EFDC");

    @Override
    protected void onResume() {
        super.onResume();
        draw();
    }

    private void draw() {
        Date now = new Date();
        PrayerTimes today = times(now);
        String[] names = {"സുബ്ഹി", "ളുഹർ", "അസർ", "മഗ്‌രിബ്", "ഇശാ"};
        Date[] at = {today.fajr, today.dhuhr, today.asr, today.maghrib, today.isha};

        int next = -1;
        for (int i = 0; i < at.length; i++) {
            if (at[i].after(now)) { next = i; break; }
        }
        Date nextTime = next >= 0 ? at[next]
                : times(new Date(now.getTime() + 86400000L)).fajr;
        int nextIndex = next >= 0 ? next : 0;

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(24));

        page.addView(text("റമളാൻ കൂട്ടുകാരൻ", 26, GOLD));
        page.addView(text("Your Companion in Worship", 14, CREAM));
        page.addView(text(hijri(), 16, CREAM));

        LinearLayout hero = box(GOLD);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.addView(text("അടുത്ത നമസ്കാരം: " + names[nextIndex], 18, GREEN));
        hero.addView(text(format(nextTime), 40, GREEN));
        hero.addView(text("ഇഫ്താർ (മഗ്‌രിബ്): " + format(today.maghrib), 15, GREEN));
        add(page, hero);

        for (int i = 0; i < names.length; i++) {
            LinearLayout row = box(CARD);
            int color = i == next ? GOLD : CREAM;
            row.addView(text(names[i], 18, color),
                    new LinearLayout.LayoutParams(0, -2, 1));
            row.addView(text(format(at[i]), 18, color));
            add(page, row);
        }
        page.addView(text("സലാലയിലെ സമയം (കണക്കാക്കിയത്)", 12, CREAM));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(GREEN);
        scroll.addView(page);
        setContentView(scroll);
    }

    private PrayerTimes times(Date day) {
        return new PrayerTimes(new Coordinates(LAT, LNG), DateComponents.from(day),
                CalculationMethod.MUSLIM_WORLD_LEAGUE.getParameters());
    }

    private String hijri() {
        String[] months = {"മുഹർറം", "സഫർ", "റബീഉൽ അവ്വൽ", "റബീഉൽ ആഖിർ",
                "ജുമാദൽ ഊലാ", "ജുമാദൽ ആഖിറ", "റജബ്", "ശഅ്ബാൻ", "റമളാൻ",
                "ശവ്വാൽ", "ദുൽ ഖഅ്ദ", "ദുൽ ഹിജ്ജ"};
        IslamicCalendar c = new IslamicCalendar();
        c.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
        c.setTimeInMillis(System.currentTimeMillis());
        return c.get(IslamicCalendar.DAY_OF_MONTH) + " "
                + months[c.get(IslamicCalendar.MONTH)] + " "
                + c.get(IslamicCalendar.YEAR);
    }

    private String format(Date d) {
        return new SimpleDateFormat("h:mm a", Locale.US).format(d);
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, dp(3), 0, dp(3));
        return t;
    }

    private LinearLayout box(int color) {
        LinearLayout l = new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(dp(18), dp(14), dp(18), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(dp(16));
        l.setBackground(bg);
        return l;
    }

    private void add(LinearLayout parent, LinearLayout child) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(10), 0, 0);
        parent.addView(child, p);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
