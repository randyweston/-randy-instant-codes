package com.jbntech.automatu.room.entities;

import java.util.UUID;

/* JADX INFO: loaded from: classes3.dex */
public class SingleUssdCsvCodesEntity {
    String categoryId;
    Long createdAt;
    String executionStatus;
    String id;
    Long updatedAt;
    String ussdDescription;
    String ussdName;
    String ussdOptions;
    String ussdShortCode;

    public SingleUssdCsvCodesEntity() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = Long.valueOf(System.currentTimeMillis());
        this.updatedAt = Long.valueOf(System.currentTimeMillis());
    }

    public SingleUssdCsvCodesEntity(String id, String categoryId, String ussdName, String ussdDescription, String ussdShortCode, String ussdOptions, String executionStatus, Long createdAt, Long updatedAt) {
        this.id = UUID.randomUUID().toString();
        this.createdAt = Long.valueOf(System.currentTimeMillis());
        Long.valueOf(System.currentTimeMillis());
        this.id = id;
        this.categoryId = categoryId;
        this.ussdName = ussdName;
        this.ussdDescription = ussdDescription;
        this.ussdShortCode = ussdShortCode;
        this.ussdOptions = ussdOptions;
        this.executionStatus = executionStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUssdName() {
        return this.ussdName;
    }

    public void setUssdName(String ussdName) {
        this.ussdName = ussdName;
    }

    public String getUssdDescription() {
        return this.ussdDescription;
    }

    public void setUssdDescription(String ussdDescription) {
        this.ussdDescription = ussdDescription;
    }

    public String getUssdShortCode() {
        return this.ussdShortCode;
    }

    public void setUssdShortCode(String ussdShortCode) {
        this.ussdShortCode = ussdShortCode;
    }

    public String getUssdOptions() {
        return this.ussdOptions;
    }

    public void setUssdOptions(String ussdOptions) {
        this.ussdOptions = ussdOptions;
    }

    public String getExecutionStatus() {
        return this.executionStatus;
    }

    public void setExecutionStatus(String executionStatus) {
        this.executionStatus = executionStatus;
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

    public String getCategoryId() {
        return this.categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
}
