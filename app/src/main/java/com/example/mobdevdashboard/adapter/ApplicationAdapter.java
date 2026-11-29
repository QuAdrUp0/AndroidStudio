package com.example.mobdevdashboard.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobdevdashboard.R;
import com.example.mobdevdashboard.model.ApplicationItem;
import com.example.mobdevdashboard.util.BadgeStyler;
import com.example.mobdevdashboard.util.LogoStyler;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

/** My Applications cards (item_application_card.xml). */
public class ApplicationAdapter extends RecyclerView.Adapter<ApplicationAdapter.Holder> {

    public interface Listener {
        void onOpen(ApplicationItem item);
    }

    private final List<ApplicationItem> items = new ArrayList<>();
    private final Listener listener;

    public ApplicationAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<ApplicationItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        ApplicationItem item = items.get(position);
        Context context = h.itemView.getContext();
        LogoStyler.apply(h.logo, item.initials, item.logoColor);
        h.title.setText(item.title);
        h.provider.setText(item.provider);
        // Documents are ticked only after Start, so a Saved card has no progress to show yet.
        boolean saved = item.tab == ApplicationItem.TAB_SAVED;
        h.docs.setText(saved ? context.getString(R.string.docs_needed, item.docsTotal)
                : context.getString(R.string.docs_ready, item.docsReady, item.docsTotal));
        h.percent.setVisibility(saved ? View.GONE : View.VISIBLE);
        h.progress.setVisibility(saved ? View.GONE : View.VISIBLE);
        h.percent.setText(context.getString(R.string.percent_value, item.percent()));
        h.progress.setProgressCompat(item.percent(), false);
        h.date.setText(item.dateLine);
        BadgeStyler.apply(h.status, item.statusLabel, item.statusVariant);
        h.itemView.setOnClickListener(v -> listener.onOpen(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView logo, title, provider, docs, percent, date, status;
        final LinearProgressIndicator progress;

        Holder(View v) {
            super(v);
            logo = v.findViewById(R.id.logo);
            title = v.findViewById(R.id.tv_title);
            provider = v.findViewById(R.id.tv_provider);
            docs = v.findViewById(R.id.tv_docs);
            percent = v.findViewById(R.id.tv_percent);
            progress = v.findViewById(R.id.progress);
            date = v.findViewById(R.id.tv_date);
            status = v.findViewById(R.id.tv_status);
        }
    }
}
