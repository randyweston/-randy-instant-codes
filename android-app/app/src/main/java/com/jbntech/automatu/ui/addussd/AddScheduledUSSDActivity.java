package com.jbntech.automatu.ui.addussd;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.jbntech.automatu.R;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import com.jbntech.automatu.service.ScheduledUSSDOngoingNotificationService;
import com.jbntech.automatu.util.SessionManager;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class AddScheduledUSSDActivity extends AppCompatActivity implements View.OnClickListener, RadioGroup.OnCheckedChangeListener {
    private static long REPEATING_INTERVAL;
    private AlarmManager am;
    private Button btnSave;
    private Button btnSelectTime;
    private int cDayOfMonth;
    private int cMonth;
    private int cYear;
    private Calendar calendar;
    private CustomMethods customMethods;
    private DatePickerDialog datePickerDialog;
    private EditText edtUssdCode;
    private EditText edtUssdDesc;
    private EditText edtUssdName;
    private EditText edtUssdOptions;
    private LinearLayout layout_defaultsim;
    private PendingIntent pendingIntent;
    private RadioGroup radioGroupRepeatUSSD;
    private RadioGroup radioGroupSIM;
    private RadioButton radioNoRepeating;
    private RadioButton radioRepeating;
    private RadioButton radioSIM1;
    private RadioButton radioSIM2;
    private AlertDialog repeatingListDialog;
    private String selectedRepeatingInterval;
    private SessionManager sm;
    private TimePickerDialog timePickerDialog;
    private TextView txtRepeatingInterval;
    private UssdDataViewModel ussdDataViewModel;
    private int ussdDefaultSim;
    private String ussdId = "";
    private String ussdName = "";
    private String ussdDesc = "";
    private String ussdCode = "";
    private String ussdOptions = "";
    private String ussdScheduledDate = "";
    private int ussd_repeating = 0;
    private boolean updateActivity = false;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_scheduledussd);
        getSupportActionBar().setTitle(getString(R.string.add_a_schedule));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        this.sm = new SessionManager(this);
        this.customMethods = new CustomMethods(this);
        bindView();
        this.ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        if (Build.VERSION.SDK_INT >= 31 && !((AlarmManager) getSystemService(AlarmManager.class)).canScheduleExactAlarms()) {
            allowSchedulingAlarmDialog();
        }
        this.calendar = Calendar.getInstance();
        getUpdateParams();
        getWindow().setSoftInputMode(3);
    }

    private void bindView() {
        this.edtUssdName = (EditText) findViewById(R.id.edtUssdName);
        this.edtUssdDesc = (EditText) findViewById(R.id.edtUssdDesc);
        this.edtUssdCode = (EditText) findViewById(R.id.edtUssdCode);
        this.edtUssdOptions = (EditText) findViewById(R.id.edtUssdOptions);
        this.radioGroupRepeatUSSD = (RadioGroup) findViewById(R.id.radioGroupRepeatUSSD);
        this.radioGroupSIM = (RadioGroup) findViewById(R.id.radioGroupSIM);
        this.radioRepeating = (RadioButton) findViewById(R.id.radioRepeating);
        this.radioNoRepeating = (RadioButton) findViewById(R.id.radioNoRepeating);
        this.txtRepeatingInterval = (TextView) findViewById(R.id.txtRepeatingInterval);
        this.radioSIM1 = (RadioButton) findViewById(R.id.radioSIM1);
        this.radioSIM2 = (RadioButton) findViewById(R.id.radioSIM2);
        this.btnSelectTime = (Button) findViewById(R.id.btnSelectTime);
        this.layout_defaultsim = (LinearLayout) findViewById(R.id.layout_defaultsim);
        this.btnSave = (Button) findViewById(R.id.btnSave);
        if (!this.sm.isDualSim()) {
            this.layout_defaultsim.setVisibility(8);
        }
        registerEventListeners();
    }

    private void registerEventListeners() {
        this.btnSave.setOnClickListener(this);
        this.btnSelectTime.setOnClickListener(this);
        this.radioGroupSIM.setOnCheckedChangeListener(this);
        this.radioGroupRepeatUSSD.setOnCheckedChangeListener(this);
    }

    private boolean verifyInputField(String ussdName, String ussdDesc, String ussdCode, String ussdOptions, String ussdScheduledDate, boolean isSIM1Checked, boolean isSIM2Checked, boolean isUssdRepeatingChecked, boolean isUssdNotRepeatingChecked) {
        if (ussdName.isEmpty()) {
            Toast.makeText(this, getString(R.string.enter_name), 0).show();
            return false;
        }
        if (ussdDesc.isEmpty()) {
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
        if (ussdScheduledDate.isEmpty()) {
            Toast.makeText(this, getString(R.string.choose_date), 0).show();
            return false;
        }
        if (Long.parseLong(ussdScheduledDate) <= System.currentTimeMillis()) {
            Toast.makeText(this, getString(R.string.select_future_date), 0).show();
            return false;
        }
        if (this.sm.isDualSim() && !isSIM1Checked && !isSIM2Checked) {
            Toast.makeText(this, getString(R.string.select_default_sim), 0).show();
            return false;
        }
        if (isUssdRepeatingChecked || isUssdNotRepeatingChecked) {
            return true;
        }
        Toast.makeText(this, getString(R.string.select_repeating), 0).show();
        return false;
    }

    private void successDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.message));
        builder.setMessage(getString(R.string.short_code_saved));
        builder.setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.addussd.AddScheduledUSSDActivity.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                AddScheduledUSSDActivity.this.clearFields();
                AddScheduledUSSDActivity.this.finish();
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
        this.radioGroupRepeatUSSD.clearCheck();
        this.radioGroupSIM.clearCheck();
        this.btnSelectTime.setText(getString(R.string.select_time));
        this.ussdScheduledDate = "";
    }

    private void chooseDateTime() {
        Calendar calendar = Calendar.getInstance();
        this.calendar = calendar;
        this.datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() { // from class: com.jbntech.automatu.ui.addussd.AddScheduledUSSDActivity.2
            @Override // android.app.DatePickerDialog.OnDateSetListener
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                Calendar calendar2 = Calendar.getInstance();
                calendar2.set(year, month, dayOfMonth, 0, 0, 0);
                calendar2.set(Calendar.MILLISECOND, 0);
                Calendar today = Calendar.getInstance();
                today.set(Calendar.HOUR_OF_DAY, 0);
                today.set(Calendar.MINUTE, 0);
                today.set(Calendar.SECOND, 0);
                today.set(Calendar.MILLISECOND, 0);
                if (!calendar2.before(today)) {
                    AddScheduledUSSDActivity.this.cYear = year;
                    AddScheduledUSSDActivity.this.cMonth = month;
                    AddScheduledUSSDActivity.this.cDayOfMonth = dayOfMonth;
                    AddScheduledUSSDActivity.this.timePickerDialog.show();
                    return;
                }
                AddScheduledUSSDActivity addScheduledUSSDActivity = AddScheduledUSSDActivity.this;
                Toast.makeText(addScheduledUSSDActivity, addScheduledUSSDActivity.getString(R.string.select_future_date), 0).show();
            }
        }, calendar.get(1), this.calendar.get(2), this.calendar.get(5));
        this.timePickerDialog = new TimePickerDialog(this, new TimePickerDialog.OnTimeSetListener() { // from class: com.jbntech.automatu.ui.addussd.AddScheduledUSSDActivity.3
            @Override // android.app.TimePickerDialog.OnTimeSetListener
            public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                AddScheduledUSSDActivity.this.calendar.set(AddScheduledUSSDActivity.this.cYear, AddScheduledUSSDActivity.this.cMonth, AddScheduledUSSDActivity.this.cDayOfMonth, hourOfDay, minute);
                Log.d("Selected_Date: ", "Time: " + AddScheduledUSSDActivity.this.calendar.getTime() + " TimeMill: " + AddScheduledUSSDActivity.this.calendar.getTimeInMillis());
                AddScheduledUSSDActivity addScheduledUSSDActivity = AddScheduledUSSDActivity.this;
                addScheduledUSSDActivity.ussdScheduledDate = String.valueOf(addScheduledUSSDActivity.calendar.getTimeInMillis());
                AddScheduledUSSDActivity.this.btnSelectTime.setText(new SimpleDateFormat("EEE dd MMM, yyyy. hh:mm a", Locale.ENGLISH).format(AddScheduledUSSDActivity.this.calendar.getTime()));
            }
        }, 11, 12, false);
        this.datePickerDialog.show();
        this.datePickerDialog.setCancelable(false);
    }

    private void repeatingDialogList() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(getString(R.string.daily));
        arrayList.add(getString(R.string.weekly));
        arrayList.add(getString(R.string.monthly));
        final ArrayAdapter arrayAdapter = new ArrayAdapter(this, android.R.layout.simple_list_item_1, arrayList);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View viewInflate = View.inflate(this, R.layout.layout_list_view, null);
        ListView listView = (ListView) viewInflate.findViewById(R.id.listView);
        listView.setAdapter((ListAdapter) arrayAdapter);
        builder.setView(viewInflate);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.jbntech.automatu.ui.addussd.AddScheduledUSSDActivity.4
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    AddScheduledUSSDActivity.this.selectedRepeatingInterval = arrayAdapter.getItem(position).toString();
                    AddScheduledUSSDActivity.REPEATING_INTERVAL = CustomMethods.TIME_DAILY;
                }
                if (position == 1) {
                    AddScheduledUSSDActivity.this.selectedRepeatingInterval = arrayAdapter.getItem(position).toString();
                    AddScheduledUSSDActivity.REPEATING_INTERVAL = CustomMethods.TIME_WEEKLY;
                }
                if (position == 2) {
                    AddScheduledUSSDActivity.this.selectedRepeatingInterval = arrayAdapter.getItem(position).toString();
                    AddScheduledUSSDActivity.REPEATING_INTERVAL = CustomMethods.TIME_MONTHLY;
                }
                AddScheduledUSSDActivity.this.txtRepeatingInterval.setText(AddScheduledUSSDActivity.this.selectedRepeatingInterval);
                AddScheduledUSSDActivity.this.repeatingListDialog.dismiss();
            }
        });
        builder.setTitle(getString(R.string.select_interval));
        builder.setPositiveButton(getString(R.string.cancel), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.addussd.AddScheduledUSSDActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                AddScheduledUSSDActivity.this.radioGroupRepeatUSSD.clearCheck();
            }
        });
        builder.setCancelable(false);
        AlertDialog alertDialogCreate = builder.create();
        this.repeatingListDialog = alertDialogCreate;
        alertDialogCreate.show();
    }

    private void setScheduledAlarm(int scheduleId) {
        Log.d("Alarm", "Alarm started");
        Intent intent = new Intent(this, (Class<?>) ScheduledUSSDOngoingNotificationService.class);
        intent.putExtra("scheduleId", scheduleId);
        intent.putExtra("repeatingInterval", REPEATING_INTERVAL);
        intent.putExtra("ussdRepeating", this.ussd_repeating);
        intent.putExtra("scheduledTime", this.calendar.getTimeInMillis());
        sendBroadcast(intent);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        AddScheduledUSSDActivity addScheduledUSSDActivity;
        if (v == this.btnSave) {
            this.ussdName = this.edtUssdName.getText().toString().trim();
            this.ussdDesc = this.edtUssdDesc.getText().toString().trim();
            this.ussdCode = this.edtUssdCode.getText().toString().trim();
            this.ussdOptions = this.edtUssdOptions.getText().toString().trim();
            addScheduledUSSDActivity = this;
            if (!addScheduledUSSDActivity.verifyInputField(this.ussdName, this.ussdDesc, this.ussdCode, this.ussdOptions, this.ussdScheduledDate, this.radioSIM1.isChecked(), this.radioSIM2.isChecked(), this.radioRepeating.isChecked(), this.radioNoRepeating.isChecked())) {
                return;
            }
            ScheduledUssdEntity scheduledUssdEntity = new ScheduledUssdEntity();
            scheduledUssdEntity.setUssdName(addScheduledUSSDActivity.ussdName);
            scheduledUssdEntity.setUssdDescription(addScheduledUSSDActivity.ussdDesc);
            scheduledUssdEntity.setUssdShortCode(addScheduledUSSDActivity.ussdCode);
            scheduledUssdEntity.setUssdOptions(addScheduledUSSDActivity.ussdOptions);
            scheduledUssdEntity.setScheduledDate(addScheduledUSSDActivity.ussdScheduledDate);
            scheduledUssdEntity.setNextScheduledDate(addScheduledUSSDActivity.ussdScheduledDate);
            scheduledUssdEntity.setRepeating(addScheduledUSSDActivity.ussd_repeating);
            scheduledUssdEntity.setRepeatingInterval(addScheduledUSSDActivity.selectedRepeatingInterval);
            scheduledUssdEntity.setDefaultSim(addScheduledUSSDActivity.ussdDefaultSim);
            if (!addScheduledUSSDActivity.updateActivity) {
                ArrayList arrayList = new ArrayList();
                arrayList.add(scheduledUssdEntity);
                ScheduledUssdEntity inserted = addScheduledUSSDActivity.ussdDataViewModel.insertScheduledUssdAndGet(arrayList);
                addScheduledUSSDActivity.ussdId = String.valueOf(inserted.getId());
            } else {
                scheduledUssdEntity.setId(Integer.parseInt(addScheduledUSSDActivity.ussdId));
                addScheduledUSSDActivity.ussdDataViewModel.updateScheduledUssd(scheduledUssdEntity);
                addScheduledUSSDActivity.customMethods.cancelSpecificAlarm(Integer.parseInt(addScheduledUSSDActivity.ussdId));
            }
            setScheduledAlarm(Integer.parseInt(addScheduledUSSDActivity.ussdId));
            successDialog();
        } else {
            addScheduledUSSDActivity = this;
        }
        if (v == addScheduledUSSDActivity.btnSelectTime) {
            chooseDateTime();
        }
    }

    @Override // android.widget.RadioGroup.OnCheckedChangeListener
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        if (group == this.radioGroupRepeatUSSD) {
            if (this.radioNoRepeating.isChecked()) {
                this.ussd_repeating = 0;
                this.txtRepeatingInterval.setText("");
            }
            if (this.radioRepeating.isChecked()) {
                this.ussd_repeating = 1;
                repeatingDialogList();
            }
        }
        if (group == this.radioGroupSIM) {
            if (this.radioSIM1.isChecked()) {
                this.ussdDefaultSim = 0;
            }
            if (this.radioSIM2.isChecked()) {
                this.ussdDefaultSim = 1;
            }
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

    private void getUpdateParams() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            this.ussdId = extras.getString("ussdId");
            this.ussdName = extras.getString("ussdName");
            this.ussdDesc = extras.getString("ussdDesc");
            this.ussdCode = extras.getString("ussdCode");
            this.ussdOptions = extras.getString("ussdOptions");
            this.ussdScheduledDate = extras.getString("ussdScheduledDate");
            this.ussd_repeating = extras.getInt("ussdRepeating");
            this.selectedRepeatingInterval = extras.getString("ussdRepeatingInterval");
            this.ussdDefaultSim = extras.getInt("ussdDefaultSim");
            this.updateActivity = extras.getBoolean("updateActivity");
            this.edtUssdName.setText(this.ussdName);
            this.edtUssdDesc.setText(this.ussdDesc);
            this.edtUssdCode.setText(this.ussdCode);
            this.edtUssdOptions.setText(this.ussdOptions);
            if (this.ussd_repeating == 0) {
                this.radioNoRepeating.toggle();
            }
            if (this.ussd_repeating == 1) {
                this.radioRepeating.toggle();
                this.txtRepeatingInterval.setText(this.selectedRepeatingInterval);
            }
            if (this.sm.isDualSim()) {
                if (this.ussdDefaultSim == 0) {
                    this.radioSIM1.toggle();
                }
                if (this.ussdDefaultSim == 1) {
                    this.radioSIM2.toggle();
                }
            }
            long j = Long.parseLong(this.ussdScheduledDate);
            this.calendar.setTimeInMillis(j);
            Date date = new Date(j);
            this.btnSelectTime.setText(new SimpleDateFormat("EEE dd MMM, yyyy. hh:mm a", Locale.ENGLISH).format(date));
        }
    }

    private void allowSchedulingAlarmDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.alarm_permission_title));
        builder.setMessage(getString(R.string.allow_alarm_permission));
        builder.setPositiveButton(getString(R.string.turn_on), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.addussd.AddScheduledUSSDActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                AddScheduledUSSDActivity.this.startActivity(new Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM"));
            }
        });
        builder.setNegativeButton(getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        builder.create().show();
    }
}
