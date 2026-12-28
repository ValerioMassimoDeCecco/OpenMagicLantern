package com.easylink.colorful.beans;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class ControlBean {
    private String address;
    private int bright1;
    private int bright2;
    private int color;
    private int colorPointX;
    private int colorPointY;
    private String deviceName;
    private int flashMode;
    private int flashSpeed;
    private int groupId;
    private String groupName;
    private int id;
    private int idWord;
    private int mode;
    private int modeIndex;
    private int paletteMode;

    public ControlBean(String str, String str2, int i, String str3, int i2) {
        this.address = str;
        this.deviceName = str2;
        this.groupId = i;
        this.groupName = str3;
        this.idWord = i2;
        this.bright1 = 100;
        this.bright2 = 100;
        this.color = -65536;
        this.colorPointX = 0;
        this.colorPointY = 0;
        this.mode = 0;
        this.modeIndex = 0;
        this.flashMode = 0;
        this.flashSpeed = 0;
    }

    public String getAddress() {
        return this.address;
    }

    public int getBright1() {
        return this.bright1;
    }

    public int getBright2() {
        return this.bright2;
    }

    public int getColor() {
        return this.color;
    }

    public int getColorPointX() {
        return this.colorPointX;
    }

    public int getColorPointY() {
        return this.colorPointY;
    }

    public String getDeviceName() {
        return this.deviceName;
    }

    public int getFlashMode() {
        return this.flashMode;
    }

    public int getFlashSpeed() {
        return this.flashSpeed;
    }

    public int getGroupId() {
        return this.groupId;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public int getId() {
        return this.id;
    }

    public int getIdWord() {
        return this.idWord;
    }

    public int getMode() {
        return this.mode;
    }

    public int getModeIndex() {
        return this.modeIndex;
    }

    public int getPaletteMode() {
        return this.paletteMode;
    }

    public void setAddress(String str) {
        this.address = str;
    }

    public void setBright1(int i) {
        this.bright1 = i;
    }

    public void setBright2(int i) {
        this.bright2 = i;
    }

    public void setColor(int i) {
        this.color = i;
    }

    public void setColorPointX(int i) {
        this.colorPointX = i;
    }

    public void setColorPointY(int i) {
        this.colorPointY = i;
    }

    public void setDeviceName(String str) {
        this.deviceName = str;
    }

    public void setFlashMode(int i) {
        this.flashMode = i;
    }

    public void setFlashSpeed(int i) {
        this.flashSpeed = i;
    }

    public void setGroupId(int i) {
        this.groupId = i;
    }

    public void setGroupName(String str) {
        this.groupName = str;
    }

    public void setId(int i) {
        this.id = i;
    }

    public void setIdWord(int i) {
        this.idWord = i;
    }

    public void setMode(int i) {
        this.mode = i;
    }

    public void setModeIndex(int i) {
        this.modeIndex = i;
    }

    public void setPaletteMode(int i) {
        this.paletteMode = i;
    }

    public ControlBean() {
    }
}
