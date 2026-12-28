package com.easylink.colorful.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import androidx.core.content.ContextCompat;
import com.easylink.colorful.beans.DeviceBean;
import com.easylink.colorful.callback.BluetoothCallback;
import com.easylink.colorful.constants.Actions;
import com.easylink.colorful.constants.Extras;
import com.easylink.colorful.constants.Global;
import com.easylink.colorful.constants.Permissions;
import com.easylink.colorful.data.ConnectDeviceControl;
import com.easylink.colorful.utils.IllegalDeviceUtil;
import com.easylink.colorful.utils.ListUtil;
import com.easylink.colorful.utils.LogUtil;
import com.easylink.colorful.utils.PermissionsBroadcastUtils;
import com.easylink.colorful.utils.ToastUtil;
import com.easylink.colorful.utils.Utils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import wl.smartled.rgb.R;

/* Ported from the decompiled APK. XXPermissions/defpackage.zl0/defpackage.mf/
 * defpackage.su0 helpers removed: local broadcasts use
 * PermissionsBroadcastUtils (LocalBroadcastManager), the BLE notification
 * channel and foreground notification use android.app.Notification APIs
 * directly, and permission denials are checked with
 * ContextCompat.checkSelfPermission. All GATT UUIDs, 9-byte packet formats,
 * 100 ms send loop, 5 ms pre-write sleep, LRU max 4, scan filters, state map
 * and notification channel/foreground details are preserved exactly. */
