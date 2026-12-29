package com.jbntech.automatu.ui.addussd;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.jbntech.automatu.R;
import com.jbntech.automatu.room.entities.SingleUssdEntity;
import com.jbntech.automatu.util.DynamicPlaceholder;
import com.jbntech.automatu.util.SessionManager;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes3.dex */
public class AddSingleUSSDActivity extends AppCompatActivity {
    private static int MAXIMUM_PLACEHOLDERS = 5;
    private AlertDialog.Builder alertDialog;
    private Button btnSave;
    private EditText edtUssdCode;
    private EditText edtUssdDesc;
    private EditText edtUssdName;
    private EditText edtUssdOptions;
    private SessionManager sessionManager;
    private TextView txtLearnMoreAboutPlaceholders;
    private UssdDataViewModel ussdDataViewModel;
    private String ussdId = "";
    private String ussdName = "";
    private String ussdDesc = "";
    private String ussdCode = "";
    private String ussdOptions = "";
    private boolean updateActivity = false;
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_singleussd);
        getSupportActionBar().setTitle(getString(R.string.add_one_time));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        this.sessionManager = new SessionManager(this);
        bindView();
        this.ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        getUssdUpdateParams();
        getWindow().setSoftInputMode(3);
        openDynamicPlaceholderDialogOnFirstLaunched();
    }

    private void bindView() {
        this.edtUssdName = (EditText) findViewById(R.id.edtUssdName);
        this.edtUssdDesc = (EditText) findViewById(R.id.edtUssdDesc);
        this.edtUssdCode = (EditText) findViewById(R.id.edtUssdCode);
        this.edtUssdOptions = (EditText) findViewById(R.id.edtUssdOptions);
        this.btnSave = (Button) findViewById(R.id.btnSave);
        this.txtLearnMoreAboutPlaceholders = (TextView) findViewById(R.id.txtLearnMore);
        onClickHandlers();
    }

    private void onClickHandlers() {
        this.btnSave.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.ui.addussd.AddSingleUSSDActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AddSingleUSSDActivity addSingleUSSDActivity = AddSingleUSSDActivity.this;
                addSingleUSSDActivity.ussdName = addSingleUSSDActivity.edtUssdName.getText().toString().trim();
                AddSingleUSSDActivity addSingleUSSDActivity2 = AddSingleUSSDActivity.this;
                addSingleUSSDActivity2.ussdDesc = addSingleUSSDActivity2.edtUssdDesc.getText().toString().trim();
                AddSingleUSSDActivity addSingleUSSDActivity3 = AddSingleUSSDActivity.this;
                addSingleUSSDActivity3.ussdCode = addSingleUSSDActivity3.edtUssdCode.getText().toString().trim();
                AddSingleUSSDActivity addSingleUSSDActivity4 = AddSingleUSSDActivity.this;
                addSingleUSSDActivity4.ussdOptions = addSingleUSSDActivity4.edtUssdOptions.getText().toString().trim();
                AddSingleUSSDActivity addSingleUSSDActivity5 = AddSingleUSSDActivity.this;
                if (addSingleUSSDActivity5.verifyInputField(addSingleUSSDActivity5.ussdName, AddSingleUSSDActivity.this.ussdDesc, AddSingleUSSDActivity.this.ussdCode, AddSingleUSSDActivity.this.ussdOptions)) {
                    if (!AddSingleUSSDActivity.this.updateActivity) {
                        SingleUssdEntity singleUssdEntity = new SingleUssdEntity();
                        singleUssdEntity.setUssdName(AddSingleUSSDActivity.this.ussdName);
                        singleUssdEntity.setUssdDescription(AddSingleUSSDActivity.this.ussdDesc);
                        singleUssdEntity.setUssdShortCode(AddSingleUSSDActivity.this.ussdCode);
                        singleUssdEntity.setUssdOptions(AddSingleUSSDActivity.this.ussdOptions);
                        ArrayList arrayList = new ArrayList();
                        arrayList.add(singleUssdEntity);
                        AddSingleUSSDActivity.this.ussdDataViewModel.insertSingleUssd(arrayList);
                    } else {
                        SingleUssdEntity singleUssdEntity2 = new SingleUssdEntity();
                        singleUssdEntity2.setUssdName(AddSingleUSSDActivity.this.ussdName);
                        singleUssdEntity2.setUssdDescription(AddSingleUSSDActivity.this.ussdDesc);
                        singleUssdEntity2.setUssdShortCode(AddSingleUSSDActivity.this.ussdCode);
                        singleUssdEntity2.setUssdOptions(AddSingleUSSDActivity.this.ussdOptions);
                        singleUssdEntity2.setId(Integer.parseInt(AddSingleUSSDActivity.this.ussdId));
                        AddSingleUSSDActivity.this.ussdDataViewModel.updateSingleUssd(singleUssdEntity2);
                    }
                    AddSingleUSSDActivity.this.successDialog();
                }
            }
        });
        this.txtLearnMoreAboutPlaceholders.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.ui.addussd.AddSingleUSSDActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AddSingleUSSDActivity.this.displayLearnMoreDialog();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void displayLearnMoreDialog() {
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.layout_dynamic_placeholder_instructions, (ViewGroup) null);
        ((TextView) viewInflate.findViewById(R.id.txtDynamicPlaceholderInstructions)).setText(Html.fromHtml(getString(R.string.dynamic_placeholder_instruction), 0));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        this.alertDialog = builder;
        builder.setTitle(R.string.dynamic_placeholder).setView(viewInflate).create();
        this.alertDialog.setPositiveButton(getString(R.string.ok), (DialogInterface.OnClickListener) null);
        this.alertDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean verifyInputField(String ussdName, String ussdDescription, String ussdCode, String ussdOptions) {
        if (ussdName.isEmpty()) {
            Toast.makeText(this, getString(R.string.enter_name), 0).show();
            return false;
        }
        if (ussdDescription.isEmpty()) {
            Toast.makeText(this, getString(R.string.enter_description), 0).show();
            return false;
        }
        if (ussdCode.isEmpty()) {
            Toast.makeText(this, getString(R.string.enter_short_code), 0).show();
            return false;
        }
        if (ussdOptions.isEmpty()) {
            Toast.makeText(this, getString(R.string.enter_options), 0).show();
            return false;
        }
        if (!DynamicPlaceholder.isValidExpressionTwo(ussdOptions)) {
            Toast.makeText(this, R.string.invalid_placeholder_inputs, 0).show();
            return false;
        }
        if (DynamicPlaceholder.extractPlaceholders(ussdOptions).size() > MAXIMUM_PLACEHOLDERS) {
            Toast.makeText(this, "2131886193 " + MAXIMUM_PLACEHOLDERS, 0).show();
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void successDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.message));
        builder.setMessage(getString(R.string.short_code_saved));
        builder.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.addussd.AddSingleUSSDActivity.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                AddSingleUSSDActivity.this.clearFields();
                AddSingleUSSDActivity.this.finish();
            }
        });
        builder.setCancelable(false);
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearFields() {
        this.edtUssdName.setText("");
        this.edtUssdDesc.setText("");
        this.edtUssdCode.setText("");
        this.edtUssdOptions.setText("");
    }

    private void getUssdUpdateParams() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.ussdId = extras.getString("ussdId");
            this.ussdName = extras.getString("ussdName");
            this.ussdDesc = extras.getString("ussdDesc");
            this.ussdCode = extras.getString("ussdCode");
            this.ussdOptions = extras.getString("ussdOptions");
            this.updateActivity = extras.getBoolean("updateActivity");
            this.edtUssdName.setText(this.ussdName);
            this.edtUssdDesc.setText(this.ussdDesc);
            this.edtUssdCode.setText(this.ussdCode);
            this.edtUssdOptions.setText(this.ussdOptions);
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    private void openDynamicPlaceholderDialogOnFirstLaunched() {
        if (this.sessionManager.isDynamicPhDialogOpened()) {
            return;
        }
        displayLearnMoreDialog();
        this.sessionManager.setDynamicPhDialogOpened(true);
    }
}
