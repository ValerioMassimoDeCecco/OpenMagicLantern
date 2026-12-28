package com.easylink.colorful.service;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.MediaRecorder;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.util.Log;
import androidx.core.content.ContextCompat;
import com.easylink.colorful.constants.Actions;
import com.easylink.colorful.constants.Extras;
import com.easylink.colorful.constants.Permissions;
import com.easylink.colorful.utils.PermissionsBroadcastUtils;
import java.io.IOException;
import java.util.Arrays;

/* Ported from the decompiled APK. defpackage.zl0 removed: the
 * ACTION_REQUEST_PERMISSION_RESULT receiver is registered through
 * PermissionsBroadcastUtils (LocalBroadcastManager) using literal flag 2
 * (RECEIVER_NOT_EXPORTED equivalent) on SDK >= 33 as in the original.
 * MediaRecorder source 1/output 0/encoder 1 (AMR_NB) /dev/null, max 600000 ms,
 * amplitude log10(maxAmplitude)*20, SPACE 200 ms preserved. */
public class RecorderService extends Service {
    public static final int MAX_LENGTH = 600000;
    private static final String TAG = "RecorderService";
    private long endTime;
    private MediaRecorder mMediaRecorder;
    private MicStatusListener micStatusListener;
    private long startTime;
    private String filePath = "/dev/null";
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
                PermissionsBroadcastUtils.sendPermissionsMessageResult(intent, RecorderService.this.handler);
            }
        }
    };
    private final Handler mHandler = new Handler();
    private final Runnable mUpdateMicStatusTimer = new Runnable() {
        @Override
        public void run() {
            updateMicStatus();
        }
    };
    private int BASE = 1;
    private int SPACE = 200;

    public interface MicStatusListener {
        void onUpdateAmplitude(double d);
    }

    public class RecorderServiceBinder extends Binder {
        public RecorderService getService() {
            return RecorderService.this;
        }
    }

    private void updateMicStatus() {
        MediaRecorder mediaRecorder = mMediaRecorder;
        if (mediaRecorder != null) {
            double maxAmplitude = ((double) mediaRecorder.getMaxAmplitude()) / ((double) BASE);
            double dLog10 = maxAmplitude > 1.0d ? Math.log10(maxAmplitude) * 20.0d : 0.0d;
            if (micStatusListener != null) {
                micStatusListener.onUpdateAmplitude(dLog10);
            }
            mHandler.postDelayed(mUpdateMicStatusTimer, SPACE);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new RecorderServiceBinder();
    }

    @Override
    public void onCreate() {
        IntentFilter filter = new IntentFilter(Actions.ACTION_REQUEST_PERMISSION_RESULT);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receiver, filter);
        }
        PermissionsBroadcastUtils.sendRequestPermissionBroadcast(this, Permissions.RECORDING_MODE);
        super.onCreate();
    }

    @Override
    public void onDestroy() {
        mHandler.removeCallbacks(mUpdateMicStatusTimer);
        stopRecord();
        unregisterReceiver(receiver);
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int i, int i2) {
        return super.onStartCommand(intent, 2, i2);
    }

    public void setMicStatusListener(MicStatusListener micStatusListener) {
        this.micStatusListener = micStatusListener;
    }

    public void startRecord() {
        if (mMediaRecorder == null) {
            mMediaRecorder = new MediaRecorder();
        }
        try {
            Log.i(TAG, "startRecord: set audio source");
            mMediaRecorder.setAudioSource(1);
            mMediaRecorder.setOutputFormat(0);
            mMediaRecorder.setAudioEncoder(1);
            Log.i(TAG, "startRecord: setoutput");
            mMediaRecorder.setOutputFile(filePath);
            mMediaRecorder.setMaxDuration(MAX_LENGTH);
            Log.i(TAG, "startRecord: prepare");
            mMediaRecorder.prepare();
            Log.i(TAG, "startRecord: start");
            mMediaRecorder.start();
            startTime = System.currentTimeMillis();
            updateMicStatus();
            Log.i(TAG, "startTime" + startTime);
        } catch (IOException e) {
            Log.i(TAG, "call startAmr2(File mRecAudioFile) failed!" + e.getMessage());
        } catch (IllegalStateException e2) {
            Log.i(TAG, "call startAmr1(File mRecAudioFile) failed!" + e2.getMessage());
        }
    }

    public long stopRecord() {
        if (mMediaRecorder == null) {
            return 0L;
        }
        endTime = System.currentTimeMillis();
        Log.i(TAG, "endTime" + endTime);
        try {
            try {
                mMediaRecorder.setOnErrorListener(null);
                mMediaRecorder.setOnInfoListener(null);
                mMediaRecorder.setPreviewDisplay(null);
                mMediaRecorder.reset();
            } catch (Exception e) {
                e.printStackTrace();
            }
            mMediaRecorder.release();
            mMediaRecorder = null;
            Log.i("ACTION_LENGTH", "Time" + (endTime - startTime));
            return endTime - startTime;
        } catch (Throwable th) {
            mMediaRecorder.release();
            mMediaRecorder = null;
            throw th;
        }
    }
}
