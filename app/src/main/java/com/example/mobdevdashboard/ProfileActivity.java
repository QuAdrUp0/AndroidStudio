package com.example.mobdevdashboard;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.DocumentItem;
import com.example.mobdevdashboard.util.BadgeStyler;
import com.example.mobdevdashboard.util.BottomNavHelper;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

/** Student identity and the document requirements checklist. */
public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_profile);
        BottomNavHelper.setup(this, BottomNavHelper.PROFILE);

        findViewById(R.id.btn_settings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.row_background).setOnClickListener(v ->
                startActivity(new Intent(this, SurveyActivity.class)));
        findViewById(R.id.row_course).setOnClickListener(v ->
                startActivity(new Intent(this, CourseActivity.class)));

        // System back returns to the dashboard.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                BottomNavHelper.goHome(ProfileActivity.this);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rebuilt every time: an upload on Document Details changes a row's status.
        bindDocuments();
        ((TextView) findViewById(R.id.tv_background)).setText(Ui.backgroundSummary(this, true));
        ((TextView) findViewById(R.id.tv_course)).setText(Ui.courseSummary(this, true));
        ((TextView) findViewById(R.id.tv_user_name)).setText(Ui.userName(this));
    }

    private void bindDocuments() {
        List<DocumentItem> documents = SampleData.getDocuments();
        int verified = 0;
        for (DocumentItem d : documents) {
            if (d.verified) verified++;
        }
        int percent = documents.isEmpty() ? 0 : Math.round(verified * 100f / documents.size());
        ((TextView) findViewById(R.id.tv_verified))
                .setText(getString(R.string.documents_verified, verified, documents.size()));
        ((TextView) findViewById(R.id.tv_verified_percent))
                .setText(getString(R.string.percent_value, percent));
        ((LinearProgressIndicator) findViewById(R.id.progress_verified)).setProgressCompat(percent, false);

        LinearLayout container = findViewById(R.id.ll_documents);
        container.removeAllViews();
        for (int i = 0; i < documents.size(); i++) {
            DocumentItem d = documents.get(i);
            View row = getLayoutInflater().inflate(R.layout.item_document_row, container, false);
            ((TextView) row.findViewById(R.id.tv_name)).setText(d.name);

            ImageView icon = row.findViewById(R.id.iv_status);
            icon.setImageResource(d.iconRes);
            ImageViewCompat.setImageTintList(icon,
                    ColorStateList.valueOf(ContextCompat.getColor(this, d.iconColorRes)));
            BadgeStyler.apply(row.findViewById(R.id.tv_status), d.statusLabel, d.statusVariant);

            MaterialButton action = row.findViewById(R.id.btn_action);
            action.setText(d.actionLabel);
            final int index = i;
            action.setOnClickListener(v -> {
                if (d.action == DocumentItem.ACTION_VIEW) {
                    Ui.snack(this, getString(R.string.snack_opening, d.name));
                } else {
                    Intent intent = new Intent(this, DocumentDetailsActivity.class);
                    intent.putExtra(DocumentDetailsActivity.EXTRA_INDEX, index);
                    startActivity(intent);
                }
            });
            container.addView(row);
        }
    }
}
