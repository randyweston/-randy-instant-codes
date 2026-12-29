package com.jbntech.automatu.listeners;

/* JADX INFO: loaded from: classes3.dex */
public interface USSDExecutionStatusListener {
    void batchExecutionComplete(String ussdId, String message, String status);

    void transactionStatus(int status, String message);
}
