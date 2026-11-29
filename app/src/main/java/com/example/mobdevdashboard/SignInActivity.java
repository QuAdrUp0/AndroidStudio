package com.example.mobdevdashboard;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.LogoStyler;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Launcher screen. Any non-empty username and password is accepted (sample only). */
public class SignInActivity extends AppCompatActivity {

    /** One program per well-known provider, shown as the tile row. */
    private static final String[] PROVIDER_IDS = {"cmsp", "dost", "owwa", "gbf", "sm", "mext"};
    /** Material 3 emphasized-decelerate easing. */
    private static final Interpolator EMPHASIZED_DECELERATE = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    private TextInputLayout tilUsername, tilPassword;
    private TextInputEditText etUsername, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_sign_in);

        tilUsername = findViewById(R.id.til_username);
        tilPassword = findViewById(R.id.til_password);
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);

        bindProviders();
        if (savedInstanceState == null) playEntrance();

        findViewById(R.id.btn_login).setOnClickListener(v -> attemptLogin());
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
    }

    /** Overlapping tiles for real providers in the directory, plus the true program count. */
    private void bindProviders() {
        LinearLayout row = findViewById(R.id.ll_provider_tiles);
        for (int i = 0; i < PROVIDER_IDS.length; i++) {
            Opportunity o = SampleData.find(PROVIDER_IDS[i]);
            if (o == null) continue;
            View tile = getLayoutInflater().inflate(R.layout.view_provider_tile, row, false);
            LogoStyler.apply(tile.findViewById(R.id.logo), o.initials, o.logoColor);
            if (row.getChildCount() > 0) {
                ((ViewGroup.MarginLayoutParams) tile.getLayoutParams()).setMarginStart(-Ui.dp(this, 8));
            }
            row.addView(tile);
        }
        ((TextView) findViewById(R.id.tv_providers)).setText(
                getString(R.string.sign_in_providers, SampleData.getOpportunities().size()));
    }

    /**
     * One authored moment on launch: the headline rises in, then the provider tiles land one by
     * one. ViewPropertyAnimator follows the system animator scale, so "Remove animations" shows
     * the finished screen at once.
     */
    private void playEntrance() {
        float rise = Ui.dp(this, 12);
        int[] ids = {R.id.brand_row, R.id.tv_title, R.id.tv_subtitle, R.id.tv_providers, R.id.form};
        long[] delays = {0, 60, 120, 480, 180};
        for (int i = 0; i < ids.length; i++) {
            View v = findViewById(ids[i]);
            v.setAlpha(0f);
            v.setTranslationY(rise);
            v.animate().alpha(1f).translationY(0f).setStartDelay(delays[i])
                    .setDuration(420).setInterpolator(EMPHASIZED_DECELERATE).start();
        }
        ViewGroup tiles = findViewById(R.id.ll_provider_tiles);
        for (int i = 0; i < tiles.getChildCount(); i++) {
            View tile = tiles.getChildAt(i);
            tile.setAlpha(0f);
            tile.setScaleX(0.7f);
            tile.setScaleY(0.7f);
            tile.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(240 + i * 50L)
                    .setDuration(320).setInterpolator(EMPHASIZED_DECELERATE).start();
        }
    }

    private void attemptLogin() {
        boolean userEmpty = TextUtils.isEmpty(text(etUsername));
        boolean passEmpty = TextUtils.isEmpty(text(etPassword));
        tilUsername.setError(userEmpty ? getString(R.string.error_username_required) : null);
        tilPassword.setError(passEmpty ? getString(R.string.error_password_required) : null);
        if (userEmpty || passEmpty) return;

        // Toast, not Snackbar: it outlives this screen's finish() and shows over the next one.
        Toast.makeText(this, getString(R.string.toast_logged_in, text(etUsername)),
                Toast.LENGTH_SHORT).show();

        // A fresh account (first login, or after Log Out) answers the background survey first.
        if (SampleData.surveyAnswered) {
            startActivity(new Intent(this, MainActivity.class));
        } else {
            startActivity(new Intent(this, SurveyActivity.class)
                    .putExtra(SurveyActivity.EXTRA_FIRST_RUN, true));
        }
        finish();
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
