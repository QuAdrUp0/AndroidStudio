package com.example.mobdevdashboard;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.LogoStyler;
import com.example.mobdevdashboard.util.Ui;

/** Details for one opportunity. The bookmarked state is the same screen with the saved badge shown. */
public class OpportunityDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "opportunity_id";

    private Opportunity opportunity;
    private ImageButton bookmarkTop, bookmarkBottom;
    private View savedBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_opportunity_details);
        Ui.setupBack(this);

        opportunity = SampleData.find(getIntent().getStringExtra(EXTRA_ID));
        if (opportunity == null) {
            finish();
            return;
        }

        bookmarkTop = findViewById(R.id.btn_bookmark_top);
        bookmarkBottom = findViewById(R.id.btn_bookmark_bottom);
        savedBadge = findViewById(R.id.tv_saved_badge);

        bindContent();

        View.OnClickListener toggle = v -> {
            boolean saved = SampleData.toggleSaved(opportunity.id);
            bindSaved();
            Ui.snack(this, getString(saved ? R.string.snack_saved : R.string.snack_removed));
        };
        bookmarkTop.setOnClickListener(toggle);
        bookmarkBottom.setOnClickListener(toggle);

        findViewById(R.id.btn_start).setOnClickListener(v -> {
            int result = SampleData.startApplication(opportunity.id);
            bindSaved();
            Ui.snack(this, getString(result == SampleData.START_OK
                    ? R.string.snack_started : R.string.snack_already_started));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (opportunity != null) bindSaved();
    }

    private void bindContent() {
        Opportunity o = opportunity;
        LogoStyler.apply(findViewById(R.id.logo), o.initials, o.logoColor);
        setText(R.id.tv_title, o.title);
        setText(R.id.tv_provider, getString(R.string.provided_by, o.providerFull));
        setText(R.id.tv_type, o.type);

        setText(R.id.tv_metric_amount_label, o.metricLabel);
        setText(R.id.tv_metric_amount, o.metricValue);
        setText(R.id.tv_metric_deadline_label, getString(R.string.metric_deadline, o.dueYear()));
        setText(R.id.tv_metric_deadline, o.dueDay());
        setText(R.id.tv_metric_match, getString(R.string.percent_value, o.match));

        setText(R.id.tv_about, o.about);
        setText(R.id.tv_essay, o.essayPrompt);

        LinearLayout requirements = findViewById(R.id.ll_requirements);
        for (String text : o.requirements) addBullet(requirements, text);

        LinearLayout benefits = findViewById(R.id.ll_benefits);
        for (String text : o.benefits) addBullet(benefits, text);

        LinearLayout documents = findViewById(R.id.ll_documents);
        for (int i = 0; i < o.documentNames.length; i++) {
            addChecklistRow(documents, o.documentNames[i], o.documentReady[i]);
        }

        LinearLayout steps = findViewById(R.id.ll_steps);
        for (int i = 0; i < o.steps.length; i++) {
            View row = getLayoutInflater().inflate(R.layout.item_step, steps, false);
            ((TextView) row.findViewById(R.id.tv_number)).setText(String.valueOf(i + 1));
            ((TextView) row.findViewById(R.id.tv_text)).setText(o.steps[i]);
            steps.addView(row);
        }
    }

    private void addBullet(LinearLayout parent, String text) {
        View row = getLayoutInflater().inflate(R.layout.item_bullet, parent, false);
        ((TextView) row.findViewById(R.id.tv_text)).setText(text);
        parent.addView(row);
    }

    private void addChecklistRow(LinearLayout parent, String name, boolean ready) {
        View row = getLayoutInflater().inflate(R.layout.item_checklist_row, parent, false);
        ImageView icon = row.findViewById(R.id.iv_icon);
        icon.setImageResource(ready ? R.drawable.ic_circle_check : R.drawable.ic_circle);
        ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(ContextCompat.getColor(this,
                ready ? R.color.accent_strong : R.color.text_muted)));
        ((TextView) row.findViewById(R.id.tv_text)).setText(name);
        TextView status = row.findViewById(R.id.tv_status);
        status.setText(ready ? R.string.status_ready : R.string.status_needed);
        status.setTextColor(ContextCompat.getColor(this,
                ready ? R.color.accent_strong : R.color.warning_text));
        parent.addView(row);
    }

    private void bindSaved() {
        boolean saved = SampleData.isSaved(opportunity.id);
        int icon = saved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark;
        ColorStateList tint = ColorStateList.valueOf(ContextCompat.getColor(this,
                saved ? R.color.primary : R.color.text_primary));
        String description = getString(saved ? R.string.cd_bookmark_remove : R.string.cd_bookmark);
        for (ImageButton button : new ImageButton[]{bookmarkTop, bookmarkBottom}) {
            button.setImageResource(icon);
            ImageViewCompat.setImageTintList(button, tint);
            button.setContentDescription(description);
        }
        savedBadge.setVisibility(saved ? View.VISIBLE : View.GONE);
    }

    private void setText(int id, CharSequence text) {
        ((TextView) findViewById(id)).setText(text);
    }
}
