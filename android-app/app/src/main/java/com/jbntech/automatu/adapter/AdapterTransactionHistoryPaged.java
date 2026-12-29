package com.jbntech.automatu.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.paging.PagedListAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.jbntech.automatu.R;
import com.jbntech.automatu.room.entities.TransactionHistoryEntity;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes3.dex */
public class AdapterTransactionHistoryPaged extends PagedListAdapter<TransactionHistoryEntity, AppViewHolder> {
    private static final DiffUtil.ItemCallback<TransactionHistoryEntity> DIFF_CALLBACK = new DiffUtil.ItemCallback<TransactionHistoryEntity>() { // from class: com.jbntech.automatu.adapter.AdapterTransactionHistoryPaged.1
        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areItemsTheSame(TransactionHistoryEntity oldItem, TransactionHistoryEntity newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override // androidx.recyclerview.widget.DiffUtil.ItemCallback
        public boolean areContentsTheSame(TransactionHistoryEntity oldItem, TransactionHistoryEntity newItem) {
            return oldItem.getId().equals(newItem.getId());
        }
    };
    private Context context;

    public AdapterTransactionHistoryPaged(Context context) {
        super(DIFF_CALLBACK);
        this.context = context;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public AppViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new AppViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_transaction_history, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(AppViewHolder holder, int position) {
        final TransactionHistoryEntity transactionHistoryEntityTransactionPosition = transactionPosition(position);
        holder.txtTransHistoryId.setText(String.valueOf(transactionHistoryEntityTransactionPosition.getId()));
        holder.txtTransHistoryMessage.setText(transactionHistoryEntityTransactionPosition.getMessage());
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(transactionHistoryEntityTransactionPosition.getCreatedAt());
            holder.txtTransHistoryTime.setText(new SimpleDateFormat("EEE MMM dd, yyyy. hh:mm a", Locale.getDefault()).format(date));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        holder.relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterTransactionHistoryPaged.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AdapterTransactionHistoryPaged adapterTransactionHistoryPaged = AdapterTransactionHistoryPaged.this;
                adapterTransactionHistoryPaged.showMessageDetails(adapterTransactionHistoryPaged.context, transactionHistoryEntityTransactionPosition.getMessage());
            }
        });
    }

    public TransactionHistoryEntity transactionPosition(int position) {
        return getItem(position);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showMessageDetails(Context context, String messageDetails) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(context.getString(R.string.message));
        builder.setMessage(messageDetails);
        builder.setPositiveButton(context.getString(R.string.ok), (DialogInterface.OnClickListener) null);
        builder.create().show();
    }
}
