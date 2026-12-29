package com.jbntech.automatu.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.jbntech.automatu.R;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.repository.ScheduledUssdRepository;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import com.jbntech.automatu.ui.addussd.AddScheduledUSSDActivity;
import com.jbntech.automatu.util.SessionManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class AdapterScheduledUSSD extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private AlertDialog.Builder alertDialog;
    private final Context context;
    private final CustomMethods customMethods;
    private List<ScheduledUssdEntity> data;
    private LayoutInflater inflater;
    private final SessionManager sm;

    public AdapterScheduledUSSD(Context context, List<ScheduledUssdEntity> data) {
        new ArrayList();
        this.context = context;
        this.data = data;
        this.customMethods = new CustomMethods(context);
        this.sm = new SessionManager(context);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(this.context).inflate(R.layout.adapter_scheduled_ussd, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        final MyViewHolder myViewHolder = (MyViewHolder) holder;
        ScheduledUssdEntity scheduledUssdEntity = this.data.get(position);
        myViewHolder.txtUssdId.setText(String.valueOf(scheduledUssdEntity.getId()));
        myViewHolder.txtUssdName.setText(scheduledUssdEntity.getUssdName());
        myViewHolder.txtUssdDesc.setText(scheduledUssdEntity.getUssdDescription());
        myViewHolder.txtUssdCode.setText(scheduledUssdEntity.getUssdShortCode());
        myViewHolder.txtUssdOptions.setText(scheduledUssdEntity.getUssdOptions());
        myViewHolder.txtUssdScheduleRepeating.setText(String.valueOf(scheduledUssdEntity.getRepeating()));
        myViewHolder.txtUssdScheduleRepeatingInterval.setText(scheduledUssdEntity.getRepeatingInterval());
        myViewHolder.txtUssdScheduleDefaultSim.setText(String.valueOf(scheduledUssdEntity.getDefaultSim()));
        myViewHolder.txtUssdScheduleDate.setText(scheduledUssdEntity.getScheduledDate());
        myViewHolder.txtUssdNextScheduleDate.setText(scheduledUssdEntity.getNextScheduledDate());
        String scheduledDate = scheduledUssdEntity.getScheduledDate();
        String strValueOf = String.valueOf(scheduledUssdEntity.getRepeating());
        if (strValueOf.equals("1")) {
            myViewHolder.txtScheduleStatus.setText(this.context.getString(R.string.repeats) + scheduledUssdEntity.getRepeatingInterval());
        } else if (strValueOf.equals("0")) {
            Calendar calendar = Calendar.getInstance();
            Date date = new Date(Long.parseLong(scheduledDate));
            calendar.setTime(date);
            if (date.before(new Date(System.currentTimeMillis()))) {
                myViewHolder.txtScheduleStatus.setText(this.context.getString(R.string.done));
                myViewHolder.txtScheduleStatus.setTextColor(this.context.getColor(R.color.red));
            } else {
                myViewHolder.txtScheduleStatus.setText(this.context.getString(R.string.pending));
                myViewHolder.txtScheduleStatus.setTextColor(this.context.getColor(R.color.darker_green));
            }
        }
        myViewHolder.relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterScheduledUSSD.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AdapterScheduledUSSD.this.bottomSheetMenuDialog(myViewHolder.txtUssdId.getText().toString(), myViewHolder.txtUssdName.getText().toString(), myViewHolder.txtUssdDesc.getText().toString(), myViewHolder.txtUssdCode.getText().toString(), myViewHolder.txtUssdOptions.getText().toString(), myViewHolder.txtUssdScheduleDate.getText().toString(), myViewHolder.txtUssdNextScheduleDate.getText().toString(), myViewHolder.txtUssdScheduleRepeating.getText().toString(), myViewHolder.txtUssdScheduleRepeatingInterval.getText().toString(), myViewHolder.txtUssdScheduleDefaultSim.getText().toString(), Integer.valueOf(myViewHolder.getAdapterPosition()));
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.data.size();
    }

    private static class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMoreOptions;
        MaterialCardView relativeLayout;
        TextView txtScheduleStatus;
        TextView txtUssdCode;
        TextView txtUssdDesc;
        TextView txtUssdId;
        TextView txtUssdName;
        TextView txtUssdNextScheduleDate;
        TextView txtUssdOptions;
        TextView txtUssdScheduleDate;
        TextView txtUssdScheduleDefaultSim;
        TextView txtUssdScheduleRepeating;
        TextView txtUssdScheduleRepeatingInterval;

        public MyViewHolder(View itemView) {
            super(itemView);
            this.txtUssdId = (TextView) itemView.findViewById(R.id.txtUssdId);
            this.txtUssdName = (TextView) itemView.findViewById(R.id.txtUssdName);
            this.txtUssdDesc = (TextView) itemView.findViewById(R.id.txtUssdDesc);
            this.txtUssdCode = (TextView) itemView.findViewById(R.id.txtUssdCode);
            this.txtUssdOptions = (TextView) itemView.findViewById(R.id.txtUssdOptions);
            this.txtScheduleStatus = (TextView) itemView.findViewById(R.id.txtScheduleStatus);
            this.txtUssdScheduleDate = (TextView) itemView.findViewById(R.id.txtUssdScheduleDate);
            this.txtUssdNextScheduleDate = (TextView) itemView.findViewById(R.id.txtUssdNextScheduleDate);
            this.txtUssdScheduleRepeating = (TextView) itemView.findViewById(R.id.txtUssdScheduleRepeating);
            this.txtUssdScheduleRepeatingInterval = (TextView) itemView.findViewById(R.id.txtUssdScheduleRepeatingInterval);
            this.txtUssdScheduleDefaultSim = (TextView) itemView.findViewById(R.id.txtUssdScheduleDefaultSim);
            this.relativeLayout = (MaterialCardView) itemView.findViewById(R.id.relativeLayout);
            this.imgMoreOptions = (ImageView) itemView.findViewById(R.id.imgMoreOptions);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void bottomSheetMenuDialog(final String ussdId, final String ussdName, final String ussdDescription, final String ussdCode, final String ussdOptions, String ussdDate, final String ussdNextScheduledDate, final String ussdRepeating, final String ussdRepeatingInterval, final String ussdScheduleDefaultSim, final Integer selectedItemPosition) {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this.context);
        View viewInflate = LayoutInflater.from(this.context).inflate(R.layout.layout_scheduledussd_detail, (ViewGroup) null);
        bottomSheetDialog.setContentView(viewInflate);
        TextView textView = (TextView) viewInflate.findViewById(R.id.txtUssdName);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.txtUssdDesc);
        TextView textView3 = (TextView) viewInflate.findViewById(R.id.txtUssdCode);
        TextView textView4 = (TextView) viewInflate.findViewById(R.id.txtUssdOptions);
        TextView textView5 = (TextView) viewInflate.findViewById(R.id.txtUssdScheduleDate);
        TextView textView6 = (TextView) viewInflate.findViewById(R.id.txtUssdNextScheduleDate);
        LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.layoutNextScheduleDate);
        Button button = (Button) viewInflate.findViewById(R.id.btnUpdate);
        Button button2 = (Button) viewInflate.findViewById(R.id.btnDelete);
        textView.setText(ussdName);
        textView2.setText(ussdDescription);
        textView3.setText(ussdCode);
        textView4.setText(ussdOptions);
        Date date = new Date(Long.parseLong(ussdNextScheduledDate));
        Date date2 = new Date(Long.parseLong(ussdDate));
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("EEE MMM dd, yyyy. hh:mm a", Locale.getDefault());
        SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        SimpleDateFormat simpleDateFormat3 = new SimpleDateFormat("EEE dd, hh:mm a", Locale.getDefault());
        SimpleDateFormat simpleDateFormat4 = new SimpleDateFormat("EEE dd MMM, hh:mm a", Locale.getDefault());
        if (ussdRepeating.equals("0")) {
            textView5.setText(this.context.getString(R.string.scheduled) + simpleDateFormat.format(date2));
            textView6.setText("");
            linearLayout.setVisibility(8);
        } else if (ussdRepeating.equals("1")) {
            if (ussdRepeatingInterval.equalsIgnoreCase(this.context.getString(R.string.daily))) {
                textView5.setText(this.context.getString(R.string.scheduled) + ussdRepeatingInterval + this.context.getString(R.string.at) + simpleDateFormat2.format(date2));
                textView6.setText(this.context.getString(R.string.repeats) + this.context.getString(R.string.on) + simpleDateFormat2.format(date));
            } else if (ussdRepeatingInterval.equalsIgnoreCase(this.context.getString(R.string.weekly))) {
                textView5.setText(this.context.getString(R.string.scheduled) + ussdRepeatingInterval + this.context.getString(R.string.on) + simpleDateFormat3.format(date2));
                textView6.setText(this.context.getString(R.string.repeats) + this.context.getString(R.string.on) + simpleDateFormat3.format(date));
            } else if (ussdRepeatingInterval.equalsIgnoreCase(this.context.getString(R.string.monthly))) {
                textView5.setText(this.context.getString(R.string.scheduled) + ussdRepeatingInterval + this.context.getString(R.string.on) + simpleDateFormat4.format(date2));
                textView6.setText(this.context.getString(R.string.repeats) + this.context.getString(R.string.on) + simpleDateFormat4.format(date));
            }
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterScheduledUSSD.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AdapterScheduledUSSD.this.sendUpdateParams(ussdId, ussdName, ussdDescription, ussdCode, ussdOptions, ussdNextScheduledDate, ussdRepeating, ussdRepeatingInterval, ussdScheduleDefaultSim);
                bottomSheetDialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterScheduledUSSD.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AdapterScheduledUSSD.this.deleteUSSDCode(ussdId, selectedItemPosition);
                bottomSheetDialog.dismiss();
            }
        });
        bottomSheetDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteUSSDCode(final String ussdId, final Integer selectedItemPosition) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        this.alertDialog = builder;
        builder.setTitle(this.context.getString(R.string.warning));
        this.alertDialog.setMessage(this.context.getString(R.string.delete_confirm));
        this.alertDialog.setPositiveButton(this.context.getString(R.string.delete), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterScheduledUSSD.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new ScheduledUssdRepository().deleteOne(Integer.parseInt(ussdId));
                Toast.makeText(AdapterScheduledUSSD.this.context, AdapterScheduledUSSD.this.context.getString(R.string.deleted), 0).show();
                AdapterScheduledUSSD.this.data.remove(selectedItemPosition);
                AdapterScheduledUSSD.this.notifyItemRemoved(selectedItemPosition.intValue());
                AdapterScheduledUSSD.this.customMethods.cancelSpecificAlarm(Integer.parseInt(ussdId));
            }
        });
        this.alertDialog.setNegativeButton(this.context.getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        this.alertDialog.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendUpdateParams(String ussdId, String ussdName, String ussdDescription, String ussdCode, String ussdOptions, String ussdNextScheduledDate, String ussdRepeating, String ussdRepeatingInterval, String ussdScheduleDefaultSim) {
        Intent intent = new Intent(this.context, (Class<?>) AddScheduledUSSDActivity.class);
        intent.putExtra("ussdId", ussdId);
        intent.putExtra("ussdName", ussdName);
        intent.putExtra("ussdDesc", ussdDescription);
        intent.putExtra("ussdCode", ussdCode);
        intent.putExtra("ussdOptions", ussdOptions);
        intent.putExtra("ussdScheduledDate", ussdNextScheduledDate);
        intent.putExtra("ussdRepeating", Integer.valueOf(ussdRepeating));
        intent.putExtra("ussdRepeatingInterval", ussdRepeatingInterval);
        intent.putExtra("ussdDefaultSim", Integer.valueOf(ussdScheduleDefaultSim));
        intent.putExtra("updateActivity", true);
        this.context.startActivity(intent);
    }
}
