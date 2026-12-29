package com.jbntech.automatu.ui.addussd;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.jbntech.automatu.R;
import com.jbntech.automatu.repository.SingleCsvUssdCategoryRepository;
import com.jbntech.automatu.room.entities.SingleUssdCsvCategoryEntity;
import com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity;
import com.jbntech.automatu.util.SessionManager;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;

/* JADX INFO: loaded from: classes3.dex */
public class AddUssdExcelCategoryActivity extends AppCompatActivity implements RadioGroup.OnCheckedChangeListener, View.OnClickListener {
    private Button btnContinue;
    private EditText edtUssdCategoryDesc;
    private EditText edtUssdCategoryName;
    private LinearLayout layoutDefaultSIM;
    private RadioGroup radioGroupSIM;
    private RadioButton radioSIM1;
    private RadioButton radioSIM2;
    private SingleCsvUssdCategoryRepository singleCsvUssdCategoryRepository;
    private SessionManager sm;
    private String ussdCategoryDescription;
    private String ussdCategoryName;
    private UssdDataViewModel ussdDataViewModel;
    private int ussdDefaultSim = -1;
    private String ussdId;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_ussd_excel_category);
        getSupportActionBar().setTitle(getString(R.string.add_excel_category));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        this.sm = new SessionManager(this);
        bindView();
        this.singleCsvUssdCategoryRepository = new SingleCsvUssdCategoryRepository();
        this.ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.ussdId = extras.getString("id");
            this.ussdCategoryName = extras.getString("categoryName");
            this.ussdCategoryDescription = extras.getString("categoryDescription");
            int i = extras.getInt("defaultSIM");
            if (i == 0) {
                this.radioSIM1.setChecked(true);
            }
            if (i == 1) {
                this.radioSIM2.setChecked(true);
            }
            this.edtUssdCategoryName.setText(this.ussdCategoryName);
            this.edtUssdCategoryDesc.setText(this.ussdCategoryDescription);
        }
    }

    private void bindView() {
        this.edtUssdCategoryName = (EditText) findViewById(R.id.edtUssdCategoryName);
        this.edtUssdCategoryDesc = (EditText) findViewById(R.id.edtUssdCategoryDesc);
        this.radioGroupSIM = (RadioGroup) findViewById(R.id.radioGroupSIM);
        this.radioSIM1 = (RadioButton) findViewById(R.id.radioSIM1);
        this.radioSIM2 = (RadioButton) findViewById(R.id.radioSIM2);
        this.btnContinue = (Button) findViewById(R.id.btnContinue);
        this.layoutDefaultSIM = (LinearLayout) findViewById(R.id.layout_defaultsim);
        if (!this.sm.isDualSim()) {
            this.ussdDefaultSim = 0;
            this.layoutDefaultSIM.setVisibility(4);
        }
        registerEventListeners();
    }

    private void registerEventListeners() {
        this.btnContinue.setOnClickListener(this);
        this.radioGroupSIM.setOnCheckedChangeListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view == this.btnContinue) {
            this.ussdCategoryName = this.edtUssdCategoryName.getText().toString().trim();
            String strTrim = this.edtUssdCategoryDesc.getText().toString().trim();
            this.ussdCategoryDescription = strTrim;
            if (isInputFieldsValid(this.ussdCategoryName, strTrim, this.ussdDefaultSim)) {
                SingleUssdCsvCategoryEntity singleUssdCsvCategoryEntity = new SingleUssdCsvCategoryEntity();
                singleUssdCsvCategoryEntity.setCategoryName(this.ussdCategoryName);
                singleUssdCsvCategoryEntity.setCategoryDescription(this.ussdCategoryDescription);
                singleUssdCsvCategoryEntity.setDefaultSim(this.ussdDefaultSim);
                String str = this.ussdId;
                if (str == null) {
                    this.singleCsvUssdCategoryRepository.insertOne(singleUssdCsvCategoryEntity);
                    this.ussdId = this.singleCsvUssdCategoryRepository.findLastInserted().getId();
                } else {
                    singleUssdCsvCategoryEntity.setId(str);
                    this.ussdDataViewModel.updateSingleUssdExcelCategory(singleUssdCsvCategoryEntity);
                }
                Intent intent = new Intent(this, (Class<?>) UploadedUssdCsvCodesActivity.class);
                intent.putExtra("id", this.ussdId);
                startActivity(intent);
                Toast.makeText(this, getString(R.string.success), 0).show();
                finish();
            }
        }
    }

    @Override // android.widget.RadioGroup.OnCheckedChangeListener
    public void onCheckedChanged(RadioGroup radioGroup, int i) {
        if (radioGroup == this.radioGroupSIM) {
            if (this.radioSIM1.isChecked()) {
                this.ussdDefaultSim = 0;
            }
            if (this.radioSIM2.isChecked()) {
                this.ussdDefaultSim = 1;
            }
        }
    }

    private boolean isInputFieldsValid(String ussdCategoryName, String ussdCategoryDescription, int ussdDefaultSim) {
        if (ussdCategoryName.isEmpty()) {
            Toast.makeText(this, getString(R.string.provide_ussd_category_name), 0).show();
            return false;
        }
        if (ussdCategoryDescription.isEmpty()) {
            Toast.makeText(this, getString(R.string.provide_ussd_category_description), 0).show();
            return false;
        }
        if (!this.sm.isDualSim() || ussdDefaultSim != -1) {
            return true;
        }
        Toast.makeText(this, getString(R.string.select_default_sim), 0).show();
        return false;
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}
