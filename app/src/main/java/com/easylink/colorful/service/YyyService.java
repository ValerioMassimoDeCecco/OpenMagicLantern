package com.easylink.colorful.service;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;
import com.easylink.colorful.utils.VibratorHelper;

/* Copied verbatim from the decompiled APK (VibratorHelper already ported). */
public class YyyService extends Service {
    private static final String TAG = "YyyService";
    private OnShakeListener onShakeListener;
    private ShakeSensorListener shakeListener;

    public interface OnShakeListener {
        void onShake();
    }

    public class YyyBinder extends Binder {
        public YyyService getService() {
            return YyyService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new YyyBinder();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        ShakeSensorListener shakeSensorListener = new ShakeSensorListener(this);
        shakeListener = shakeSensorListener;
        shakeSensorListener.start();
    }

    @Override
    public void onDestroy() {
        if (shakeListener != null) {
            shakeListener.stop();
            shakeListener = null;
        }
        super.onDestroy();
    }

    public void setOnShakeListener(OnShakeListener listener) {
        this.onShakeListener = listener;
    }

    public class ShakeSensorListener implements SensorEventListener {
        private static final int SPEED_SHRESHOLD = 90;
        private static final int UPTATE_INTERVAL_TIME = 100;
        private long lastUpdateTime;
        private float lastX;
        private float lastY;
        private float lastZ;
        private Context mContext;
        private Sensor sensor;
        private SensorManager sensorManager;
        private int times = 0;
        private float total = 0.0f;

        public ShakeSensorListener(Context context) {
            this.mContext = context;
        }

        @Override
        public void onSensorChanged(SensorEvent sensorEvent) {
            long jCurrentTimeMillis = System.currentTimeMillis();
            long j = jCurrentTimeMillis - lastUpdateTime;
            if (j < 100) {
                return;
            }
            lastUpdateTime = jCurrentTimeMillis;
            float[] fArr = sensorEvent.values;
            float f = fArr[0];
            float f2 = fArr[1];
            float f3 = fArr[2];
            float f4 = f - lastX;
            float f5 = f2 - lastY;
            float f6 = f3 - lastZ;
            lastX = f;
            lastY = f2;
            lastZ = f3;
            double dSqrt = (Math.sqrt((f4 * f4) + (f5 * f5) + (f6 * f6)) / j) * 10000.0d;
            total = (float) (((double) total) + dSqrt);
            int i = times + 1;
            times = i;
            if (i >= 5) {
                Log.v(YyyService.TAG, "time=" + j + ", speed=" + dSqrt + ", avg=" + (total / 5.0f));
                if (total / 5.0f >= 1800.0f) {
                    VibratorHelper.Vibrate(mContext, 100L);
                    if (onShakeListener != null) {
                        onShakeListener.onShake();
                    }
                }
                total = 0.0f;
                times = 0;
            }
        }

        public void start() {
            SensorManager sensorManager = (SensorManager) mContext.getSystemService(Context.SENSOR_SERVICE);
            this.sensorManager = sensorManager;
            if (sensorManager != null) {
                this.sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            }
            Sensor sensor = this.sensor;
            if (sensor != null) {
                this.sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL);
            }
        }

        public void stop() {
            this.mContext = null;
            if (sensorManager != null) {
                sensorManager.unregisterListener(this);
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int i) {
        }
    }
}
