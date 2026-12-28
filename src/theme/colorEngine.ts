import {
  argbFromHex,
  Hct,
  hexFromArgb,
  MaterialDynamicColors,
  SchemeNeutral,
  SchemeTonalSpot,
} from '@material/material-color-utilities';
import type { AppDarkMode, AppThemeMode } from '../types';
import { FALLBACK_SEED_HEX, normalizeHex } from '../lib/colorMath';

const LOW_CHROMA_THRESHOLD = 12.0;

/** Exact fallback dark overrides from OpenMagicLantern Color.kt */
const FALLBACK_DARK_OVERRIDES: Record<string, string> = {
  '--ml-background': '#0F1513',
  '--ml-on-background': '#DEE4E0',
  '--ml-surface': '#0F1513',
  '--ml-on-surface': '#DEE4E0',
  '--ml-surface-variant': '#3F4945',
  '--ml-on-surface-variant': '#BEC9C4',
  '--ml-surface-container': '#1B211F',
  '--ml-surface-container-high': '#252B29',
  '--ml-primary': '#5BDBB8',
  '--ml-on-primary': '#00382B',
  '--ml-primary-container': '#005140',
  '--ml-on-primary-container': '#7AF8D3',
  '--ml-outline': '#89938F',
  '--ml-outline-variant': '#3F4945',
};

export function resolveIsDark(darkMode: AppDarkMode): boolean {
  if (darkMode === 'DARK') return true;
  if (darkMode === 'LIGHT') return false;
  if (typeof window !== 'undefined' && window.matchMedia) {
    return window.matchMedia('(prefers-color-scheme: dark)').matches;
  }
  return true;
}

export function computeThemeVars(
  themeMode: AppThemeMode,
  darkMode: AppDarkMode,
  lightSeedHex: string,
  fixedSeedHex: string
): { vars: Record<string, string>; isDark: boolean } {
  const isDark = resolveIsDark(darkMode);
  const rawSeed =
    themeMode === 'FIXED'
      ? normalizeHex(fixedSeedHex) ?? FALLBACK_SEED_HEX
      : normalizeHex(lightSeedHex) ?? FALLBACK_SEED_HEX;

  const seedArgb = argbFromHex(rawSeed);
  const seedHct = Hct.fromInt(seedArgb);
  const useFallback =
    themeMode !== 'PHONE' && seedHct.chroma < LOW_CHROMA_THRESHOLD;
  const effectiveSeedHex = useFallback ? FALLBACK_SEED_HEX : rawSeed;
  const effectiveHct = Hct.fromInt(argbFromHex(effectiveSeedHex));

  const scheme =
    themeMode === 'PHONE'
      ? new SchemeNeutral(Hct.fromInt(argbFromHex('#607D8B')), isDark, 0.0)
      : new SchemeTonalSpot(effectiveHct, isDark, 0.0);

  const vars: Record<string, string> = {
    '--ml-primary': hexFromArgb(MaterialDynamicColors.primary.getArgb(scheme)),
    '--ml-on-primary': hexFromArgb(MaterialDynamicColors.onPrimary.getArgb(scheme)),
    '--ml-primary-container': hexFromArgb(
      MaterialDynamicColors.primaryContainer.getArgb(scheme)
    ),
    '--ml-on-primary-container': hexFromArgb(
      MaterialDynamicColors.onPrimaryContainer.getArgb(scheme)
    ),
    '--ml-secondary': hexFromArgb(MaterialDynamicColors.secondary.getArgb(scheme)),
    '--ml-on-secondary': hexFromArgb(MaterialDynamicColors.onSecondary.getArgb(scheme)),
    '--ml-secondary-container': hexFromArgb(
      MaterialDynamicColors.secondaryContainer.getArgb(scheme)
    ),
    '--ml-on-secondary-container': hexFromArgb(
      MaterialDynamicColors.onSecondaryContainer.getArgb(scheme)
    ),
    '--ml-tertiary': hexFromArgb(MaterialDynamicColors.tertiary.getArgb(scheme)),
    '--ml-on-tertiary': hexFromArgb(MaterialDynamicColors.onTertiary.getArgb(scheme)),
    '--ml-tertiary-container': hexFromArgb(
      MaterialDynamicColors.tertiaryContainer.getArgb(scheme)
    ),
    '--ml-on-tertiary-container': hexFromArgb(
      MaterialDynamicColors.onTertiaryContainer.getArgb(scheme)
    ),
    '--ml-background': hexFromArgb(MaterialDynamicColors.background.getArgb(scheme)),
    '--ml-on-background': hexFromArgb(
      MaterialDynamicColors.onBackground.getArgb(scheme)
    ),
    '--ml-surface': hexFromArgb(MaterialDynamicColors.surface.getArgb(scheme)),
    '--ml-on-surface': hexFromArgb(MaterialDynamicColors.onSurface.getArgb(scheme)),
    '--ml-surface-variant': hexFromArgb(
      MaterialDynamicColors.surfaceVariant.getArgb(scheme)
    ),
    '--ml-on-surface-variant': hexFromArgb(
      MaterialDynamicColors.onSurfaceVariant.getArgb(scheme)
    ),
    '--ml-surface-container-lowest': hexFromArgb(
      MaterialDynamicColors.surfaceContainerLowest.getArgb(scheme)
    ),
    '--ml-surface-container-low': hexFromArgb(
      MaterialDynamicColors.surfaceContainerLow.getArgb(scheme)
    ),
    '--ml-surface-container': hexFromArgb(
      MaterialDynamicColors.surfaceContainer.getArgb(scheme)
    ),
    '--ml-surface-container-high': hexFromArgb(
      MaterialDynamicColors.surfaceContainerHigh.getArgb(scheme)
    ),
    '--ml-surface-container-highest': hexFromArgb(
      MaterialDynamicColors.surfaceContainerHighest.getArgb(scheme)
    ),
    '--ml-outline': hexFromArgb(MaterialDynamicColors.outline.getArgb(scheme)),
    '--ml-outline-variant': hexFromArgb(
      MaterialDynamicColors.outlineVariant.getArgb(scheme)
    ),
    '--ml-error': hexFromArgb(MaterialDynamicColors.error.getArgb(scheme)),
    '--ml-on-error': hexFromArgb(MaterialDynamicColors.onError.getArgb(scheme)),
    '--ml-error-container': hexFromArgb(
      MaterialDynamicColors.errorContainer.getArgb(scheme)
    ),
    '--ml-on-error-container': hexFromArgb(
      MaterialDynamicColors.onErrorContainer.getArgb(scheme)
    ),
  };

  if (
    isDark &&
    themeMode !== 'PHONE' &&
    effectiveSeedHex.toUpperCase() === FALLBACK_SEED_HEX.toUpperCase()
  ) {
    Object.assign(vars, FALLBACK_DARK_OVERRIDES);
  }

  return { vars, isDark };
}

export function applyThemeToDocument(
  themeMode: AppThemeMode,
  darkMode: AppDarkMode,
  lightSeedHex: string,
  fixedSeedHex: string
): boolean {
  const { vars, isDark } = computeThemeVars(
    themeMode,
    darkMode,
    lightSeedHex,
    fixedSeedHex
  );
  const root = document.documentElement;
  root.classList.toggle('dark', isDark);
  for (const [key, value] of Object.entries(vars)) {
    root.style.setProperty(key, value);
  }
  const metaTheme = document.querySelector('meta[name="theme-color"]');
  if (metaTheme) {
    metaTheme.setAttribute('content', vars['--ml-background']);
  }
  return isDark;
}
