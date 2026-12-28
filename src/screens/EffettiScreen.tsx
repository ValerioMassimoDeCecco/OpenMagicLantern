import React from 'react';
import { EFFECT_CATEGORIES } from '../data/effects';
import type { AppStrings } from '../data/i18n';
import type { AppLanguage, EffectItem } from '../types';
import { MlScrollableSegmented, MlSlider } from '../components/Controls';
import { MlCard } from '../components/Surfaces';

interface EffettiScreenProps {
  strings: AppStrings;
  language: AppLanguage;
  speed: number;
  selectedEffectKey: string | null;
  onSpeedChange: (speed: number, commit?: boolean) => void;
  onSelectEffect: (categoryId: number, effect: EffectItem) => void;
}

export function EffettiScreen({
  strings,
  language,
  speed,
  selectedEffectKey,
  onSpeedChange,
  onSelectEffect,
}: EffettiScreenProps) {
  const [categoryIndex, setCategoryIndex] = React.useState(0);
  const category = EFFECT_CATEGORIES[categoryIndex] ?? EFFECT_CATEGORIES[0];
  const categoryLabels = EFFECT_CATEGORIES.map((c) =>
    language === 'en' ? c.labelEn : c.labelIt
  );
  const animDuration = `${Math.max(0.55, 4.2 - (speed / 100) * 3.4).toFixed(2)}s`;

  return (
    <div className="space-y-5">
      <MlScrollableSegmented
        options={categoryLabels}
        selectedIndex={categoryIndex}
        onSelect={setCategoryIndex}
      />

      <MlCard>
        <div className="flex items-baseline justify-between mb-1">
          <div>
            <h2 className="text-[16px] font-semibold text-[var(--ml-on-surface)]">
              {strings.speed}
            </h2>
            <p className="text-[13px] text-[var(--ml-on-surface-variant)] mt-0.5">
              {strings.effectsHint}
            </p>
          </div>
          <span className="text-[28px] leading-[34px] font-semibold text-[var(--ml-primary)] tabular-nums">
            {speed}
          </span>
        </div>
        <MlSlider
          label={strings.speed}
          value={speed}
          min={0}
          max={100}
          onChange={(v) => onSpeedChange(v, false)}
          onCommit={(v) => onSpeedChange(v, true)}
        />
      </MlCard>

      <div className="flex items-baseline justify-between px-1">
        <h2 className="text-[16px] font-semibold text-[var(--ml-primary)]">
          {language === 'en' ? category.labelEn : category.labelIt}
        </h2>
        <span className="text-[13px] text-[var(--ml-on-surface-variant)] tabular-nums">
          {strings.effectsCount(category.effects.length)}
        </span>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-3">
        {category.effects.map((effect) => {
          const effectKey = `${category.id}-${effect.command}-${effect.id}`;
          const isSelected = selectedEffectKey === effectKey;
          const animClass = isSelected
            ? effect.animation === 'strobe'
              ? 'ml-effect-strobe'
              : effect.animation === 'reverse'
                ? 'ml-effect-animate-reverse'
                : 'ml-effect-animate'
            : '';

          return (
            <button
              key={effectKey}
              type="button"
              onClick={() => onSelectEffect(category.id, effect)}
              aria-pressed={isSelected}
              className={`w-full min-h-[60px] px-4 py-3 rounded-[20px] flex items-center gap-3.5 text-left transition-colors duration-150 focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)] cursor-pointer ${
                isSelected
                  ? 'bg-[var(--ml-primary-container)] text-[var(--ml-on-primary-container)]'
                  : 'bg-[var(--ml-surface-container)] text-[var(--ml-on-surface)] hover:bg-[var(--ml-surface-container-high)]'
              }`}
            >
              <span
                className={`w-8 h-8 rounded-full shrink-0 flex items-center justify-center text-[13px] font-semibold tabular-nums ${
                  isSelected
                    ? 'bg-[var(--ml-on-primary-container)] text-[var(--ml-primary-container)]'
                    : 'bg-[var(--ml-surface-container-highest)] text-[var(--ml-on-surface-variant)]'
                }`}
              >
                {effect.id}
              </span>

              <div className="flex-1 min-w-0">
                <div className="text-[15px] leading-[20px] font-semibold truncate">
                  {language === 'en' ? effect.nameEn : effect.nameIt}
                </div>
                <div
                  aria-hidden="true"
                  className={`mt-2 h-2 w-full rounded-full ${animClass}`}
                  style={{
                    backgroundImage: effect.previewGradient,
                    ['--effect-duration' as string]: animDuration,
                  }}
                />
              </div>
            </button>
          );
        })}
      </div>
    </div>
  );
}
