import React from 'react';
import {
  ArrowLeft,
  Bluetooth,
  HelpCircle,
  Info,
  Languages,
  Palette,
  SlidersHorizontal,
  Smartphone,
} from 'lucide-react';
import type { AppStrings } from '../data/i18n';
import type {
  AppDarkMode,
  AppLanguage,
  AppThemeMode,
  PinSequenceIndex,
  SettingsState,
} from '../types';
import { PIN_SEQUENCES } from '../lib/bleProtocol';
import { FIXED_THEME_SWATCHES } from '../lib/colorMath';
import { MlButton, MlColorDot, MlSegmented, MlSlider, MlSwitch } from '../components/Controls';
import { MlCard, MlDivider, MlRow } from '../components/Surfaces';

type Subpage = 'main' | 'ledStrip' | 'autoConnect' | 'theme' | 'shake' | 'language' | 'help' | 'about';

interface ImpostazioniScreenProps {
  strings: AppStrings;
  settings: SettingsState;
  onUpdateSettings: (patch: Partial<SettingsState>) => void;
  onPinSequenceSend: (index: PinSequenceIndex) => void;
  onPixelsSend: (count: number) => void;
  onShakeTest: () => void;
  onBackToApp: () => void;
}

export function ImpostazioniScreen({
  strings,
  settings,
  onUpdateSettings,
  onPinSequenceSend,
  onPixelsSend,
  onShakeTest,
  onBackToApp,
}: ImpostazioniScreenProps) {
  const [subpage, setSubpage] = React.useState<Subpage>('main');

  const headerBack = () => {
    if (subpage === 'main') onBackToApp();
    else setSubpage('main');
  };

  const titleMap: Record<Subpage, string> = {
    main: strings.settings,
    ledStrip: strings.ledStrip,
    autoConnect: strings.autoConnect,
    theme: strings.theme,
    shake: strings.shake,
    language: strings.language,
    help: strings.instructions,
    about: strings.about,
  };

  const themeModeIndex: number =
    settings.themeMode === 'LIGHTS' ? 0 : settings.themeMode === 'PHONE' ? 1 : 2;
  const darkModeIndex: number =
    settings.darkMode === 'SYSTEM' ? 0 : settings.darkMode === 'LIGHT' ? 1 : 2;

  return (
    <div className="space-y-5 max-w-3xl">
      {subpage !== 'main' && (
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={headerBack}
            aria-label={strings.back}
            className="w-11 h-11 rounded-full flex items-center justify-center bg-[var(--panel)] border border-[var(--line)] hover:bg-white/[0.08] text-[var(--ink)] transition-colors cursor-pointer focus-visible:outline-2 focus-visible:outline-[var(--a)]"
          >
            <ArrowLeft className="w-5 h-5" aria-hidden="true" />
          </button>
          <h2 className="text-[24px] leading-[30px] font-semibold text-[var(--ink)]">
            {titleMap[subpage]}
          </h2>
        </div>
      )}

      {subpage === 'main' && (
        <div className="space-y-5">
          <div>
            <h2 className="text-[16px] font-semibold text-[var(--ml-primary)] px-2 mb-2">
              {strings.ledStrip}
            </h2>
            <MlCard className="p-2">
              <MlRow
                leading={<SlidersHorizontal className="w-5 h-5 text-[var(--ml-on-surface-variant)]" />}
                title={strings.ledStrip}
                subtitle={`${PIN_SEQUENCES[settings.pinSequenceIndex].label} · ${settings.totalPixels} px`}
                onClick={() => setSubpage('ledStrip')}
              />
              <MlDivider />
              <MlRow
                leading={<Bluetooth className="w-5 h-5 text-[var(--ml-on-surface-variant)]" />}
                title={strings.autoConnect}
                subtitle={strings.autoConnectHint}
                onClick={() => setSubpage('autoConnect')}
              />
              <MlDivider />
              <MlRow
                leading={<Smartphone className="w-5 h-5 text-[var(--ml-on-surface-variant)]" />}
                title={strings.shake}
                subtitle={strings.shakeHint}
                onClick={() => setSubpage('shake')}
              />
            </MlCard>
          </div>

          <div>
            <h2 className="text-[16px] font-semibold text-[var(--ml-primary)] px-2 mb-2">
              {strings.appSection}
            </h2>
            <MlCard className="p-2">
              <MlRow
                leading={<Palette className="w-5 h-5 text-[var(--ml-on-surface-variant)]" />}
                title={strings.theme}
                subtitle={`${
                  settings.themeMode === 'LIGHTS'
                    ? strings.themeLights
                    : settings.themeMode === 'PHONE'
                      ? strings.themePhone
                      : strings.themeFixed
                } · ${
                  settings.darkMode === 'SYSTEM'
                    ? strings.modeSystem
                    : settings.darkMode === 'LIGHT'
                      ? strings.modeLight
                      : strings.modeDark
                }`}
                onClick={() => setSubpage('theme')}
              />
              <MlDivider />
              <MlRow
                leading={<Languages className="w-5 h-5 text-[var(--ml-on-surface-variant)]" />}
                title={strings.language}
                subtitle={settings.language === 'it' ? 'Italiano' : 'English'}
                onClick={() => setSubpage('language')}
              />
              <MlDivider />
              <MlRow
                leading={<HelpCircle className="w-5 h-5 text-[var(--ml-on-surface-variant)]" />}
                title={strings.instructions}
                onClick={() => setSubpage('help')}
              />
              <MlDivider />
              <MlRow
                leading={<Info className="w-5 h-5 text-[var(--ml-on-surface-variant)]" />}
                title={strings.about}
                subtitle={`${strings.version} 6.11.15`}
                onClick={() => setSubpage('about')}
              />
            </MlCard>
          </div>
        </div>
      )}

      {subpage === 'ledStrip' && (
        <MlCard className="space-y-6">
          <div className="space-y-3">
            <h3 className="text-[16px] font-semibold">{strings.pinOrder}</h3>
            <div className="grid grid-cols-3 gap-2.5">
              {PIN_SEQUENCES.map((seq, idx) => {
                const active = settings.pinSequenceIndex === idx;
                return (
                  <button
                    key={seq.code}
                    type="button"
                    aria-pressed={active}
                    onClick={() => {
                      const nextIdx = idx as PinSequenceIndex;
                      onUpdateSettings({ pinSequenceIndex: nextIdx });
                      onPinSequenceSend(nextIdx);
                    }}
                    className={`min-h-[48px] px-3 rounded-[16px] border text-[14px] font-semibold tabular-nums transition-colors cursor-pointer ${
                      active
                        ? 'bg-[var(--ml-primary-container)] border-[color-mix(in_oklab,var(--a)_42%,transparent)] text-[var(--ink)]'
                        : 'bg-white/[0.04] border-[var(--line)] text-[var(--ink)] hover:bg-white/[0.08]'
                    }`}
                  >
                    {seq.label}
                  </button>
                );
              })}
            </div>
          </div>

          <MlDivider />

          <div className="space-y-2">
            <div className="flex items-baseline justify-between">
              <h3 className="text-[16px] font-semibold">{strings.totalPixels}</h3>
              <span className="text-[28px] leading-[34px] font-semibold text-[var(--ml-primary)] tabular-nums">
                {settings.totalPixels}
              </span>
            </div>
            <MlSlider
              label={strings.totalPixels}
              min={1}
              max={1024}
              value={settings.totalPixels}
              onChange={(val) => onUpdateSettings({ totalPixels: val })}
              onCommit={(val) => onPixelsSend(val)}
            />
            <div className="flex items-center gap-3 pt-1">
              <input
                type="number"
                min={1}
                max={1024}
                aria-label={strings.totalPixels}
                value={settings.totalPixels}
                onChange={(e) => {
                  const v = Math.max(1, Math.min(1024, Number(e.target.value) || 1));
                  onUpdateSettings({ totalPixels: v });
                }}
                onBlur={() => onPixelsSend(settings.totalPixels)}
                className="w-28 h-11 px-3 rounded-[16px] bg-white/[0.06] border border-[var(--line)] text-[var(--ink)] font-semibold tabular-nums focus-visible:outline-2 focus-visible:outline-[var(--a)]"
              />
              <span className="text-[13px] text-[var(--ml-on-surface-variant)]">1 – 1024</span>
            </div>
          </div>
        </MlCard>
      )}

      {subpage === 'autoConnect' && (
        <MlCard>
          <MlRow
            title={strings.autoConnect}
            subtitle={strings.autoConnectHint}
            trailing={
              <MlSwitch
                checked={settings.autoConnect}
                label={strings.autoConnect}
                onChange={(autoConnect) => onUpdateSettings({ autoConnect })}
              />
            }
          />
        </MlCard>
      )}

      {subpage === 'theme' && (
        <MlCard className="space-y-6">
          <div className="space-y-3">
            <h3 className="text-[16px] font-semibold">{strings.theme}</h3>
            <MlSegmented
              options={[strings.themeLights, strings.themePhone, strings.themeFixed]}
              selectedIndex={themeModeIndex}
              onSelect={(idx) => {
                const map: AppThemeMode[] = ['LIGHTS', 'PHONE', 'FIXED'];
                onUpdateSettings({ themeMode: map[idx] });
              }}
            />
            <p className="text-[13px] text-[var(--ml-on-surface-variant)] px-1">
              {settings.themeMode === 'LIGHTS'
                ? strings.themeLightsHint
                : settings.themeMode === 'PHONE'
                  ? strings.themePhoneHint
                  : strings.fixedColor}
            </p>
          </div>

          {settings.themeMode === 'FIXED' && (
            <div className="flex flex-wrap items-center gap-1.5">
              {FIXED_THEME_SWATCHES.map((hex) => (
                <MlColorDot
                  key={hex}
                  color={hex}
                  label={hex}
                  selected={settings.fixedSeedHex.toUpperCase() === hex}
                  onClick={() => onUpdateSettings({ fixedSeedHex: hex })}
                />
              ))}
            </div>
          )}

          <MlDivider />

          <div className="space-y-3">
            <h3 className="text-[16px] font-semibold">{strings.modeDark} / {strings.modeLight}</h3>
            <MlSegmented
              options={[strings.modeSystem, strings.modeLight, strings.modeDark]}
              selectedIndex={darkModeIndex}
              onSelect={(idx) => {
                const map: AppDarkMode[] = ['SYSTEM', 'LIGHT', 'DARK'];
                onUpdateSettings({ darkMode: map[idx] });
              }}
            />
          </div>
        </MlCard>
      )}

      {subpage === 'shake' && (
        <MlCard className="space-y-4">
          <MlRow
            title={strings.shake}
            subtitle={strings.shakeHint}
            trailing={
              <MlSwitch
                checked={settings.shakeEnabled}
                label={strings.shake}
                onChange={(shakeEnabled) => onUpdateSettings({ shakeEnabled })}
              />
            }
          />
          <MlDivider />
          <div className="px-2 pt-1">
            <MlButton variant="tonal" onClick={onShakeTest}>
              {strings.shakeTest}
            </MlButton>
          </div>
        </MlCard>
      )}

      {subpage === 'language' && (
        <MlCard>
          <MlSegmented
            options={['Italiano', 'English']}
            selectedIndex={settings.language === 'it' ? 0 : 1}
            onSelect={(idx) => {
              const language: AppLanguage = idx === 0 ? 'it' : 'en';
              onUpdateSettings({ language });
            }}
          />
        </MlCard>
      )}

      {subpage === 'help' && (
        <div className="space-y-4">
          {strings.helpSections.map((section) => (
            <MlCard key={section.title} className="space-y-2.5">
              <h3 className="text-[16px] font-semibold text-[var(--ml-primary)]">
                {section.title}
              </h3>
              <ul className="space-y-1.5 text-[15px] text-[var(--ml-on-surface)] leading-relaxed">
                {section.items.map((item) => (
                  <li key={item} className="flex gap-2.5">
                    <span className="text-[var(--ml-primary)]" aria-hidden="true">·</span>
                    <span>{item}</span>
                  </li>
                ))}
              </ul>
            </MlCard>
          ))}
        </div>
      )}

      {subpage === 'about' && (
        <MlCard className="space-y-4">
          <MlRow title={strings.appName} subtitle={`${strings.version} 6.11.15`} />
          <MlDivider />
          <p className="px-4 text-[14px] text-[var(--ml-on-surface-variant)] leading-relaxed">
            {strings.privacyNote}
          </p>
          <p className="px-4 text-[14px] text-[var(--ml-on-surface-variant)] leading-relaxed">
            {strings.fontLicenseNote}
          </p>
        </MlCard>
      )}
    </div>
  );
}
