package com.jbntech.automatu.dto;

/* JADX INFO: loaded from: classes3.dex */
public class TransactionHistoryDto {
    private String createdAt;
    private String historyId;
    private String historyMessage;

    public String getHistoryId() {
        return this.historyId;
    }

    public void setHistoryId(String historyId) {
        this.historyId = historyId;
    }

    public String getHistoryMessage() {
        return this.historyMessage;
    }

    public void setHistoryMessage(String historyMessage) {
        this.historyMessage = historyMessage;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
