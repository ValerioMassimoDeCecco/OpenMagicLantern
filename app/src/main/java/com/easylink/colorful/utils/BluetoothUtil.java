package com.easylink.colorful.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.IBinder;
import android.text.format.Time;
import android.util.Log;
import com.easylink.colorful.callback.BluetoothCallback;
import com.easylink.colorful.callback.BluetoothConnectionPendingCallback;
import com.easylink.colorful.callback.BluetoothReadTimingCallback;
import com.easylink.colorful.constants.Actions;
import com.easylink.colorful.constants.Extras;
import com.easylink.colorful.service.BluetoothLEService;
import java.util.ArrayList;
import java.util.List;

/* Ported from the decompiled APK. Glide ArrayPool import/use removed:
 * ArrayPool.STANDARD_BUFFER_SIZE_BYTES (65536) is now a literal. */
public class BluetoothUtil implements BluetoothCallback {
    private static final int STANDARD_BUFFER_SIZE_BYTES = 65536;

    private static BluetoothUtil bluetoothUtil;
    private BluetoothConnectionPendingCallback bluetoothConnectionPendingCallback;
    private BluetoothLEService bluetoothLEService;
    private BluetoothReadTimingCallback bluetoothReadTimingCallback;
    private BluetoothCallback bluetoothServiceCallback;
    private boolean isServiceBind;
    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            bluetoothLEService = ((BluetoothLEService.BluetoothLEServiceBinder) iBinder).getService();
            bluetoothLEService.setBluetoothLEServiceCallback(BluetoothUtil.this);
            if (bluetoothServiceCallback != null) {
                if (bluetoothLEService.isBluetoothEnabled() && bluetoothLEService.isServiceStarted()) {
                    bluetoothServiceCallback.onBluetoothEnabled(true);
                } else {
                    bluetoothServiceCallback.onBluetoothEnabled(false);
                }
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            bluetoothLEService = null;
        }
    };

    public static class ExternalMicEqMode {
        public static final int ENERGIC = 0;
        public static final int ENERGIC_TWO = 4;
        public static final int RHYTHM = 1;
        public static final int RHYTHM_TWO = 5;
        public static final int ROLLING = 3;
        public static final int ROLLING_TWO = 7;
        public static final int SPECTRUM = 2;
        public static final int SPECTRUM_TWO = 6;
    }

    public static class LightMode {
        public static final int ALL = 0;
        public static final int CT = 3;
        public static final int RGB = 1;
        public static final int W = 2;
    }

    private BluetoothUtil() {
    }

    public static BluetoothUtil getInstance() {
        if (bluetoothUtil == null) {
            synchronized (BluetoothUtil.class) {
                if (bluetoothUtil == null) {
                    bluetoothUtil = new BluetoothUtil();
                }
            }
        }
        return bluetoothUtil;
    }

    private void sendCommand(Context context, String action, Intent intent, boolean checkPending, boolean pendingFlag) {
        if (checkPending && bluetoothConnectionPendingCallback != null
                && bluetoothConnectionPendingCallback.getPendingDeviceCount() > 0) {
            bluetoothConnectionPendingCallback.onConnectionPending(pendingFlag);
            return;
        }
        if (bluetoothLEService != null && bluetoothLEService.isServiceStarted() && bluetoothLEService.isBluetoothEnabled()) {
            if (intent == null) {
                intent = new Intent();
            }
            intent.setClass(context, BluetoothLEService.class);
            intent.setAction(action);
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        }
    }

    public void bindService(Context context) {
        Intent intent = new Intent();
        intent.setClass(context, BluetoothLEService.class);
        isServiceBind = context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    public void connectDevice(Context context, String address) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CONNECT, intent, false, false);
    }

    public void disconnectDevice(Context context, String address) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_DISCONNECT, intent, false, false);
    }

    public void enableBluetooth() {
        if (bluetoothLEService == null || !bluetoothLEService.isServiceStarted() || bluetoothLEService.isBluetoothEnabled()) {
            return;
        }
        bluetoothLEService.enableBluetooth();
    }

    public boolean isBluetoothEnabled() {
        return bluetoothLEService != null && bluetoothLEService.isServiceStarted() && bluetoothLEService.isBluetoothEnabled();
    }

    @Override
    public void onBluetoothEnabled(boolean enabled) {
        if (bluetoothServiceCallback != null) {
            if (bluetoothLEService != null && bluetoothLEService.isServiceStarted() && bluetoothLEService.isBluetoothEnabled()) {
                bluetoothServiceCallback.onBluetoothEnabled(true);
            } else {
                bluetoothServiceCallback.onBluetoothEnabled(false);
            }
        }
    }

    @Override
    public void onConnectionStateChange(String name, String address, int state) {
        if (bluetoothServiceCallback == null || address == null) {
            return;
        }
        bluetoothServiceCallback.onConnectionStateChange(name, address, state);
    }

    @Override
    public void onDataRead(String address, byte[] value) {
        if (bluetoothServiceCallback != null) {
            bluetoothServiceCallback.onDataRead(address, value);
        }
        if (bluetoothReadTimingCallback != null) {
            bluetoothReadTimingCallback.onDataRead(address, value);
        }
    }

    @Override
    public void onScanResult(String name, String address) {
        if (bluetoothServiceCallback != null) {
            bluetoothServiceCallback.onScanResult(name, address);
        }
    }

    public void readConnectionState(Context context, String address) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_READ_CONNECTION_STATE, intent, false, false);
    }

    public void readTimingInformation(Context context, String address, boolean checkPending) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_READ_TIMING_INFORMATION, intent, true, checkPending);
    }

    public void releaseResource(Context context, String address) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_RELEASE_RESOURCE, intent, false, false);
    }

    public void scanLEDevice(Context context, boolean clear) {
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_SCAN_CLEAR, clear);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_SCAN, intent, false, false);
    }

    public void sendBrightnessChange(Context context, List<String> list, int brightness, int lightMode, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_BRIGHTNESS, brightness);
        intent.putExtra(Extras.BLUETOOTHLE_LIGHT_MODE, lightMode);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_BRIGHTNESS, intent, true, pendingFlag);
    }

    public void sendColor(Context context, List<String> list, int color, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_COLOR, color);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_COLOR, intent, true, pendingFlag);
    }

    public void sendColorTemperature(Context context, List<String> list, int warm, int cold, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_COLOR_WARM, warm);
        intent.putExtra(Extras.BLUETOOTHLE_COLOR_COLD, cold);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_COLOR_TEMPERATURE, intent, true, pendingFlag);
    }

    public void sendExternalMicEqMode(Context context, List<String> list, int mode, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_STREAMING_EXTERNAL_MIC_EQ_MODE, mode);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_STREAMING_EXTERNAL_MIC_EQ_MODE, intent, true, pendingFlag);
    }

    public void sendExternalMicOnOff(Context context, List<String> list, boolean on, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_STREAMING_EXTERNAL_MIC_ON_OFF, on);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_STREAMING_EXTERNAL_MIC_ON_OFF, intent, true, pendingFlag);
    }

    public void sendLightOn(Context context, List<String> list, boolean on, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_LIGHT_ON, on);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_LIGHT_ON, intent, true, pendingFlag);
    }

    public void sendMode(Context context, List<String> list, int mode, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_MODE, mode);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_MODE, intent, true, pendingFlag);
    }

    public void sendModeChangeSpeed(Context context, List<String> list, int speed, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_MODE_CHANGE_SPEED, speed);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_MODE_SPEED, intent, true, pendingFlag);
    }

    public void sendMusicAmplitude(Context context, List<String> list, int color, int brightness, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_COLOR, color);
        intent.putExtra(Extras.BLUETOOTHLE_BRIGHTNESS, brightness);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_MUSIC_AMPLITUDE, intent, true, pendingFlag);
    }

    public void sendPinSequence(Context context, List<String> list, int r, int g, int b, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_RGB_PIN_SEQUENCE, (r << 16) | (g << 8) | b);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_RGB_PIN_SEQUENCE, intent, true, pendingFlag);
    }

    public void sendRGBWCCTStatus(Context context, List<String> list, boolean rgbwOn, boolean z2, boolean z3, int lightMode, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        int flags = rgbwOn ? STANDARD_BUFFER_SIZE_BYTES : 0;
        if (z2) {
            flags |= 1;
        }
        if (z3) {
            flags |= 256;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_RGBW_ON, flags);
        intent.putExtra(Extras.BLUETOOTHLE_LIGHT_MODE, lightMode);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_RGBW_ON, intent, true, pendingFlag);
    }

    public void sendRGBWStatus(Context context, List<String> list, boolean rgbwOn, boolean z2, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        int flags = rgbwOn ? STANDARD_BUFFER_SIZE_BYTES : 0;
        if (z2) {
            flags |= 1;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_RGBW_ON, flags);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_RGBW_ON, intent, true, pendingFlag);
    }

    public void sendSence(Context context, List<String> list, int scene, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_SCENE, scene);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_SCENE, intent, true, pendingFlag);
    }

    public void sendSensitiveMode(Context context, List<String> list, int sensitive, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_STREAMING_EXTERNAL_MIC_SENSITIVE, sensitive);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_STREAMING_EXTERNAL_MIC_SENSITIVE, intent, true, pendingFlag);
    }

    public void sendSingleColor(Context context, List<String> list, int color, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_SINGLE_COLOR, color);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_SINGLE_COLOR, intent, true, pendingFlag);
    }

    public void sendSymphonyPoint(Context context, List<String> list, int point, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_SYMPHONY_POINT, point);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_SYMPHONY_POINT, intent, true, pendingFlag);
    }

    public void sendSystemTime(Context context, String address, boolean pendingFlag) {
        LogUtil.INSTANCE.d(LogUtil.TAG_SEND, "sendSystemTime:发送系统时间");
        if (address == null || address.isEmpty()) {
            return;
        }
        Time time = new Time();
        time.setToNow();
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        intent.putExtra(Extras.BLUETOOTHLE_TIMING_HOUR_MINUTE_SECOND, (time.hour << 16) | (time.minute << 8) | time.second);
        intent.putExtra(Extras.BLUETOOTHLE_TIMING_WEEKS, time.weekDay);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_SYSTEM_TIME_STATUS, intent, true, pendingFlag);
    }

    public void sendTimingStatus(Context context, List<String> list, int hour, int minute, int second, int weeks, int mode, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_TIMING_HOUR_MINUTE_SECOND, (hour << 16) | (minute << 8) | second);
        intent.putExtra(Extras.BLUETOOTHLE_TIMING_WEEKS, weeks);
        intent.putExtra(Extras.BLUETOOTHLE_TIMING_MODE, mode);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_TIMING_STATUS, intent, true, pendingFlag);
    }

    public void setBluetoothConnectionPendingCallback(BluetoothConnectionPendingCallback callback) {
        this.bluetoothConnectionPendingCallback = callback;
    }

    public void setBluetoothReadTimingCallback(BluetoothReadTimingCallback callback) {
        this.bluetoothReadTimingCallback = callback;
    }

    public void setBluetoothServiceCallback(BluetoothCallback callback) {
        this.bluetoothServiceCallback = callback;
    }

    public void stopScanLEDevice(Context context) {
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_SCAN_STOP, null, false, false);
    }

    public void unbindService(Context context) {
        if (isServiceBind) {
            context.unbindService(serviceConnection);
            isServiceBind = false;
        }
        bluetoothLEService = null;
    }

    /* Single-address overloads mirroring the original. */
    public void sendColor(Context context, String address, int color, boolean pendingFlag) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        intent.putExtra(Extras.BLUETOOTHLE_COLOR, color);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_COLOR, intent, true, pendingFlag);
    }

    public void sendLightOn(Context context, String address, boolean on, boolean pendingFlag) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        intent.putExtra(Extras.BLUETOOTHLE_LIGHT_ON, on);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_LIGHT_ON, intent, true, pendingFlag);
    }

    public void sendMode(Context context, String address, int mode, boolean pendingFlag) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        intent.putExtra(Extras.BLUETOOTHLE_MODE, mode);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_MODE, intent, true, pendingFlag);
    }

    public void sendModeChangeSpeed(Context context, String address, int speed, boolean pendingFlag) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        intent.putExtra(Extras.BLUETOOTHLE_MODE_CHANGE_SPEED, speed);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_MODE_SPEED, intent, true, pendingFlag);
    }

    public void sendBrightnessChange(Context context, List<String> list, int brightness, boolean pendingFlag) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST, new ArrayList<>(list));
        intent.putExtra(Extras.BLUETOOTHLE_BRIGHTNESS, brightness);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_BRIGHTNESS, intent, true, pendingFlag);
    }

    public void sendMusicAmplitude(Context context, String address, int color, int brightness, boolean pendingFlag) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        intent.putExtra(Extras.BLUETOOTHLE_COLOR, color);
        intent.putExtra(Extras.BLUETOOTHLE_BRIGHTNESS, brightness);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_MUSIC_AMPLITUDE, intent, true, pendingFlag);
    }

    public void sendBrightnessChange(Context context, String address, int brightness, boolean pendingFlag) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        intent.putExtra(Extras.BLUETOOTHLE_BRIGHTNESS, brightness);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_CHANGE_BRIGHTNESS, intent, true, pendingFlag);
    }

    public void sendTimingStatus(Context context, String address, int hour, int minute, int second, int weeks, int mode, boolean pendingFlag) {
        if (address == null || address.isEmpty()) {
            return;
        }
        Intent intent = new Intent();
        intent.putExtra(Extras.BLUETOOTHLE_ADDRESS, address);
        intent.putExtra(Extras.BLUETOOTHLE_TIMING_HOUR_MINUTE_SECOND, (hour << 16) | (minute << 8) | second);
        intent.putExtra(Extras.BLUETOOTHLE_TIMING_WEEKS, weeks);
        intent.putExtra(Extras.BLUETOOTHLE_TIMING_MODE, mode);
        sendCommand(context, Actions.BLUETOOTH_LE_SERVICE_TIMING_STATUS, intent, true, pendingFlag);
    }
}
