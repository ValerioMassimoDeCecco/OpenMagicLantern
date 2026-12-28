import React from 'react';

/** Pill segmented control matching Magic Lantern redesign */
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
      className={`w-full flex items-center gap-1 p-1.5 rounded-full bg-[var(--panel)] border border-[var(--line)] ${className}`}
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
            className={`flex-1 min-h-[42px] px-4 py-2 rounded-full text-[14px] font-semibold whitespace-nowrap transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-[var(--a)] cursor-pointer ${
              selected
                ? 'bg-[#F5F4FA] text-[#09090E] shadow-sm'
                : 'bg-transparent text-[var(--mute)] hover:text-[var(--ink)]'
            }`}
          >
            {option}
          </button>
        );
      })}
    </div>
  );
}

/** Horizontally scrollable segmented control */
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
      className={`w-full flex items-center gap-1 p-1.5 rounded-full bg-[var(--panel)] border border-[var(--line)] overflow-x-auto no-scrollbar ${className}`}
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
            className={`shrink-0 min-h-[42px] px-4 py-2 rounded-full text-[14px] font-semibold whitespace-nowrap transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-[var(--a)] cursor-pointer ${
              selected
                ? 'bg-[#F5F4FA] text-[#09090E] shadow-sm'
                : 'bg-transparent text-[var(--mute)] hover:text-[var(--ink)]'
            }`}
          >
            {option}
          </button>
        );
      })}
    </div>
  );
}

/** Switch tinted with ambient accent color */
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
      className={`relative inline-flex items-center shrink-0 w-[52px] h-[32px] rounded-full border transition-colors duration-200 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--a)] disabled:opacity-40 cursor-pointer ${
        checked
          ? 'bg-[var(--a)] border-[var(--a)]'
          : 'bg-white/[0.08] border-white/[0.18]'
      }`}
    >
      <span
        className={`pointer-events-none block rounded-full transition-transform duration-200 ${
          checked
            ? 'w-[24px] h-[24px] translate-x-[23px] bg-[#09090E]'
            : 'w-[18px] h-[18px] translate-x-[6px] bg-[var(--mute)]'
        }`}
      />
    </button>
  );
}

/** Range slider with dynamic ambient accent fill */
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
      'bg-[#F5F4FA] text-[#09090E] hover:brightness-95 active:scale-[0.98]',
    tonal:
      'bg-[var(--ml-primary-container)] border border-[color-mix(in_oklab,var(--a)_35%,transparent)] text-[var(--ink)] hover:bg-[color-mix(in_oklab,var(--c)_30%,transparent)] active:scale-[0.98]',
    outlined:
      'bg-transparent border border-[var(--line)] text-[var(--ink)] hover:bg-white/[0.06] active:scale-[0.98]',
    text:
      'bg-transparent text-[var(--a)] hover:bg-white/[0.06]',
    danger:
      'bg-[var(--ml-error-container)] border border-[var(--ml-error)]/30 text-[var(--ml-on-error-container)] hover:brightness-110 active:scale-[0.98]',
  };

  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled}
      className={`inline-flex items-center justify-center gap-2 min-h-[44px] px-5 py-2.5 rounded-full text-[14px] font-semibold whitespace-nowrap transition-all duration-150 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--a)] disabled:opacity-40 disabled:pointer-events-none cursor-pointer ${styles[variant]} ${className}`}
    >
      {children}
    </button>
  );
}

/** Circular color swatch with crisp 3px white selection ring */
export function MlColorDot({
  color,
  label,
  selected = false,
  onClick,
  size = 50,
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
      className="flex items-center justify-center rounded-full focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--a)] transition-transform duration-150 hover:scale-105 active:scale-95 cursor-pointer shrink-0"
      style={{
        width: size,
        height: size,
        backgroundColor: color,
        boxShadow: selected
          ? '0 0 0 3px #FFFFFF, 0 4px 16px rgba(0,0,0,0.45)'
          : 'inset 0 0 0 1px rgba(255,255,255,0.16)',
      }}
    />
  );
}

/** Day toggle chip */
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
      className="w-[44px] h-[44px] flex items-center justify-center rounded-full focus-visible:outline-2 focus-visible:outline-[var(--a)] cursor-pointer"
    >
      <span
        className={`w-[38px] h-[38px] rounded-full flex items-center justify-center text-[13px] font-semibold transition-colors duration-150 ${
          selected
            ? 'bg-[#F5F4FA] text-[#09090E]'
            : 'border border-[var(--line)] bg-white/[0.03] text-[var(--mute)] hover:bg-white/[0.08] hover:text-[var(--ink)]'
        }`}
      >
        {shortLabel}
      </span>
    </button>
  );
}
