export const FALLBACK_SEED_HEX = '#00FFCF';

export const BASE_COLORS = [
  '#FF0000',
  '#00FF00',
  '#0000FF',
  '#FFFF00',
  '#FF00FF',
  '#00FFFF',
  '#FFFFFF',
  '#00FFCF',
] as const;

export const FIXED_THEME_SWATCHES = [
  '#00FFCF',
  '#3B82F6',
  '#8B5CF6',
  '#EC4899',
  '#F97316',
  '#22C55E',
  '#EAB308',
  '#EF4444',
] as const;

export interface Rgb {
  r: number;
  g: number;
  b: number;
}

export interface Hsv {
  h: number; // 0..360
  s: number; // 0..1
  v: number; // 0..1
}

export function normalizeHex(input: string): string | null {
  const cleaned = input.trim().replace(/^#/, '').toUpperCase();
  if (/^[0-9A-F]{6}$/.test(cleaned)) return `#${cleaned}`;
  if (/^[0-9A-F]{8}$/.test(cleaned)) return `#${cleaned.slice(2)}`;
  if (/^[0-9A-F]{3}$/.test(cleaned)) {
    const [r, g, b] = cleaned.split('');
    return `#${r}${r}${g}${g}${b}${b}`;
  }
  return null;
}

export function hexToRgb(hex: string): Rgb {
  const normalized = normalizeHex(hex) ?? FALLBACK_SEED_HEX;
  const raw = normalized.slice(1);
  return {
    r: parseInt(raw.slice(0, 2), 16),
    g: parseInt(raw.slice(2, 4), 16),
    b: parseInt(raw.slice(4, 6), 16),
  };
}

export function rgbToHex(r: number, g: number, b: number): string {
  const clamp = (v: number) => Math.max(0, Math.min(255, Math.round(v)));
  return (
    '#' +
    [clamp(r), clamp(g), clamp(b)]
      .map((v) => v.toString(16).toUpperCase().padStart(2, '0'))
      .join('')
  );
}

export function rgbToHsv(r: number, g: number, b: number): Hsv {
  const rn = r / 255;
  const gn = g / 255;
  const bn = b / 255;
  const max = Math.max(rn, gn, bn);
  const min = Math.min(rn, gn, bn);
  const d = max - min;
  let h = 0;
  if (d !== 0) {
    if (max === rn) h = ((gn - bn) / d + (gn < bn ? 6 : 0)) * 60;
    else if (max === gn) h = ((bn - rn) / d + 2) * 60;
    else h = ((rn - gn) / d + 4) * 60;
  }
  const s = max === 0 ? 0 : d / max;
  return { h, s, v: max };
}

export function hsvToRgb(h: number, s: number, v: number): Rgb {
  const hh = ((h % 360) + 360) % 360;
  const c = v * s;
  const x = c * (1 - Math.abs(((hh / 60) % 2) - 1));
  const m = v - c;
  let rp = 0;
  let gp = 0;
  let bp = 0;
  if (hh < 60) [rp, gp, bp] = [c, x, 0];
  else if (hh < 120) [rp, gp, bp] = [x, c, 0];
  else if (hh < 180) [rp, gp, bp] = [0, c, x];
  else if (hh < 240) [rp, gp, bp] = [0, x, c];
  else if (hh < 300) [rp, gp, bp] = [x, 0, c];
  else [rp, gp, bp] = [c, 0, x];
  return {
    r: Math.round((rp + m) * 255),
    g: Math.round((gp + m) * 255),
    b: Math.round((bp + m) * 255),
  };
}

/** Matches Android ColorState.newColorCompose(brightness, argb) */
export function applyBrightnessToHex(hex: string, brightness: number): string {
  const { r, g, b } = hexToRgb(hex);
  const hsv = rgbToHsv(r, g, b);
  const scaled = Math.max(0, Math.min(1, brightness / 100));
  const out = hsvToRgb(hsv.h, hsv.s, hsv.v * scaled);
  return rgbToHex(out.r, out.g, out.b);
}

/** Converts warm/cold percentages (0..100) to approximate Kelvin display & RGB preview */
export function cctToPreviewHex(warm: number, cold: number): string {
  const w = Math.max(0, Math.min(100, warm)) / 100;
  const c = Math.max(0, Math.min(100, cold)) / 100;
  const r = Math.min(255, Math.round(255 * w + 215 * c));
  const g = Math.min(255, Math.round(180 * w + 235 * c));
  const b = Math.min(255, Math.round(107 * w + 255 * c));
  return rgbToHex(r, g, b);
}

export function cctToKelvin(warm: number, cold: number): number {
  const total = warm + cold;
  if (total <= 0) return 4000;
  const ratio = cold / total;
  return Math.round(2700 + ratio * 3800);
}

export function hexToInt(hex: string): number {
  const normalized = normalizeHex(hex) ?? FALLBACK_SEED_HEX;
  return parseInt(normalized.slice(1), 16) & 0xffffff;
}

export function intToHex(color: number): string {
  return `#${(color & 0xffffff).toString(16).toUpperCase().padStart(6, '0')}`;
}

export function randomVividHex(): string {
  const h = Math.floor(Math.random() * 360);
  const { r, g, b } = hsvToRgb(h, 0.92, 1);
  return rgbToHex(r, g, b);
}

export function hexToArgb(hex: string): number {
  const normalized = normalizeHex(hex) ?? FALLBACK_SEED_HEX;
  return (0xff000000 | parseInt(normalized.slice(1), 16)) >>> 0;
}

export function argbToHex(argb: number): string {
  return `#${(argb & 0xffffff).toString(16).toUpperCase().padStart(6, '0')}`;
}
