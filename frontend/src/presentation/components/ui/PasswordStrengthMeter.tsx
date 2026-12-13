interface PasswordStrengthMeterProps {
  password: string;
}

interface StrengthEvaluation {
  score: number; // 0 a 4
  label: string;
  barColor: string;
  textColor: string;
  hasMinLength: boolean;
  hasLetterAndNumber: boolean;
}

function evaluatePassword(password: string): StrengthEvaluation {
  const hasMinLength = password.length >= 8 && password.length <= 72;
  const hasLetter = /[A-Za-z]/.test(password);
  const hasNumber = /\d/.test(password);
  const hasLetterAndNumber = hasLetter && hasNumber;
  const hasMixedCase = /[a-z]/.test(password) && /[A-Z]/.test(password);
  const hasSpecial = /[^A-Za-z0-9]/.test(password);

  if (!password) {
    return {
      score: 0,
      label: 'Aguardando senha',
      barColor: 'bg-slate-200 dark:bg-slate-800',
      textColor: 'text-slate-400 dark:text-slate-500',
      hasMinLength: false,
      hasLetterAndNumber: false,
    };
  }

  let score = 1;
  if (hasMinLength && hasLetterAndNumber) score = 2;
  if (score === 2 && (hasMixedCase || hasSpecial || password.length >= 12)) score = 3;
  if (score === 3 && hasMixedCase && hasSpecial && password.length >= 10) score = 4;

  const levels: Record<number, { label: string; barColor: string; textColor: string }> = {
    1: {
      label: 'Fraca • Fora do padrão',
      barColor: 'bg-red-500',
      textColor: 'text-red-600 dark:text-red-400',
    },
    2: {
      label: 'Razoável • Atende ao mínimo',
      barColor: 'bg-amber-500',
      textColor: 'text-amber-600 dark:text-amber-400',
    },
    3: {
      label: 'Boa • Segura',
      barColor: 'bg-sky-500',
      textColor: 'text-sky-600 dark:text-sky-400',
    },
    4: {
      label: 'Forte • Excelente',
      barColor: 'bg-emerald-500',
      textColor: 'text-emerald-600 dark:text-emerald-400',
    },
  };

  return {
    score,
    ...levels[score],
    hasMinLength,
    hasLetterAndNumber,
  };
}

export function PasswordStrengthMeter({ password }: PasswordStrengthMeterProps) {
  const { score, label, barColor, textColor, hasMinLength, hasLetterAndNumber } =
    evaluatePassword(password);

  return (
    <div className="space-y-2 pt-0.5">
      <div className="flex items-center justify-between gap-2">
        <span className="mono-meta text-[10px] font-medium text-slate-400 dark:text-slate-500">
          Força da senha
        </span>
        <span className={`mono-meta text-[10px] font-semibold ${textColor}`}>{label}</span>
      </div>

      {/* 4 segmentos de força */}
      <div className="grid grid-cols-4 gap-1.5">
        {[1, 2, 3, 4].map((segment) => (
          <div
            key={segment}
            className={`h-1.5 rounded-full transition-colors duration-200 ${
              score >= segment ? barColor : 'bg-slate-200 dark:bg-slate-800'
            }`}
          />
        ))}
      </div>

      {/* Checklist técnico do RegisterRequestDTO */}
      <div className="flex flex-wrap gap-x-4 gap-y-1">
        <span
          className={`mono-meta text-[10px] flex items-center gap-1 ${
            hasMinLength
              ? 'text-emerald-600 dark:text-emerald-400'
              : 'text-slate-400 dark:text-slate-500'
          }`}
        >
          <span>{hasMinLength ? '✓' : '•'}</span> 8 a 72 caracteres
        </span>
        <span
          className={`mono-meta text-[10px] flex items-center gap-1 ${
            hasLetterAndNumber
              ? 'text-emerald-600 dark:text-emerald-400'
              : 'text-slate-400 dark:text-slate-500'
          }`}
        >
          <span>{hasLetterAndNumber ? '✓' : '•'}</span> Letras e números
        </span>
      </div>
    </div>
  );
}