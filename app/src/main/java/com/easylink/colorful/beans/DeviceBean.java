package com.easylink.colorful.beans;

import android.os.SystemClock;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class DeviceBean {
    public static int DEVICE_STATE_CONNECTED = 2;
    public static int DEVICE_STATE_CONNECTING = 1;
    public static int DEVICE_STATE_DISCONNECTED = 5;
    public static int DEVICE_STATE_DISCONNECTING = 4;
    public static int DEVICE_STATE_IDLE = 0;
    public static int DEVICE_STATE_READ_PENDING = 3;
    private String address;
    private boolean confirmConnected;
    private String deviceName;
    private boolean on;
    private boolean selected;
    private int state;
    private int time;
    private transient long timeUpdatedAt;
    private int tryConnectTimes;

    public DeviceBean(String str, String str2, int i) {
        this.address = str;
        this.deviceName = str2;
        this.state = i;
        setTime(0);
        this.confirmConnected = i == 2;
    }

    public String getAddress() {
        return this.address;
    }

    public String getDeviceName() {
        return this.deviceName;
    }

    public int getState() {
        return this.state;
    }

    public int getTime() {
        return (int) Math.min(2147483647L, ((long) this.time) + Math.max(0L, SystemClock.elapsedRealtime() - this.timeUpdatedAt));
    }

    public int getTryConnectTimes() {
        return this.tryConnectTimes;
    }

    public boolean isConfirmConnected() {
        return this.confirmConnected;
    }

    public boolean isOn() {
        return this.on;
    }

    public boolean isSelected() {
        return this.selected;
    }

    public void setAddress(String str) {
        this.address = str;
    }

    public void setConfirmConnected(boolean z) {
        this.confirmConnected = z;
    }

    public void setDeviceName(String str) {
        this.deviceName = str;
    }

    public void setOn(boolean z) {
        this.on = z;
    }

    public void setSelected(boolean z) {
        this.selected = z;
    }

    public void setState(int i) {
        this.state = i;
    }

    public void setTime(int i) {
        this.time = i;
        this.timeUpdatedAt = SystemClock.elapsedRealtime();
    }

    public void setTryConnectTimes(int i) {
        this.tryConnectTimes = i;
    }
}
