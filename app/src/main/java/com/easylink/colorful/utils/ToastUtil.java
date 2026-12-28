package com.easylink.colorful.utils;

import android.content.Context;
import android.widget.Toast;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class ToastUtil {
    private static Toast toast;

    public static void showToast(Context context, String str) {
        Toast toast2 = toast;
        if (toast2 == null) {
            toast = Toast.makeText(context, str, 0);
        } else {
            toast2.setText(str);
        }
        toast.show();
    }

    public static void showToast(Context context, int i) {
        showToast(context, (String) context.getResources().getText(i));
    }
}
