package com.easylink.colorful.beans;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public final class AdvertisingData {
    public static final int $stable = 8;
    private String manufacturerData;
    private String manufacturerId;

    public AdvertisingData(String str, String str2) {
        str.getClass();
        str2.getClass();
        this.manufacturerId = str;
        this.manufacturerData = str2;
    }

    public final String getManufacturerData() {
        return this.manufacturerData;
    }

    public final String getManufacturerId() {
        return this.manufacturerId;
    }

    public final void setManufacturerData(String str) {
        str.getClass();
        this.manufacturerData = str;
    }

    public final void setManufacturerId(String str) {
        str.getClass();
        this.manufacturerId = str;
    }
}
