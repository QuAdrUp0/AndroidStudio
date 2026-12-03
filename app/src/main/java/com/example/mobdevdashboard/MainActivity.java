package com.example.mobdevdashboard;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobdevdashboard.adapter.FeaturedAdapter;
import com.example.mobdevdashboard.adapter.OpportunityAdapter;
import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.ApplicationItem;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.BottomNavHelper;
import com.example.mobdevdashboard.util.Ui;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.radiobutton.MaterialRadioButton;

import java.util.Calendar;
import java.util.List;

/** Dashboard: search, eligibility banner, closing-soon carousel, category chips and the filtered list. */
public class MainActivity extends AppCompatActivity implements OpportunityAdapter.Listener {

    /** Chip ids in the same order as SampleData.CATEGORIES. */
    private static final int[] CHIP_IDS = {
            R.id.chip_all, R.id.chip_fulbright, R.id.chip_stem,
            R.id.chip_financial, R.id.chip_merit, R.id.chip_abroad
    };

    private static final int[] NOTIFICATION_ICONS = {
            R.drawable.ic_bell, R.drawable.ic_clock
    };
    private static final int[] NOTIFICATION_MESSAGES = {
            R.string.notif_1, R.string.notif_2
    };
    private static final int[] NOTIFICATION_TIMES = {
            R.string.notif_1_time, R.string.notif_2_time
    };
    private static final boolean[] NOTIFICATION_UNREAD = {true, true};
    private static final String[] NOTIFICATION_TARGETS = {"gbf", "owwa"};

    private NestedScrollView scroll;
    private ChipGroup chipGroup;
    private TextView listTitle, bellCount, greeting;
    private TextView bannerTitle, bannerSubtitle, bannerAction;
    private ImageView bannerIcon;
    private LinearProgressIndicator bannerProgress;
    private View banner, noResults;
    private RecyclerView featured;
    private OpportunityAdapter adapter;

