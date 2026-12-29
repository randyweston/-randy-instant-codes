package com.jbntech.automatu.dto;

/* JADX INFO: loaded from: classes3.dex */
public class UssdExcelCodesDto {
    String categoryId;
    String executionStatus;
    String id;
    String ussdDescription;
    String ussdName;
    String ussdOptions;
    String ussdShortCode;

    public UssdExcelCodesDto() {
    }

    public UssdExcelCodesDto(String id, String categoryId, String ussdName, String ussdDescription, String ussdShortCode, String ussdOptions, String executionStatus) {
        this.id = id;
        this.categoryId = categoryId;
        this.ussdName = ussdName;
        this.ussdDescription = ussdDescription;
        this.ussdShortCode = ussdShortCode;
        this.ussdOptions = ussdOptions;
        this.executionStatus = executionStatus;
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

    public String getCategoryId() {
        return this.categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
}
