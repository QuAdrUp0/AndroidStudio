package com.example.mobdevdashboard;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mobdevdashboard.adapter.OpportunityAdapter;
import com.example.mobdevdashboard.data.SampleData;
import com.example.mobdevdashboard.model.Opportunity;
import com.example.mobdevdashboard.util.BottomNavHelper;
import com.example.mobdevdashboard.util.Ui;

import java.util.List;

/** Every open opportunity, closing soonest first. */
public class AllOpportunitiesActivity extends AppCompatActivity implements OpportunityAdapter.Listener {

    private OpportunityAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.setContent(this, R.layout.activity_all_opportunities);
        Ui.setupBack(this);
        BottomNavHelper.setup(this, BottomNavHelper.HOME);

        adapter = new OpportunityAdapter(this);
        RecyclerView list = findViewById(R.id.rv_opportunities);
        list.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Opportunity> items = SampleData.getOpportunities();
        adapter.setItems(items);
        ((TextView) findViewById(R.id.tv_subtitle))
                .setText(getString(R.string.all_subtitle, items.size()));
    }

    @Override
    public void onOpen(Opportunity opportunity) {
        Ui.openDetails(this, opportunity.id);
    }

    @Override
    public void onBookmarkToggled(Opportunity opportunity, boolean saved) {
        Ui.snack(this, getString(saved ? R.string.snack_saved : R.string.snack_removed));
    }
}
