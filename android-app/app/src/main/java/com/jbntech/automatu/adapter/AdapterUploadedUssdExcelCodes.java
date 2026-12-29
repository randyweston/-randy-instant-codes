package com.jbntech.automatu.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;
import androidx.paging.PagedListAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.jbntech.automatu.R;
import com.jbntech.automatu.dto.IconMenuDto;
import com.jbntech.automatu.repository.SingleCsvUssdCodesRepository;
import com.jbntech.automatu.room.entities.SingleUssdCsvCodesEntity;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class AdapterUploadedUssdExcelCodes extends PagedListAdapter<SingleUssdCsvCodesEntity, AppViewHolder> {
    private static final DiffUtil.ItemCallback<SingleUssdCsvCodesEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<SingleUssdCsvCodesEntity>() { // from class: com.jbntech.automatu.adapter.AdapterUploadedUssdExcelCodes.1
        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areItemsTheSame(SingleUssdCsvCodesEntity oldItem, SingleUssdCsvCodesEntity newItem) {
            return oldItem.getId().contentEquals(newItem.getId());
        }

        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areContentsTheSame(SingleUssdCsvCodesEntity oldItem, SingleUssdCsvCodesEntity newItem) {
            return oldItem.getId().contentEquals(newItem.getId());
        }
    };
    private AlertDialog.Builder alertDialog;
    private Context context;

    public AdapterUploadedUssdExcelCodes(Context context) {
        super(DIFF_CALLBACK);
        this.context = context;
    }

    public SingleUssdCsvCodesEntity excelCodesPosition(int position) {
        return getItem(position);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public AppViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new AppViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_uploaded_ussd_csv_codes, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final AppViewHolder holder, int position) {
        final SingleUssdCsvCodesEntity singleUssdCsvCodesEntityExcelCodesPosition = excelCodesPosition(position);
        holder.txtUssdName.setText(singleUssdCsvCodesEntityExcelCodesPosition.getUssdName());
        holder.txtUssdDesc.setText(singleUssdCsvCodesEntityExcelCodesPosition.getUssdDescription());
        holder.txtUssdCode.setText(singleUssdCsvCodesEntityExcelCodesPosition.getUssdShortCode());
        holder.txtUssdOptions.setText(singleUssdCsvCodesEntityExcelCodesPosition.getUssdOptions());
        holder.txtExecutionStatus.setText(singleUssdCsvCodesEntityExcelCodesPosition.getExecutionStatus());
        holder.txtExecutionTime.setText(formatTimestamp(singleUssdCsvCodesEntityExcelCodesPosition.getUpdatedAt().longValue()));
        setExecutionStatus(holder.txtExecutionStatus, singleUssdCsvCodesEntityExcelCodesPosition.getExecutionStatus());
        holder.relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUploadedUssdExcelCodes.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
            }
        });
        holder.relativeLayout.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUploadedUssdExcelCodes.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                AdapterUploadedUssdExcelCodes.this.moreOptionsBottomSheetDialog(singleUssdCsvCodesEntityExcelCodesPosition.getId(), singleUssdCsvCodesEntityExcelCodesPosition.getUssdName(), singleUssdCsvCodesEntityExcelCodesPosition.getUssdDescription(), singleUssdCsvCodesEntityExcelCodesPosition.getUssdOptions(), singleUssdCsvCodesEntityExcelCodesPosition.getUssdShortCode(), Integer.valueOf(holder.getAdapterPosition()));
                return true;
            }
        });
        holder.imgMoreOptions.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUploadedUssdExcelCodes.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AdapterUploadedUssdExcelCodes.this.moreOptionsBottomSheetDialog(singleUssdCsvCodesEntityExcelCodesPosition.getId(), singleUssdCsvCodesEntityExcelCodesPosition.getUssdName(), singleUssdCsvCodesEntityExcelCodesPosition.getUssdDescription(), singleUssdCsvCodesEntityExcelCodesPosition.getUssdOptions(), singleUssdCsvCodesEntityExcelCodesPosition.getUssdShortCode(), Integer.valueOf(holder.getAdapterPosition()));
            }
        });
    }

    public String formatTimestamp(long timestamp) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moreOptionsBottomSheetDialog(final String ussdId, final String ussdName, String ussdDescription, String ussdOptions, String ussdCode, final Integer itemPosition) {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this.context);
        ArrayList arrayList = new ArrayList();
        arrayList.add(new IconMenuDto(AppCompatResources.getDrawable(this.context, R.drawable.ic_history_dark_white_24dp), this.context.getString(R.string.reset_transaction_status)));
        arrayList.add(new IconMenuDto(AppCompatResources.getDrawable(this.context, R.drawable.ic_delete_forever_black_24dp), this.context.getString(R.string.delete)));
        View viewInflate = View.inflate(this.context, R.layout.layout_list_view, null);
        ListView listView = (ListView) viewInflate.findViewById(R.id.listView);
        listView.setAdapter((ListAdapter) new IconTextMenuListAdapter(this.context, arrayList));
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUploadedUssdExcelCodes.5
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                if (i == 0) {
                    AdapterUploadedUssdExcelCodes.this.resetUSSDCodeStatus(ussdId, itemPosition, ussdName);
                    bottomSheetDialog.dismiss();
                }
                if (i == 1) {
                    AdapterUploadedUssdExcelCodes.this.deleteUSSDCode(ussdId, itemPosition);
                    bottomSheetDialog.dismiss();
                }
            }
        });
        bottomSheetDialog.setContentView(viewInflate);
        bottomSheetDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetUSSDCodeStatus(final String ussdId, final Integer itemPosition, final String ussdName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        this.alertDialog = builder;
        builder.setTitle(this.context.getString(R.string.reset_transaction_status));
        this.alertDialog.setMessage(this.context.getString(R.string.reset_code_status_info));
        this.alertDialog.setPositiveButton(this.context.getString(R.string.reset), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUploadedUssdExcelCodes.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new SingleCsvUssdCodesRepository().updateOneStatusById(ussdId, AdapterUploadedUssdExcelCodes.this.context.getString(R.string.pending).toLowerCase(Locale.ROOT));
                Toast.makeText(AdapterUploadedUssdExcelCodes.this.context, AdapterUploadedUssdExcelCodes.this.context.getString(R.string.success), 0).show();
            }
        });
        this.alertDialog.setNegativeButton(this.context.getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        this.alertDialog.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteUSSDCode(final String ussdId, final Integer itemPosition) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        this.alertDialog = builder;
        builder.setTitle(this.context.getString(R.string.warning));
        this.alertDialog.setMessage(this.context.getString(R.string.delete_confirm));
        this.alertDialog.setPositiveButton(this.context.getString(R.string.delete), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUploadedUssdExcelCodes.7
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new SingleCsvUssdCodesRepository().deleteOne(ussdId);
                Toast.makeText(AdapterUploadedUssdExcelCodes.this.context, AdapterUploadedUssdExcelCodes.this.context.getString(R.string.deleted), 0).show();
            }
        });
        this.alertDialog.setNegativeButton(this.context.getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        this.alertDialog.create().show();
    }

    public void setExecutionStatus(TextView statusText, String status) {
        if (status.toLowerCase(Locale.ROOT).contentEquals(this.context.getString(R.string.success).toLowerCase(Locale.ROOT))) {
            statusText.setText(this.context.getString(R.string.success).toLowerCase(Locale.ROOT));
            statusText.setBackgroundResource(R.drawable.success_status_background);
            statusText.setTextColor(ContextCompat.getColor(this.context, R.color.success_text_color));
            statusText.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_check_circle_black_12dp, 0, 0, 0);
            return;
        }
        if (status.toLowerCase(Locale.ROOT).contentEquals(this.context.getString(R.string.pending).toLowerCase(Locale.ROOT))) {
            statusText.setText(this.context.getString(R.string.pending).toLowerCase(Locale.ROOT));
            statusText.setBackgroundResource(R.drawable.pending_status_background);
            statusText.setTextColor(ContextCompat.getColor(this.context, R.color.pending_text_color));
            statusText.setCompoundDrawablesWithIntrinsicBounds(R.drawable.outline_pending_actions_24, 0, 0, 0);
            return;
        }
        if (status.toLowerCase(Locale.ROOT).contentEquals(this.context.getString(R.string.failed).toLowerCase(Locale.ROOT))) {
            statusText.setText(this.context.getString(R.string.failed).toLowerCase(Locale.ROOT));
            statusText.setBackgroundResource(R.drawable.failed_status_background);
            statusText.setTextColor(ContextCompat.getColor(this.context, R.color.delete_red));
            statusText.setCompoundDrawablesWithIntrinsicBounds(R.drawable.outline_info_12, 0, 0, 0);
            return;
        }
        statusText.setText(status.toLowerCase(Locale.ROOT));
        statusText.setBackgroundResource(R.drawable.pending_status_background);
        statusText.setTextColor(ContextCompat.getColor(this.context, R.color.pending_text_color));
        statusText.setCompoundDrawablesWithIntrinsicBounds(R.drawable.outline_pending_actions_24, 0, 0, 0);
    }
}
