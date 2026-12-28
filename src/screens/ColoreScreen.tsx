import React from 'react';
import { Pencil, Plus, Trash2 } from 'lucide-react';
import type { AppStrings } from '../data/i18n';
import type { BiancoModeId } from '../types';
import {
  applyBrightnessToHex,
  BASE_COLORS,
  cctToKelvin,
  cctToPreviewHex,
  hexToRgb,
  normalizeHex,
  rgbToHex,
} from '../lib/colorMath';
import { ColorWheel } from '../components/ColorWheel';
import { MlButton, MlColorDot, MlSegmented, MlSlider, MlSwitch } from '../components/Controls';
import { MlCard, MlDivider, MlModal, MlRow } from '../components/Surfaces';

interface ColoreScreenProps {
  strings: AppStrings;
  colorHex: string;
  brightness: number;
  lightOn: boolean;
  savedColors: Array<string | null>;
  onColorChange: (hex: string, commit?: boolean) => void;
  onBrightnessChange: (val: number, commit?: boolean) => void;
  onSaveColor: (hex: string) => void;
  onDeleteSavedColor: (index: number) => void;
  onCctChange: (warm: number, cold: number) => void;
  onRgbwStatusChange: (rgbOn: boolean, wOn: boolean, cctOn: boolean, mode: BiancoModeId) => void;
  onLightModeChange: (mode: BiancoModeId) => void;
}

