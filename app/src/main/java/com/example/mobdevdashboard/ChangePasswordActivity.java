package com.example.mobdevdashboard;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Sample change-password form. No credentials are changed or stored. */
public class ChangePasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_change_password);
        Ui.setupHeader(this, R.string.title_change_password);

        TextInputLayout tilCurrent = findViewById(R.id.til_current);
        TextInputLayout tilNew = findViewById(R.id.til_new);
        TextInputLayout tilConfirm = findViewById(R.id.til_confirm);
        TextInputEditText etCurrent = findViewById(R.id.et_current);
        TextInputEditText etNew = findViewById(R.id.et_new);
        TextInputEditText etConfirm = findViewById(R.id.et_confirm);

        findViewById(R.id.btn_save).setOnClickListener(v -> {
            String current = text(etCurrent);
            String fresh = text(etNew);
            String confirm = text(etConfirm);

            boolean currentBad = current.isEmpty();
            boolean newBad = fresh.length() < 8;
            boolean confirmBad = !fresh.equals(confirm);

            tilCurrent.setError(currentBad ? getString(R.string.error_current_required) : null);
            tilNew.setError(newBad ? getString(R.string.error_password_short) : null);
            tilConfirm.setError(confirmBad ? getString(R.string.error_password_mismatch) : null);
            if (currentBad || newBad || confirmBad) return;

            v.setEnabled(false);
            Ui.snackThenFinish(this, getString(R.string.snack_password_saved));
        });
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }
}
