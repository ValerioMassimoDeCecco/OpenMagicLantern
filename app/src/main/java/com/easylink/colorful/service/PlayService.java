package com.easylink.colorful.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.AssetFileDescriptor;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.audiofx.Visualizer;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.core.content.ContextCompat;
import com.easylink.colorful.beans.CurrentModeBean;
import com.easylink.colorful.beans.Music;
import com.easylink.colorful.constants.Actions;
import com.easylink.colorful.constants.Extras;
import com.easylink.colorful.constants.Permissions;
import com.easylink.colorful.constants.PlayModeEnum;
import com.easylink.colorful.data.MusicControl;
import com.easylink.colorful.receiver.NoisyAudioStreamReceiver;
import com.easylink.colorful.utils.MusicScanUtils;
import com.easylink.colorful.utils.PermissionsBroadcastUtils;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import wl.smartled.rgb.MainActivity;
import wl.smartled.rgb.R;

/* Ported from the decompiled APK. Notification target retargeted from the
 * original activity class to wl.smartled.rgb.MainActivity; defpackage.h31 /
 * defpackage.mf / defpackage.s01 / defpackage.zl0 helpers removed and replaced
 * with android.app.Notification APIs, literal PendingIntent.FLAG_IMMUTABLE,
 * Permissions.MUSIC_MODE, and PermissionsBroadcastUtils local broadcasts.
 * Channel id "PlayService", foreground id 100, lights/vib off, bypassDnd,
 * badge off, lockscreen visibility private, custom music_notification layout
 * and all timing/FFT/play-mode details preserved. */
