import React from 'react';
import {
  Bluetooth,
  BluetoothSearching,
  Check,
  FolderPlus,
  Pencil,
  Trash2,
  X,
} from 'lucide-react';
import type { AppStrings } from '../data/i18n';
import type { DeviceGroup, LedDevice } from '../types';
import { bleService } from '../lib/bleService';
import { MlButton } from './Controls';
import { MlDivider, MlModal } from './Surfaces';

interface DispositiviSheetProps {
  open: boolean;
  onClose: () => void;
  strings: AppStrings;
  devices: LedDevice[];
  groups: DeviceGroup[];
  scanning: boolean;
  scanError: string | null;
  onScan: () => void;
  onToggleSelect: (id: string) => void;
  onSelectAll: (selected: boolean) => void;
  onConnectToggle: (id: string) => void;
  onDeleteDevice: (id: string) => void;
  onAddGroup: (name: string) => void;
  onRenameGroup: (groupId: number, name: string) => void;
  onDeleteGroup: (groupId: number) => void;
}

export function DispositiviSheet({
  open,
  onClose,
  strings,
  devices,
  groups,
  scanning,
  scanError,
  onScan,
  onToggleSelect,
  onSelectAll,
  onConnectToggle,
  onDeleteDevice,
  onAddGroup,
  onRenameGroup,
  onDeleteGroup,
}: DispositiviSheetProps) {
  const [activeGroupId, setActiveGroupId] = React.useState<number | 'all'>('all');
  const [newGroupOpen, setNewGroupOpen] = React.useState(false);
  const [newGroupName, setNewGroupName] = React.useState('');
  const [editingGroup, setEditingGroup] = React.useState<DeviceGroup | null>(null);
  const [editGroupName, setEditGroupName] = React.useState('');

  const bleSupported = bleService.isSupported();
  const visibleDevices =
    activeGroupId === 'all'
      ? devices
      : devices.filter((d) => d.groupId === activeGroupId);
  const allSelected =
    visibleDevices.length > 0 && visibleDevices.every((d) => d.selected);

  const handleAddGroup = (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = newGroupName.trim();
    if (!trimmed) return;
    onAddGroup(trimmed);
    setNewGroupName('');
    setNewGroupOpen(false);
  };

  const handleRenameGroup = (e: React.FormEvent) => {
    e.preventDefault();
    if (!editingGroup) return;
    const trimmed = editGroupName.trim();
    if (!trimmed) return;
    onRenameGroup(editingGroup.id, trimmed);
    setEditingGroup(null);
  };

  const displayGroupName = (group: DeviceGroup) => {
    if (group.id === 0) return strings.nearbyDevices;
    if (group.id === 1) return strings.recentDevices;
    return group.name;
  };

  return (
    <MlModal
      open={open}
      onClose={onClose}
      title={strings.devices}
      variant="sheet"
      maxWidth="max-w-xl"
    >
      <div className="space-y-4">
        {/* Header */}
        <div className="flex items-center justify-between gap-3">
          <h2 className="text-[22px] font-semibold text-[var(--ml-on-surface)]">
            {strings.devices}
          </h2>
          <div className="flex items-center gap-1.5">
            <button
              type="button"
              onClick={() => setNewGroupOpen(true)}
              aria-label={strings.newGroup}
              title={strings.newGroup}
              className="w-11 h-11 rounded-full flex items-center justify-center text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)] hover:text-[var(--ml-primary)] transition-colors cursor-pointer"
            >
              <FolderPlus className="w-5 h-5" aria-hidden="true" />
            </button>
            <button
              type="button"
              onClick={onClose}
              aria-label={strings.close}
              className="w-11 h-11 rounded-full flex items-center justify-center text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)] transition-colors cursor-pointer"
            >
              <X className="w-5 h-5" aria-hidden="true" />
            </button>
          </div>
        </div>

        {/* Group filter tabs */}
        <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar pb-1">
          <button
            type="button"
            onClick={() => setActiveGroupId('all')}
            className={`shrink-0 min-h-[36px] px-3.5 rounded-full text-[13px] font-semibold transition-colors cursor-pointer ${
              activeGroupId === 'all'
                ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
                : 'bg-[var(--ml-surface-container-high)] text-[var(--ml-on-surface-variant)]'
            }`}
          >
            {strings.allGroups}
          </button>
          {groups.map((group) => {
            const active = activeGroupId === group.id;
            return (
              <div key={group.id} className="shrink-0 flex items-center gap-1">
                <button
                  type="button"
                  onClick={() => setActiveGroupId(group.id)}
                  className={`min-h-[36px] px-3.5 rounded-full text-[13px] font-semibold whitespace-nowrap transition-colors cursor-pointer ${
                    active
                      ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
                      : 'bg-[var(--ml-surface-container-high)] text-[var(--ml-on-surface-variant)]'
                  }`}
                >
                  {displayGroupName(group)}
                </button>
                {active && !group.isSystem && (
                  <>
                    <button
                      type="button"
                      aria-label={strings.rename}
                      onClick={() => {
                        setEditingGroup(group);
                        setEditGroupName(group.name);
                      }}
                      className="w-8 h-8 rounded-full flex items-center justify-center text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)] cursor-pointer"
                    >
                      <Pencil className="w-3.5 h-3.5" aria-hidden="true" />
                    </button>
                    <button
                      type="button"
                      aria-label={strings.delete}
                      onClick={() => {
                        onDeleteGroup(group.id);
                        setActiveGroupId('all');
                      }}
                      className="w-8 h-8 rounded-full flex items-center justify-center text-[var(--ml-error)] hover:bg-[var(--ml-error-container)]/40 cursor-pointer"
                    >
                      <Trash2 className="w-3.5 h-3.5" aria-hidden="true" />
                    </button>
                  </>
                )}
              </div>
            );
          })}
        </div>

        {/* Actions row */}
        <div className="flex flex-wrap items-center justify-between gap-3">
          {visibleDevices.length > 0 ? (
            <button
              type="button"
              onClick={() => onSelectAll(!allSelected)}
              className="inline-flex items-center gap-2.5 min-h-[44px] px-2 rounded-full text-[14px] font-semibold text-[var(--ml-on-surface)] cursor-pointer"
            >
              <span
                className={`w-5 h-5 rounded-[6px] flex items-center justify-center border-2 transition-colors ${
                  allSelected
                    ? 'bg-[var(--ml-primary)] border-[var(--ml-primary)] text-[var(--ml-on-primary)]'
                    : 'border-[var(--ml-outline)]'
                }`}
              >
                {allSelected && <Check className="w-3.5 h-3.5" aria-hidden="true" />}
              </span>
              {strings.selectAll}
            </button>
          ) : (
            <span />
          )}

          <MlButton
            onClick={onScan}
            disabled={scanning || !bleSupported}
            variant="filled"
          >
            {scanning ? (
              <BluetoothSearching className="w-4 h-4 animate-pulse" aria-hidden="true" />
            ) : (
              <Bluetooth className="w-4 h-4" aria-hidden="true" />
            )}
            {scanning ? strings.scanning : strings.scanBle}
          </MlButton>
        </div>

        {!bleSupported && (
          <div className="rounded-[20px] bg-[var(--ml-surface-container)] p-4 text-[14px] text-[var(--ml-on-surface-variant)]">
            <div className="font-semibold text-[var(--ml-on-surface)]">
              {strings.webBleUnsupported}
            </div>
            <p className="mt-1 leading-relaxed">{strings.webBleUnsupportedHint}</p>
          </div>
        )}

        {scanError && (
          <p role="alert" className="text-[14px] text-[var(--ml-error)] px-1">
            {scanError}
          </p>
        )}

        <MlDivider />

        {/* Device list */}
        {visibleDevices.length === 0 ? (
          <div className="py-10 text-center space-y-2">
            <Bluetooth
              className="w-10 h-10 mx-auto text-[var(--ml-on-surface-variant)] opacity-60"
              aria-hidden="true"
            />
            <div className="text-[16px] font-semibold text-[var(--ml-on-surface)]">
              {strings.noDevicesFound}
            </div>
            <p className="text-[14px] text-[var(--ml-on-surface-variant)] max-w-xs mx-auto">
              {strings.noDevicesHint}
            </p>
          </div>
        ) : (
          <div className="space-y-1.5">
            {visibleDevices.map((device) => (
              <div
                key={device.id}
                className="min-h-[60px] px-3 py-2.5 rounded-[16px] bg-[var(--ml-surface-container)] flex items-center gap-3"
              >
                <button
                  type="button"
                  aria-label={device.name}
                  aria-pressed={device.selected}
                  onClick={() => onToggleSelect(device.id)}
                  className="w-10 h-10 flex items-center justify-center shrink-0 cursor-pointer"
                >
                  <span
                    className={`w-5 h-5 rounded-[6px] flex items-center justify-center border-2 transition-colors ${
                      device.selected
                        ? 'bg-[var(--ml-primary)] border-[var(--ml-primary)] text-[var(--ml-on-primary)]'
                        : 'border-[var(--ml-outline)]'
                    }`}
                  >
                    {device.selected && <Check className="w-3.5 h-3.5" aria-hidden="true" />}
                  </span>
                </button>

                <span
                  className="w-4 h-4 rounded-full shrink-0 border border-black/15"
                  style={{ backgroundColor: device.color }}
                  aria-hidden="true"
                />

                <div className="flex-1 min-w-0">
                  <div className="text-[15px] font-semibold truncate text-[var(--ml-on-surface)]">
                    {device.name}
                  </div>
                  <div className="text-[13px] text-[var(--ml-on-surface-variant)] truncate">
                    {device.connecting
                      ? strings.connecting
                      : device.connected
                        ? strings.connected
                        : strings.disconnected}
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => onConnectToggle(device.id)}
                  className="min-h-[36px] px-3 rounded-full text-[13px] font-semibold bg-[var(--ml-surface-container-high)] hover:bg-[var(--ml-surface-container-highest)] text-[var(--ml-primary)] transition-colors cursor-pointer whitespace-nowrap"
                >
                  {device.connected ? strings.disconnect : strings.connect}
                </button>

                <button
                  type="button"
                  aria-label={strings.delete}
                  onClick={() => onDeleteDevice(device.id)}
                  className="w-9 h-9 rounded-full flex items-center justify-center text-[var(--ml-on-surface-variant)] hover:text-[var(--ml-error)] hover:bg-[var(--ml-error-container)]/30 transition-colors cursor-pointer shrink-0"
                >
                  <Trash2 className="w-4 h-4" aria-hidden="true" />
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Add group modal */}
      {newGroupOpen && (
        <form
          onSubmit={handleAddGroup}
          className="mt-4 pt-4 border-t border-[var(--ml-outline-variant)]/50 space-y-3"
        >
          <label className="block space-y-1">
            <span className="text-[13px] font-semibold text-[var(--ml-on-surface-variant)]">
              {strings.groupName}
            </span>
            <input
              type="text"
              autoFocus
              value={newGroupName}
              onChange={(e) => setNewGroupName(e.target.value)}
              className="w-full h-11 px-4 rounded-[16px] bg-[var(--ml-surface-container-high)] text-[var(--ml-on-surface)] text-[15px] focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)]"
            />
          </label>
          <div className="flex justify-end gap-2">
            <MlButton variant="text" onClick={() => setNewGroupOpen(false)}>
              {strings.cancel}
            </MlButton>
            <MlButton type="submit">{strings.addGroup}</MlButton>
          </div>
        </form>
      )}

      {/* Rename group modal */}
      {editingGroup && (
        <form
          onSubmit={handleRenameGroup}
          className="mt-4 pt-4 border-t border-[var(--ml-outline-variant)]/50 space-y-3"
        >
          <label className="block space-y-1">
            <span className="text-[13px] font-semibold text-[var(--ml-on-surface-variant)]">
              {strings.rename}
            </span>
            <input
              type="text"
              autoFocus
              value={editGroupName}
              onChange={(e) => setEditGroupName(e.target.value)}
              className="w-full h-11 px-4 rounded-[16px] bg-[var(--ml-surface-container-high)] text-[var(--ml-on-surface)] text-[15px] focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)]"
            />
          </label>
          <div className="flex justify-end gap-2">
            <MlButton variant="text" onClick={() => setEditingGroup(null)}>
              {strings.cancel}
            </MlButton>
            <MlButton type="submit">{strings.ok}</MlButton>
          </div>
        </form>
      )}
    </MlModal>
  );
}
