package com.easylink.colorful.callback;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public interface BluetoothConnectionPendingCallback {
    int getPendingDeviceCount();

    void onConnectionPending(boolean z);
}
