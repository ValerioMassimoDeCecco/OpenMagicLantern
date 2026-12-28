package com.easylink.colorful.beans;

import android.content.Context;
import android.content.SharedPreferences;
import com.easylink.colorful.constants.Global;
import java.util.Arrays;
import org.json.JSONArray;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class CurrentModeBean {
    private static final String CurrentModekey = "CurrentModekey";
    private static final String SCENE_OA10_CONNECTED = "scene_oa10_connected";
    private static int currentMode = 0;
    public static boolean isFirstDenyPermission = false;

    public static boolean getAutoConnect(Context context) {
        return context.getSharedPreferences(Global.SharedPreferencesKey, 0).getBoolean(Global.IS_AUTO_CONNECT, true);
    }

    public static boolean getBulletin(Context context) {
        return context.getSharedPreferences(Global.SharedPreferencesKey, 0).getBoolean(Global.FIST_BULLETIN, false);
    }

    public static int[] getCustomColors(Context context, int[] iArr) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Global.SharedPreferencesKey, 0);
        int[] iArrCopyOfRange = Arrays.copyOfRange(iArr, 0, iArr.length);
        try {
            JSONArray jSONArray = new JSONArray(sharedPreferences.getString(Global.CUSTOM_COLOR_LIST, "[]"));
            for (int i = 0; i < jSONArray.length(); i++) {
                iArrCopyOfRange[i] = jSONArray.getInt(i);
            }
            return iArrCopyOfRange;
        } catch (Exception e) {
            e.printStackTrace();
            return iArrCopyOfRange;
        }
    }

    public static double[] getCustomDegree(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Global.SharedPreferencesKey, 0);
        double[] dArr = new double[6];
        dArr[0] = 0.0d;
        dArr[1] = 0.0d;
        dArr[2] = 0.0d;
        dArr[3] = 0.0d;
        dArr[4] = 0.0d;
        dArr[5] = 6.28d;
        try {
            JSONArray jSONArray = new JSONArray(sharedPreferences.getString(Global.CUSTOM_DEGREE_LIST, "[]"));
            for (int i = 0; i < jSONArray.length(); i++) {
                dArr[i] = jSONArray.getInt(i);
            }
            return dArr;
        } catch (Exception e) {
            e.printStackTrace();
            return dArr;
        }
    }

    public static boolean getFirstBluethooth(Context context) {
        return context.getSharedPreferences(Global.SharedPreferencesKey, 0).getBoolean(Global.FIRST_BLUETHOOTH, true);
    }

    public static boolean getFirstEnter(Context context) {
        return context.getSharedPreferences(Global.SharedPreferencesKey, 0).getBoolean(Global.FIRST_ENTER, false);
    }

    public static int getSavedMode(Context context) {
        int i = context.getSharedPreferences(Global.SharedPreferencesKey, 0).getInt(CurrentModekey, currentMode);
        currentMode = i;
        return i;
    }

    public static int getSkin(Context context) {
        return context.getSharedPreferences(Global.SharedPreferencesKey, 0).getInt(Global.SKIN, 0);
    }

    public static boolean hasConnectedSceneOa10(Context context) {
        return context.getSharedPreferences(Global.SharedPreferencesKey, 0).getBoolean(SCENE_OA10_CONNECTED, false);
    }

    public static void saveAutoConnect(Context context, boolean z) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(Global.SharedPreferencesKey, 0).edit();
        editorEdit.putBoolean(Global.IS_AUTO_CONNECT, z);
        editorEdit.apply();
    }

    public static void saveBulletin(Context context, boolean z) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(Global.SharedPreferencesKey, 0).edit();
        editorEdit.putBoolean(Global.FIST_BULLETIN, z);
        editorEdit.apply();
    }

    public static void saveCurrentMode(Context context, int i) {
        if (currentMode != i) {
            SharedPreferences.Editor editorEdit = context.getSharedPreferences(Global.SharedPreferencesKey, 0).edit();
            editorEdit.putInt(CurrentModekey, i);
            editorEdit.apply();
            currentMode = i;
        }
    }

    public static void saveCustomColors(Context context, int[] iArr) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Global.SharedPreferencesKey, 0);
        JSONArray jSONArray = new JSONArray();
        for (int i : iArr) {
            jSONArray.put(i);
        }
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putString(Global.CUSTOM_COLOR_LIST, jSONArray.toString());
        editorEdit.apply();
    }

    public static void saveCustomDegree(Context context, double[] dArr) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Global.SharedPreferencesKey, 0);
        JSONArray jSONArray = new JSONArray();
        try {
            for (double d : dArr) {
                jSONArray.put(d);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putString(Global.CUSTOM_DEGREE_LIST, jSONArray.toString());
        editorEdit.apply();
    }

    public static void saveFirstBluethooth(Context context, boolean z) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(Global.SharedPreferencesKey, 0).edit();
        editorEdit.putBoolean(Global.FIRST_BLUETHOOTH, z);
        editorEdit.apply();
    }

    public static void saveFirstEnter(Context context, boolean z) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(Global.SharedPreferencesKey, 0).edit();
        editorEdit.putBoolean(Global.FIRST_ENTER, z);
        editorEdit.apply();
    }

    public static void saveSceneOa10Connected(Context context) {
        context.getSharedPreferences(Global.SharedPreferencesKey, 0).edit().putBoolean(SCENE_OA10_CONNECTED, true).apply();
    }

    public static void saveSkin(Context context, int i) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(Global.SharedPreferencesKey, 0).edit();
        editorEdit.putInt(Global.SKIN, i);
        editorEdit.apply();
    }
}
