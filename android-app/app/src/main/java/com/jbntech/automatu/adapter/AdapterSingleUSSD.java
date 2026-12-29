package com.jbntech.automatu.adapter;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.jbntech.automatu.R;
import com.jbntech.automatu.constants.TransactionExecutionStatus;
import com.jbntech.automatu.dto.IconMenuDto;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.listeners.USSDExecutionStatusListener;
import com.jbntech.automatu.repository.SingleUssdRepository;
import com.jbntech.automatu.room.entities.SingleUssdEntity;
import com.jbntech.automatu.ui.addussd.AddSingleUSSDActivity;
import com.jbntech.automatu.ussd.UssdInteractions;
import com.jbntech.automatu.util.DynamicPlaceholder;
import com.jbntech.automatu.util.SessionManager;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.PublishSubject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes3.dex */
public class AdapterSingleUSSD extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int MAX_EXECUTIONS = 10_000;
    private static final int VIEW_TYPE_GRID = 0;
    private static final int VIEW_TYPE_LIST = 1;
    private static String replacedUssdOptions = "";
    private int COUNT;
    int NO_OF_EXECUTIONS;
    private AlertDialog.Builder alertDialog;
    private final Context context;
    private final CustomMethods customMethods;
    private List<SingleUssdEntity> data;
    private AlertDialog dialog;
    private LayoutInflater inflater;
    private boolean isCodePreviewExpanded;
    private boolean isGridView;
    boolean isOneTimeExecution;
    private String originalUssdOptions;
    private final SessionManager sm;
    private PublishSubject<HashMap<String, Object>> transactionExecutionSubject;
    private String ussdCode;
    int ussdId;
    private final UssdInteractions ussdInteractions;
    private String ussdName;

    public AdapterSingleUSSD(Context context, List<SingleUssdEntity> data, PublishSubject<HashMap<String, Object>> transactionExecutionSubject) {
        new ArrayList();
        this.COUNT = 0;
        this.NO_OF_EXECUTIONS = 1;
        this.isOneTimeExecution = true;
        this.ussdCode = "";
        this.originalUssdOptions = "";
        this.ussdName = "";
        this.ussdId = 0;
        this.isGridView = false;
        this.isCodePreviewExpanded = true;
        this.context = context;
        this.data = data;
        this.customMethods = new CustomMethods(context);
        this.ussdInteractions = new UssdInteractions(context);
        this.sm = new SessionManager(context);
        this.transactionExecutionSubject = transactionExecutionSubject;
        restoreLayoutState();
    }

    public void toggleLayout(boolean isGrid) {
        this.isGridView = isGrid;
        notifyDataSetChanged();
    }

    private void restoreLayoutState() {
        if (this.sm.getListLayout().contentEquals("grid")) {
            this.isGridView = true;
        } else {
            this.isGridView = false;
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return !this.isGridView ? 1 : 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(this.context).inflate(viewType == 0 ? R.layout.adapter_single_ussd : R.layout.adapter_single_ussd_list, parent, false));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        final MyViewHolder myViewHolder = (MyViewHolder) holder;
        final SingleUssdEntity singleUssdEntity = this.data.get(position);
        myViewHolder.txtUssdId.setText(String.valueOf(singleUssdEntity.getId()));
        myViewHolder.txtUssdName.setText(singleUssdEntity.getUssdName());
        myViewHolder.txtUssdDesc.setText(singleUssdEntity.getUssdDescription());
        myViewHolder.txtUssdCode.setText(singleUssdEntity.getUssdShortCode());
        myViewHolder.txtUssdOptions.setText(singleUssdEntity.getUssdOptions());
        myViewHolder.relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AdapterSingleUSSD.this.ussdCode = singleUssdEntity.getUssdShortCode();
                AdapterSingleUSSD.this.originalUssdOptions = singleUssdEntity.getUssdOptions();
                AdapterSingleUSSD.this.ussdName = singleUssdEntity.getUssdName();
                AdapterSingleUSSD adapterSingleUSSD = AdapterSingleUSSD.this;
                adapterSingleUSSD.confirmRunUSSDCustom(adapterSingleUSSD.ussdCode, AdapterSingleUSSD.this.originalUssdOptions, AdapterSingleUSSD.this.ussdName);
            }
        });
        myViewHolder.relativeLayout.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD.2
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                AdapterSingleUSSD.this.ussdId = singleUssdEntity.getId();
                AdapterSingleUSSD.this.ussdCode = singleUssdEntity.getUssdShortCode();
                AdapterSingleUSSD.this.originalUssdOptions = singleUssdEntity.getUssdOptions();
                AdapterSingleUSSD.this.ussdName = singleUssdEntity.getUssdName();
                AdapterSingleUSSD adapterSingleUSSD = AdapterSingleUSSD.this;
                adapterSingleUSSD.moreOptionsBottomSheetDialog(String.valueOf(adapterSingleUSSD.ussdId), AdapterSingleUSSD.this.ussdName, singleUssdEntity.getUssdDescription(), AdapterSingleUSSD.this.originalUssdOptions, AdapterSingleUSSD.this.ussdCode, Integer.valueOf(myViewHolder.getBindingAdapterPosition()));
                return true;
            }
        });
        myViewHolder.imgMoreOptions.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AdapterSingleUSSD.this.ussdId = singleUssdEntity.getId();
                AdapterSingleUSSD.this.ussdCode = singleUssdEntity.getUssdShortCode();
                AdapterSingleUSSD.this.originalUssdOptions = singleUssdEntity.getUssdOptions();
                AdapterSingleUSSD.this.ussdName = singleUssdEntity.getUssdName();
                AdapterSingleUSSD adapterSingleUSSD = AdapterSingleUSSD.this;
                adapterSingleUSSD.moreOptionsBottomSheetDialog(String.valueOf(adapterSingleUSSD.ussdId), AdapterSingleUSSD.this.ussdName, singleUssdEntity.getUssdDescription(), AdapterSingleUSSD.this.originalUssdOptions, AdapterSingleUSSD.this.ussdCode, Integer.valueOf(myViewHolder.getAdapterPosition()));
            }
        });
        this.ussdInteractions.onUSSDTransactionCompleted(new USSDExecutionStatusListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD.4
            @Override // com.jbntech.automatu.listeners.USSDExecutionStatusListener
            public void batchExecutionComplete(String ussdId, String message, String status) {
            }

            @Override // com.jbntech.automatu.listeners.USSDExecutionStatusListener
            public void transactionStatus(int status, String message) {
                Log.d("OBSERVE: ", message);
                AdapterSingleUSSD adapterSingleUSSD = AdapterSingleUSSD.this;
                adapterSingleUSSD.makeObservableCall(adapterSingleUSSD.ussdCode, AdapterSingleUSSD.replacedUssdOptions, AdapterSingleUSSD.this.ussdName);
                if (AdapterSingleUSSD.this.COUNT >= AdapterSingleUSSD.this.NO_OF_EXECUTIONS) {
                    AdapterSingleUSSD.this.publishUssdExecutionStatus(TransactionExecutionStatus.completed, message);
                }
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.data.size();
    }

    public void add(SingleUssdEntity model) {
        this.data.add(model);
    }

    private static class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMoreOptions;
        MaterialCardView relativeLayout;
        TextView txtUssdCode;
        TextView txtUssdDesc;
        TextView txtUssdId;
        TextView txtUssdName;
        TextView txtUssdOptions;

        public MyViewHolder(View itemView) {
            super(itemView);
            this.txtUssdId = (TextView) itemView.findViewById(R.id.txtUssdId);
            this.txtUssdName = (TextView) itemView.findViewById(R.id.txtUssdName);
            this.txtUssdDesc = (TextView) itemView.findViewById(R.id.txtUssdDesc);
            this.txtUssdCode = (TextView) itemView.findViewById(R.id.txtUssdCode);
            this.txtUssdOptions = (TextView) itemView.findViewById(R.id.txtUssdOptions);
            this.relativeLayout = (MaterialCardView) itemView.findViewById(R.id.relativeLayout);
            this.imgMoreOptions = (ImageView) itemView.findViewById(R.id.imgMoreOptions);
        }
    }

    public static class MyDiffCallback extends DiffUtil.Callback {
        private final List<SingleUssdEntity> newList;
        private final List<SingleUssdEntity> oldList;

        public MyDiffCallback(List<SingleUssdEntity> oldList, List<SingleUssdEntity> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override // androidx.recyclerview.widget.DiffUtil.Callback
        public int getOldListSize() {
            return this.oldList.size();
        }

        @Override // androidx.recyclerview.widget.DiffUtil.Callback
        public int getNewListSize() {
            return this.newList.size();
        }

        @Override // androidx.recyclerview.widget.DiffUtil.Callback
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            return this.oldList.get(oldItemPosition).getId() == this.newList.get(newItemPosition).getId();
        }

        @Override // androidx.recyclerview.widget.DiffUtil.Callback
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            return this.oldList.get(oldItemPosition).equals(this.newList.get(newItemPosition));
        }
    }

    private void runUSSD(String ussdCode, String ussdOptions, String ussdName) {
        ArrayList<String> arrayListOptionsArray = this.customMethods.optionsArray(ussdOptions);
        if (this.COUNT < this.NO_OF_EXECUTIONS) {
            this.ussdInteractions.runUSSD(this.sm.getSelectedSim(), ussdCode, arrayListOptionsArray, ussdName, this.isOneTimeExecution);
            this.COUNT++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteUSSDCode(final String ussdId, final Integer itemPosition) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        this.alertDialog = builder;
        builder.setTitle(this.context.getString(R.string.warning));
        this.alertDialog.setMessage(this.context.getString(R.string.delete_confirm));
        this.alertDialog.setPositiveButton(this.context.getString(R.string.delete), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                new SingleUssdRepository().deleteOne(Integer.parseInt(ussdId));
                Toast.makeText(AdapterSingleUSSD.this.context, AdapterSingleUSSD.this.context.getString(R.string.deleted), 0).show();
                AdapterSingleUSSD.this.data.remove(itemPosition);
                AdapterSingleUSSD.this.notifyItemRemoved(itemPosition.intValue());
            }
        });
        this.alertDialog.setNegativeButton(this.context.getString(R.string.cancel), (DialogInterface.OnClickListener) null);
        this.alertDialog.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void moreOptionsBottomSheetDialog(final String ussdId, final String ussdName, final String ussdDescription, final String ussdOptions, final String ussdCode, final Integer itemPosition) {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this.context);
        ArrayList arrayList = new ArrayList();
        arrayList.add(new IconMenuDto(AppCompatResources.getDrawable(this.context, R.drawable.ic_edit_black_24dp), this.context.getString(R.string.update)));
        arrayList.add(new IconMenuDto(AppCompatResources.getDrawable(this.context, R.drawable.ic_delete_forever_black_24dp), this.context.getString(R.string.delete)));
        View viewInflate = View.inflate(this.context, R.layout.layout_list_view, null);
        ListView listView = (ListView) viewInflate.findViewById(R.id.listView);
        listView.setAdapter((ListAdapter) new IconTextMenuListAdapter(this.context, arrayList));
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD.6
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                if (i == 0) {
                    AdapterSingleUSSD.this.updateUssdCode(ussdId, ussdName, ussdDescription, ussdCode, ussdOptions);
                    bottomSheetDialog.dismiss();
                }
                if (i == 1) {
                    AdapterSingleUSSD.this.deleteUSSDCode(ussdId, itemPosition);
                    bottomSheetDialog.dismiss();
                }
            }
        });
        bottomSheetDialog.setContentView(viewInflate);
        bottomSheetDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateUssdCode(String ussdId, String ussdName, String ussdDescription, String ussdCode, String ussdOptions) {
        Intent intent = new Intent(this.context, (Class<?>) AddSingleUSSDActivity.class);
        intent.putExtra("ussdId", ussdId);
        intent.putExtra("ussdName", ussdName);
        intent.putExtra("ussdDesc", ussdDescription);
        intent.putExtra("ussdCode", ussdCode);
        intent.putExtra("ussdOptions", ussdOptions);
        intent.putExtra("updateActivity", true);
        this.context.startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmRunUSSDCustom(final String ussdCode, final String ussdOptions, final String ussdName) {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this.context);
        final View viewInflate = LayoutInflater.from(this.context).inflate(R.layout.layout_confirm_dial_ussd, (ViewGroup) null);
        TextView textView = (TextView) viewInflate.findViewById(R.id.txtShortCodeTitle);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.txtShortCode);
        TextView textView3 = (TextView) viewInflate.findViewById(R.id.txtShortCodeOptions);
        TextView textView4 = (TextView) viewInflate.findViewById(R.id.txtShortCodeAndOptions);
        final TextView textView5 = (TextView) viewInflate.findViewById(R.id.txtNoOfExecutionsText);
        final TextInputLayout textInputLayout = (TextInputLayout) viewInflate.findViewById(R.id.edtLayoutNoOfExecutions);
        final TextInputEditText textInputEditText = (TextInputEditText) viewInflate.findViewById(R.id.edtNoOfExecutions);
        Button button = (Button) viewInflate.findViewById(R.id.btnCancel);
        Button button2 = (Button) viewInflate.findViewById(R.id.btnRunCode);
        LinearLayout linearLayout = (LinearLayout) viewInflate.findViewById(R.id.layoutCollapseHeader);
        final ImageView imageView = (ImageView) viewInflate.findViewById(R.id.imgCollapseIcon);
        MaterialCardView materialCardView = (MaterialCardView) viewInflate.findViewById(R.id.cardDynamicPlaceholders);
        LinearLayout linearLayout2 = (LinearLayout) viewInflate.findViewById(R.id.layoutDynamicPlaceholder);
        final LinearLayout linearLayout3 = (LinearLayout) viewInflate.findViewById(R.id.layoutCodePreview);
        generateTextInputBasedOnDynamicPlaceholder(ussdOptions, linearLayout2, materialCardView);
        String strReplaceAll = ussdOptions.replaceAll("[*]", " -> ");
        textView.setText(ussdName);
        textView2.setText(ussdCode);
        textView3.setText(strReplaceAll);
        textView4.setText(ussdCode + " • " + strReplaceAll);
        textInputEditText.setText("1");
        linearLayout3.setVisibility(8);
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                boolean z = linearLayout3.getVisibility() == 0;
                linearLayout3.setVisibility(z ? 8 : 0);
                imageView.setImageResource(z ? R.drawable.outline_arrow_drop_down_circle_24 : R.drawable.outline_arrow_drop_up_circle_24);
            }
        });
        textInputEditText.addTextChangedListener(new TextWatcher() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD.8
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                textView5.setText(s.toString() + "x");
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                bottomSheetDialog.dismiss();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AdapterSingleUSSD.this.m405x6bc3e4fb(textInputEditText, textInputLayout, ussdOptions, viewInflate, ussdCode, ussdName, bottomSheetDialog, view);
            }
        });
        bottomSheetDialog.setContentView(viewInflate);
        bottomSheetDialog.show();
    }

    /* JADX INFO: renamed from: lambda$confirmRunUSSDCustom$1$com-jbntech-automatu-adapter-AdapterSingleUSSD, reason: not valid java name */
    /* synthetic */ void m405x6bc3e4fb(TextInputEditText textInputEditText, TextInputLayout textInputLayout, String str, View view, String str2, String str3, BottomSheetDialog bottomSheetDialog, View view2) {
        this.COUNT = 0;
        String string = textInputEditText.getText().toString();
        if (string.isEmpty()) {
            string = "1";
        }
        textInputLayout.setErrorEnabled(false);
        if (Integer.parseInt(string) <= 0 || Integer.parseInt(string) > MAX_EXECUTIONS) {
            textInputLayout.setErrorEnabled(true);
            textInputLayout.setError(this.context.getString(R.string.no_of_execution_error_msg));
            return;
        }
        int i = Integer.parseInt(string);
        this.NO_OF_EXECUTIONS = i;
        if (i > 1) {
            this.isOneTimeExecution = false;
        }
        try {
            String strReplacePlaceholders = DynamicPlaceholder.replacePlaceholders(str, getPlaceholderInputTexts(str, view));
            replacedUssdOptions = strReplacePlaceholders;
            Log.d("REPLACED: ", strReplacePlaceholders);
            publishUssdExecutionStatus(TransactionExecutionStatus.started, "");
            runUSSD(str2, replacedUssdOptions, str3);
            bottomSheetDialog.dismiss();
        } catch (IllegalArgumentException e) {
            Toast.makeText(this.context, e.getMessage(), 0).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void makeObservableCall(final String ussdCode, final String ussdOptions, final String ussdName) {
        Observable.create(new ObservableOnSubscribe() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD$$ExternalSyntheticLambda2
            @Override // io.reactivex.rxjava3.core.ObservableOnSubscribe
            public final void subscribe(ObservableEmitter observableEmitter) {
                observableEmitter.onNext("done");
            }
        }).subscribeOn(Schedulers.io()).delay(5L, TimeUnit.SECONDS).observeOn(AndroidSchedulers.mainThread()).subscribe(new Consumer() { // from class: com.jbntech.automatu.adapter.AdapterSingleUSSD$$ExternalSyntheticLambda3
            @Override // io.reactivex.rxjava3.functions.Consumer
            public final void accept(Object obj) throws Throwable {
                AdapterSingleUSSD.this.m406x89ec55d5(ussdCode, ussdOptions, ussdName, obj);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$makeObservableCall$3$com-jbntech-automatu-adapter-AdapterSingleUSSD, reason: not valid java name */
    /* synthetic */ void m406x89ec55d5(String str, String str2, String str3, Object obj) throws Throwable {
        runUSSD(str, str2, str3);
    }

    private void generateTextInputBasedOnDynamicPlaceholder(String ussdOptions, LinearLayout layoutDynamicPlaceholder, MaterialCardView cardDynamicPlaceholders) {
        HashMap<String, String> mapExtractPlaceholders = DynamicPlaceholder.extractPlaceholders(ussdOptions);
        if (!mapExtractPlaceholders.isEmpty()) {
            cardDynamicPlaceholders.setVisibility(0);
        }
        for (String str : mapExtractPlaceholders.keySet()) {
            layoutDynamicPlaceholder.addView(createModernTextInputLayout(str, str, str));
        }
    }

    private TextInputLayout createModernTextInputLayout(String key, String hint, String placeholderText) {
        TextInputLayout textInputLayout = new TextInputLayout(new ContextThemeWrapper(this.context, 2131952832));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, 0, 0, dpToPx(16));
        textInputLayout.setLayoutParams(layoutParams);
        textInputLayout.setHint(hint);
        if (placeholderText != null && !placeholderText.isEmpty()) {
            textInputLayout.setPlaceholderText(placeholderText);
        }
        textInputLayout.setBoxBackgroundMode(2);
        textInputLayout.setBoxCornerRadii(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
        textInputLayout.setStartIconDrawable(R.drawable.outline_numbers_24);
        textInputLayout.setStartIconTintList(ColorStateList.valueOf(ContextCompat.getColor(this.context, R.color.colorPrimary)));
        textInputLayout.setCounterEnabled(true);
        textInputLayout.setCounterMaxLength(100);
        TextInputEditText textInputEditText = new TextInputEditText(textInputLayout.getContext());
        textInputEditText.setTag(key);
        textInputEditText.setSingleLine(true);
        textInputEditText.setInputType(1);
        textInputEditText.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        textInputLayout.addView(textInputEditText);
        return textInputLayout;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(1, dp, this.context.getResources().getDisplayMetrics());
    }

    private HashMap<String, String> getPlaceholderInputTexts(String ussdOptions, View view) {
        HashMap<String, String> mapExtractPlaceholders = DynamicPlaceholder.extractPlaceholders(ussdOptions);
        for (String str : mapExtractPlaceholders.keySet()) {
            String string = ((Editable) Objects.requireNonNull(((TextInputEditText) view.findViewWithTag(str)).getText())).toString();
            if (string.isEmpty()) {
                throw new IllegalArgumentException(str + this.context.getString(R.string.cannot_be_empty));
            }
            mapExtractPlaceholders.put(str, string);
            Log.d(str, string);
        }
        Log.d("PLACEHOLDERS: ", String.valueOf(mapExtractPlaceholders));
        return mapExtractPlaceholders;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void publishUssdExecutionStatus(TransactionExecutionStatus status, String message) {
        HashMap<String, Object> map = new HashMap<>();
        map.put("singleUssdExecutionStatus", status.toString());
        if (!message.isEmpty()) {
            map.put("singleUssdExecutionMessage", message);
        }
        this.transactionExecutionSubject.onNext(map);
    }
}
