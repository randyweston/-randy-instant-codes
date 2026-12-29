package com.jbntech.automatu.ui.view_ussd_fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.jbntech.automatu.R;
import com.jbntech.automatu.adapter.AdapterUssdCsvCategory;
import com.jbntech.automatu.room.entities.SingleUssdCsvCategoryEntity;
import com.jbntech.automatu.viewmodel.UssdDataViewModel;
import java.util.List;

/* JADX INFO: loaded from: classes3.dex */
public class FragmentSingleUssdExcelCategories extends Fragment {
    private RecyclerView recyclerView;
    private UssdDataViewModel ussdDataViewModel;
    private View viewNoData;
    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View viewInflate = inflater.inflate(R.layout.fragment_single_ussd_excel_categories, container, false);
        bindView(viewInflate);
        UssdDataViewModel ussdDataViewModel = (UssdDataViewModel) new ViewModelProvider(this).get(UssdDataViewModel.class);
        this.ussdDataViewModel = ussdDataViewModel;
        ussdDataViewModel.getSingleUssdExcelCategoryList();
        registerViewModelObserver();
        return viewInflate;
    }

    private void bindView(View view) {
        this.recyclerView = (RecyclerView) view.findViewById(R.id.recyclerview);
        View viewFindViewById = view.findViewById(R.id.viewNoData);
        this.viewNoData = viewFindViewById;
        viewFindViewById.setVisibility(4);
        this.recyclerView.setVisibility(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    private void registerViewModelObserver() {
        this.ussdDataViewModel.singleUssdExcelCategoryLiveData.observe(getViewLifecycleOwner(), new Observer<List<SingleUssdCsvCategoryEntity>>() { // from class: com.jbntech.automatu.ui.view_ussd_fragments.FragmentSingleUssdExcelCategories.2
            @Override // androidx.lifecycle.Observer
            public void onChanged(List<SingleUssdCsvCategoryEntity> singleUssdCsvCategoryEntityList) {
                if (singleUssdCsvCategoryEntityList != null) {
                    FragmentSingleUssdExcelCategories.this.populateList(singleUssdCsvCategoryEntityList);
                    FragmentSingleUssdExcelCategories.this.viewNoData.setVisibility(singleUssdCsvCategoryEntityList.isEmpty() ? 0 : 8);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void populateList(List<SingleUssdCsvCategoryEntity> singleUssdCsvCategoryEntityList) {
        AdapterUssdCsvCategory adapterUssdCsvCategory = new AdapterUssdCsvCategory(requireContext(), singleUssdCsvCategoryEntityList);
        StaggeredGridLayoutManager staggeredGridLayoutManager = new StaggeredGridLayoutManager(2, 1);
        this.recyclerView.setHasFixedSize(true);
        this.recyclerView.setLayoutManager(staggeredGridLayoutManager);
        this.recyclerView.setItemAnimator(new DefaultItemAnimator());
        this.recyclerView.setAdapter(adapterUssdCsvCategory);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: Access modifiers changed from: private */
}