    private String category = SampleData.CAT_ALL;
    private String query = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_main);
        BottomNavHelper.setup(this, BottomNavHelper.HOME);

        scroll = findViewById(R.id.scroll);
        chipGroup = findViewById(R.id.chip_group);
        listTitle = findViewById(R.id.tv_list_title);
        noResults = findViewById(R.id.ll_no_results);
        bellCount = findViewById(R.id.tv_bell_count);
        greeting = findViewById(R.id.tv_greeting);
        featured = findViewById(R.id.rv_featured);
        banner = findViewById(R.id.card_banner);
        bannerIcon = findViewById(R.id.iv_banner_icon);
        bannerTitle = findViewById(R.id.tv_banner_title);
        bannerSubtitle = findViewById(R.id.tv_banner_subtitle);
        bannerAction = findViewById(R.id.tv_banner_action);
        bannerProgress = findViewById(R.id.pb_banner);


        // Filtered opportunity list
        RecyclerView list = findViewById(R.id.rv_opportunities);
        adapter = new OpportunityAdapter(this);
        list.setAdapter(adapter);

        // Category chips
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            for (int i = 0; i < CHIP_IDS.length; i++) {
                if (CHIP_IDS[i] == id) category = SampleData.CATEGORIES[i];
            }
            refreshList();
        });

        // Search
        EditText search = findViewById(R.id.et_search);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString();
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        findViewById(R.id.btn_filter).setOnClickListener(v -> showFilterSheet());
        findViewById(R.id.btn_bell).setOnClickListener(this::showNotifications);
        findViewById(R.id.btn_clear_search).setOnClickListener(v -> {
            search.setText("");
            search.clearFocus();
            WindowCompat.getInsetsController(getWindow(), search).hide(WindowInsetsCompat.Type.ime());
            chipGroup.check(R.id.chip_all);
            scrollChipIntoView(findViewById(R.id.chip_all));
        });
        findViewById(R.id.btn_see_all).setOnClickListener(v ->
                startActivity(new Intent(this, AllOpportunitiesActivity.class)));

        // Back from the dashboard exits the app.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishAffinity();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Bookmarks and survey verdicts may have changed on another screen.
        featured.setAdapter(new FeaturedAdapter(SampleData.getFeatured(), this::onOpen));
        refreshList();
        bellCount.setVisibility(SampleData.notificationsRead ? View.GONE : View.VISIBLE);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        greeting.setText(hour >= 5 && hour < 12 ? R.string.greeting_morning
                : hour >= 12 && hour < 18 ? R.string.greeting_afternoon : R.string.greeting_evening);
        bindBanner();
        String name = Ui.userName(this);
        ((TextView) findViewById(R.id.tv_user_name)).setText(name);
        ((TextView) findViewById(R.id.tv_avatar)).setText(Ui.initials(name));
    }

    /** Resume an In Progress application first, then acknowledge submissions, else show the matches. */
    private void bindBanner() {
        ApplicationItem next = SampleData.latestInProgress();
        if (next != null) {
            bannerIcon.setImageResource(R.drawable.ic_file_text);
            bannerTitle.setText(R.string.banner_resume_title);
            bannerSubtitle.setText(next.docsReady == next.docsTotal
                    ? getString(R.string.banner_resume_ready, next.title)
                    : getString(R.string.banner_resume_docs, next.title, next.docsReady, next.docsTotal));
            bannerAction.setText(R.string.banner_resume_action);
            bannerProgress.setVisibility(View.VISIBLE);
            bannerProgress.setProgressCompat(next.percent(), true);
            banner.setOnClickListener(v -> Ui.openDetails(this, next.opportunityId));
            return;
        }

        bannerIcon.setImageResource(R.drawable.ic_circle_check);
        bannerAction.setText(R.string.banner_action);
        bannerProgress.setVisibility(View.GONE);
        banner.setOnClickListener(v -> scrollToList());
        int submitted = SampleData.getApplications(ApplicationItem.TAB_SUBMITTED).size();
        if (submitted > 0) {
            int left = SampleData.unstartedCount();
            bannerTitle.setText(getResources().getQuantityString(
                    R.plurals.banner_submitted_title, submitted, submitted));
            bannerSubtitle.setText(left == 0 ? getString(R.string.banner_submitted_all)
                    : getResources().getQuantityString(R.plurals.banner_submitted_more, left, left));
        } else {
            int matches = SampleData.qualifyingCount();
            bannerTitle.setText(getResources().getQuantityString(R.plurals.banner_eligible, matches, matches));
            bannerSubtitle.setText(SampleData.courseKnown()
                    ? getString(R.string.banner_subtitle, Ui.courseSummary(this, false))
                    : getString(R.string.banner_subtitle_no_course));
        }
    }

    private void refreshList() {
        List<Opportunity> items = SampleData.filter(category, query);
        adapter.setItems(items);
        noResults.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        if (SampleData.CAT_ALL.equals(category)) {
            listTitle.setText(getString(R.string.recommended_count, items.size()));
        } else {
            Chip chip = findViewById(chipGroup.getCheckedChipId());
            CharSequence label = chip != null ? chip.getText() : category;
            listTitle.setText(getString(R.string.category_count, label, items.size()));
        }
    }

    private void scrollToList() {
        scroll.post(() -> scroll.smoothScrollTo(0, listTitle.getTop() - Ui.dp(this, 12)));
    }

    // ---------------------------------------------------------------- filter sheet

    private void showFilterSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_filter, null);
        RadioGroup group = view.findViewById(R.id.rg_categories);
        int checkedChip = chipGroup.getCheckedChipId();
        for (int chipId : CHIP_IDS) {
            Chip chip = findViewById(chipId);
            MaterialRadioButton radio = new MaterialRadioButton(this);
            radio.setId(View.generateViewId());
            radio.setText(chip.getText());
            radio.setTextAppearance(R.style.Text_LabelMedium);
            radio.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            radio.setButtonTintList(ContextCompat.getColorStateList(this, R.color.radio_tint));
            radio.setMinHeight(Ui.dp(this, 48));
            radio.setChecked(chipId == checkedChip);
            radio.setOnClickListener(v -> {
                chipGroup.check(chipId);
                scrollChipIntoView(chip);
                sheet.dismiss();
            });
            group.addView(radio, new RadioGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        sheet.setContentView(view);
        sheet.show();
    }

    private void scrollChipIntoView(Chip chip) {
        View scroller = (View) chipGroup.getParent();
        scroller.post(() -> scroller.scrollTo(Math.max(0, chip.getLeft() - Ui.dp(this, 16)), 0));
    }

    // ---------------------------------------------------------------- notifications

    private void showNotifications(View bell) {
        View panel = getLayoutInflater().inflate(R.layout.layout_notifications, null);
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int width = Math.min(Ui.dp(this, 343), screenWidth - Ui.dp(this, 32));

        PopupWindow popup = new PopupWindow(panel, width, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(ContextCompat.getDrawable(this, R.drawable.bg_card));
        popup.setElevation(Ui.dp(this, 8));
        popup.setOutsideTouchable(true);

        LinearLayout container = panel.findViewById(R.id.ll_notifications);
        bindNotifications(container, popup);

        panel.findViewById(R.id.btn_mark_read).setOnClickListener(v -> {
            SampleData.markNotificationsRead();
            bellCount.setVisibility(View.GONE);
            bindNotifications(container, popup);
        });

        popup.showAsDropDown(bell, 0, Ui.dp(this, 8), Gravity.END);
    }

    private void bindNotifications(LinearLayout container, PopupWindow popup) {
        container.removeAllViews();
        for (int i = 0; i < NOTIFICATION_MESSAGES.length; i++) {
            View item = getLayoutInflater().inflate(R.layout.item_notification, container, false);
            ((ImageView) item.findViewById(R.id.iv_icon)).setImageResource(NOTIFICATION_ICONS[i]);
            ((TextView) item.findViewById(R.id.tv_message)).setText(NOTIFICATION_MESSAGES[i]);
            ((TextView) item.findViewById(R.id.tv_time)).setText(NOTIFICATION_TIMES[i]);

            boolean unread = NOTIFICATION_UNREAD[i] && !SampleData.notificationsRead;
            if (!unread) {
                item.setBackground(null);
                item.findViewById(R.id.dot_unread).setVisibility(View.INVISIBLE);
            }
            final String target = NOTIFICATION_TARGETS[i];
            item.setOnClickListener(v -> {
                popup.dismiss();
                Ui.openDetails(this, target);
            });
            container.addView(item);
        }
    }

    // ---------------------------------------------------------------- card callbacks

    @Override
    public void onOpen(Opportunity opportunity) {
        Ui.openDetails(this, opportunity.id);
    }

    @Override
    public void onBookmarkToggled(Opportunity opportunity, boolean saved) {
        Ui.snackSaved(this, opportunity.id, saved);
    }
}
