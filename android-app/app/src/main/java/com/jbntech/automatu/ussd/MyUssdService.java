package com.jbntech.automatu.ussd;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import java.util.ArrayList;
import java.util.List;

/** Accessibility bridge for carrier USSD dialogs. */
public class MyUssdService extends AccessibilityService {
    private static final String TAG = "MYUSSD";
    private static AccessibilityNodeInfo currentRoot;
    private static String lastHandledScreen;

    @Override
    public void onInterrupt() { }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        // Keep capabilities declared in ussd_service.xml, especially
        // canRetrieveWindowContent, when changing the event mask at runtime.
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) info = new AccessibilityServiceInfo();
        info.packageNames = new String[] { "com.android.phone" };
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                | AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        info.notificationTimeout = 100;
        setServiceInfo(info);
        Log.d(TAG, "USSD accessibility service connected");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent incoming) {
        if (incoming == null || MyUssdController.instance == null
                || !MyUssdController.instance.isActive) return;
        int type = incoming.getEventType();
        if (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && type != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) return;
        CharSequence packageName = incoming.getPackageName();
        if (packageName != null && !"com.android.phone".contentEquals(packageName)) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null || !samePackage(root.getPackageName(), packageName)) {
            root = incoming.getSource();
        }
        if (root == null) return;
        List<AccessibilityNodeInfo> nodes = new ArrayList<>();
        collectNodes(root, nodes);
        boolean hasInput = hasInput(nodes);
        String message = readEventText(incoming);
        if (message.isEmpty()) message = readVisibleText(nodes);
        if (message.isEmpty()) return;

        String signature = screenSignature(incoming, nodes, hasInput);
        synchronized (MyUssdService.class) {
            if (signature.equals(lastHandledScreen)) return;
            lastHandledScreen = signature;
            if (currentRoot != null) currentRoot.recycle();
            currentRoot = AccessibilityNodeInfo.obtain(root);
        }

        if (hasInput) {
            performGlobalAction(GLOBAL_ACTION_BACK);
            MyUssdController controller = MyUssdController.getInstance();
            if (controller.callbackResponse != null) controller.callbackResponse.responseMessage(message);
        } else {
            MyUssdController controller = MyUssdController.getInstance();
            if (controller.callbackMessage != null) {
                controller.callbackMessage.responseMessage(message);
            }
        }
    }

    @Override
    public void onDestroy() {
        synchronized (MyUssdService.class) {
            if (currentRoot != null) currentRoot.recycle();
            currentRoot = null;
            lastHandledScreen = null;
        }
        super.onDestroy();
    }

    private static String screenSignature(AccessibilityEvent event, List<AccessibilityNodeInfo> nodes,
                                          boolean hasInput) {
        StringBuilder value = new StringBuilder().append(event.getPackageName()).append('|')
                .append(event.getClassName()).append('|').append(hasInput).append('|')
                .append(event.getText());
        if (event.getText().isEmpty()) value.append('|').append(readVisibleText(nodes));
        return value.toString();
    }

    private static boolean samePackage(CharSequence first, CharSequence second) {
        return first != null && second != null && first.toString().contentEquals(second);
    }

    private static boolean hasInput(List<AccessibilityNodeInfo> nodes) {
        for (AccessibilityNodeInfo node : nodes) {
            CharSequence cls = node.getClassName();
            if (node.isEditable() || (cls != null && cls.toString().contains("EditText"))) return true;
        }
        return false;
    }

    private static String readEventText(AccessibilityEvent event) {
        StringBuilder text = new StringBuilder();
        for (CharSequence item : event.getText()) {
            if (item == null) continue;
            String value = item.toString().trim();
            if (value.isEmpty() || value.equals("[]")) continue;
            if (text.length() > 0) text.append(' ');
            text.append(value);
        }
        return text.toString();
    }

    private static String readVisibleText(List<AccessibilityNodeInfo> nodes) {
        StringBuilder text = new StringBuilder();
        for (AccessibilityNodeInfo node : nodes) {
            CharSequence cls = node.getClassName();
            if (node.isEditable() || (cls != null && cls.toString().toLowerCase().contains("button"))) continue;
            CharSequence value = node.getText();
            if (value != null && value.length() > 0 && !value.toString().trim().equals("[]")) {
                if (text.length() > 0) text.append(' ');
                text.append(value);
            }
        }
        return text.toString();
    }

    private static void collectNodes(AccessibilityNodeInfo node, List<AccessibilityNodeInfo> out) {
        if (node == null) return;
        out.add(node);
        for (int i = 0; i < node.getChildCount(); i++) collectNodes(node.getChild(i), out);
    }

    private static List<AccessibilityNodeInfo> currentNodes() {
        List<AccessibilityNodeInfo> nodes = new ArrayList<>();
        AccessibilityNodeInfo snapshot;
        synchronized (MyUssdService.class) {
            snapshot = currentRoot == null ? null : AccessibilityNodeInfo.obtain(currentRoot);
        }
        if (snapshot != null) {
            collectNodes(snapshot, nodes);
            snapshot.recycle();
        }
        return nodes;
    }

    private static void setUSSDOptionToTextField(String code) {
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfoCompat.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, code);
        for (AccessibilityNodeInfo node : currentNodes()) {
            if (node.isEditable() || (node.getClassName() != null
                    && node.getClassName().toString().contains("EditText"))) {
                if (node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) return;
            }
        }
        Log.w(TAG, "No editable USSD input accepted the option");
    }

    private static void clickPositiveButton() {
        List<AccessibilityNodeInfo> nodes = currentNodes();
        AccessibilityNodeInfo fallback = null;
        int buttonCount = 0;
        for (AccessibilityNodeInfo node : nodes) {
            CharSequence cls = node.getClassName();
            boolean button = cls != null && cls.toString().toLowerCase().contains("button");
            if (!button && !node.isClickable()) continue;
            CharSequence label = node.getText();
            String normalized = label == null ? "" : label.toString().trim().toLowerCase();
            if (fallback == null) fallback = node;
            buttonCount++;
            if (normalized.equals("send") || normalized.equals("ok") || normalized.equals("yes")
                    || normalized.equals("continue") || normalized.equals("submit")) {
                if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return;
            }
        }
        // Android's standard USSD dialog has Cancel at index 0 and Send/OK at index 1.
        if (buttonCount > 1) {
            for (AccessibilityNodeInfo node : nodes) {
                CharSequence cls = node.getClassName();
                if (cls != null && cls.toString().toLowerCase().contains("button")) {
                    String label = node.getText() == null ? "" : node.getText().toString().toLowerCase();
                    if (label.contains("cancel") || label.contains("close")) continue;
                    if (node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return;
                }
            }
        } else if (fallback != null && fallback.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            return;
        }
        Log.w(TAG, "Could not locate a positive USSD dialog button");
    }

    public static void sendCode(String code) {
        setUSSDOptionToTextField(code);
        clickPositiveButton();
    }

    public static void beginSession() {
        synchronized (MyUssdService.class) {
            lastHandledScreen = null;
            if (currentRoot != null) currentRoot.recycle();
            currentRoot = null;
        }
    }

    public static void cancelUssdDialog() { clickButtonByLabel("cancel"); }
    public static void cancelUssdDialogOnFinalMessage() { clickPositiveButton(); }

    private static void clickButtonByLabel(String label) {
        for (AccessibilityNodeInfo node : currentNodes()) {
            CharSequence cls = node.getClassName();
            CharSequence text = node.getText();
            if (cls != null && cls.toString().toLowerCase().contains("button") && text != null
                    && text.toString().toLowerCase().contains(label)) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return;
            }
        }
        Log.w(TAG, "Could not locate USSD " + label + " button");
    }
}
