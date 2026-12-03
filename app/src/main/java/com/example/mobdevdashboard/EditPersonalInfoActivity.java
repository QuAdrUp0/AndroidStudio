package com.example.mobdevdashboard;

import android.os.Bundle;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.data.UserStore;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Personal details. The name is saved to the account (Firestore); age stays sample data. */
public class EditPersonalInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_edit_personal_info);
        Ui.setupHeader(this, R.string.title_personal_info);

        TextInputLayout tilName = findViewById(R.id.til_name);
        TextInputLayout tilAge = findViewById(R.id.til_age);
        TextInputEditText etName = findViewById(R.id.et_name);
        TextInputEditText etAge = findViewById(R.id.et_age);
        etName.setText(Ui.userName(this));

        findViewById(R.id.btn_save).setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            String age = etAge.getText() == null ? "" : etAge.getText().toString().trim();
            boolean nameBad = TextUtils.isEmpty(name);
            boolean ageBad = TextUtils.isEmpty(age) || age.equals("0");
            tilName.setError(nameBad ? getString(R.string.error_name_required) : null);
            tilAge.setError(ageBad ? getString(R.string.error_age_required) : null);
            if (nameBad || ageBad) return;
            v.setEnabled(false);
            SampleData.userName = name;
            UserStore.save();
            Ui.snackThenFinish(this, getString(R.string.snack_profile_saved));
        });
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
    }
}
