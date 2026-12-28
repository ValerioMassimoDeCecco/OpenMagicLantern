package com.easylink.colorful.utils;

import android.os.ParcelUuid;
import android.util.ArrayMap;
import android.util.SparseArray;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/* Ported from the decompiled APK. defpackage.rg/defpackage.t50 log helpers
 * removed. All parse quirks preserved: null input → null; length-driven TLV
 * loop; types 1/2-3/4-5/6-7/8-9/10/22/255; manufacturer ID
 * ((bArr[i+3]&255)<<8)+(bArr[i+6]&255); data extractBytes(i+4,len-3); base
 * UUID 00000000-0000-1000-8000-00805F9B34FB; partial record retained on
 * exceptions. */
public class DeviceScanRecordParser {
    private static final int DATA_TYPE_FLAGS = 1;
    private static final int DATA_TYPE_LOCAL_NAME_COMPLETE = 9;
    private static final int DATA_TYPE_LOCAL_NAME_SHORT = 8;
    private static final int DATA_TYPE_MANUFACTURER_SPECIFIC_DATA = 255;
    private static final int DATA_TYPE_SERVICE_DATA = 22;
    private static final int DATA_TYPE_SERVICE_UUIDS_128_BIT_COMPLETE = 7;
    private static final int DATA_TYPE_SERVICE_UUIDS_128_BIT_PARTIAL = 6;
    private static final int DATA_TYPE_SERVICE_UUIDS_16_BIT_COMPLETE = 3;
    private static final int DATA_TYPE_SERVICE_UUIDS_16_BIT_PARTIAL = 2;
    private static final int DATA_TYPE_SERVICE_UUIDS_32_BIT_COMPLETE = 5;
    private static final int DATA_TYPE_SERVICE_UUIDS_32_BIT_PARTIAL = 4;
    private static final int DATA_TYPE_TX_POWER_LEVEL = 10;
    private static final String TAG = "ScanRecord";
    private static final java.nio.charset.Charset UTF_8 = StandardCharsets.UTF_8;

    private final int mAdvertiseFlags;
    private final byte[] mBytes;
    private final String mDeviceName;
    private final SparseArray<byte[]> mManufacturerSpecificData;
    private final Map<ParcelUuid, byte[]> mServiceData;
    private final List<ParcelUuid> mServiceUuids;
    private final int mTxPowerLevel;
    static final char[] hexArray = "0123456789ABCDEF".toCharArray();
    public static final ParcelUuid BASE_UUID = ParcelUuid.fromString("00000000-0000-1000-8000-00805F9B34FB");

    private DeviceScanRecordParser(List<ParcelUuid> list, SparseArray<byte[]> sparseArray, Map<ParcelUuid, byte[]> map, int i, int i2, String str, byte[] bArr) {
        this.mServiceUuids = list;
        this.mManufacturerSpecificData = sparseArray;
        this.mServiceData = map;
        this.mDeviceName = str;
        this.mAdvertiseFlags = i;
        this.mTxPowerLevel = i2;
        this.mBytes = bArr;
    }

    public static String bytesToHex(byte[] bArr) {
        char[] cArr = new char[bArr.length * 2];
        for (int i = 0; i < bArr.length; i++) {
            byte b = bArr[i];
            int i2 = i * 2;
            char[] cArr2 = hexArray;
            cArr[i2] = cArr2[(b & 255) >>> 4];
            cArr[i2 + 1] = cArr2[b & 15];
        }
        return new String(cArr);
    }

