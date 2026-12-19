import type { ReactNode } from 'react';

interface StatCardProps {
  label: string;
  value: string | number;
  meta?: string;
  icon: ReactNode;
  accent?: 'sky' | 'emerald' | 'amber' | 'slate';
}

export function StatCard({ label, value, meta, icon, accent = 'sky' }: StatCardProps) {
  const accentStyles = {
    sky: 'bg-sky-50 text-sky-600 dark:bg-sky-500/10 dark:text-sky-400',
    emerald: 'bg-emerald-50 text-emerald-600 dark:bg-emerald-500/10 dark:text-emerald-400',
    amber: 'bg-amber-50 text-amber-600 dark:bg-amber-500/10 dark:text-amber-400',
    slate: 'bg-slate-100 text-slate-600 dark:bg-slate-800 dark:text-slate-300',
  };

  return (
    <article className="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs transition-colors dark:border-slate-800 dark:bg-slate-900">
      <div className="flex items-start justify-between gap-3">
        <span className="mono-meta text-[11px] font-semibold text-slate-500 dark:text-slate-400">
          {label}
        </span>
        <div className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-xl ${accentStyles[accent]}`}>
          {icon}
        </div>
      </div>

      <div className="mt-3 flex items-baseline justify-between gap-2">
        <p className="mono-meta text-2xl sm:text-3xl font-bold tracking-tight text-slate-900 dark:text-white">
          {value}
        </p>
        {meta && (
          <span className="mono-meta text-[10px] font-medium text-slate-400 dark:text-slate-500">
            {meta}
          </span>
        )}
      </div>
    </article>
  );
}