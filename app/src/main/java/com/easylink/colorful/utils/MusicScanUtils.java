package com.easylink.colorful.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;
import com.easylink.colorful.beans.Music;
import java.util.Objects;
import wl.smartled.rgb.R;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/* Ported from the decompiled APK. defpackage.od0.a → java.util.Objects.equals;
 * defpackage.xm1.t(str,"mp3",...) → endsWith("mp3") ignore case;
 * defpackage.xm1.A(str2,".mp3",...) → removeSuffix(".mp3").
 * Asset scan then local MediaStore scan, preserving the original structure,
 * duration quirks and the <unknown> artist mapping. */
public final class MusicScanUtils {
    private static final int limitDuration = 60000;
    private static final String musicFilterSql = "_data like '%.flac' or _data like '%.mp3' or _data like '%.wma' or _data like '%.ape' or _data like '%.wav' or _data like '%.m4a' or _data like '%.aac'";
    private boolean isRunning;
    private MusicScanThread musicScanThread;
    private final ScanResultListener scanResultListener;
    public static final Companion Companion = new Companion();
    public static final int $stable = 8;

    public MusicScanUtils(Context context, ScanResultListener scanResultListener) {
        this.musicScanThread = new MusicScanThread(this, context);
        this.scanResultListener = scanResultListener;
    }

    public final class MusicScanThread extends Thread {
        private Context context;
        private List<Music> musicList;
        final MusicScanUtils this$0;

        public MusicScanThread(MusicScanUtils musicScanUtils, Context context) {
            this.this$0 = musicScanUtils;
            this.context = context;
            this.musicList = new ArrayList<>();
        }

        @Override
        public void run() {
            super.run();
            this.musicList.clear();
            try {
                this.musicList.addAll(this.this$0.queryAssertMusic(this.context));
            } catch (IOException e) {
                e.printStackTrace();
            }
            this.musicList.addAll(this.this$0.queryLocalMusic(this.context));
            if (this.this$0.scanResultListener != null && this.this$0.isRunning) {
                this.this$0.scanResultListener.onScanResult(this.musicList);
            }
            this.this$0.isRunning = false;
            this.this$0.musicScanThread = null;
        }
    }

    public interface ScanResultListener {
        void onScanResult(List<Music> list);
    }

    @SuppressLint({"Range"})
    public final List<Music> queryAssertMusic(Context context) throws IOException {
        AssetFileDescriptor assetFileDescriptorOpenFd = null;
        long length = 0;
        long duration = 0;
        String str = null;
        MediaPlayer mediaPlayer = null;
        MediaMetadataRetriever mediaMetadataRetriever = null;
        String strExtractMetadata = null;
        String strExtractMetadata2 = null;
        String strA = null;
        String str3 = null;
        ArrayList<Music> arrayList = new ArrayList<>();
        boolean z = false;
        String[] list = new String[0];
        try {
            list = context.getAssets().list("musics");
        } catch (IOException e) {
            e.printStackTrace();
        }
        int length2 = list.length;
        int i = 0;
        while (i < length2) {
            String str2 = list[i];
            if (str2.toLowerCase().endsWith("mp3")) {
                mediaPlayer = new MediaPlayer();
                str3 = "musics/" + str2;
                mediaPlayer.reset();
                mediaPlayer.setAudioStreamType(3);
                try {
                    assetFileDescriptorOpenFd = context.getAssets().openFd(str3);
                    length = assetFileDescriptorOpenFd.getLength();
                    mediaPlayer.setDataSource(assetFileDescriptorOpenFd.getFileDescriptor(),
                            assetFileDescriptorOpenFd.getStartOffset(), length);
                    mediaPlayer.prepare();
                } catch (IOException e2) {
                    e2.printStackTrace();
                }
                try {
                    duration = mediaPlayer.getDuration();
                    mediaPlayer.release();
                    mediaPlayer = null;
                    if (assetFileDescriptorOpenFd != null) {
                        mediaMetadataRetriever = new MediaMetadataRetriever();
                        mediaMetadataRetriever.setDataSource(
                                assetFileDescriptorOpenFd.getFileDescriptor(),
                                assetFileDescriptorOpenFd.getStartOffset(), length);
                        strExtractMetadata = mediaMetadataRetriever.extractMetadata(7);
                        str = mediaMetadataRetriever.extractMetadata(1);
                        String album = mediaMetadataRetriever.extractMetadata(2);
                        strExtractMetadata2 = album;
                        if (duration == 0) {
                            String meta = mediaMetadataRetriever.extractMetadata(9);
                            if (meta == null || meta.length() == 0) {
                                meta = "0";
                            }
                            duration = Long.parseLong(meta);
                        }
                        try {
                            assetFileDescriptorOpenFd.close();
                        } catch (IOException e4) {
                            e4.printStackTrace();
                        }
                        mediaMetadataRetriever.release();
                        mediaMetadataRetriever = null;
                    }
                } catch (Exception e3) {
                    e3.printStackTrace();
                    duration = mediaPlayer != null ? mediaPlayer.getDuration() : 0;
                    if (mediaPlayer != null) {
                        mediaPlayer.release();
                        mediaPlayer = null;
                    }
                }
                if (strA == null) {
                    strA = removeSuffix(str2, ".mp3");
                }
                if (str == null) {
                    str = "";
                }
                if (strExtractMetadata == null) {
                    strExtractMetadata = "";
                }
                Music music = new Music();
                music.setTitle(strA);
                music.setArtist(str);
                music.setAlbum(strExtractMetadata);
                music.setDuration(duration);
                music.setPath(str3);
                music.setFileName(str2);
                music.setFileSize(length);
                music.setType(Music.Type.ASSET);
                arrayList.add(music);
                strA = null;
                str = null;
                strExtractMetadata = null;
                strExtractMetadata2 = null;
                duration = 0;
                length = 0;
                str3 = null;
                assetFileDescriptorOpenFd = null;
            }
            i++;
        }
        return arrayList;
    }

