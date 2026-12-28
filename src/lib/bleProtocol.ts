/**
 * Exact ELK / MELK BLE GATT UUIDs and 9-byte packet builders
 * ported directly from BluetoothLEService.java.
 */
export const BLE_SERVICE_UUID = '0000fff0-0000-1000-8000-00805f9b34fb';
export const BLE_CHARACTERISTIC_UUID = '0000fff3-0000-1000-8000-00805f9b34fb';

export const PIN_SEQUENCES: Array<{ label: string; r: number; g: number; b: number; code: string }> = [
  { label: 'R G B', r: 0, g: 1, b: 2, code: '012' },
  { label: 'R B G', r: 0, g: 2, b: 1, code: '021' },
  { label: 'G R B', r: 1, g: 0, b: 2, code: '102' },
  { label: 'G B R', r: 1, g: 2, b: 0, code: '120' },
  { label: 'B R G', r: 2, g: 0, b: 1, code: '201' },
  { label: 'B G R', r: 2, g: 1, b: 0, code: '210' },
];

export function buildLightOnPacket(on: boolean): Uint8Array {
  const b = on ? 1 : 0;
  return new Uint8Array([0x7e, 0x04, 0x04, b, 0x00, b, 0xff, 0x00, 0xef]);
}

export function buildColorPacket(r: number, g: number, b: number): Uint8Array {
  return new Uint8Array([
    0x7e,
    0x07,
    0x05,
    0x03,
    r & 0xff,
    g & 0xff,
    b & 0xff,
    0x10,
    0xef,
  ]);
}

export function buildMusicAmplitudePacket(r: number, g: number, b: number): Uint8Array {
  return new Uint8Array([
    0x7e,
    0x07,
    0x05,
    0x03,
    r & 0xff,
    g & 0xff,
    b & 0xff,
    0x20,
    0xef,
  ]);
}

export function buildBrightnessPacket(brightness: number, lightMode = 0xff): Uint8Array {
  const pct = Math.max(0, Math.min(100, Math.round(brightness)));
  return new Uint8Array([0x7e, 0x04, 0x01, pct, lightMode & 0xff, 0xff, 0xff, 0x00, 0xef]);
}

export function buildColorTemperaturePacket(warm: number, cold: number): Uint8Array {
  const w = Math.max(0, Math.min(100, Math.round(warm)));
  const c = Math.max(0, Math.min(100, Math.round(cold)));
  return new Uint8Array([0x7e, 0x06, 0x05, 0x02, w, c, 0xff, 0x08, 0xef]);
}

export function buildSingleColorPacket(colorIndex: number): Uint8Array {
  return new Uint8Array([0x7e, 0x05, 0x05, 0x01, colorIndex & 0xff, 0xff, 0xff, 0x08, 0xef]);
}

export function buildRgbwStatusPacket(
  rgbOn: boolean,
  wOn: boolean,
  cctOn: boolean,
  lightMode: number
): Uint8Array {
  let mask = rgbOn ? 0xe0 : 0;
  if (wOn) mask |= 0x10;
  let active = 0;
  if (lightMode === 0 || lightMode === 1) active = rgbOn ? 1 : 0;
  else if (lightMode === 2) active = wOn ? 1 : 0;
  else if (lightMode === 3) active = cctOn ? 1 : 0;
  return new Uint8Array([0x7e, 0x04, 0x04, mask, lightMode & 0xff, active, 0xff, 0x00, 0xef]);
}

export function buildModePacket(modeCommand: number): Uint8Array {
  return new Uint8Array([0x7e, 0x05, 0x03, modeCommand & 0xff, 0x06, 0xff, 0xff, 0x00, 0xef]);
}

export function buildScenePacket(sceneCommand: number): Uint8Array {
  return new Uint8Array([0x7e, 0x05, 0x31, sceneCommand & 0xff, 0x07, 0xff, 0xff, 0x01, 0xef]);
}

export function buildSpeedPacket(speed: number): Uint8Array {
  const s = Math.max(0, Math.min(100, Math.round(speed)));
  return new Uint8Array([0x7e, 0x04, 0x02, s, 0xff, 0xff, 0xff, 0x00, 0xef]);
}

export function buildPinSequencePacket(r: number, g: number, b: number): Uint8Array {
  return new Uint8Array([0x7e, 0x06, 0x81, r & 0xff, g & 0xff, b & 0xff, 0xff, 0x00, 0xef]);
}

export function buildSymphonyPointPacket(points: number): Uint8Array {
  const clamped = Math.max(1, Math.min(1024, Math.round(points)));
  return new Uint8Array([
    0x7e,
    0x07,
    0x21,
    clamped & 0xff,
    (clamped >> 8) & 0xff,
    0x00,
    0xff,
    0x00,
    0xef,
  ]);
}

export function buildExternalMicOnOffPacket(on: boolean): Uint8Array {
  return new Uint8Array([0x7e, 0x04, 0x07, on ? 1 : 0, 0xff, 0xff, 0xff, 0x00, 0xef]);
}

export function buildExternalMicSensitivityPacket(sensitivity: number): Uint8Array {
  const s = Math.max(0, Math.min(100, Math.round(sensitivity)));
  return new Uint8Array([0x7e, 0x04, 0x06, s, 0xff, 0xff, 0xff, 0x00, 0xef]);
}

export function buildExternalMicEqModePacket(eqMode: number): Uint8Array {
  return new Uint8Array([
    0x7e,
    0x07,
    0x03,
    (eqMode + 128) & 0xff,
    0x04,
    0xff,
    0xff,
    0x00,
    0xef,
  ]);
}

export function buildSystemTimePacket(date = new Date()): Uint8Array {
  const weekday = date.getDay() === 0 ? 7 : date.getDay();
  return new Uint8Array([
    0x7e,
    0x07,
    0x83,
    date.getHours() & 0xff,
    date.getMinutes() & 0xff,
    date.getSeconds() & 0xff,
    weekday & 0xff,
    0xff,
    0xef,
  ]);
}

/** mode: 0 = OFF schedule, 1 = ON schedule */
export function buildTimingPacket(
  hour: number,
  minute: number,
  second: number,
  days: boolean[],
  mode: 0 | 1,
  enabled: boolean
): Uint8Array {
  let weekMask = 0;
  if (enabled) {
    days.forEach((checked, idx) => {
      if (checked) weekMask |= 1 << idx;
    });
    // Bit 7 enables the schedule if set or repeat bits exist
    if (weekMask === 0) weekMask = 0x80;
  }
  return new Uint8Array([
    0x7e,
    0x08,
    0x82,
    hour & 0xff,
    minute & 0xff,
    second & 0xff,
    mode & 0xff,
    weekMask & 0xff,
    0xef,
  ]);
}

export function formatPacketHex(packet: Uint8Array): string {
  return Array.from(packet)
    .map((b) => b.toString(16).toUpperCase().padStart(2, '0'))
    .join(' ');
}
