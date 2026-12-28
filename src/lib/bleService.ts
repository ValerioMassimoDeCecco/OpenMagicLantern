import { BLE_CHARACTERISTIC_UUID, BLE_SERVICE_UUID } from './bleProtocol';

interface WebBluetoothCharacteristic {
  writeValueWithoutResponse?: (value: BufferSource) => Promise<void>;
  writeValue: (value: BufferSource) => Promise<void>;
}

interface WebBluetoothDevice {
  id: string;
  name?: string;
  gatt?: {
    connected: boolean;
    connect: () => Promise<{
      getPrimaryService: (uuid: string) => Promise<{
        getCharacteristic: (uuid: string) => Promise<WebBluetoothCharacteristic>;
      }>;
    }>;
    disconnect: () => void;
  };
  addEventListener: (event: string, listener: () => void) => void;
}

interface NavigatorWithBluetooth extends Navigator {
  bluetooth?: {
    requestDevice: (options: {
      filters?: Array<{ namePrefix?: string; services?: string[] }>;
      optionalServices?: string[];
      acceptAllDevices?: boolean;
    }) => Promise<WebBluetoothDevice>;
  };
}

export interface BleConnection {
  deviceId: string;
  name: string;
  device: WebBluetoothDevice;
  characteristic: WebBluetoothCharacteristic;
}

class WebBleService {
  private connections = new Map<string, BleConnection>();
  private writeQueue: Promise<void> = Promise.resolve();
  private onDisconnectCallback?: (deviceId: string) => void;

  public isSupported(): boolean {
    const nav = navigator as NavigatorWithBluetooth;
    return typeof nav !== 'undefined' && Boolean(nav.bluetooth);
  }

  public setDisconnectHandler(handler: (deviceId: string) => void) {
    this.onDisconnectCallback = handler;
  }

  public async scanAndConnect(): Promise<{ id: string; name: string }> {
    const nav = navigator as NavigatorWithBluetooth;
    if (!nav.bluetooth) {
      throw new Error('WEB_BLUETOOTH_UNSUPPORTED');
    }

    const device = await nav.bluetooth.requestDevice({
      filters: [
        { namePrefix: 'MELK-' },
        { namePrefix: 'JSY-BT5V' },
        { services: [BLE_SERVICE_UUID] },
      ],
      optionalServices: [BLE_SERVICE_UUID],
    });

    if (!device.gatt) {
      throw new Error('GATT_UNAVAILABLE');
    }

    const server = await device.gatt.connect();
    const service = await server.getPrimaryService(BLE_SERVICE_UUID);
    const characteristic = await service.getCharacteristic(BLE_CHARACTERISTIC_UUID);

    device.addEventListener('gattserverdisconnected', () => {
      this.connections.delete(device.id);
      this.onDisconnectCallback?.(device.id);
    });

    const name = device.name ?? 'MELK Device';
    this.connections.set(device.id, {
      deviceId: device.id,
      name,
      device,
      characteristic,
    });

    return { id: device.id, name };
  }

  public disconnect(deviceId: string) {
    const conn = this.connections.get(deviceId);
    if (conn) {
      try {
        conn.device.gatt?.disconnect();
      } catch {
        // ignore disconnect errors
      }
      this.connections.delete(deviceId);
    }
  }

  public isConnected(deviceId: string): boolean {
    const conn = this.connections.get(deviceId);
    return Boolean(conn?.device.gatt?.connected);
  }

  public sendPacket(deviceIds: string[], packet: Uint8Array) {
    const targets = deviceIds
      .map((id) => this.connections.get(id))
      .filter((c): c is BleConnection => Boolean(c));

    if (targets.length === 0) return;

    this.writeQueue = this.writeQueue.then(async () => {
      for (const conn of targets) {
        try {
          if (!conn.device.gatt?.connected) continue;
          const copy = new Uint8Array(packet);
          if (conn.characteristic.writeValueWithoutResponse) {
            await conn.characteristic.writeValueWithoutResponse(copy);
          } else {
            await conn.characteristic.writeValue(copy);
          }
          await new Promise((r) => setTimeout(r, 8));
        } catch {
          // keep queue alive for remaining targets
        }
      }
    });
  }
}

export const bleService = new WebBleService();

/** Throttled color sender mirroring ColorSender.kt (~20 updates/s, flush on end). */
export class ThrottledSender<T> {
  private timer: number | null = null;
  private pending: T | null = null;
  private hasPending = false;
  private readonly delayMs: number;
  private readonly sender: (value: T) => void;

  constructor(sender: (value: T) => void, delayMs = 50) {
    this.sender = sender;
    this.delayMs = delayMs;
  }

  public request(value: T) {
    this.pending = value;
    this.hasPending = true;
    if (this.timer === null) {
      this.timer = window.setTimeout(() => {
        this.timer = null;
        if (this.hasPending && this.pending !== null) {
          const val = this.pending;
          this.hasPending = false;
          this.pending = null;
          this.sender(val);
        }
      }, this.delayMs);
    }
  }

  public flush() {
    if (this.timer !== null) {
      window.clearTimeout(this.timer);
      this.timer = null;
    }
    if (this.hasPending && this.pending !== null) {
      const val = this.pending;
      this.hasPending = false;
      this.pending = null;
      this.sender(val);
    }
  }
}
