package com.easylink.colorful.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import androidx.core.content.ContextCompat;
import java.util.Locale;

/* Ported from the decompiled APK. XXPermissions/defpackage helpers replaced
 * with ContextCompat.checkSelfPermission and a plain permission-request flow
 * (the Activity requests permissions through ActivityCompat/registerForActivityResult
 * in MainActivity and reports back). Country list {"GB","UK","XI"}, GB bounds
 * lat 49.906–60.86 lon -8.649–1.768, listener callbacks preserved. */
public final class GloablLocationManager {
    private static final String TAG = "GloablLocationManager";

    @SuppressLint({"StaticFieldLeak"})
    private static volatile GloablLocationManager instance;
    private boolean areaIsGB;
    private Location currentLocation;
    private boolean locationIsGB = true;
    private final LocationListener locationListener;
    private final LocationManager locationManager;
    private final Context mContext;
    private LocationCompleteListener verifyComplete;
    public static final Companion Companion = new Companion();
    public static final int $stable = 8;
    private static final String[] countryList = {"GB", "UK", "XI"};

    public interface LocationCompleteListener {
        void locationComplete();
    }

    private GloablLocationManager(Context context) {
        this.mContext = context.getApplicationContext();
        Object systemService = this.mContext.getSystemService(Context.LOCATION_SERVICE);
        if (systemService == null) {
            this.locationManager = null;
        } else {
            this.locationManager = (LocationManager) systemService;
        }
        this.locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                currentLocation = location;
                StringBuilder sb = new StringBuilder("获取到了经纬度：");
                sb.append(currentLocation != null ? currentLocation.getLatitude() : null);
                sb.append(" - ");
                sb.append(currentLocation != null ? currentLocation.getLongitude() : null);
                Log.d(TAG, sb.toString());
                checkIfLocationIsInGB();
                stopLocationUpdates();
            }

            @Override
            public void onProviderDisabled(String provider) {
                Log.d(TAG, "onProviderDisabled");
            }

            @Override
            public void onProviderEnabled(String provider) {
                Log.d(TAG, "onProviderEnabled");
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
                Log.d(TAG, "onStatusChanged");
            }
        };
        checkCountryCode();
    }

    private final void checkCountryCode() {
        String country = Locale.getDefault().getCountry();
        String upperCase = country.toUpperCase(Locale.ROOT);
        Log.d(TAG, "当前国家Code：" + upperCase);
        areaIsGB = contains(countryList, upperCase);
        Log.d(TAG, "当前是否在英国1：" + areaIsGB);
    }

    private static boolean contains(String[] array, String value) {
        for (String item : array) {
            if (item.equals(value)) {
                return true;
            }
        }
        return false;
    }

    private final void checkIfLocationIsInGB() {
        Location location = currentLocation;
        if (location != null) {
            double lat = location.getLatitude();
            double lon = location.getLongitude();
            locationIsGB = lat >= 49.906d && lat <= 60.86d && lon >= -8.649d && lon <= 1.768d;
            Log.d(TAG, "当前是否在英国2：" + locationIsGB);
            LocationCompleteListener listener = verifyComplete;
            if (listener != null) {
                listener.locationComplete();
            }
        }
    }

    private final void stopLocationUpdates() {
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    public final LocationCompleteListener getVerifyComplete() {
        return verifyComplete;
    }

    public final boolean hasLocationPermission() {
        return locationManager != null
                && ContextCompat.checkSelfPermission(mContext, "android.permission.ACCESS_FINE_LOCATION") == PackageManager.PERMISSION_GRANTED;
    }

    public final boolean isOnGB() {
        return areaIsGB || locationIsGB;
    }

    /* Request ACCESS_FINE_LOCATION from the activity. The caller is responsible
     * for registering an ActivityResultLauncher and invoking
     * setVerifyComplete/startLocationUpdates on grant. */
    public final void requestLocationPermissions(Activity activity) {
        if (activity == null) {
            return;
        }
        activity.requestPermissions(
                new String[]{"android.permission.ACCESS_FINE_LOCATION"},
                1001);
    }

    public final void setVerifyComplete(LocationCompleteListener listener) {
        this.verifyComplete = listener;
    }

    @SuppressLint({"MissingPermission"})
    public final void startLocationUpdates() {
        if (locationManager == null || !hasLocationPermission()) {
            return;
        }
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0.0f, locationListener);
        }
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0.0f, locationListener);
        }
    }

    public static final class Companion {
        public final GloablLocationManager getInstance(Context context) {
            if (context == null) {
                return null;
            }
            GloablLocationManager existing = instance;
            if (existing != null) {
                return existing;
            }
            synchronized (this) {
                existing = instance;
                if (existing == null) {
                    existing = new GloablLocationManager(context);
                    instance = existing;
                }
            }
            return existing;
        }

        private Companion() {
        }
    }
}
