package com.example.mobdevdashboard;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.util.OptionCards;
import com.example.mobdevdashboard.util.Ui;

/** Language choice. Visual state only. */
public class LanguageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_language);
        Ui.setupHeader(this, R.string.title_language);

        TextView footer = findViewById(R.id.tv_footer);
        OptionCards.build(findViewById(R.id.ll_options),
                new int[]{0, 0},
                new String[]{
                        getString(R.string.language_english),
                        getString(R.string.language_filipino)},
                new String[]{
                        getString(R.string.language_english_desc),
                        getString(R.string.language_filipino_desc)},
                0,
                (index, title) -> footer.setText(getString(R.string.language_footer, title)));
    }
}
