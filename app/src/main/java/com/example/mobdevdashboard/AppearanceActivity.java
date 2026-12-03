package com.example.mobdevdashboard;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.mobdevdashboard.util.OptionCards;
import com.example.mobdevdashboard.util.Ui;

/** Appearance choice: Light, Dark or System default. Saved and applied app-wide. */
public class AppearanceActivity extends AppCompatActivity {

    /** Same order as the option cards. */
    static final int[] MODES = {
            AppCompatDelegate.MODE_NIGHT_NO,
            AppCompatDelegate.MODE_NIGHT_YES,
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    };
    static final int[] LABELS = {
            R.string.appearance_light, R.string.appearance_dark, R.string.appearance_system
    };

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
                indexOf(StudyFundApp.getNightMode(this)),
                (index, title) -> {
                    footer.setText(getString(R.string.appearance_footer, title));
                    StudyFundApp.setNightMode(this, MODES[index]);
                });
    }

    /** The option index for a saved mode (Light if unknown). */
    static int indexOf(int mode) {
        for (int i = 0; i < MODES.length; i++) {
            if (MODES[i] == mode) return i;
        }
        return 0;
    }
}
