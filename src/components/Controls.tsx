import React from 'react';

/** Pill segmented control matching MlSegmented */
export function MlSegmented({
  options,
  selectedIndex,
  onSelect,
  className = '',
  disabled = false,
}: {
  options: string[];
  selectedIndex: number;
  onSelect: (index: number) => void;
  className?: string;
  disabled?: boolean;
}) {
  return (
    <div
      role="tablist"
      className={`w-full flex items-center gap-1 p-1 rounded-full bg-[var(--ml-surface-container-high)] ${className}`}
    >
      {options.map((option, index) => {
        const selected = index === selectedIndex;
        return (
          <button
            key={option}
            type="button"
            role="tab"
            aria-selected={selected}
            disabled={disabled}
            onClick={() => onSelect(index)}
            className={`flex-1 min-h-[44px] px-3 py-2 rounded-full text-[14px] font-semibold whitespace-nowrap transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] cursor-pointer ${
              selected
                ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
                : 'bg-transparent text-[var(--ml-on-surface-variant)] hover:text-[var(--ml-on-surface)]'
            }`}
          >
            {option}
          </button>
        );
      })}
    </div>
  );
}

/** Horizontally scrollable segmented control matching MlScrollableSegmented */
export function MlScrollableSegmented({
  options,
  selectedIndex,
  onSelect,
  className = '',
}: {
  options: string[];
  selectedIndex: number;
  onSelect: (index: number) => void;
  className?: string;
}) {
  const activeRef = React.useRef<HTMLButtonElement | null>(null);

  React.useEffect(() => {
    activeRef.current?.scrollIntoView({
      behavior: 'smooth',
      inline: 'center',
      block: 'nearest',
    });
  }, [selectedIndex]);

  return (
    <div
      role="tablist"
      className={`w-full flex items-center gap-1 p-1 rounded-full bg-[var(--ml-surface-container-high)] overflow-x-auto no-scrollbar ${className}`}
    >
      {options.map((option, index) => {
        const selected = index === selectedIndex;
        return (
          <button
            key={option}
            ref={selected ? activeRef : null}
            type="button"
            role="tab"
            aria-selected={selected}
            onClick={() => onSelect(index)}
            className={`shrink-0 min-h-[44px] px-4 py-2 rounded-full text-[14px] font-semibold whitespace-nowrap transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] cursor-pointer ${
              selected
                ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
                : 'bg-transparent text-[var(--ml-on-surface-variant)] hover:text-[var(--ml-on-surface)]'
            }`}
          >
            {option}
          </button>
        );
      })}
    </div>
  );
}

/** Standard M3 switch tinted with the dynamic primary color */
export function MlSwitch({
  checked,
  onChange,
  label,
  disabled = false,
}: {
  checked: boolean;
  onChange: (checked: boolean) => void;
  label: string;
  disabled?: boolean;
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={label}
      disabled={disabled}
      onClick={() => onChange(!checked)}
      className={`relative inline-flex items-center shrink-0 w-[52px] h-[32px] rounded-full border-2 transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--ml-primary)] disabled:opacity-40 cursor-pointer ${
        checked
          ? 'bg-[var(--ml-primary)] border-[var(--ml-primary)]'
          : 'bg-[var(--ml-surface-container-highest)] border-[var(--ml-outline)]'
      }`}
    >
      <span
        className={`pointer-events-none block rounded-full transition-transform duration-200 ${
          checked
            ? 'w-[24px] h-[24px] translate-x-[22px] bg-[var(--ml-on-primary)]'
            : 'w-[16px] h-[16px] translate-x-[6px] bg-[var(--ml-outline)]'
        }`}
      />
    </button>
  );
}

