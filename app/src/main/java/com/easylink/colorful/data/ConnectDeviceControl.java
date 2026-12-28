package com.easylink.colorful.data;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
import android.os.Build;
import android.os.ParcelUuid;
import android.util.Log;
import android.util.SparseArray;
import com.easylink.colorful.SmartLedApplication;
import com.easylink.colorful.beans.AdvertisingData;
import com.easylink.colorful.beans.ConnectDeviceBean;
import com.easylink.colorful.beans.CurrentModeBean;
import com.easylink.colorful.beans.DeviceCharacteristic;
import com.easylink.colorful.beans.DeviceService;
import com.easylink.colorful.database.DBDao;
import com.easylink.colorful.utils.DeviceJsonParser;
import com.easylink.colorful.utils.DeviceScanRecordParser;
import com.easylink.colorful.utils.HexUtil;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/* Ported from the decompiled APK. All telemetry removed: ConnectDeviceUtil,
 * StateInfo, DataDetail, Global.GET_STATE / Global.POST_CONTENT and the
 * coroutine upload flows (connectUploadMsg, getMsgState, postMsg, upLoadMsg,
 * dealBoardCastContent upload branches) are omitted. The remaining behavior
 * is preserved: curScanDeviceList / readQueueMap state, DB lookup/write,
 * service JSON construction via DeviceJsonParser, scan defaults
 * (platform, appName, firmware/service/advertising ""), fallback
 * parseHexDataDetails(hex) + "  (" + hex + ")", dealCharacteristicsVersion
 * (skip first byte 126, hex-to-ASCII, truncate control chars, trim,
 * empty -> null, "YH3016FG24R24V37" -> OA10 scene), firmware version
 * handling, and the characteristic read queue. */
public class ConnectDeviceControl {
    private static final String TGA = "ConnectDeviceControl";
    public static final ConnectDeviceControl INSTANCE = new ConnectDeviceControl();

    public final List<ConnectDeviceBean> curScanDeviceList = new java.util.ArrayList<>();
    public final Map<String, Queue<BluetoothGattCharacteristic>> readQueueMap = new ConcurrentHashMap<>();
    private final String deviceModel = Build.MODEL;
    private String androidId = "";

    private ConnectDeviceControl() {
    }

    public static String a() {
        return "android";
    }

    private final String getAndroidId() {
        return androidId;
    }

