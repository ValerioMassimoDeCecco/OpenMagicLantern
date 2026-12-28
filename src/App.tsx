import React from 'react';
import {
  Bluetooth,
  Clock,
  Mic,
  Music,
  Palette,
  Settings,
  Sparkles,
} from 'lucide-react';
import { getStrings } from './data/i18n';
import type {
  BiancoModeId,
  DeviceGroup,
  EffectItem,
  ExternalMicEqMode,
  LedDevice,
  PinSequenceIndex,
  SettingsState,
  ShellTabId,
  TimingSchedule,
} from './types';
import { applyThemeToDocument } from './theme/colorEngine';
import {
  buildBrightnessPacket,
  buildColorPacket,
  buildColorTemperaturePacket,
  buildExternalMicEqModePacket,
  buildExternalMicOnOffPacket,
  buildExternalMicSensitivityPacket,
  buildLightOnPacket,
  buildModePacket,
  buildMusicAmplitudePacket,
  buildPinSequencePacket,
  buildRgbwStatusPacket,
  buildScenePacket,
  buildSpeedPacket,
  buildSymphonyPointPacket,
  buildSystemTimePacket,
  buildTimingPacket,
  PIN_SEQUENCES,
} from './lib/bleProtocol';
import { bleService, ThrottledSender } from './lib/bleService';
import { applyBrightnessToHex, hexToRgb, randomVividHex } from './lib/colorMath';
import {
  loadDevices,
  loadGroups,
  loadLastBrightness,
  loadLastColor,
  loadSavedColors,
  loadSettings,
  loadTimerOff,
  loadTimerOn,
  saveDevices,
  saveGroups,
  saveLastBrightness,
  saveLastColor,
  saveSavedColors,
  saveSettings,
  saveTimerOff,
  saveTimerOn,
} from './lib/storage';
import { MlSwitch } from './components/Controls';
import { DispositiviSheet } from './components/DispositiviSheet';
import { ColoreScreen } from './screens/ColoreScreen';
import { EffettiScreen } from './screens/EffettiScreen';
import { MusicaScreen } from './screens/MusicaScreen';
import { MicrofonoScreen } from './screens/MicrofonoScreen';
import { TimerScreen } from './screens/TimerScreen';
import { ImpostazioniScreen } from './screens/ImpostazioniScreen';

