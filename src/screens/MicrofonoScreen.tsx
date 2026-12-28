import React from 'react';
import { Mic, MicOff } from 'lucide-react';
import type { AppStrings } from '../data/i18n';
import type { ExternalMicEqMode } from '../types';
import { MlButton, MlSegmented, MlSlider, MlSwitch } from '../components/Controls';
import { MlCard, MlDivider, MlRow } from '../components/Surfaces';

interface MicrofonoScreenProps {
  strings: AppStrings;
  onPhoneAmplitude: (pct: number) => void;
  onExternalMicToggle: (on: boolean) => void;
  onExternalMicSensitivity: (sensitivity: number) => void;
  onExternalMicEqMode: (mode: ExternalMicEqMode) => void;
}

export function MicrofonoScreen({
  strings,
  onPhoneAmplitude,
  onExternalMicToggle,
  onExternalMicSensitivity,
  onExternalMicEqMode,
}: MicrofonoScreenProps) {
  const [mode, setMode] = React.useState<0 | 1>(0); // 0=Phone, 1=External
  const [listening, setListening] = React.useState(false);
  const [amplitude, setAmplitude] = React.useState(0);
  const [errorMsg, setErrorMsg] = React.useState<string | null>(null);

  const [extEnabled, setExtEnabled] = React.useState(false);
  const [sensitivity, setSensitivity] = React.useState(50);
  const [eqMode, setEqMode] = React.useState<ExternalMicEqMode>(0);

  const streamRef = React.useRef<MediaStream | null>(null);
  const audioCtxRef = React.useRef<AudioContext | null>(null);
  const analyserRef = React.useRef<AnalyserNode | null>(null);
  const rafRef = React.useRef<number | null>(null);
  const lastSendRef = React.useRef(0);
  const onAmpRef = React.useRef(onPhoneAmplitude);
  onAmpRef.current = onPhoneAmplitude;

  const stopMic = React.useCallback(() => {
    if (rafRef.current !== null) {
      cancelAnimationFrame(rafRef.current);
      rafRef.current = null;
    }
    if (streamRef.current) {
      streamRef.current.getTracks().forEach((t) => t.stop());
      streamRef.current = null;
    }
    if (audioCtxRef.current) {
      void audioCtxRef.current.close();
      audioCtxRef.current = null;
    }
    analyserRef.current = null;
    setListening(false);
    setAmplitude(0);
  }, []);

  React.useEffect(() => stopMic, [stopMic]);

  const startMic = async () => {
    setErrorMsg(null);
    if (!navigator.mediaDevices?.getUserMedia) {
      setErrorMsg(strings.micPermissionNeeded);
      return;
    }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const Ctx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      const ctx = new Ctx();
      const source = ctx.createMediaStreamSource(stream);
      const analyser = ctx.createAnalyser();
      analyser.fftSize = 256;
      source.connect(analyser);

      streamRef.current = stream;
      audioCtxRef.current = ctx;
      analyserRef.current = analyser;
      setListening(true);

      const samples = new Uint8Array(analyser.frequencyBinCount);
      const loop = (now: number) => {
        if (!analyserRef.current) return;
        analyserRef.current.getByteTimeDomainData(samples);
        let sum = 0;
        for (let i = 0; i < samples.length; i++) {
          const norm = (samples[i] - 128) / 128;
          sum += norm * norm;
        }
        const rms = Math.sqrt(sum / samples.length);
        const pct = Math.min(100, Math.round(rms * 280));
        setAmplitude(pct);
        if (now - lastSendRef.current > 120) {
          lastSendRef.current = now;
          onAmpRef.current(pct);
        }
        rafRef.current = requestAnimationFrame(loop);
      };
      rafRef.current = requestAnimationFrame(loop);
    } catch {
      setErrorMsg(strings.micPermissionNeeded);
      setListening(false);
    }
  };

  const eqOptions: Array<{ mode: ExternalMicEqMode; label: string }> = [
    { mode: 0, label: strings.micEqEnergic },
    { mode: 1, label: strings.micEqRhythm },
    { mode: 2, label: strings.micEqSpectrum },
    { mode: 3, label: strings.micEqRolling },
  ];

  return (
    <div className="space-y-5 max-w-4xl">
      <MlSegmented
        options={[strings.micPhone, strings.micExternal]}
        selectedIndex={mode}
        onSelect={(idx) => {
          setMode(idx as 0 | 1);
          if (idx === 1 && listening) stopMic();
        }}
      />

      {mode === 0 ? (
        <MlCard className="flex flex-col items-center gap-6 py-10">
          <div className="text-center">
            <h2 className="text-[20px] font-semibold text-[var(--ml-on-surface)]">
              {listening ? strings.micListening : strings.micTapToListen}
            </h2>
            <div className="text-[56px] leading-[60px] font-semibold text-[var(--ml-primary)] tabular-nums mt-3">
              {amplitude}%
            </div>
          </div>

          {/* 11-bar amplitude visualizer matching MicrofonoScreen.kt */}
          <div
            className="w-full max-w-sm h-16 flex items-center justify-center gap-2 px-4"
            aria-hidden="true"
          >
            {Array.from({ length: 11 }, (_, i) => {
              const active = listening && i * 9 <= amplitude;
              return (
                <div
                  key={i}
                  className={`flex-1 rounded-full transition-all duration-100 ${
                    active
                      ? 'bg-[var(--a)] h-full shadow-[0_0_16px_color-mix(in_oklab,var(--c)_55%,transparent)]'
                      : 'bg-white/[0.12] h-2'
                  }`}
                />
              );
            })}
          </div>

          {errorMsg && (
            <p
              role="alert"
              className="text-[14px] text-[var(--ml-error)] text-center max-w-md px-4"
            >
              {errorMsg}
            </p>
          )}

          <MlButton
            variant={listening ? 'danger' : 'filled'}
            onClick={() => (listening ? stopMic() : void startMic())}
            className="min-w-[200px]"
          >
            {listening ? (
              <MicOff className="w-5 h-5" aria-hidden="true" />
            ) : (
              <Mic className="w-5 h-5" aria-hidden="true" />
            )}
            {listening ? strings.micStop : strings.micStart}
          </MlButton>
        </MlCard>
      ) : (
        <MlCard className="space-y-5">
          <MlRow
            title={strings.micExternalOnOff}
            trailing={
              <MlSwitch
                checked={extEnabled}
                label={strings.micExternalOnOff}
                onChange={(val) => {
                  setExtEnabled(val);
                  onExternalMicToggle(val);
                }}
              />
            }
          />

          <MlDivider />

          <div className="px-2">
            <div className="flex items-baseline justify-between mb-1">
              <span className="text-[16px] font-semibold text-[var(--ml-on-surface)]">
                {strings.micSensitivity}
              </span>
              <span className="text-[28px] leading-[34px] font-semibold text-[var(--ml-primary)] tabular-nums">
                {sensitivity}%
              </span>
            </div>
            <MlSlider
              label={strings.micSensitivity}
              value={sensitivity}
              min={0}
              max={100}
              onChange={(v) => setSensitivity(v)}
              onCommit={(v) => onExternalMicSensitivity(v)}
            />
          </div>

          <MlDivider />

          <div className="px-2 space-y-3">
            <h3 className="text-[16px] font-semibold text-[var(--ml-on-surface)]">
              {strings.micEq}
            </h3>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
              {eqOptions.map((opt) => {
                const selected = eqMode === opt.mode;
                return (
                  <button
                    key={opt.mode}
                    type="button"
                    aria-pressed={selected}
                    onClick={() => {
                      setEqMode(opt.mode);
                      onExternalMicEqMode(opt.mode);
                    }}
                    className={`min-h-[48px] px-3 py-2.5 rounded-[16px] border text-[14px] font-semibold transition-colors cursor-pointer ${
                      selected
                        ? 'bg-[var(--ml-primary-container)] border-[color-mix(in_oklab,var(--a)_42%,transparent)] text-[var(--ink)]'
                        : 'bg-white/[0.04] border-[var(--line)] text-[var(--ink)] hover:bg-white/[0.08]'
                    }`}
                  >
                    {opt.label}
                  </button>
                );
              })}
            </div>
          </div>
        </MlCard>
      )}
    </div>
  );
}
