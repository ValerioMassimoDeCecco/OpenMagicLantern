package com.easylink.colorful.constants;

import android.os.Build;
import java.util.HashMap;
import java.util.Map;
import wl.smartled.rgb.R;

/* Permission constants ported from the original APK. XXPermissions/defpackage
 * helpers are removed; all permission names are literal android.permission.*
 * strings. The permission2String map and its SDK>=31/SDK>=33 conditions are
 * preserved exactly. */
public interface Permissions {
    public static final String[] CALENDAR = {
            "android.permission.READ_CALENDAR",
            "android.permission.WRITE_CALENDAR"
    };
    public static final String[] CAMERA = { "android.permission.CAMERA" };
    public static final String[] CONTACTS = {
            "android.permission.READ_CONTACTS",
            "android.permission.WRITE_CONTACTS",
            "android.permission.GET_ACCOUNTS"
    };
    public static final String[] LOCATION = {
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION"
    };
    public static final String[] PHONE = {
            "android.permission.READ_PHONE_STATE",
            "android.permission.CALL_PHONE",
            "android.permission.READ_CALL_LOG",
            "android.permission.WRITE_CALL_LOG",
            "android.permission.ADD_VOICEMAIL",
            "android.permission.USE_SIP",
            "android.permission.PROCESS_OUTGOING_CALLS"
    };
    public static final String[] SENSORS = { "android.permission.BODY_SENSORS" };
    public static final String[] SMS = {
            "android.permission.SEND_SMS",
            "android.permission.RECEIVE_SMS",
            "android.permission.READ_SMS",
            "android.permission.RECEIVE_WAP_PUSH",
            "android.permission.RECEIVE_MMS"
    };
    public static final String[] MUSIC_MODE = {
            "android.permission.RECORD_AUDIO",
            "android.permission.READ_MEDIA_AUDIO"
    };
    public static final String[] BLUETOOTH_MODE = {
            "android.permission.BLUETOOTH_SCAN",
            "android.permission.BLUETOOTH_CONNECT",
            "android.permission.BLUETOOTH_ADVERTISE"
    };
    public static final String[] RECORDING_MODE = { "android.permission.RECORD_AUDIO" };
    public static final Map<String, Integer> permission2String = new HashMap<String, Integer>() {
        {
            put("android.permission.RECORD_AUDIO", Integer.valueOf(R.string.string_permission_recording));
            Integer numValueOf = Integer.valueOf(R.string.string_permission_reading_storage);
            put("android.permission.READ_EXTERNAL_STORAGE", numValueOf);
            int i = Build.VERSION.SDK_INT;
            if (i >= 33) {
                put("android.permission.READ_MEDIA_AUDIO", numValueOf);
            }
            put("android.permission.MODIFY_AUDIO_SETTINGS", Integer.valueOf(R.string.string_permission_modify_audio_settings));
            put("android.permission.BLUETOOTH_ADMIN", Integer.valueOf(R.string.string_permission_bluetooth_admin));
            put("android.permission.BLUETOOTH", Integer.valueOf(R.string.string_permission_bluetooth));
            put("android.permission.ACCESS_COARSE_LOCATION", Integer.valueOf(R.string.string_permission_coarse_location));
            put("android.permission.ACCESS_FINE_LOCATION", Integer.valueOf(R.string.string_permission_precise_location));
            if (i >= 31) {
                put("android.permission.BLUETOOTH_SCAN", Integer.valueOf(R.string.string_permission_nearby_equipment));
                put("android.permission.BLUETOOTH_CONNECT", Integer.valueOf(R.string.string_permission_communicating_with_paired_bluetooth_device));
                put("android.permission.BLUETOOTH_ADVERTISE", Integer.valueOf(R.string.string_permission_discovered_by_other_devices));
            }
        }
    };
}
