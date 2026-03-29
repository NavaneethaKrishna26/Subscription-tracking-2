import { CheckCircle2, XCircle } from 'lucide-react';

export default function StatusBadge({ status }) {
  const isActive = status === 'ACTIVE';
  
  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-medium border ${
        isActive
          ? 'bg-emerald-50 text-emerald-700 border-emerald-200/60'
          : 'bg-rose-50 text-rose-700 border-rose-200/60'
      }`}
    >
      {isActive ? <CheckCircle2 size={14} /> : <XCircle size={14} />}
      {isActive ? 'Active' : 'Expired'}
    </span>
  );
}
