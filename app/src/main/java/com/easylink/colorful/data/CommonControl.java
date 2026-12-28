package com.easylink.colorful.data;

import android.util.Log;
import com.easylink.colorful.SmartLedApplication;
import com.easylink.colorful.beans.ControlBean;
import com.easylink.colorful.beans.DeviceBean;
import com.easylink.colorful.beans.DeviceGroupBean;
import com.easylink.colorful.utils.Utils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import wl.smartled.rgb.R;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class CommonControl {
    public static final int NEARBY_DEVICE_GROUP_INDEX = 0;
    public static final int RECENT_CONNECT_DEVICE_GROUP_INDEX = 1;
    private static CommonControl commonControl;
    private String address;
    private List<ControlBean> controlBeenList;
    private List<DeviceGroupBean> deviceGroupBeanList;
    private int selectGroup = 1;

    private CommonControl() {
        controlBeanList2DeviceGroupBeanList();
    }

    private void controlBeanList2DeviceGroupBeanList() {
        DeviceGroupBean deviceGroupBean;
        this.deviceGroupBeanList = new ArrayList();
        List<ControlBean> listGetAllControlDevices = SmartLedApplication.getDbDao().GetAllControlDevices();
        this.controlBeenList = listGetAllControlDevices;
        if (listGetAllControlDevices == null) {
            initDefaultData();
            return;
        }
        try {
            for (ControlBean controlBean : listGetAllControlDevices) {
                int idWord = controlBean.getIdWord();
                if (idWord < 0) {
                    if (idWord == -1) {
                        deviceGroupBean = new DeviceGroupBean(SmartLedApplication.getContextObject().getString(R.string.string_nearby_devices), (controlBean.getIdWord() * (-1)) - 1, false);
                    } else if (idWord == -2) {
                        deviceGroupBean = new DeviceGroupBean(SmartLedApplication.getContextObject().getString(R.string.string_recent_devices), (controlBean.getIdWord() * (-1)) - 1, false);
                        deviceGroupBean.setSelected(true);
                    } else {
                        deviceGroupBean = new DeviceGroupBean(controlBean.getGroupName(), (controlBean.getIdWord() * (-1)) - 1, false);
                    }
                    this.deviceGroupBeanList.add(0, deviceGroupBean);
                } else {
                    this.deviceGroupBeanList.get((idWord >> 16) & 65535).getDeviceList().add(new DeviceBean(controlBean.getAddress(), controlBean.getDeviceName(), DeviceBean.DEVICE_STATE_IDLE));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            SmartLedApplication.getDbDao().ClearAllData();
            initDefaultData();
        }
    }

    public static CommonControl getInstance() {
        if (commonControl == null) {
            synchronized (CommonControl.class) {
                try {
                    if (commonControl == null) {
                        commonControl = new CommonControl();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return commonControl;
    }

    private void initDefaultData() {
        this.controlBeenList = new ArrayList();
        this.deviceGroupBeanList.add(new DeviceGroupBean(SmartLedApplication.getContextObject().getString(R.string.string_nearby_devices), 0, false));
        this.deviceGroupBeanList.add(new DeviceGroupBean(SmartLedApplication.getContextObject().getString(R.string.string_recent_devices), 1, false));
        this.deviceGroupBeanList.get(1).setSelected(true);
        ControlBean controlBean = new ControlBean(null, null, 0, this.deviceGroupBeanList.get(0).getGroupName(), -1);
        ControlBean controlBean2 = new ControlBean(null, null, 1, this.deviceGroupBeanList.get(1).getGroupName(), -2);
        this.controlBeenList.add(controlBean2);
        this.controlBeenList.add(controlBean);
        controlBean.setId(SmartLedApplication.getDbDao().InsertControlDevice(controlBean));
        controlBean2.setId(SmartLedApplication.getDbDao().InsertControlDevice(controlBean2));
    }

    private void updateControlBeanNameById(int i, String str) {
        for (ControlBean controlBean : this.controlBeenList) {
            if (controlBean.getGroupId() == i) {
                controlBean.setGroupName(str);
                SmartLedApplication.getDbDao().UpdateControlDeviceById(controlBean);
            }
        }
    }

    private void updateSelectDeviceStatus(String str) {
        Iterator<DeviceGroupBean> it = this.deviceGroupBeanList.iterator();
        while (it.hasNext()) {
            for (DeviceBean deviceBean : it.next().getDeviceList()) {
                deviceBean.setSelected(deviceBean.getAddress().equals(str));
            }
        }
    }

    public void addNewControlBean(DeviceBean deviceBean, int i, boolean z, boolean z2) {
        if (z) {
            for (int i2 = 0; i2 < this.deviceGroupBeanList.get(i).getDeviceList().size(); i2++) {
                if (this.deviceGroupBeanList.get(i).getDeviceList().get(i2).getAddress().equals(deviceBean.getAddress())) {
                    deleteDevice(i, i2);
                    break;
                }
            }
        }
        if (z || Utils.getObjectByAddress(this.deviceGroupBeanList.get(i).getDeviceList(), deviceBean.getAddress()) == null) {
            int size = this.deviceGroupBeanList.size();
            DeviceBean deviceBean2 = new DeviceBean(deviceBean.getAddress(), deviceBean.getDeviceName(), deviceBean.getState());
            if (!z2) {
                ControlBean controlBean = new ControlBean(deviceBean.getAddress(), deviceBean.getDeviceName(), this.deviceGroupBeanList.get(i).getId(), this.deviceGroupBeanList.get(i).getGroupName(), (this.deviceGroupBeanList.get(i).getId() << 16) | this.deviceGroupBeanList.get(i).getDeviceList().size());
                for (int i3 = 0; i3 <= i; i3++) {
                    if (i3 != 0) {
                        size += this.deviceGroupBeanList.get(i3).getDeviceList().size();
                    }
                }
                this.deviceGroupBeanList.get(i).getDeviceList().add(deviceBean2);
                this.controlBeenList.add(size, controlBean);
                controlBean.setId(SmartLedApplication.getDbDao().InsertControlDevice(controlBean));
                return;
            }
            ControlBean controlBean2 = new ControlBean(deviceBean.getAddress(), deviceBean.getDeviceName(), this.deviceGroupBeanList.get(i).getId(), this.deviceGroupBeanList.get(i).getGroupName(), this.deviceGroupBeanList.get(i).getId() << 16);
            for (int i4 = 0; i4 < i; i4++) {
                if (i4 != 0) {
                    size += this.deviceGroupBeanList.get(i4).getDeviceList().size();
                }
            }
            for (int i5 = size; i5 < this.deviceGroupBeanList.get(i).getDeviceList().size() + size; i5++) {
                this.controlBeenList.get(i5).setIdWord(this.controlBeenList.get(i5).getIdWord() + 1);
                SmartLedApplication.getDbDao().UpdateControlDeviceById(this.controlBeenList.get(i5));
            }
            this.deviceGroupBeanList.get(i).getDeviceList().add(0, deviceBean2);
            this.controlBeenList.add(size, controlBean2);
            controlBean2.setId(SmartLedApplication.getDbDao().InsertControlDevice(controlBean2));
        }
    }

    public int addNewGroup(String str) {
        DeviceGroupBean deviceGroupBean = new DeviceGroupBean(str, this.deviceGroupBeanList.size(), false);
        this.deviceGroupBeanList.add(deviceGroupBean);
        ControlBean controlBean = new ControlBean(null, null, deviceGroupBean.getId(), str, (deviceGroupBean.getId() + 1) * (-1));
        this.controlBeenList.add(0, controlBean);
        controlBean.setId(SmartLedApplication.getDbDao().InsertControlDevice(controlBean));
        return deviceGroupBean.getId();
    }

    public void deleteDevice(int i, int i2) {
        this.deviceGroupBeanList.get(i).getDeviceList().remove(i2);
        int size = this.deviceGroupBeanList.size();
        for (int i3 = 0; i3 < i; i3++) {
            if (i3 != 0) {
                size += this.deviceGroupBeanList.get(i3).getDeviceList().size();
            }
        }
        int i4 = size + i2;
        SmartLedApplication.getDbDao().DeleteControlDeviceById(this.controlBeenList.get(i4).getId());
        this.controlBeenList.remove(i4);
        for (int i5 = i4; i5 < (i4 - i2) + this.deviceGroupBeanList.get(i).getDeviceList().size(); i5++) {
            this.controlBeenList.get(i5).setIdWord(this.controlBeenList.get(i5).getIdWord() - 1);
            SmartLedApplication.getDbDao().UpdateControlDeviceById(this.controlBeenList.get(i5));
        }
    }

    public void deleteDeviceGroup(int i) {
        int i2 = this.selectGroup;
        if (i == i2) {
            this.selectGroup = 1;
            this.deviceGroupBeanList.get(1).setSelected(true);
        } else if (i < i2) {
            this.selectGroup = i2 - 1;
            this.deviceGroupBeanList.get(i).setSelected(true);
        }
        for (int i3 = 0; i3 < (this.deviceGroupBeanList.size() - i) - 1; i3++) {
            this.controlBeenList.get(i3).setGroupId(this.controlBeenList.get(i3).getGroupId() - 1);
            this.controlBeenList.get(i3).setIdWord(this.controlBeenList.get(i3).getIdWord() + 1);
            SmartLedApplication.getDbDao().UpdateControlDeviceById(this.controlBeenList.get(i3));
        }
        SmartLedApplication.getDbDao().DeleteControlDeviceById(this.controlBeenList.get((this.deviceGroupBeanList.size() - i) - 1).getId());
        this.controlBeenList.remove((this.deviceGroupBeanList.size() - i) - 1);
        int size = this.deviceGroupBeanList.size() - 1;
        for (int i4 = 0; i4 <= i; i4++) {
            if (i4 != 0) {
                size += this.deviceGroupBeanList.get(i4).getDeviceList().size();
            }
        }
        int i5 = i + 1;
        int size2 = size;
        for (int i6 = i5; i6 < this.deviceGroupBeanList.size(); i6++) {
            size2 += this.deviceGroupBeanList.get(i6).getDeviceList().size();
        }
        for (int i7 = size; i7 < size2; i7++) {
            this.controlBeenList.get(i7).setGroupId(this.controlBeenList.get(i7).getGroupId() - 1);
            this.controlBeenList.get(i7).setIdWord((this.controlBeenList.get(i7).getIdWord() & 255) | (this.controlBeenList.get(i7).getGroupId() << 16));
            SmartLedApplication.getDbDao().UpdateControlDeviceById(this.controlBeenList.get(i7));
        }
        for (int i8 = 0; i8 < this.deviceGroupBeanList.get(i).getDeviceList().size(); i8++) {
            SmartLedApplication.getDbDao().DeleteControlDeviceById(this.controlBeenList.get(size - this.deviceGroupBeanList.get(i).getDeviceList().size()).getId());
            this.controlBeenList.remove(size - this.deviceGroupBeanList.get(i).getDeviceList().size());
        }
        while (true) {
            int size3 = this.deviceGroupBeanList.size();
            List<DeviceGroupBean> list = this.deviceGroupBeanList;
            if (i5 >= size3) {
                list.remove(i);
                return;
            } else {
                list.get(i5).setId(this.deviceGroupBeanList.get(i5).getId() - 1);
                i5++;
            }
        }
    }

    public List<String> getConnectedAddressList(int i) {
        ArrayList arrayList = null;
        for (DeviceBean deviceBean : this.deviceGroupBeanList.get(i).getDeviceList()) {
            if (arrayList == null) {
                arrayList = new ArrayList();
            }
            if (deviceBean.getState() == DeviceBean.DEVICE_STATE_CONNECTED && deviceBean.isConfirmConnected()) {
                arrayList.add(deviceBean.getAddress());
            }
        }
        return arrayList;
    }

    public List<String> getConnectedDeviceNameList() {
        ArrayList arrayList = null;
        for (DeviceBean deviceBean : this.deviceGroupBeanList.get(1).getDeviceList()) {
            if (arrayList == null) {
                arrayList = new ArrayList();
            }
            if (deviceBean.getState() == DeviceBean.DEVICE_STATE_CONNECTED && deviceBean.isConfirmConnected()) {
                arrayList.add(deviceBean.getDeviceName());
            }
        }
        return arrayList;
    }

    public List<ControlBean> getControlBeenList() {
        return this.controlBeenList;
    }

    public List<DeviceGroupBean> getDeviceGroupBeanList() {
        return this.deviceGroupBeanList;
    }

    public String getFirstConnectedDevice() {
        for (DeviceBean deviceBean : this.deviceGroupBeanList.get(1).getDeviceList()) {
            if (deviceBean.getState() == DeviceBean.DEVICE_STATE_CONNECTED && deviceBean.isConfirmConnected()) {
                return deviceBean.getAddress();
            }
        }
        return null;
    }

    public DeviceBean getFirstDevice() {
        for (DeviceBean deviceBean : this.deviceGroupBeanList.get(1).getDeviceList()) {
            if (deviceBean.getState() == DeviceBean.DEVICE_STATE_CONNECTED && deviceBean.isConfirmConnected()) {
                return deviceBean;
            }
        }
        return null;
    }

    public List<String> getSelectConnectedAddressList() {
        ArrayList arrayList = new ArrayList();
        for (DeviceBean deviceBean : this.deviceGroupBeanList.get(this.selectGroup).getDeviceList()) {
            if (deviceBean.getState() == DeviceBean.DEVICE_STATE_CONNECTED && deviceBean.isConfirmConnected()) {
                arrayList.add(deviceBean.getAddress());
            }
        }
        return arrayList;
    }

    public List<String> getSelectConnectedDeviceNameList() {
        ArrayList arrayList = new ArrayList();
        for (DeviceBean deviceBean : this.deviceGroupBeanList.get(this.selectGroup).getDeviceList()) {
            if (deviceBean.getState() == DeviceBean.DEVICE_STATE_CONNECTED && deviceBean.isConfirmConnected()) {
                Log.i("test233", "getSelectConnectedDeviceNameList .add " + deviceBean.getDeviceName() + " 将设备名加入已连接列表");
                arrayList.add(deviceBean.getDeviceName());
            }
        }
        return arrayList;
    }

    public void renameGroup(int i, String str) {
        DeviceGroupBean deviceGroupBean = this.deviceGroupBeanList.get(i);
        deviceGroupBean.setGroupName(str);
        updateControlBeanNameById(deviceGroupBean.getId(), str);
    }

    public void setSelectDevice(String str) {
        this.address = str;
        updateSelectDeviceStatus(str);
    }

    public void setSelectGroup(int i) {
        Iterator<DeviceGroupBean> it = this.deviceGroupBeanList.iterator();
        while (it.hasNext()) {
            it.next().setSelected(false);
        }
        this.deviceGroupBeanList.get(i).setSelected(true);
        this.selectGroup = i;
    }

    public void addNewControlBean(List<DeviceBean> list, int i) {
        Iterator<DeviceBean> it = list.iterator();
        while (it.hasNext()) {
            addNewControlBean(it.next(), i, false, false);
        }
    }
}
