import type {
  DeviceGroup,
  LedDevice,
  SettingsState,
  TimingSchedule,
} from '../types';

const KEYS = {
  settings: 'ml_settings_v1',
  savedColors: 'ml_saved_colors_v1',
  devices: 'ml_devices_v1',
  groups: 'ml_groups_v1',
  timerOn: 'ml_timer_on_v1',
  timerOff: 'ml_timer_off_v1',
  lastColor: 'ml_last_color_v1',
  lastBrightness: 'ml_last_brightness_v1',
};

export function loadJson<T>(key: string, fallback: T): T {
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

export function saveJson<T>(key: string, value: T) {
  try {
    window.localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // ignore storage quota errors
  }
}

export function detectDefaultLanguage(): 'it' | 'en' {
  if (typeof navigator === 'undefined') return 'it';
  return navigator.language.toLowerCase().startsWith('en') ? 'en' : 'it';
}

export const defaultSettings: SettingsState = {
  language: 'it',
  themeMode: 'LIGHTS',
  darkMode: 'DARK',
  fixedSeedHex: '#00FFCF',
  autoConnect: true,
  shakeEnabled: false,
  pinSequenceIndex: 0,
  totalPixels: 60,
};

export const defaultTimerOn: TimingSchedule = {
  enabled: false,
  hour: 8,
  minute: 0,
  second: 0,
  days: [true, true, true, true, true, false, false],
};

export const defaultTimerOff: TimingSchedule = {
  enabled: false,
  hour: 23,
  minute: 0,
  second: 0,
  days: [true, true, true, true, true, true, true],
};

export function loadSettings(): SettingsState {
  const saved = loadJson<Partial<SettingsState>>(KEYS.settings, {});
  return { ...defaultSettings, ...saved };
}

export function saveSettings(settings: SettingsState) {
  saveJson(KEYS.settings, settings);
}

export function loadSavedColors(): Array<string | null> {
  return loadJson<Array<string | null>>(KEYS.savedColors, [
    '#00FFCF',
    '#FF5E5B',
    '#FFBE0B',
    '#3A86FF',
    null,
    null,
  ]);
}

export function saveSavedColors(colors: Array<string | null>) {
  saveJson(KEYS.savedColors, colors);
}

export function loadDevices(): LedDevice[] {
  const raw = loadJson<LedDevice[]>(KEYS.devices, []);
  return raw.map((d) => ({ ...d, connected: false, connecting: false }));
}

export function saveDevices(devices: LedDevice[]) {
  saveJson(
    KEYS.devices,
    devices.map((d) => ({ ...d, connected: false, connecting: false }))
  );
}

export function loadGroups(): DeviceGroup[] {
  return loadJson<DeviceGroup[]>(KEYS.groups, [
    { id: 0, name: 'I miei dispositivi', isSystem: true },
    { id: 1, name: 'Dispositivi recenti', isSystem: true },
  ]);
}

export function saveGroups(groups: DeviceGroup[]) {
  saveJson(KEYS.groups, groups);
}

export function loadTimerOn(): TimingSchedule {
  return { ...defaultTimerOn, ...loadJson<Partial<TimingSchedule>>(KEYS.timerOn, {}) };
}

export function saveTimerOn(t: TimingSchedule) {
  saveJson(KEYS.timerOn, t);
}

export function loadTimerOff(): TimingSchedule {
  return { ...defaultTimerOff, ...loadJson<Partial<TimingSchedule>>(KEYS.timerOff, {}) };
}

export function saveTimerOff(t: TimingSchedule) {
  saveJson(KEYS.timerOff, t);
}

export function loadLastColor(): string {
  return loadJson<string>(KEYS.lastColor, '#00FFCF');
}

export function saveLastColor(hex: string) {
  saveJson(KEYS.lastColor, hex);
}

export function loadLastBrightness(): number {
  return loadJson<number>(KEYS.lastBrightness, 100);
}

export function saveLastBrightness(val: number) {
  saveJson(KEYS.lastBrightness, val);
}
