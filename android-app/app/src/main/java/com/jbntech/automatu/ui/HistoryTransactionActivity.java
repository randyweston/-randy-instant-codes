package com.jbntech.automatu.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.RelativeLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.PagedList;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.jbntech.automatu.R;
import com.jbntech.automatu.adapter.AdapterTransactionHistoryPaged;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.room.entities.TransactionHistoryEntity;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;
import java.util.Objects;

/* JADX INFO: loaded from: classes3.dex */
public class HistoryTransactionActivity extends AppCompatActivity {
    private AdapterTransactionHistoryPaged adapterTransactionHistoryPaged;
    private CustomMethods customMethods;
    private RelativeLayout layoutNoData;
    private RecyclerView recyclerView;
    private String source = "";
    private UssdDataViewModel ussdDataViewModel;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_transaction);
        ((ActionBar) Objects.requireNonNull(getSupportActionBar())).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(getString(R.string.transaction_history));
        this.layoutNoData = (RelativeLayout) findViewById(R.id.layout_nodata);
        this.recyclerView = (RecyclerView) findViewById(R.id.recyclerview);
        this.customMethods = new CustomMethods(this);
        UssdDataViewModel ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        this.ussdDataViewModel = ussdDataViewModel;
        ussdDataViewModel.getTransactionListPaged();
        registerViewModelObserver();
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.source = extras.getString("source");
        }
    }

    private void registerViewModelObserver() {
        this.recyclerView.setHasFixedSize(true);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(this, 1, false));
        this.adapterTransactionHistoryPaged = new AdapterTransactionHistoryPaged(this);
        this.ussdDataViewModel.transactionsListPaged.observe(this, new Observer<PagedList<TransactionHistoryEntity>>() { // from class: com.jbntech.automatu.ui.HistoryTransactionActivity.1
            @Override // androidx.lifecycle.Observer
            public void onChanged(PagedList<TransactionHistoryEntity> transactionHistoryEntities) {
                HistoryTransactionActivity.this.adapterTransactionHistoryPaged.submitList(transactionHistoryEntities);
                HistoryTransactionActivity.this.recyclerView.setAdapter(HistoryTransactionActivity.this.adapterTransactionHistoryPaged);
                HistoryTransactionActivity.this.layoutNoData.setVisibility(transactionHistoryEntities.isEmpty() ? 0 : 8);
            }
        });
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_clear_history) {
            new AlertDialog.Builder(this)
                .setTitle(R.string.clear_history)
                .setMessage(R.string.clear_history_confirmation)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.clear, (dialog, which) -> this.ussdDataViewModel.deleteAllTransactions())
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
