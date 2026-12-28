import React from 'react';
import { ChevronRight } from 'lucide-react';

/** 28px rounded translucent panel with hairline border matching redesign tokens. */
export function MlCard({
  children,
  className = '',
}: {
  children: React.ReactNode;
  className?: string;
}) {
  return (
    <section
      className={`rounded-[28px] bg-[var(--panel)] border border-[var(--line)] text-[var(--ink)] p-5 sm:p-6 backdrop-blur-md transition-colors duration-200 ${className}`}
    >
      {children}
    </section>
  );
}

/** Settings / device row inside a panel. Min 56px height, 16px horizontal padding, 18px radius. */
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
            danger ? 'text-[var(--ml-error)]' : 'text-[var(--ink)]'
          } ${disabled ? 'opacity-40' : ''}`}
        >
          {title}
        </div>
        {subtitle && (
          <div className="text-[13px] leading-[18px] text-[var(--mute)] truncate mt-0.5">
            {subtitle}
          </div>
        )}
      </div>
      {trailing !== undefined ? (
        <div className="shrink-0 ml-3">{trailing}</div>
      ) : onClick ? (
        <ChevronRight
          className="w-5 h-5 shrink-0 ml-3 text-[var(--mute)]"
          aria-hidden="true"
        />
      ) : null}
    </>
  );

  const base =
    `w-full min-h-[56px] px-4 py-3 flex items-center rounded-[18px] transition-colors duration-150 ${className}`;

  if (onClick) {
    return (
      <button
        type="button"
        onClick={onClick}
        disabled={disabled}
        className={`${base} hover:bg-white/[0.06] active:bg-white/[0.1] focus-visible:outline-2 focus-visible:outline-[var(--a)] disabled:opacity-45 cursor-pointer`}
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
      className={`border-0 h-px bg-[var(--line)] my-1 ${className}`}
    />
  );
}

/** Modal dialog (28px radius) styled with dark room translucent panel & hairline border. */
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
      className="fixed inset-0 z-50 flex items-end md:items-center justify-center bg-black/70 backdrop-blur-md p-0 md:p-6"
      role="dialog"
      aria-modal="true"
      aria-label={title}
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div
        className={`w-full ${maxWidth} max-h-[90vh] flex flex-col bg-[#111118]/95 border border-[var(--line)] text-[var(--ink)] shadow-2xl overflow-hidden ${
          isSheet
            ? 'rounded-t-[28px] md:rounded-[28px]'
            : 'rounded-t-[28px] sm:rounded-[28px]'
        }`}
      >
        {isSheet && (
          <div className="flex justify-center pt-3 pb-1 md:hidden shrink-0">
            <div className="w-10 h-1.5 rounded-full bg-white/20" />
          </div>
        )}
        <div className="overflow-y-auto p-5 sm:p-6">{children}</div>
      </div>
    </div>
  );
}
