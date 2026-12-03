package com.example.mobdevdashboard;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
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
import com.example.mobdevdashboard.data.UserStore;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.LogoStyler;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Launcher screen: log in or create an account with Firebase Authentication (email/password).
 * After either, the student's saved progress is loaded from Firestore (see UserStore).
 * An account that is still signed in skips the form and goes straight to the dashboard.
 */
public class SignInActivity extends AppCompatActivity {

    /** One program per well-known provider, shown as the tile row. */
    private static final String[] PROVIDER_IDS = {"cmsp", "dost", "owwa", "gbf", "sm", "mext"};
    /** Material 3 emphasized-decelerate easing. */
    private static final Interpolator EMPHASIZED_DECELERATE = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;
    private MaterialButton submit;
    /** False = Log in, true = Create account. */
    private boolean creating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_sign_in);

        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        tilConfirm = findViewById(R.id.til_confirm);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm);
        submit = findViewById(R.id.btn_login);

        bindProviders();
        if (savedInstanceState == null) playEntrance();

        submit.setOnClickListener(v -> attempt());
        findViewById(R.id.btn_switch_mode).setOnClickListener(v -> setCreating(!creating));
        TextView.OnEditorActionListener done = (v, actionId, event) -> {
            if (actionId != EditorInfo.IME_ACTION_DONE) return false;
            attempt();
            return true;
        };
        etPassword.setOnEditorActionListener(done);
        etConfirm.setOnEditorActionListener(done);

        // Still signed in from last time: skip the form.
        FirebaseUser user = UserStore.currentUser();
        if (user != null) loadAndEnter(user, false);
    }

    /** Switches the form between Log in and Create account. */
    private void setCreating(boolean create) {
        creating = create;
        findViewById(R.id.group_name).setVisibility(create ? View.VISIBLE : View.GONE);
        findViewById(R.id.group_confirm).setVisibility(create ? View.VISIBLE : View.GONE);
        etPassword.setImeOptions(create ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE);
        ((TextView) findViewById(R.id.tv_title)).setText(
                create ? R.string.sign_up_title : R.string.sign_in_title);
        ((TextView) findViewById(R.id.tv_subtitle)).setText(
                create ? R.string.sign_up_subtitle : R.string.sign_in_subtitle);
        submit.setText(create ? R.string.action_create_account : R.string.action_log_in);
        ((TextView) findViewById(R.id.tv_switch_prompt)).setText(
                create ? R.string.auth_prompt_existing : R.string.auth_prompt_new);
        ((TextView) findViewById(R.id.btn_switch_mode)).setText(
                create ? R.string.action_log_in : R.string.action_create_account);
        for (TextInputLayout til : new TextInputLayout[]{tilName, tilEmail, tilPassword, tilConfirm}) {
            til.setError(null);
        }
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

    /** Validates the form, then logs in or creates the account with Firebase. */
    private void attempt() {
        String name = text(etName);
        String email = text(etEmail);
        String password = text(etPassword); // trimmed: a stray space never becomes part of it
        boolean nameBad = creating && name.isEmpty();
        boolean emailBad = !Patterns.EMAIL_ADDRESS.matcher(email).matches();
        boolean passwordBad = creating ? password.length() < 8 : password.isEmpty();
        boolean confirmBad = creating && !password.equals(text(etConfirm));
        tilName.setError(nameBad ? getString(R.string.error_name_required) : null);
        tilEmail.setError(emailBad ? getString(email.isEmpty()
                ? R.string.error_email_required : R.string.error_email_invalid) : null);
        tilPassword.setError(passwordBad ? getString(creating
                ? R.string.error_password_short : R.string.error_password_required) : null);
        tilConfirm.setError(confirmBad ? getString(R.string.error_password_mismatch) : null);
        if (nameBad || emailBad || passwordBad || confirmBad) return;

        setBusy(true);
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (creating) {
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> {
                        FirebaseUser user = result.getUser();
                        user.updateProfile(new UserProfileChangeRequest.Builder()
                                .setDisplayName(name).build());
                        UserStore.create(user, name);
                        enter(true);
                    })
                    .addOnFailureListener(this::showAuthError);
        } else {
            auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(result -> loadAndEnter(result.getUser(), true))
                    .addOnFailureListener(this::showAuthError);
        }
    }

    /** Reads the account's saved progress; on failure stays here signed out, so nothing is overwritten. */
    private void loadAndEnter(FirebaseUser user, boolean greet) {
        setBusy(true);
        UserStore.load(user, error -> {
            if (isFinishing() || isDestroyed()) return;
            if (error == null) {
                enter(greet);
                return;
            }
            UserStore.signOut();
            setBusy(false);
            Toast.makeText(this, R.string.error_load_failed, Toast.LENGTH_LONG).show();
        });
    }

    /** Opens whichever survey is still unanswered, otherwise the dashboard. */
    private void enter(boolean greet) {
        if (greet) {
            // Lab 5 Toast. Toast, not Snackbar: it outlives this screen's finish().
            Toast.makeText(this, getString(R.string.toast_logged_in, SampleData.userName),
                    Toast.LENGTH_SHORT).show();
        }
        if (!SampleData.surveyAnswered) {
            startActivity(new Intent(this, SurveyActivity.class)
                    .putExtra(SurveyActivity.EXTRA_FIRST_RUN, true));
        } else if (!SampleData.courseKnown()) {
            startActivity(new Intent(this, CourseActivity.class)
                    .putExtra(CourseActivity.EXTRA_FIRST_RUN, true));
        } else {
            startActivity(new Intent(this, MainActivity.class));
        }
        finish();
    }

    /** Firebase's error, as a plain sentence on the field it belongs to. */
    private void showAuthError(Exception e) {
        setBusy(false);
        if (e instanceof FirebaseAuthUserCollisionException) {
            tilEmail.setError(getString(R.string.error_email_in_use));
        } else if (e instanceof FirebaseAuthWeakPasswordException) {
            tilPassword.setError(getString(R.string.error_password_short));
        } else if (e instanceof FirebaseAuthInvalidCredentialsException
                && "ERROR_INVALID_EMAIL".equals(((FirebaseAuthInvalidCredentialsException) e).getErrorCode())) {
            tilEmail.setError(getString(R.string.error_email_invalid));
        } else if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) {
            tilPassword.setError(getString(R.string.error_wrong_credentials));
        } else if (e instanceof FirebaseNetworkException) {
            Ui.snack(this, getString(R.string.error_network));
        } else {
            Ui.snack(this, getString(R.string.error_auth_generic));
        }
    }

    private void setBusy(boolean busy) {
        submit.setEnabled(!busy);
        submit.setText(busy ? getString(R.string.action_please_wait) : getString(
                creating ? R.string.action_create_account : R.string.action_log_in));
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
