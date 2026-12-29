package com.jbntech.automatu.globalm;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.jbntech.automatu.R;
import com.jbntech.automatu.util.SessionManager;

/* JADX INFO: loaded from: classes3.dex */
public class PermissionMethods {
    private final int REQUEST_CODE = 1;
    private AlertDialog accessibilityAgreementDialog;
    private final Activity context;
    private final SessionManager sm;

    public PermissionMethods(Activity context) {
        this.context = context;
        this.sm = new SessionManager(context);
    }

    public void dialogToGrantPhoneStatePermission() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        builder.setTitle(this.context.getString(R.string.permission_request));
        builder.setMessage("Enable " + this.context.getString(R.string.app_name) + this.context.getString(R.string.read_phone_state_permission_message));
        builder.setPositiveButton(this.context.getString(R.string.grant_permission), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.globalm.PermissionMethods.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                PermissionMethods.this.requestPhoneStatePermission();
            }
        });
        builder.setCancelable(false);
        builder.create().show();
    }

    public void requestPhoneStatePermission() {
        if (ContextCompat.checkSelfPermission(this.context, "android.permission.READ_PHONE_STATE") == 0) {
            return;
        }
        ActivityCompat.requestPermissions(this.context, new String[]{"android.permission.READ_PHONE_STATE", "android.permission.CALL_PHONE"}, 1);
    }

    public void dialogToEnableAccessibility() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        builder.setTitle(this.context.getString(R.string.permission_request));
        builder.setMessage(this.context.getString(R.string.enable_accessibility1) + this.context.getString(R.string.app_name) + this.context.getString(R.string.enable_accessibility2) + this.context.getString(R.string.app_name) + this.context.getString(R.string.enable_accessibility3));
        builder.setPositiveButton(this.context.getString(R.string.agree), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.globalm.PermissionMethods.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                PermissionMethods.this.context.startActivityForResult(new Intent("android.settings.ACCESSIBILITY_SETTINGS"), 0);
            }
        });
        builder.setCancelable(false);
        builder.create().show();
    }

    public void accessibilityAgreement() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        builder.setTitle(R.string.accessibility_agreement_title);
        builder.setMessage(R.string.accessibility_agreement_description);
        builder.setCancelable(false);
        builder.setPositiveButton(this.context.getString(R.string.agree_button), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.globalm.PermissionMethods.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                PermissionMethods.this.sm.setAccessibilityAgreed(true);
                PermissionMethods.this.accessibilityAgreementDialog.dismiss();
            }
        });
        builder.setNegativeButton(this.context.getString(R.string.disagree_button), new DialogInterface.OnClickListener() { // from class: com.jbntech.automatu.globalm.PermissionMethods.4
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                System.exit(0);
            }
        });
        AlertDialog alertDialogCreate = builder.create();
        this.accessibilityAgreementDialog = alertDialogCreate;
        alertDialogCreate.show();
    }

    private void screenOverlayPermission() {
        if (Settings.canDrawOverlays(this.context)) {
            return;
        }
        this.context.startActivityForResult(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + this.context.getPackageName())), 1);
    }
}