    public static DeviceScanRecordParser parseFromBytes(byte[] bArr) {
        if (bArr == null) {
            return null;
        }
        ArrayList<ParcelUuid> arrayList = new ArrayList<>();
        SparseArray<byte[]> sparseArray = new SparseArray<>();
        HashMap<ParcelUuid, byte[]> map = new HashMap<>();
        int txPowerLevel = 0;
        int advertiseFlags = 0;
        String deviceName = null;
        try {
            int length = bArr.length;
            int i = 0;
            while (i + 1 <= length) {
                int fieldLength = bArr[i] & 255;
                if (fieldLength == 0) {
                    break;
                }
                if (i + fieldLength > length) {
                    break;
                }
                int dataStart = i + 1;
                int dataLength = fieldLength - 1;
                int dataEnd = dataStart + dataLength;
                if (dataEnd > length) {
                    break;
                }
                int dataType = bArr[dataStart] & 255;
                switch (dataType) {
                    case DATA_TYPE_FLAGS:
                        if (dataLength >= 1) {
                            advertiseFlags = bArr[dataStart + 1] & 255;
                        }
                        break;
                    case DATA_TYPE_SERVICE_UUIDS_16_BIT_PARTIAL:
                    case DATA_TYPE_SERVICE_UUIDS_16_BIT_COMPLETE:
                        arrayList.add(uuid16(bArr, dataStart + 1, dataLength));
                        break;
                    case DATA_TYPE_SERVICE_UUIDS_32_BIT_PARTIAL:
                    case DATA_TYPE_SERVICE_UUIDS_32_BIT_COMPLETE:
                        arrayList.add(uuid32(bArr, dataStart + 1, dataLength));
                        break;
                    case DATA_TYPE_SERVICE_UUIDS_128_BIT_PARTIAL:
                    case DATA_TYPE_SERVICE_UUIDS_128_BIT_COMPLETE:
                        arrayList.add(uuid128(bArr, dataStart + 1, dataLength));
                        break;
                    case DATA_TYPE_LOCAL_NAME_SHORT:
                    case DATA_TYPE_LOCAL_NAME_COMPLETE:
                        deviceName = new String(bArr, dataStart + 1, dataLength, UTF_8);
                        break;
                    case DATA_TYPE_TX_POWER_LEVEL:
                        if (dataLength >= 1) {
                            txPowerLevel = bArr[dataStart + 1];
                        }
                        break;
                    case DATA_TYPE_SERVICE_DATA:
                        if (dataLength >= 16) {
                            ParcelUuid parcelUuid = uuid128(bArr, dataStart + 1, 16);
                            byte[] serviceData = extractBytes(bArr, dataStart + 17, dataLength - 16);
                            if (parcelUuid != null && serviceData != null) {
                                map.put(parcelUuid, serviceData);
                            }
                        }
                        break;
                    case DATA_TYPE_MANUFACTURER_SPECIFIC_DATA:
                        if (dataLength > 6) {
                            int manufacturerId = ((bArr[dataStart + 3] & 255) << 8) + (bArr[dataStart + 6] & 255);
                            byte[] data = extractBytes(bArr, dataStart + 4, dataLength - 3);
                            sparseArray.append(manufacturerId, data);
                        }
                        break;
                }
                i = dataEnd;
            }
        } catch (Exception e) {
            // Partial record retained on exceptions, mirroring the original behavior.
        }
        return new DeviceScanRecordParser(arrayList, sparseArray, map, advertiseFlags, txPowerLevel, deviceName, bArr);
    }

    private static ParcelUuid uuid16(byte[] bArr, int offset, int length) {
        if (length < 2) {
            return null;
        }
        int value = (bArr[offset] & 255) | ((bArr[offset + 1] & 255) << 8);
        return ParcelUuid.fromString(String.format("%08x-0000-1000-8000-00805f9b34fb", value));
    }

    private static ParcelUuid uuid32(byte[] bArr, int offset, int length) {
        if (length < 4) {
            return null;
        }
        int value = (bArr[offset] & 255) | ((bArr[offset + 1] & 255) << 8)
                | ((bArr[offset + 2] & 255) << 16) | ((bArr[offset + 3] & 255) << 24);
        return ParcelUuid.fromString(String.format("%08x-0000-1000-8000-00805f9b34fb", value));
    }

    private static ParcelUuid uuid128(byte[] bArr, int offset, int length) {
        if (length < 16) {
            return null;
        }
        ByteBuffer buffer = ByteBuffer.wrap(bArr, offset, 16).order(ByteOrder.LITTLE_ENDIAN);
        long mostSig = buffer.getLong();
        long leastSig = buffer.getLong();
        return ParcelUuid.fromString(new UUID(mostSig, leastSig).toString());
    }

    private static byte[] extractBytes(byte[] bArr, int offset, int length) {
        if (bArr == null || offset < 0 || length < 0 || offset + length > bArr.length) {
            return null;
        }
        byte[] result = new byte[length];
        System.arraycopy(bArr, offset, result, 0, length);
        return result;
    }

    public int getmAdvertiseFlags() {
        return mAdvertiseFlags;
    }

    public byte[] getmBytes() {
        return mBytes;
    }

    public String getDeviceName() {
        return mDeviceName;
    }

    public SparseArray<byte[]> getManufacturerSpecificData() {
        return mManufacturerSpecificData;
    }

    public Map<ParcelUuid, byte[]> getServiceData() {
        return mServiceData;
    }

    public byte[] getServiceData(ParcelUuid uuid) {
        return uuid == null ? null : mServiceData.get(uuid);
    }

    public List<ParcelUuid> getServiceUuids() {
        return mServiceUuids;
    }

    public int getmTxPowerLevel() {
        return mTxPowerLevel;
    }
}
