package com.jbntech.automatu.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.paging.PagedListAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.jbntech.automatu.R;
import com.jbntech.automatu.repository.NoticesRepository;
import com.jbntech.automatu.room.entities.NoticesEntity;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.logging.Logger;

/* JADX INFO: loaded from: classes3.dex */
public class AdapterNoticesPaged extends PagedListAdapter<NoticesEntity, AppViewHolder> {
    private static final DiffUtil.ItemCallback<NoticesEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<NoticesEntity>() { // from class: com.jbntech.automatu.adapter.AdapterNoticesPaged.1
        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areItemsTheSame(NoticesEntity oldItem, NoticesEntity newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areContentsTheSame(NoticesEntity oldItem, NoticesEntity newItem) {
            return oldItem.getId().equals(newItem.getId());
        }
    };
    Logger NOTICE_LOGGER;
    private Context context;

    public AdapterNoticesPaged(Context context) {
        super(DIFF_CALLBACK);
        this.NOTICE_LOGGER = Logger.getLogger(AdapterNoticesPaged.class.getName());
        this.context = context;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public AppViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new AppViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_notice, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(AppViewHolder holder, int position) {
        final NoticesEntity noticesEntityNoticesPosition = noticesPosition(position);
        holder.txtTransHistoryId.setText(String.valueOf(noticesEntityNoticesPosition.getId()));
        holder.txtTransHistoryMessage.setText(noticesEntityNoticesPosition.getMessage());
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(noticesEntityNoticesPosition.getCreatedAt());
            holder.txtTransHistoryTime.setText(new SimpleDateFormat("EEE MMM dd, yyyy. hh:mm a", Locale.getDefault()).format(date));
        } catch (ParseException e) {
            Log.d(String.valueOf(this.NOTICE_LOGGER), e.toString());
        }
        holder.relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterNoticesPaged.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AdapterNoticesPaged.this.showMessageDetails(noticesEntityNoticesPosition.getMessage());
            }
        });
        View deleteButton = holder.itemView.findViewById(R.id.btnDeleteNotice);
        deleteButton.setOnClickListener(v -> new AlertDialog.Builder(this.context)
                .setTitle(R.string.delete_notification)
                .setMessage(R.string.delete_notification_confirmation)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    Long noticeId = noticesEntityNoticesPosition.getId();
                    if (noticeId != null) {
                        new NoticesRepository().deleteOne(noticeId);
                    }
                })
                .show());
    }

    private NoticesEntity noticesPosition(int position) {
        return getItem(position);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showMessageDetails(String messageDetails) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        builder.setTitle(this.context.getString(R.string.message));
        builder.setMessage(messageDetails);
        builder.setPositiveButton(this.context.getString(R.string.ok), (DialogInterface.OnClickListener) null);
        builder.create().show();
    }
}
