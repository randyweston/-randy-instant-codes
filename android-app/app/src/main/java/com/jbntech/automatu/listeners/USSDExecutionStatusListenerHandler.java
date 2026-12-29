package com.jbntech.automatu.listeners;

/* JADX INFO: loaded from: classes3.dex */
public class USSDExecutionStatusListenerHandler implements USSDExecutionStatusListener {
    protected static USSDExecutionStatusListenerHandler INSTANCE;

    @Override // com.jbntech.automatu.listeners.USSDExecutionStatusListener
    public void batchExecutionComplete(String ussdId, String message, String status) {
    }

    @Override // com.jbntech.automatu.listeners.USSDExecutionStatusListener
    public void transactionStatus(int status, String message) {
    }

    public USSDExecutionStatusListenerHandler getInsance() {
        if (INSTANCE == null) {
            INSTANCE = new USSDExecutionStatusListenerHandler();
        }
        return INSTANCE;
    }
}
