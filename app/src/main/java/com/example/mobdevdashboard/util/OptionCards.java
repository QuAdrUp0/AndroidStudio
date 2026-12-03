package com.example.mobdevdashboard.util;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import com.example.mobdevdashboard.R;

import java.util.ArrayList;
import java.util.List;

/** Builds the single-choice option cards used by the Appearance and Language screens. */
public final class OptionCards {

    public interface OnSelected {
        void onSelected(int index, String title);
    }

    private OptionCards() {
    }

    /** iconRes may contain 0 for options without an icon; selectedIndex may be -1 for none. */
    public static void build(LinearLayout container, int[] iconRes, String[] titles,
                             String[] descriptions, int selectedIndex, OnSelected listener) {
        LayoutInflater inflater = LayoutInflater.from(container.getContext());
        List<View> cards = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            View card = inflater.inflate(R.layout.item_option_card, container, false);
            // Every card reuses the id "radio"; restoring saved state would check the wrong one.
            card.findViewById(R.id.radio).setSaveEnabled(false);
            ImageView icon = card.findViewById(R.id.iv_icon);
            if (iconRes[i] == 0) {
                icon.setVisibility(View.GONE);
            } else {
                icon.setImageResource(iconRes[i]);
            }
            ((TextView) card.findViewById(R.id.tv_title)).setText(titles[i]);
            ((TextView) card.findViewById(R.id.tv_description)).setText(descriptions[i]);
            final int index = i;
            card.setOnClickListener(v -> {
                select(cards, index);
                listener.onSelected(index, titles[index]);
            });
            cards.add(card);
            container.addView(card);
        }
        select(cards, selectedIndex);
        // -1 means nothing is chosen yet (the course survey's first run).
        if (selectedIndex >= 0) listener.onSelected(selectedIndex, titles[selectedIndex]);
    }

    private static void select(List<View> cards, int selected) {
        for (int i = 0; i < cards.size(); i++) {
            View card = cards.get(i);
            card.setSelected(i == selected);
            ((RadioButton) card.findViewById(R.id.radio)).setChecked(i == selected);
        }
    }
}
