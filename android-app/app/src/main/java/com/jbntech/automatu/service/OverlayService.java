package com.jbntech.automatu.service;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import com.jbntech.automatu.R;

/* JADX INFO: loaded from: classes3.dex */
public class OverlayService extends Service {
    private View overlayView;
    private WindowManager windowManager;

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        showOverlay();
        return 1;
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        new Handler().postDelayed(new Runnable() { // from class: com.jbntech.automatu.service.OverlayService.1
            @Override // java.lang.Runnable
            public void run() {
                OverlayService.this.removeOverlay();
            }
        }, 500L);
    }

    private void showOverlay() {
        this.windowManager = (WindowManager) getSystemService("window");
        this.overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, (ViewGroup) null);
        this.windowManager.addView(this.overlayView, new WindowManager.LayoutParams(-1, -1, 2038, 40, -3));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeOverlay() {
        View view;
        WindowManager windowManager = this.windowManager;
        if (windowManager == null || (view = this.overlayView) == null) {
            return;
        }
        windowManager.removeView(view);
    }
}
