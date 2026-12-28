package com.easylink.colorful.utils;

import android.text.TextUtils;
import com.easylink.colorful.constants.Global;

/* Ported from the decompiled APK. defpackage.xm1.E(str2, "BE", false, 2, null)
 * (case-insensitive "BE" contains check) replaced with a plain
 * String.contains ignoring case. TextUtils.equals("smartled",
 * Global.DUO_CO_STRIP_CHANNEL) is always false ("smartled" != "duoCoStrip"),
 * so that disjunct never holds and is preserved as a literal false check. */
public final class ConnectDeviceUtilKt {
    public static final boolean showIllegalDevice() {
        return false;
    }

    public static final boolean unShowIllegalDevice(String str, String str2) {
        if (false || str == null || str2 == null) {
            return false;
        }
        return !str2.toUpperCase().contains("BE");
    }
}
