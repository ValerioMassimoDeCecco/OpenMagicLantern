package com.easylink.colorful.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.easylink.colorful.beans.ConnectDeviceBean;
import com.easylink.colorful.beans.ControlBean;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class DBDao {
    private static DatabaseHelper databaseHelper;
    private static DBDao dbDao;

    private DBDao(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    public static DBDao getInstance(Context context) {
        if (dbDao == null) {
            synchronized (DBDao.class) {
                try {
                    if (dbDao == null) {
                        dbDao = new DBDao(context);
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
        return dbDao;
    }

    public synchronized void ClearAllData() {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        writableDatabase.execSQL("delete from ControlDeviceInfo");
        writableDatabase.execSQL("update sqlite_sequence SET seq = 0 where name ='ControlDeviceInfo'");
        writableDatabase.close();
    }

    public synchronized void DeleteControlDeviceById(int i) {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        writableDatabase.delete(DatabaseHelper.TABLENAME, "id=?", new String[]{String.valueOf(i)});
        writableDatabase.close();
    }

    public synchronized List<ControlBean> GetAllControlDevices() {
        ArrayList arrayList;
        try {
            SQLiteDatabase readableDatabase = databaseHelper.getReadableDatabase();
            Cursor cursorQuery = readableDatabase.query(DatabaseHelper.TABLENAME, new String[]{"id", "name", "address", "groupName", "groupId", "bright1", "color", "pointX", "pointY", "modeIndex", "mode", "paletteMode", "flashMode", "flashSpeed", "bright2", "idWord"}, null, null, null, null, "idWord", null);
            arrayList = null;
            while (cursorQuery.moveToNext()) {
                if (arrayList == null) {
                    arrayList = new ArrayList();
                }
                ControlBean controlBean = new ControlBean();
                controlBean.setId(cursorQuery.getInt(cursorQuery.getColumnIndex("id")));
                controlBean.setGroupName(cursorQuery.getString(cursorQuery.getColumnIndex("groupName")));
                controlBean.setGroupId(cursorQuery.getInt(cursorQuery.getColumnIndex("groupId")));
                controlBean.setDeviceName(cursorQuery.getString(cursorQuery.getColumnIndex("name")));
                controlBean.setAddress(cursorQuery.getString(cursorQuery.getColumnIndex("address")));
                controlBean.setBright1(cursorQuery.getInt(cursorQuery.getColumnIndex("bright1")));
                controlBean.setColor(cursorQuery.getInt(cursorQuery.getColumnIndex("color")));
                controlBean.setColorPointX(cursorQuery.getInt(cursorQuery.getColumnIndex("pointX")));
                controlBean.setColorPointY(cursorQuery.getInt(cursorQuery.getColumnIndex("pointY")));
                controlBean.setModeIndex(cursorQuery.getInt(cursorQuery.getColumnIndex("modeIndex")));
                controlBean.setMode(cursorQuery.getInt(cursorQuery.getColumnIndex("mode")));
                controlBean.setPaletteMode(cursorQuery.getInt(cursorQuery.getColumnIndex("paletteMode")));
                controlBean.setFlashMode(cursorQuery.getInt(cursorQuery.getColumnIndex("flashMode")));
                controlBean.setFlashSpeed(cursorQuery.getInt(cursorQuery.getColumnIndex("flashSpeed")));
                controlBean.setFlashSpeed(cursorQuery.getInt(cursorQuery.getColumnIndex("bright2")));
                controlBean.setIdWord(cursorQuery.getInt(cursorQuery.getColumnIndex("idWord")));
                arrayList.add(controlBean);
            }
            cursorQuery.close();
            readableDatabase.close();
        } catch (Throwable th) {
            throw th;
        }
        return arrayList;
    }

    public synchronized ControlBean GetControlDeviceById(int i) {
        ControlBean controlBean;
        try {
            SQLiteDatabase readableDatabase = databaseHelper.getReadableDatabase();
            Cursor cursorQuery = readableDatabase.query(DatabaseHelper.TABLENAME, new String[]{"id", "name", "address", "groupName", "groupId", "bright1", "color", "pointX", "pointY", "modeIndex", "mode", "paletteMode", "flashMode", "flashSpeed", "bright2", "idWord"}, "id=?", new String[]{String.valueOf(i)}, null, null, null, null);
            if (cursorQuery.moveToNext()) {
                controlBean = new ControlBean();
                controlBean.setId(cursorQuery.getInt(cursorQuery.getColumnIndex("id")));
                controlBean.setGroupName(cursorQuery.getString(cursorQuery.getColumnIndex("groupName")));
                controlBean.setGroupId(cursorQuery.getInt(cursorQuery.getColumnIndex("groupId")));
                controlBean.setDeviceName(cursorQuery.getString(cursorQuery.getColumnIndex("name")));
                controlBean.setAddress(cursorQuery.getString(cursorQuery.getColumnIndex("address")));
                controlBean.setBright1(cursorQuery.getInt(cursorQuery.getColumnIndex("bright1")));
                controlBean.setColor(cursorQuery.getInt(cursorQuery.getColumnIndex("color")));
                controlBean.setColorPointX(cursorQuery.getInt(cursorQuery.getColumnIndex("pointX")));
                controlBean.setColorPointY(cursorQuery.getInt(cursorQuery.getColumnIndex("pointY")));
                controlBean.setModeIndex(cursorQuery.getInt(cursorQuery.getColumnIndex("modeIndex")));
                controlBean.setMode(cursorQuery.getInt(cursorQuery.getColumnIndex("mode")));
                controlBean.setPaletteMode(cursorQuery.getInt(cursorQuery.getColumnIndex("paletteMode")));
                controlBean.setFlashMode(cursorQuery.getInt(cursorQuery.getColumnIndex("flashMode")));
                controlBean.setFlashSpeed(cursorQuery.getInt(cursorQuery.getColumnIndex("flashSpeed")));
                controlBean.setFlashSpeed(cursorQuery.getInt(cursorQuery.getColumnIndex("bright2")));
                controlBean.setIdWord(cursorQuery.getInt(cursorQuery.getColumnIndex("idWord")));
            } else {
                controlBean = null;
            }
            cursorQuery.close();
            readableDatabase.close();
        } catch (Throwable th) {
            throw th;
        }
        return controlBean;
    }

    public synchronized int InsertControlDevice(ControlBean controlBean) {
        int iInsert;
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", controlBean.getDeviceName());
        contentValues.put("address", controlBean.getAddress());
        contentValues.put("groupName", controlBean.getGroupName());
        contentValues.put("groupId", Integer.valueOf(controlBean.getGroupId()));
        contentValues.put("bright1", Integer.valueOf(controlBean.getBright1()));
        contentValues.put("color", Integer.valueOf(controlBean.getColor()));
        contentValues.put("pointX", Integer.valueOf(controlBean.getColorPointX()));
        contentValues.put("pointY", Integer.valueOf(controlBean.getColorPointY()));
        contentValues.put("modeIndex", Integer.valueOf(controlBean.getModeIndex()));
        contentValues.put("mode", Integer.valueOf(controlBean.getMode()));
        contentValues.put("paletteMode", Integer.valueOf(controlBean.getPaletteMode()));
        contentValues.put("flashMode", Integer.valueOf(controlBean.getFlashMode()));
        contentValues.put("flashSpeed", Integer.valueOf(controlBean.getFlashSpeed()));
        contentValues.put("bright2", Integer.valueOf(controlBean.getBright2()));
        contentValues.put("idWord", Integer.valueOf(controlBean.getIdWord()));
        iInsert = (int) writableDatabase.insert(DatabaseHelper.TABLENAME, null, contentValues);
        writableDatabase.close();
        return iInsert;
    }

    public synchronized void UpdateControlDeviceById(ControlBean controlBean) {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", controlBean.getDeviceName());
        contentValues.put("address", controlBean.getAddress());
        contentValues.put("groupName", controlBean.getGroupName());
        contentValues.put("groupId", Integer.valueOf(controlBean.getGroupId()));
        contentValues.put("bright1", Integer.valueOf(controlBean.getBright1()));
        contentValues.put("color", Integer.valueOf(controlBean.getColor()));
        contentValues.put("pointX", Integer.valueOf(controlBean.getColorPointX()));
        contentValues.put("pointY", Integer.valueOf(controlBean.getColorPointY()));
        contentValues.put("modeIndex", Integer.valueOf(controlBean.getModeIndex()));
        contentValues.put("mode", Integer.valueOf(controlBean.getMode()));
        contentValues.put("paletteMode", Integer.valueOf(controlBean.getPaletteMode()));
        contentValues.put("flashMode", Integer.valueOf(controlBean.getFlashMode()));
        contentValues.put("flashSpeed", Integer.valueOf(controlBean.getFlashSpeed()));
        contentValues.put("bright2", Integer.valueOf(controlBean.getBright2()));
        contentValues.put("idWord", Integer.valueOf(controlBean.getIdWord()));
        writableDatabase.update(DatabaseHelper.TABLENAME, contentValues, "id=?", new String[]{String.valueOf(controlBean.getId())});
        writableDatabase.close();
    }

    public void clear() {
        databaseHelper.close();
        databaseHelper = null;
        dbDao = null;
    }

    public synchronized void insertConnectDevice(ConnectDeviceBean connectDeviceBean) {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("deviceName", connectDeviceBean.getDeviceName());
        contentValues.put("macAddress", connectDeviceBean.getMacAddress());
        contentValues.put("rssi", Integer.valueOf(connectDeviceBean.getRssi()));
        contentValues.put("advertisingData", connectDeviceBean.getAdvertisingData());
        contentValues.put("isAdvertising", Integer.valueOf(connectDeviceBean.getIsAdvertising() ? 1 : 0));
        contentValues.put("firmWareVersion", connectDeviceBean.getFirmWareVersion());
        contentValues.put("serviceContent", connectDeviceBean.getServiceContent());
        contentValues.put("platform", connectDeviceBean.getPlatform());
        contentValues.put("linkTimeStamp", Long.valueOf(connectDeviceBean.getLinkTimeStamp()));
        contentValues.put("appName", connectDeviceBean.getAppName());
        contentValues.put("uploadStatus", Integer.valueOf(connectDeviceBean.getUploadStatus()));
        contentValues.put("addTimeStamp", Long.valueOf(connectDeviceBean.getAddTimeStamp()));
        writableDatabase.insert(DatabaseHelper.CONNECTTABLENAME, null, contentValues);
        writableDatabase.close();
    }

    public synchronized List<ConnectDeviceBean> queryAllConnectDevice() {
        ArrayList arrayList;
        try {
            SQLiteDatabase readableDatabase = databaseHelper.getReadableDatabase();
            arrayList = new ArrayList();
            Cursor cursorQuery = readableDatabase.query(DatabaseHelper.CONNECTTABLENAME, new String[]{"id", "deviceName", "macAddress", "rssi", "advertisingData", "isAdvertising", "firmWareVersion", "serviceContent", "platform", "linkTimeStamp", "appName", "uploadStatus", "addTimeStamp"}, null, null, null, null, null);
            while (cursorQuery.moveToNext()) {
                ConnectDeviceBean connectDeviceBean = new ConnectDeviceBean();
                connectDeviceBean.setId(cursorQuery.getInt(cursorQuery.getColumnIndexOrThrow("id")));
                connectDeviceBean.setDeviceName(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("deviceName")));
                connectDeviceBean.setMacAddress(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("macAddress")));
                connectDeviceBean.setRssi(cursorQuery.getInt(cursorQuery.getColumnIndexOrThrow("rssi")));
                connectDeviceBean.setAdvertisingData(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("advertisingData")));
                boolean z = true;
                if (cursorQuery.getInt(cursorQuery.getColumnIndexOrThrow("isAdvertising")) != 1) {
                    z = false;
                }
                connectDeviceBean.setIsAdvertising(z);
                connectDeviceBean.setFirmWareVersion(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("firmWareVersion")));
                connectDeviceBean.setPlatform(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("platform")));
                connectDeviceBean.setLinkTimeStamp(cursorQuery.getLong(cursorQuery.getColumnIndexOrThrow("linkTimeStamp")));
                connectDeviceBean.setAppName(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("appName")));
                connectDeviceBean.setUploadStatus(cursorQuery.getInt(cursorQuery.getColumnIndexOrThrow("uploadStatus")));
                connectDeviceBean.setAddTimeStamp(cursorQuery.getInt(cursorQuery.getColumnIndexOrThrow("addTimeStamp")));
                connectDeviceBean.setServiceContent(cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("serviceContent")));
                arrayList.add(connectDeviceBean);
            }
            cursorQuery.close();
            readableDatabase.close();
        } catch (Throwable th) {
            throw th;
        }
        return arrayList;
    }

    public synchronized void updateConnectDeviceStatus(String str, int i) {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("uploadStatus", Integer.valueOf(i));
        writableDatabase.update(DatabaseHelper.CONNECTTABLENAME, contentValues, "macAddress = ?", new String[]{str});
        writableDatabase.close();
    }

    public synchronized void updateConnectDeviceVersion(String str, String str2) {
        SQLiteDatabase writableDatabase = databaseHelper.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("firmWareVersion", str2);
        writableDatabase.update(DatabaseHelper.CONNECTTABLENAME, contentValues, "macAddress = ?", new String[]{str});
        writableDatabase.close();
    }
}
