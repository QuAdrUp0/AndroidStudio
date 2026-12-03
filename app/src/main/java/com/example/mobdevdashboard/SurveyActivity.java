package com.example.mobdevdashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.AccessibilityDelegateCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;

import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.util.Ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Background survey: which priority groups the student belongs to. Shown once after Log in
 * (skippable) and reachable later from Settings and Profile. Answers re-score some programs.
 */
public class SurveyActivity extends AppCompatActivity {

    /** True when opened straight after Log in: no back arrow, Skip is offered, and it ends on Home. */
    public static final String EXTRA_FIRST_RUN = "first_run";

    private boolean firstRun;
    /** One card per group in SampleData.BG_* order, then the "None of these" card last. */
    private final List<View> cards = new ArrayList<>();
    private View continueButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_survey);
        firstRun = getIntent().getBooleanExtra(EXTRA_FIRST_RUN, false);
        continueButton = findViewById(R.id.btn_continue);
        continueButton.setOnClickListener(v -> save());

        if (firstRun) {
            findViewById(R.id.header).setVisibility(View.GONE);
            findViewById(R.id.btn_skip).setOnClickListener(v -> goHome());
            View content = findViewById(R.id.survey_content);
            content.setPadding(content.getPaddingStart(), Ui.dp(this, 24),
                    content.getPaddingEnd(), content.getPaddingBottom());
        } else {
            Ui.setupHeader(this, R.string.row_background);
            findViewById(R.id.tv_survey_title).setVisibility(View.GONE);
            findViewById(R.id.btn_skip).setVisibility(View.GONE);
        }

        LinearLayout options = findViewById(R.id.ll_options);
        String[] titles = getResources().getStringArray(R.array.bg_titles);
        String[] descriptions = getResources().getStringArray(R.array.bg_descriptions);
        for (int i = 0; i < SampleData.BG_COUNT; i++) {
            addCard(options, titles[i], descriptions[i], SampleData.background[i]);
        }
        boolean answeredNone = SampleData.surveyAnswered && selectedCount() == 0;
        addCard(options, getString(R.string.bg_none_title),
                getString(R.string.bg_none_description), answeredNone);
        updateContinue();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // First run: Back is the same as Skip. From Settings: leave without saving.
                if (firstRun) goHome();
                else finish();
            }
        });
    }

    private void addCard(LinearLayout parent, String title, String description, boolean checked) {
        View card = getLayoutInflater().inflate(R.layout.item_check_card, parent, false);
        ((TextView) card.findViewById(R.id.tv_title)).setText(title);
        ((TextView) card.findViewById(R.id.tv_description)).setText(description);
        setChecked(card, checked);
        card.setOnClickListener(v -> toggle(cards.indexOf(card)));
        // Announce the card as a checkbox, since the inner CheckBox is hidden from TalkBack.
        ViewCompat.setAccessibilityDelegate(card, new AccessibilityDelegateCompat() {
            @Override
            public void onInitializeAccessibilityNodeInfo(@NonNull View host,
                                                          @NonNull AccessibilityNodeInfoCompat info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(CheckBox.class.getName());
                info.setCheckable(true);
                info.setChecked(isChecked(host));
            }
        });
        cards.add(card);
        parent.addView(card);
    }

    /** "None of these" and the groups exclude each other. */
    private void toggle(int index) {
        boolean checked = !isChecked(cards.get(index));
        setChecked(cards.get(index), checked);
        if (checked) {
            int none = SampleData.BG_COUNT;
            if (index == none) {
                for (int i = 0; i < none; i++) setChecked(cards.get(i), false);
            } else {
                setChecked(cards.get(none), false);
            }
        }
        updateContinue();
    }

    private void updateContinue() {
        boolean any = false;
        for (View card : cards) any |= isChecked(card);
        continueButton.setEnabled(any);
    }

    private void save() {
        boolean[] answers = new boolean[SampleData.BG_COUNT];
        for (int i = 0; i < answers.length; i++) answers[i] = isChecked(cards.get(i));
        SampleData.setBackground(answers);
        if (firstRun) {
            goHome();
        } else {
            Ui.snackThenFinish(this, getString(R.string.snack_background_saved));
        }
    }

    /** First run continues to the course survey when the course isn't known yet. */
    private void goHome() {
        startActivity(SampleData.courseKnown()
                ? new Intent(this, MainActivity.class)
                : new Intent(this, CourseActivity.class).putExtra(CourseActivity.EXTRA_FIRST_RUN, true));
        finish();
    }

    private int selectedCount() {
        int count = 0;
        for (boolean b : SampleData.background) if (b) count++;
        return count;
    }

    private static boolean isChecked(View card) {
        return ((CheckBox) card.findViewById(R.id.check)).isChecked();
    }

    private static void setChecked(View card, boolean checked) {
        ((CheckBox) card.findViewById(R.id.check)).setChecked(checked);
        card.setSelected(checked);
    }
}
