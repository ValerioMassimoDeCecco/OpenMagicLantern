package com.easylink.colorful.beans;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class ConnectDeviceBean {
    private transient long addTimeStamp;
    private String advertisingData;
    private String appName;
    private String deviceName;
    private String firmWareVersion;
    private transient int id;
    private boolean isAdvertising;
    private long linkTimeStamp;
    private String macAddress;
    private String platform;
    private transient int rssi;
    private String services;
    private transient int uploadStatus;
    private String vendor = "ELK";

    public ConnectDeviceBean(int i, String str, String str2, int i2, String str3, boolean z, String str4, String str5, String str6, long j, String str7, int i3, long j2) {
        this.id = i;
        this.deviceName = str;
        this.macAddress = str2;
        this.rssi = i2;
        this.advertisingData = str3;
        this.isAdvertising = z;
        this.firmWareVersion = str4;
        this.services = str5;
        this.platform = str6;
        this.linkTimeStamp = j;
        this.appName = str7;
        this.uploadStatus = i3;
        this.addTimeStamp = j2;
    }

    public long getAddTimeStamp() {
        return this.addTimeStamp;
    }

    public String getAdvertisingData() {
        return this.advertisingData;
    }

    public String getAppName() {
        return this.appName;
    }

    public String getDeviceName() {
        return this.deviceName;
    }

    public String getFirmWareVersion() {
        return this.firmWareVersion;
    }

    public int getId() {
        return this.id;
    }

    public boolean getIsAdvertising() {
        return this.isAdvertising;
    }

    public long getLinkTimeStamp() {
        return this.linkTimeStamp;
    }

    public String getMacAddress() {
        return this.macAddress;
    }

    public String getPlatform() {
        return this.platform;
    }

    public int getRssi() {
        return this.rssi;
    }

    public String getServiceContent() {
        return this.services;
    }

    public int getUploadStatus() {
        return this.uploadStatus;
    }

    public void setAddTimeStamp(long j) {
        this.addTimeStamp = j;
    }

    public void setAdvertisingData(String str) {
        this.advertisingData = str;
    }

    public void setAppName(String str) {
        this.appName = str;
    }

    public void setDeviceName(String str) {
        this.deviceName = str;
    }

    public void setFirmWareVersion(String str) {
        this.firmWareVersion = str;
    }

    public void setId(int i) {
        this.id = i;
    }

    public void setIsAdvertising(boolean z) {
        this.isAdvertising = z;
    }

    public void setLinkTimeStamp(long j) {
        this.linkTimeStamp = j;
    }

    public void setMacAddress(String str) {
        this.macAddress = str;
    }

    public void setPlatform(String str) {
        this.platform = str;
    }

    public void setRssi(int i) {
        this.rssi = i;
    }

    public void setServiceContent(String str) {
        this.services = str;
    }

    public void setUploadStatus(int i) {
        this.uploadStatus = i;
    }

    public String toString() {
        return "ConnectDeviceBean{id=" + this.id + ", vendor='" + this.vendor + "', deviceName='" + this.deviceName + "', macAddress='" + this.macAddress + "', rssi=" + this.rssi + ", advertisingData='" + this.advertisingData + "', isAdvertising=" + this.isAdvertising + ", firmWareVersion='" + this.firmWareVersion + "', services='" + this.services + "', platform='" + this.platform + "', linkTimeStamp=" + this.linkTimeStamp + ", appName='" + this.appName + "', uploadStatus=" + this.uploadStatus + ", addTimeStamp=" + this.addTimeStamp + '}';
    }

    public ConnectDeviceBean() {
    }
}
