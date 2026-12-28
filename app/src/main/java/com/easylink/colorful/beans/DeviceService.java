package com.easylink.colorful.beans;

import java.util.List;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public final class DeviceService {
    public static final int $stable = 8;
    private List<DeviceCharacteristic> characteristics;
    private String uuid;

    public DeviceService(String str, List<DeviceCharacteristic> list) {
        str.getClass();
        list.getClass();
        this.uuid = str;
        this.characteristics = list;
    }

    public final List<DeviceCharacteristic> getCharacteristics() {
        return this.characteristics;
    }

    public final String getUuid() {
        return this.uuid;
    }

    public final void setCharacteristics(List<DeviceCharacteristic> list) {
        list.getClass();
        this.characteristics = list;
    }

    public final void setUuid(String str) {
        str.getClass();
        this.uuid = str;
    }
}
