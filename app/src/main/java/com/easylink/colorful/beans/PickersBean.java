package com.easylink.colorful.beans;

import java.io.Serializable;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class PickersBean implements Serializable {
    private static final long serialVersionUID = 1;
    private int index;
    private String showConetnt;
    private int showId;

    public PickersBean(int i, String str, int i2) {
        this.showConetnt = str;
        this.showId = i2;
        this.index = i;
    }

    public int getIndex() {
        return this.index;
    }

    public String getShowConetnt() {
        return this.showConetnt;
    }

    public int getShowId() {
        return this.showId;
    }

    public PickersBean(String str, int i) {
        this.showConetnt = str;
        this.showId = i;
    }

    public PickersBean() {
    }
}
