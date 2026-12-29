package com.jbntech.automatu.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.paging.PagedList;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.jbntech.automatu.R;
import com.jbntech.automatu.adapter.AdapterUploadedUssdExcelCodes;
import com.jbntech.automatu.dto.UssdExcelCodesDto;
import com.jbntech.automatu.exceptions.HeaderNotFoundException;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.listeners.USSDExecutionStatusListener;
import com.jbntech.automatu.repository.SingleCsvUssdCategoryRepository;
import com.jbntech.automatu.repository.SingleCsvUssdCodesRepository;
import com.jbntech.automatu.room.entities.SingleUssdCsvCategoryEntity;
import com.jbntech.automatu.room.entities.SingleUssdCsvCodesEntity;
import com.jbntech.automatu.ussd.UssdInteractions;
import com.jbntech.automatu.util.ReadCsvFile;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;
import com.opencsv.exceptions.CsvValidationException;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class UploadedUssdCsvCodesActivity extends AppCompatActivity {
    private static int USSD_EXECUTION_DELAY = 5;
    private static String currentRunningTransactionStatus = null;
    private static boolean isExecutingTransaction = false;
    private static boolean isTransactionManuallyStopped = false;
    private AlertDialog.Builder alertDialog;
    private String categoryId = "";
    private CustomMethods customMethods;
    private ActivityResultLauncher<Intent> excelFilePickerLauncher;
    private SingleUssdCsvCategoryEntity excelUssdCategory;
    private FloatingActionButton fabUploadFile;
    private RelativeLayout layoutNoData;
    private RecyclerView recyclerView;
    private SingleCsvUssdCategoryRepository singleCsvUssdCategoryRepository;
    private SingleCsvUssdCodesRepository singleCsvUssdCodesRepository;
    private UssdDataViewModel ussdDataViewModel;
    private UssdInteractions ussdInteractions;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploaded_ussd_csv_codes);
        getSupportActionBar().setTitle(R.string.uploaded_csv_ussd_codes);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        bindView();
        filePickerActivityResult();
        this.singleCsvUssdCodesRepository = new SingleCsvUssdCodesRepository();
        this.singleCsvUssdCategoryRepository = new SingleCsvUssdCategoryRepository();
        this.customMethods = new CustomMethods(this);
        this.ussdInteractions = new UssdInteractions(this);
        this.ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String string = extras.getString("id");
            this.categoryId = string;
            this.ussdDataViewModel.getUssdExcelCodesListPaged(string);
            this.excelUssdCategory = this.singleCsvUssdCategoryRepository.findOneById(this.categoryId);
        }
        registerViewModelObserver();
        handleObservableCallsListener();
    }

    private void bindView() {
        this.recyclerView = (RecyclerView) findViewById(R.id.recyclerview);
        this.layoutNoData = (RelativeLayout) findViewById(R.id.layout_nodata);
        FloatingActionButton floatingActionButton = (FloatingActionButton) findViewById(R.id.fabUploadFile);
        this.fabUploadFile = floatingActionButton;
        floatingActionButton.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                UploadedUssdCsvCodesActivity.this.showUploadInstructions();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showUploadInstructions() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        this.alertDialog = builder;
        builder.setTitle(R.string.upload_excel_ussd);
        this.alertDialog.setMessage(R.string.upload_excel_ussd_alert);
        this.alertDialog.setNegativeButton(getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        this.alertDialog.setPositiveButton(getString(R.string.upload_excel), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                UploadedUssdCsvCodesActivity.this.openFilePicker();
            }
        });
        this.alertDialog.setNeutralButton(getString(R.string.view_instruction), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                UploadedUssdCsvCodesActivity.this.startActivity(new Intent(UploadedUssdCsvCodesActivity.this, (Class<?>) UploadExcelInstructionsActivity.class));
            }
        });
        this.alertDialog.create().show();
    }

    private void registerViewModelObserver() {
        this.ussdDataViewModel.ussdExcelCodesListPaged.observe(this, new Observer<PagedList<SingleUssdCsvCodesEntity>>() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.4
            @Override // androidx.lifecycle.Observer
            public void onChanged(PagedList<SingleUssdCsvCodesEntity> singleUssdExcelCodesEntities) {
                if (singleUssdExcelCodesEntities != null) {
                    UploadedUssdCsvCodesActivity.this.populateList(singleUssdExcelCodesEntities);
                    Log.d("DATA_SIZE: ", String.valueOf(singleUssdExcelCodesEntities.size()));
                    if (singleUssdExcelCodesEntities.isEmpty()) {
                        return;
                    }
                    UploadedUssdCsvCodesActivity.this.layoutNoData.setVisibility(8);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void populateList(PagedList<SingleUssdCsvCodesEntity> singleUssdCsvCodesEntityList) {
        AdapterUploadedUssdExcelCodes adapterUploadedUssdExcelCodes = new AdapterUploadedUssdExcelCodes(this);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, 1, false);
        adapterUploadedUssdExcelCodes.submitList(singleUssdCsvCodesEntityList);
        this.recyclerView.setHasFixedSize(true);
        this.recyclerView.setLayoutManager(linearLayoutManager);
        this.recyclerView.setItemAnimator(new DefaultItemAnimator());
        this.recyclerView.setAdapter(adapterUploadedUssdExcelCodes);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openFilePicker() {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("*/*");
        intent.putExtra("android.intent.extra.MIME_TYPES", new String[]{"text/csv", "application/csv", "text/comma-separated-values", "*/*", "application/octet-stream"});
        this.excelFilePickerLauncher.launch(intent);
    }

    private void filePickerActivityResult() {
        this.excelFilePickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity$$ExternalSyntheticLambda0
            @Override // androidx.activity.result.ActivityResultCallback
            public final void onActivityResult(Object obj) {
                UploadedUssdCsvCodesActivity.this.m463xf540a280((ActivityResult) obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$filePickerActivityResult$0$com-jbntech-automatu-ui-UploadedUssdCsvCodesActivity, reason: not valid java name */
    /* synthetic */ void m463xf540a280(ActivityResult activityResult) {
        if (activityResult.getResultCode() != -1 || activityResult.getData() == null) {
            return;
        }
        try {
            insertUploadedExcelToDatabase(ReadCsvFile.readCSVData(this, activityResult.getData().getData()), this.categoryId);
        } catch (HeaderNotFoundException e) {
            Log.i("THROWN ERROR: ", e.toString());
            e.printStackTrace();
            new AlertDialog.Builder(this).setTitle(R.string.missing_header).setMessage(e.getMessage()).setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.5
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                }
            }).create().show();
        } catch (CsvValidationException e2) {
            throw new RuntimeException(e2);
        } catch (IOException e3) {
            Log.d("Other exceptions", e3.toString());
            e3.printStackTrace();
        }
    }

    private void insertUploadedExcelToDatabase(List<UssdExcelCodesDto> ussdExcelCodesListDto, String categoryId) {
        if (ussdExcelCodesListDto.isEmpty()) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        for (UssdExcelCodesDto ussdExcelCodesDto : ussdExcelCodesListDto) {
            SingleUssdCsvCodesEntity singleUssdCsvCodesEntity = new SingleUssdCsvCodesEntity();
            singleUssdCsvCodesEntity.setCategoryId(categoryId);
            singleUssdCsvCodesEntity.setUssdName(ussdExcelCodesDto.getUssdName());
            singleUssdCsvCodesEntity.setUssdDescription(ussdExcelCodesDto.getUssdDescription());
            singleUssdCsvCodesEntity.setUssdShortCode(ussdExcelCodesDto.getUssdShortCode());
            singleUssdCsvCodesEntity.setUssdOptions(ussdExcelCodesDto.getUssdOptions());
            singleUssdCsvCodesEntity.setExecutionStatus(getString(R.string.pending));
            arrayList.add(singleUssdCsvCodesEntity);
            Log.w("each code ", "logged through each code");
        }
        Log.d("filanized it", "finalized each code");
        this.ussdDataViewModel.insertUssdExcelCodes(arrayList);
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_uploaded_ussd, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 16908332) {
            finish();
        }
        if (item.getItemId() == R.id.menu_run_pending_codes) {
            currentRunningTransactionStatus = getString(R.string.pending);
            beginTransactionExecution("pending");
        }
        if (item.getItemId() == R.id.menu_reset_all_status) {
            resetAllStatusToPending();
        }
        if (item.getItemId() == R.id.menu_delete_all_codes) {
            deleteAllUssdCodes();
        }
        if (item.getItemId() == R.id.menu_stop_running_codes) {
            stopAllRunningTransactions();
        }
        return super.onOptionsItemSelected(item);
    }

    private void stopAllRunningTransactions() {
        isTransactionManuallyStopped = true;
        Toast.makeText(this, R.string.current_ussd_transactions_stopped, 0).show();
    }

    private void deleteAllUssdCodes() {
        AlertDialog.Builder negativeButton = new AlertDialog.Builder(this).setTitle(getString(R.string.delete)).setMessage(getString(R.string.delete_all_ussd_codes_for_this_category)).setPositiveButton(getString(R.string.delete), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                new SingleCsvUssdCodesRepository().deleteAll(UploadedUssdCsvCodesActivity.this.categoryId);
            }
        }).setNegativeButton(getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        this.alertDialog = negativeButton;
        negativeButton.create().show();
    }

    private void resetAllStatusToPending() {
        AlertDialog.Builder negativeButton = new AlertDialog.Builder(this).setTitle(getString(R.string.reset_all_statuses)).setMessage(getString(R.string.reset_all_statuses_to_pending)).setPositiveButton(getString(R.string.reset), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                new SingleCsvUssdCodesRepository().updateAllStatus(UploadedUssdCsvCodesActivity.this.getString(R.string.pending), UploadedUssdCsvCodesActivity.this.categoryId);
                UploadedUssdCsvCodesActivity.isExecutingTransaction = false;
            }
        }).setNegativeButton(getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        this.alertDialog = negativeButton;
        negativeButton.create().show();
    }

    private void beginTransactionExecution(String runType) {
        String string;
        String string2;
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(this).create();
        if (!runType.contentEquals("pending")) {
            string = "";
            string2 = "";
        } else {
            string = getString(R.string.pending);
            string2 = getString(R.string.run_pending_codes);
        }
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.layout_confirm_dial_csv_ussd, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.txtInstructions);
        final TextInputLayout textInputLayout = (TextInputLayout) viewInflate.findViewById(R.id.edtLayoutExecutionDelayTimer);
        final TextInputEditText textInputEditText = (TextInputEditText) viewInflate.findViewById(R.id.edtExecutionDelayTimer);
        Button button = (Button) viewInflate.findViewById(R.id.btnCancel);
        Button button2 = (Button) viewInflate.findViewById(R.id.btnRunCode);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                alertDialogCreate.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                UploadedUssdCsvCodesActivity.isTransactionManuallyStopped = false;
                UploadedUssdCsvCodesActivity.isExecutingTransaction = false;
                SingleUssdCsvCodesEntity singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus = UploadedUssdCsvCodesActivity.this.singleCsvUssdCodesRepository.findOneByCategoryIdAndExecutionStatus(UploadedUssdCsvCodesActivity.this.categoryId, UploadedUssdCsvCodesActivity.currentRunningTransactionStatus);
                if (singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus == null) {
                    return;
                }
                UploadedUssdCsvCodesActivity.USSD_EXECUTION_DELAY = UploadedUssdCsvCodesActivity.this.validateAndGetExecutionDelayTimer(textInputLayout, textInputEditText);
                if (UploadedUssdCsvCodesActivity.USSD_EXECUTION_DELAY == 0) {
                    return;
                }
                alertDialogCreate.dismiss();
                Toast.makeText(UploadedUssdCsvCodesActivity.this, UploadedUssdCsvCodesActivity.this.getString(R.string.running_code_wait) + StringUtils.SPACE + UploadedUssdCsvCodesActivity.USSD_EXECUTION_DELAY + StringUtils.SPACE + UploadedUssdCsvCodesActivity.this.getString(R.string.seconds), 0).show();
                UploadedUssdCsvCodesActivity uploadedUssdCsvCodesActivity = UploadedUssdCsvCodesActivity.this;
                uploadedUssdCsvCodesActivity.makeObservableCall(uploadedUssdCsvCodesActivity.excelUssdCategory.getDefaultSim(), singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus.getUssdShortCode(), singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus.getUssdOptions(), singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus.getUssdName(), singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus.getId());
            }
        });
        textInputEditText.setText(String.valueOf(USSD_EXECUTION_DELAY));
        textView.setText(string2);
        alertDialogCreate.setTitle(string);
        alertDialogCreate.setView(viewInflate);
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int validateAndGetExecutionDelayTimer(TextInputLayout edtLayoutExecutionDelayTimer, TextInputEditText edtExecutionDelayTimer) {
        edtLayoutExecutionDelayTimer.setErrorEnabled(false);
        String string = ((Editable) Objects.requireNonNull(edtExecutionDelayTimer.getText())).toString();
        if (string.isEmpty()) {
            edtLayoutExecutionDelayTimer.setErrorEnabled(true);
            edtLayoutExecutionDelayTimer.setError(getString(R.string.invalid_value));
            return 0;
        }
        if (Integer.parseInt(string) <= 0 || Integer.parseInt(string) > 600) {
            edtExecutionDelayTimer.setEnabled(true);
            edtLayoutExecutionDelayTimer.setError(getString(R.string.invalid_value));
            return 0;
        }
        return Integer.parseInt(string);
    }

    private void handleObservableCallsListener() {
        this.ussdInteractions.onUSSDTransactionCompleted(new USSDExecutionStatusListener() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity.10
            @Override // com.jbntech.automatu.listeners.USSDExecutionStatusListener
            public void transactionStatus(int status, String message) {
            }

            @Override // com.jbntech.automatu.listeners.USSDExecutionStatusListener
            public void batchExecutionComplete(String ussdId, String message, String status) {
                if (UploadedUssdCsvCodesActivity.isTransactionManuallyStopped) {
                    UploadedUssdCsvCodesActivity.isExecutingTransaction = false;
                    return;
                }
                UploadedUssdCsvCodesActivity.isExecutingTransaction = false;
                UploadedUssdCsvCodesActivity.this.singleCsvUssdCodesRepository.updateOneStatusById(ussdId, status);
                UploadedUssdCsvCodesActivity.this.singleCsvUssdCodesRepository.updateOneUpdatedAtTimestampById(ussdId, Long.valueOf(System.currentTimeMillis()));
                SingleUssdCsvCodesEntity singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus = UploadedUssdCsvCodesActivity.this.singleCsvUssdCodesRepository.findOneByCategoryIdAndExecutionStatus(UploadedUssdCsvCodesActivity.this.categoryId, UploadedUssdCsvCodesActivity.currentRunningTransactionStatus);
                if (singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus != null) {
                    UploadedUssdCsvCodesActivity uploadedUssdCsvCodesActivity = UploadedUssdCsvCodesActivity.this;
                    uploadedUssdCsvCodesActivity.makeObservableCall(uploadedUssdCsvCodesActivity.excelUssdCategory.getDefaultSim(), singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus.getUssdShortCode(), singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus.getUssdOptions(), singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus.getUssdName(), singleUssdCsvCodesEntityFindOneByCategoryIdAndExecutionStatus.getId());
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeObservableCall(final int selectedSim, final String ussdCode, final String ussdOptions, final String ussdName, final String ussdId) {
        Observable.create(new ObservableOnSubscribe() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity$$ExternalSyntheticLambda1
            @Override // io.reactivex.rxjava3.core.ObservableOnSubscribe
            public final void subscribe(ObservableEmitter observableEmitter) {
                observableEmitter.onNext("done");
            }
        }).subscribeOn(Schedulers.io()).delay(USSD_EXECUTION_DELAY, TimeUnit.SECONDS).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity$$ExternalSyntheticLambda2
            @Override // io.reactivex.rxjava3.functions.Consumer
            public final void accept(Object obj) throws Throwable {
                UploadedUssdCsvCodesActivity.this.m464x7a1705e5(selectedSim, ussdCode, ussdOptions, ussdName, ussdId, obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$makeObservableCall$2$com-jbntech-automatu-ui-UploadedUssdCsvCodesActivity, reason: not valid java name */
    /* synthetic */ void m464x7a1705e5(int i, String str, String str2, String str3, String str4, Object obj) throws Throwable {
        runUssdCode(i, str, str2, str3, str4);
    }

    private void runUssdCode(int selectedSim, String ussdCode, String ussdOptions, String ussdName, String ussdId) {
        if (isExecutingTransaction) {
            return;
        }
        isExecutingTransaction = true;
        this.ussdInteractions.runUSSD(selectedSim, ussdCode, this.customMethods.optionsArray(ussdOptions), ussdName, false, ussdId);
    }
}