/** Standard M3 slider with dynamic primary track fill */
export function MlSlider({
  value,
  min = 0,
  max = 100,
  step = 1,
  onChange,
  onCommit,
  label,
  warmTrack = false,
  disabled = false,
  className = '',
}: {
  value: number;
  min?: number;
  max?: number;
  step?: number;
  onChange: (val: number) => void;
  onCommit?: (val: number) => void;
  label: string;
  warmTrack?: boolean;
  disabled?: boolean;
  className?: string;
}) {
  const pct = max > min ? ((value - min) / (max - min)) * 100 : 0;
  return (
    <input
      type="range"
      aria-label={label}
      min={min}
      max={max}
      step={step}
      value={value}
      disabled={disabled}
      onChange={(e) => onChange(Number(e.target.value))}
      onPointerUp={(e) => onCommit?.(Number((e.target as HTMLInputElement).value))}
      onKeyUp={(e) => onCommit?.(Number((e.target as HTMLInputElement).value))}
      style={{ ['--slider-pct' as string]: `${pct}%` }}
      className={`ml-slider ${warmTrack ? 'ml-slider-warm' : ''} disabled:opacity-40 ${className}`}
    />
  );
}

/** Primary pill button */
export function MlButton({
  children,
  onClick,
  variant = 'filled',
  disabled = false,
  type = 'button',
  className = '',
}: {
  children: React.ReactNode;
  onClick?: () => void;
  variant?: 'filled' | 'tonal' | 'outlined' | 'text' | 'danger';
  disabled?: boolean;
  type?: 'button' | 'submit';
  className?: string;
}) {
  const styles: Record<typeof variant, string> = {
    filled:
      'bg-[var(--ml-primary)] text-[var(--ml-on-primary)] hover:brightness-105 active:scale-[0.98]',
    tonal:
      'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)] hover:brightness-105 active:scale-[0.98]',
    outlined:
      'bg-transparent border border-[var(--ml-outline)] text-[var(--ml-primary)] hover:bg-[var(--ml-primary)]/10 active:scale-[0.98]',
    text:
      'bg-transparent text-[var(--ml-primary)] hover:bg-[var(--ml-primary)]/10',
    danger:
      'bg-[var(--ml-error-container)] text-[var(--ml-on-error-container)] hover:brightness-105 active:scale-[0.98]',
  };

  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled}
      className={`inline-flex items-center justify-center gap-2 min-h-[44px] px-5 py-2.5 rounded-full text-[14px] font-semibold whitespace-nowrap transition-all duration-150 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--ml-primary)] disabled:opacity-40 disabled:pointer-events-none cursor-pointer ${styles[variant]} ${className}`}
    >
      {children}
    </button>
  );
}

/** Circular color swatch matching MlColorDot */
export function MlColorDot({
  color,
  label,
  selected = false,
  onClick,
  size = 44,
}: {
  color: string;
  label: string;
  selected?: boolean;
  onClick: () => void;
  size?: number;
}) {
  return (
    <button
      type="button"
      aria-label={label}
      aria-pressed={selected}
      onClick={onClick}
      className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded-full focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] transition-transform duration-150 active:scale-95 cursor-pointer"
    >
      <span
        className={`rounded-full flex items-center justify-center ${
          selected ? 'ring-2 ring-[var(--ml-on-surface)] ring-offset-2 ring-offset-[var(--ml-surface-container)]' : ''
        }`}
        style={{
          width: `${size - (selected ? 6 : 0)}px`,
          height: `${size - (selected ? 6 : 0)}px`,
          backgroundColor: color,
          boxShadow: 'inset 0 0 0 1px rgba(128,128,128,0.35)',
        }}
      />
    </button>
  );
}

/** Day toggle chip matching MlDayChip */
export function MlDayChip({
  shortLabel,
  fullName,
  selected,
  onClick,
}: {
  shortLabel: string;
  fullName: string;
  selected: boolean;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      aria-label={fullName}
      aria-pressed={selected}
      onClick={onClick}
      className="w-[44px] h-[44px] flex items-center justify-center rounded-full focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] cursor-pointer"
    >
      <span
        className={`w-[36px] h-[36px] rounded-full flex items-center justify-center text-[13px] font-semibold transition-colors duration-150 ${
          selected
            ? 'bg-[var(--ml-primary)] text-[var(--ml-on-primary)]'
            : 'border border-[var(--ml-outline)] text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)]'
        }`}
      >
        {shortLabel}
      </span>
    </button>
  );
}
