import React from 'react';

const VARIANTS: Record<string, string> = {
  READY: 'bg-emerald-100 text-emerald-700',
  SUBMITTED: 'bg-emerald-100 text-emerald-700',
  EASY: 'bg-emerald-100 text-emerald-700',
  PROCESSING: 'bg-amber-100 text-amber-700',
  IN_PROGRESS: 'bg-blue-100 text-blue-700',
  MEDIUM: 'bg-amber-100 text-amber-700',
  FAILED: 'bg-rose-100 text-rose-700',
  EXPIRED: 'bg-rose-100 text-rose-700',
  HARD: 'bg-rose-100 text-rose-700',
  AI: 'bg-purple-100 text-purple-700',
  MANUAL: 'bg-slate-100 text-slate-700',
};

export const StatusBadge: React.FC<{ label: string }> = ({ label }) => {
  const cls = VARIANTS[label] || 'bg-slate-100 text-slate-700';
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${cls}`}>
      {label}
    </span>
  );
};
