package com.example.mobdevdashboard;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.util.Ui;

/** Placeholder terms of service (sample text only). */
public class TermsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_terms);
        Ui.setupHeader(this, R.string.title_terms);
        addSections(this, R.array.terms_titles, R.array.terms_bodies);
    }

    /** Fills the ll_sections container shared by the Privacy Policy and Terms layouts. */
    static void addSections(AppCompatActivity activity, int titlesRes, int bodiesRes) {
        String[] titles = activity.getResources().getStringArray(titlesRes);
        String[] bodies = activity.getResources().getStringArray(bodiesRes);
        LinearLayout container = activity.findViewById(R.id.ll_sections);
        for (int i = 0; i < titles.length; i++) {
            View section = activity.getLayoutInflater()
                    .inflate(R.layout.item_text_section, container, false);
            ((TextView) section.findViewById(R.id.tv_title)).setText(titles[i]);
            ((TextView) section.findViewById(R.id.tv_body)).setText(bodies[i]);
            container.addView(section);
        }
    }
}
