package com.easylink.colorful.utils;

import android.app.Activity;
import android.content.Context;
import android.util.DisplayMetrics;
import android.util.Log;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class RotationUtil {
    private static final String TAG = "DeviceUtils";

    public static void applyScreenOrientationPolicy(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (isTabletDevice(activity)) {
            activity.setRequestedOrientation(4);
            Log.d(TAG, "平板设备：启用屏幕旋转");
        } else {
            activity.setRequestedOrientation(1);
            Log.d(TAG, "手机设备：锁定竖屏");
        }
    }

    public static boolean isTablet(Context context) {
        return (context.getResources().getConfiguration().screenLayout & 15) >= 3;
    }

    public static boolean isTabletBySize(Context context) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        float f = displayMetrics.widthPixels / displayMetrics.xdpi;
        float f2 = displayMetrics.heightPixels / displayMetrics.ydpi;
        return Math.sqrt((double) ((f * f) + (f2 * f2))) >= 7.0d;
    }

    public static boolean isTabletDevice(Context context) {
        return isTablet(context) || isTabletBySize(context);
    }
}
