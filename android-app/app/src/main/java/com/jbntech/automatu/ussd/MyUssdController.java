package com.jbntech.automatu.ussd;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.telecom.PhoneAccountHandle;
import android.telecom.TelecomManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.accessibility.AccessibilityManager;
import com.jbntech.automatu.MyApplication;
import com.jbntech.automatu.R;
import java.util.List;
import org.apache.commons.lang3.BooleanUtils;

/* JADX INFO: loaded from: classes3.dex */
public class MyUssdController implements MyUssdCall {
    private static final String LOGTAG = "Accessibility";
    protected static MyUssdController instance;
    protected CallbackMessage callbackMessage;
    protected CallbackResponse callbackResponse;
    public Boolean isActive = true;

    public static synchronized MyUssdController getInstance() {
        if (instance == null) {
            instance = new MyUssdController(MyApplication.getContext());
        }
        return instance;
    }

    private MyUssdController(Context context) {
    }

    @Override // com.jbntech.automatu.ussd.MyUssdCall
    public void sendOption(String text, CallbackMessage callbackMessage) {
        this.callbackMessage = callbackMessage;
        MyUssdService.sendCode(text);
    }

    @Override // com.jbntech.automatu.ussd.MyUssdCall
    public void invokeUssdCall(String shortCode, int simSlot, CallbackResponse callbackResponse) {
        this.callbackResponse = callbackResponse;
        this.callbackMessage = null;
        MyUssdService.beginSession();
        callSIM(shortCode, simSlot);
    }

    public void cancelUssdDialog() {
        MyUssdService.cancelUssdDialog();
    }

    public void cancelUssdDialogOnFinalMessage() {
        MyUssdService.cancelUssdDialogOnFinalMessage();
    }

    private void callSIM(String number, int slot) {
        String[] strArr = {"extra_asus_dial_use_dualsim", "com.android.phone.extra.slot", "slot", "simslot", "sim_slot", "subscription", "Subscription", "phone", "com.android.phone.DialingMode", "simSlot", "slot_id", "simId", "simnum", "phone_type", "slotId", "slotIdx"};
        Uri uriFromParts = Uri.fromParts("tel", number, "");
        Bundle bundle = new Bundle();
        bundle.putParcelable("com.android.phone.force.slot", Uri.parse(BooleanUtils.TRUE));
        bundle.putParcelable("Cdma_Supp", Uri.parse(BooleanUtils.TRUE));
        for (int i = 0; i < 16; i++) {
            bundle.putParcelable(strArr[i], Uri.parse("0"));
        }
        TelecomManager telecomManager = (TelecomManager) MyApplication.getContext().getSystemService("telecom");
        List<PhoneAccountHandle> callCapablePhoneAccounts = telecomManager.getCallCapablePhoneAccounts();
        if (callCapablePhoneAccounts != null && callCapablePhoneAccounts.size() > slot) {
            bundle.putParcelable("android.telecom.extra.PHONE_ACCOUNT_HANDLE", callCapablePhoneAccounts.get(slot));
        }
        telecomManager.placeCall(uriFromParts, bundle);
    }

    public boolean isAccessibilityServiceEnabled(Context context) {
        AccessibilityManager accessibilityManager = (AccessibilityManager) context.getSystemService("accessibility");
        if (accessibilityManager == null) {
            return false;
        }
        for (AccessibilityServiceInfo accessibilityServiceInfo : accessibilityManager.getInstalledAccessibilityServiceList()) {
            if (accessibilityServiceInfo.getId().contains(context.getPackageName())) {
                Log.d("ACCESS", accessibilityServiceInfo.getId());
                return checkServiceForApp(context, accessibilityServiceInfo.getId().replace("/", ""));
            }
        }
        return false;
    }

    private static boolean checkServiceForApp(Context context, String service) {
        int i;
        try {
            i = Settings.Secure.getInt(context.getContentResolver(), "accessibility_enabled");
            Log.d(LOGTAG, "ACCESSIBILITY: " + i);
        } catch (Settings.SettingNotFoundException e) {
            Log.d(LOGTAG, "Error finding setting, default accessibility to not found: " + e.getMessage());
            i = 0;
        }
        TextUtils.SimpleStringSplitter simpleStringSplitter = new TextUtils.SimpleStringSplitter(':');
        if (i == 1) {
            Log.d(LOGTAG, "***ACCESSIBILIY IS ENABLED***: ");
            String string = Settings.Secure.getString(context.getContentResolver(), "enabled_accessibility_services");
            Log.d(LOGTAG, "Setting: " + string);
            if (string != null) {
                simpleStringSplitter.setString(string);
                while (simpleStringSplitter.hasNext()) {
                    String next = simpleStringSplitter.next();
                    Log.d(LOGTAG, "Setting splitter: " + next);
                    Log.d("PACKAGE", context.getPackageName());
                    if (next.contains(context.getPackageName())) {
                        Log.d(LOGTAG, "We've found the correct setting - accessibility is switched on!");
                        return true;
                    }
                }
            }
            Log.d(LOGTAG, "***END***");
        } else {
            Log.d(LOGTAG, "***ACCESSIBILIY IS DISABLED***");
        }
        return false;
    }

    public void openAccessibilitySettings(final Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(LOGTAG);
        builder.setMessage("You must enable accessibility for this app before using");
        builder.setPositiveButton("Enable", new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ussd.MyUssdController.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                activity.startActivityForResult(new Intent("android.settings.ACCESSIBILITY_SETTINGS"), 1);
            }
        });
        builder.create().show();
    }

    public void dialogToEnableAccessibility(final Activity activity) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle(activity.getString(R.string.permission_request));
        builder.setMessage(activity.getString(R.string.enable_accessibility1) + activity.getString(R.string.app_name) + activity.getString(R.string.enable_accessibility2) + activity.getString(R.string.app_name) + activity.getString(R.string.enable_accessibility3));
        builder.setPositiveButton(activity.getString(R.string.agree), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.ussd.MyUssdController.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                activity.startActivityForResult(new Intent("android.settings.ACCESSIBILITY_SETTINGS"), 0);
            }
        });
        builder.setCancelable(false);
        builder.create().show();
    }
}
