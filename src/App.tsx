import React from 'react';
import {
  Clock,
  Mic,
  Music,
  Palette,
  Power,
  SlidersHorizontal,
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
import { MlSegmented } from './components/Controls';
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
  const [coloreSegment, setColoreSegment] = React.useState<0 | 1>(0);
  const [isDragging, setIsDragging] = React.useState(false);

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

  const isConnected = connectedDevices.length > 0;
  const ambientColor = lightOn ? colorHex : '#5E5D6B';

  const activeTitle = showSettings
    ? strings.settings
    : navItems.find((i) => i.id === activeTab)?.label ?? strings.appName;

  const connectedDeviceName =
    connectedDevices.length > 1
      ? strings.connectedCount(connectedDevices.length)
      : activeDevice?.name ?? strings.devices;

  return (
    <div
      className="ml-shell"
      data-power={lightOn ? 'on' : 'off'}
      data-dragging={isDragging ? 'true' : 'false'}
      data-connected={isConnected ? 'true' : 'false'}
      style={
        {
          '--c-raw': colorHex,
          '--c': ambientColor,
          '--a': 'color-mix(in oklab, var(--c) 42%, white)',
        } as React.CSSProperties
      }
    >
      {/* Room ambient glow layers (fade to 0% over 400ms when powered off) */}
      <div
        aria-hidden="true"
        className="ml-ambient-transition ml-ambient-top pointer-events-none fixed inset-0 z-0"
        style={{ opacity: lightOn ? 1 : 0 }}
      />
      <div
        aria-hidden="true"
        className="ml-ambient-transition ml-ambient-stage pointer-events-none fixed inset-0 z-0"
        style={{ opacity: lightOn ? 1 : 0 }}
      />
      <div
        aria-hidden="true"
        className="ml-ambient-transition ml-ambient-orb pointer-events-none fixed inset-0 z-0 hidden min-[700px]:block"
        style={{ opacity: lightOn ? 1 : 0 }}
      />
      <div
        aria-hidden="true"
        className="ml-ambient-transition ml-ambient-power pointer-events-none fixed inset-0 z-0"
        style={{ opacity: lightOn ? 1 : 0 }}
      />

      {/* Desktop Left Sidebar (112px) */}
      <aside className="ml-sidebar relative z-20 flex flex-col items-center py-6 px-3 sticky top-0 h-screen">
        {/* Glowing lightbulb orb logo */}
        <button
          type="button"
          onClick={() => {
            setShowSettings(false);
            setActiveTab('colore');
          }}
          aria-label={strings.appName}
          className="mb-9 w-12 h-12 rounded-full flex items-center justify-center cursor-pointer focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[var(--a)]"
        >
          <span
            aria-hidden="true"
            className="ml-ambient-transition ml-orb-logo block w-11 h-11 rounded-full"
          />
        </button>

        {/* Nav items: icon above text */}
        <nav className="flex-1 w-full flex flex-col items-center gap-2" aria-label={strings.appName}>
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
                className={`ml-color-transition w-[84px] min-h-[70px] px-1.5 py-2.5 rounded-[20px] flex flex-col items-center justify-center gap-1.5 text-[12px] font-medium cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--a)] ${
                  selected
                    ? 'text-[var(--ink)] border'
                    : 'text-[var(--mute)] border border-transparent hover:text-[var(--ink)] hover:bg-white/[0.04]'
                }`}
                style={
                  selected
                    ? {
                        backgroundColor: 'color-mix(in oklab, var(--c) 22%, transparent)',
                        borderColor: 'color-mix(in oklab, var(--a) 42%, transparent)',
                      }
                    : undefined
                }
              >
                <Icon className="w-[21px] h-[21px] shrink-0" aria-hidden="true" />
                <span className="leading-none whitespace-nowrap">{item.label}</span>
              </button>
            );
          })}
        </nav>

        {/* Settings pinned at bottom */}
        <button
          type="button"
          onClick={() => setShowSettings((s) => !s)}
          aria-current={showSettings ? 'page' : undefined}
          className={`ml-color-transition mt-4 w-[84px] min-h-[66px] px-1.5 py-2 rounded-[20px] flex flex-col items-center justify-center gap-1.5 text-[11px] font-medium cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--a)] ${
            showSettings
              ? 'text-[var(--ink)] border'
              : 'text-[var(--mute)] border border-transparent hover:text-[var(--ink)] hover:bg-white/[0.04]'
          }`}
          style={
            showSettings
              ? {
                  backgroundColor: 'color-mix(in oklab, var(--c) 22%, transparent)',
                  borderColor: 'color-mix(in oklab, var(--a) 42%, transparent)',
                }
              : undefined
          }
        >
          <SlidersHorizontal className="w-[20px] h-[20px] shrink-0" aria-hidden="true" />
          <span className="leading-none whitespace-nowrap">{strings.settings}</span>
        </button>
      </aside>

      {/* Right Workspace */}
      <div className="relative z-10 flex-1 min-w-0 flex flex-col">
        {/* 3px LED light strip along the top edge */}
        <div
          aria-hidden="true"
          className="ml-ambient-transition ml-led-strip fixed top-0 left-0 min-[700px]:left-[112px] right-0 h-[3px] z-30 pointer-events-none"
          style={{ opacity: lightOn ? 1 : 0 }}
        />

        {/* Header (124px on desktop, 2 rows under 700px) */}
        <header className="ml-header relative z-20 shrink-0">
          {/* Left cluster: Page title + Colore/Bianco selector on Colore tab */}
          <div className="flex items-center gap-6 sm:gap-8 min-w-0 max-[699px]:order-1">
            <h1
              className="font-bold tracking-[-0.03em] leading-none text-[var(--ink)] whitespace-nowrap"
              style={{ fontSize: 'clamp(28px, 2.5vw, 40px)' }}
            >
              {activeTitle}
            </h1>

            {!showSettings && activeTab === 'colore' && (
              <div className="hidden min-[700px]:block w-[240px] shrink-0">
                <MlSegmented
                  options={[strings.color, strings.white]}
                  selectedIndex={coloreSegment}
                  onSelect={(idx) => setColoreSegment(idx as 0 | 1)}
                />
              </div>
            )}
          </div>

          {/* Right cluster: Device connection status + Connect button (if disconnected) + Round power button */}
          <div className="flex items-center gap-4 sm:gap-5 shrink-0 max-[699px]:order-2 max-[699px]:ml-auto">
            {isConnected ? (
              <button
                type="button"
                onClick={() => setDevicesOpen(true)}
                className="flex items-center gap-3 px-3 py-2 rounded-full hover:bg-white/[0.05] transition-colors cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--a)] text-right"
              >
                <span
                  aria-hidden="true"
                  className="w-2.5 h-2.5 rounded-full bg-[#34D399] shadow-[0_0_12px_rgba(52,211,153,0.75)] shrink-0"
                />
                <span className="hidden sm:flex flex-col leading-tight">
                  <span className="text-[14px] font-semibold text-[var(--ink)] whitespace-nowrap">
                    {connectedDeviceName}
                  </span>
                  <span className="text-[12px] text-[var(--mute)] whitespace-nowrap mt-0.5">
                    {strings.connectedViaBle}
                  </span>
                </span>
              </button>
            ) : (
              <div className="flex items-center gap-3">
                <div className="hidden sm:flex items-center gap-2 text-[14px] text-[var(--mute)]">
                  <span
                    aria-hidden="true"
                    className="w-2.5 h-2.5 rounded-full bg-[#FBBF24] shrink-0"
                  />
                  <span className="whitespace-nowrap">{strings.notConnected}</span>
                </div>
                <button
                  type="button"
                  onClick={() => setDevicesOpen(true)}
                  className="inline-flex items-center gap-2 min-h-[40px] px-4 rounded-full bg-white/[0.08] border border-[var(--line)] hover:bg-white/[0.14] text-[13px] font-semibold text-[var(--ink)] whitespace-nowrap transition-colors cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--a)]"
                >
                  <span
                    aria-hidden="true"
                    className="sm:hidden w-2 h-2 rounded-full bg-[#FBBF24] shrink-0"
                  />
                  {strings.connect}
                </button>
              </div>
            )}

            {/* Round Power Button (replaces switch) */}
            <button
              type="button"
              role="switch"
              aria-checked={lightOn}
              aria-label={strings.toggleLights}
              onClick={() => handleLightToggle(!lightOn)}
              className={`ml-ambient-transition w-12 h-12 min-[700px]:w-[60px] min-[700px]:h-[60px] rounded-full flex items-center justify-center shrink-0 cursor-pointer focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[var(--a)] active:scale-95 ${
                lightOn
                  ? 'bg-[#F5F4FA] text-[#09090E] border border-transparent'
                  : 'bg-white/[0.05] text-[var(--mute)] border border-white/[0.18]'
              }`}
              style={{
                boxShadow: lightOn
                  ? '0 0 42px color-mix(in oklab, var(--c) 55%, transparent), 0 8px 24px rgba(0,0,0,0.45)'
                  : 'none',
              }}
            >
              <Power className="w-5 h-5 min-[700px]:w-6 min-[700px]:h-6" strokeWidth={2.2} aria-hidden="true" />
            </button>
          </div>

          {/* Mobile row 2: Colore / Bianco segmented pill under 700px */}
          {!showSettings && activeTab === 'colore' && (
            <div className="w-full min-[700px]:hidden order-3">
              <MlSegmented
                options={[strings.color, strings.white]}
                selectedIndex={coloreSegment}
                onSelect={(idx) => setColoreSegment(idx as 0 | 1)}
              />
            </div>
          )}
        </header>

        {/* Main Content (dimmed to 40% when disconnected, except Impostazioni) */}
        <main
          className={`flex-1 w-full px-4 sm:px-7 min-[1400px]:px-9 pb-24 min-[700px]:pb-8 transition-opacity duration-300 ${
            !isConnected && !showSettings ? 'opacity-40' : 'opacity-100'
          }`}
        >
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
              segment={coloreSegment}
              onSegmentChange={setColoreSegment}
              onDragStateChange={setIsDragging}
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

      {/* Mobile Bottom Navigation Bar (< 700px) */}
      <nav
        aria-label={strings.appName}
        className="ml-bottom-nav fixed bottom-0 inset-x-0 z-40 h-[68px] bg-[#0B0B11]/95 backdrop-blur-lg border-t border-[var(--line)] items-center justify-around px-1"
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
              className="flex-1 min-h-[50px] flex flex-col items-center justify-center gap-1 cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--a)] rounded-2xl"
            >
              <span
                className={`w-11 h-7 rounded-full flex items-center justify-center transition-colors ${
                  selected ? 'text-[var(--ink)] border' : 'text-[var(--mute)] border border-transparent'
                }`}
                style={
                  selected
                    ? {
                        backgroundColor: 'color-mix(in oklab, var(--c) 24%, transparent)',
                        borderColor: 'color-mix(in oklab, var(--a) 45%, transparent)',
                      }
                    : undefined
                }
              >
                <Icon className="w-[18px] h-[18px]" aria-hidden="true" />
              </span>
              <span
                className={`text-[10px] leading-none truncate max-w-full ${
                  selected ? 'font-semibold text-[var(--ink)]' : 'font-medium text-[var(--mute)]'
                }`}
              >
                {item.label}
              </span>
            </button>
          );
        })}
        <button
          type="button"
          aria-current={showSettings ? 'page' : undefined}
          onClick={() => setShowSettings((s) => !s)}
          className="flex-1 min-h-[50px] flex flex-col items-center justify-center gap-1 cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--a)] rounded-2xl"
        >
          <span
            className={`w-11 h-7 rounded-full flex items-center justify-center transition-colors ${
              showSettings ? 'text-[var(--ink)] border' : 'text-[var(--mute)] border border-transparent'
            }`}
            style={
              showSettings
                ? {
                    backgroundColor: 'color-mix(in oklab, var(--c) 24%, transparent)',
                    borderColor: 'color-mix(in oklab, var(--a) 45%, transparent)',
                  }
                : undefined
            }
          >
            <SlidersHorizontal className="w-[18px] h-[18px]" aria-hidden="true" />
          </span>
          <span
            className={`text-[10px] leading-none truncate max-w-full ${
              showSettings ? 'font-semibold text-[var(--ink)]' : 'font-medium text-[var(--mute)]'
            }`}
          >
            {strings.settings}
          </span>
        </button>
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
