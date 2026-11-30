interface SelectableCardProps {
  title: string;
  description?: string;
  badge?: string;
  selected: boolean;
  onClick: () => void;
  compact?: boolean;
}

export function SelectableCard({
  title,
  description,
  badge,
  selected,
  onClick,
  compact = false,
}: SelectableCardProps) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-pressed={selected}
      className={`w-full text-left rounded-xl border transition-all ${
        compact ? 'p-3' : 'p-4'
      } ${
        selected
          ? 'border-sky-500 bg-sky-50/80 ring-2 ring-sky-500/20 dark:border-sky-400 dark:bg-sky-500/10'
          : 'border-slate-200 bg-white hover:border-sky-300 hover:bg-slate-50 dark:border-slate-800 dark:bg-slate-900/60 dark:hover:border-slate-700 dark:hover:bg-slate-800/60'
      }`}
    >
      <div className="flex items-start justify-between gap-2">
        <div className="space-y-1">
          {badge && (
            <span
              className={`inline-block mono-meta text-[10px] font-semibold ${
                selected
                  ? 'text-sky-600 dark:text-sky-400'
                  : 'text-slate-400 dark:text-slate-500'
              }`}
            >
              {badge}
            </span>
          )}
          <p
            className={`font-semibold ${compact ? 'text-xs' : 'text-sm'} ${
              selected
                ? 'text-sky-950 dark:text-white'
                : 'text-slate-800 dark:text-slate-200'
            }`}
          >
            {title}
          </p>
          {description && (
            <p className="text-xs leading-relaxed text-slate-500 dark:text-slate-400">
              {description}
            </p>
          )}
        </div>

        {/* Indicador visual de seleção */}
        <span
          className={`mt-0.5 flex h-4 w-4 shrink-0 items-center justify-center rounded-full border transition-colors ${
            selected
              ? 'border-sky-600 bg-sky-600 text-white dark:border-sky-400 dark:bg-sky-400 dark:text-slate-950'
              : 'border-slate-300 dark:border-slate-600'
          }`}
        >
          {selected && (
            <svg className="h-2.5 w-2.5" viewBox="0 0 12 12" fill="none">
              <path
                d="M2.5 6L5 8.5L9.5 3.5"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
            </svg>
          )}
        </span>
      </div>
    </button>
  );
}