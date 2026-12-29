package com.jbntech.automatu.repository;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.concurrent.Callable;

/* JADX INFO: loaded from: classes3.dex */
public class ObservableDbInsert<DataClass, DaoClass> {
    private final DaoClass dao;
    private List<DataClass> dataList;

    static /* synthetic */ List lambda$makeInsertListCall$0(List list) throws Exception {
        return list;
    }

    static /* synthetic */ Object lambda$makeInsertObjectCall$2(Object obj) throws Exception {
        return obj;
    }

    public ObservableDbInsert(DaoClass dao) {
        this.dao = dao;
    }

    public void makeInsertListCall(final List<DataClass> dataList) {
        Single.fromCallable(new Callable() { // from class: com.jbntech.automatu.repository.ObservableDbInsert$$ExternalSyntheticLambda0
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return dataList;
            }
        }).subscribeOn(Schedulers.io()).observeOn(Schedulers.io()).subscribe(new Consumer() { // from class: com.jbntech.automatu.repository.ObservableDbInsert$$ExternalSyntheticLambda1
            @Override // io.reactivex.rxjava3.functions.Consumer
            public final void accept(Object obj) throws Throwable {
                ObservableDbInsert.this.m430xbf0d7ed8((List) obj);
            }
        });
    }

    public void makeInsertObjectCall(final DataClass data) {
        Single.fromCallable(new Callable() { // from class: com.jbntech.automatu.repository.ObservableDbInsert$$ExternalSyntheticLambda2
            @Override // java.util.concurrent.Callable
            public final Object call() {
                return data;
            }
        }).subscribeOn(Schedulers.io()).observeOn(Schedulers.io()).subscribe(new Consumer() { // from class: com.jbntech.automatu.repository.ObservableDbInsert$$ExternalSyntheticLambda3
            @Override // io.reactivex.rxjava3.functions.Consumer
            public final void accept(Object obj) throws Throwable {
                ObservableDbInsert.this.m431xc4e93515((DataClass) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: insertData, reason: merged with bridge method [inline-methods] */
    public void m430xbf0d7ed8(List<DataClass> data) {
        try {
            this.dao.getClass().getDeclaredMethod("insert", List.class).invoke(this.dao, data);
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: insertOneData, reason: merged with bridge method [inline-methods] */
    public void m431xc4e93515(DataClass data) {
        try {
            data.getClass().getDeclaredMethod("insertOne", Object.class).invoke(this.dao, data);
        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }
}
