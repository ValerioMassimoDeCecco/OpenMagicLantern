package com.easylink.colorful.data;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class TimingControl {
    private static onTimeReadListener onTimeReadListener;
    private static TimingControl sInstance;
    private int hour1 = 0;
    private int minute1 = 0;
    private int second1 = 0;
    private int weeks1 = 0;
    private boolean on1 = false;
    private int hour2 = 0;
    private int minute2 = 0;
    private int second2 = 0;
    private int weeks2 = 0;
    private boolean on2 = false;

    /* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
    public interface onTimeReadListener {
        void onTimeRead();
    }

    private TimingControl() {
    }

    public static TimingControl getsInstance() {
        if (sInstance == null) {
            synchronized (RGBWControl.class) {
                try {
                    if (sInstance == null) {
                        sInstance = new TimingControl();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return sInstance;
    }

    public static void setOnTimeReadListener(onTimeReadListener ontimereadlistener) {
        onTimeReadListener = ontimereadlistener;
    }

    public int getHour1() {
        return this.hour1;
    }

    public int getHour2() {
        return this.hour2;
    }

    public int getMinute1() {
        return this.minute1;
    }

    public int getMinute2() {
        return this.minute2;
    }

    public int getSecond1() {
        return this.second1;
    }

    public int getSecond2() {
        return this.second2;
    }

    public int getWeeks1() {
        return this.weeks1;
    }

    public int getWeeks2() {
        return this.weeks2;
    }

    public boolean isOn1() {
        return this.on1;
    }

    public boolean isOn2() {
        return this.on2;
    }

    public void setHour1(int i) {
        this.hour1 = i;
    }

    public void setHour2(int i) {
        this.hour2 = i;
    }

    public void setMinute1(int i) {
        this.minute1 = i;
    }

    public void setMinute2(int i) {
        this.minute2 = i;
    }

    public void setOn1(boolean z) {
        this.on1 = z;
    }

    public void setOn2(boolean z) {
        this.on2 = z;
    }

    public void setSecond1(int i) {
        this.second1 = i;
    }

    public void setSecond2(int i) {
        this.second2 = i;
    }

    public void setWeeks1(int i) {
        this.weeks1 = i;
    }

    public void setWeeks2(int i) {
        this.weeks2 = i;
    }
}
