package com.example.mobdevdashboard;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.util.Ui;

/** Placeholder privacy policy (sample text only). */
public class PrivacyPolicyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_privacy_policy);
        Ui.setupHeader(this, R.string.title_privacy);
        TermsActivity.addSections(this, R.array.privacy_titles, R.array.privacy_bodies);
    }
}
