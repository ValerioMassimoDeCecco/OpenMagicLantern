package com.easylink.colorful.beans;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public final class DeviceCharacteristic {
    public static final int $stable = 8;
    private String contentValue;
    private String uuid;

    public DeviceCharacteristic(String str, String str2) {
        str.getClass();
        str2.getClass();
        this.uuid = str;
        this.contentValue = str2;
    }

    public final String getContentValue() {
        return this.contentValue;
    }

    public final String getUuid() {
        return this.uuid;
    }

    public final void setContentValue(String str) {
        str.getClass();
        this.contentValue = str;
    }

    public final void setUuid(String str) {
        str.getClass();
        this.uuid = str;
    }
}