    public final void dealCharacteristicsContent(BluetoothGatt bluetoothGatt,
                                                 BluetoothGattCharacteristic bluetoothGattCharacteristic,
                                                 String str) {
        if (bluetoothGatt == null || bluetoothGattCharacteristic == null || str == null) {
            return;
        }
        String address = bluetoothGatt.getDevice() != null ? bluetoothGatt.getDevice().getAddress() : null;
        for (ConnectDeviceBean connectDeviceBean : curScanDeviceList) {
            if (address != null && address.equals(connectDeviceBean.getMacAddress())) {
                DeviceJsonParser deviceJsonParser = DeviceJsonParser.INSTANCE;
                String serviceContent = connectDeviceBean.getServiceContent();
                if (serviceContent != null) {
                    List<DeviceService> deviceServices = deviceJsonParser.parseDeviceServices(serviceContent);
                    if (!deviceServices.isEmpty()) {
                        String serviceUuid = bluetoothGattCharacteristic.getService() != null
                                ? bluetoothGattCharacteristic.getService().getUuid() != null
                                ? bluetoothGattCharacteristic.getService().getUuid().toString()
                                : null
                                : null;
                        for (DeviceService deviceService : deviceServices) {
                            if (deviceService.getUuid() != null
                                    && deviceService.getUuid().equals(serviceUuid)) {
                                String charUuid = bluetoothGattCharacteristic.getUuid() != null
                                        ? bluetoothGattCharacteristic.getUuid().toString()
                                        : null;
                                for (DeviceCharacteristic deviceCharacteristic : deviceService.getCharacteristics()) {
                                    if (deviceCharacteristic.getUuid() != null
                                            && deviceCharacteristic.getUuid().equals(charUuid)) {
                                        deviceCharacteristic.setContentValue(
                                                bluetoothGattCharacteristic.getUuid().toString());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Queue<BluetoothGattCharacteristic> queue = readQueueMap.get(str);
        if (queue == null) {
            return;
        }
        queue.poll();
        if (queue.isEmpty()) {
            readQueueMap.remove(str);
        } else {
            bluetoothGatt.readCharacteristic(queue.peek());
        }
    }

    public final synchronized void dealCharacteristicsVersion(BluetoothGatt bluetoothGatt,
                                                              BluetoothGattCharacteristic bluetoothGattCharacteristic,
                                                              String str) {
        if (bluetoothGatt == null || bluetoothGattCharacteristic == null || str == null) {
            return;
        }
        String address = bluetoothGatt.getDevice() != null ? bluetoothGatt.getDevice().getAddress() : null;
        if (address == null) {
            return;
        }
        byte[] value = bluetoothGattCharacteristic.getValue();
        if (value == null) {
            return;
        }
        if (value.length == 0 || value[0] != 126) {
            String hex = HexUtil.bytesToHexString(value);
            if (hex == null) {
                hex = "";
            }
            String decoded = hexCharCodeToStr(hex);
            int length = decoded.length();
            for (int i = 0; i < length; i++) {
                char c = decoded.charAt(i);
                if (c < ' ' || c >= 127) {
                    decoded = decoded.substring(0, i);
                    break;
                }
            }
            decoded = decoded.trim();
            if (decoded.isEmpty()) {
                decoded = null;
            }
            if (decoded == null) {
                return;
            }
            Context context = SmartLedApplication.getContextObject();
            if (decoded.equals("YH3016FG24R24V37") && !CurrentModeBean.hasConnectedSceneOa10(context)) {
                CurrentModeBean.saveSceneOa10Connected(context);
            }
        }
    }

    public final synchronized void dealScanDevice(String name, String address, int rssi,
                                                  boolean isAdvertising, byte[] scanRecord) {
        if (scanRecord == null || address == null) {
            return;
        }
        ConnectDeviceBean connectDeviceBean = findScanDevice(address);
        boolean isNew = connectDeviceBean == null;
        if (isNew) {
            connectDeviceBean = new ConnectDeviceBean();
            connectDeviceBean.setRssi(rssi);
            connectDeviceBean.setMacAddress(address);
            connectDeviceBean.setDeviceName(name != null ? name : "");
            connectDeviceBean.setIsAdvertising(isAdvertising);
            StringBuilder sb = new StringBuilder();
            sb.append("Android|");
            if (getAndroidId().length() == 0) {
                sb.append(deviceModel);
            } else {
                sb.append(deviceModel);
                sb.append('|');
                sb.append(getAndroidId());
            }
            connectDeviceBean.setPlatform(sb.toString());
            connectDeviceBean.setAppName("\u5f31\u5f69\u5bf9\u8457\u706b");
            connectDeviceBean.setFirmWareVersion("");
            connectDeviceBean.setServiceContent("");
            connectDeviceBean.setAdvertisingData("");
        }
        if (isAdvertising) {
            DeviceScanRecordParser fromBytes = DeviceScanRecordParser.parseFromBytes(scanRecord);
            SparseArray<byte[]> manufacturerSpecificData = fromBytes.getManufacturerSpecificData();
            if (manufacturerSpecificData != null) {
                ArrayList arrayList = new ArrayList();
                int size = manufacturerSpecificData.size();
                for (int i2 = 0; i2 < size; i2++) {
                    int keyAt = manufacturerSpecificData.keyAt(i2);
                    byte[] valueAt = manufacturerSpecificData.valueAt(i2);
                    arrayList.add(new AdvertisingData(String.valueOf(keyAt),
                            DeviceScanRecordParser.bytesToHex(valueAt)));
                }
                if (!arrayList.isEmpty()) {
                    connectDeviceBean.setAdvertisingData(
                            DeviceJsonParser.INSTANCE.advertisingListToString(arrayList));
                }
            }
            List<ParcelUuid> serviceUuids = fromBytes.getServiceUuids();
            if (serviceUuids != null && !serviceUuids.isEmpty()) {
                ArrayList arrayList2 = new ArrayList();
                ArrayList arrayList3 = new ArrayList();
                for (ParcelUuid parcelUuid : serviceUuids) {
                    arrayList3 = new ArrayList();
                    arrayList3.add(new DeviceCharacteristic("",
                            String.valueOf(fromBytes.getServiceData(parcelUuid))));
                    if (parcelUuid.getUuid() != null) {
                        arrayList2.add(new DeviceService(parcelUuid.getUuid().toString(), arrayList3));
                    } else {
                        arrayList2.add(new DeviceService("", arrayList3));
                    }
                }
                if (!arrayList2.isEmpty()) {
                    try {
                        connectDeviceBean.setServiceContent(
                                DeviceJsonParser.INSTANCE.deviceServicesToString(arrayList2));
                    } catch (org.json.JSONException e) {
                        Log.e(TGA, "deviceServicesToString failed", e);
                    }
                }
            }
        } else {
            String hex = HexUtil.bytesToHexString(scanRecord);
            connectDeviceBean.setAdvertisingData(parseHexDataDetails(hex) + "  (" + HexUtil.bytesToHexString(scanRecord) + ')');
        }
        if (isNew) {
            curScanDeviceList.add(connectDeviceBean);
        }
    }

    public final void dealServiceContent(BluetoothGatt bluetoothGatt) {
        if (bluetoothGatt == null) {
            return;
        }
        String address = bluetoothGatt.getDevice() != null ? bluetoothGatt.getDevice().getAddress() : null;
        if (address == null) {
            return;
        }
        for (ConnectDeviceBean connectDeviceBean : curScanDeviceList) {
            if (address.equals(connectDeviceBean.getMacAddress())) {
                List<BluetoothGattService> services = bluetoothGatt.getServices();
                if (services != null && !services.isEmpty()) {
                    ArrayList arrayList4 = new ArrayList();
                    for (BluetoothGattService bluetoothGattService : services) {
                        ArrayList arrayList = new ArrayList();
                        List<BluetoothGattCharacteristic> characteristics = bluetoothGattService.getCharacteristics();
                        if (characteristics != null && !characteristics.isEmpty()) {
                            for (BluetoothGattCharacteristic bluetoothGattCharacteristic : characteristics) {
                                UUID uuid = bluetoothGattCharacteristic.getUuid();
                                if (uuid != null) {
                                    arrayList.add(new DeviceCharacteristic(uuid.toString(), ""));
                                }
                            }
                        }
                        if (bluetoothGattService.getUuid() != null) {
                            arrayList4.add(new DeviceService(bluetoothGattService.getUuid().toString(), arrayList));
                        }
                    }
                    if (!arrayList4.isEmpty()) {
                        try {
                            connectDeviceBean.setServiceContent(
                                    DeviceJsonParser.INSTANCE.deviceServicesToString(arrayList4));
                        } catch (org.json.JSONException e) {
                            Log.e(TGA, "deviceServicesToString failed", e);
                        }
                    }
                }
                connectDeviceBean.setLinkTimeStamp(System.currentTimeMillis());
                connectDeviceBean.setUploadStatus(0);
                DBDao dbDao = SmartLedApplication.getDbDao();
                if (dbDao != null) {
                    dbDao.insertConnectDevice(connectDeviceBean);
                }
            }
        }
    }

    public final String hexCharCodeToStr(String str) {
        if (str == null) {
            return "";
        }
        String string = str.trim();
        if (string.length() == 0) {
            return "";
        }
        if (string.regionMatches(true, 0, "0x", 0, 2)) {
            string = string.substring(2);
        }
        if (string.length() % 2 != 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int i = 0;
        int end = string.length() - 2;
        while (i <= end) {
            String part = string.substring(i, i + 2);
            Integer num;
            try {
                num = Integer.valueOf(part, 16);
            } catch (NumberFormatException e) {
                return "";
            }
            if (num == null) {
                return "";
            }
            sb.append((char) num.intValue());
            i += 2;
        }
        return sb.toString();
    }

    public final void onDeviceDisconnected(String address) {
        // No-op in the telemetry-free port: previously removed the address from
        // the connect-upload tracking set.
    }

    public final String parseHexDataDetails(String str) {
        if (str == null) {
            return "";
        }
        java.util.ArrayList<AdvertisingData> arrayList = new java.util.ArrayList<>();
        int i2 = 0;
        while (i2 + 4 <= str.length()) {
            try {
                int i3 = i2 + 2;
                int i4 = Integer.parseInt(str.substring(i2, i3), 16);
                int i = i2 + 4;
                if (i4 <= 0 || i > str.length()) {
                    break;
                }
                int i5 = Integer.parseInt(str.substring(i3, i), 16);
                int i6 = (i4 - 1) * 2;
                int i7 = i + i6;
                if (i7 > str.length() || i6 < 0) {
                    break;
                }
                arrayList.add(new AdvertisingData("len: " + i4,
                        "type: " + i5 + "  value:" + str.substring(i, i7)));
                i2 = i7;
            } catch (Exception unused) {
                throw new RuntimeException();
            }
        }
        return DeviceJsonParser.INSTANCE.advertisingListToString(arrayList);
    }

    public final void readCharacteristic(BluetoothGatt bluetoothGatt, String str) {
        if (bluetoothGatt == null || str == null) {
            return;
        }
        LinkedList<BluetoothGattCharacteristic> linkedList = new LinkedList<>();
        if (!readQueueMap.containsKey(str)) {
            List<BluetoothGattService> services = bluetoothGatt.getServices();
            if (services != null) {
                for (BluetoothGattService bluetoothGattService : services) {
                    if (bluetoothGattService.getUuid() != null) {
                        List<BluetoothGattCharacteristic> characteristics = bluetoothGattService.getCharacteristics();
                        if (characteristics != null) {
                            for (BluetoothGattCharacteristic bluetoothGattCharacteristic : characteristics) {
                                if (bluetoothGattCharacteristic.getUuid() != null) {
                                    linkedList.add(bluetoothGattCharacteristic);
                                    Log.d(TGA, "curReadCharacteristic: "
                                            + bluetoothGattCharacteristic.getUuid());
                                }
                            }
                        }
                    }
                }
            }
            readQueueMap.put(str, linkedList);
        }
        Queue<BluetoothGattCharacteristic> queue = readQueueMap.get(str);
        if (queue == null || queue.isEmpty()) {
            return;
        }
        bluetoothGatt.readCharacteristic(queue.peek());
    }

    private ConnectDeviceBean findScanDevice(String macAddress) {
        for (ConnectDeviceBean bean : curScanDeviceList) {
            if (macAddress.equals(bean.getMacAddress())) {
                return bean;
            }
        }
        return null;
    }
}
