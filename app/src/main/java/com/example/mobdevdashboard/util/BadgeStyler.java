package com.example.mobdevdashboard.util;

import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;

import com.example.mobdevdashboard.R;
import com.example.mobdevdashboard.model.Opportunity;

/** Applies the pill badge color variants from the design system. */
public final class BadgeStyler {

    public static final int MATCH = 0;
    public static final int DEADLINE_URGENT = 1;
    public static final int DEADLINE_SOON = 2;
    public static final int TYPE = 3;
    public static final int POSITIVE = 4;
    public static final int NEUTRAL = 5;
    public static final int DANGER = 6;

    private BadgeStyler() {
    }

    public static int backgroundRes(int variant) {
        switch (variant) {
            case MATCH:
            case POSITIVE:
                return R.color.accent_tint;
            case DEADLINE_URGENT:
            case DANGER:
                return R.color.danger_tint;
            case DEADLINE_SOON:
                return R.color.warning_tint;
            case TYPE:
                return R.color.primary_tint;
            default:
                return R.color.disabled_bg;
        }
    }

    public static int textRes(int variant) {
        switch (variant) {
            case MATCH:
            case POSITIVE:
                return R.color.accent_text;
            case DEADLINE_URGENT:
            case DANGER:
                return R.color.danger_text;
            case DEADLINE_SOON:
                return R.color.warning_text;
            case TYPE:
                return R.color.primary_text;
            default:
                return R.color.text_secondary;
        }
    }

    /** "94% match", or a gray "Not eligible" when the student's profile rules the program out. */
    public static void applyMatch(TextView badge, Opportunity o) {
        if (o.eligibility == Opportunity.NOT_ELIGIBLE) {
            apply(badge, badge.getContext().getString(R.string.badge_not_eligible), NEUTRAL);
        } else {
            apply(badge, badge.getContext().getString(R.string.match_badge, o.match), MATCH);
        }
    }

    public static void apply(TextView badge, CharSequence text, int variant) {
        apply(badge, text, variant, false);
    }

    public static void apply(TextView badge, CharSequence text, int variant, boolean clockIcon) {
        int textColor = ContextCompat.getColor(badge.getContext(), textRes(variant));
        badge.setText(text);
        badge.setTextColor(textColor);
        badge.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(badge.getContext(), backgroundRes(variant))));
        badge.setCompoundDrawablesRelativeWithIntrinsicBounds(
                clockIcon ? R.drawable.ic_clock_12 : 0, 0, 0, 0);
        TextViewCompat.setCompoundDrawableTintList(badge, ColorStateList.valueOf(textColor));
    }
}