    @SuppressLint({"Range"})
    public final List<Music> queryLocalMusic(Context context) {
        ArrayList<Music> arrayList = new ArrayList<>();
        Cursor cursorQuery = context.getContentResolver().query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, null, musicFilterSql, null, "title_key");
        if (cursorQuery != null) {
            arrayList.clear();
            while (cursorQuery.moveToNext() && this.isRunning) {
                try {
                    if (cursorQuery.getInt(cursorQuery.getColumnIndex("is_music")) != 0) {
                        String string = cursorQuery.getString(cursorQuery.getColumnIndex("_data"));
                        MediaPlayer mediaPlayerCreate = MediaPlayer.create(context, Uri.parse(string));
                        long duration;
                        if (mediaPlayerCreate != null) {
                            duration = mediaPlayerCreate.getDuration();
                            mediaPlayerCreate.release();
                        } else {
                            duration = 0;
                        }
                        if (duration >= limitDuration) {
                            String string2 = cursorQuery.getString(cursorQuery.getColumnIndex("title"));
                            String string3 = cursorQuery.getString(cursorQuery.getColumnIndex("artist"));
                            String unknown = context.getString(R.string.string_music_unknown);
                            if (Objects.equals(string3, "<unknown>")) {
                                string3 = unknown;
                            }
                            String string5 = cursorQuery.getString(cursorQuery.getColumnIndex("album"));
                            String string6 = cursorQuery.getString(cursorQuery.getColumnIndex("_display_name"));
                            long j = cursorQuery.getLong(cursorQuery.getColumnIndex("_size"));
                            Music music = new Music();
                            music.setTitle(string2);
                            music.setArtist(string3);
                            music.setAlbum(string5);
                            music.setDuration(duration);
                            music.setPath(string);
                            music.setFileName(string6);
                            music.setFileSize(j);
                            music.setType(Music.Type.LOCAL);
                            arrayList.add(music);
                        }
                    }
                } catch (IllegalStateException e) {
                    e.printStackTrace();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
            cursorQuery.close();
        }
        return arrayList;
    }

    private static String removeSuffix(String str, String suffix) {
        if (str != null && str.endsWith(suffix)) {
            return str.substring(0, str.length() - suffix.length());
        }
        return str;
    }

    public final boolean isRunning() {
        return this.isRunning;
    }

    public final void start() {
        MusicScanThread musicScanThread = this.musicScanThread;
        if (musicScanThread != null) {
            this.isRunning = true;
            musicScanThread.start();
        }
    }

    public final void stop() {
        if (this.isRunning) {
            this.isRunning = false;
        }
    }

    public static final class Companion {
        private Companion() {
        }
    }
}
