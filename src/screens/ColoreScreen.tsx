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
import { MlButton, MlSegmented, MlSlider, MlSwitch } from '../components/Controls';
import { MlCard, MlDivider, MlModal, MlRow } from '../components/Surfaces';

interface ColoreScreenProps {
  strings: AppStrings;
  colorHex: string;
  brightness: number;
  lightOn: boolean;
  savedColors: Array<string | null>;
  segment?: 0 | 1;
  onSegmentChange?: (segment: 0 | 1) => void;
  onDragStateChange?: (dragging: boolean) => void;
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
  segment: controlledSegment,
  onSegmentChange,
  onDragStateChange,
  onColorChange,
  onBrightnessChange,
  onSaveColor,
  onDeleteSavedColor,
  onCctChange,
  onRgbwStatusChange,
  onLightModeChange,
}: ColoreScreenProps) {
  const [internalSegment, setInternalSegment] = React.useState<0 | 1>(0);
  const segment = controlledSegment ?? internalSegment;
  const setSegment = onSegmentChange ?? setInternalSegment;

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
  // Luminance rule from redesign spec: 0.299R + 0.587G + 0.114B > 140 => dark text
  const luminance = 0.299 * rgb.r + 0.587 * rgb.g + 0.114 * rgb.b;
  const useDarkText = luminance > 140;
  const isVeryDark = luminance < 24;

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

  const previewHex = lightOn ? applyBrightnessToHex(colorHex, brightness) : '#181822';
  const biancoPreviewHex = React.useMemo(() => {
    if (!lightOn) return '#181822';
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

  const currentCardBg = lightOn ? colorHex : '#202029';
  const currentCardUseDark = lightOn ? useDarkText : false;
  const currentCardBorder =
    !lightOn || isVeryDark ? '1px solid rgba(255, 255, 255, 0.16)' : '1px solid rgba(255, 255, 255, 0.06)';

  return (
    <div className="w-full h-full">
      {/* Fallback inline selector only when ColoreScreen is rendered without header control */}
      {!onSegmentChange && (
        <div className="max-w-xs mb-5">
          <MlSegmented
            options={[strings.color, strings.white]}
            selectedIndex={segment}
            onSelect={(idx) => setSegment(idx as 0 | 1)}
          />
        </div>
      )}

      {segment === 0 ? (
        <div className="ml-colore-grid">
          {/* Left Stage: Color Wheel + Brightness Arc */}
          <div className="rounded-[44px] flex items-center justify-center py-6 px-2 sm:px-6 min-h-[340px]">
            <ColorWheel
              hex={colorHex}
              brightness={brightness}
              lightOn={lightOn}
              ariaLabel={strings.color}
              brightnessLabel={strings.brightness}
              onChange={(nextHex) => onColorChange(nextHex, false)}
              onCommit={(nextHex) => onColorChange(nextHex, true)}
              onBrightnessChange={onBrightnessChange}
              onDragStateChange={onDragStateChange}
            />
          </div>

          {/* Right Column: Colore attuale, Salvati, Base */}
          <div className="flex flex-col gap-5 sm:gap-6 min-w-0">
            {/* Hero Current Color Swatch (36px radius) */}
            <section
              className="ml-color-transition relative flex-1 min-h-[260px] lg:min-h-[340px] rounded-[36px] p-7 sm:p-8 flex flex-col justify-between overflow-hidden"
              style={{
                backgroundColor: currentCardBg,
                border: currentCardBorder,
                color: currentCardUseDark ? '#09090E' : '#F5F4FA',
              }}
            >
              <div className="flex items-start justify-between gap-4">
                <span className="text-[15px] font-semibold tracking-tight opacity-90">
                  Colore attuale
                </span>
                <button
                  type="button"
                  onClick={openEdit}
                  aria-label={strings.editColor}
                  title={strings.editColor}
                  className="w-11 h-11 rounded-full flex items-center justify-center transition-colors duration-150 focus-visible:outline-2 focus-visible:outline-offset-2 cursor-pointer"
                  style={{
                    backgroundColor: currentCardUseDark
                      ? 'rgba(9, 9, 14, 0.12)'
                      : 'rgba(255, 255, 255, 0.16)',
                    color: currentCardUseDark ? '#09090E' : '#F5F4FA',
                    outlineColor: currentCardUseDark ? '#09090E' : '#FFFFFF',
                  }}
                >
                  <Pencil className="w-[18px] h-[18px]" aria-hidden="true" />
                </button>
              </div>

              <div className="mt-10">
                <div
                  className="font-bold tabular-nums leading-none tracking-[-0.03em] uppercase break-all"
                  style={{ fontSize: 'clamp(40px, 3.6vw, 66px)' }}
                >
                  {colorHex.toUpperCase()}
                </div>
                <div className="mt-3 text-[17px] font-medium tabular-nums opacity-85">
                  RGB {rgb.r}, {rgb.g}, {rgb.b}
                </div>
              </div>
            </section>

            {/* Salvati Panel (28px radius, 4 per row, 22px swatches) */}
            <section className="rounded-[28px] bg-[var(--panel)] border border-[var(--line)] p-6">
              <div className="flex items-center justify-between gap-3 mb-4">
                <h2 className="text-[17px] font-semibold text-[var(--ink)]">
                  {strings.saved}
                </h2>
                <button
                  type="button"
                  onClick={() => onSaveColor(colorHex)}
                  className="inline-flex items-center gap-1.5 min-h-[36px] px-2.5 -mr-2 rounded-full text-[14px] font-semibold text-[var(--a)] hover:bg-white/[0.06] transition-colors cursor-pointer whitespace-nowrap"
                >
                  <Plus className="w-4 h-4" aria-hidden="true" />
                  {strings.saveColor}
                </button>
              </div>

              {savedNonNull.length === 0 ? (
                <p className="text-[14px] text-[var(--mute)] py-3">
                  {strings.savedEmpty}
                </p>
              ) : (
                <div className="grid grid-cols-4 gap-3.5">
                  {savedNonNull.map(({ hex, index }) => {
                    const isSelected = hex.toUpperCase() === colorHex.toUpperCase();
                    const swRgb = hexToRgb(hex);
                    const swLum = 0.299 * swRgb.r + 0.587 * swRgb.g + 0.114 * swRgb.b;
                    return (
                      <div key={`${hex}-${index}`} className="relative group">
                        <button
                          type="button"
                          aria-label={`${strings.saved} ${index + 1}: ${hex}`}
                          aria-pressed={isSelected}
                          onClick={() => onColorChange(hex, true)}
                          className="w-full h-[76px] sm:h-[84px] rounded-[22px] transition-transform duration-150 hover:scale-[1.03] active:scale-[0.97] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--a)] cursor-pointer"
                          style={{
                            backgroundColor: hex,
                            boxShadow: isSelected
                              ? '0 0 0 3px #FFFFFF, 0 8px 24px rgba(0,0,0,0.4)'
                              : swLum < 24
                                ? 'inset 0 0 0 1px rgba(255,255,255,0.2)'
                                : `0 6px 20px -6px color-mix(in oklab, ${hex} 50%, transparent)`,
                          }}
                        />
                        <button
                          type="button"
                          aria-label={strings.deleteColor}
                          onClick={() => setDeleteTarget(index)}
                          className="absolute -top-1.5 -right-1.5 w-6 h-6 rounded-full bg-[#181822] border border-white/20 text-[var(--ink)] hover:bg-[var(--ml-error-container)] hover:text-[var(--ml-on-error-container)] flex items-center justify-center opacity-0 group-hover:opacity-100 focus:opacity-100 transition-opacity cursor-pointer"
                        >
                          <Trash2 className="w-3 h-3" aria-hidden="true" />
                        </button>
                      </div>
                    );
                  })}
                </div>
              )}
            </section>

            {/* Base Panel (28px radius, 8 circular buttons 50px) */}
            <section className="rounded-[28px] bg-[var(--panel)] border border-[var(--line)] p-6">
              <h2 className="text-[17px] font-semibold text-[var(--ink)] mb-4">
                {strings.base}
              </h2>
              <div className="grid grid-cols-8 gap-2 sm:gap-3 items-center justify-items-center">
                {BASE_COLORS.map((hex, i) => {
                  const isSelected = hex.toUpperCase() === colorHex.toUpperCase();
                  return (
                    <button
                      key={hex}
                      type="button"
                      aria-label={`${strings.base} ${i + 1}: ${hex}`}
                      aria-pressed={isSelected}
                      onClick={() => onColorChange(hex, true)}
                      className="w-full max-w-[50px] aspect-square rounded-full transition-transform duration-150 hover:scale-105 active:scale-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--a)] cursor-pointer"
                      style={{
                        backgroundColor: hex,
                        boxShadow: isSelected
                          ? '0 0 0 3px #FFFFFF, 0 4px 16px rgba(0,0,0,0.45)'
                          : 'inset 0 0 0 1px rgba(255,255,255,0.16)',
                      }}
                    />
                  );
                })}
              </div>
            </section>
          </div>
        </div>
      ) : (
        /* Bianco Tab: styled with the exact same ambient dark room tokens */
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch max-w-6xl">
          <MlCard className="lg:col-span-5 rounded-[36px] flex flex-col items-center justify-center gap-6 py-12">
            <div
              className="ml-color-transition w-48 h-48 rounded-full border border-white/15"
              style={{
                backgroundColor: biancoPreviewHex,
                boxShadow: lightOn ? `0 0 72px -6px ${biancoPreviewHex}` : 'none',
              }}
              aria-hidden="true"
            />
            <div className="text-center">
              <div className="text-[48px] leading-[52px] font-bold tabular-nums tracking-tight text-[var(--ink)]">
                {biancoMode === 2 ? `${whiteIntensity}%` : `${kelvin} K`}
              </div>
              <p className="text-[14px] text-[var(--mute)] mt-2 max-w-xs">
                {strings.rgbwHint}
              </p>
            </div>
          </MlCard>

          <MlCard className="lg:col-span-7 space-y-6">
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
              <div className="space-y-5">
                <div>
                  <div className="flex items-baseline justify-between mb-1">
                    <span className="text-[15px] font-semibold text-[var(--ink)]">{strings.warm}</span>
                    <span className="text-[14px] text-[var(--mute)] tabular-nums">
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
                    <span className="text-[15px] font-semibold text-[var(--ink)]">{strings.cold}</span>
                    <span className="text-[14px] text-[var(--mute)] tabular-nums">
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
                  <span className="text-[15px] font-semibold text-[var(--ink)]">{strings.whiteIntensity}</span>
                  <span className="text-[14px] text-[var(--mute)] tabular-nums">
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
                  <span className="text-[15px] font-semibold text-[var(--ink)]">{strings.brightness}</span>
                  <span className="text-[14px] text-[var(--mute)] tabular-nums">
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
          <h3 className="text-[20px] font-semibold text-[var(--ink)]">
            {strings.editColor}
          </h3>

          <div
            className="w-full h-16 rounded-[20px] border border-white/15 transition-colors"
            style={{ backgroundColor: normalizeHex(editHex) ?? colorHex }}
          />

          <label className="block space-y-1.5">
            <span className="text-[13px] font-semibold text-[var(--mute)]">
              {strings.hex}
            </span>
            <input
              type="text"
              value={`#${editHex}`}
              onChange={(e) => handleEditHexChange(e.target.value)}
              className="w-full h-12 px-4 rounded-[16px] bg-white/[0.07] border border-[var(--line)] text-[var(--ink)] font-semibold tabular-nums text-[16px] focus-visible:outline-2 focus-visible:outline-[var(--a)]"
            />
          </label>

          <div className="grid grid-cols-3 gap-3">
            {(['r', 'g', 'b'] as const).map((ch) => (
              <label key={ch} className="block space-y-1.5">
                <span className="text-[13px] font-semibold text-[var(--mute)]">
                  {ch.toUpperCase()}
                </span>
                <input
                  type="number"
                  min={0}
                  max={255}
                  value={ch === 'r' ? editR : ch === 'g' ? editG : editB}
                  onChange={(e) => handleEditRgbChange(ch, e.target.value)}
                  className="w-full h-12 px-3 rounded-[16px] bg-white/[0.07] border border-[var(--line)] text-[var(--ink)] tabular-nums font-semibold text-[16px] focus-visible:outline-2 focus-visible:outline-[var(--a)]"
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
          <h3 className="text-[20px] font-semibold text-[var(--ink)]">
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
