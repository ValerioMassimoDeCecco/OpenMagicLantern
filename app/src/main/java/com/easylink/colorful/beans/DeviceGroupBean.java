package com.easylink.colorful.beans;

import java.util.ArrayList;
import java.util.List;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class DeviceGroupBean {
    private List<DeviceBean> deviceList = new ArrayList();
    private String groupName;
    private int id;
    private boolean on;
    private boolean selected;

    public DeviceGroupBean(DeviceGroupBean deviceGroupBean) {
        this.id = deviceGroupBean.getId();
        this.groupName = deviceGroupBean.getGroupName();
        this.selected = deviceGroupBean.isSelected();
        this.on = deviceGroupBean.isOn();
    }

    public List<DeviceBean> getDeviceList() {
        return this.deviceList;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public int getId() {
        return this.id;
    }

    public boolean isOn() {
        return this.on;
    }

    public boolean isSelected() {
        return this.selected;
    }

    public void setGroupName(String str) {
        this.groupName = str;
    }

    public void setId(int i) {
        this.id = i;
    }

    public void setOn(boolean z) {
        this.on = z;
    }

    public void setSelected(boolean z) {
        this.selected = z;
    }

    public DeviceGroupBean(String str, int i, boolean z) {
        this.id = i;
        this.groupName = str;
        this.selected = z;
    }
}
