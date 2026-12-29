package com.jbntech.automatu;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.jbntech.automatu.globalm.PermissionMethods;
import com.jbntech.automatu.migration.MigrateOldData;
import com.jbntech.automatu.room.AppDb;
import com.jbntech.automatu.service.NotificationBuilderMethod;
import com.jbntech.automatu.ui.HistoryTransactionActivity;
import com.jbntech.automatu.ui.AboutActivity;
import com.jbntech.automatu.ui.NoticesActivity;
import com.jbntech.automatu.ui.addussd.AddScheduledUSSDActivity;
import com.jbntech.automatu.ui.addussd.AddSingleUSSDActivity;
import com.jbntech.automatu.ui.addussd.AddUssdExcelCategoryActivity;
import com.jbntech.automatu.ui.view_ussd_fragments.FragmentScheduledUSSD;
import com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUSSD;
import com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUssdExcelCategories;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class MainActivity2 extends AppCompatActivity {
    private static final String PREF_EVA_CSV_REMOVED = "evaCsvCategoryRemoved";
    private android.widget.RadioGroup pageSwitcher;
    private FloatingActionButton fab;
    private TextView fabLabel;
    private PermissionMethods pm;
    private ViewPager2 viewPager;
    private final int REQUEST_CODE = 1;
    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), new ActivityResultCallback<Boolean>() { // from class: com.jbntech.automatu.MainActivity2.8
        @Override // androidx.activity.result.ActivityResultCallback
        public void onActivityResult(Boolean result) {
            result.booleanValue();
        }
    });

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), new OnApplyWindowInsetsListener() { // from class: com.jbntech.automatu.MainActivity2$$ExternalSyntheticLambda0
            @Override // androidx.core.view.OnApplyWindowInsetsListener
            public final WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat windowInsetsCompat) {
                return MainActivity2.lambda$onCreate$0(view, windowInsetsCompat);
            }
        });
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        this.pm = new PermissionMethods(this);
        bindView();
        setupViewPager(this.viewPager);
        if (this.viewPager.getCurrentItem() == 0) {
            fabSingleClick();
        }
        boolean z = true;
        new MigrateOldData(this).migrateAllData();
        removeEvaCsvCategoryOnce();
        NotificationBuilderMethod.refreshTransactionNotificationNumber(this);
        if (Build.VERSION.SDK_INT >= 33) {
            this.requestPermissionLauncher.launch("android.permission.POST_NOTIFICATIONS");
        }
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(z) { // from class: com.jbntech.automatu.MainActivity2.3
            @Override // androidx.activity.OnBackPressedCallback
            public void handleOnBackPressed() {
                MainActivity2.this.selectFirstNavigationMenuOnBackPressed();
            }
        });
    }

    private void removeEvaCsvCategoryOnce() {
        android.content.SharedPreferences preferences = getPreferences(MODE_PRIVATE);
        if (preferences.getBoolean(PREF_EVA_CSV_REMOVED, false)) {
            return;
        }

        androidx.sqlite.db.SupportSQLiteDatabase database = AppDb.getInstance(this)
                .getOpenHelper()
                .getWritableDatabase();
        database.beginTransaction();
        try {
            database.execSQL(
                    "DELETE FROM singleUssdCsvCodes WHERE categoryId IN (SELECT id FROM singleUssdCsvCategory WHERE categoryName = ? COLLATE NOCASE)",
                    new Object[]{"Eva"});
            database.execSQL(
                    "DELETE FROM singleUssdCsvCategory WHERE categoryName = ? COLLATE NOCASE",
                    new Object[]{"Eva"});
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
        preferences.edit().putBoolean(PREF_EVA_CSV_REMOVED, true).apply();
    }

    static /* synthetic */ WindowInsetsCompat lambda$onCreate$0(View view, WindowInsetsCompat windowInsetsCompat) {
        Insets insets = windowInsetsCompat.getInsets(WindowInsetsCompat.Type.systemBars());
        view.setPadding(insets.left, insets.top, insets.right, 0);
        return windowInsetsCompat;
    }

    private void viewPagerListener() {
        this.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() { // from class: com.jbntech.automatu.MainActivity2.4
            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageScrollStateChanged(int state) {
            }

            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
            }

            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageSelected(int position) {
                if (position == 0) {
                    MainActivity2.this.pageSwitcher.check(R.id.page_single);
                    MainActivity2.this.getSupportActionBar().setTitle(MainActivity2.this.getString(R.string.single));
                    MainActivity2.this.fabSingleClick();
                }
                if (position == 1) {
                    MainActivity2.this.pageSwitcher.check(R.id.page_scheduled);
                    MainActivity2.this.getSupportActionBar().setTitle(MainActivity2.this.getString(R.string.scheduled));
                    MainActivity2.this.fabScheduleClick();
                }
                if (position == 2) {
                    MainActivity2.this.pageSwitcher.check(R.id.page_bulk);
                    MainActivity2.this.getSupportActionBar().setTitle(MainActivity2.this.getString(R.string.bulk));
                    MainActivity2.this.fabBulkClick();
                }
            }
        });
    }

    private void bindView() {
        this.viewPager = (ViewPager2) findViewById(R.id.myViewPager);
        this.fab = (FloatingActionButton) findViewById(R.id.fab);
        this.fabLabel = (TextView) findViewById(R.id.fab_label);
        this.fabLabel.setOnClickListener(view -> this.fab.performClick());
        this.pageSwitcher = (android.widget.RadioGroup) findViewById(R.id.page_switcher);
        this.pageSwitcher.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.page_single) this.viewPager.setCurrentItem(0, true);
            else if (checkedId == R.id.page_scheduled) this.viewPager.setCurrentItem(1, true);
            else if (checkedId == R.id.page_bulk) this.viewPager.setCurrentItem(2, true);
        });
    }

    private void setupViewPager(ViewPager2 viewPager) {
        PagerAdapter pagerAdapter = new PagerAdapter(getSupportFragmentManager(), getLifecycle());
        pagerAdapter.addFragment(new FragmentSingleUSSD(), getString(R.string.single));
        pagerAdapter.addFragment(new FragmentScheduledUSSD(), getString(R.string.scheduled));
        pagerAdapter.addFragment(new FragmentSingleUssdExcelCategories(), getString(R.string.bulk));
        viewPager.setAdapter(pagerAdapter);
        viewPagerListener();
    }

    static class PagerAdapter extends FragmentStateAdapter {
        private final List<Fragment> fragmentList;
        private final List<String> fragmentTitleList;

        public PagerAdapter(FragmentManager fm, Lifecycle lcy) {
            super(fm, lcy);
            this.fragmentList = new ArrayList();
            this.fragmentTitleList = new ArrayList();
        }

        public void addFragment(Fragment fragment, String title) {
            this.fragmentList.add(fragment);
            this.fragmentTitleList.add(title);
        }

        @Override // androidx.viewpager2.adapter.FragmentStateAdapter
        public Fragment createFragment(int position) {
            return this.fragmentList.get(position);
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.fragmentList.size();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fabSingleClick() {
        this.fab.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_add_black_24dp));
        this.fabLabel.setText(R.string.add_custom_code);
        this.fab.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.MainActivity2.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity2.this.startActivity(new Intent(MainActivity2.this, (Class<?>) AddSingleUSSDActivity.class));
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fabScheduleClick() {
        this.fab.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.ic_schedule_black_24dp));
        this.fabLabel.setText(R.string.add_a_schedule);
        this.fab.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.MainActivity2$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity2.this.m381lambda$fabScheduleClick$1$comjbntechautomatuMainActivity2(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$fabScheduleClick$1$com-jbntech-automatu-MainActivity2, reason: not valid java name */
    /* synthetic */ void m381lambda$fabScheduleClick$1$comjbntechautomatuMainActivity2(View view) {
        startActivity(new Intent(this, (Class<?>) AddScheduledUSSDActivity.class));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fabBulkClick() {
        this.fab.setImageDrawable(AppCompatResources.getDrawable(this, R.drawable.baseline_format_list_bulleted_add_24));
        this.fabLabel.setText(R.string.add_excel_category);
        this.fab.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.MainActivity2$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity2.this.startActivity(new Intent(MainActivity2.this, (Class<?>) AddUssdExcelCategoryActivity.class));
            }
        });
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menu_history) {
            Intent intent = new Intent(this, (Class<?>) HistoryTransactionActivity.class);
            intent.putExtra("source", "mainActivity");
            startActivity(intent);
        }
        if (itemId == R.id.menu_notices) {
            Intent intent2 = new Intent(this, (Class<?>) NoticesActivity.class);
            intent2.putExtra("source", "mainActivity");
            startActivity(intent2);
        }
        if (itemId == R.id.menu_exit) {
            finish();
        }
        if (itemId == R.id.menu_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectFirstNavigationMenuOnBackPressed() {
        if (this.viewPager.getCurrentItem() != 0) {
            this.viewPager.setCurrentItem(0, true);
            this.pageSwitcher.check(R.id.page_single);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == 1 && (grantResults.length <= 0 || grantResults[0] != 0)) {
            this.pm.dialogToGrantPhoneStatePermission();
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

}

