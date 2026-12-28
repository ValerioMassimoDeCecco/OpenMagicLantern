package com.easylink.colorful.utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.Log;
import com.easylink.colorful.SmartLedApplication;
import com.easylink.colorful.constants.Global;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class Utils {
    private static final Map<String, String> channelUrlMap;
    private static int colorIndex;
    public static int[] musicColors = {-65536, -16711936, -16776961, -256, -65281, -16711681, -1};

    static {
        HashMap map = new HashMap(16);
        channelUrlMap = map;
        map.put("smartled", Global.SMARTLED_PRIVACY_POLICY);
        map.put(Global.DUO_CO_STRIP_CHANNEL, Global.DUO_CO_STRIP_PRIVACY_POLICY);
        map.put(Global.DAOYI_CHANNEL, Global.DAOYI_PRIVACY_POLICY);
        map.put(Global.REVERE_CHANNEL, Global.JSBC_PRIVACY_POLICY);
        map.put(Global.PIXELS_PLAY_CHANNEL, Global.PIXELS_PLAY_PRIVACY_POLICY);
    }

    public static String bytes2hex(byte[] bArr) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (byte b : bArr) {
            String hexString = Integer.toHexString(b & 255);
            if (hexString.length() == 1) {
                hexString = "0".concat(hexString);
            }
            sb.append(hexString);
            sb.append(" ");
        }
        sb.delete(sb.length() - 1, sb.length());
        sb.append("]");
        return sb.toString();
    }

    public static String[] getArrays(int i) {
        return SmartLedApplication.getContextObject().getResources().getStringArray(i);
    }

    public static int getMusicSingleColor() {
        int i = colorIndex + 1;
        colorIndex = i;
        int[] iArr = musicColors;
        if (i >= iArr.length) {
            colorIndex = 0;
        }
        return iArr[colorIndex];
    }

    public static <T> Object getObjectByAddress(List<T> list, String str) {
        for (int i = 0; list != null && i < list.size(); i++) {
            T t = list.get(i);
            try {
                if (t.getClass().getDeclaredMethod("getAddress", null).invoke(t, null).equals(str)) {
                    return t;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static int getPhoneHeight() {
        return SmartLedApplication.getContextObject().getResources().getDisplayMetrics().heightPixels;
    }

    public static String getPrivacyPolicyUrl(String str) {
        String str2 = channelUrlMap.get(str);
        return str2 == null ? Global.COMMON_PRIVACY_POLICY : str2;
    }

    public static boolean isSmallPhone() {
        return SmartLedApplication.getContextObject().getResources().getDisplayMetrics().densityDpi < 320;
    }

    public static int newColor(int i, int i2) {
        float[] fArr = new float[3];
        Color.colorToHSV(i2, fArr);
        return Color.HSVToColor(new float[]{fArr[0], fArr[1], i});
    }

    public static Bitmap toRoundBitmap(Bitmap bitmap) {
        float f;
        float f2;
        float f3;
        float f4;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= height) {
            f4 = width / 2;
            f3 = width;
            f = 0.0f;
            f2 = f3;
        } else {
            f = (width - height) / 2;
            f2 = height;
            f3 = width - f;
            width = height;
            f4 = height / 2;
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(width, width, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Paint paint = new Paint();
        Rect rect = new Rect((int) f, 0, (int) f3, (int) f2);
        Rect rect2 = new Rect(0, 0, (int) f2, (int) f2);
        new RectF(rect2);
        paint.setAntiAlias(true);
        canvas.drawARGB(0, 0, 0, 0);
        paint.setColor(-12434878);
        canvas.drawCircle(f4, f4, f4, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(bitmap, rect, rect2, paint);
        return bitmapCreateBitmap;
    }

    public static Bitmap zoomBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        Log.i("TAG", "zoomBitmap---width:" + width + "---height:" + height);
        float scale = Math.min(maxWidth / (float) width, maxHeight / (float) height);
        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);
        try {
            return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