public class BluetoothLEService extends Service {
    private static final long AUTO_RECONNECT_DELAY_TIME = 500;
    private static final long AUTO_RECONNECT_TIMEOUT = 6000;
    private static final int MAX_GATT_NUMBER = 4;
    private static final int SEND_DATA_CHARACTERISTIC_INDEX = 0;
    private static final String SEND_DATA_CHARACTERISTIC_UUID = "0000fff3-0000-1000-8000-00805f9b34fb";
    private static final int SEND_DATA_SERVICE_INDEX = 1;
    private static final String SEND_DATA_SERVICE_UUID = "0000fff0-0000-1000-8000-00805f9b34fb";
    private static final String TAG = "BluetoothLEService";
    private static boolean isSendDatas1;
    private static boolean isSendDatas2;
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothCallback bluetoothLEServiceCallback;
    private ConnectDeviceControl connectDeviceControl;
    private boolean isStartScan;
    private ScanCallback scanCallback;
    private ScanSettings scanSettings;
    private BluetoothLeScanner scaner;
    private static byte[] sendDatas1 = new byte[9];
    private static byte[] sendDatas2 = new byte[9];
    private static Set<String> sendDataAddressSet = new HashSet<>();
    private boolean isStarted = false;
    private boolean isCheckingPermissions = false;
    private boolean isBluetoothEnabled = false;
    private final Map<String, BluetoothGatt> bluetoothGattMap = new ConcurrentHashMap<>();
    private final List<String> lruGattAddress = new CopyOnWriteArrayList<>();
    private String[] permission = Permissions.BLUETOOTH_MODE;
    private ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null || action.isEmpty() || !action.equals("android.bluetooth.adapter.action.STATE_CHANGED")) {
                return;
            }
            isBluetoothEnabled = bluetoothAdapter.isEnabled();
            if (bluetoothLEServiceCallback != null) {
                bluetoothLEServiceCallback.onBluetoothEnabled(isBluetoothEnabled);
            }
        }
    };
    private final BroadcastReceiver localReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            String[] strArr = Permissions.BLUETOOTH_MODE;
            if (action == null || action.isEmpty()) {
                return;
            }
            if (action.equals(Actions.ACTION_REQUEST_PERMISSION_RESULT)) {
                isCheckingPermissions = false;
                if (Arrays.equals(intent.getStringArrayExtra(Extras.PERMISSION_NAME), strArr)) {
                    PermissionsBroadcastUtils.sendPermissionsMessageResult(intent, handler);
                }
                return;
            }
            if (!action.equals(Actions.ACTION_CHECK_PERMISSION) || isCheckingPermissions) {
                return;
            }
            PermissionsBroadcastUtils.sendRequestPermissionBroadcast(BluetoothLEService.this, strArr);
            isCheckingPermissions = true;
        }
    };
    private final Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            if (message.what == 101) {
                int i = message.arg1;
                if (i == 1) {
                    enableBluetooth();
                } else {
                    isBluetoothEnabled = false;
                    stopSelf();
                }
            }
        }
    };
    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @Override
        public void onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
            super.onCharacteristicChanged(bluetoothGatt, bluetoothGattCharacteristic);
            bluetoothGattCharacteristic.getValue();
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i) {
            super.onCharacteristicRead(bluetoothGatt, bluetoothGattCharacteristic, i);
            if (i != 0 || bluetoothGattCharacteristic.getValue() == null) {
                return;
            }
            if (SEND_DATA_CHARACTERISTIC_UUID.equals(bluetoothGattCharacteristic.getUuid().toString())) {
                ConnectDeviceControl.INSTANCE.dealCharacteristicsVersion(bluetoothGatt, bluetoothGattCharacteristic, bluetoothGatt.getDevice().getAddress());
            }
            if (bluetoothLEServiceCallback != null) {
                bluetoothLEServiceCallback.onDataRead(bluetoothGatt.getDevice().getAddress(), bluetoothGattCharacteristic.getValue());
            }
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i) {
            super.onCharacteristicWrite(bluetoothGatt, bluetoothGattCharacteristic, i);
        }

        @Override
        public void onConnectionStateChange(BluetoothGatt bluetoothGatt, int i, int i2) {
            super.onConnectionStateChange(bluetoothGatt, i, i2);
            String address = bluetoothGatt.getDevice().getAddress();
            if (bluetoothLEServiceCallback != null) {
                bluetoothLEServiceCallback.onConnectionStateChange(bluetoothGatt.getDevice().getName(), address, GattState2DeviceState(i2));
            }
            if (i2 != 2) {
                if (i2 == 0) {
                    ConnectDeviceControl.INSTANCE.onDeviceDisconnected(address);
                }
            } else {
                try {
                    Thread.sleep(AUTO_RECONNECT_DELAY_TIME);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                bluetoothGatt.discoverServices();
            }
        }

        @Override
        public void onDescriptorWrite(BluetoothGatt bluetoothGatt, BluetoothGattDescriptor bluetoothGattDescriptor, int i) {
            super.onDescriptorWrite(bluetoothGatt, bluetoothGattDescriptor, i);
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt bluetoothGatt, int i) {
            super.onServicesDiscovered(bluetoothGatt, i);
            if (i != 0) {
                connectDeviceControl.dealServiceContent(bluetoothGatt);
            }
        }
    };

    private final class BleScanCallback extends ScanCallback {
        @Override
        public void onBatchScanResults(List<ScanResult> list) {
            super.onBatchScanResults(list);
        }

        @Override
        public void onScanFailed(int i) {
            super.onScanFailed(i);
        }

        @Override
        public void onScanResult(int i, ScanResult scanResult) {
            super.onScanResult(i, scanResult);
            ScanRecord scanRecord = scanResult.getScanRecord();
            processScanResult(scanResult.getDevice().getName(), scanResult.getDevice().getAddress(),
                    scanRecord != null ? scanRecord.getBytes() : null, scanResult.getRssi());
        }
    }

    public class BluetoothLEServiceBinder extends Binder {
        public BluetoothLEService getService() {
            return BluetoothLEService.this;
        }
    }

    private void Connect(Intent intent, boolean z) {
        String stringExtra = intent.getStringExtra(Extras.BLUETOOTHLE_ADDRESS);
        BluetoothGatt bluetoothGatt = this.bluetoothGattMap.get(stringExtra);
        if (!z) {
            if (bluetoothGatt != null) {
                bluetoothGatt.disconnect();
                bluetoothGatt.close();
                this.bluetoothGattMap.remove(stringExtra);
                BluetoothCallback bluetoothCallback = this.bluetoothLEServiceCallback;
                if (bluetoothCallback != null) {
                    bluetoothCallback.onConnectionStateChange(bluetoothGatt.getDevice().getName(), stringExtra, GattState2DeviceState(DeviceBean.DEVICE_STATE_DISCONNECTED));
                }
                return;
            }
            return;
        }
        if (bluetoothGatt != null) {
            bluetoothGatt.close();
            this.bluetoothGattMap.remove(stringExtra);
            BluetoothCallback bluetoothCallback2 = this.bluetoothLEServiceCallback;
            if (bluetoothCallback2 != null) {
                bluetoothCallback2.onConnectionStateChange(bluetoothGatt.getDevice().getName(), stringExtra, GattState2DeviceState(DeviceBean.DEVICE_STATE_DISCONNECTED));
            }
            bluetoothGatt = null;
        }
        if (bluetoothGatt != null) {
            bluetoothGatt.connect();
        } else {
            BluetoothDevice remoteDevice = this.bluetoothAdapter.getRemoteDevice(stringExtra);
            this.bluetoothGattMap.put(stringExtra, (Build.VERSION.SDK_INT < 23 || remoteDevice.getType() != 3)
                    ? remoteDevice.connectGatt(this, false, this.gattCallback)
                    : remoteDevice.connectGatt(this, false, this.gattCallback, 2));
        }
    }

    private int GattState2DeviceState(int i) {
        int i2 = DeviceBean.DEVICE_STATE_IDLE;
        if (i == 0) {
            return DeviceBean.DEVICE_STATE_DISCONNECTED;
        }
        if (i == 1) {
            return DeviceBean.DEVICE_STATE_CONNECTING;
        }
        if (i != 2) {
            return i != 3 ? i2 : DeviceBean.DEVICE_STATE_DISCONNECTING;
        }
        return DeviceBean.DEVICE_STATE_CONNECTED;
    }

    private void changeBrightness(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas2;
            bArr[0] = 126;
            bArr[1] = 4;
            bArr[2] = 1;
            bArr[3] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_BRIGHTNESS, 0);
            sendDatas2[4] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_LIGHT_MODE, 255);
            sendDatas2[5] = -1;
            sendDatas2[6] = -1;
            sendDatas2[7] = 0;
            sendDatas2[8] = -17;
            isSendDatas2 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changeColor(Intent intent) {
        if (bluetoothAdapter != null) {
            int intExtra = intent.getIntExtra(Extras.BLUETOOTHLE_COLOR, 0);
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 7;
            bArr[2] = 5;
            bArr[3] = 3;
            bArr[4] = (byte) ((intExtra >> 16) & 255);
            bArr[5] = (byte) ((intExtra >> 8) & 255);
            bArr[6] = (byte) (intExtra & 255);
            bArr[7] = 16;
            bArr[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
        }
    }

    private void changeColorTemperature(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 6;
            bArr[2] = 5;
            bArr[3] = 2;
            bArr[4] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_COLOR_WARM, 0);
            sendDatas1[5] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_COLOR_COLD, 0);
            sendDatas1[6] = -1;
            sendDatas1[7] = 8;
            sendDatas1[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
        }
    }

    private void changeExternalMicEqMode(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 7;
            bArr[2] = 3;
            bArr[3] = (byte) (intent.getIntExtra(Extras.BLUETOOTHLE_STREAMING_EXTERNAL_MIC_EQ_MODE, 0) + 128);
            sendDatas1[4] = 4;
            sendDatas1[5] = -1;
            sendDatas1[6] = -1;
            sendDatas1[7] = 0;
            sendDatas1[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changeExternalMicOnOff(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 4;
            bArr[2] = 7;
            bArr[3] = intent.getBooleanExtra(Extras.BLUETOOTHLE_STREAMING_EXTERNAL_MIC_ON_OFF, false) ? (byte) 1 : (byte) 0;
            sendDatas1[4] = -1;
            sendDatas1[5] = -1;
            sendDatas1[6] = -1;
            sendDatas1[7] = 0;
            sendDatas1[8] = -17;
            isSendDatas1 = true;
            isSendDatas2 = false;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changeExternalMicSensitive(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 4;
            bArr[2] = 6;
            bArr[3] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_STREAMING_EXTERNAL_MIC_SENSITIVE, 0);
            sendDatas1[4] = -1;
            sendDatas1[5] = -1;
            sendDatas1[6] = -1;
            sendDatas1[7] = 0;
            sendDatas1[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changeMode(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 5;
            bArr[2] = 3;
            bArr[3] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_MODE, 0);
            sendDatas1[4] = 6;
            sendDatas1[5] = -1;
            sendDatas1[6] = -1;
            sendDatas1[7] = 0;
            sendDatas1[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changeModeSpeed(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas2;
            bArr[0] = 126;
            bArr[1] = 4;
            bArr[2] = 2;
            bArr[3] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_MODE_CHANGE_SPEED, 0);
            sendDatas2[4] = -1;
            sendDatas2[5] = -1;
            sendDatas2[6] = -1;
            sendDatas2[7] = 0;
            sendDatas2[8] = -17;
            isSendDatas2 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changePinSequence(Intent intent) {
        if (bluetoothAdapter != null) {
            int intExtra = intent.getIntExtra(Extras.BLUETOOTHLE_RGB_PIN_SEQUENCE, 66051);
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 6;
            bArr[2] = -127;
            bArr[3] = (byte) ((intExtra >> 16) & 255);
            bArr[4] = (byte) ((intExtra >> 8) & 255);
            bArr[5] = (byte) (intExtra & 255);
            bArr[6] = -1;
            bArr[7] = 0;
            bArr[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changeRGBWStatus(Intent intent) {
        if (bluetoothAdapter != null) {
            int intExtra = intent.getIntExtra(Extras.BLUETOOTHLE_RGBW_ON, 255);
            int i = ((intExtra >> 16) & 1) == 1 ? 1 : 0;
            int i2 = (intExtra & 1) == 1 ? 1 : 0;
            int i3 = ((intExtra >> 8) & 1) == 1 ? 1 : 0;
            int i4 = i != 0 ? 224 : 0;
            if (i2 != 0) {
                i4 |= 16;
            }
            int intExtra2 = intent.getIntExtra(Extras.BLUETOOTHLE_LIGHT_MODE, 0);
            if (intExtra2 != 0 && intExtra2 != 1) {
                if (intExtra2 != 2) {
                    i = intExtra2 != 3 ? 0 : i3;
                } else {
                    i = i2;
                }
            }
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 4;
            bArr[2] = 4;
            bArr[3] = (byte) i4;
            bArr[4] = (byte) intExtra2;
            bArr[5] = (byte) i;
            bArr[6] = -1;
            bArr[7] = 0;
            bArr[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changeScene(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 5;
            bArr[2] = 49;
            bArr[3] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_SCENE, 0);
            sendDatas1[4] = 7;
            sendDatas1[5] = -1;
            sendDatas1[6] = -1;
            sendDatas1[7] = 1;
            sendDatas1[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void changeSingleColor(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 5;
            bArr[2] = 5;
            bArr[3] = 1;
            bArr[4] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_SINGLE_COLOR, 0);
            sendDatas1[5] = -1;
            sendDatas1[6] = -1;
            sendDatas1[7] = 8;
            sendDatas1[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
        }
    }

    private void changeSymphonyPoint(Intent intent) {
        if (bluetoothAdapter != null) {
            int intExtra = intent.getIntExtra(Extras.BLUETOOTHLE_SYMPHONY_POINT, 0);
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 7;
            bArr[2] = 33;
            bArr[3] = (byte) (intExtra & 255);
            bArr[4] = (byte) ((intExtra >> 8) & 255);
            bArr[5] = 0;
            bArr[6] = -1;
            bArr[7] = 0;
            bArr[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private boolean checkBluetoothLESupport() {
        if (getPackageManager() != null && !getPackageManager().hasSystemFeature("android.hardware.bluetooth_le")) {
            ToastUtil.showToast(this, R.string.string_ble_not_support);
            stopSelf();
            return false;
        }
        BluetoothAdapter adapter = null;
        BluetoothManager manager = (BluetoothManager) getSystemService("bluetooth");
        if (manager != null) {
            adapter = manager.getAdapter();
        }
        this.bluetoothAdapter = adapter;
        if (adapter != null) {
            return true;
        }
        ToastUtil.showToast(this, R.string.string_bluetooth_not_support);
        stopSelf();
        return false;
    }

    private void getAddressFromIntent(Intent intent) {
        ArrayList<String> stringArrayListExtra = intent.getStringArrayListExtra(Extras.BLUETOOTHLE_ADDRESS_LIST);
        if (stringArrayListExtra != null) {
            int size = stringArrayListExtra.size();
            int i = 0;
            while (i < size) {
                String str = stringArrayListExtra.get(i);
                i++;
                if (str != null && !str.isEmpty()) {
                    sendDataAddressSet.add(str);
                }
            }
        }
        String stringExtra = intent.getStringExtra(Extras.BLUETOOTHLE_ADDRESS);
        if (stringExtra == null || stringExtra.isEmpty()) {
            return;
        }
        sendDataAddressSet.add(stringExtra);
    }

    private void lightOn(Intent intent) {
        if (bluetoothAdapter != null) {
            byte[] bArr = sendDatas1;
            bArr[0] = 126;
            bArr[1] = 4;
            bArr[2] = 4;
            bArr[3] = intent.getBooleanExtra(Extras.BLUETOOTHLE_LIGHT_ON, false) ? (byte) 1 : (byte) 0;
            sendDatas1[4] = 0;
            sendDatas1[5] = intent.getBooleanExtra(Extras.BLUETOOTHLE_LIGHT_ON, false) ? (byte) 1 : (byte) 0;
            sendDatas1[6] = -1;
            sendDatas1[7] = 0;
            sendDatas1[8] = -17;
            isSendDatas1 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void music_amplitude(Intent intent) {
        if (bluetoothAdapter != null) {
            int intExtra = intent.getIntExtra(Extras.BLUETOOTHLE_COLOR, 0);
            int intExtra2 = intent.getIntExtra(Extras.BLUETOOTHLE_BRIGHTNESS, 0);
            if (intExtra != -16777216) {
                intExtra = Utils.newColor(intExtra2, intExtra);
            }
            byte[] bArr = sendDatas2;
            bArr[0] = 126;
            bArr[1] = 7;
            bArr[2] = 5;
            bArr[3] = 3;
            bArr[4] = (byte) ((intExtra >> 16) & 255);
            bArr[5] = (byte) ((intExtra >> 8) & 255);
            bArr[6] = (byte) (intExtra & 255);
            bArr[7] = 32;
            bArr[8] = -17;
            isSendDatas2 = true;
            getAddressFromIntent(intent);
        }
    }

    private void processScanResult(String str, String str2, byte[] bArr, int i) {
        if (str != null) {
            if ((str.startsWith(Global.NAME_FILTER) || str.startsWith(Global.JSY_START_NAME))
                    && !IllegalDeviceUtil.INSTANCE.getIllegalDevice(str, str2)) {
                if (bluetoothLEServiceCallback != null) {
                    bluetoothLEServiceCallback.onScanResult(str, str2);
                }
            }
            if (bArr != null) {
                str.startsWith(Global.NAME_FILTER);
            }
        }
        Log.d(TAG, "processScanResult, --->name = " + str + ", address = " + str2);
    }

    private void readConnectionState(Intent intent) {
        synchronized (BluetoothLEService.class) {
            try {
                BluetoothGatt bluetoothGatt = this.bluetoothGattMap.get(intent.getStringExtra(Extras.BLUETOOTHLE_ADDRESS));
                if (bluetoothGatt != null) {
                    for (BluetoothGattService bluetoothGattService : bluetoothGatt.getServices()) {
                        UUID uuid = bluetoothGattService.getUuid();
                        if (uuid != null && SEND_DATA_SERVICE_UUID.equals(uuid.toString())) {
                            for (BluetoothGattCharacteristic bluetoothGattCharacteristic : bluetoothGattService.getCharacteristics()) {
                                UUID uuid2 = bluetoothGattCharacteristic.getUuid();
                                if (uuid2 != null && SEND_DATA_CHARACTERISTIC_UUID.equals(uuid2.toString())) {
                                    bluetoothGatt.readCharacteristic(bluetoothGattCharacteristic);
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void readTimingInformation(Intent intent) {
        synchronized (BluetoothLEService.class) {
            try {
                BluetoothGatt bluetoothGatt = this.bluetoothGattMap.get(intent.getStringExtra(Extras.BLUETOOTHLE_ADDRESS));
                if (bluetoothGatt != null) {
                    for (BluetoothGattService bluetoothGattService : bluetoothGatt.getServices()) {
                        UUID uuid = bluetoothGattService.getUuid();
                        if (uuid != null && SEND_DATA_SERVICE_UUID.equals(uuid.toString())) {
                            for (BluetoothGattCharacteristic bluetoothGattCharacteristic : bluetoothGattService.getCharacteristics()) {
                                UUID uuid2 = bluetoothGattCharacteristic.getUuid();
                                if (uuid2 != null && SEND_DATA_CHARACTERISTIC_UUID.equals(uuid2.toString())) {
                                    bluetoothGatt.readCharacteristic(bluetoothGattCharacteristic);
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    private void releaseResource(Intent intent) {
        String stringExtra = intent.getStringExtra(Extras.BLUETOOTHLE_ADDRESS);
        BluetoothGatt bluetoothGatt = this.bluetoothGattMap.get(stringExtra);
        if (bluetoothGatt != null) {
            bluetoothGatt.close();
            this.bluetoothGattMap.remove(stringExtra);
            BluetoothCallback bluetoothCallback = this.bluetoothLEServiceCallback;
            if (bluetoothCallback != null) {
                bluetoothCallback.onConnectionStateChange(bluetoothGatt.getDevice().getName(), stringExtra, GattState2DeviceState(DeviceBean.DEVICE_STATE_DISCONNECTED));
            }
        }
    }

    private void releaseResourceFromLruAddressList(String str) {
        String strRemove = null;
        BluetoothGatt bluetoothGattRemove = null;
        int iContainsString = ListUtil.containsString(this.lruGattAddress, str);
        if (iContainsString == -1) {
            if (this.bluetoothGattMap.size() >= 4 && this.bluetoothGattMap.get(str) == null && this.lruGattAddress.size() > 0) {
                List<String> list = this.lruGattAddress;
                strRemove = list.remove(list.size() - 1);
            }
            if (strRemove != null && (bluetoothGattRemove = this.bluetoothGattMap.remove(strRemove)) != null) {
                bluetoothGattRemove.close();
            }
            this.lruGattAddress.add(0, str);
        }
        if (strRemove != null && bluetoothGattRemove != null) {
            // already closed above
        }
        this.lruGattAddress.remove(iContainsString);
        this.lruGattAddress.add(0, str);
    }

    private boolean requestGattResourceFromLruAddressList(String str) {
        BluetoothGatt bluetoothGattRemove = null;
        boolean z = true;
        String strRemove = null;
        int iContainsString = ListUtil.containsString(this.lruGattAddress, str);
        if (iContainsString != -1) {
            this.lruGattAddress.remove(iContainsString);
        } else if (this.bluetoothGattMap.size() >= 4 && this.bluetoothGattMap.get(str) == null) {
            if (this.lruGattAddress.size() > 0) {
                List<String> list = this.lruGattAddress;
                strRemove = list.remove(list.size() - 1);
            } else {
                z = false;
            }
        }
        if (strRemove != null && (bluetoothGattRemove = this.bluetoothGattMap.remove(strRemove)) != null) {
            bluetoothGattRemove.close();
        }
        return z;
    }

    private void sendCommand() {
        synchronized (BluetoothLEService.class) {
            Iterator<String> it = sendDataAddressSet.iterator();
            while (it.hasNext()) {
                BluetoothGatt bluetoothGatt = this.bluetoothGattMap.get(it.next());
                if (bluetoothGatt != null) {
                    for (BluetoothGattService bluetoothGattService : bluetoothGatt.getServices()) {
                        UUID uuid = bluetoothGattService.getUuid();
                        if (uuid != null && SEND_DATA_SERVICE_UUID.equals(uuid.toString())) {
                            for (BluetoothGattCharacteristic bluetoothGattCharacteristic : bluetoothGattService.getCharacteristics()) {
                                UUID uuid2 = bluetoothGattCharacteristic.getUuid();
                                if (uuid2 != null && SEND_DATA_CHARACTERISTIC_UUID.equals(uuid2.toString())) {
                                    if (isSendDatas1) {
                                        try {
                                            Thread.sleep(5L);
                                        } catch (InterruptedException e) {
                                            e.printStackTrace();
                                        }
                                        LogUtil.INSTANCE.d(TAG, "sendCommand1: " + Utils.bytes2hex(sendDatas1));
                                        bluetoothGattCharacteristic.setValue(sendDatas1);
                                        bluetoothGatt.writeCharacteristic(bluetoothGattCharacteristic);
                                    }
                                    if (!isSendDatas2) {
                                        break;
                                    }
                                    try {
                                        Thread.sleep(5L);
                                    } catch (InterruptedException e2) {
                                        e2.printStackTrace();
                                    }
                                    LogUtil.INSTANCE.d(TAG, "sendCommand2: " + Utils.bytes2hex(sendDatas2));
                                    bluetoothGattCharacteristic.setValue(sendDatas2);
                                    bluetoothGatt.writeCharacteristic(bluetoothGattCharacteristic);
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
            }
            isSendDatas1 = false;
            isSendDatas2 = false;
            sendDataAddressSet.clear();
        }
    }

    private void sendSystemTime(Intent intent) {
        if (bluetoothAdapter != null) {
            int intExtra = intent.getIntExtra(Extras.BLUETOOTHLE_TIMING_HOUR_MINUTE_SECOND, 0);
            byte[] bArr = sendDatas2;
            bArr[0] = 126;
            bArr[1] = 7;
            bArr[2] = -125;
            bArr[3] = (byte) ((intExtra >> 16) & 255);
            bArr[4] = (byte) ((intExtra >> 8) & 255);
            bArr[5] = (byte) (intExtra & 255);
            bArr[6] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_TIMING_WEEKS, 0);
            sendDatas2[7] = -1;
            sendDatas2[8] = -17;
            isSendDatas2 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    private void sendTimingStatus(Intent intent) {
        if (bluetoothAdapter != null) {
            int intExtra = intent.getIntExtra(Extras.BLUETOOTHLE_TIMING_HOUR_MINUTE_SECOND, 0);
            byte[] bArr = sendDatas2;
            bArr[0] = 126;
            bArr[1] = 8;
            bArr[2] = -126;
            bArr[3] = (byte) ((intExtra >> 16) & 255);
            bArr[4] = (byte) ((intExtra >> 8) & 255);
            bArr[5] = (byte) (intExtra & 255);
            bArr[6] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_TIMING_MODE, 0);
            sendDatas2[7] = (byte) intent.getIntExtra(Extras.BLUETOOTHLE_TIMING_WEEKS, 0);
            sendDatas2[8] = -17;
            isSendDatas2 = true;
            getAddressFromIntent(intent);
            sendCommand();
        }
    }

    public void cancelDiscovery() {
        if (bluetoothAdapter == null || !isStartScan) {
            return;
        }
        BluetoothLeScanner bluetoothLeScanner = scaner;
        if (bluetoothLeScanner != null) {
            ScanCallback scanCallback = this.scanCallback;
            if (scanCallback != null) {
                bluetoothLeScanner.stopScan(scanCallback);
                this.scanCallback = null;
            }
            this.scaner = null;
        }
        isStartScan = false;
    }

    public void enableBluetooth() {
        if (!isStarted || isBluetoothEnabled || bluetoothAdapter == null) {
            return;
        }
        if (!bluetoothAdapter.isEnabled()) {
            PermissionsBroadcastUtils.sendBroadcast(this, new Intent(Actions.ACTION_REQUEST_ENABLE_BLUETOOTH));
            return;
        }
        isBluetoothEnabled = true;
        if (bluetoothLEServiceCallback != null) {
            bluetoothLEServiceCallback.onBluetoothEnabled(true);
        }
    }

    public boolean isBluetoothEnabled() {
        return isBluetoothEnabled;
    }

    public boolean isServiceStarted() {
        return isStarted;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new BluetoothLEServiceBinder();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (checkBluetoothLESupport()) {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(Actions.ACTION_CHECK_PERMISSION);
            intentFilter.addAction(Actions.ACTION_REQUEST_PERMISSION_RESULT);
            PermissionsBroadcastUtils.registerLocalReceiver(this, localReceiver, intentFilter);
            IntentFilter intentFilter2 = new IntentFilter();
            intentFilter2.addAction("android.bluetooth.adapter.action.STATE_CHANGED");
            BroadcastReceiver broadcastReceiver = this.receiver;
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(broadcastReceiver, intentFilter2, ContextCompat.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(broadcastReceiver, intentFilter2);
            }
            boolean allGranted = true;
            for (String p : permission) {
                if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                PermissionsBroadcastUtils.sendCheckPermissionBroadcast(this);
            }
            executorService.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    sendCommand();
                }
            }, 0L, 100L, TimeUnit.MILLISECONDS);
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
                if (notificationManager != null) {
                    NotificationChannel channel = new NotificationChannel("ble_channel_id", "Bluetooth Service", NotificationManager.IMPORTANCE_LOW);
                    notificationManager.createNotificationChannel(channel);
                }
            }
            Notification.Builder builder = new Notification.Builder(this, "ble_channel_id")
                    .setContentTitle(getString(R.string.ble_toast_title))
                    .setContentText(getString(R.string.ble_toast_text))
                    .setSmallIcon(R.drawable.ic_small_logo)
                    .setOngoing(true);
            startForeground(1, builder.build());
        }
        connectDeviceControl = ConnectDeviceControl.INSTANCE;
    }

    @Override
    public void onDestroy() {
        isStarted = false;
        cancelDiscovery();
        if (receiver != null) {
            unregisterReceiver(receiver);
        }
        if (localReceiver != null) {
            PermissionsBroadcastUtils.unregisterLocalReceiver(this, localReceiver);
        }
        executorService.shutdownNow();
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int i, int i2) {
        isStarted = true;
        if (intent != null) {
            String action = intent.getAction();
            if (action != null) {
                switch (action) {
                    case "wl.action.bluetooth.le.release.resource":
                        releaseResource(intent);
                        break;
                    case "wl.action.bluetooth.le.connect":
                        Connect(intent, true);
                        break;
                    case "wl.action.bluetooth.le.read.connection.state":
                        readConnectionState(intent);
                        break;
                    case "wl.action.bluetooth.le.rgbw.on":
                        changeRGBWStatus(intent);
                        break;
                    case "wl.action.bluetooth.le.system.time.status":
                        sendSystemTime(intent);
                        break;
                    case "wl.action.bluetooth.le.streaming.external.mic.on.off":
                        changeExternalMicOnOff(intent);
                        break;
                    case "wl.action.bluetooth.le.change.color":
                        changeColor(intent);
                        break;
                    case "wl.action.bluetooth.le.change.single.color":
                        changeSingleColor(intent);
                        break;
                    case "wl.action.bluetooth.le.rgb.pin.sequence":
                        changePinSequence(intent);
                        break;
                    case "wl.action.bluetooth.le.change.color.temperature":
                        changeColorTemperature(intent);
                        break;
                    case "wl.action.bluetooth.le.streaming.external.mic.sensitive":
                        changeExternalMicSensitive(intent);
                        break;
                    case "wl.action.bluetooth.le.change.mode.speed":
                        changeModeSpeed(intent);
                        break;
                    case "wl.action.bluetooth.le.disconnect":
                        Connect(intent, false);
                        break;
                    case "wl.action.bluetooth.le.read.timing.information":
                        readTimingInformation(intent);
                        break;
                    case "wl.action.bluetooth.le.change.brightness":
                        changeBrightness(intent);
                        break;
                    case "wl.action.bluetooth.le.scene":
                        changeScene(intent);
                        break;
                    case "wl.action.bluetooth.le.scan.stop":
                        cancelDiscovery();
                        break;
                    case "wl.action.bluetooth.le.streaming.external.mic.eq.mode":
                        changeExternalMicEqMode(intent);
                        break;
                    case "wl.action.bluetooth.le.symphony.point":
                        changeSymphonyPoint(intent);
                        break;
                    case "wl.action.bluetooth.le.light.on":
                        lightOn(intent);
                        break;
                    case "wl.action.bluetooth.le.timing.status":
                        sendTimingStatus(intent);
                        break;
                    case "wl.action.bluetooth.le.change.mode":
                        changeMode(intent);
                        break;
                    case "wl.action.bluetooth.le.music.amplitude":
                        music_amplitude(intent);
                        break;
                    case "wl.action.bluetooth.le.scan":
                        startDiscovery(intent.getBooleanExtra(Extras.BLUETOOTHLE_SCAN_CLEAR, true));
                        break;
                }
            }
        }
        return super.onStartCommand(intent, 2, i2);
    }

    public void setBluetoothLEServiceCallback(BluetoothCallback bluetoothCallback) {
        this.bluetoothLEServiceCallback = bluetoothCallback;
    }

    public void startDiscovery(boolean z) {
        if (bluetoothAdapter == null || isStartScan) {
            return;
        }
        if (scaner == null) {
            scaner = bluetoothAdapter.getBluetoothLeScanner();
        }
        if (scanCallback == null) {
            scanCallback = new BleScanCallback();
        }
        if (scanSettings == null) {
            scanSettings = new ScanSettings.Builder().setScanMode(2).setReportDelay(0L).build();
        }
        scaner.startScan(null, scanSettings, scanCallback);
        isStartScan = true;
    }
}
