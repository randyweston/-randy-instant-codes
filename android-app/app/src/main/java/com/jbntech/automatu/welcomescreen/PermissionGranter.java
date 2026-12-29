package com.jbntech.automatu.welcomescreen;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import com.jbntech.automatu.MainActivity2;
import com.jbntech.automatu.globalm.PermissionMethods;
import com.jbntech.automatu.ussd.MyUssdController;
import com.jbntech.automatu.util.SessionManager;

/* JADX INFO: loaded from: classes3.dex */
public class PermissionGranter extends Activity {
    private final int REQUEST_CODE = 1;
    private PermissionMethods pm;
    private SessionManager sm;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.pm = new PermissionMethods(this);
        this.sm = new SessionManager(this);
    }

    @Override // android.app.Activity
    protected void onStart() {
        super.onStart();
        this.pm.requestPhoneStatePermission();
        if (MyUssdController.getInstance().isAccessibilityServiceEnabled(this)) {
            Log.d("ACCESSIBILITY SERVICE", "enabled");
            startActivity(new Intent(this, (Class<?>) MainActivity2.class));
            finish();
        } else {
            Log.d("Accessibility service", "disabled");
            MyUssdController.getInstance().dialogToEnableAccessibility(this);
        }
        if (this.sm.isAccessibilityAgreed()) {
            return;
        }
        this.pm.accessibilityAgreement();
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == 1 && (grantResults.length <= 0 || grantResults[0] != 0)) {
            this.pm.dialogToGrantPhoneStatePermission();
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}
