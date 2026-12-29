package com.jbntech.automatu.room.entities;

/* JADX INFO: loaded from: classes3.dex */
public class TransactionHistoryEntity {
    String createdAt;
    Long id;
    String message;

    public TransactionHistoryEntity() {
    }

    public TransactionHistoryEntity(Long id, String message, String createdAt) {
        this.id = id;
        this.message = message;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
