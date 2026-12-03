package com.example.mobdevdashboard;

import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.mobdevdashboard.data.UserStore;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseUser;

/** Grouped settings list. Rows are inflated from item_settings_row.xml. */
public class SettingsActivity extends AppCompatActivity {

    private View backgroundRow, courseRow, appearanceRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_settings);
        Ui.setupHeader(this, R.string.title_settings);

        LinearLayout account = findViewById(R.id.group_account);
        addRow(account, R.drawable.ic_user_round, R.string.row_personal_info, 0,
                v -> open(EditPersonalInfoActivity.class));
        backgroundRow = addRow(account, R.drawable.ic_circle_check, R.string.row_background, 0,
                v -> open(SurveyActivity.class));
        courseRow = addRow(account, R.drawable.ic_file_text, R.string.row_course, 0,
                v -> open(CourseActivity.class));

        LinearLayout security = findViewById(R.id.group_security);
        addRow(security, R.drawable.ic_lock_keyhole, R.string.row_change_password, 0,
                v -> open(ChangePasswordActivity.class));

        LinearLayout general = findViewById(R.id.group_general);
        addNotificationsRow(general);
        appearanceRow = addRow(general, R.drawable.ic_sun, R.string.row_appearance,
                AppearanceActivity.LABELS[AppearanceActivity.indexOf(StudyFundApp.getNightMode(this))],
                v -> open(AppearanceActivity.class));
        addRow(general, R.drawable.ic_languages, R.string.row_language, R.string.language_english,
                v -> open(LanguageActivity.class));
        addRow(general, R.drawable.ic_shield_check, R.string.row_privacy, 0,
                v -> open(PrivacyPolicyActivity.class));
        addRow(general, R.drawable.ic_file_text, R.string.row_terms, 0,
                v -> open(TermsActivity.class));
        addRow(general, R.drawable.ic_circle_help, R.string.row_help, 0,
                v -> open(HelpSupportActivity.class));

        LinearLayout management = findViewById(R.id.group_management);
        addRow(management, R.drawable.ic_log_out, R.string.row_log_out, 0, v -> Ui.signOut(this));
        View delete = addRow(management, R.drawable.ic_trash, R.string.row_delete_account, 0,
                v -> showDeleteDialog());
        int danger = ContextCompat.getColor(this, R.color.danger_text);
        ((TextView) delete.findViewById(R.id.tv_label)).setTextColor(danger);
        ImageViewCompat.setImageTintList(delete.findViewById(R.id.iv_icon), ColorStateList.valueOf(danger));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The survey may have just been answered from this row.
        TextView value = backgroundRow.findViewById(R.id.tv_value);
        value.setText(Ui.backgroundSummary(this, false));
        value.setVisibility(View.VISIBLE);
        TextView courseValue = courseRow.findViewById(R.id.tv_value);
        courseValue.setText(Ui.courseSummary(this, false));
        courseValue.setVisibility(View.VISIBLE);
        // ...and the appearance may have just changed on the Appearance screen.
        ((TextView) appearanceRow.findViewById(R.id.tv_value)).setText(
                AppearanceActivity.LABELS[AppearanceActivity.indexOf(StudyFundApp.getNightMode(this))]);
    }

    private void open(Class<?> screen) {
        startActivity(new Intent(this, screen));
    }

    /** valueRes may be 0 when the row has no current value. */
    private View addRow(LinearLayout group, int iconRes, int labelRes, int valueRes,
                        View.OnClickListener onClick) {
        View row = getLayoutInflater().inflate(R.layout.item_settings_row, group, false);
        // No divider above the first row of a group.
        row.findViewById(R.id.row_divider).setVisibility(group.getChildCount() == 0 ? View.GONE : View.VISIBLE);
        ((ImageView) row.findViewById(R.id.iv_icon)).setImageResource(iconRes);
        ((TextView) row.findViewById(R.id.tv_label)).setText(labelRes);
        if (valueRes != 0) {
            TextView value = row.findViewById(R.id.tv_value);
            value.setText(valueRes);
            value.setVisibility(View.VISIBLE);
        }
        row.findViewById(R.id.row).setOnClickListener(onClick);
        group.addView(row);
        return row;
    }

    private void addNotificationsRow(LinearLayout group) {
        View row = addRow(group, R.drawable.ic_bell, R.string.row_notifications, R.string.value_on, null);
        TextView value = row.findViewById(R.id.tv_value);
        MaterialSwitch toggle = row.findViewById(R.id.row_switch);
        row.findViewById(R.id.iv_chevron).setVisibility(View.GONE);
        toggle.setVisibility(View.VISIBLE);
        toggle.setContentDescription(getString(R.string.row_notifications));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            value.setText(checked ? R.string.value_on : R.string.value_off);
            Ui.snack(this, getString(checked
                    ? R.string.snack_notifications_on : R.string.snack_notifications_off));
        });
        // Tapping anywhere on the row flips the switch.
        row.findViewById(R.id.row).setOnClickListener(v -> toggle.toggle());
    }

    private void showDeleteDialog() {
        Dialog dialog = new Dialog(this, R.style.Theme_StudyFund_ScrimDialog);
        dialog.setContentView(R.layout.dialog_delete_account);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            // Keep the password field and Delete button above the keyboard.
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.findViewById(R.id.dialog_scrim).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());
        TextInputLayout tilPassword = dialog.findViewById(R.id.til_delete_password);
        TextInputEditText etPassword = dialog.findViewById(R.id.et_delete_password);
        dialog.findViewById(R.id.btn_delete).setOnClickListener(v -> {
            String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
            tilPassword.setError(password.isEmpty() ? getString(R.string.error_password_required) : null);
            FirebaseUser user = UserStore.currentUser();
            if (password.isEmpty() || user == null || user.getEmail() == null) return;
            v.setEnabled(false);
            // Firebase only deletes an account after a recent login: re-check the password first,
            // the same way Change Password does. Then delete users/{uid} and the account.
            user.reauthenticate(EmailAuthProvider.getCredential(user.getEmail(), password))
                    .addOnSuccessListener(ok -> UserStore.deleteAccount(error -> {
                        if (error == null) {
                            dialog.dismiss();
                            Ui.signOut(this);
                        } else {
                            v.setEnabled(true);
                            tilPassword.setError(getString(R.string.error_delete_failed));
                        }
                    }))
                    .addOnFailureListener(e -> {
                        v.setEnabled(true);
                        tilPassword.setError(getString(e instanceof FirebaseAuthInvalidCredentialsException
                                ? R.string.error_password_wrong
                                : e instanceof FirebaseNetworkException
                                        ? R.string.error_network : R.string.error_delete_failed));
                    });
        });
        dialog.show();
    }
}
