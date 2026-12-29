package com.jbntech.automatu.util;

import android.content.Context;
import android.content.SharedPreferences;

/* JADX INFO: loaded from: classes3.dex */
public class SessionManager {
    private static final String KEY_ACCESSIBILITY_AGREEMENT = "accessibilityAgreement";
    private static final String KEY_DYNAMIC_PH_DIALOG_OPENED = "dynamicPhDialogOpened";
    private static final String KEY_IS_DATA_MIGRATED = "isDataMigrated";
    private static final String KEY_IS_DUAL_SIM = "isDualSim";
    private static final String KEY_LIST_LAYOUT = "list";
    private static final String KEY_SAMPLE_ADDED = "sampleAdded";
    private static final String KEY_SELECTED_SIM = "selectedSim";
    private static final String PREF_NAME = "AutomatuPref";
    private static final String TAG = "SessionManager";
    int PRIVATE_MODE = 0;
    Context _context;
    SharedPreferences.Editor editor;
    SharedPreferences pref;

    public SessionManager(Context context) {
        this._context = context;
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, 0);
        this.pref = sharedPreferences;
        this.editor = sharedPreferences.edit();
    }

    public void setDualSim(boolean setDualSim) {
        this.editor.putBoolean(KEY_IS_DUAL_SIM, setDualSim);
        this.editor.commit();
    }

    public boolean isDualSim() {
        return this.pref.getBoolean(KEY_IS_DUAL_SIM, false);
    }

    public void setSelectedSim(int selectedSim) {
        this.editor.putInt(KEY_SELECTED_SIM, selectedSim);
        this.editor.commit();
    }

    public int getSelectedSim() {
        return this.pref.getInt(KEY_SELECTED_SIM, 0);
    }

    public void setSampleAdded(boolean sampleAdded) {
        this.editor.putBoolean(KEY_SAMPLE_ADDED, sampleAdded);
        this.editor.commit();
    }

    public boolean isSampleAdded() {
        return this.pref.getBoolean(KEY_SAMPLE_ADDED, false);
    }

    public void setAccessibilityAgreed(boolean accessibilityAgreed) {
        this.editor.putBoolean(KEY_ACCESSIBILITY_AGREEMENT, accessibilityAgreed);
        this.editor.commit();
    }

    public boolean isAccessibilityAgreed() {
        return this.pref.getBoolean(KEY_ACCESSIBILITY_AGREEMENT, false);
    }

    public void setDataMigrated(boolean isDataMigrated) {
        this.editor.putBoolean(KEY_IS_DATA_MIGRATED, isDataMigrated);
        this.editor.commit();
    }

    public boolean isDataMigrated() {
        return this.pref.getBoolean(KEY_IS_DATA_MIGRATED, false);
    }

    public void setDynamicPhDialogOpened(boolean isDialogOpened) {
        this.editor.putBoolean(KEY_DYNAMIC_PH_DIALOG_OPENED, isDialogOpened);
        this.editor.commit();
    }

    public boolean isDynamicPhDialogOpened() {
        return this.pref.getBoolean(KEY_DYNAMIC_PH_DIALOG_OPENED, false);
    }

    public void setListLayout(String listLayout) {
        this.editor.putString(KEY_LIST_LAYOUT, listLayout);
        this.editor.commit();
    }

    public String getListLayout() {
        return this.pref.getString(KEY_LIST_LAYOUT, KEY_LIST_LAYOUT);
    }
}
