const { app, BrowserWindow, dialog, session } = require('electron');
const path = require('node:path');

// Enable Web Bluetooth support on Windows Chromium
app.commandLine.appendSwitch('enable-web-bluetooth');

let mainWindow = null;

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1440,
    height: 920,
    minWidth: 420,
    minHeight: 680,
    backgroundColor: '#09090E',
    autoHideMenuBar: true,
    title: 'Magic Lantern',
    show: false,
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true,
      webSecurity: true,
    },
  });

  mainWindow.once('ready-to-show', () => {
    mainWindow?.show();
  });

  // Never open arbitrary popup windows from renderer
  mainWindow.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));

  // Handle Web Bluetooth device selection with a native picker dialog
  let bleCallback = null;
  let bleTimer = null;
  let bleDialogOpen = false;
  let lastDevices = [];

  const finishBleSelection = (deviceId) => {
    if (bleTimer) {
      clearTimeout(bleTimer);
      bleTimer = null;
    }
    const cb = bleCallback;
    bleCallback = null;
    bleDialogOpen = false;
    lastDevices = [];
    if (cb) {
      try {
        cb(deviceId || '');
      } catch {
        // Ignore if Chromium already closed the request
      }
    }
  };

  mainWindow.webContents.on('select-bluetooth-device', (event, deviceList, callback) => {
    event.preventDefault();
    bleCallback = callback;
    lastDevices = deviceList;

    if (bleDialogOpen || deviceList.length === 0 || bleTimer) {
      return;
    }

    bleTimer = setTimeout(async () => {
      bleTimer = null;
      if (!bleCallback || !mainWindow || mainWindow.isDestroyed()) return;
      const snapshot = [...lastDevices];
      if (snapshot.length === 0) {
        finishBleSelection('');
        return;
      }

      bleDialogOpen = true;
      const buttons = snapshot.map(
        (d, idx) => d.deviceName || `Dispositivo BLE ${idx + 1} (${d.deviceId.slice(0, 6)})`
      );
      buttons.push('Annulla');

      try {
        const result = await dialog.showMessageBox(mainWindow, {
          type: 'question',
          title: 'Seleziona dispositivo Bluetooth',
          message: 'Scegli la striscia LED a cui connetterti:',
          buttons,
          cancelId: buttons.length - 1,
          defaultId: 0,
        });
        if (result.response < snapshot.length) {
          finishBleSelection(snapshot[result.response].deviceId);
        } else {
          finishBleSelection('');
        }
      } catch {
        finishBleSelection('');
      }
    }, 1500);
  });

  mainWindow.on('closed', () => {
    finishBleSelection('');
    mainWindow = null;
  });

  const devUrl = process.env.ELECTRON_START_URL;
  if (devUrl) {
    void mainWindow.loadURL(devUrl);
  } else {
    void mainWindow.loadFile(path.join(__dirname, '..', 'dist', 'index.html'));
  }
}

app.whenReady().then(() => {
  const ses = session.defaultSession;

  ses.setPermissionRequestHandler((_webContents, permission, callback) => {
    if (permission === 'media' || permission === 'bluetooth') {
      callback(true);
      return;
    }
    callback(false);
  });

  ses.setPermissionCheckHandler((_webContents, permission) => {
    return permission === 'media' || permission === 'bluetooth';
  });

  ses.setDevicePermissionHandler((details) => {
    return details.deviceType === 'bluetooth';
  });

  createWindow();

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) {
      createWindow();
    }
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') {
    app.quit();
  }
});
