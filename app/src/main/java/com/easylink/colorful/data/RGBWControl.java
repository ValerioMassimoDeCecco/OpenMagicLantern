package com.easylink.colorful.data;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class RGBWControl {
    private static final boolean CCT_DEFAULT_ON = true;
    private static final boolean RGB_DEFAULT_ON = true;
    private static final boolean W_DEFAULT_ON = true;
    private static RGBWControl sInstance;
    private boolean RGBOn = true;
    private boolean WOn = true;
    private boolean CCTOn = true;

    private RGBWControl() {
    }

    public static RGBWControl getsInstance() {
        if (sInstance == null) {
            synchronized (RGBWControl.class) {
                try {
                    if (sInstance == null) {
                        sInstance = new RGBWControl();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return sInstance;
    }

    public boolean isCCTOn() {
        return this.CCTOn;
    }

    public boolean isRGBOn() {
        return this.RGBOn;
    }

    public boolean isWOn() {
        return this.WOn;
    }

    public void setCCTOn(boolean z) {
        this.CCTOn = z;
    }

    public void setRGBOn(boolean z) {
        this.RGBOn = z;
    }

    public void setWOn(boolean z) {
        this.WOn = z;
    }
}
