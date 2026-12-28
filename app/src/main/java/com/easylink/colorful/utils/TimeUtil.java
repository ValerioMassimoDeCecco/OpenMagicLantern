package com.easylink.colorful.utils;

import com.easylink.colorful.beans.Music;
import java.text.SimpleDateFormat;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class TimeUtil {
    public static int calcProgress(int i, Music music) {
        if (music == null || music.getDuration() == 0) {
            return 0;
        }
        return (int) (((long) (i * 100)) / music.getDuration());
    }

    public static String ms2TimeFormat(long j) {
        return new SimpleDateFormat("mm:ss").format(Long.valueOf(j));
    }

    public static long progress2Ms(int i, Music music) {
        if (music != null) {
            return (((long) i) * music.getDuration()) / 100;
        }
        return 0L;
    }
}
