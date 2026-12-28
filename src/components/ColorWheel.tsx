import React from 'react';
import { hexToRgb, hsvToRgb, rgbToHex, rgbToHsv } from '../lib/colorMath';

interface ColorWheelProps {
  hex: string;
  brightness: number;
  lightOn: boolean;
  ariaLabel: string;
  brightnessLabel: string;
  onChange: (hex: string) => void;
  onCommit?: (hex: string) => void;
  onBrightnessChange: (val: number, commit?: boolean) => void;
  onDragStateChange?: (dragging: boolean) => void;
}

const VIEWBOX = 640;
const CX = VIEWBOX / 2;
const CY = VIEWBOX / 2;
const WHEEL_RADIUS = 230; // 460px diameter
const ARC_RADIUS = 275;
const ARC_STROKE = 22;
const ARC_HIT_STROKE = 52; // >= 44px comfortable touch target
const START_DEG = 135;
const END_DEG = 405;
const SWEEP_DEG = END_DEG - START_DEG; // 270°

function polarToCartesian(cx: number, cy: number, r: number, angleDeg: number) {
  const rad = (angleDeg * Math.PI) / 180;
  return {
    x: cx + r * Math.cos(rad),
    y: cy + r * Math.sin(rad),
  };
}

function describeArc(
  cx: number,
  cy: number,
  r: number,
  startDeg: number,
  endDeg: number
): string {
  const span = endDeg - startDeg;
  if (span <= 0.01) return '';
  const start = polarToCartesian(cx, cy, r, startDeg);
  const end = polarToCartesian(cx, cy, r, endDeg);
  const largeArc = span > 180 ? 1 : 0;
  return `M ${start.x.toFixed(2)} ${start.y.toFixed(2)} A ${r} ${r} 0 ${largeArc} 1 ${end.x.toFixed(2)} ${end.y.toFixed(2)}`;
}

/**
 * Responsive Hue/Saturation color wheel (460px ref) encircled by the
 * 275px-radius Brightness arc (135° → 405°, 22px stroke, opening at bottom).
 * Red sits at 0° (3 o'clock), hue increases clockwise.
 */
