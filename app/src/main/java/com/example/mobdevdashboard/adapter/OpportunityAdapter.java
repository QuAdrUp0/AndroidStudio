package com.example.mobdevdashboard.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
        Context context = h.itemView.getContext();
        LogoStyler.apply(h.logo, o.initials, o.logoColor);
        h.title.setText(o.title);
        h.provider.setText(o.provider);
        h.amount.setText(o.amount);
        BadgeStyler.apply(h.match, context.getString(R.string.match_badge, o.match), BadgeStyler.MATCH);
        BadgeStyler.apply(h.deadline, o.deadlineLabel, o.deadlineVariant, true);
        bindBookmark(h.bookmark, SampleData.isSaved(o.id));

        h.itemView.setOnClickListener(v -> listener.onOpen(o));
        h.apply.setOnClickListener(v -> listener.onOpen(o));
        h.bookmark.setOnClickListener(v -> {
            boolean saved = SampleData.toggleSaved(o.id);
            bindBookmark(h.bookmark, saved);
            listener.onBookmarkToggled(o, saved);
        });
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
        final TextView logo, title, provider, amount, match, deadline;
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
            bookmark = v.findViewById(R.id.btn_bookmark);
            apply = v.findViewById(R.id.btn_apply);
        }
    }
}
