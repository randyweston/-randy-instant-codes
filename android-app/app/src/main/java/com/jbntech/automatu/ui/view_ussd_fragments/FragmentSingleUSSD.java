package com.jbntech.automatu.ui.view_ussd_fragments;

import android.content.DialogInterface;
import android.os.Bundle;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.jbntech.automatu.R;
import com.jbntech.automatu.adapter.AdapterSingleUSSD;
import com.jbntech.automatu.constants.TransactionExecutionStatus;
import com.jbntech.automatu.room.entities.SingleUssdEntity;
import com.jbntech.automatu.util.SessionManager;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.subjects.PublishSubject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class FragmentSingleUSSD extends Fragment {
    private static boolean isGridView = false;
    private AdapterSingleUSSD adapterSingleUSSD;
    private View dualSimSelection;
    private ImageView imgSim1Selected;
    private ImageView imgSim2Selected;
    private RelativeLayout layoutSim1Selection;
    private RelativeLayout layoutSim2Selection;
    private RecyclerView recyclerView;
    private RelativeLayout relativeLayoutNoData;
    private String sim1Name = "";
    private String sim2Name = "";
    private SessionManager sm;
    private PublishSubject<HashMap<String, Object>> transactionExecutionSubject;
    private TextView txtSim1;
    private TextView txtSim2;
    private UssdDataViewModel ussdDataViewModel;
    private View view;

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View viewInflate = inflater.inflate(R.layout.activity_single_ussd, container, false);
        this.view = viewInflate;
        bindView(viewInflate);
        this.sm = new SessionManager(requireContext());
        restoreLayoutState();
        UssdDataViewModel ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        this.ussdDataViewModel = ussdDataViewModel;
        ussdDataViewModel.getSingleUssdList();
        this.transactionExecutionSubject = PublishSubject.create();
        registerViewModelObserver();
        dualSimSelectionMethod();
        isPhoneDualSim();
        observeTransactionExecutionSubject();
        menuProvider();
        return this.view;
    }

    private void bindView(View view) {
        this.recyclerView = (RecyclerView) view.findViewById(R.id.recyclerview);
        this.relativeLayoutNoData = (RelativeLayout) view.findViewById(R.id.layout_nodata);
        View viewFindViewById = view.findViewById(R.id.dualSimSelection);
        this.dualSimSelection = viewFindViewById;
        viewFindViewById.setVisibility(8);
        this.txtSim1 = (TextView) view.findViewById(R.id.txtSim1Name);
        this.txtSim2 = (TextView) view.findViewById(R.id.txtSim2Name);
        this.imgSim1Selected = (ImageView) view.findViewById(R.id.imgSim1Selected);
        this.imgSim2Selected = (ImageView) view.findViewById(R.id.imgSim2Selected);
        this.layoutSim1Selection = (RelativeLayout) view.findViewById(R.id.layout_select_sim1);
        this.layoutSim2Selection = (RelativeLayout) view.findViewById(R.id.layout_select_sim2);
    }

    private void dualSimSelectionMethod() {
        selectSIM1();
        this.layoutSim1Selection.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUSSD.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FragmentSingleUSSD.this.selectSIM1();
            }
        });
        this.layoutSim2Selection.setOnClickListener(new View.OnClickListener() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUSSD.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FragmentSingleUSSD.this.selectSIM2();
            }
        });
    }

    private void registerViewModelObserver() {
        this.ussdDataViewModel.singleUssdListLiveData.observe(getViewLifecycleOwner(), new Observer<List<SingleUssdEntity>>() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUSSD.3
            @Override // androidx.lifecycle.Observer
            public void onChanged(List<SingleUssdEntity> singleUssdEntityList) {
                if (singleUssdEntityList != null) {
                    FragmentSingleUSSD.this.populateList(singleUssdEntityList);
                    if (singleUssdEntityList.isEmpty()) {
                        return;
                    }
                    FragmentSingleUSSD.this.relativeLayoutNoData.setVisibility(8);
                }
            }
        });
    }

    private void setLayoutManager(boolean isGrid) {
        if (isGrid) {
            this.recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, 1));
        } else {
            this.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext(), 1, false));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void populateList(List<SingleUssdEntity> singleUssdEntityList) {
        this.adapterSingleUSSD = new AdapterSingleUSSD(requireContext(), singleUssdEntityList, this.transactionExecutionSubject);
        setLayoutManager(isGridView);
        this.recyclerView.setHasFixedSize(true);
        this.recyclerView.setItemAnimator(new DefaultItemAnimator());
        this.recyclerView.setAdapter(this.adapterSingleUSSD);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectSIM1() {
        this.sm.setSelectedSim(0);
        this.imgSim1Selected.setVisibility(0);
        this.imgSim2Selected.setVisibility(8);
        this.layoutSim1Selection.setBackgroundColor(getResources().getColor(R.color.primaryCardSelectedBackgroundColor, null));
        this.layoutSim2Selection.setBackgroundColor(getResources().getColor(R.color.primaryCardBackgroundColor, null));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectSIM2() {
        this.sm.setSelectedSim(1);
        this.imgSim1Selected.setVisibility(8);
        this.imgSim2Selected.setVisibility(0);
        this.layoutSim2Selection.setBackgroundColor(getResources().getColor(R.color.primaryCardSelectedBackgroundColor, null));
        this.layoutSim1Selection.setBackgroundColor(getResources().getColor(R.color.primaryCardBackgroundColor, null));
    }

    private void isPhoneDualSim() {
        SubscriptionManager subscriptionManagerFrom = SubscriptionManager.from(getContext());
        if (getContext().checkSelfPermission("android.permission.READ_PHONE_STATE") != 0) {
            return;
        }
        List<SubscriptionInfo> activeSubscriptionInfoList = subscriptionManagerFrom.getActiveSubscriptionInfoList() != null ? subscriptionManagerFrom.getActiveSubscriptionInfoList() : new ArrayList<>();
        int size = activeSubscriptionInfoList.size();
        Log.d("MainActivity: ", "simCount:" + size);
        if (size == 2) {
            this.dualSimSelection.setVisibility(0);
            this.sim1Name = activeSubscriptionInfoList.get(0).getDisplayName().toString();
            this.sim2Name = activeSubscriptionInfoList.get(1).getCarrierName().toString();
            this.txtSim1.setText(this.sim1Name);
            this.txtSim2.setText(this.sim2Name);
            this.sm.setDualSim(true);
        }
    }

    private void observeTransactionExecutionSubject() {
        this.transactionExecutionSubject.subscribe(new Consumer() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUSSD$$ExternalSyntheticLambda0
            @Override // io.reactivex.rxjava3.functions.Consumer
            public final void accept(Object obj) throws Throwable {
                FragmentSingleUSSD.this.m517x15633da9((HashMap) obj);
            }
        }, new Consumer() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUSSD$$ExternalSyntheticLambda1
            @Override // io.reactivex.rxjava3.functions.Consumer
            public final void accept(Object obj) {
                ((Throwable) obj).printStackTrace();
            }
        });
    }

    /* JADX INFO: renamed from: lambda$observeTransactionExecutionSubject$0$com-jbntech-automatu-ui-view_ussd_fragments-FragmentSingleUSSD, reason: not valid java name */
    /* synthetic */ void m517x15633da9(HashMap map) throws Throwable {
        Object obj = map.get("singleUssdExecutionStatus");
        Object obj2 = map.get("singleUssdExecutionMessage");
        if (obj != TransactionExecutionStatus.completed.toString() || obj2 == null) {
            return;
        }
        displayUssdCompleteDialog(obj2.toString());
    }

    private void displayUssdCompleteDialog(String message) {
        new AlertDialog.Builder(requireContext()).setTitle(requireContext().getString(R.string.message)).setMessage(message).setPositiveButton(requireContext().getString(R.string.ok), null).setCancelable(false).create().show();
    }

    private void menuProvider() {
        requireActivity().addMenuProvider(new MenuProvider() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUSSD.6
            @Override // androidx.core.view.MenuProvider
            public void onCreateMenu(Menu menu, MenuInflater menuInflater) {
                FragmentSingleUSSD fragmentSingleUSSD;
                int i;
                menuInflater.inflate(R.menu.menu_list_grid, menu);
                MenuItem menuItemFindItem = menu.findItem(R.id.action_toggle_menu_layout);
                if (menuItemFindItem != null) {
                    menuItemFindItem.setIcon(FragmentSingleUSSD.isGridView ? R.drawable.outline_lists_24 : R.drawable.outline_grids_24);
                    if (FragmentSingleUSSD.isGridView) {
                        fragmentSingleUSSD = FragmentSingleUSSD.this;
                        i = R.string.list_layout;
                    } else {
                        fragmentSingleUSSD = FragmentSingleUSSD.this;
                        i = R.string.grid_layout;
                    }
                    menuItemFindItem.setTitle(fragmentSingleUSSD.getString(i));
                }
            }

            @Override // androidx.core.view.MenuProvider
            public boolean onMenuItemSelected(MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.action_toggle_menu_layout) {
                    FragmentSingleUSSD.this.toggleLayout();
                    return true;
                }
                menuItem.getItemId();
                return false;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleLayout() {
        boolean z = !isGridView;
        isGridView = z;
        setLayoutManager(z);
        this.adapterSingleUSSD.toggleLayout(isGridView);
        storeLayoutState(isGridView);
        requireActivity().invalidateOptionsMenu();
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    private void storeLayoutState(boolean isGrid) {
        if (isGrid) {
            this.sm.setListLayout("grid");
        } else {
            this.sm.setListLayout("list");
        }
    }

    private void restoreLayoutState() {
        if (this.sm.getListLayout().contentEquals("grid")) {
            isGridView = true;
        } else {
            isGridView = false;
        }
    }
}
