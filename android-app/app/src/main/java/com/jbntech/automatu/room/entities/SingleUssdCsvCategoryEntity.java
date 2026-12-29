package com.jbntech.automatu.room.entities;

import java.util.UUID;

/* JADX INFO: loaded from: classes3.dex */
public class SingleUssdCsvCategoryEntity {
    String categoryDescription;
    String categoryName;
    Long createdAt;
    int defaultSim;
    String id;
    Long updatedAt;

    public SingleUssdCsvCategoryEntity() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = Long.valueOf(System.currentTimeMillis());
        this.updatedAt = Long.valueOf(System.currentTimeMillis());
    }

    public SingleUssdCsvCategoryEntity(String id, String categoryName, String categoryDescription, int defaultSim) {
        this.id = UUID.randomUUID().toString();
        this.createdAt = Long.valueOf(System.currentTimeMillis());
        this.updatedAt = Long.valueOf(System.currentTimeMillis());
        this.id = id;
        this.categoryName = categoryName;
        this.categoryDescription = categoryDescription;
        this.defaultSim = defaultSim;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryDescription() {
        return this.categoryDescription;
    }

    public void setCategoryDescription(String categoryDescription) {
        this.categoryDescription = categoryDescription;
    }

    public Long getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    public Long getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getDefaultSim() {
        return this.defaultSim;
    }

    public void setDefaultSim(int defaultSim) {
        this.defaultSim = defaultSim;
    }
}
