package com.example.mobdevdashboard;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobdevdashboard.util.Ui;

/** FAQ with expandable answers and a sample support contact. */
public class HelpSupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_help_support);
        Ui.setupHeader(this, R.string.title_help);

        String[] questions = getResources().getStringArray(R.array.faq_questions);
        String[] answers = getResources().getStringArray(R.array.faq_answers);
        LinearLayout container = findViewById(R.id.ll_faq);
        for (int i = 0; i < questions.length; i++) {
            View card = getLayoutInflater().inflate(R.layout.item_faq, container, false);
            ((TextView) card.findViewById(R.id.tv_question)).setText(questions[i]);
            TextView answer = card.findViewById(R.id.tv_answer);
            answer.setText(answers[i]);
            View chevron = card.findViewById(R.id.iv_chevron);
            card.setOnClickListener(v -> {
                boolean expand = answer.getVisibility() != View.VISIBLE;
                answer.setVisibility(expand ? View.VISIBLE : View.GONE);
                // Chevron points down when collapsed, up when expanded.
                chevron.animate().rotation(expand ? -90f : 90f).setDuration(150).start();
            });
            container.addView(card);
        }

        findViewById(R.id.btn_contact).setOnClickListener(v ->
                Ui.snack(this, getString(R.string.snack_contact)));
    }
}
