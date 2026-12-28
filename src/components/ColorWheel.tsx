import React from 'react';
import { hexToRgb, hsvToRgb, rgbToHex, rgbToHsv } from '../lib/colorMath';

interface ColorWheelProps {
  hex: string;
  previewHex: string;
  ariaLabel: string;
  size?: number;
  onChange: (hex: string) => void;
  onCommit?: (hex: string) => void;
}

/**
 * Interactive circular HSV color wheel matching OpenMagicLantern ColorWheel.kt:
 * hue sweep gradient, radial white center saturation, center live preview circle,
 * and draggable thumb reticle with full pointer & touch support.
 */
export function ColorWheel({
  hex,
  previewHex,
  ariaLabel,
  size = 280,
  onChange,
  onCommit,
}: ColorWheelProps) {
  const canvasRef = React.useRef<HTMLCanvasElement | null>(null);
  const draggingRef = React.useRef(false);

  const centerPreviewRatio = 0.28;

  // Draw static HSV wheel once per size/DPR change
  React.useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    canvas.width = size * dpr;
    canvas.height = size * dpr;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    ctx.save();
    ctx.scale(dpr, dpr);
    const r = size / 2;
    const cx = r;
    const cy = r;

    ctx.clearRect(0, 0, size, size);

    // Draw hue sweep using smooth wedge slices for universal browser support
    const steps = 360;
    for (let i = 0; i < steps; i++) {
      const startAngle = ((i - 1) * Math.PI) / 180;
      const endAngle = ((i + 1) * Math.PI) / 180;
      ctx.beginPath();
      ctx.moveTo(cx, cy);
      ctx.arc(cx, cy, r - 1, startAngle, endAngle);
      ctx.closePath();
      ctx.fillStyle = `hsl(${i}, 100%, 50%)`;
      ctx.fill();
    }

    // Radial saturation overlay (white in center -> transparent at outer edge)
    const satGrad = ctx.createRadialGradient(cx, cy, r * centerPreviewRatio * 0.65, cx, cy, r - 1);
    satGrad.addColorStop(0, 'rgba(255, 255, 255, 1)');
    satGrad.addColorStop(0.18, 'rgba(255, 255, 255, 0.85)');
    satGrad.addColorStop(1, 'rgba(255, 255, 255, 0)');
    ctx.beginPath();
    ctx.arc(cx, cy, r - 1, 0, Math.PI * 2);
    ctx.closePath();
    ctx.fillStyle = satGrad;
    ctx.fill();

    // Subtle edge ring
    ctx.beginPath();
    ctx.arc(cx, cy, r - 1, 0, Math.PI * 2);
    ctx.strokeStyle = 'rgba(0, 0, 0, 0.16)';
    ctx.lineWidth = 2;
    ctx.stroke();

    ctx.restore();
  }, [size]);

  const pickColorAt = React.useCallback(
    (clientX: number, clientY: number, commit = false) => {
      const canvas = canvasRef.current;
      if (!canvas) return;
      const rect = canvas.getBoundingClientRect();
      const cx = rect.left + rect.width / 2;
      const cy = rect.top + rect.height / 2;
      const dx = clientX - cx;
      const dy = clientY - cy;
      const outerR = rect.width / 2;
      const innerR = outerR * centerPreviewRatio;
      const dist = Math.sqrt(dx * dx + dy * dy);
      const angle = Math.atan2(dy, dx);
      const hue = ((angle * 180) / Math.PI + 360) % 360;
      const clampedDist = Math.min(dist, outerR);
      const sat =
        clampedDist <= innerR
          ? 0
          : Math.min(1, (clampedDist - innerR) / (outerR - innerR));
      const { r, g, b } = hsvToRgb(hue, sat, 1);
      const nextHex = rgbToHex(r, g, b);
      onChange(nextHex);
      if (commit) onCommit?.(nextHex);
    },
    [onChange, onCommit]
  );

  // Compute current thumb position from selected hex
  const { r, g, b } = hexToRgb(hex);
  const hsv = rgbToHsv(r, g, b);
  const outerR = size / 2;
  const innerR = outerR * centerPreviewRatio;
  const thumbDist = innerR + hsv.s * (outerR - innerR - 10);
  const rad = (hsv.h * Math.PI) / 180;
  const thumbX = outerR + Math.cos(rad) * thumbDist;
  const thumbY = outerR + Math.sin(rad) * thumbDist;

  return (
    <div
      className="relative select-none touch-none mx-auto"
      style={{ width: size, height: size }}
      aria-label={ariaLabel}
      role="application"
    >
      {/* Subtle ambient glow matching the active LED color */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute -inset-4 rounded-full blur-2xl opacity-35 transition-colors duration-300"
        style={{ backgroundColor: previewHex }}
      />

      <canvas
        ref={canvasRef}
        className="relative block rounded-full cursor-crosshair shadow-lg"
        style={{ width: size, height: size }}
        onPointerDown={(e) => {
          draggingRef.current = true;
          e.currentTarget.setPointerCapture(e.pointerId);
          pickColorAt(e.clientX, e.clientY, false);
        }}
        onPointerMove={(e) => {
          if (!draggingRef.current) return;
          pickColorAt(e.clientX, e.clientY, false);
        }}
        onPointerUp={(e) => {
          if (!draggingRef.current) return;
          draggingRef.current = false;
          e.currentTarget.releasePointerCapture(e.pointerId);
          pickColorAt(e.clientX, e.clientY, true);
        }}
        onPointerCancel={() => {
          draggingRef.current = false;
        }}
      />

      {/* Center preview circle */}
      <div
        aria-hidden="true"
        className="pointer-events-none absolute rounded-full border-4 border-[var(--ml-surface)] shadow-md transition-colors duration-150"
        style={{
          width: innerR * 2,
          height: innerR * 2,
          left: outerR - innerR,
          top: outerR - innerR,
          backgroundColor: previewHex,
        }}
      />

      {/* Draggable reticle thumb */}
      {hsv.s > 0.02 && (
        <div
          aria-hidden="true"
          className="pointer-events-none absolute w-7 h-7 rounded-full border-[3px] border-white shadow-[0_2px_8px_rgba(0,0,0,0.45)]"
          style={{
            left: thumbX - 14,
            top: thumbY - 14,
            backgroundColor: hex,
          }}
        />
      )}
    </div>
  );
}
