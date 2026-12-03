package com.example.mobdevdashboard;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.text.HtmlCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;

import com.example.mobdevdashboard.data.HolidayApi;
import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.ApplicationItem;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.LogoStyler;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Details for one opportunity. The bottom button follows the application's stage:
 * Start, then Submit once every checklist document is ticked Ready, then a disabled Submitted state.
 */
public class OpportunityDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "opportunity_id";
    /** Holidays listed in the card; the rest are summarized as "+ N more". */
    private static final int MAX_HOLIDAYS = 5;

    private Opportunity opportunity;
    private ImageButton bookmarkTop, bookmarkBottom;
    private TextView stageBadge, checklistHint;
    private MaterialButton actionButton;
    private NestedScrollView scroll;
    private LinearLayout documents;
    private final List<View> checklistRows = new ArrayList<>();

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
        stageBadge = findViewById(R.id.tv_saved_badge);
        checklistHint = findViewById(R.id.tv_checklist_hint);
        actionButton = findViewById(R.id.btn_start);
        scroll = findViewById(R.id.scroll);
        documents = findViewById(R.id.ll_documents);

        bindContent();
        findViewById(R.id.btn_holidays_retry).setOnClickListener(v -> loadHolidays());
        View site = findViewById(R.id.btn_details_site);
        site.setVisibility(opportunity.detailsUrl != null ? View.VISIBLE : View.GONE);
        site.setOnClickListener(v -> openLink(opportunity.detailsUrl));
        TextView period = findViewById(R.id.tv_period);
        period.setVisibility(opportunity.applicationPeriod != null ? View.VISIBLE : View.GONE);
        if (opportunity.applicationPeriod != null) {
            period.setText(HtmlCompat.fromHtml(getString(R.string.label_application_period,
                    TextUtils.htmlEncode(opportunity.applicationPeriod)), HtmlCompat.FROM_HTML_MODE_LEGACY));
        }
        loadHolidays();

        View.OnClickListener toggle = v -> {
            boolean saved = SampleData.toggleSaved(opportunity.id);
            bindState();
            Ui.snackSaved(this, opportunity.id, saved);
        };
        bookmarkTop.setOnClickListener(toggle);
        bookmarkBottom.setOnClickListener(toggle);

        actionButton.setOnClickListener(v -> {
            if (SampleData.stageOf(opportunity.id) == -1) {
                List<Opportunity> conflicts = SampleData.conflictsFor(opportunity.id);
                if (conflicts.isEmpty()) {
                    start();
                } else {
                    // Applying to both is allowed; only holding both awards isn't.
                    new MaterialAlertDialogBuilder(this)
                            .setTitle(R.string.conflict_dialog_title)
                            .setMessage(getString(R.string.conflict_dialog_body, titles(conflicts)))
                            .setNegativeButton(R.string.action_cancel, null)
                            .setPositiveButton(R.string.action_start_anyway, (d, w) -> start())
                            .show();
                }
                return;
            } else if (SampleData.submitApplication(opportunity.id)) {
                Ui.snack(this, getString(R.string.snack_submitted));
            } else {
                int needed = opportunity.documentNames.length - opportunity.documentsReadyCount();
                Ui.snack(this, getResources().getQuantityString(
                        R.plurals.snack_docs_needed, needed, needed));
                scroll.smoothScrollTo(0, documents.getTop() - Ui.dp(this, 16));
            }
            bindState();
        });
    }

    // ---------------------------------------------------------------- Lab 6: holidays API

    /**
     * Fills the "Holidays before the deadline" card from the Nager.Date API.
     * The full integration (endpoint, key, threading, parsing, errors) is documented
     * at the top of {@link HolidayApi}; this method only shows the loading, result and
     * error states.
     */
    private void loadHolidays() {
        TextView summary = findViewById(R.id.tv_holidays_summary);
        View progress = findViewById(R.id.pb_holidays);
        View retry = findViewById(R.id.btn_holidays_retry);
        LinearLayout rows = findViewById(R.id.ll_holidays);

        rows.removeAllViews();
        retry.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
        summary.setText(R.string.holidays_loading);

        HolidayApi.fetch(new HolidayApi.Callback() {
            /** Success: keep holidays up to the deadline and list the first few. */
            @Override
            public void onSuccess(List<HolidayApi.Holiday> all) {
                if (isFinishing() || isDestroyed()) return; // the student already left
                progress.setVisibility(View.GONE);
                boolean open = HolidayApi.deadlineBound(opportunity.dueDate) == null;
                List<HolidayApi.Holiday> holidays = HolidayApi.beforeDeadline(all, opportunity.dueDate);
                ((TextView) findViewById(R.id.tv_holidays_title))
                        .setText(open ? R.string.holidays_title_open : R.string.holidays_title);
                if (holidays.isEmpty()) {
                    summary.setText(R.string.holidays_empty);
                    return;
                }
                summary.setText(open ? getString(R.string.holidays_summary_open)
                        : getResources().getQuantityString(R.plurals.holidays_summary,
                        holidays.size(), holidays.size(), opportunity.dueDate));
                int shown = Math.min(MAX_HOLIDAYS, holidays.size());
                for (int i = 0; i < shown; i++) addBullet(rows, holidayRow(holidays.get(i)));
                if (!open && holidays.size() > shown) {
                    addBullet(rows, getString(R.string.holidays_more, holidays.size() - shown));
                }
            }

            /** Failure (no connection, bad response, bad JSON): message, Retry and a Toast. */
            @Override
            public void onError(String reason) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.GONE);
                summary.setText(R.string.holidays_error);
                retry.setVisibility(View.VISIBLE);
                Toast.makeText(OpportunityDetailsActivity.this, R.string.toast_holidays_failed,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** "Thu, Mar 25 · Maundy Thursday (Huwebes Santo)". */
    private String holidayRow(HolidayApi.Holiday h) {
        String day = h.date;
        try {
            day = new SimpleDateFormat("EEE, MMM d", Locale.US)
                    .format(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(h.date));
        } catch (ParseException ignored) {
            // keep the ISO date if the API ever sends another format
        }
        boolean showLocal = !h.localName.isEmpty() && !h.localName.equals(h.name);
        return getString(R.string.holiday_row, day,
                showLocal ? h.name + " (" + h.localName + ")" : h.name);
    }

    private void start() {
        if (opportunity.registerUrl != null) openLink(opportunity.registerUrl);
        SampleData.startApplication(opportunity.id);
        Ui.snack(this, getString(R.string.snack_started));
        bindState();
    }

    /** Opens a provider page in the browser (explicit ACTION_VIEW Intent). */
    private void openLink(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Ui.snack(this, getString(R.string.error_no_browser));
        }
    }

    private static String titles(List<Opportunity> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(i == list.size() - 1 ? " and " : ", ");
            sb.append(list.get(i).title);
        }
        return sb.toString();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (opportunity != null) bindState();
    }

    private void bindContent() {
        Opportunity o = opportunity;
        LogoStyler.apply(findViewById(R.id.logo), o.initials, o.logoColor);
        setText(R.id.tv_title, o.title);
        setText(R.id.tv_provider, getString(R.string.provided_by, o.providerFull));
        setText(R.id.tv_type, o.type);

        setText(R.id.tv_metric_amount_label, o.metricLabel);
        setText(R.id.tv_metric_amount, o.metricValue);
        // An expected window ("Feb 2027") has no day, so dueYear() is empty.
        setText(R.id.tv_metric_deadline_label, o.dueYear().isEmpty()
                ? getString(R.string.metric_next_deadline)
                : getString(R.string.metric_deadline, o.dueYear()));
        setText(R.id.tv_metric_deadline, o.dueDay());
        setText(R.id.tv_metric_match, getString(R.string.percent_value, o.match));

        bindEligibility(o);
        setText(R.id.tv_about, o.about);
        findViewById(R.id.block_essay).setVisibility(o.essayPrompt == null ? View.GONE : View.VISIBLE);
        setText(R.id.tv_essay, o.essayPrompt);

        LinearLayout requirements = findViewById(R.id.ll_requirements);
        for (String text : o.requirements) addBullet(requirements, text);

        LinearLayout benefits = findViewById(R.id.ll_benefits);
        for (String text : o.benefits) addBullet(benefits, text);

        for (int i = 0; i < o.documentNames.length; i++) {
            View row = getLayoutInflater().inflate(R.layout.item_checklist_row, documents, false);
            ((TextView) row.findViewById(R.id.tv_text)).setText(o.documentNames[i]);
            final int index = i;
            row.setOnClickListener(v -> {
                SampleData.setDocumentReady(o.id, index, !o.documentReady[index]);
                styleChecklistRow(row, o.documentReady[index]);
            });
            checklistRows.add(row);
            documents.addView(row);
        }

        LinearLayout steps = findViewById(R.id.ll_steps);
        for (int i = 0; i < o.steps.length; i++) {
            View row = getLayoutInflater().inflate(R.layout.item_step, steps, false);
            ((TextView) row.findViewById(R.id.tv_number)).setText(String.valueOf(i + 1));
            ((TextView) row.findViewById(R.id.tv_text)).setText(o.steps[i]);
            steps.addView(row);
        }
    }

    /** Teal when eligible, amber when it depends on details not in the profile, gray when ruled out. */
    private void bindEligibility(Opportunity o) {
        int tint, color, icon, title;
        if (o.eligibility == Opportunity.ELIGIBLE) {
            tint = R.color.accent_tint;
            color = R.color.accent_text;
            icon = R.drawable.ic_circle_check;
            title = R.string.eligible_title;
        } else if (o.eligibility == Opportunity.CHECK) {
            tint = R.color.warning_tint;
            color = R.color.warning_text;
            icon = R.drawable.ic_circle_alert;
            title = R.string.eligible_check_title;
        } else {
            tint = R.color.disabled_bg;
            color = R.color.text_secondary;
            icon = R.drawable.ic_circle_minus;
            title = R.string.not_eligible_title;
        }
        findViewById(R.id.ll_eligibility).setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, tint)));
        ImageView iconView = findViewById(R.id.iv_eligibility);
        iconView.setImageResource(icon);
        ImageViewCompat.setImageTintList(iconView,
                ColorStateList.valueOf(ContextCompat.getColor(this, color)));
        TextView titleView = findViewById(R.id.tv_eligibility_title);
        titleView.setText(title);
        titleView.setTextColor(ContextCompat.getColor(this, color));
        setText(R.id.tv_eligibility_body, o.eligibilityNote);
    }

    /**
     * Navy rule block for programs with a stacking rule; red when a started application
     * conflicts (which can also happen for a rule-free program, e.g. SM vs Metrobank).
     */
    private void bindExclusivity() {
        Opportunity o = opportunity;
        List<Opportunity> conflicts = SampleData.conflictsFor(o.id);
        View block = findViewById(R.id.ll_exclusive);
        if (o.exclusivity == Opportunity.EXCL_NONE && conflicts.isEmpty()) {
            block.setVisibility(View.GONE);
            return;
        }
        block.setVisibility(View.VISIBLE);
        boolean conflict = !conflicts.isEmpty();
        int tint = conflict ? R.color.danger_tint : R.color.primary_tint;
        int color = conflict ? R.color.danger_text : R.color.primary_text;
        block.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, tint)));
        ImageViewCompat.setImageTintList(findViewById(R.id.iv_exclusive),
                ColorStateList.valueOf(ContextCompat.getColor(this, color)));
        TextView title = findViewById(R.id.tv_exclusive_title);
        title.setText(conflict ? R.string.conflict_title : R.string.exclusive_title);
        title.setTextColor(ContextCompat.getColor(this, color));

        String rule = ruleNote(o.exclusivity);
        String body = conflict ? getString(R.string.conflict_also_applying, titles(conflicts)) : rule;
        if (conflict && rule != null) body = rule + " " + body;
        setText(R.id.tv_exclusive_body, body);
    }

    private String ruleNote(int exclusivity) {
        switch (exclusivity) {
            case Opportunity.EXCL_GOV:
                return getString(R.string.exclusive_gov);
            case Opportunity.EXCL_ANY:
                return getString(R.string.exclusive_any);
            case Opportunity.EXCL_FULL:
                return getString(R.string.exclusive_full);
            default:
                return null;
        }
    }

    private void addBullet(LinearLayout parent, String text) {
        View row = getLayoutInflater().inflate(R.layout.item_bullet, parent, false);
        ((TextView) row.findViewById(R.id.tv_text)).setText(text);
        parent.addView(row);
    }

    private void styleChecklistRow(View row, boolean ready) {
        ImageView icon = row.findViewById(R.id.iv_icon);
        icon.setImageResource(ready ? R.drawable.ic_circle_check : R.drawable.ic_circle);
        ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(ContextCompat.getColor(this,
                ready ? R.color.accent_text : R.color.text_muted)));
        TextView status = row.findViewById(R.id.tv_status);
        status.setText(ready ? R.string.status_ready : R.string.status_needed);
        status.setTextColor(ContextCompat.getColor(this,
                ready ? R.color.accent_text : R.color.warning_text));
    }

    /** Bookmark, stage badge, bottom button and checklist, all from the shared sample data. */
    private void bindState() {
        int stage = SampleData.stageOf(opportunity.id);
        boolean tracked = SampleData.isSaved(opportunity.id);

        int icon = tracked ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark;
        ColorStateList tint = ColorStateList.valueOf(ContextCompat.getColor(this,
                tracked ? R.color.primary_text : R.color.text_primary));
        String description = getString(tracked ? R.string.cd_bookmark_remove : R.string.cd_bookmark);
        for (ImageButton button : new ImageButton[]{bookmarkTop, bookmarkBottom}) {
            button.setImageResource(icon);
            ImageViewCompat.setImageTintList(button, tint);
            button.setContentDescription(description);
        }

        stageBadge.setVisibility(tracked ? View.VISIBLE : View.GONE);
        boolean inProgress = stage == ApplicationItem.TAB_IN_PROGRESS;
        boolean submitted = stage == ApplicationItem.TAB_SUBMITTED;
        stageBadge.setText(inProgress ? R.string.tab_in_progress
                : submitted ? R.string.tab_submitted : R.string.tab_saved);

        actionButton.setText(inProgress ? R.string.action_submit_application
                : submitted ? R.string.action_application_submitted
                : R.string.action_apply);
        actionButton.setEnabled(!submitted);

        bindExclusivity();

        // Documents can be ticked only while the application is In Progress.
        checklistHint.setVisibility(inProgress ? View.VISIBLE : View.GONE);
        for (int i = 0; i < checklistRows.size(); i++) {
            View row = checklistRows.get(i);
            row.setClickable(inProgress);
            row.setFocusable(inProgress);
            styleChecklistRow(row, opportunity.documentReady[i]);
        }
    }

    private void setText(int id, CharSequence text) {
        ((TextView) findViewById(id)).setText(text);
    }
}
