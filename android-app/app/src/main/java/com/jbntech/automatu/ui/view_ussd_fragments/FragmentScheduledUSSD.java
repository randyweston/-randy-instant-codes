package com.jbntech.automatu.ui.view_ussd_fragments;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.jbntech.automatu.R;
import com.jbntech.automatu.adapter.AdapterScheduledUSSD;
import com.jbntech.automatu.globalm.CustomMethods;
import com.jbntech.automatu.room.entities.ScheduledUssdEntity;
import com.jbntech.automatu.util.SessionManager;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class FragmentScheduledUSSD extends Fragment {
    private CustomMethods customMethods;
    private RecyclerView recyclerView;
    private RelativeLayout relativeLayoutNoData;
    private SessionManager sm;
    private UssdDataViewModel ussdDataViewModel;
    private View view;

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View viewInflate = inflater.inflate(R.layout.activity_scheduled_ussd, container, false);
        this.view = viewInflate;
        bindView(viewInflate);
        UssdDataViewModel ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        this.ussdDataViewModel = ussdDataViewModel;
        ussdDataViewModel.getScheduledUssdList();
        registerViewModelObserver();
        this.customMethods = new CustomMethods(getContext());
        setHasOptionsMenu(true);
        return this.view;
    }

    private void bindView(View view) {
        this.recyclerView = (RecyclerView) view.findViewById(R.id.recyclerview);
        this.relativeLayoutNoData = (RelativeLayout) view.findViewById(R.id.layout_nodata);
    }

    private void registerViewModelObserver() {
        this.ussdDataViewModel.scheduledUssdListLiveData.observe(getViewLifecycleOwner(), new Observer<List<ScheduledUssdEntity>>() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentScheduledUSSD.1
            @Override // androidx.lifecycle.Observer
            public void onChanged(List<ScheduledUssdEntity> scheduledUssdEntityList) {
                if (scheduledUssdEntityList != null) {
                    FragmentScheduledUSSD.this.populateList(scheduledUssdEntityList);
                    if (scheduledUssdEntityList.isEmpty()) {
                        return;
                    }
                    FragmentScheduledUSSD.this.relativeLayoutNoData.setVisibility(8);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void populateList(List<ScheduledUssdEntity> scheduledUssdList) {
        StaggeredGridLayoutManager staggeredGridLayoutManager = new StaggeredGridLayoutManager(2, 1);
        AdapterScheduledUSSD adapterScheduledUSSD = new AdapterScheduledUSSD(requireContext(), scheduledUssdList);
        this.recyclerView.setHasFixedSize(true);
        this.recyclerView.setLayoutManager(staggeredGridLayoutManager);
        this.recyclerView.setItemAnimator(new DefaultItemAnimator());
        this.recyclerView.setAdapter(adapterScheduledUSSD);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.fragment_menu_scheduled, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.frag_menu_reschedule) {
            dialogToReschedule();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    private void dialogToReschedule() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(R.string.reschedule_shortcodes);
        builder.setMessage(R.string.reschedule_shortcode_message);
        builder.setPositiveButton(R.string.reschedule_shortcodes, new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentScheduledUSSD.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                FragmentScheduledUSSD.this.ussdDataViewModel.getAllScheduledAlarms();
                Toast.makeText(FragmentScheduledUSSD.this.getActivity(), "Success", 0).show();
            }
        });
        builder.setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null);
        builder.create().show();
    }
}
