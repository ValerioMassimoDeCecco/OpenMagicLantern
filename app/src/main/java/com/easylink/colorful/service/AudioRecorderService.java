package com.easylink.colorful.service;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioRecord;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.util.Log;
import androidx.core.content.ContextCompat;
import com.easylink.colorful.constants.Actions;
import com.easylink.colorful.constants.Extras;
import com.easylink.colorful.constants.Permissions;
import com.easylink.colorful.utils.PermissionsBroadcastUtils;
import java.util.Arrays;

/* Ported from the decompiled APK. com.hjq.permissions.Permission / defpackage.ms /
 * defpackage.zl0 removed: RECORD_AUDIO check uses ContextCompat.checkSelfPermission,
 * and the permission-result receiver is registered through
 * PermissionsBroadcastUtils (LocalBroadcastManager). 8000 Hz mono PCM16
 * recording, amplitude log10, SPACE 100 ms, result 1 start / else stopSelf
 * semantics preserved exactly. */
public class AudioRecorderService extends Service {
    private static final String TAG = "AudioRecorderService";
    private boolean isGetVoiceRun;
    private AudioRecord mAudioRecord;
    private Object mLock;
    private Thread mThread;
    private MicStatusListener micStatusListener;
    static final int SAMPLE_RATE_IN_HZ = 8000;
    static final int BUFFER_SIZE = AudioRecord.getMinBufferSize(SAMPLE_RATE_IN_HZ, 1, 2);
    private final Handler handler = new Handler() {
        @Override
        public void handleMessage(Message message) {
            if (message.what == 101) {
                int i = message.arg1;
                if (i == 1) {
                    startRecord();
                } else {
                    stopSelf();
                }
            }
        }
    };
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals(Actions.ACTION_REQUEST_PERMISSION_RESULT)
                    && Arrays.equals(intent.getStringArrayExtra(Extras.PERMISSION_NAME), Permissions.RECORDING_MODE)) {
                PermissionsBroadcastUtils.sendPermissionsMessageResult(intent, AudioRecorderService.this.handler);
            }
        }
    };
    private int SPACE = 100;

    public interface MicStatusListener {
        void onUpdateAmplitude(double d);
    }

    public class RecorderServiceBinder extends Binder {
        public AudioRecorderService getService() {
            return AudioRecorderService.this;
        }
    }

    private void startRecord() {
        if (isGetVoiceRun) {
            Log.e(TAG, "还在录着呢");
            return;
        }
        mLock = new Object();
        if (ContextCompat.checkSelfPermission(this, "android.permission.RECORD_AUDIO") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mAudioRecord = new AudioRecord(1, SAMPLE_RATE_IN_HZ, 1, 2, BUFFER_SIZE);
        isGetVoiceRun = true;
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                AudioRecord audioRecord;
                AudioRecorderService audioRecorderService;
                mAudioRecord.startRecording();
                int i = BUFFER_SIZE;
                short[] sArr = new short[i];
                while (true) {
                    try {
                        boolean z = isGetVoiceRun;
                        audioRecorderService = AudioRecorderService.this;
                        if (!z) {
                            break;
                        }
                        int i2 = mAudioRecord.read(sArr, 0, BUFFER_SIZE);
                        long j = 0;
                        for (int i3 = 0; i3 < i; i3++) {
                            short s = sArr[i3];
                            j += (long) (s * s);
                        }
                        double dLog10 = Math.log10(j / ((double) i2)) * 10.0d;
                        if (micStatusListener != null) {
                            micStatusListener.onUpdateAmplitude(dLog10);
                        }
                        synchronized (mLock) {
                            mLock.wait(SPACE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        audioRecord = mAudioRecord;
                    } catch (Throwable th) {
                        if (mAudioRecord != null) {
                            mAudioRecord.stop();
                            mAudioRecord.release();
                            mAudioRecord = null;
                        }
                        throw th;
                    }
                }
                if (mAudioRecord != null) {
                    mAudioRecord.stop();
                    mAudioRecord.release();
                    mAudioRecord = null;
                }
            }
        });
        mThread = thread;
        thread.start();
    }

    private void stopRecord() {
        isGetVoiceRun = false;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new RecorderServiceBinder();
    }

    @Override
    public void onCreate() {
        PermissionsBroadcastUtils.registerLocalReceiver(this, receiver, new IntentFilter(Actions.ACTION_REQUEST_PERMISSION_RESULT));
        PermissionsBroadcastUtils.sendRequestPermissionBroadcast(this, Permissions.RECORDING_MODE);
        super.onCreate();
    }

    @Override
    public void onDestroy() {
        stopRecord();
        if (receiver != null) {
            PermissionsBroadcastUtils.unregisterLocalReceiver(this, receiver);
        }
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int i, int i2) {
        return super.onStartCommand(intent, 2, i2);
    }

    public void setMicStatusListener(MicStatusListener micStatusListener) {
        this.micStatusListener = micStatusListener;
    }
}
