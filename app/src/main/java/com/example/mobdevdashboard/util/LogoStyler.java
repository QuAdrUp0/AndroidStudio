package com.example.mobdevdashboard.util;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.mobdevdashboard.R;

/** Colors the 44dp provider logo tile (view_logo.xml). */
public final class LogoStyler {

    public static final int TEAL = 0;
    public static final int NAVY = 1;
    public static final int AMBER = 2;
    public static final int RED = 3;

    private LogoStyler() {
    }

    public static void apply(TextView logo, String initials, int color) {
        int bg;
        int fg;
        switch (color) {
            case NAVY:
                bg = R.color.primary_tint_strong;
                fg = R.color.primary_text;
                break;
            case AMBER:
                bg = R.color.warning_tint;
                fg = R.color.warning_text;
                break;
            case RED:
                bg = R.color.danger_tint;
                fg = R.color.danger_text;
                break;
            default:
                bg = R.color.accent_tint;
                fg = R.color.accent_text;
                break;
        }
        logo.setText(initials);
        logo.setTextColor(ContextCompat.getColor(logo.getContext(), fg));
        logo.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(logo.getContext(), bg)));
    }
}
