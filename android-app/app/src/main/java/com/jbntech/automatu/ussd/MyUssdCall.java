package com.jbntech.automatu.ussd;

/* JADX INFO: loaded from: classes3.dex */
public interface MyUssdCall {
    void invokeUssdCall(String shortCode, int simSlot, CallbackResponse callbackResponse);

    void sendOption(String text, CallbackMessage callbackMessage);
}