export function ColoreScreen({
  strings,
  colorHex,
  brightness,
  lightOn,
  savedColors,
  onColorChange,
  onBrightnessChange,
  onSaveColor,
  onDeleteSavedColor,
  onCctChange,
  onRgbwStatusChange,
  onLightModeChange,
}: ColoreScreenProps) {
  const [segment, setSegment] = React.useState<0 | 1>(0); // 0=Colore, 1=Bianco
  const [biancoMode, setBiancoMode] = React.useState<BiancoModeId>(1); // default CT
  const [cctWarm, setCctWarm] = React.useState(65);
  const [cctCold, setCctCold] = React.useState(35);
  const [whiteIntensity, setWhiteIntensity] = React.useState(100);
  const [rgbOn, setRgbOn] = React.useState(true);
  const [wOn, setWOn] = React.useState(true);
  const [cctOn, setCctOn] = React.useState(true);

  const [editOpen, setEditOpen] = React.useState(false);
  const [editHex, setEditHex] = React.useState(colorHex.replace('#', ''));
  const [editR, setEditR] = React.useState('0');
  const [editG, setEditG] = React.useState('255');
  const [editB, setEditB] = React.useState('207');
  const [deleteTarget, setDeleteTarget] = React.useState<number | null>(null);

  const rgb = hexToRgb(colorHex);
  const previewHex = lightOn ? applyBrightnessToHex(colorHex, brightness) : '#1B211F';

  const openEdit = () => {
    setEditHex(colorHex.replace('#', '').toUpperCase());
    setEditR(String(rgb.r));
    setEditG(String(rgb.g));
    setEditB(String(rgb.b));
    setEditOpen(true);
  };

  const handleEditHexChange = (val: string) => {
    const clean = val.replace(/[^0-9a-fA-F#]/g, '').slice(0, 7);
    setEditHex(clean.replace('#', '').toUpperCase());
    const normalized = normalizeHex(clean);
    if (normalized) {
      const parsed = hexToRgb(normalized);
      setEditR(String(parsed.r));
      setEditG(String(parsed.g));
      setEditB(String(parsed.b));
    }
  };

  const handleEditRgbChange = (channel: 'r' | 'g' | 'b', val: string) => {
    const digits = val.replace(/[^0-9]/g, '');
    const num = digits === '' ? 0 : Math.min(255, Number(digits));
    const nextR = channel === 'r' ? num : Number(editR) || 0;
    const nextG = channel === 'g' ? num : Number(editG) || 0;
    const nextB = channel === 'b' ? num : Number(editB) || 0;
    if (channel === 'r') setEditR(digits === '' ? '' : String(num));
    if (channel === 'g') setEditG(digits === '' ? '' : String(num));
    if (channel === 'b') setEditB(digits === '' ? '' : String(num));
    setEditHex(rgbToHex(nextR, nextG, nextB).replace('#', ''));
  };

  const applyEdit = (e: React.FormEvent) => {
    e.preventDefault();
    const normalized = normalizeHex(editHex);
    if (normalized) {
      onColorChange(normalized, true);
    } else {
      const r = Math.min(255, Math.max(0, Number(editR) || 0));
      const g = Math.min(255, Math.max(0, Number(editG) || 0));
      const b = Math.min(255, Math.max(0, Number(editB) || 0));
      onColorChange(rgbToHex(r, g, b), true);
    }
    setEditOpen(false);
  };

  const biancoPreviewHex = React.useMemo(() => {
    if (!lightOn) return '#1B211F';
    if (biancoMode === 1) return applyBrightnessToHex(cctToPreviewHex(cctWarm, cctCold), brightness);
    if (biancoMode === 2) return applyBrightnessToHex('#FFFFFF', Math.round((whiteIntensity * brightness) / 100));
    if (biancoMode === 3) {
      const cct = hexToRgb(cctToPreviewHex(cctWarm, cctCold));
      const wRatio = whiteIntensity / 100;
      const r = Math.round(rgb.r * 0.4 + cct.r * 0.6 * wRatio);
      const g = Math.round(rgb.g * 0.4 + cct.g * 0.6 * wRatio);
      const b = Math.round(rgb.b * 0.4 + cct.b * 0.6 * wRatio);
      return applyBrightnessToHex(rgbToHex(r, g, b), brightness);
    }
    return previewHex;
  }, [lightOn, biancoMode, cctWarm, cctCold, whiteIntensity, brightness, rgb, previewHex]);

  const kelvin = cctToKelvin(cctWarm, cctCold);
  const savedNonNull = savedColors
    .map((hex, index) => ({ hex, index }))
    .filter((entry): entry is { hex: string; index: number } => Boolean(entry.hex));

  return (
    <div className="space-y-5">
      <div className="max-w-md">
        <MlSegmented
          options={[strings.color, strings.white]}
          selectedIndex={segment}
          onSelect={(idx) => setSegment(idx as 0 | 1)}
        />
      </div>

      {segment === 0 ? (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
          {/* Wheel column */}
          <MlCard className="lg:col-span-6 flex flex-col items-center justify-center gap-5 py-8">
            <ColorWheel
              hex={colorHex}
              previewHex={previewHex}
              ariaLabel={strings.color}
              size={272}
              onChange={(nextHex) => onColorChange(nextHex, false)}
              onCommit={(nextHex) => onColorChange(nextHex, true)}
            />

            <button
              type="button"
              onClick={openEdit}
              className="inline-flex items-center gap-3 min-h-[44px] px-5 py-2 rounded-full bg-[var(--ml-surface-container-high)] hover:bg-[var(--ml-surface-container-highest)] text-[var(--ml-on-surface)] transition-colors cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)]"
              aria-label={strings.editColor}
            >
              <span
                className="w-4 h-4 rounded-full shrink-0 border border-black/15"
                style={{ backgroundColor: colorHex }}
              />
              <span className="font-mono font-semibold text-[14px] tabular-nums tracking-wide">
                {colorHex.toUpperCase()}
              </span>
              <span className="text-[13px] text-[var(--ml-on-surface-variant)] tabular-nums">
                {rgb.r}, {rgb.g}, {rgb.b}
              </span>
              <Pencil className="w-3.5 h-3.5 text-[var(--ml-on-surface-variant)]" aria-hidden="true" />
            </button>
          </MlCard>

          {/* Controls column */}
          <div className="lg:col-span-6 flex flex-col gap-5">
            <MlCard>
              <div className="flex items-baseline justify-between mb-1">
                <h2 className="text-[16px] font-semibold text-[var(--ml-on-surface)]">
                  {strings.brightness}
                </h2>
                <span className="text-[28px] leading-[34px] font-semibold text-[var(--ml-primary)] tabular-nums">
                  {brightness}%
                </span>
              </div>
              <MlSlider
                label={strings.brightness}
                value={brightness}
                min={0}
                max={100}
                onChange={(v) => onBrightnessChange(v, false)}
                onCommit={(v) => onBrightnessChange(v, true)}
              />
            </MlCard>

            <MlCard className="flex-1 flex flex-col justify-between gap-5">
              <div>
                <div className="flex items-center justify-between gap-3 mb-2">
                  <h2 className="text-[16px] font-semibold text-[var(--ml-on-surface)]">
                    {strings.saved}
                  </h2>
                  <button
                    type="button"
                    onClick={() => onSaveColor(colorHex)}
                    className="inline-flex items-center gap-1.5 min-h-[36px] px-3 rounded-full text-[13px] font-semibold text-[var(--ml-primary)] hover:bg-[var(--ml-primary)]/10 transition-colors cursor-pointer"
                  >
                    <Plus className="w-4 h-4" aria-hidden="true" />
                    {strings.saveColor}
                  </button>
                </div>

                {savedNonNull.length === 0 ? (
                  <p className="text-[14px] text-[var(--ml-on-surface-variant)] py-2">
                    {strings.savedEmpty}
                  </p>
                ) : (
                  <div className="flex flex-wrap items-center gap-1.5">
                    {savedNonNull.map(({ hex, index }) => (
                      <div key={`${hex}-${index}`} className="relative group">
                        <MlColorDot
                          color={hex}
                          label={`${strings.saved} ${index + 1}: ${hex}`}
                          selected={hex.toUpperCase() === colorHex.toUpperCase()}
                          onClick={() => onColorChange(hex, true)}
                        />
                        <button
                          type="button"
                          aria-label={strings.deleteColor}
                          onClick={() => setDeleteTarget(index)}
                          className="absolute -top-0.5 -right-0.5 w-5 h-5 rounded-full bg-[var(--ml-surface-container-highest)] text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-error-container)] hover:text-[var(--ml-on-error-container)] flex items-center justify-center opacity-0 group-hover:opacity-100 focus:opacity-100 transition-opacity cursor-pointer"
                        >
                          <Trash2 className="w-3 h-3" aria-hidden="true" />
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              <MlDivider />

              <div>
                <h2 className="text-[16px] font-semibold text-[var(--ml-on-surface)] mb-2">
                  {strings.base}
                </h2>
                <div className="flex flex-wrap items-center gap-1.5">
                  {BASE_COLORS.map((hex, i) => (
                    <MlColorDot
                      key={hex}
                      color={hex}
                      label={`${strings.base} ${i + 1}: ${hex}`}
                      selected={hex.toUpperCase() === colorHex.toUpperCase()}
                      onClick={() => onColorChange(hex, true)}
                    />
                  ))}
                </div>
              </div>
            </MlCard>
          </div>
        </div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
          <MlCard className="lg:col-span-5 flex flex-col items-center justify-center gap-4 py-8">
            <div
              className="w-44 h-44 rounded-full border-4 border-[var(--ml-surface)] shadow-xl transition-colors duration-200"
              style={{
                backgroundColor: biancoPreviewHex,
                boxShadow: lightOn ? `0 0 56px -8px ${biancoPreviewHex}` : undefined,
              }}
              aria-hidden="true"
            />
            <div className="text-center">
              <div className="text-[44px] leading-[50px] font-semibold tabular-nums text-[var(--ml-on-surface)]">
                {biancoMode === 2 ? `${whiteIntensity}%` : `${kelvin} K`}
              </div>
              <p className="text-[14px] text-[var(--ml-on-surface-variant)] mt-1">
                {strings.rgbwHint}
              </p>
            </div>
          </MlCard>

          <MlCard className="lg:col-span-7 space-y-5">
            <MlSegmented
              options={['RGB', 'CT', 'W', 'RGBW']}
              selectedIndex={biancoMode}
              onSelect={(idx) => {
                const mode = idx as BiancoModeId;
                setBiancoMode(mode);
                onLightModeChange(mode);
                if (mode === 1) onCctChange(cctWarm, cctCold);
                if (mode === 3) onRgbwStatusChange(rgbOn, wOn, cctOn, mode);
              }}
            />

            {(biancoMode === 1 || biancoMode === 3) && (
              <div className="space-y-4">
                <div>
                  <div className="flex items-baseline justify-between mb-1">
                    <span className="text-[15px] font-semibold">{strings.warm}</span>
                    <span className="text-[14px] text-[var(--ml-on-surface-variant)] tabular-nums">
                      {cctWarm}%
                    </span>
                  </div>
                  <MlSlider
                    label={strings.warm}
                    value={cctWarm}
                    min={0}
                    max={100}
                    warmTrack
                    onChange={(v) => {
                      setCctWarm(v);
                      const nextCold = biancoMode === 1 ? 100 - v : cctCold;
                      if (biancoMode === 1) setCctCold(nextCold);
                      onCctChange(v, nextCold);
                    }}
                  />
                </div>
                <div>
                  <div className="flex items-baseline justify-between mb-1">
                    <span className="text-[15px] font-semibold">{strings.cold}</span>
                    <span className="text-[14px] text-[var(--ml-on-surface-variant)] tabular-nums">
                      {cctCold}%
                    </span>
                  </div>
                  <MlSlider
                    label={strings.cold}
                    value={cctCold}
                    min={0}
                    max={100}
                    onChange={(v) => {
                      setCctCold(v);
                      onCctChange(cctWarm, v);
                    }}
                  />
                </div>
              </div>
            )}

            {(biancoMode === 2 || biancoMode === 3) && (
              <div>
                <div className="flex items-baseline justify-between mb-1">
                  <span className="text-[15px] font-semibold">{strings.whiteIntensity}</span>
                  <span className="text-[14px] text-[var(--ml-on-surface-variant)] tabular-nums">
                    {whiteIntensity}%
                  </span>
                </div>
                <MlSlider
                  label={strings.whiteIntensity}
                  value={whiteIntensity}
                  min={0}
                  max={100}
                  onChange={(v) => {
                    setWhiteIntensity(v);
                    onBrightnessChange(v, false);
                  }}
                  onCommit={(v) => onBrightnessChange(v, true)}
                />
              </div>
            )}

            {biancoMode === 0 && (
              <div>
                <div className="flex items-baseline justify-between mb-1">
                  <span className="text-[15px] font-semibold">{strings.brightness}</span>
                  <span className="text-[14px] text-[var(--ml-on-surface-variant)] tabular-nums">
                    {brightness}%
                  </span>
                </div>
                <MlSlider
                  label={strings.brightness}
                  value={brightness}
                  min={0}
                  max={100}
                  onChange={(v) => onBrightnessChange(v, false)}
                  onCommit={(v) => onBrightnessChange(v, true)}
                />
              </div>
            )}

            {biancoMode === 3 && (
              <>
                <MlDivider />
                <div>
                  <MlRow
                    title="RGB"
                    trailing={
                      <MlSwitch
                        checked={rgbOn}
                        label="RGB"
                        onChange={(v) => {
                          setRgbOn(v);
                          onRgbwStatusChange(v, wOn, cctOn, biancoMode);
                        }}
                      />
                    }
                  />
                  <MlRow
                    title="W"
                    trailing={
                      <MlSwitch
                        checked={wOn}
                        label="W"
                        onChange={(v) => {
                          setWOn(v);
                          onRgbwStatusChange(rgbOn, v, cctOn, biancoMode);
                        }}
                      />
                    }
                  />
                  <MlRow
                    title="CT"
                    trailing={
                      <MlSwitch
                        checked={cctOn}
                        label="CT"
                        onChange={(v) => {
                          setCctOn(v);
                          onRgbwStatusChange(rgbOn, wOn, v, biancoMode);
                        }}
                      />
                    }
                  />
                </div>
              </>
            )}
          </MlCard>
        </div>
      )}

      {/* HEX / RGB Edit Dialog */}
      <MlModal
        open={editOpen}
        onClose={() => setEditOpen(false)}
        title={strings.editColor}
        maxWidth="max-w-sm"
      >
        <form onSubmit={applyEdit} className="space-y-5">
          <h3 className="text-[20px] font-semibold text-[var(--ml-on-surface)]">
            {strings.editColor}
          </h3>

          <div
            className="w-full h-16 rounded-[20px] border border-black/10 transition-colors"
            style={{ backgroundColor: normalizeHex(editHex) ?? colorHex }}
          />

          <label className="block space-y-1.5">
            <span className="text-[13px] font-semibold text-[var(--ml-on-surface-variant)]">
              {strings.hex}
            </span>
            <input
              type="text"
              value={`#${editHex}`}
              onChange={(e) => handleEditHexChange(e.target.value)}
              className="w-full h-12 px-4 rounded-[16px] bg-[var(--ml-surface-container-high)] text-[var(--ml-on-surface)] font-mono font-semibold text-[16px] focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)]"
            />
          </label>

          <div className="grid grid-cols-3 gap-3">
            {(['r', 'g', 'b'] as const).map((ch) => (
              <label key={ch} className="block space-y-1.5">
                <span className="text-[13px] font-semibold text-[var(--ml-on-surface-variant)]">
                  {ch.toUpperCase()}
                </span>
                <input
                  type="number"
                  min={0}
                  max={255}
                  value={ch === 'r' ? editR : ch === 'g' ? editG : editB}
                  onChange={(e) => handleEditRgbChange(ch, e.target.value)}
                  className="w-full h-12 px-3 rounded-[16px] bg-[var(--ml-surface-container-high)] text-[var(--ml-on-surface)] font-mono tabular-nums font-semibold text-[16px] focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)]"
                />
              </label>
            ))}
          </div>

          <div className="flex justify-end gap-2 pt-2">
            <MlButton variant="text" onClick={() => setEditOpen(false)}>
              {strings.cancel}
            </MlButton>
            <MlButton type="submit">{strings.ok}</MlButton>
          </div>
        </form>
      </MlModal>

      {/* Delete saved color confirmation */}
      <MlModal
        open={deleteTarget !== null}
        onClose={() => setDeleteTarget(null)}
        title={strings.deleteColor}
        maxWidth="max-w-xs"
      >
        <div className="space-y-4">
          <h3 className="text-[20px] font-semibold text-[var(--ml-on-surface)]">
            {strings.deleteColor}
          </h3>
          <div className="flex justify-end gap-2">
            <MlButton variant="text" onClick={() => setDeleteTarget(null)}>
              {strings.cancel}
            </MlButton>
            <MlButton
              variant="danger"
              onClick={() => {
                if (deleteTarget !== null) {
                  onDeleteSavedColor(deleteTarget);
                }
                setDeleteTarget(null);
              }}
            >
              {strings.delete}
            </MlButton>
          </div>
        </div>
      </MlModal>
    </div>
  );
}
