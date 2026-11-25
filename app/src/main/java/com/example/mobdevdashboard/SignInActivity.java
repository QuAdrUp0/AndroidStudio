package com.example.mobdevdashboard;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.inputmethod.EditorInfo;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Launcher screen. Any non-empty username and password is accepted (sample only). */
public class SignInActivity extends AppCompatActivity {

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

        findViewById(R.id.btn_login).setOnClickListener(v -> attemptLogin());
        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
    }

    private void attemptLogin() {
        boolean userEmpty = TextUtils.isEmpty(text(etUsername));
        boolean passEmpty = TextUtils.isEmpty(text(etPassword));
        tilUsername.setError(userEmpty ? getString(R.string.error_username_required) : null);
        tilPassword.setError(passEmpty ? getString(R.string.error_password_required) : null);
        if (userEmpty || passEmpty) return;

        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
