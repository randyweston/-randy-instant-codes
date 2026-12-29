package com.jbntech.automatu.ussd;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import com.jbntech.automatu.R;
import com.jbntech.automatu.listeners.USSDExecutionStatusListener;
import com.jbntech.automatu.listeners.USSDExecutionStatusListenerHandler;
import com.jbntech.automatu.repository.NoticesRepository;
import com.jbntech.automatu.repository.TransactionHistoryRepository;
import com.jbntech.automatu.room.entities.NoticesEntity;
import com.jbntech.automatu.room.entities.TransactionHistoryEntity;
import com.jbntech.automatu.service.OverlayService;
import com.jbntech.automatu.service.USSDNotificationService;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class UssdInteractions implements USSDExecutionStatusListener {
    private final Context context;
    private Intent overlayIntent;
    private int COUNT_OPTIONS = 0;
    private boolean isOneTimeExecution = true;
    private final MyUssdCall ussdCall = MyUssdController.getInstance();
    private USSDExecutionStatusListener ussdExecutionStatusListener = new USSDExecutionStatusListenerHandler();

    public UssdInteractions(Context context) {
        this.context = context;
    }

    public void runUSSD(int simSlot, String ussdCode, ArrayList<String> ussdData, String ussdName, boolean isOneTimeExecution) {
        MyUssdController.getInstance().isActive = true;
        executeUssdTransaction(simSlot, ussdCode, ussdData, ussdName, isOneTimeExecution, null);
    }

    public void runUSSD(int simSlot, String ussdCode, ArrayList<String> ussdData, String ussdName, boolean isOneTimeExecution, String ussdId) {
        MyUssdController.getInstance().isActive = true;
        executeUssdTransaction(simSlot, ussdCode, ussdData, ussdName, isOneTimeExecution, ussdId);
    }

    private void executeUssdTransaction(int simSlot, String ussdCode, final ArrayList<String> ussdData, final String ussdName, final boolean isOneTimeExecution, final String ussdId) {
        this.COUNT_OPTIONS = 0;
        this.isOneTimeExecution = isOneTimeExecution;
        Log.d("USSD", "count: " + this.COUNT_OPTIONS + ", NO_OF_EXECUTIONS: " + isOneTimeExecution + ", isActive: " + MyUssdController.getInstance().isActive);
        this.ussdCall.invokeUssdCall(ussdCode, simSlot, new CallbackResponse() { // from class: com.jbntech.automatu.ussd.UssdInteractions.1
            @Override // com.jbntech.automatu.ussd.CallbackResponse
            public void responseMessage(String message) {
                if (UssdInteractions.this.COUNT_OPTIONS < ussdData.size()) {
                    UssdInteractions.this.sendUSSDData(ussdData, ussdName, ussdId);
                    UssdInteractions.this.COUNT_OPTIONS++;
                } else {
                    if (isOneTimeExecution) {
                        return;
                    }
                    MyUssdController.getInstance().cancelUssdDialog();
                    UssdInteractions.this.handleFinalMessage(message, ussdName, ussdId);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendUSSDData(final ArrayList<String> arrayData, final String ussdName, final String ussdId) {
        this.ussdCall.sendOption(arrayData.get(this.COUNT_OPTIONS), new CallbackMessage() { // from class: com.jbntech.automatu.ussd.UssdInteractions.2
            @Override // com.jbntech.automatu.ussd.CallbackMessage
            public void responseMessage(String message) {
                if (UssdInteractions.this.isOneTimeExecution) {
                    UssdInteractions.this.handleFinalMessage(message, ussdName, ussdId);
                } else {
                    MyUssdController.getInstance().cancelUssdDialog();
                    UssdInteractions.this.handleFinalMessage(message, ussdName, ussdId);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFinalMessage(String message, String ussdName, String ussdId) {
        String strSubstring = normalizeFinalMessage(message);
        if (strSubstring.isEmpty()) {
            MyUssdController.getInstance().isActive = false;
            transactionStatus(0, "No readable USSD response was received.");
            batchExecutionComplete(ussdId, "No readable USSD response was received.",
                    this.context.getString(R.string.failed));
            return;
        }
        TransactionHistoryEntity transactionHistoryEntity = new TransactionHistoryEntity();
        transactionHistoryEntity.setMessage(ussdName + StringUtils.SPACE + strSubstring);
        ArrayList arrayList = new ArrayList();
        arrayList.add(transactionHistoryEntity);
        final String notificationMessage = ussdName + ". " + strSubstring;
        new Thread(() -> {
            new TransactionHistoryRepository().insertListSync(arrayList);
            String createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
            new NoticesRepository().insertOneSync(new NoticesEntity(null, notificationMessage, createdAt));
            sendNotificationBroadcast(ussdName, notificationMessage);
        }).start();
        transactionStatus(1, strSubstring);
        batchExecutionComplete(ussdId, strSubstring, this.context.getString(R.string.success));
        MyUssdController.getInstance().isActive = false;
    }

    private static String normalizeFinalMessage(String message) {
        if (message == null) return "";
        String result = message.trim();
        // Older service versions passed List.toString() output such as "[Balance: 5]".
        if (result.length() >= 2 && result.charAt(0) == '[' && result.charAt(result.length() - 1) == ']') {
            result = result.substring(1, result.length() - 1).trim();
        }
        return result.equals("[]") ? "" : result;
    }

    private void sendNotificationBroadcast(String notificationTitle, String notifMessage) {
        Intent intent = new Intent(this.context, (Class<?>) USSDNotificationService.class);
        intent.putExtra("notificationTitle", notificationTitle);
        intent.putExtra("notificationMessage", notifMessage);
        this.context.sendBroadcast(intent);
    }

    @Override // com.jbntech.automatu.listeners.USSDExecutionStatusListener
    public void transactionStatus(int status, String message) {
        this.ussdExecutionStatusListener.transactionStatus(status, message);
    }

    @Override // com.jbntech.automatu.listeners.USSDExecutionStatusListener
    public void batchExecutionComplete(String ussdId, String message, String status) {
        this.ussdExecutionStatusListener.batchExecutionComplete(ussdId, message, status);
    }

    public void onUSSDTransactionCompleted(USSDExecutionStatusListener ussdExecutionStatusListener) {
        this.ussdExecutionStatusListener = ussdExecutionStatusListener;
    }

    private void startOverlay() {
        Intent intent = new Intent(this.context, (Class<?>) OverlayService.class);
        this.overlayIntent = intent;
        this.context.startService(intent);
    }

    private void stopOverlay() {
        this.context.stopService(this.overlayIntent);
    }
}
