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
        View root = activity.findViewById(android.R.id.content);
        Snackbar snackbar = Snackbar.make(root, message, Snackbar.LENGTH_SHORT);
        View anchor = activity.findViewById(R.id.bottom_nav);
        if (anchor == null) anchor = activity.findViewById(R.id.action_bar_bottom);
        if (anchor != null) snackbar.setAnchorView(anchor);
        snackbar.show();
    }

    /** Shows a Snackbar, then closes the screen once the user has had time to read it. */
    public static void snackThenFinish(Activity activity, CharSequence message) {
        snack(activity, message);
        View root = activity.findViewById(android.R.id.content);
        root.postDelayed(() -> {
            if (!activity.isFinishing()) activity.finish();
        }, 1100);
    }

    public static void openDetails(Context context, String opportunityId) {
        Intent intent = new Intent(context, OpportunityDetailsActivity.class);
        intent.putExtra(OpportunityDetailsActivity.EXTRA_ID, opportunityId);
        context.startActivity(intent);
    }

    /** Returns to Sign In and clears the whole back stack. */
    public static void signOut(Activity activity) {
        Intent intent = new Intent(activity, SignInActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