export function App() {
  const [settings, setSettings] = React.useState<SettingsState>(() => loadSettings());
  const [colorHex, setColorHex] = React.useState<string>(() => loadLastColor());
  const [brightness, setBrightness] = React.useState<number>(() => loadLastBrightness());
  const [lightOn, setLightOn] = React.useState<boolean>(true);
  const [savedColors, setSavedColors] = React.useState<Array<string | null>>(() =>
    loadSavedColors()
  );

  const [speed, setSpeed] = React.useState<number>(50);
  const [selectedEffectKey, setSelectedEffectKey] = React.useState<string | null>(null);

  const [timerOn, setTimerOn] = React.useState<TimingSchedule>(() => loadTimerOn());
  const [timerOff, setTimerOff] = React.useState<TimingSchedule>(() => loadTimerOff());

  const [devices, setDevices] = React.useState<LedDevice[]>(() => loadDevices());
  const [groups, setGroups] = React.useState<DeviceGroup[]>(() => loadGroups());
  const [devicesOpen, setDevicesOpen] = React.useState(false);
  const [scanning, setScanning] = React.useState(false);
  const [scanError, setScanError] = React.useState<string | null>(null);

  const [activeTab, setActiveTab] = React.useState<ShellTabId>('colore');
  const [showSettings, setShowSettings] = React.useState(false);

  const strings = getStrings(settings.language);

  // Selected/connected device names drive the MELK-TX Timer tab visibility rule (ShellTabs.kt)
  const activeDevice = React.useMemo(() => {
    const connectedSelected = devices.find((d) => d.connected && d.selected);
    return connectedSelected ?? devices.find((d) => d.connected) ?? devices[0] ?? null;
  }, [devices]);

  const connectedDevices = React.useMemo(
    () => devices.filter((d) => d.connected),
    [devices]
  );

  const targetIds = React.useMemo(() => {
    const sel = devices.filter((d) => d.connected && d.selected).map((d) => d.id);
    if (sel.length > 0) return sel;
    return connectedDevices.map((d) => d.id);
  }, [devices, connectedDevices]);

  const targetIdsRef = React.useRef(targetIds);
  targetIdsRef.current = targetIds;

  const hasTimer = React.useMemo(
    () => !activeDevice || !activeDevice.name.includes('MELK-TX'),
    [activeDevice]
  );

  React.useEffect(() => {
    if (!hasTimer && activeTab === 'timer') {
      setActiveTab('colore');
    }
  }, [hasTimer, activeTab]);

  // Apply Material 3 dynamic theme whenever seed/mode/dark changes
  React.useEffect(() => {
    applyThemeToDocument(
      settings.themeMode,
      settings.darkMode,
      colorHex,
      settings.fixedSeedHex
    );
    document.documentElement.lang = settings.language;
  }, [settings.themeMode, settings.darkMode, settings.fixedSeedHex, settings.language, colorHex]);

  // React to system dark mode change when darkMode === SYSTEM
  React.useEffect(() => {
    if (settings.darkMode !== 'SYSTEM' || !window.matchMedia) return;
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const onChange = () =>
      applyThemeToDocument(
        settings.themeMode,
        settings.darkMode,
        colorHex,
        settings.fixedSeedHex
      );
    mq.addEventListener('change', onChange);
    return () => mq.removeEventListener('change', onChange);
  }, [settings.darkMode, settings.themeMode, settings.fixedSeedHex, colorHex]);

  // BLE disconnect listener
  React.useEffect(() => {
    bleService.setDisconnectHandler((deviceId) => {
      setDevices((prev) =>
        prev.map((d) =>
          d.id === deviceId ? { ...d, connected: false, connecting: false } : d
        )
      );
    });
  }, []);

  // Persist changes
  React.useEffect(() => saveSettings(settings), [settings]);
  React.useEffect(() => saveSavedColors(savedColors), [savedColors]);
  React.useEffect(() => saveDevices(devices), [devices]);
  React.useEffect(() => saveGroups(groups), [groups]);
  React.useEffect(() => saveTimerOn(timerOn), [timerOn]);
  React.useEffect(() => saveTimerOff(timerOff), [timerOff]);
  React.useEffect(() => saveLastColor(colorHex), [colorHex]);
  React.useEffect(() => saveLastBrightness(brightness), [brightness]);

  // Throttled BLE color & brightness senders (~20/s matching ColorSender.kt)
  const colorSenderRef = React.useRef<ThrottledSender<string> | null>(null);
  const brightnessSenderRef = React.useRef<ThrottledSender<number> | null>(null);

  if (!colorSenderRef.current) {
    colorSenderRef.current = new ThrottledSender<string>((hex) => {
      const { r, g, b } = hexToRgb(hex);
      bleService.sendPacket(targetIdsRef.current, buildColorPacket(r, g, b));
    }, 50);
  }
  if (!brightnessSenderRef.current) {
    brightnessSenderRef.current = new ThrottledSender<number>((val) => {
      bleService.sendPacket(targetIdsRef.current, buildBrightnessPacket(val));
    }, 50);
  }

  const handleUpdateSettings = (patch: Partial<SettingsState>) => {
    setSettings((prev) => ({ ...prev, ...patch }));
  };

  const handleLightToggle = (next: boolean) => {
    setLightOn(next);
    bleService.sendPacket(targetIdsRef.current, buildLightOnPacket(next));
  };

  const handleColorChange = React.useCallback((hex: string, commit = false) => {
    setColorHex(hex);
    setDevices((prev) =>
      prev.map((d) => (d.selected ? { ...d, color: hex } : d))
    );
    colorSenderRef.current?.request(hex);
    if (commit) colorSenderRef.current?.flush();
  }, []);

  const handleBrightnessChange = React.useCallback((val: number, commit = false) => {
    setBrightness(val);
    brightnessSenderRef.current?.request(val);
    if (commit) brightnessSenderRef.current?.flush();
  }, []);

  const handleSaveColor = (hex: string) => {
    setSavedColors((prev) => {
      const next = [...prev];
      const emptyIdx = next.findIndex((c) => c === null);
      if (emptyIdx !== -1) next[emptyIdx] = hex;
      else next.unshift(hex);
      return next.slice(0, 6);
    });
  };

  const handleDeleteSavedColor = (index: number) => {
    setSavedColors((prev) => {
      const next = [...prev];
      next[index] = null;
      return next;
    });
  };

  const handleCctChange = (warm: number, cold: number) => {
    bleService.sendPacket(
      targetIdsRef.current,
      buildColorTemperaturePacket(warm, cold)
    );
  };

  const handleRgbwStatusChange = (
    rgbOn: boolean,
    wOn: boolean,
    cctOn: boolean,
    mode: BiancoModeId
  ) => {
    bleService.sendPacket(
      targetIdsRef.current,
      buildRgbwStatusPacket(rgbOn, wOn, cctOn, mode)
    );
  };

  const handleLightModeChange = (mode: BiancoModeId) => {
    bleService.sendPacket(
      targetIdsRef.current,
      buildBrightnessPacket(brightness, mode)
    );
  };

  const handleSpeedChange = (val: number, commit = false) => {
    setSpeed(val);
    if (commit) {
      bleService.sendPacket(targetIdsRef.current, buildSpeedPacket(val));
    }
  };

  const handleSelectEffect = (categoryId: number, effect: EffectItem) => {
    setSelectedEffectKey(`${categoryId}-${effect.command}-${effect.id}`);
    const packet =
      categoryId === 8
        ? buildScenePacket(effect.command)
        : buildModePacket(effect.command);
    bleService.sendPacket(targetIdsRef.current, packet);
  };

  const handleMusicAmplitude = React.useCallback((pct: number, hex: string) => {
    const scaled = applyBrightnessToHex(hex, Math.max(15, pct));
    const { r, g, b } = hexToRgb(scaled);
    bleService.sendPacket(
      targetIdsRef.current,
      buildMusicAmplitudePacket(r, g, b)
    );
  }, []);

  const handlePhoneMicAmplitude = React.useCallback(
    (pct: number) => {
      const scaled = applyBrightnessToHex(colorHex, Math.max(10, pct));
      const { r, g, b } = hexToRgb(scaled);
      bleService.sendPacket(
        targetIdsRef.current,
        buildMusicAmplitudePacket(r, g, b)
      );
    },
    [colorHex]
  );

  const handleExternalMicToggle = (on: boolean) => {
    bleService.sendPacket(targetIdsRef.current, buildExternalMicOnOffPacket(on));
  };

  const handleExternalMicSensitivity = (val: number) => {
    bleService.sendPacket(
      targetIdsRef.current,
      buildExternalMicSensitivityPacket(val)
    );
  };

  const handleExternalMicEqMode = (eqMode: ExternalMicEqMode) => {
    bleService.sendPacket(
      targetIdsRef.current,
      buildExternalMicEqModePacket(eqMode)
    );
  };

  const handleUpdateTimerOn = (next: TimingSchedule) => {
    setTimerOn(next);
    bleService.sendPacket(
      targetIdsRef.current,
      buildTimingPacket(next.hour, next.minute, next.second, next.days, 1, next.enabled)
    );
  };

  const handleUpdateTimerOff = (next: TimingSchedule) => {
    setTimerOff(next);
    bleService.sendPacket(
      targetIdsRef.current,
      buildTimingPacket(next.hour, next.minute, next.second, next.days, 0, next.enabled)
    );
  };

  const handleSyncSystemTime = () => {
    bleService.sendPacket(targetIdsRef.current, buildSystemTimePacket(new Date()));
  };

  const handlePinSequenceSend = (index: PinSequenceIndex) => {
    const seq = PIN_SEQUENCES[index];
    bleService.sendPacket(
      targetIdsRef.current,
      buildPinSequencePacket(seq.r, seq.g, seq.b)
    );
  };

  const handlePixelsSend = (count: number) => {
    bleService.sendPacket(
      targetIdsRef.current,
      buildSymphonyPointPacket(count)
    );
  };

  // Shake-to-change-color mirroring YyyUtil.java
  const handleShakeTrigger = React.useCallback(() => {
    handleColorChange(randomVividHex(), true);
  }, [handleColorChange]);

  React.useEffect(() => {
    if (!settings.shakeEnabled) return;
    let lastShake = 0;
    const onMotion = (e: DeviceMotionEvent) => {
      const acc = e.accelerationIncludingGravity;
      if (!acc) return;
      const magnitude = Math.sqrt(
        (acc.x ?? 0) ** 2 + (acc.y ?? 0) ** 2 + (acc.z ?? 0) ** 2
      );
      const now = Date.now();
      if (magnitude > 22 && now - lastShake > 700) {
        lastShake = now;
        handleShakeTrigger();
      }
    };
    window.addEventListener('devicemotion', onMotion);
    return () => window.removeEventListener('devicemotion', onMotion);
  }, [settings.shakeEnabled, handleShakeTrigger]);

  // Device management
  const handleScanBle = async () => {
    setScanError(null);
    setScanning(true);
    try {
      const result = await bleService.scanAndConnect();
      setDevices((prev) => {
        const exists = prev.find((d) => d.id === result.id);
        if (exists) {
          return prev.map((d) =>
            d.id === result.id
              ? { ...d, name: result.name, connected: true, connecting: false, selected: true }
              : d
          );
        }
        return [
          {
            id: result.id,
            address: result.id,
            name: result.name,
            connected: true,
            connecting: false,
            selected: true,
            color: colorHex,
            groupId: 0,
            lastSeen: Date.now(),
          },
          ...prev,
        ];
      });
    } catch (err) {
      const msg = err instanceof Error ? err.message : '';
      if (msg === 'WEB_BLUETOOTH_UNSUPPORTED') {
        setScanError(strings.webBleUnsupportedHint);
      } else if (!msg.toLowerCase().includes('cancel')) {
        setScanError(msg || strings.noDevicesFound);
      }
    } finally {
      setScanning(false);
    }
  };

  const handleToggleDeviceSelect = (id: string) => {
    setDevices((prev) =>
      prev.map((d) => (d.id === id ? { ...d, selected: !d.selected } : d))
    );
  };

  const handleSelectAllDevices = (selected: boolean) => {
    setDevices((prev) => prev.map((d) => ({ ...d, selected })));
  };

  const handleConnectToggle = (id: string) => {
    const target = devices.find((d) => d.id === id);
    if (!target) return;
    if (target.connected) {
      bleService.disconnect(id);
      setDevices((prev) =>
        prev.map((d) => (d.id === id ? { ...d, connected: false } : d))
      );
    } else {
      void handleScanBle();
    }
  };

  const handleDeleteDevice = (id: string) => {
    bleService.disconnect(id);
    setDevices((prev) => prev.filter((d) => d.id !== id));
  };

  const handleAddGroup = (name: string) => {
    setGroups((prev) => {
      const maxId = prev.reduce((m, g) => Math.max(m, g.id), 1);
      return [...prev, { id: maxId + 1, name }];
    });
  };

  const handleRenameGroup = (groupId: number, name: string) => {
    setGroups((prev) => prev.map((g) => (g.id === groupId ? { ...g, name } : g)));
  };

  const handleDeleteGroup = (groupId: number) => {
    setGroups((prev) => prev.filter((g) => g.id !== groupId));
    setDevices((prev) =>
      prev.map((d) => (d.groupId === groupId ? { ...d, groupId: 0 } : d))
    );
  };

  const navItems: Array<{ id: ShellTabId; label: string; icon: React.ComponentType<{ className?: string }> }> = [
    { id: 'colore', label: strings.tabColor, icon: Palette },
    { id: 'effetti', label: strings.tabEffects, icon: Sparkles },
    { id: 'musica', label: strings.tabMusic, icon: Music },
    { id: 'microfono', label: strings.tabMic, icon: Mic },
    ...(hasTimer ? [{ id: 'timer' as ShellTabId, label: strings.tabTimer, icon: Clock }] : []),
  ];

  const deviceChipLabel =
    connectedDevices.length > 1
      ? strings.connectedCount(connectedDevices.length)
      : activeDevice
        ? `${activeDevice.name} · ${activeDevice.connected ? strings.connected : strings.disconnected}`
        : strings.noDevice;

  return (
    <div className="min-h-full flex flex-col md:flex-row bg-[var(--ml-background)] text-[var(--ml-on-surface)]">
      {/* Desktop Navigation Rail (Material 3) */}
      <aside className="hidden md:flex flex-col items-center w-[88px] lg:w-[220px] shrink-0 py-6 px-3 lg:px-4 border-r border-[var(--ml-outline-variant)]/40 bg-[var(--ml-surface-container-low)] sticky top-0 h-screen">
        <button
          type="button"
          onClick={() => {
            setShowSettings(false);
            setActiveTab('colore');
          }}
          className="w-full flex items-center justify-center lg:justify-start gap-3 px-2 lg:px-3 mb-8 cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] rounded-full"
        >
          <span
            className="w-8 h-8 rounded-full shrink-0 shadow-sm border border-black/10 transition-colors duration-300"
            style={{ backgroundColor: lightOn ? colorHex : '#3F4945' }}
            aria-hidden="true"
          />
          <span className="hidden lg:inline text-[18px] font-semibold tracking-tight whitespace-nowrap">
            {strings.appName}
          </span>
        </button>

        <nav className="flex-1 w-full space-y-1.5" aria-label={strings.appName}>
          {navItems.map((item) => {
            const Icon = item.icon;
            const selected = !showSettings && activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                aria-current={selected ? 'page' : undefined}
                onClick={() => {
                  setShowSettings(false);
                  setActiveTab(item.id);
                }}
                className={`w-full min-h-[48px] px-3 py-2.5 rounded-full flex items-center justify-center lg:justify-start gap-3.5 text-[14px] font-semibold transition-colors duration-150 cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] ${
                  selected
                    ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
                    : 'text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)] hover:text-[var(--ml-on-surface)]'
                }`}
              >
                <Icon className="w-5 h-5 shrink-0" aria-hidden="true" />
                <span className="hidden lg:inline whitespace-nowrap">{item.label}</span>
              </button>
            );
          })}
        </nav>

        <button
          type="button"
          onClick={() => setShowSettings((s) => !s)}
          aria-current={showSettings ? 'page' : undefined}
          className={`w-full min-h-[48px] px-3 py-2.5 rounded-full flex items-center justify-center lg:justify-start gap-3.5 text-[14px] font-semibold transition-colors duration-150 cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] ${
            showSettings
              ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
              : 'text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)] hover:text-[var(--ml-on-surface)]'
          }`}
        >
          <Settings className="w-5 h-5 shrink-0" aria-hidden="true" />
          <span className="hidden lg:inline whitespace-nowrap">{strings.settings}</span>
        </button>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 min-w-0 flex flex-col">
        {/* Top bar matching MainActivity.kt: Device chip, Light switch, Settings icon */}
        <header className="sticky top-0 z-30 h-[56px] md:h-[64px] px-4 md:px-6 lg:px-10 flex items-center justify-between gap-4 bg-[var(--ml-background)]/90 backdrop-blur-md border-b border-[var(--ml-outline-variant)]/30">
          <button
            type="button"
            onClick={() => setDevicesOpen(true)}
            className="inline-flex items-center gap-2 min-h-[40px] px-3.5 rounded-full bg-[var(--ml-surface-container)] hover:bg-[var(--ml-surface-container-high)] text-[14px] font-semibold text-[var(--ml-on-surface)] transition-colors max-w-[65%] sm:max-w-sm cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)]"
          >
            <Bluetooth className="w-4 h-4 shrink-0 text-[var(--ml-primary)]" aria-hidden="true" />
            <span className="truncate whitespace-nowrap">{deviceChipLabel}</span>
          </button>

          <div className="flex items-center gap-3 shrink-0">
            <MlSwitch
              checked={lightOn}
              onChange={handleLightToggle}
              label={strings.toggleLights}
            />
            <button
              type="button"
              onClick={() => setShowSettings((s) => !s)}
              aria-label={strings.settings}
              className={`md:hidden w-11 h-11 rounded-full flex items-center justify-center transition-colors cursor-pointer ${
                showSettings
                  ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
                  : 'text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)]'
              }`}
            >
              <Settings className="w-5 h-5" aria-hidden="true" />
            </button>
          </div>
        </header>

        <main className="flex-1 w-full max-w-6xl mx-auto px-4 md:px-6 lg:px-10 pt-5 pb-24 md:pb-10">
          {!showSettings && (
            <h1 className="text-[28px] leading-[34px] font-semibold text-[var(--ml-on-surface)] mb-5">
              {navItems.find((i) => i.id === activeTab)?.label ?? strings.appName}
            </h1>
          )}

          {showSettings ? (
            <ImpostazioniScreen
              strings={strings}
              settings={settings}
              onUpdateSettings={handleUpdateSettings}
              onPinSequenceSend={handlePinSequenceSend}
              onPixelsSend={handlePixelsSend}
              onShakeTest={handleShakeTrigger}
              onBackToApp={() => setShowSettings(false)}
            />
          ) : activeTab === 'colore' ? (
            <ColoreScreen
              strings={strings}
              colorHex={colorHex}
              brightness={brightness}
              lightOn={lightOn}
              savedColors={savedColors}
              onColorChange={handleColorChange}
              onBrightnessChange={handleBrightnessChange}
              onSaveColor={handleSaveColor}
              onDeleteSavedColor={handleDeleteSavedColor}
              onCctChange={handleCctChange}
              onRgbwStatusChange={handleRgbwStatusChange}
              onLightModeChange={handleLightModeChange}
            />
          ) : activeTab === 'effetti' ? (
            <EffettiScreen
              strings={strings}
              language={settings.language}
              speed={speed}
              selectedEffectKey={selectedEffectKey}
              onSpeedChange={handleSpeedChange}
              onSelectEffect={handleSelectEffect}
            />
          ) : activeTab === 'musica' ? (
            <MusicaScreen
              strings={strings}
              onMusicAmplitude={handleMusicAmplitude}
            />
          ) : activeTab === 'microfono' ? (
            <MicrofonoScreen
              strings={strings}
              onPhoneAmplitude={handlePhoneMicAmplitude}
              onExternalMicToggle={handleExternalMicToggle}
              onExternalMicSensitivity={handleExternalMicSensitivity}
              onExternalMicEqMode={handleExternalMicEqMode}
            />
          ) : (
            <TimerScreen
              strings={strings}
              timerOn={timerOn}
              timerOff={timerOff}
              onUpdateTimerOn={handleUpdateTimerOn}
              onUpdateTimerOff={handleUpdateTimerOff}
              onSyncSystemTime={handleSyncSystemTime}
            />
          )}
        </main>
      </div>

      {/* Mobile Bottom Navigation Bar (Material 3, compact height <= 15% viewport with top bar) */}
      <nav
        aria-label={strings.appName}
        className="md:hidden fixed bottom-0 inset-x-0 z-40 h-[64px] bg-[var(--ml-surface-container-low)]/95 backdrop-blur-md border-t border-[var(--ml-outline-variant)]/40 flex items-center justify-around px-1"
      >
        {navItems.map((item) => {
          const Icon = item.icon;
          const selected = !showSettings && activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              aria-current={selected ? 'page' : undefined}
              onClick={() => {
                setShowSettings(false);
                setActiveTab(item.id);
              }}
              className="flex-1 min-h-[48px] flex flex-col items-center justify-center gap-0.5 cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] rounded-2xl"
            >
              <span
                className={`w-12 h-7 rounded-full flex items-center justify-center transition-colors ${
                  selected
                    ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
                    : 'text-[var(--ml-on-surface-variant)]'
                }`}
              >
                <Icon className="w-[18px] h-[18px]" aria-hidden="true" />
              </span>
              <span
                className={`text-[11px] leading-tight truncate max-w-full ${
                  selected
                    ? 'font-semibold text-[var(--ml-on-surface)]'
                    : 'font-normal text-[var(--ml-on-surface-variant)]'
                }`}
              >
                {item.label}
              </span>
            </button>
          );
        })}
      </nav>

      {/* Devices bottom sheet */}
      <DispositiviSheet
        open={devicesOpen}
        onClose={() => setDevicesOpen(false)}
        strings={strings}
        devices={devices}
        groups={groups}
        scanning={scanning}
        scanError={scanError}
        onScan={() => void handleScanBle()}
        onToggleSelect={handleToggleDeviceSelect}
        onSelectAll={handleSelectAllDevices}
        onConnectToggle={handleConnectToggle}
        onDeleteDevice={handleDeleteDevice}
        onAddGroup={handleAddGroup}
        onRenameGroup={handleRenameGroup}
        onDeleteGroup={handleDeleteGroup}
      />
    </div>
  );
}
