package com.easylink.colorful.utils;

import android.util.Log;
import com.easylink.colorful.beans.AdvertisingData;
import com.easylink.colorful.beans.DeviceCharacteristic;
import com.easylink.colorful.beans.DeviceService;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* Ported from the decompiled APK. defpackage.xm1.U (blank check) replaced with
 * an explicit null/trim-is-empty check. Gson structure and JSON format are
 * preserved exactly. */
public final class DeviceJsonParser {
    public static final int $stable = 0;
    public static final DeviceJsonParser INSTANCE = new DeviceJsonParser();

    private DeviceJsonParser() {
    }

    public final String advertisingListToString(List<AdvertisingData> list) {
        if (list == null) {
            return null;
        }
        String json = new Gson().toJson(list);
        return json;
    }

    public final String deviceServicesToString(List<DeviceService> list) throws JSONException {
        if (list == null) {
            return null;
        }
        JSONObject jSONObject = new JSONObject();
        JSONArray jSONArray = new JSONArray();
        for (DeviceService deviceService : list) {
            JSONObject jSONObject2 = new JSONObject();
            jSONObject2.put("serviceUuid", deviceService.getUuid());
            JSONArray jSONArray2 = new JSONArray();
            for (DeviceCharacteristic deviceCharacteristic : deviceService.getCharacteristics()) {
                JSONObject jSONObject3 = new JSONObject();
                jSONObject3.put("uuid", deviceCharacteristic.getUuid());
                jSONObject3.put("value", deviceCharacteristic.getContentValue());
                jSONArray2.put(jSONObject3);
            }
            jSONObject2.put("characteristics", jSONArray2);
            jSONArray.put(jSONObject2);
        }
        jSONObject.put("services", jSONArray);
        String string = jSONObject.toString();
        return string;
    }

    public final List<DeviceService> parseDeviceServices(String str) {
        ArrayList arrayList = new ArrayList();
        if (str == null || str.trim().isEmpty()) {
            Log.e("DeviceJsonParser", "输入的 JSON 字符串为空");
            return arrayList;
        }
        try {
            JSONArray jSONArray = new JSONObject(str).getJSONArray("services");
            int length = jSONArray.length();
            for (int i = 0; i < length; i++) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                String string = jSONObject.getString("serviceUuid");
                ArrayList arrayList2 = new ArrayList();
                JSONArray jSONArray2 = jSONObject.getJSONArray("characteristics");
                int length2 = jSONArray2.length();
                for (int i2 = 0; i2 < length2; i2++) {
                    JSONObject jSONObject2 = jSONArray2.getJSONObject(i2);
                    String string2 = jSONObject2.getString("uuid");
                    String string3 = jSONObject2.getString("value");
                    arrayList2.add(new DeviceCharacteristic(string2, string3));
                }
                arrayList.add(new DeviceService(string, arrayList2));
            }
            return arrayList;
        } catch (JSONException e) {
            Log.e("DeviceJsonParser", "JSON 解析失败: " + e.getMessage());
            return arrayList;
        }
    }

    public final List<AdvertisingData> stringToAdvertisingList(String str) {
        Object objFromJson = new Gson().fromJson(str, new TypeToken<List<? extends AdvertisingData>>() { // from class: com.easylink.colorful.utils.DeviceJsonParser$stringToAdvertisingList$type$1
        }.getType());
        return (List) objFromJson;
    }
}
