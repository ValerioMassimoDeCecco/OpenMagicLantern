package com.easylink.colorful.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.easylink.colorful.constants.Actions;
import com.easylink.colorful.constants.Extras;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/* Ported from the decompiled APK. defpackage.zl0 (the global/local broadcast
 * bus) is replaced with a small in-process delivery registry so the original
 * action/extras contract and message codes are preserved without the
 * androidx.localbroadcastmanager dependency:
 *   ACTION_CHECK_PERMISSION / ACTION_REQUEST_PERMISSION / ACTION_REQUEST_PERMISSION_RESULT
 *   sendPermissionsMessage  -> Handler.Message.what == 100, bundle PERMISSION_NAME
 *   sendPermissionsMessageResult -> Handler.Message.what == 101, delivered only when
 *                                  PERMISSION_RESULT == 1
 */
public class PermissionsBroadcastUtils {
    private static final Map<String, List<BroadcastReceiver>> receiversByAction = new HashMap<>();
    private static final Map<BroadcastReceiver, Context> receiverContexts = new WeakHashMap<>();

    public static void sendCheckPermissionBroadcast(Context context) {
        sendBroadcast(context, new Intent(Actions.ACTION_CHECK_PERMISSION));
    }

    public static void sendPermissionsMessage(Intent intent, Handler handler) {
        Message messageObtain = Message.obtain();
        Bundle bundle = new Bundle();
        bundle.putStringArray(Extras.PERMISSION_NAME, intent.getStringArrayExtra(Extras.PERMISSION_NAME));
        messageObtain.what = 100;
        messageObtain.setData(bundle);
        handler.sendMessage(messageObtain);
    }

    public static void sendPermissionsMessageResult(Intent intent, Handler handler) {
        Message messageObtain = Message.obtain();
        messageObtain.what = 101;
        int intExtra = intent.getIntExtra(Extras.PERMISSION_RESULT, 0);
        messageObtain.arg1 = intExtra;
        if (intExtra == 1) {
            handler.sendMessage(messageObtain);
        }
    }

    public static void sendRequestPermissionBroadcast(Context context, String[] strArr) {
        sendBroadcast(context, permissionIntent(Actions.ACTION_REQUEST_PERMISSION, strArr));
    }

    public static void sendRequestPermissionResultBroadcast(Context context, boolean z, String[] strArr) {
        Intent intent = permissionIntent(Actions.ACTION_REQUEST_PERMISSION_RESULT, strArr);
        intent.putExtra(Extras.PERMISSION_RESULT, z ? 1 : 0);
        sendBroadcast(context, intent);
    }

    private static Intent permissionIntent(String action, String[] names) {
        Intent intent = new Intent(action);
        intent.putExtra(Extras.PERMISSION_NAME, names);
        return intent;
    }

    public static void sendBroadcast(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) {
            return;
        }
        List<BroadcastReceiver> receivers;
        synchronized (receiversByAction) {
            List<BroadcastReceiver> registered = receiversByAction.get(action);
            receivers = registered == null ? null : new ArrayList<>(registered);
        }
        if (receivers == null) {
            return;
        }
        for (BroadcastReceiver receiver : receivers) {
            Context receiverContext = receiverContexts.get(receiver);
            if (receiverContext != null) {
                receiver.onReceive(receiverContext, intent);
            }
        }
    }

    public static void registerLocalReceiver(Context context, BroadcastReceiver receiver,
                                             IntentFilter filter) {
        if (context == null || receiver == null || filter == null) {
            return;
        }
        receiverContexts.put(receiver, context.getApplicationContext() != null
                ? context.getApplicationContext() : context);
        List<String> actionList = new ArrayList<>();
        int count = filter.countActions();
        for (int i = 0; i < count; i++) {
            String action = filter.getAction(i);
            if (action != null) {
                actionList.add(action);
            }
        }
        synchronized (receiversByAction) {
            for (String action : actionList) {
                receiversByAction.computeIfAbsent(action, k -> new ArrayList<>()).add(receiver);
            }
        }
    }

    public static void unregisterLocalReceiver(Context context, BroadcastReceiver receiver) {
        if (receiver == null) {
            return;
        }
        receiverContexts.remove(receiver);
        synchronized (receiversByAction) {
            for (Map.Entry<String, List<BroadcastReceiver>> entry : receiversByAction.entrySet()) {
                entry.getValue().remove(receiver);
            }
        }
    }
}
