package com.easylink.colorful.beans;

import java.util.Objects;

/* Ported from the decompiled APK. defpackage.od0.a (Objects.equals) replaced
 * with java.util.Objects.equals. */
public final class HexDataDetail {
    public static final int $stable = 0;
    private final int len;
    private final int type;
    private final String value;

    public HexDataDetail(int i, int i2, String str) {
        this.len = i;
        this.type = i2;
        this.value = str;
    }

    public final int component1() {
        return this.len;
    }

    public final int component2() {
        return this.type;
    }

    public final String component3() {
        return this.value;
    }

    public final HexDataDetail copy(int i, int i2, String str) {
        return new HexDataDetail(i, i2, str);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof HexDataDetail)) {
            return false;
        }
        HexDataDetail hexDataDetail = (HexDataDetail) obj;
        return this.len == hexDataDetail.len
                && this.type == hexDataDetail.type
                && Objects.equals(this.value, hexDataDetail.value);
    }

    public final int getLen() {
        return this.len;
    }

    public final int getType() {
        return this.type;
    }

    public final String getValue() {
        return this.value;
    }

    public int hashCode() {
        return (((this.len * 31) + this.type) * 31) + this.value.hashCode();
    }

    public String toString() {
        return "HexDataDetail(len=" + this.len + ", type=" + this.type + ", value=" + this.value + ')';
    }
}
