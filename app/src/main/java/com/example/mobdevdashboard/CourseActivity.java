package com.example.mobdevdashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.util.OptionCards;
import com.example.mobdevdashboard.util.Ui;

/**
 * Course survey: the student's course group. Shown after the background survey on first login
 * (skippable) and reachable later from Settings and Profile. Re-scores course-only programs.
 * Reuses the background survey's layout, with single-choice cards instead of checkboxes.
 */
public class CourseActivity extends AppCompatActivity {

    public static final String EXTRA_FIRST_RUN = "first_run";

    private boolean firstRun;
    private int choice = SampleData.course;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_survey);
        firstRun = getIntent().getBooleanExtra(EXTRA_FIRST_RUN, false);

        ((TextView) findViewById(R.id.tv_survey_title)).setText(R.string.course_title);
        ((TextView) findViewById(R.id.tv_survey_body)).setText(R.string.course_body);
        ((TextView) findViewById(R.id.tv_survey_hint)).setText(R.string.course_hint);

        View continueButton = findViewById(R.id.btn_continue);
        continueButton.setOnClickListener(v -> save());
        continueButton.setEnabled(choice >= 0);

        if (firstRun) {
            findViewById(R.id.header).setVisibility(View.GONE);
            findViewById(R.id.btn_skip).setOnClickListener(v -> goHome());
            View content = findViewById(R.id.survey_content);
            content.setPadding(content.getPaddingStart(), Ui.dp(this, 24),
                    content.getPaddingEnd(), content.getPaddingBottom());
        } else {
            Ui.setupHeader(this, R.string.row_course);
            findViewById(R.id.tv_survey_title).setVisibility(View.GONE);
            findViewById(R.id.btn_skip).setVisibility(View.GONE);
        }

        String[] titles = getResources().getStringArray(R.array.course_titles);
        OptionCards.build(findViewById(R.id.ll_options), new int[titles.length], titles,
                getResources().getStringArray(R.array.course_descriptions), choice,
                (index, title) -> {
                    choice = index;
                    continueButton.setEnabled(true);
                });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // First run: Back is the same as Skip. From Settings: leave without saving.
                if (firstRun) goHome();
                else finish();
            }
        });
    }

    private void save() {
        SampleData.setCourse(choice);
        if (firstRun) {
            goHome();
        } else {
            Ui.snackThenFinish(this, getString(R.string.snack_course_saved));
        }
    }

    private void goHome() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
