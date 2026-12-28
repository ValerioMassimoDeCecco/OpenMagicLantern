import React from 'react';
import { Clock } from 'lucide-react';
import type { AppStrings } from '../data/i18n';
import type { TimingSchedule } from '../types';
import { MlButton, MlDayChip, MlSwitch } from '../components/Controls';
import { MlCard, MlDivider } from '../components/Surfaces';

interface TimerScreenProps {
  strings: AppStrings;
  timerOn: TimingSchedule;
  timerOff: TimingSchedule;
  onUpdateTimerOn: (next: TimingSchedule) => void;
  onUpdateTimerOff: (next: TimingSchedule) => void;
  onSyncSystemTime: () => void;
}

function ScheduleCard({
  title,
  schedule,
  strings,
  onChange,
}: {
  title: string;
  schedule: TimingSchedule;
  strings: AppStrings;
  onChange: (next: TimingSchedule) => void;
}) {
  const pad = (n: number) => String(n).padStart(2, '0');

  const updateHour = (raw: string) => {
    const val = Math.max(0, Math.min(23, Number(raw.replace(/\D/g, '')) || 0));
    onChange({ ...schedule, hour: val });
  };

  const updateMinute = (raw: string) => {
    const val = Math.max(0, Math.min(59, Number(raw.replace(/\D/g, '')) || 0));
    onChange({ ...schedule, minute: val });
  };

  const toggleDay = (index: number) => {
    const nextDays = [...schedule.days];
    nextDays[index] = !nextDays[index];
    onChange({ ...schedule, days: nextDays });
  };

  return (
    <MlCard className="space-y-5">
      <div className="flex items-center justify-between gap-4">
        <h2 className="text-[18px] font-semibold text-[var(--ml-on-surface)]">
          {title}
        </h2>
        <MlSwitch
          checked={schedule.enabled}
          label={title}
          onChange={(enabled) => onChange({ ...schedule, enabled })}
        />
      </div>

      <MlDivider />

      <div className="flex items-center justify-center gap-2 py-2">
        <label className="sr-only" htmlFor={`${title}-hour`}>
          {strings.time}
        </label>
        <input
          id={`${title}-hour`}
          type="number"
          min={0}
          max={23}
          value={pad(schedule.hour)}
          onChange={(e) => updateHour(e.target.value)}
          className="w-24 h-20 text-center rounded-[20px] bg-[var(--ml-surface-container-high)] text-[var(--ml-on-surface)] text-[44px] leading-none font-semibold tabular-nums focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)]"
        />
        <span className="text-[44px] leading-none font-semibold text-[var(--ml-on-surface-variant)] select-none">
          :
        </span>
        <label className="sr-only" htmlFor={`${title}-min`}>
          {strings.time}
        </label>
        <input
          id={`${title}-min`}
          type="number"
          min={0}
          max={59}
          value={pad(schedule.minute)}
          onChange={(e) => updateMinute(e.target.value)}
          className="w-24 h-20 text-center rounded-[20px] bg-[var(--ml-surface-container-high)] text-[var(--ml-on-surface)] text-[44px] leading-none font-semibold tabular-nums focus-visible:outline-2 focus-visible:outline-[var(--ml-primary)]"
        />
      </div>

      <div className="space-y-2.5">
        <div className="text-[13px] font-semibold text-[var(--ml-on-surface-variant)]">
          {strings.repeat}
        </div>
        <div className="flex items-center justify-between gap-1">
          {strings.daysShort.map((shortLabel, idx) => (
            <MlDayChip
              key={`${title}-${idx}`}
              shortLabel={shortLabel}
              fullName={strings.daysFull[idx]}
              selected={schedule.days[idx]}
              onClick={() => toggleDay(idx)}
            />
          ))}
        </div>
      </div>
    </MlCard>
  );
}

export function TimerScreen({
  strings,
  timerOn,
  timerOff,
  onUpdateTimerOn,
  onUpdateTimerOff,
  onSyncSystemTime,
}: TimerScreenProps) {
  const [notice, setNotice] = React.useState<string | null>(null);

  const handleSync = () => {
    onSyncSystemTime();
    setNotice(strings.timeSynced);
    window.setTimeout(() => setNotice(null), 2500);
  };

  return (
    <div className="space-y-5 max-w-4xl mx-auto">
      <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
        <ScheduleCard
          title={strings.timerOn}
          schedule={timerOn}
          strings={strings}
          onChange={onUpdateTimerOn}
        />
        <ScheduleCard
          title={strings.timerOff}
          schedule={timerOff}
          strings={strings}
          onChange={onUpdateTimerOff}
        />
      </div>

      <div className="flex flex-wrap items-center justify-between gap-3 px-1">
        <span className="text-[14px] text-[var(--ml-primary)] font-semibold min-h-[20px]">
          {notice ?? ''}
        </span>
        <MlButton variant="tonal" onClick={handleSync}>
          <Clock className="w-4 h-4" aria-hidden="true" />
          {strings.syncTime}
        </MlButton>
      </div>
    </div>
  );
}
