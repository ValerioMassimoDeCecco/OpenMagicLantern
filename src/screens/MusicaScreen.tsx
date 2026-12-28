import React from 'react';
import {
  Music,
  Pause,
  Play,
  Repeat,
  Repeat1,
  Shuffle,
  SkipBack,
  SkipForward,
  Upload,
} from 'lucide-react';
import { BUNDLED_TRACKS } from '../data/bundledMusic';
import type { AppStrings } from '../data/i18n';
import type { AudioTrack, RepeatMode } from '../types';
import { MlButton, MlSlider } from '../components/Controls';
import { MlCard, MlDivider } from '../components/Surfaces';

interface MusicaScreenProps {
  strings: AppStrings;
  onMusicAmplitude: (amplitudePct: number, colorHex: string) => void;
}

const MUSIC_PALETTE = [
  '#FF0000',
  '#00FF00',
  '#0000FF',
  '#FFFF00',
  '#FF00FF',
  '#00FFFF',
  '#00FFCF',
];

function formatTime(sec: number): string {
  if (!Number.isFinite(sec) || sec < 0) return '0:00';
  const m = Math.floor(sec / 60);
  const s = Math.floor(sec % 60);
  return `${m}:${String(s).padStart(2, '0')}`;
}

export function MusicaScreen({ strings, onMusicAmplitude }: MusicaScreenProps) {
  const [localTracks, setLocalTracks] = React.useState<AudioTrack[]>([]);
  const [currentIndex, setCurrentIndex] = React.useState<number>(0);
  const [isPlaying, setIsPlaying] = React.useState(false);
  const [currentTime, setCurrentTime] = React.useState(0);
  const [duration, setDuration] = React.useState(0);
  const [repeatMode, setRepeatMode] = React.useState<RepeatMode>('sequential');
  const [bars, setBars] = React.useState<number[]>(Array(12).fill(8));
  const [amplitudePct, setAmplitudePct] = React.useState(0);

  const audioRef = React.useRef<HTMLAudioElement | null>(null);
  const fileInputRef = React.useRef<HTMLInputElement | null>(null);
  const audioCtxRef = React.useRef<AudioContext | null>(null);
  const analyserRef = React.useRef<AnalyserNode | null>(null);
  const sourceNodeRef = React.useRef<MediaElementAudioSourceNode | null>(null);
  const rafRef = React.useRef<number | null>(null);
  const colorIdxRef = React.useRef(0);
  const lastSendRef = React.useRef(0);
  const onAmpRef = React.useRef(onMusicAmplitude);
  onAmpRef.current = onMusicAmplitude;

  const allTracks = React.useMemo(
    () => [...localTracks, ...BUNDLED_TRACKS],
    [localTracks]
  );
  const activeTrack = allTracks[currentIndex] ?? null;

  const ensureAudioGraph = React.useCallback(() => {
    const audio = audioRef.current;
    if (!audio) return;
    if (!audioCtxRef.current) {
      const Ctx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      if (!Ctx) return;
      const ctx = new Ctx();
      const analyser = ctx.createAnalyser();
      analyser.fftSize = 64;
      analyser.smoothingTimeConstant = 0.78;
      const src = ctx.createMediaElementSource(audio);
      src.connect(analyser);
      analyser.connect(ctx.destination);
      audioCtxRef.current = ctx;
      analyserRef.current = analyser;
      sourceNodeRef.current = src;
    }
    if (audioCtxRef.current?.state === 'suspended') {
      void audioCtxRef.current.resume();
    }
  }, []);

  React.useEffect(() => {
    if (!isPlaying) {
      if (rafRef.current !== null) {
        cancelAnimationFrame(rafRef.current);
        rafRef.current = null;
      }
      setBars(Array(12).fill(8));
      setAmplitudePct(0);
      return;
    }

    const data = new Uint8Array(32);
    const loop = (now: number) => {
      const analyser = analyserRef.current;
      if (analyser) {
        analyser.getByteFrequencyData(data);
        const nextBars = Array.from({ length: 12 }, (_, i) => {
          const val = data[i * 2] ?? 0;
          return Math.max(8, Math.round((val / 255) * 100));
        });
        setBars(nextBars);

        const avg = nextBars.reduce((s, v) => s + v, 0) / nextBars.length;
        const pct = Math.min(100, Math.round(avg));
        setAmplitudePct(pct);

        if (now - lastSendRef.current > 120) {
          lastSendRef.current = now;
          if (pct > 68) {
            colorIdxRef.current = (colorIdxRef.current + 1) % MUSIC_PALETTE.length;
          }
          onAmpRef.current(pct, MUSIC_PALETTE[colorIdxRef.current]);
        }
      }
      rafRef.current = requestAnimationFrame(loop);
    };
    rafRef.current = requestAnimationFrame(loop);

    return () => {
      if (rafRef.current !== null) cancelAnimationFrame(rafRef.current);
    };
  }, [isPlaying]);

  React.useEffect(() => {
    return () => {
      localTracks.forEach((t) => {
        if (t.source === 'local') URL.revokeObjectURL(t.url);
      });
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const playTrackAt = (index: number) => {
    const safeIdx = ((index % allTracks.length) + allTracks.length) % allTracks.length;
    setCurrentIndex(safeIdx);
    const audio = audioRef.current;
    if (!audio) return;
    ensureAudioGraph();
    const track = allTracks[safeIdx];
    if (!track) return;
    if (audio.src !== new URL(track.url, window.location.origin).href) {
      audio.src = track.url;
    }
    audio
      .play()
      .then(() => setIsPlaying(true))
      .catch(() => setIsPlaying(false));
  };

  const togglePlay = () => {
    const audio = audioRef.current;
    if (!audio || !activeTrack) return;
    ensureAudioGraph();
    if (isPlaying) {
      audio.pause();
      setIsPlaying(false);
    } else {
      if (!audio.src) {
        audio.src = activeTrack.url;
      }
      audio
        .play()
        .then(() => setIsPlaying(true))
        .catch(() => setIsPlaying(false));
    }
  };

  const handleNext = () => {
    if (allTracks.length === 0) return;
    if (repeatMode === 'shuffle' && allTracks.length > 1) {
      let next = currentIndex;
      while (next === currentIndex) {
        next = Math.floor(Math.random() * allTracks.length);
      }
      playTrackAt(next);
    } else {
      playTrackAt(currentIndex + 1);
    }
  };

  const handlePrev = () => {
    if (allTracks.length === 0) return;
    if (currentTime > 3 && audioRef.current) {
      audioRef.current.currentTime = 0;
      setCurrentTime(0);
    } else {
      playTrackAt(currentIndex - 1);
    }
  };

  const handleEnded = () => {
    if (repeatMode === 'loop') {
      playTrackAt(currentIndex);
    } else {
      handleNext();
    }
  };

  const cycleRepeat = () => {
    setRepeatMode((prev) =>
      prev === 'sequential' ? 'loop' : prev === 'loop' ? 'shuffle' : 'sequential'
    );
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files ?? []);
    if (files.length === 0) return;
    const added: AudioTrack[] = files.map((file) => ({
      id: `local-${file.name}-${file.lastModified}`,
      title: file.name.replace(/\.[^/.]+$/, ''),
      artist: strings.localTracks,
      url: URL.createObjectURL(file),
      source: 'local',
    }));
    setLocalTracks((prev) => [...added, ...prev]);
    setCurrentIndex(0);
    e.target.value = '';
  };

  const repeatLabel =
    repeatMode === 'loop'
      ? strings.repeatOne
      : repeatMode === 'shuffle'
        ? strings.repeatShuffle
        : strings.repeatSequential;

  const RepeatIcon =
    repeatMode === 'loop' ? Repeat1 : repeatMode === 'shuffle' ? Shuffle : Repeat;

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-start">
      <audio
        ref={audioRef}
        src={activeTrack?.url}
        preload="metadata"
        onTimeUpdate={(e) => setCurrentTime(e.currentTarget.currentTime)}
        onLoadedMetadata={(e) => setDuration(e.currentTarget.duration || 0)}
        onEnded={handleEnded}
        onPause={() => setIsPlaying(false)}
        onPlay={() => setIsPlaying(true)}
      />

      <input
        ref={fileInputRef}
        type="file"
        accept="audio/*"
        multiple
        onChange={handleFileChange}
        className="hidden"
      />

      {/* Now Playing card */}
      <MlCard className="lg:col-span-5 flex flex-col gap-6">
        <div className="flex items-end justify-center gap-1.5 h-28 px-2" aria-hidden="true">
          {bars.map((height, i) => (
            <div
              key={i}
              className="flex-1 max-w-[14px] rounded-full bg-[var(--a)] transition-[height,opacity] duration-100"
              style={{
                height: `${Math.max(10, height)}%`,
                opacity: isPlaying ? 0.4 + (height / 100) * 0.6 : 0.22,
                boxShadow: isPlaying ? '0 0 14px color-mix(in oklab, var(--c) 50%, transparent)' : 'none',
              }}
            />
          ))}
        </div>

        <div className="text-center">
          <h2 className="text-[22px] leading-[28px] font-semibold text-[var(--ml-on-surface)] truncate">
            {activeTrack?.title ?? strings.noMusicSelected}
          </h2>
          <p className="text-[14px] text-[var(--ml-on-surface-variant)] mt-1 tabular-nums">
            {activeTrack?.artist ?? ''}
            {isPlaying ? ` · ${amplitudePct}%` : ''}
          </p>
        </div>

        <div className="space-y-1">
          <MlSlider
            label={activeTrack?.title ?? strings.tabMusic}
            value={duration > 0 ? Math.min(currentTime, duration) : 0}
            min={0}
            max={duration > 0 ? duration : 100}
            step={0.5}
            onChange={(v) => {
              setCurrentTime(v);
              if (audioRef.current) audioRef.current.currentTime = v;
            }}
          />
          <div className="flex justify-between text-[13px] text-[var(--ml-on-surface-variant)] tabular-nums px-1">
            <span>{formatTime(currentTime)}</span>
            <span>{formatTime(duration)}</span>
          </div>
        </div>

        <div className="flex items-center justify-center gap-2 sm:gap-4">
          <button
            type="button"
            onClick={cycleRepeat}
            aria-label={repeatLabel}
            title={repeatLabel}
            className="w-11 h-11 rounded-full flex items-center justify-center text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)] hover:text-[var(--ml-primary)] transition-colors cursor-pointer"
          >
            <RepeatIcon className="w-5 h-5" aria-hidden="true" />
          </button>

          <button
            type="button"
            onClick={handlePrev}
            aria-label={strings.previous}
            className="w-12 h-12 rounded-full flex items-center justify-center text-[var(--ml-on-surface)] hover:bg-[var(--ml-surface-container-high)] transition-colors cursor-pointer"
          >
            <SkipBack className="w-6 h-6" aria-hidden="true" />
          </button>

          <button
            type="button"
            onClick={togglePlay}
            aria-label={isPlaying ? strings.pause : strings.play}
            className="w-16 h-16 rounded-full flex items-center justify-center bg-[#F5F4FA] text-[#09090E] shadow-[0_0_28px_color-mix(in_oklab,var(--c)_45%,transparent)] hover:brightness-95 active:scale-95 transition-all cursor-pointer"
          >
            {isPlaying ? (
              <Pause className="w-7 h-7" aria-hidden="true" />
            ) : (
              <Play className="w-7 h-7 translate-x-0.5" aria-hidden="true" />
            )}
          </button>

          <button
            type="button"
            onClick={handleNext}
            aria-label={strings.next}
            className="w-12 h-12 rounded-full flex items-center justify-center text-[var(--ml-on-surface)] hover:bg-[var(--ml-surface-container-high)] transition-colors cursor-pointer"
          >
            <SkipForward className="w-6 h-6" aria-hidden="true" />
          </button>

          <button
            type="button"
            onClick={() => fileInputRef.current?.click()}
            aria-label={strings.chooseTracks}
            title={strings.chooseTracks}
            className="w-11 h-11 rounded-full flex items-center justify-center text-[var(--ml-on-surface-variant)] hover:bg-[var(--ml-surface-container-high)] hover:text-[var(--ml-primary)] transition-colors cursor-pointer"
          >
            <Upload className="w-5 h-5" aria-hidden="true" />
          </button>
        </div>

        <div className="pt-1 flex justify-center">
          <MlButton
            variant="tonal"
            onClick={() => fileInputRef.current?.click()}
          >
            <Upload className="w-4 h-4" aria-hidden="true" />
            {strings.chooseTracks}
          </MlButton>
        </div>
      </MlCard>

      {/* Track List card */}
      <MlCard className="lg:col-span-7">
        <div className="flex items-baseline justify-between mb-3 px-2">
          <h3 className="text-[16px] font-semibold text-[var(--ml-on-surface)]">
            {strings.bundledLibrary}
          </h3>
          <span className="text-[13px] text-[var(--ml-on-surface-variant)] tabular-nums">
            {allTracks.length}
          </span>
        </div>

        <div className="space-y-1">
          {allTracks.map((track, idx) => {
            const active = idx === currentIndex;
            return (
              <React.Fragment key={track.id}>
                <button
                  type="button"
                  onClick={() => playTrackAt(idx)}
                  className={`w-full min-h-[56px] px-4 py-2.5 rounded-[18px] border flex items-center gap-3.5 text-left transition-colors cursor-pointer ${
                    active
                      ? 'bg-[var(--ml-primary-container)] border-[color-mix(in_oklab,var(--a)_42%,transparent)] text-[var(--ink)]'
                      : 'border-transparent hover:bg-white/[0.05] text-[var(--ink)]'
                  }`}
                >
                  <span
                    className={`w-9 h-9 rounded-full shrink-0 flex items-center justify-center ${
                      active
                        ? 'bg-[#F5F4FA] text-[#09090E]'
                        : 'bg-white/[0.08] text-[var(--mute)]'
                    }`}
                  >
                    {active && isPlaying ? (
                      <Pause className="w-4 h-4" aria-hidden="true" />
                    ) : (
                      <Music className="w-4 h-4" aria-hidden="true" />
                    )}
                  </span>

                  <div className="flex-1 min-w-0">
                    <div className="text-[15px] font-semibold truncate">
                      {track.title}
                    </div>
                    <div
                      className={`text-[13px] truncate ${
                        active
                          ? 'opacity-80'
                          : 'text-[var(--ml-on-surface-variant)]'
                      }`}
                    >
                      {track.artist}
                    </div>
                  </div>
                </button>
                {idx < allTracks.length - 1 && !active && <MlDivider />}
              </React.Fragment>
            );
          })}
        </div>
      </MlCard>
    </div>
  );
}
