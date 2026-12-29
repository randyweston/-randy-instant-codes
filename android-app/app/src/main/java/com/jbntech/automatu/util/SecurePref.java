package com.jbntech.automatu.util;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes3.dex */
public class SecurePref {
    private static final String PREMIUM_DP_ID_KEY = "dynamicPlaceholderPaymentId";
    private static final String PREMIUM_DP_VALUE_KEY = "isDynamicPlaceholderPaid";
    private static final String PREMIUM_PAYMENT_ID_KEY = "premiumPaymentId";
    private static final String PREMIUM_PAYMENT_VALUE_KEY = "isPremiumPaid";
    int PRIVATE_MODE = 0;
    private Context context;
    private SharedPreferences.Editor editor;
    private SharedPreferences securePrefs;

    public SecurePref(Context context) {
        this.context = context;
        SharedPreferences sharedPreferences = context.getSharedPreferences("automatu_sp", 0);
        this.securePrefs = sharedPreferences;
        this.editor = sharedPreferences.edit();
    }

    public void setPremiumPurchased(boolean isPremiumPurchased) {
        this.editor.putBoolean(PREMIUM_PAYMENT_VALUE_KEY, isPremiumPurchased);
        this.editor.commit();
    }

    public boolean isPremiumPurchased() {
        return this.securePrefs.getBoolean(PREMIUM_PAYMENT_VALUE_KEY, false);
    }

    public void setPremiumPurchasedId(String premiumId) {
        this.editor.putString(PREMIUM_PAYMENT_ID_KEY, premiumId);
        this.editor.commit();
    }

    public String getPremiumPurchasedId() {
        return this.securePrefs.getString(PREMIUM_PAYMENT_ID_KEY, null);
    }

    public void storePurchasedDynamicPlaceholder(boolean isPremiumPurchased) {
        this.editor.putBoolean(PREMIUM_DP_VALUE_KEY, isPremiumPurchased);
        this.editor.commit();
    }

    public boolean isDynamicPlaceholderPurchased() {
        return this.securePrefs.getBoolean(PREMIUM_DP_VALUE_KEY, false);
    }

    public void storeDynamicPlaceholderPurchaseId(String premiumId) {
        this.editor.putString(PREMIUM_DP_ID_KEY, premiumId);
        this.editor.commit();
    }

    public String getPlaceholderPurchaseId() {
        return this.securePrefs.getString(PREMIUM_DP_ID_KEY, null);
    }
}
