package com.jbntech.automatu.room.entities;

/* JADX INFO: loaded from: classes3.dex */
public class SingleUssdEntity {
    String createdAt;
    int id;
    String updatedAt;
    String ussdDescription;
    String ussdName;
    String ussdOptions;
    String ussdShortCode;

    public SingleUssdEntity() {
    }

    public SingleUssdEntity(int id, String ussdName, String ussdDescription, String ussdShortCode, String ussdOptions) {
        this.id = id;
        this.ussdName = ussdName;
        this.ussdDescription = ussdDescription;
        this.ussdShortCode = ussdShortCode;
        this.ussdOptions = ussdOptions;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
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

    public String getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
