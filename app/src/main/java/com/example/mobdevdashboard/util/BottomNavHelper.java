package com.example.mobdevdashboard.util;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.mobdevdashboard.ApplicationsActivity;
import com.example.mobdevdashboard.MainActivity;
import com.example.mobdevdashboard.ProfileActivity;
import com.example.mobdevdashboard.R;

/** Wires the shared bottom navigation (include_bottom_nav.xml). */
public final class BottomNavHelper {

    public static final int HOME = 0;
    public static final int APPLICATIONS = 1;
    public static final int PROFILE = 2;

    private static final int[] ITEMS = {R.id.nav_home, R.id.nav_applications, R.id.nav_profile};
    private static final int[] PILLS = {R.id.nav_home_pill, R.id.nav_applications_pill, R.id.nav_profile_pill};
    private static final int[] ICONS = {R.id.nav_home_icon, R.id.nav_applications_icon, R.id.nav_profile_icon};
    private static final int[] LABELS = {R.id.nav_home_label, R.id.nav_applications_label, R.id.nav_profile_label};
    private static final Class<?>[] TARGETS = {MainActivity.class, ApplicationsActivity.class, ProfileActivity.class};

    private BottomNavHelper() {
    }

    public static void setup(Activity activity, int active) {
        int primary = ContextCompat.getColor(activity, R.color.primary_text);
        int muted = ContextCompat.getColor(activity, R.color.text_muted);
        for (int i = 0; i < ITEMS.length; i++) {
            boolean isActive = i == active;
            View pill = activity.findViewById(PILLS[i]);
            ImageView icon = activity.findViewById(ICONS[i]);
            TextView label = activity.findViewById(LABELS[i]);

            if (isActive) {
                pill.setBackgroundResource(R.drawable.bg_round_nav);
                pill.setBackgroundTintList(ColorStateList.valueOf(
                        ContextCompat.getColor(activity, R.color.primary_tint)));
            } else {
                pill.setBackground(null);
            }
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(isActive ? primary : muted));
            label.setTextColor(isActive ? primary : muted);
            label.setTypeface(ResourcesCompat.getFont(activity,
                    isActive ? R.font.inter_semibold : R.font.inter_medium));

            final int index = i;
            View item = activity.findViewById(ITEMS[i]);
            item.setSelected(isActive);
            item.setOnClickListener(v -> navigate(activity, index));
        }
    }

    /** Switches tabs without stacking copies. Tapping the tab you are on does nothing. */
    public static void navigate(Activity activity, int index) {
        if (activity.getClass() == TARGETS[index]) return;
        start(activity, new Intent(activity, TARGETS[index]));
    }

    /** Opens My Applications on the given tab, like a bottom-nav tap. */
    public static void openApplications(Activity activity, int tab) {
        start(activity, new Intent(activity, ApplicationsActivity.class)
                .putExtra(ApplicationsActivity.EXTRA_TAB, tab));
    }

    private static void start(Activity activity, Intent intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
        if (!isTabRoot(activity)) activity.finish();
    }

    public static void goHome(Activity activity) {
        navigate(activity, HOME);
    }

    private static boolean isTabRoot(Activity activity) {
        for (Class<?> target : TARGETS) {
            if (activity.getClass() == target) return true;
        }
        return false;
    }
}