export function ColorWheel({
  hex,
  brightness,
  lightOn,
  ariaLabel,
  brightnessLabel,
  onChange,
  onCommit,
  onBrightnessChange,
  onDragStateChange,
}: ColorWheelProps) {
  const stageRef = React.useRef<HTMLDivElement | null>(null);
  const wheelRef = React.useRef<HTMLDivElement | null>(null);
  const arcRef = React.useRef<SVGGElement | null>(null);
  const wheelDraggingRef = React.useRef(false);
  const arcDraggingRef = React.useRef(false);
  const [wheelFocused, setWheelFocused] = React.useState(false);
  const [arcFocused, setArcFocused] = React.useState(false);

  const clampedBrightness = Math.max(0, Math.min(100, Math.round(brightness)));

  const { r, g, b } = hexToRgb(hex);
  const hsv = rgbToHsv(r, g, b);

  // Wheel handle position in percentages of the 460px disc
  // Allow handle center to reach slightly inside the rim so the 44px ring stays framed nicely
  const handleDistPct = hsv.s * 45.2;
  const handleRad = (hsv.h * Math.PI) / 180;
  const handleLeftPct = 50 + Math.cos(handleRad) * handleDistPct;
  const handleTopPct = 50 + Math.sin(handleRad) * handleDistPct;

  // Brightness arc geometry
  const trackPath = React.useMemo(
    () => describeArc(CX, CY, ARC_RADIUS, START_DEG, END_DEG),
    []
  );
  const activeEndDeg = START_DEG + (clampedBrightness / 100) * SWEEP_DEG;
  const activePath = React.useMemo(
    () => describeArc(CX, CY, ARC_RADIUS, START_DEG, activeEndDeg),
    [activeEndDeg]
  );
  const thumbPos = polarToCartesian(CX, CY, ARC_RADIUS, activeEndDeg);

  const pickColorAt = React.useCallback(
    (clientX: number, clientY: number, commit = false) => {
      const el = wheelRef.current;
      if (!el) return;
      const rect = el.getBoundingClientRect();
      const cx = rect.left + rect.width / 2;
      const cy = rect.top + rect.height / 2;
      const dx = clientX - cx;
      const dy = clientY - cy;
      const outerR = rect.width / 2;
      const dist = Math.sqrt(dx * dx + dy * dy);
      const angle = Math.atan2(dy, dx);
      const hue = ((angle * 180) / Math.PI + 360) % 360;
      const sat = Math.min(1, dist / outerR);
      const next = hsvToRgb(hue, sat, 1);
      const nextHex = rgbToHex(next.r, next.g, next.b);
      onChange(nextHex);
      if (commit) onCommit?.(nextHex);
    },
    [onChange, onCommit]
  );

  const pickBrightnessAt = React.useCallback(
    (clientX: number, clientY: number, commit = false) => {
      const el = stageRef.current;
      if (!el) return;
      const rect = el.getBoundingClientRect();
      const cx = rect.left + rect.width / 2;
      const cy = rect.top + rect.height / 2;
      const dx = clientX - cx;
      const dy = clientY - cy;
      let deg = (Math.atan2(dy, dx) * 180) / Math.PI;
      if (deg < START_DEG) deg += 360;
      let pct: number;
      if (deg > END_DEG) {
        // Snap cleanly to 0% or 100% across the bottom gap (405°..495°)
        pct = deg <= 450 ? 100 : 0;
      } else {
        pct = ((deg - START_DEG) / SWEEP_DEG) * 100;
      }
      onBrightnessChange(Math.max(0, Math.min(100, Math.round(pct))), commit);
    },
    [onBrightnessChange]
  );

  const handleWheelKeyDown = (e: React.KeyboardEvent) => {
    const stepHue = e.shiftKey ? 15 : 5;
    const stepSat = e.shiftKey ? 0.1 : 0.05;
    let nextH = hsv.h;
    let nextS = hsv.s;
    let handled = true;
    switch (e.key) {
      case 'ArrowRight':
        nextH = (hsv.h + stepHue) % 360;
        break;
      case 'ArrowLeft':
        nextH = (hsv.h - stepHue + 360) % 360;
        break;
      case 'ArrowUp':
        nextS = Math.min(1, hsv.s + stepSat);
        break;
      case 'ArrowDown':
        nextS = Math.max(0, hsv.s - stepSat);
        break;
      default:
        handled = false;
    }
    if (handled) {
      e.preventDefault();
      const next = hsvToRgb(nextH, nextS, 1);
      const nextHex = rgbToHex(next.r, next.g, next.b);
      onChange(nextHex);
      onCommit?.(nextHex);
    }
  };

  const handleArcKeyDown = (e: React.KeyboardEvent) => {
    let delta = 0;
    let absolute: number | null = null;
    switch (e.key) {
      case 'ArrowRight':
      case 'ArrowUp':
        delta = 1;
        break;
      case 'ArrowLeft':
      case 'ArrowDown':
        delta = -1;
        break;
      case 'PageUp':
        delta = 10;
        break;
      case 'PageDown':
        delta = -10;
        break;
      case 'Home':
        absolute = 0;
        break;
      case 'End':
        absolute = 100;
        break;
      default:
        return;
    }
    e.preventDefault();
    const nextVal =
      absolute !== null
        ? absolute
        : Math.max(0, Math.min(100, clampedBrightness + delta));
    onBrightnessChange(nextVal, true);
  };

  const wheelSizePct = (WHEEL_RADIUS * 2 * 100) / VIEWBOX; // 71.875%

  return (
    <div className="flex flex-col items-center justify-center w-full select-none">
      {/* Proportional square stage housing the 460px wheel & 275px-radius brightness arc */}
      <div
        ref={stageRef}
        className="relative w-full max-w-[640px] aspect-square flex items-center justify-center"
      >
        {/* Localized halo behind wheel */}
        <div
          aria-hidden="true"
          className="ml-ambient-transition pointer-events-none absolute inset-[8%] rounded-full blur-3xl"
          style={{
            background: `radial-gradient(circle, color-mix(in oklab, var(--c) 38%, transparent) 0%, transparent 70%)`,
            opacity: lightOn ? 0.85 : 0,
          }}
        />

        {/* SVG Brightness Arc */}
        <svg
          viewBox={`0 0 ${VIEWBOX} ${VIEWBOX}`}
          className="absolute inset-0 w-full h-full overflow-visible pointer-events-none"
        >
          <defs>
            <filter
              id="ml-arc-glow"
              x="-25%"
              y="-25%"
              width="150%"
              height="150%"
            >
              <feGaussianBlur stdDeviation="9" result="blur" />
              <feMerge>
                <feMergeNode in="blur" />
                <feMergeNode in="SourceGraphic" />
              </feMerge>
            </filter>
          </defs>

          {/* Inactive track */}
          <path
            d={trackPath}
            fill="none"
            stroke={
              lightOn
                ? 'rgba(255, 255, 255, 0.11)'
                : 'rgba(255, 255, 255, 0.08)'
            }
            strokeWidth={ARC_STROKE}
            strokeLinecap="round"
          />

          {/* Active luminous arc */}
          {clampedBrightness > 0 && (
            <path
              d={activePath}
              fill="none"
              className="ml-color-transition"
              stroke={lightOn ? 'var(--a)' : 'rgba(155, 153, 172, 0.35)'}
              strokeWidth={ARC_STROKE}
              strokeLinecap="round"
              filter={lightOn ? 'url(#ml-arc-glow)' : undefined}
            />
          )}

          {/* Focus halo around active arc */}
          {arcFocused && (
            <path
              d={trackPath}
              fill="none"
              stroke="var(--a)"
              strokeWidth={ARC_STROKE + 10}
              strokeLinecap="round"
              opacity={0.35}
            />
          )}

          {/* Interactive slider group (>=44px hit path + crisp white thumb) */}
          <g
            ref={arcRef}
            role="slider"
            tabIndex={0}
            aria-label={brightnessLabel}
            aria-valuemin={0}
            aria-valuemax={100}
            aria-valuenow={clampedBrightness}
            aria-valuetext={`${clampedBrightness}%`}
            className="pointer-events-auto cursor-pointer outline-none"
            onFocus={() => setArcFocused(true)}
            onBlur={() => setArcFocused(false)}
            onKeyDown={handleArcKeyDown}
            onPointerDown={(e) => {
              e.stopPropagation();
              arcDraggingRef.current = true;
              onDragStateChange?.(true);
              e.currentTarget.setPointerCapture(e.pointerId);
              pickBrightnessAt(e.clientX, e.clientY, false);
            }}
            onPointerMove={(e) => {
              if (!arcDraggingRef.current) return;
              pickBrightnessAt(e.clientX, e.clientY, false);
            }}
            onPointerUp={(e) => {
              if (!arcDraggingRef.current) return;
              arcDraggingRef.current = false;
              onDragStateChange?.(false);
              e.currentTarget.releasePointerCapture(e.pointerId);
              pickBrightnessAt(e.clientX, e.clientY, true);
            }}
            onPointerCancel={() => {
              arcDraggingRef.current = false;
              onDragStateChange?.(false);
            }}
          >
            {/* Wide invisible hit target */}
            <path
              d={trackPath}
              fill="none"
              stroke="transparent"
              strokeWidth={ARC_HIT_STROKE}
              strokeLinecap="round"
            />
            {/* Arc Thumb */}
            <circle
              cx={thumbPos.x}
              cy={thumbPos.y}
              r={arcFocused ? 22 : 18}
              fill="none"
              stroke={arcFocused ? 'var(--a)' : 'transparent'}
              strokeWidth={3}
            />
            <circle
              cx={thumbPos.x}
              cy={thumbPos.y}
              r={18}
              fill={lightOn ? '#FFFFFF' : '#7A798A'}
              style={{
                filter: lightOn
                  ? 'drop-shadow(0 0 12px color-mix(in oklab, var(--c) 55%, rgba(0,0,0,0.6)))'
                  : 'drop-shadow(0 2px 6px rgba(0,0,0,0.5))',
              }}
            />
          </g>
        </svg>

        {/* Circular Hue/Saturation Disc (71.875% = 460/640) */}
        <div
          ref={wheelRef}
          role="application"
          tabIndex={0}
          aria-label={ariaLabel}
          onFocus={() => setWheelFocused(true)}
          onBlur={() => setWheelFocused(false)}
          onKeyDown={handleWheelKeyDown}
          onPointerDown={(e) => {
            wheelDraggingRef.current = true;
            onDragStateChange?.(true);
            e.currentTarget.setPointerCapture(e.pointerId);
            pickColorAt(e.clientX, e.clientY, false);
          }}
          onPointerMove={(e) => {
            if (!wheelDraggingRef.current) return;
            pickColorAt(e.clientX, e.clientY, false);
          }}
          onPointerUp={(e) => {
            if (!wheelDraggingRef.current) return;
            wheelDraggingRef.current = false;
            onDragStateChange?.(false);
            e.currentTarget.releasePointerCapture(e.pointerId);
            pickColorAt(e.clientX, e.clientY, true);
          }}
          onPointerCancel={() => {
            wheelDraggingRef.current = false;
            onDragStateChange?.(false);
          }}
          className={`ml-color-wheel-disc relative rounded-full touch-none cursor-crosshair transition-opacity duration-300 ${
            wheelFocused ? 'outline-2 outline-[var(--a)] outline-offset-4' : 'outline-none'
          }`}
          style={{
            width: `${wheelSizePct}%`,
            height: `${wheelSizePct}%`,
            opacity: lightOn ? 1 : 0.42,
            boxShadow: 'inset 0 0 0 1px rgba(255,255,255,0.08), 0 18px 48px rgba(0,0,0,0.45)',
          }}
        >
          {/* 44px Handle with 3px white border */}
          <div
            aria-hidden="true"
            className="pointer-events-none absolute -translate-x-1/2 -translate-y-1/2 rounded-full border-[3px] border-white shadow-[0_4px_16px_rgba(0,0,0,0.5)]"
            style={{
              width: 'clamp(34px, 9.5%, 44px)',
              height: 'clamp(34px, 9.5%, 44px)',
              left: `${handleLeftPct}%`,
              top: `${handleTopPct}%`,
              backgroundColor: hex,
            }}
          />
        </div>

        {/* Brightness Readout nestled cleanly under the bottom opening of the arc */}
      </div>
      <div
        aria-hidden="true"
        className="pointer-events-none -mt-4 sm:-mt-8 relative z-10 flex flex-col items-center justify-center text-center"
      >
        <span
          className="font-bold tabular-nums leading-none tracking-tight text-[var(--ink)]"
          style={{ fontSize: 'clamp(38px, 3.8vw, 62px)' }}
        >
          {clampedBrightness}%
        </span>
        <span className="mt-1.5 text-[14px] sm:text-[15px] font-medium text-[var(--mute)]">
          {brightnessLabel}
        </span>
      </div>
    </div>
  );
}
