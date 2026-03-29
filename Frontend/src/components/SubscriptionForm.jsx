import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import { create, update } from '../api/subscriptionService';
import toast from 'react-hot-toast';
import { X } from 'lucide-react';

const schema = yup.object({
  name: yup.string().required('Service name is required'),
  price: yup.number().typeError('Must be a number').positive('Must be greater than zero').required('Price is required'),
  billingType: yup.string().oneOf(['MONTHLY', 'YEARLY']).required(),
  startDate: yup.string().required('Start date is required')
}).required();

export default function SubscriptionForm({ isOpen, onClose, subscriptionToEdit, onSuccess }) {
  const isEdit = !!subscriptionToEdit;
  
  const { register, handleSubmit, formState: { errors, isSubmitting }, reset, setError } = useForm({
    resolver: yupResolver(schema),
    values: {
      name: subscriptionToEdit?.name || '',
      price: subscriptionToEdit?.price || '',
      billingType: subscriptionToEdit?.billingType || 'MONTHLY',
      startDate: subscriptionToEdit?.startDate || new Date().toISOString().split('T')[0]
    }
  });

  const onSubmit = async (data) => {
    try {
      if (isEdit) {
        await update(subscriptionToEdit.id, data);
        toast.success('Updated successfully');
      } else {
        await create(data);
        toast.success('Resource created successfully');
      }
      onSuccess();
      onClose();
    } catch (error) {
      if (error.response?.status === 400 && error.response?.data?.message) {
        setError('root', { type: 'manual', message: error.response.data.message });
      } else {
        toast.error('Something went wrong. Try again.');
      }
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <div 
        className="fixed inset-0 bg-gray-900/40 backdrop-blur-sm transition-opacity"
        onClick={onClose}
      />
      
      {/* Dialog content */}
      <div className="relative bg-white rounded-2xl shadow-xl w-full max-w-md overflow-hidden transform transition-all flex flex-col max-h-full">
        <div className="flex items-center justify-between p-6 border-b border-gray-100">
          <h2 className="text-xl font-bold text-gray-900">
            {isEdit ? 'Edit Subscription' : 'Add Subscription'}
          </h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-500 hover:bg-gray-100 rounded-full p-2 transition-colors focus:outline-none focus:ring-2 focus:ring-blue-500"
          >
            <X size={20} />
          </button>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="p-6 overflow-y-auto">
          {errors.root && (
            <div className="mb-4 text-sm text-red-600 bg-red-50 p-3 rounded-lg border border-red-200">
              {errors.root.message}
            </div>
          )}

          <div className="space-y-4 text-left">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Service Name</label>
              <input
                {...register('name')}
                className="block w-full rounded-lg border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 sm:text-sm px-4 py-2 border transition-colors bg-white disabled:bg-gray-50 disabled:text-gray-500"
                placeholder="e.g. Netflix"
              />
              {errors.name && <p className="mt-1 flex items-center gap-1 text-sm text-red-600">{errors.name.message}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Price</label>
              <div className="relative rounded-lg shadow-sm">
                <div className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                  <span className="text-gray-500 sm:text-sm">$</span>
                </div>
                <input
                  type="number"
                  step="0.01"
                  {...register('price')}
                  className="block w-full rounded-lg border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 sm:text-sm pl-7 px-4 py-2 border transition-colors bg-white disabled:bg-gray-50 disabled:text-gray-500"
                  placeholder="15.99"
                />
              </div>
              {errors.price && <p className="mt-1 flex items-center gap-1 text-sm text-red-600">{errors.price.message}</p>}
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Billing Cycle</label>
              <select
                {...register('billingType')}
                className="block w-full rounded-lg border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 sm:text-sm px-4 py-2 border transition-colors bg-white disabled:bg-gray-50 disabled:text-gray-500"
              >
                <option value="MONTHLY">Monthly</option>
                <option value="YEARLY">Yearly</option>
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-1">Start Date</label>
              <input
                type="date"
                {...register('startDate')}
                className="block w-full rounded-lg border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 sm:text-sm px-4 py-2 border transition-colors bg-white disabled:bg-gray-50 disabled:text-gray-500"
              />
              {errors.startDate && <p className="mt-1 flex items-center gap-1 text-sm text-red-600">{errors.startDate.message}</p>}
            </div>
          </div>

          <div className="mt-8 flex justify-end gap-3 border-t border-gray-100 pt-6">
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg bg-white px-4 py-2 text-sm font-semibold text-gray-900 shadow-sm ring-1 ring-inset ring-gray-300 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="inline-flex justify-center rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {isSubmitting ? 'Saving...' : 'Save'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
