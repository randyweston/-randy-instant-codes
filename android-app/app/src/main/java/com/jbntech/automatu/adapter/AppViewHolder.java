package com.jbntech.automatu.adapter;

import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.jbntech.automatu.R;

final class AppViewHolder extends RecyclerView.ViewHolder {
    final View relativeLayout;
    final TextView txtTransHistoryId;
    final TextView txtTransHistoryMessage;
    final TextView txtTransHistoryTime;
    final TextView txtUssdName;
    final TextView txtUssdDesc;
    final TextView txtUssdCode;
    final TextView txtUssdOptions;
    final TextView txtExecutionStatus;
    final TextView txtExecutionTime;
    final ImageView imgMoreOptions;

    AppViewHolder(View itemView) {
        super(itemView);
        relativeLayout = itemView.findViewById(R.id.relativeLayout);
        txtTransHistoryId = itemView.findViewById(R.id.txtTransHistoryId);
        txtTransHistoryMessage = itemView.findViewById(R.id.txtTransHistoryMessage);
        txtTransHistoryTime = itemView.findViewById(R.id.txtTransHistoryTime);
        txtUssdName = itemView.findViewById(R.id.txtUssdName);
        txtUssdDesc = itemView.findViewById(R.id.txtUssdDesc);
        txtUssdCode = itemView.findViewById(R.id.txtUssdCode);
        txtUssdOptions = itemView.findViewById(R.id.txtUssdOptions);
        txtExecutionStatus = itemView.findViewById(R.id.txtExecutionStatus);
        txtExecutionTime = itemView.findViewById(R.id.txtExecutionTime);
        imgMoreOptions = itemView.findViewById(R.id.imgMoreOptions);
    }
}
