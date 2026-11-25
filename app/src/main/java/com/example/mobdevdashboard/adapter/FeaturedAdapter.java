package com.example.mobdevdashboard.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobdevdashboard.R;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.BadgeStyler;

import java.util.List;

/** Horizontal "Closing soon" carousel (item_featured_card.xml). */
public class FeaturedAdapter extends RecyclerView.Adapter<FeaturedAdapter.Holder> {

    public interface Listener {
        void onOpen(Opportunity opportunity);
    }

    private final List<Opportunity> items;
    private final Listener listener;

    public FeaturedAdapter(List<Opportunity> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_featured_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Opportunity o = items.get(position);
        BadgeStyler.apply(h.deadline, o.deadlineLabel, o.deadlineVariant, true);
        h.title.setText(o.title);
        h.provider.setText(o.provider);
        h.amount.setText(o.amount);
        BadgeStyler.apply(h.match,
                h.itemView.getContext().getString(R.string.match_badge, o.match), BadgeStyler.MATCH);
        h.itemView.setOnClickListener(v -> listener.onOpen(o));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView deadline, title, provider, amount, match;

        Holder(View v) {
            super(v);
            deadline = v.findViewById(R.id.tv_deadline);
            title = v.findViewById(R.id.tv_title);
            provider = v.findViewById(R.id.tv_provider);
            amount = v.findViewById(R.id.tv_amount);
            match = v.findViewById(R.id.tv_match);
        }
    }
}
