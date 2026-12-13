import type { ReactNode } from 'react';
import { Link } from 'react-router';
import { DashboardLayout } from './DashboardLayout';

interface SingleStepFormShellProps {
  tag: string;
  title: string;
  subtitle: string;
  backTo?: string;
  backLabel?: string;
  asideTitle: string;
  asideDescription: string;
  asideTips: string[];
  children: ReactNode;
}

export function SingleStepFormShell({
  tag,
  title,
  subtitle,
  backTo = '/dashboard',
  backLabel = 'Voltar ao painel',
  asideTitle,
  asideDescription,
  asideTips,
  children,
}: SingleStepFormShellProps) {
  return (
    <DashboardLayout
      actions={
        <Link
          to={backTo}
          className="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 bg-white px-4 py-2 text-xs font-semibold text-slate-700 transition-colors hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200 dark:hover:bg-slate-700"
        >
          <svg
            className="h-4 w-4"
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
            strokeWidth={2}
          >
            <path strokeLinecap="round" strokeLinejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
          </svg>
          {backLabel}
        </Link>
      }
    >
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
        {/* Card Principal do Formulário (8 colunas no desktop) */}
        <section className="lg:col-span-8 rounded-2xl border border-slate-200 bg-white p-6 sm:p-8 shadow-xs dark:border-slate-800 dark:bg-slate-900">
          <div className="border-b border-slate-100 pb-5 mb-6 dark:border-slate-800">
            <span className="mono-meta text-[11px] font-semibold text-sky-600 dark:text-sky-400">
              {tag}
            </span>
            <h2 className="mt-1 text-xl sm:text-2xl font-bold tracking-tight text-slate-900 dark:text-white">
              {title}
            </h2>
            <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">{subtitle}</p>
          </div>

          {children}
        </section>

        {/* Card Lateral de Apoio (4 colunas no desktop, empilhado no mobile) */}
        <aside className="lg:col-span-4 rounded-2xl border border-sky-200/80 bg-sky-50/60 p-6 dark:border-slate-800 dark:bg-slate-900/70 space-y-4">
          <div className="flex items-center gap-2.5 text-sky-700 dark:text-sky-400">
            <svg
              className="h-5 w-5 shrink-0"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              strokeWidth={2}
            >
              <path
                strokeLinecap="round"
                strokeLinejoin="round"
                d="M11.25 11.25l.041-.02a.75.75 0 011.063.852l-.708 2.836a.75.75 0 001.063.853l.041-.021M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9-3.75h.008v.008H12V8.25z"
              />
            </svg>
            <h3 className="font-bold text-sm text-slate-900 dark:text-white">{asideTitle}</h3>
          </div>

          <p className="text-xs leading-relaxed text-slate-600 dark:text-slate-400">
            {asideDescription}
          </p>

          <ul className="space-y-2.5 pt-2 border-t border-sky-200/60 dark:border-slate-800">
            {asideTips.map((tip) => (
              <li
                key={tip}
                className="flex items-start gap-2 text-xs text-slate-700 dark:text-slate-300"
              >
                <span className="mt-0.5 font-mono font-bold text-sky-600 dark:text-sky-400">
                  →
                </span>
                <span>{tip}</span>
              </li>
            ))}
          </ul>
        </aside>
      </div>
    </DashboardLayout>
  );
}