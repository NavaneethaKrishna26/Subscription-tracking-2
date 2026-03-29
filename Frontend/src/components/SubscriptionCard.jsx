import { Pencil, Trash2, CalendarDays, RefreshCw } from 'lucide-react';
import StatusBadge from './StatusBadge';
import { formatCurrency } from '../utils/formatCurrency';

export default function SubscriptionCard({ subscription, onEdit, onDelete }) {
  return (
    <div className="relative flex flex-col justify-between overflow-hidden rounded-2xl bg-white p-6 shadow-sm ring-1 ring-gray-100 hover:shadow-md transition-shadow group">
      <div className="absolute top-0 left-0 w-1 h-full bg-gradient-to-b from-blue-500 to-indigo-600 opacity-0 group-hover:opacity-100 transition-opacity"></div>
      
      <div>
        <div className="flex items-start justify-between">
          <div className="flex items-center gap-3">
            <h3 className="text-lg font-bold text-gray-900 leading-tight truncate">
              {subscription.name}
            </h3>
            <StatusBadge status={subscription.status} />
          </div>
          <div className="flex gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
            <button
              onClick={() => onEdit(subscription)}
              className="rounded-lg p-2 text-gray-400 hover:bg-gray-50 hover:text-blue-600 focus:outline-none focus:ring-2 focus:ring-blue-500"
              title="Edit"
            >
              <Pencil size={16} />
            </button>
            <button
              onClick={() => onDelete(subscription)}
              className="rounded-lg p-2 text-gray-400 hover:bg-gray-50 hover:text-red-600 focus:outline-none focus:ring-2 focus:ring-red-500"
              title="Delete"
            >
              <Trash2 size={16} />
            </button>
          </div>
        </div>

        <div className="mt-4 flex flex-col gap-2 text-sm text-gray-600">
          <div className="flex items-center gap-2">
            <RefreshCw size={14} className="text-gray-400" />
            <span>Billing: {subscription.billingType}</span>
          </div>
          <div className="flex items-center gap-2">
            <CalendarDays size={14} className="text-gray-400" />
            <span>Started: {new Date(subscription.startDate).toLocaleDateString()}</span>
          </div>
        </div>
      </div>

      <div className="mt-6 flex items-end justify-between border-t border-gray-50 pt-4">
        <p className="text-2xl font-bold tracking-tight text-gray-900">
          {formatCurrency(subscription.price)}
          <span className="text-sm font-normal text-gray-500 ml-1">
            / {subscription.billingType === 'MONTHLY' ? 'mo' : 'yr'}
          </span>
        </p>
      </div>
    </div>
  );
}
