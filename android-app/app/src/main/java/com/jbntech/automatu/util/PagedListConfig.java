package com.jbntech.automatu.util;

import androidx.paging.PagedList;

/* JADX INFO: loaded from: classes3.dex */
public class PagedListConfig {
    public PagedList.Config pagedListConfig() {
        return new PagedList.Config.Builder().setPageSize(10).setInitialLoadSizeHint(20).setPrefetchDistance(10).setEnablePlaceholders(false).build();
    }
}
