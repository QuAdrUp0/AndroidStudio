package com.example.mobdevdashboard.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.LayoutRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mobdevdashboard.OpportunityDetailsActivity;
import com.example.mobdevdashboard.R;
import com.example.mobdevdashboard.SignInActivity;
import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.data.UserStore;
import com.example.mobdevdashboard.model.ApplicationItem;
import com.google.android.material.snackbar.Snackbar;

/** Small helpers shared by every screen. */
public final class Ui {

    private Ui() {
    }

    /** Sets the layout and keeps content clear of the status bar, navigation bar and keyboard. */
    public static void setContent(AppCompatActivity activity, @LayoutRes int layout) {
        EdgeToEdge.enable(activity);
        activity.setContentView(layout);
        View content = activity.findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** Wires the shared back header (include_header_back.xml). */
    public static void setupHeader(AppCompatActivity activity, @StringRes int title) {
        TextView titleView = activity.findViewById(R.id.header_title);
        if (titleView != null) titleView.setText(title);
        setupBack(activity);
    }

    public static void setupBack(AppCompatActivity activity) {
        View back = activity.findViewById(R.id.btn_back);
        if (back != null) back.setOnClickListener(v -> activity.finish());
    }

    public static int dp(Context context, float dp) {
        return Math.round(dp * context.getResources().getDisplayMetrics().density);
    }

    /** Shows a Snackbar above the bottom navigation or action bar when the screen has one. */
    public static void snack(Activity activity, CharSequence message) {
        make(activity, message, Snackbar.LENGTH_SHORT).show();
    }

    /** Confirms a bookmark. A save gets a View action that opens the tab now holding it. */
    public static void snackSaved(Activity activity, String opportunityId, boolean saved) {
        if (!saved) {
            snack(activity, activity.getString(R.string.snack_removed));
            return;
        }
        // A started application lives in In Progress or Submitted, not Saved.
        int tab = Math.max(ApplicationItem.TAB_SAVED, SampleData.stageOf(opportunityId));
        make(activity, activity.getString(R.string.snack_saved), Snackbar.LENGTH_LONG)
                .setAction(R.string.action_view, v -> BottomNavHelper.openApplications(activity, tab))
                .show();
    }

    private static Snackbar make(Activity activity, CharSequence message, int duration) {
        View root = activity.findViewById(android.R.id.content);
        Snackbar snackbar = Snackbar.make(root, message, duration);
        View anchor = activity.findViewById(R.id.bottom_nav);
        if (anchor == null) anchor = activity.findViewById(R.id.action_bar_bottom);
        if (anchor != null) snackbar.setAnchorView(anchor);
        return snackbar;
    }

    /** Shows a Snackbar, then closes the screen once the user has had time to read it. */
    public static void snackThenFinish(Activity activity, CharSequence message) {
        snack(activity, message);
        View root = activity.findViewById(android.R.id.content);
        root.postDelayed(() -> {
            if (!activity.isFinishing()) activity.finish();
        }, 1100);
    }

    /**
     * The survey answers for display. Short (Settings): "2 selected", "None", "Not answered".
     * Long (Profile): the group names joined with " · ", or a full sentence when there are none.
     */
    public static String backgroundSummary(Context context, boolean longForm) {
        if (!SampleData.surveyAnswered) {
            return context.getString(longForm ? R.string.bg_take_survey : R.string.bg_not_answered);
        }
        String[] titles = context.getResources().getStringArray(R.array.bg_titles);
        StringBuilder names = new StringBuilder();
        int count = 0;
        for (int i = 0; i < SampleData.BG_COUNT; i++) {
            if (!SampleData.background[i]) continue;
            if (count++ > 0) names.append(" · ");
            names.append(titles[i]);
        }
        if (count == 0) return context.getString(longForm ? R.string.bg_none_long : R.string.bg_none);
        return longForm ? names.toString()
                : context.getResources().getQuantityString(R.plurals.bg_selected_count, count, count);
    }

    /** The chosen course group, or "Not answered" (long form adds a call to action). */
    public static String courseSummary(Context context, boolean longForm) {
        if (!SampleData.courseKnown()) {
            return context.getString(longForm ? R.string.course_not_answered : R.string.bg_not_answered);
        }
        return context.getResources().getStringArray(R.array.course_titles)[SampleData.course];
    }

    /** The signed-in account's name, or the sample name when none is known. */
    public static String userName(Context context) {
        return SampleData.userName != null ? SampleData.userName : context.getString(R.string.user_name);
    }

    /** "Maria Santos" -> "MS", "maria" -> "M". */
    public static String initials(String name) {
        StringBuilder sb = new StringBuilder();
        for (String part : name.trim().split("\\s+")) {
            if (!part.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(part.charAt(0)));
        }
        return sb.toString();
    }

    public static void openDetails(Context context, String opportunityId) {
        Intent intent = new Intent(context, OpportunityDetailsActivity.class);
        intent.putExtra(OpportunityDetailsActivity.EXTRA_ID, opportunityId);
        context.startActivity(intent);
    }

    /** Returns to Sign In, clears the whole back stack and resets the demo data. */
    public static void signOut(Activity activity) {
        UserStore.signOut(); // Firebase sign-out + clear local state; the Firestore copy stays
        Intent intent = new Intent(activity, SignInActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
