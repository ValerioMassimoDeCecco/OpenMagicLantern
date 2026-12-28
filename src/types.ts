export type AppLanguage = 'it' | 'en';

export type AppThemeMode = 'LIGHTS' | 'PHONE' | 'FIXED';

export type AppDarkMode = 'SYSTEM' | 'LIGHT' | 'DARK';

export type ShellTabId = 'colore' | 'effetti' | 'musica' | 'microfono' | 'timer';

export type LightMode = 0 | 1 | 2 | 3; // 0=RGB/ALL, 1=RGB, 2=W, 3=CT

export type BiancoModeId = 0 | 1 | 2 | 3; // 0=RGB, 1=CT, 2=W, 3=RGBW

export type RepeatMode = 'sequential' | 'loop' | 'shuffle';

export type ExternalMicEqMode =
  | 0 // ENERGIC
  | 1 // RHYTHM
  | 2 // SPECTRUM
  | 3 // ROLLING
  | 4 // ENERGIC_TWO
  | 5 // RHYTHM_TWO
  | 6 // SPECTRUM_TWO
  | 7; // ROLLING_TWO

export type PinSequenceIndex = 0 | 1 | 2 | 3 | 4 | 5;

export interface LedDevice {
  id: string;
  address: string;
  name: string;
  connected: boolean;
  connecting?: boolean;
  selected: boolean;
  color: string; // hex #RRGGBB
  groupId: number;
  lastSeen?: number;
}

export interface DeviceGroup {
  id: number;
  name: string;
  isSystem?: boolean; // 0=Nearby, 1=Recent
}

export interface TimingSchedule {
  enabled: boolean;
  hour: number;
  minute: number;
  second: number;
  days: boolean[]; // length 7, Mon..Sun
}

export interface AudioTrack {
  id: string;
  title: string;
  artist: string;
  url: string;
  duration?: number;
  source: 'bundled' | 'local';
}

export interface EffectItem {
  id: number; // 1-based index inside category
  command: number; // exact BLE command byte
  nameIt: string;
  nameEn: string;
  previewGradient: string;
  animation: 'shift' | 'reverse' | 'strobe';
}

export interface EffectCategory {
  id: number;
  key: string;
  labelIt: string;
  labelEn: string;
  effects: EffectItem[];
}

export interface SettingsState {
  language: AppLanguage;
  themeMode: AppThemeMode;
  darkMode: AppDarkMode;
  fixedSeedHex: string;
  autoConnect: boolean;
  shakeEnabled: boolean;
  pinSequenceIndex: PinSequenceIndex;
  totalPixels: number;
}
