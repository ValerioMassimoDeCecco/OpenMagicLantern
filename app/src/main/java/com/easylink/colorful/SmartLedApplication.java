package com.easylink.colorful;

import android.app.Application;
import android.content.Context;
import com.easylink.colorful.database.DBDao;

/* Copied verbatim from the decompiled APK. */
public class SmartLedApplication extends Application {
    private static Context context;
    private static DBDao dbDao;

    public static Context getContextObject() {
        return context;
    }

    public static DBDao getDbDao() {
        return dbDao;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Context applicationContext = getApplicationContext();
        context = applicationContext;
        dbDao = DBDao.getInstance(applicationContext);
    }

    @Override
    public void onTerminate() {
        if (dbDao != null) {
            dbDao.clear();
            dbDao = null;
        }
        super.onTerminate();
    }
}
