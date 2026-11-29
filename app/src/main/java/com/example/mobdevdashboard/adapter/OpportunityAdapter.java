package com.example.mobdevdashboard.adapter;

import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobdevdashboard.R;
import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.BadgeStyler;
import com.example.mobdevdashboard.util.LogoStyler;

import java.util.ArrayList;
import java.util.List;

/** Vertical list of scholarship cards (item_scholarship_card.xml). */
public class OpportunityAdapter extends RecyclerView.Adapter<OpportunityAdapter.Holder> {

    public interface Listener {
        void onOpen(Opportunity opportunity);

        void onBookmarkToggled(Opportunity opportunity, boolean saved);
    }

    /** Material 3 emphasized-decelerate easing. */
    private static final Interpolator EMPHASIZED_DECELERATE = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    private final List<Opportunity> items = new ArrayList<>();
    private final Listener listener;

    public OpportunityAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Opportunity> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scholarship_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Opportunity o = items.get(position);
        LogoStyler.apply(h.logo, o.initials, o.logoColor);
        h.title.setText(o.title);
        h.provider.setText(o.provider);
        h.amount.setText(o.amount);
        BadgeStyler.applyMatch(h.match, o);
        boolean exclusive = o.exclusivity != Opportunity.EXCL_NONE;
        h.exclusive.setVisibility(exclusive ? View.VISIBLE : View.GONE);
        if (exclusive) {
            BadgeStyler.apply(h.exclusive, h.itemView.getContext().getString(R.string.badge_exclusive),
                    BadgeStyler.TYPE);
        }
        BadgeStyler.apply(h.deadline, o.deadlineLabel, o.deadlineVariant, true);
        bindBookmark(h.bookmark, SampleData.isSaved(o.id));

        h.itemView.setOnClickListener(v -> listener.onOpen(o));
        h.apply.setOnClickListener(v -> listener.onOpen(o));
        h.bookmark.setOnClickListener(v -> {
            boolean saved = SampleData.toggleSaved(o.id);
            bindBookmark(h.bookmark, saved);
            if (saved) pop(h.bookmark);
            listener.onBookmarkToggled(o, saved);
        });
    }

    /** A save lands with a small scale-up and a confirm tick; removing stays quiet. */
    private static void pop(View v) {
        v.setScaleX(0.8f);
        v.setScaleY(0.8f);
        v.animate().scaleX(1f).scaleY(1f).setDuration(200).setInterpolator(EMPHASIZED_DECELERATE).start();
        v.performHapticFeedback(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY);
    }

    private void bindBookmark(ImageButton button, boolean saved) {
        button.setImageResource(saved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
        button.setContentDescription(button.getContext().getString(
                saved ? R.string.cd_bookmark_remove : R.string.cd_bookmark));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView logo, title, provider, amount, match, deadline, exclusive;
        final ImageButton bookmark;
        final View apply;

        Holder(View v) {
            super(v);
            logo = v.findViewById(R.id.logo);
            title = v.findViewById(R.id.tv_title);
            provider = v.findViewById(R.id.tv_provider);
            amount = v.findViewById(R.id.tv_amount);
            match = v.findViewById(R.id.tv_match);
            deadline = v.findViewById(R.id.tv_deadline);
            exclusive = v.findViewById(R.id.tv_exclusive);
            bookmark = v.findViewById(R.id.btn_bookmark);
            apply = v.findViewById(R.id.btn_apply);
        }
    }
}