public class PlayService extends Service implements MediaPlayer.OnCompletionListener, AudioManager.OnAudioFocusChangeListener, Visualizer.OnDataCaptureListener, MusicScanUtils.ScanResultListener {
    private static final int MESSAGE_CHECK_MUSIC_PLAYING_INFO = 500;
    private static final String NOTIFICATIONCHANNEL_ID = "PlayService";
    private static final int NOTIFICATIONCH_ID = 100;
    private static final String TAG = "PlayService";
    private static final long TIME_UPDATE = 100;
    private boolean isForegroundStarted;
    private boolean isPausing;
    private boolean isPreparing;
    private AudioManager mAudioManager;
    private OnPlayerEventListener mListener;
    private NoisyAudioStreamReceiver mNoisyReceiver;
    private Music mPlayingMusic;
    private MusicNotificationBroadcastReceiver musicNotificationBroadcastReceiver;
    private MusicScanUtils musicScanUtil;
    private Notification notification;
    private NotificationManager notificationManager;
    private long quitTimerRemain;
    private RemoteViews remoteViews;
    private Visualizer silentVisualizer;
    private Visualizer visualizer;
    private final Handler mHandler = new Handler();
    private int mPlayingPosition = -1;
    private PlayModeEnum mode = PlayModeEnum.LOOP;
    private MediaPlayer mPlayer = new MediaPlayer();
    private MediaPlayer mSilentPlayer = new MediaPlayer();
    byte[] model = new byte[11];
    private static String[] silentPlayPhones = {"hi6", "hi3"};
    private static boolean isSilentPlay = false;
    private List<Music> mMusicList = MusicControl.getInstance().getMusicList();
    private final IntentFilter mNoisyFilter = new IntentFilter("android.media.AUDIO_BECOMING_NOISY");
    private final Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 101) {
                if (message.arg1 == 1) {
                    PlayService.this.updateMusicList();
                    if (PlayService.isSilentPlay && PlayService.this.silentVisualizer == null && PlayService.this.mSilentPlayer != null) {
                        PlayService.this.silentVisualizer = new Visualizer(PlayService.this.mSilentPlayer.getAudioSessionId());
                        PlayService.this.silentVisualizer.setCaptureSize(Visualizer.getCaptureSizeRange()[1]);
                        PlayService.this.silentVisualizer.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
                            @Override
                            public void onFftDataCapture(Visualizer visualizer, byte[] bArr, int i2) {
                            }

                            @Override
                            public void onWaveFormDataCapture(Visualizer visualizer, byte[] bArr, int i2) {
                            }
                        }, Visualizer.getMaxCaptureRate() / 4, false, true);
                    }
                    if (PlayService.this.visualizer != null || PlayService.this.mPlayer == null) {
                        return;
                    }
                    PlayService.this.visualizer = new Visualizer(PlayService.this.mPlayer.getAudioSessionId());
                    PlayService.this.visualizer.setCaptureSize(Visualizer.getCaptureSizeRange()[1]);
                    PlayService.this.visualizer.setDataCaptureListener(PlayService.this, Visualizer.getMaxCaptureRate() / 2, false, true);
                    return;
                }
                return;
            }
            if (i == PlayService.MESSAGE_CHECK_MUSIC_PLAYING_INFO) {
                PlayService.this.handler.removeMessages(PlayService.MESSAGE_CHECK_MUSIC_PLAYING_INFO);
                PlayService.this.initRemoteViews();
                if (PlayService.this.remoteViews != null) {
                    if (PlayService.this.mPlayingMusic != null) {
                        PlayService.this.remoteViews.setTextViewText(R.id.id_tv_music_name, PlayService.this.mPlayingMusic.getFileName());
                        PlayService.this.remoteViews.setTextViewText(R.id.id_tv_music_info, PlayService.this.mPlayingMusic.getArtist());
                    }
                    PlayService.this.remoteViews.setImageViewBitmap(R.id.id_iv_play_pause_music, BitmapFactory.decodeResource(PlayService.this.getResources(), PlayService.this.isPlaying() ? R.drawable.ic_ntf_music_play : R.drawable.ic_ntf_music_stop));
                }
                PlayService playService = PlayService.this;
                playService.getNotification("PlayService", playService.remoteViews);
                boolean z = PlayService.this.isForegroundStarted;
                PlayService playService2 = PlayService.this;
                if (!z) {
                    playService2.startForeground(100, playService2.notification);
                } else if (playService2.notificationManager != null) {
                    PlayService.this.notificationManager.notify(100, PlayService.this.notification);
                }
            }
        }
    };
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(Actions.ACTION_REQUEST_PERMISSION_RESULT)
                    && Arrays.equals(intent.getStringArrayExtra(Extras.PERMISSION_NAME), Permissions.MUSIC_MODE)) {
                PermissionsBroadcastUtils.sendPermissionsMessageResult(intent, PlayService.this.handler);
            }
        }
    };
    private final MediaPlayer.OnPreparedListener mPreparedListener = new MediaPlayer.OnPreparedListener() {
        @Override
        public void onPrepared(MediaPlayer mediaPlayer) {
            PlayService.this.isPreparing = false;
            PlayService.this.start();
        }
    };
    private final Runnable mBackgroundRunnable = new Runnable() {
        @Override
        public void run() {
            if (PlayService.this.isPlaying() && PlayService.this.mListener != null) {
                PlayService.this.mListener.onPublish(PlayService.this.mPlayer.getCurrentPosition());
            }
            PlayService.this.mHandler.postDelayed(this, PlayService.TIME_UPDATE);
        }
    };
    private final Runnable mQuitRunnable = new Runnable() {
        @Override
        public void run() {
            quitTimerRemain -= 1000;
            long j = quitTimerRemain;
            if (j <= 0) {
                stop();
                return;
            }
            if (mListener != null) {
                mListener.onTimer(quitTimerRemain);
            }
            mHandler.postDelayed(this, 1000L);
        }
    };

    static final class AnonymousClass6 {
        static final int[] $SwitchMap$com$easylink$colorful$constants$PlayModeEnum = new int[PlayModeEnum.values().length];

        static {
            try {
                $SwitchMap$com$easylink$colorful$constants$PlayModeEnum[PlayModeEnum.SHUFFLE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$easylink$colorful$constants$PlayModeEnum[PlayModeEnum.SINGLE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$easylink$colorful$constants$PlayModeEnum[PlayModeEnum.LOOP.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    private class MusicNotificationBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                String action = intent.getAction();
                if (Actions.MUSIC_SERVICE_NOTIFICATION_PREVIOUS.equals(action)) {
                    PlayService.this.prev();
                    PlayService.this.sendModeSwitchBroadcast();
                    return;
                }
                if (Actions.MUSIC_SERVICE_NOTIFICATION_NEXT.equals(action)) {
                    PlayService.this.next();
                    PlayService.this.sendModeSwitchBroadcast();
                    return;
                }
                if (Actions.MUSIC_SERVICE_NOTIFICATION_PLAY_PAUSE.equals(action)) {
                    PlayService.this.playPause();
                    PlayService.this.sendModeSwitchBroadcast();
                } else if (Actions.MUSIC_SERVICE_NOTIFICATION_CLOSE.equals(action)) {
                    if (PlayService.this.isPlaying()) {
                        PlayService.this.pause();
                    }
                    PlayService.this.stopForeground(true);
                    PlayService.this.isForegroundStarted = false;
                    PlayService.this.handler.removeMessages(PlayService.MESSAGE_CHECK_MUSIC_PLAYING_INFO);
                }
            }
        }
    }

    public interface OnPlayerEventListener {
        void onChange(Music music);

        void onListMusic(List<Music> list);

        void onMusicFftCapture(byte[] bArr);

        void onPlayerPause();

        void onPlayerResume();

        void onPublish(int i);

        void onStartLoadingMusic();

        void onTimer(long j);
    }

    public class PlayBinder extends Binder {
        public PlayService getService() {
            return PlayService.this;
        }
    }

    private void destroyMediaPlayer() {
        MediaPlayer mediaPlayer = mPlayer;
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mPlayer = null;
        }
    }

    private void destroyVisualizer() {
        Visualizer v = this.visualizer;
        if (v != null) {
            v.release();
            this.visualizer = null;
        }
    }

    private void getNotification(String str, RemoteViews remoteViews) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setAction(Actions.MUSIC_SERVICE_NOTIFICATION_CHANGE_MODE);
        intent.putExtra(Extras.MUSIC_SERVICE_NOTIFICATION_CHANGE_MODE, 2);
        Notification.Builder builder = new Notification.Builder(this);
        builder.setContentIntent(PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE))
                .setContentTitle(getString(R.string.app_name))
                .setSmallIcon(R.mipmap.ic_logo)
                .setWhen(System.currentTimeMillis())
                .setNumber(0)
                .setAutoCancel(false)
                .setOngoing(true);
        int i = Build.VERSION.SDK_INT;
        if (i >= 26) {
            builder.setChannelId(str);
        }
        if (i >= 24) {
            builder.setVisibility(Notification.VISIBILITY_PRIVATE);
            builder.setCustomContentView(remoteViews);
        }
        notification = builder.build();
    }

    private void initRemoteViews() {
        if (remoteViews == null) {
            remoteViews = new RemoteViews(getPackageName(), R.layout.music_notification);
            remoteViews.setOnClickPendingIntent(R.id.id_iv_play_prev_music, PendingIntent.getBroadcast(this, (int) System.currentTimeMillis(), new Intent(Actions.MUSIC_SERVICE_NOTIFICATION_PREVIOUS), PendingIntent.FLAG_IMMUTABLE));
            remoteViews.setOnClickPendingIntent(R.id.id_iv_play_next_music, PendingIntent.getBroadcast(this, (int) System.currentTimeMillis(), new Intent(Actions.MUSIC_SERVICE_NOTIFICATION_NEXT), PendingIntent.FLAG_IMMUTABLE));
            remoteViews.setOnClickPendingIntent(R.id.id_iv_play_pause_music, PendingIntent.getBroadcast(this, (int) System.currentTimeMillis(), new Intent(Actions.MUSIC_SERVICE_NOTIFICATION_PLAY_PAUSE), PendingIntent.FLAG_IMMUTABLE));
            remoteViews.setOnClickPendingIntent(R.id.id_iv_close_notification, PendingIntent.getBroadcast(this, (int) System.currentTimeMillis(), new Intent(Actions.MUSIC_SERVICE_NOTIFICATION_CLOSE), PendingIntent.FLAG_IMMUTABLE));
        }
    }

    private void initVisualizer() {
        MediaPlayer mediaPlayer = mPlayer;
        if (mediaPlayer == null || mediaPlayer.getAudioSessionId() == 0 || visualizer != null) {
            return;
        }
        Visualizer visualizer = new Visualizer(mPlayer.getAudioSessionId());
        this.visualizer = visualizer;
        visualizer.setCaptureSize(Visualizer.getCaptureSizeRange()[1]);
        this.visualizer.setDataCaptureListener(this, Visualizer.getMaxCaptureRate() / 2, false, true);
    }

    private void pause() {
        if (isPlaying()) {
            if (isSilentPlay) {
                mSilentPlayer.pause();
            }
            destroyVisualizer();
            mPlayer.pause();
            isPausing = true;
            mHandler.removeCallbacks(mBackgroundRunnable);
            mAudioManager.abandonAudioFocus(this);
            NoisyAudioStreamReceiver noisyAudioStreamReceiver = mNoisyReceiver;
            if (noisyAudioStreamReceiver != null) {
                unregisterReceiver(noisyAudioStreamReceiver);
                mNoisyReceiver = null;
            }
            OnPlayerEventListener onPlayerEventListener = mListener;
            if (onPlayerEventListener != null) {
                onPlayerEventListener.onPlayerPause();
            }
            handler.sendEmptyMessageDelayed(MESSAGE_CHECK_MUSIC_PLAYING_INFO, 200L);
        }
    }

    private void resume() {
        if (isPausing()) {
            start();
            Visualizer visualizer = silentVisualizer;
            if (visualizer != null) {
                visualizer.setEnabled(true);
            }
            Visualizer visualizer2 = this.visualizer;
            if (visualizer2 != null) {
                visualizer2.setEnabled(true);
            }
            OnPlayerEventListener onPlayerEventListener = mListener;
            if (onPlayerEventListener != null) {
                onPlayerEventListener.onPlayerResume();
            }
            handler.sendEmptyMessageDelayed(MESSAGE_CHECK_MUSIC_PLAYING_INFO, 200L);
        }
    }

    private void sendModeSwitchBroadcast() {
        if (CurrentModeBean.getSavedMode(this) != 2) {
            Intent intent = new Intent();
            intent.setAction(Actions.MUSIC_SERVICE_NOTIFICATION_CHANGE_MODE);
            intent.putExtra(Extras.MUSIC_SERVICE_NOTIFICATION_CHANGE_MODE, 2);
            PermissionsBroadcastUtils.sendBroadcast(this, intent);
        }
    }

    private void start() {
        mPlayer.start();
        isPausing = false;
        mHandler.post(mBackgroundRunnable);
        mAudioManager.requestAudioFocus(this, 3, 1);
        if (mNoisyReceiver == null) {
            NoisyAudioStreamReceiver noisyAudioStreamReceiver = new NoisyAudioStreamReceiver();
            mNoisyReceiver = noisyAudioStreamReceiver;
            IntentFilter intentFilter = mNoisyFilter;
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(noisyAudioStreamReceiver, intentFilter, ContextCompat.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(noisyAudioStreamReceiver, intentFilter);
            }
        }
        initVisualizer();
        if (this.visualizer != null) {
            this.visualizer.setEnabled(true);
        }
    }

    public static void startCommand(Context context, String str) {
        Intent intent = new Intent(context, PlayService.class);
        intent.setAction(str);
        context.startService(intent);
    }

    private void stopQuitTimer() {
        mHandler.removeCallbacks(mQuitRunnable);
    }

    public PlayModeEnum getMode() {
        return mode;
    }

    public List<Music> getMusicList() {
        return mMusicList;
    }

    public Music getPlayingMusic() {
        return mPlayingMusic;
    }

    public int getPlayingPosition() {
        return mPlayingPosition;
    }

    public boolean isMusicListLoading() {
        return musicScanUtil != null && musicScanUtil.isRunning();
    }

    public boolean isPausing() {
        return mPlayer != null && isPausing;
    }

    public boolean isPlaying() {
        return mPlayer != null && mPlayer.isPlaying();
    }

    public boolean isPreparing() {
        return mPlayer != null && isPreparing;
    }

    public void next() {
        MusicScanUtils musicScanUtils = musicScanUtil;
        if ((musicScanUtils == null || !musicScanUtils.isRunning()) && !mMusicList.isEmpty()) {
            int i = AnonymousClass6.$SwitchMap$com$easylink$colorful$constants$PlayModeEnum[mode.ordinal()];
            if (i == 1) {
                int iNextInt = new Random().nextInt(mMusicList.size());
                mPlayingPosition = iNextInt;
                play(iNextInt);
            } else {
                int i2 = mPlayingPosition;
                if (i != 2) {
                    play(i2 + 1);
                } else {
                    play(i2);
                }
            }
        }
    }

    @Override
    public void onAudioFocusChange(int i) {
        if (i == -3 || i == -2 || i == -1) {
            pause();
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        PermissionsBroadcastUtils.sendRequestPermissionBroadcast(this, Permissions.MUSIC_MODE);
        return new PlayBinder();
    }

    @Override
    public void onCompletion(MediaPlayer mediaPlayer) {
        next();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i("PlayService", "onCreate: ".concat(getClass().getSimpleName()));
        for (String str : silentPlayPhones) {
            if (Build.HARDWARE.toLowerCase().startsWith(str)) {
                isSilentPlay = true;
                break;
            }
        }
        mAudioManager = (AudioManager) getSystemService("audio");
        mPlayer.setOnCompletionListener(this);
        mSilentPlayer.setOnCompletionListener(this);
        PermissionsBroadcastUtils.registerLocalReceiver(this, receiver, new IntentFilter(Actions.ACTION_REQUEST_PERMISSION_RESULT));
    }

    @Override
    public void onDestroy() {
        stop();
        if (musicScanUtil != null) {
            musicScanUtil.stop();
            musicScanUtil = null;
        }
        if (silentVisualizer != null) {
            silentVisualizer.setEnabled(false);
        }
        if (visualizer != null) {
            visualizer.setEnabled(false);
        }
        mHandler.removeCallbacksAndMessages(null);
        if (musicNotificationBroadcastReceiver != null) {
            unregisterReceiver(musicNotificationBroadcastReceiver);
        }
        if (isForegroundStarted) {
            stopForeground(true);
        }
        PermissionsBroadcastUtils.unregisterLocalReceiver(this, receiver);
        if (mNoisyReceiver != null) {
            unregisterReceiver(mNoisyReceiver);
        }
        super.onDestroy();
        Log.i("PlayService", "onDestroy: ".concat(getClass().getSimpleName()));
    }

    @Override
    public void onFftDataCapture(Visualizer visualizer, byte[] bArr, int i) {
        model[0] = (byte) Math.abs((int) bArr[1]);
        int i2 = 1;
        for (int i3 = 2; i3 < 18; i3 += 2) {
            model[i2] = (byte) Math.hypot(bArr[i3], bArr[i3 + 1]);
            i2++;
        }
        OnPlayerEventListener onPlayerEventListener = mListener;
        if (onPlayerEventListener != null) {
            onPlayerEventListener.onMusicFftCapture(model);
        }
    }

    @Override
    public void onRebind(Intent intent) {
        PermissionsBroadcastUtils.sendRequestPermissionBroadcast(this, Permissions.MUSIC_MODE);
        super.onRebind(intent);
    }

    @Override
    public void onScanResult(List<Music> list) {
        if (!list.isEmpty()) {
            mMusicList.addAll(list);
            updatePlayingPosition();
            Music music = mPlayingMusic;
            if (music == null) {
                music = list.get(mPlayingPosition);
            }
            mPlayingMusic = music;
            handler.sendEmptyMessageDelayed(MESSAGE_CHECK_MUSIC_PLAYING_INFO, 200L);
        }
        OnPlayerEventListener onPlayerEventListener = mListener;
        if (onPlayerEventListener != null) {
            onPlayerEventListener.onListMusic(list);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int i, int i2) {
        if (intent != null && intent.getAction() != null) {
            String action = intent.getAction();
            switch (action) {
                case "wl.action.music.ACTION_MEDIA_PREVIOUS":
                    prev();
                    break;
                case "wl.action.music.ACTION_MEDIA_NEXT":
                    next();
                    break;
                case "wl.action.music.ACTION_MEDIA_PLAY_PAUSE":
                    playPause();
                    break;
            }
        }
        if (!isForegroundStarted) {
            notificationManager = (NotificationManager) getSystemService("notification");
            int i3 = Build.VERSION.SDK_INT;
            if (i3 >= 26) {
                NotificationChannel notificationChannelA = new NotificationChannel("PlayService", getString(R.string.app_name), NotificationManager.IMPORTANCE_DEFAULT);
                notificationChannelA.enableLights(false);
                notificationChannelA.setBypassDnd(true);
                notificationChannelA.setShowBadge(false);
                notificationChannelA.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
                notificationChannelA.enableVibration(false);
                notificationChannelA.setSound(null, null);
                if (notificationManager != null) {
                    notificationManager.createNotificationChannel(notificationChannelA);
                }
            }
            initRemoteViews();
            getNotification("PlayService", remoteViews);
            startForeground(100, notification);
            isForegroundStarted = true;
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(Actions.MUSIC_SERVICE_NOTIFICATION_PREVIOUS);
            intentFilter.addAction(Actions.MUSIC_SERVICE_NOTIFICATION_NEXT);
            intentFilter.addAction(Actions.MUSIC_SERVICE_NOTIFICATION_PLAY_PAUSE);
            intentFilter.addAction(Actions.MUSIC_SERVICE_NOTIFICATION_CLOSE);
            MusicNotificationBroadcastReceiver musicNotificationBroadcastReceiver = new MusicNotificationBroadcastReceiver();
            this.musicNotificationBroadcastReceiver = musicNotificationBroadcastReceiver;
            if (i3 >= 33) {
                registerReceiver(musicNotificationBroadcastReceiver, intentFilter, ContextCompat.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(musicNotificationBroadcastReceiver, intentFilter);
            }
        }
        return super.onStartCommand(intent, 1, i2);
    }

    @Override
    public boolean onUnbind(Intent intent) {
        super.onUnbind(intent);
        return true;
    }

    public void play(Music music) {
        if (isPreparing() || mMusicList.isEmpty()) {
            return;
        }
        mPlayingMusic = music;
        try {
            if (isSilentPlay) {
                mSilentPlayer.reset();
                mSilentPlayer.setAudioStreamType(3);
                if (music.getType() == Music.Type.ASSET) {
                    AssetFileDescriptor assetFileDescriptor = getAssets().openFd(music.getPath());
                    mSilentPlayer.setDataSource(assetFileDescriptor.getFileDescriptor(), assetFileDescriptor.getStartOffset(), assetFileDescriptor.getLength());
                    assetFileDescriptor.close();
                } else {
                    mSilentPlayer.setDataSource(music.getPath());
                }
                mSilentPlayer.setLooping(true);
                mSilentPlayer.setVolume(0.0f, 0.0f);
                mSilentPlayer.prepare();
                mSilentPlayer.start();
            }
            destroyVisualizer();
            destroyMediaPlayer();
            MediaPlayer mediaPlayer = new MediaPlayer();
            mPlayer = mediaPlayer;
            mediaPlayer.setOnCompletionListener(this);
            mPlayer.reset();
            mPlayer.setAudioStreamType(3);
            if (music.getType() == Music.Type.ASSET) {
                AssetFileDescriptor assetFileDescriptor = getAssets().openFd(music.getPath());
                mPlayer.setDataSource(assetFileDescriptor.getFileDescriptor(), assetFileDescriptor.getStartOffset(), assetFileDescriptor.getLength());
                assetFileDescriptor.close();
            } else {
                mPlayer.setDataSource(music.getPath());
            }
            mPlayer.prepareAsync();
            isPreparing = true;
            mPlayer.setOnPreparedListener(mPreparedListener);
            OnPlayerEventListener onPlayerEventListener = mListener;
            if (onPlayerEventListener != null) {
                onPlayerEventListener.onChange(music);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        handler.sendEmptyMessageDelayed(MESSAGE_CHECK_MUSIC_PLAYING_INFO, 200L);
    }

    public void playPause() {
        if (isPreparing() || mMusicList.isEmpty()) {
            return;
        }
        if (isPlaying()) {
            pause();
        } else if (isPausing()) {
            resume();
        } else {
            play(getPlayingPosition());
        }
    }

    public void prev() {
        MusicScanUtils musicScanUtils = musicScanUtil;
        if ((musicScanUtils == null || !musicScanUtils.isRunning()) && !mMusicList.isEmpty()) {
            int i = AnonymousClass6.$SwitchMap$com$easylink$colorful$constants$PlayModeEnum[mode.ordinal()];
            if (i == 1) {
                int iNextInt = new Random().nextInt(mMusicList.size());
                mPlayingPosition = iNextInt;
                play(iNextInt);
            } else {
                int i2 = mPlayingPosition;
                if (i != 2) {
                    play(i2 - 1);
                } else {
                    play(i2);
                }
            }
        }
    }

    public void seekTo(int i) {
        if (isPlaying() || isPausing()) {
            mPlayer.seekTo(i);
            if (isSilentPlay) {
                mSilentPlayer.seekTo(i);
            }
            if (mListener != null) {
                mListener.onPublish(i);
            }
        }
    }

    public void setMode(PlayModeEnum playModeEnum) {
        mode = playModeEnum;
    }

    public void setOnPlayEventListener(OnPlayerEventListener onPlayerEventListener) {
        mListener = onPlayerEventListener;
    }

    public void startQuitTimer(long j) {
        stopQuitTimer();
        if (j > 0) {
            quitTimerRemain = j + 1000;
            mHandler.post(mQuitRunnable);
            return;
        }
        quitTimerRemain = 0L;
        if (mListener != null) {
            mListener.onTimer(0L);
        }
    }

    public void stop() {
        pause();
        stopQuitTimer();
        if (isSilentPlay) {
            mSilentPlayer.reset();
            mSilentPlayer.release();
            mSilentPlayer = null;
        }
        mPlayer.reset();
        mPlayer.release();
        mPlayer = null;
    }

    public void updateMusicList() {
        if (mMusicList.size() == 0 && musicScanUtil == null) {
            MusicScanUtils musicScanUtils = new MusicScanUtils(this, this);
            musicScanUtil = musicScanUtils;
            musicScanUtils.start();
            OnPlayerEventListener onPlayerEventListener = mListener;
            if (onPlayerEventListener != null) {
                onPlayerEventListener.onStartLoadingMusic();
            }
        }
    }

    public void updatePlayingPosition() {
        List<Music> list = mMusicList;
        int i = mPlayingPosition;
        if (i < 0) {
            i = 0;
        }
        long id = list.get(i).getId();
        int i2 = 0;
        for (int i3 = 0; i3 < mMusicList.size(); i3++) {
            if (mMusicList.get(i3).getId() == id) {
                i2 = i3;
                break;
            }
        }
        mPlayingPosition = i2;
    }

    public void play(int i) {
        if (isPreparing() || mMusicList.isEmpty()) {
            return;
        }
        List<Music> list = mMusicList;
        if (i < 0) {
            i = list.size() - 1;
        } else if (i >= list.size()) {
            i = 0;
        }
        mPlayingPosition = i;
        play(mMusicList.get(i));
        if (silentVisualizer != null) {
            silentVisualizer.setEnabled(true);
        }
        if (visualizer != null) {
            visualizer.setEnabled(true);
        }
    }

    @Override
    public void onWaveFormDataCapture(Visualizer visualizer, byte[] bArr, int i) {
    }
}
