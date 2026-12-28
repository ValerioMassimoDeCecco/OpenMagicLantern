package com.easylink.colorful.utils;

import android.os.Build;
import com.easylink.colorful.SmartLedApplication;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class LanguageUtil {
    public static int CN_MODE = 2;
    public static int EN_MODE = 1;
    public static int JP_MODE = 3;

    public static int getMode() {
        int i = EN_MODE;
        String language = Build.VERSION.SDK_INT >= 24 ? SmartLedApplication.getContextObject().getResources().getConfiguration().getLocales().get(0).getLanguage() : SmartLedApplication.getContextObject().getResources().getConfiguration().locale.getLanguage();
        if (language.toLowerCase().startsWith("zh")) {
            return CN_MODE;
        }
        return language.toLowerCase().startsWith("ja") ? JP_MODE : i;
    }

    public static boolean isChnMode() {
        return (Build.VERSION.SDK_INT >= 24 ? SmartLedApplication.getContextObject().getResources().getConfiguration().getLocales().get(0).getLanguage() : SmartLedApplication.getContextObject().getResources().getConfiguration().locale.getLanguage()).toLowerCase().startsWith("zh");
    }
}
