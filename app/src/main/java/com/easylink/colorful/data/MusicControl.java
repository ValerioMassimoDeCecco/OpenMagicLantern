package com.easylink.colorful.data;

import com.easylink.colorful.beans.Music;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class MusicControl {
    private static MusicControl musicControl;
    private List<Music> musicList = new ArrayList();

    private MusicControl() {
    }

    public static MusicControl getInstance() {
        if (musicControl == null) {
            synchronized (MusicControl.class) {
                try {
                    if (musicControl == null) {
                        musicControl = new MusicControl();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return musicControl;
    }

    public List<Music> getMusicList() {
        return this.musicList;
    }
}
