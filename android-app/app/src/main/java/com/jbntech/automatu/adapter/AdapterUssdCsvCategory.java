package com.jbntech.automatu.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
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
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.jbntech.automatu.R;
import com.jbntech.automatu.dto.IconMenuDto;
import com.jbntech.automatu.repository.SingleCsvUssdCategoryRepository;
import com.jbntech.automatu.room.entities.SingleUssdCsvCategoryEntity;
import com.jbntech.automatu.ui.UploadedUssdCsvCodesActivity;
import com.jbntech.automatu.ui.addussd.AddUssdExcelCategoryActivity;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class AdapterUssdCsvCategory extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private AlertDialog.Builder alertDialog;
    private final Context context;
    private List<SingleUssdCsvCategoryEntity> data;

    public AdapterUssdCsvCategory(Context context, List<SingleUssdCsvCategoryEntity> data) {
        this.context = context;
        this.data = data;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(this.context).inflate(R.layout.adapter_single_csv_ussd_category, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, int position) {
        MyViewHolder myViewHolder = (MyViewHolder) holder;
        final SingleUssdCsvCategoryEntity singleUssdCsvCategoryEntity = this.data.get(position);
        int defaultSim = singleUssdCsvCategoryEntity.getDefaultSim() + 1;
        myViewHolder.txtUssdCategoryName.setText(singleUssdCsvCategoryEntity.getCategoryName());
        myViewHolder.txtUssdCategoryDesc.setText(singleUssdCsvCategoryEntity.getCategoryDescription());
        myViewHolder.txtUssdDefaultSIM.setText("SIM " + defaultSim);
        myViewHolder.relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUssdCsvCategory.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Intent intent = new Intent(AdapterUssdCsvCategory.this.context, (Class<?>) UploadedUssdCsvCodesActivity.class);
                intent.putExtra("id", singleUssdCsvCategoryEntity.getId());
                AdapterUssdCsvCategory.this.context.startActivity(intent);
            }
        });
        myViewHolder.relativeLayout.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUssdCsvCategory.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                AdapterUssdCsvCategory.this.moreOptionsBottomSheetDialog(singleUssdCsvCategoryEntity.getId(), singleUssdCsvCategoryEntity.getCategoryName(), singleUssdCsvCategoryEntity.getCategoryDescription(), Integer.valueOf(holder.getBindingAdapterPosition()), singleUssdCsvCategoryEntity.getDefaultSim());
                return true;
            }
        });
        myViewHolder.imgMoreOptions.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUssdCsvCategory.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AdapterUssdCsvCategory.this.moreOptionsBottomSheetDialog(singleUssdCsvCategoryEntity.getId(), singleUssdCsvCategoryEntity.getCategoryName(), singleUssdCsvCategoryEntity.getCategoryDescription(), Integer.valueOf(holder.getBindingAdapterPosition()), singleUssdCsvCategoryEntity.getDefaultSim());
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
        TextView txtUssdCategoryDesc;
        TextView txtUssdCategoryName;
        TextView txtUssdDefaultSIM;

        public MyViewHolder(View itemView) {
            super(itemView);
            this.txtUssdCategoryName = (TextView) itemView.findViewById(R.id.txtUssdCategoryName);
            this.txtUssdCategoryDesc = (TextView) itemView.findViewById(R.id.txtUssdCategoryDesc);
            this.txtUssdDefaultSIM = (TextView) itemView.findViewById(R.id.txtUssdDefaultSIM);
            this.relativeLayout = (MaterialCardView) itemView.findViewById(R.id.relativeLayout);
            this.imgMoreOptions = (ImageView) itemView.findViewById(R.id.imgMoreOptions);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moreOptionsBottomSheetDialog(final String id, final String categoryName, final String categoryDescription, final Integer itemPosition, final int defaultSIM) {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this.context);
        ArrayList arrayList = new ArrayList();
        arrayList.add(new IconMenuDto(AppCompatResources.getDrawable(this.context, R.drawable.ic_edit_black_24dp), this.context.getString(R.string.update)));
        arrayList.add(new IconMenuDto(AppCompatResources.getDrawable(this.context, R.drawable.ic_delete_forever_black_24dp), this.context.getString(R.string.delete)));
        View viewInflate = View.inflate(this.context, R.layout.layout_list_view, null);
        ListView listView = (ListView) viewInflate.findViewById(R.id.listView);
        listView.setAdapter((ListAdapter) new IconTextMenuListAdapter(this.context, arrayList));
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUssdCsvCategory.4
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                if (i == 0) {
                    AdapterUssdCsvCategory.this.updateUssdCategory(id, categoryName, categoryDescription, defaultSIM);
                    bottomSheetDialog.dismiss();
                }
                if (i == 1) {
                    AdapterUssdCsvCategory.this.deleteUSSDCode(id, itemPosition);
                    bottomSheetDialog.dismiss();
                }
            }
        });
        bottomSheetDialog.setContentView(viewInflate);
        bottomSheetDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateUssdCategory(String id, String categoryName, String categoryDescription, int defaultSIM) {
        Intent intent = new Intent(this.context, (Class<?>) AddUssdExcelCategoryActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("categoryName", categoryName);
        intent.putExtra("categoryDescription", categoryDescription);
        intent.putExtra("defaultSIM", defaultSIM);
        this.context.startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteUSSDCode(final String id, final Integer itemPosition) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        this.alertDialog = builder;
        builder.setTitle(this.context.getString(R.string.warning));
        this.alertDialog.setMessage(this.context.getString(R.string.delete_confirm));
        this.alertDialog.setPositiveButton(this.context.getString(R.string.delete), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterUssdCsvCategory.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new SingleCsvUssdCategoryRepository().deleteOne(id);
                Toast.makeText(AdapterUssdCsvCategory.this.context, AdapterUssdCsvCategory.this.context.getString(R.string.deleted), 0).show();
                AdapterUssdCsvCategory.this.data.remove(itemPosition);
                AdapterUssdCsvCategory.this.notifyItemRemoved(itemPosition.intValue());
            }
        });
        this.alertDialog.setNegativeButton(this.context.getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        this.alertDialog.create().show();
    }
}
