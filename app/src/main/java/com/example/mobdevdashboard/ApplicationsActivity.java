package com.example.mobdevdashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobdevdashboard.adapter.ApplicationAdapter;
import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.ApplicationItem;
import com.example.mobdevdashboard.util.BadgeStyler;
import com.example.mobdevdashboard.util.BottomNavHelper;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

/** My Applications: Saved, In Progress, Submitted and Awarded tabs plus an empty state. */
public class ApplicationsActivity extends AppCompatActivity {

    /** Optional tab to show, one of the ApplicationItem.TAB_* values. */
    public static final String EXTRA_TAB = "tab";

    private static final int[] EMPTY_TITLES = {
            R.string.empty_saved_title, R.string.empty_in_progress_title,
            R.string.empty_submitted_title, R.string.empty_awarded_title
    };
    private static final int[] EMPTY_MESSAGES = {
            R.string.empty_saved_message, R.string.empty_in_progress_message,
            R.string.empty_submitted_message, R.string.empty_awarded_message
    };
    private static final int[] EMPTY_SUBTITLES = {
            R.string.subtitle_saved_empty, R.string.subtitle_in_progress_empty,
            R.string.subtitle_submitted_empty, R.string.subtitle_awarded_empty
    };
    private static final int[] EMPTY_ICONS = {
            R.drawable.ic_bookmark, R.drawable.ic_file_text, R.drawable.ic_upload, R.drawable.ic_award
    };

    private TabLayout tabs;
    private TextView subtitle, emptyTitle, emptyMessage;
    private ImageView emptyIcon;
    private View emptyState;
    private RecyclerView list;
    private ApplicationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_applications);
        BottomNavHelper.setup(this, BottomNavHelper.APPLICATIONS);

        tabs = findViewById(R.id.tabs);
        subtitle = findViewById(R.id.tv_subtitle);
        emptyState = findViewById(R.id.empty_state);
        emptyTitle = findViewById(R.id.tv_empty_title);
        emptyMessage = findViewById(R.id.tv_empty_message);
        emptyIcon = findViewById(R.id.iv_empty_icon);
        list = findViewById(R.id.rv_applications);

        adapter = new ApplicationAdapter(item -> Ui.openDetails(this, item.opportunityId));
        list.setAdapter(adapter);

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                refresh();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                list.smoothScrollToPosition(0);
            }
        });

        findViewById(R.id.btn_browse).setOnClickListener(v -> BottomNavHelper.goHome(this));

        // System back returns to the dashboard.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                BottomNavHelper.goHome(ApplicationsActivity.this);
            }
        });
        selectTab(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        selectTab(intent);
    }

    private void selectTab(Intent intent) {
        int tab = intent.getIntExtra(EXTRA_TAB, -1);
        if (tab >= 0) tabs.selectTab(tabs.getTabAt(tab));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        int tab = Math.max(0, tabs.getSelectedTabPosition());
        List<ApplicationItem> items = SampleData.getApplications(tab);
        adapter.setItems(items);

        boolean empty = items.isEmpty();
        list.setVisibility(empty ? View.GONE : View.VISIBLE);
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) {
            emptyIcon.setImageResource(EMPTY_ICONS[tab]);
            emptyTitle.setText(EMPTY_TITLES[tab]);
            emptyMessage.setText(EMPTY_MESSAGES[tab]);
            subtitle.setText(EMPTY_SUBTITLES[tab]);
            return;
        }

        int count = items.size();
        switch (tab) {
            case ApplicationItem.TAB_SAVED:
                subtitle.setText(getResources().getQuantityString(R.plurals.subtitle_saved, count, count));
                break;
            case ApplicationItem.TAB_IN_PROGRESS:
                subtitle.setText(getResources().getQuantityString(R.plurals.subtitle_in_progress, count, count));
                break;
            case ApplicationItem.TAB_SUBMITTED:
                subtitle.setText(getResources().getQuantityString(R.plurals.subtitle_submitted, count, count));
                break;
            default:
                int awarded = 0;
                for (ApplicationItem item : items) {
                    if (item.statusVariant == BadgeStyler.POSITIVE) awarded++;
                }
                subtitle.setText(getString(R.string.subtitle_awarded, awarded, count - awarded));
                break;
        }
    }
}
