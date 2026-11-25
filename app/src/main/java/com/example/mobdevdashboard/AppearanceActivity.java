package com.example.mobdevdashboard;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.util.OptionCards;
import com.example.mobdevdashboard.util.Ui;

/** Appearance choice. Visual state only: the app always stays in the light theme. */
public class AppearanceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_appearance);
        Ui.setupHeader(this, R.string.title_appearance);

        TextView footer = findViewById(R.id.tv_footer);
        OptionCards.build(findViewById(R.id.ll_options),
                new int[]{R.drawable.ic_sun, R.drawable.ic_moon, R.drawable.ic_smartphone},
                new String[]{
                        getString(R.string.appearance_light),
                        getString(R.string.appearance_dark),
                        getString(R.string.appearance_system)},
                new String[]{
                        getString(R.string.appearance_light_desc),
                        getString(R.string.appearance_dark_desc),
                        getString(R.string.appearance_system_desc)},
                0,
                (index, title) -> footer.setText(getString(R.string.appearance_footer, title)));
    }
}
