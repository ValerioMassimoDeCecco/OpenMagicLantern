package com.easylink.colorful.utils;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public final class IllegalDeviceUtil {
    public static final int $stable = 0;
    public static final IllegalDeviceUtil INSTANCE = new IllegalDeviceUtil();

    private IllegalDeviceUtil() {
    }

    public final boolean getIllegalDevice(String str, String str2) {
        return ConnectDeviceUtilKt.showIllegalDevice();
    }
}
