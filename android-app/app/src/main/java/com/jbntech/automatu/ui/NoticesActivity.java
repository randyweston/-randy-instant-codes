package com.jbntech.automatu.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.RelativeLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.PagedList;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jbntech.automatu.R;
import com.jbntech.automatu.adapter.AdapterNoticesPaged;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.room.entities.NoticesEntity;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;

/* JADX INFO: loaded from: classes3.dex */
public class NoticesActivity extends AppCompatActivity {
    private AdapterNoticesPaged adapterNoticesPaged;
    private CustomMethods customMethods;
    private RelativeLayout layoutNoData;
    private RecyclerView recyclerView;
    private String source = "";
    private UssdDataViewModel ussdDataViewModel;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_transaction);
        getSupportActionBar().setTitle(getString(R.string.notices));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        this.layoutNoData = (RelativeLayout) findViewById(R.id.layout_nodata);
        this.recyclerView = (RecyclerView) findViewById(R.id.recyclerview);
        this.customMethods = new CustomMethods(this);
        UssdDataViewModel ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        this.ussdDataViewModel = ussdDataViewModel;
        ussdDataViewModel.getNoticesListPaged();
        registerViewModelObserver();
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.source = extras.getString("source");
        }

    }

    private void registerViewModelObserver() {
        this.recyclerView.setHasFixedSize(true);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(this, 1, false));
        this.adapterNoticesPaged = new AdapterNoticesPaged(this);
        this.ussdDataViewModel.noticesListPaged.observe(this, new Observer<PagedList<NoticesEntity>>() { // from class: com.jbntech.automatu.ui.NoticesActivity.1
            @Override // androidx.lifecycle.Observer
            public void onChanged(PagedList<NoticesEntity> noticesEntities) {
                NoticesActivity.this.adapterNoticesPaged.submitList(noticesEntities);
                NoticesActivity.this.recyclerView.setAdapter(NoticesActivity.this.adapterNoticesPaged);
                NoticesActivity.this.layoutNoData.setVisibility(noticesEntities.isEmpty() ? 0 : 8);
            }
        });
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_notices, menu);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_clear_notices) {
            new android.app.AlertDialog.Builder(this)
                    .setTitle(R.string.clear_notifications)
                    .setMessage(R.string.clear_notifications_confirmation)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.clear, (dialog, which) -> this.ussdDataViewModel.deleteAllNotices())
                    .show();
            return true;
        }
        if (item.getItemId() == 16908332) {
            this.customMethods.goBackBasedOnSource(this.source);
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        this.customMethods.goBackBasedOnSource(this.source);
        super.onBackPressed();
    }
}
