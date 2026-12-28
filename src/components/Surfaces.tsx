import React from 'react';
import { ChevronRight } from 'lucide-react';

/** 28px rounded Material 3 card with 20px padding (no nested cards). */
export function MlCard({
  children,
  className = '',
}: {
  children: React.ReactNode;
  className?: string;
}) {
  return (
    <section
      className={`rounded-[28px] bg-[var(--ml-surface-container)] text-[var(--ml-on-surface)] p-5 transition-colors duration-200 ${className}`}
    >
      {children}
    </section>
  );
}

/** Settings / device row inside a card. Min 56px height, 16px horizontal padding, 16px radius. */
export function MlRow({
  title,
  subtitle,
  leading,
  trailing,
  onClick,
  disabled = false,
  danger = false,
  className = '',
}: {
  title: string;
  subtitle?: string;
  leading?: React.ReactNode;
  trailing?: React.ReactNode;
  onClick?: () => void;
  disabled?: boolean;
  danger?: boolean;
  className?: string;
}) {
  const content = (
    <>
      {leading && <div className="shrink-0 mr-4">{leading}</div>}
      <div className="flex-1 min-w-0 text-left">
        <div
          className={`text-[16px] leading-[22px] font-semibold truncate ${
            danger ? 'text-[var(--ml-error)]' : 'text-[var(--ml-on-surface)]'
          } ${disabled ? 'opacity-40' : ''}`}
        >
          {title}
        </div>
        {subtitle && (
          <div className="text-[13px] leading-[18px] text-[var(--ml-on-surface-variant)] truncate mt-0.5">
            {subtitle}
          </div>
        )}
      </div>
      {trailing !== undefined ? (
        <div className="shrink-0 ml-3">{trailing}</div>
      ) : onClick ? (
        <ChevronRight
          className="w-5 h-5 shrink-0 ml-3 text-[var(--ml-on-surface-variant)]"
          aria-hidden="true"
        />
      ) : null}
    </>
  );

  const base =
    `w-full min-h-[56px] px-4 py-3 flex items-center rounded-[16px] transition-colors duration-150 ${className}`;

  if (onClick) {
    return (
      <button
        type="button"
        onClick={onClick}
        disabled={disabled}
        className={`${base} hover:bg-[var(--ml-surface-container-high)] active:bg-[var(--ml-surface-container-highest)] focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] disabled:opacity-45 cursor-pointer`}
      >
        {content}
      </button>
    );
  }

  return <div className={base}>{content}</div>;
}

export function MlDivider({ className = '' }: { className?: string }) {
  return (
    <hr
      className={`border-0 h-px bg-[var(--ml-outline-variant)]/50 my-1 ${className}`}
    />
  );
}

/** Modal dialog (28px radius) matching MlCustomDialog */
export function MlModal({
  open,
  onClose,
  title,
  children,
  maxWidth = 'max-w-lg',
  variant = 'dialog',
}: {
  open: boolean;
  onClose: () => void;
  title?: string;
  children: React.ReactNode;
  maxWidth?: string;
  variant?: 'dialog' | 'sheet';
}) {
  React.useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [open, onClose]);

  if (!open) return null;

  const isSheet = variant === 'sheet';

  return (
    <div
      className="fixed inset-0 z-50 flex items-end md:items-center justify-center bg-black/55 backdrop-blur-xs p-0 md:p-6"
      role="dialog"
      aria-modal="true"
      aria-label={title}
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div
        className={`w-full ${maxWidth} max-h-[90vh] flex flex-col bg-[var(--ml-surface-container-low)] text-[var(--ml-on-surface)] shadow-2xl overflow-hidden ${
          isSheet
            ? 'rounded-t-[28px] md:rounded-[28px]'
            : 'rounded-t-[28px] sm:rounded-[28px]'
        }`}
      >
        {isSheet && (
          <div className="flex justify-center pt-3 pb-1 md:hidden shrink-0">
            <div className="w-10 h-1.5 rounded-full bg-[var(--ml-outline-variant)]" />
          </div>
        )}
        <div className="overflow-y-auto p-5 sm:p-6">{children}</div>
      </div>
    </div>
  );
}
